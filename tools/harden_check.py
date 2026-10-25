# -*- coding: utf-8 -*-
"""加固自检（安全基线 P0）

验收标准（与 P1 的字符串加密区分开）：
  · 应消失：类名 / 方法名 / 包名（R8 混淆生效）
  · 应消失：签名口令等敏感常量（不进 APK）
  · 应保留：中文字符串常量（R8 不处理字面量，属 P1 字符串加密范畴，此处仅报告）

用法：
    python tools/harden_check.py <apk> [--baseline <旧apk>]
"""
import os
import re
import sys
import zipfile

# 混淆后必须搜不到的标识符（出现即说明 R8 没生效或 keep 规则开得太宽）
MUST_VANISH = [
    "com/sidutech/express/heart/ExpressUtil",
    "com.sidutech.express.heart.ExpressUtil",
    "extractPickupCode",
    "extractAddress",
    "extractCompany",
    "canSignMoreItems",
]

# 这些类名「必然」可读，不算加固失败，仅做说明：
#   · BroadcastReceiver / AppWidgetProvider 由清单引用，类名必须存在
#   · Worker 由 WorkManager 用 Class.forName() 实例化
#   · wxapi.WXEntryActivity 由微信 SDK 按固定路径回调
EXPECTED_READABLE = {
    "SmsReceiver": "清单声明的 BroadcastReceiver",
    "AlarmReceiver": "清单声明的 BroadcastReceiver",
    "BootReceiver": "清单声明的 BroadcastReceiver",
    "ExpressWidgetProvider": "清单声明的 AppWidgetProvider",
    "AlarmCheckWorker": "WorkManager 反射实例化",
    "SaveExpressWorker": "WorkManager 反射实例化",
    "WXEntryActivity": "微信 SDK 固定路径回调",
}

# 资源裁剪后仍必须存在的关键资源（shrinkResources 的兜底校验）
CRITICAL_RES = [
    "widget_express",
    "item_widget_express",
    "ic_shortcut_pdd",
    "ic_shortcut_taobao",
    "ic_shortcut_cainiao",
    "widget_info",
]

# 泄漏即高危的敏感常量
SECRETS = [
    "takeit2026",
    "storePassword",
    "keyPassword",
]

# 只做统计、不作为失败项（P1 才处理）
INFO_KEYWORDS = [
    "取件码",
    "丰巢",
    "驿站",
    "菜鸟",
    "快递柜",
    "sidutech.online",
]

# 抽取中文串用于统计与展示
CJK = re.compile("[\u4e00-\u9fa5]{2,}")


def dex_payload(zf):
    """把所有 classes*.dex 拼成一块二进制，便于字节级关键词检索。"""
    blobs = []
    for name in zf.namelist():
        if re.fullmatch(r"classes\d*\.dex", os.path.basename(name)) or name.endswith(".dex"):
            blobs.append(zf.read(name))
    return b"\n".join(blobs), len(blobs)


def contains(blob, text):
    return text.encode("utf-8") in blob


def main():
    if len(sys.argv) < 2:
        print("用法: python tools/harden_check.py <apk> [--baseline <旧apk>]")
        return 2

    apk = sys.argv[1]
    baseline = None
    if "--baseline" in sys.argv:
        baseline = sys.argv[sys.argv.index("--baseline") + 1]

    if not os.path.exists(apk):
        print(f"[FAIL] 找不到 APK: {apk}")
        return 2

    size = os.path.getsize(apk)
    print("=" * 68)
    print(f"APK   : {apk}")
    print(f"体积  : {size / 1024 / 1024:.2f} MB")
    if baseline and os.path.exists(baseline):
        bsize = os.path.getsize(baseline)
        delta = (size - bsize) / bsize * 100
        print(f"基线  : {os.path.basename(baseline)}  {bsize / 1024 / 1024:.2f} MB  →  {delta:+.1f}%")
    print("=" * 68)

    failures = []

    with zipfile.ZipFile(apk) as zf:
        blob, dex_count = dex_payload(zf)
        names = zf.namelist()
        has_native = any(n.endswith(".so") for n in names)

        print(f"\n[1] 代码形态")
        print(f"    dex 文件数      : {dex_count}")
        print(f"    native 库(.so)  : {'有' if has_native else '无（P1 才下沉）'}")

        # 标识符是否已混淆
        leaked_ids = [k for k in MUST_VANISH if contains(blob, k)]
        if leaked_ids:
            failures.append("标识符未混淆: " + ", ".join(leaked_ids))
            print(f"    ✗ 仍有可读标识符 {len(leaked_ids)} 个:")
            for k in leaked_ids:
                print(f"        - {k}")
        else:
            print("    ✓ 关键标识符已全部不可读（R8 生效）")

        # 敏感常量
        print(f"\n[2] 敏感常量")
        leaked_secrets = [s for s in SECRETS if contains(blob, s)]
        if leaked_secrets:
            failures.append("敏感常量泄漏: " + ", ".join(leaked_secrets))
            for s in leaked_secrets:
                print(f"    ✗ 命中: {s}")
        else:
            print("    ✓ 签名口令 / 密钥字段名均未出现在 dex 中")

        # 信息面（仅报告）
        print(f"\n[3] 明文字符串面（P1 处理，仅统计）")
        hit = [k for k in INFO_KEYWORDS if contains(blob, k)]
        for k in INFO_KEYWORDS:
            print(f"    {'·' if k in hit else ' '} {k:16s} {'仍可检索' if k in hit else '已不可检索'}")
        cjk_texts = set(CJK.findall(blob.decode("utf-8", "ignore")))
        print(f"    可提取中文串总数: {len(cjk_texts)}")

        # 资源裁剪
        print(f"\n[4] 资源")
        res_files = [n for n in names if n.startswith("res/")]
        print(f"    res/ 条目数     : {len(res_files)}")
        arsc = zf.read("resources.arsc") if "resources.arsc" in names else b""
        missing = []
        for r in CRITICAL_RES:
            ok = r.encode("utf-8") in arsc or r.encode("utf-16-le") in arsc
            print(f"    {'✓' if ok else '✗'} {r}")
            if not ok:
                missing.append(r)
        if missing:
            failures.append("关键资源被裁剪: " + ", ".join(missing))

    # 说明必然可读的类（不计入失败）
    readable = [k for k in EXPECTED_READABLE if k.encode("utf-8") in blob]
    if readable:
        print(f"\n[5] 机制上无法混淆（正常，不影响加固结论）")
        for k in readable:
            print(f"    - {k:24s} {EXPECTED_READABLE[k]}")

    print("\n" + "=" * 68)
    if failures:
        print("结论：FAIL")
        for f in failures:
            print("  - " + f)
        return 1
    print("结论：PASS（P0 基线达标）")
    print("提醒：中文字符串仍为明文，属 P1「字符串加密」范围，不影响本次验收。")
    return 0


if __name__ == "__main__":
    sys.exit(main())
