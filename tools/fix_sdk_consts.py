#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
M0 反编译常量还原：
jadx 把编译期内联的常量还原成了三方 SDK 的符号（bykv / bytedance / umeng / getui）。
这些符号的库不可用，此处按运行时语义替换为等价字面量，并删除对应 import。
"""
import io, os, re

ROOT = r"C:/Users/make/Desktop/文件夹/取件婆婆app/takeit/app/src/main/java"

REPLACEMENTS = [
    # (原文, 替换, 需要删除的 import)
    ("C.ENCODING_PCM_MU_LAW", "Intent.FLAG_ACTIVITY_NEW_TASK",
     "import com.bykv.vk.component.ttvideo.player.C;"),
    ("MediaPlayer.MEDIA_PLAYER_OPTION_ENABLE_DEMUXER_STALL", "360",
     "import com.bykv.vk.component.ttvideo.player.MediaPlayer;"),
    ("AVMDLDataLoader.KeyIsEnableEventInfo", "0",
     "import com.bykv.vk.component.ttvideo.mediakit.medialoader.AVMDLDataLoader;"),
    ("MediationConstant.ADN_XIAOMI", "\"xiaomi\"",
     "import com.bytedance.sdk.openadsdk.mediation.MediationConstant;"),
    ("SdkVersion.MINI_VERSION", "\"mini\"",
     "import com.umeng.commonsdk.statistics.SdkVersion;"),
    ("PluginConstants.KEY_ERROR_CODE", "\"error_code\"",
     "import com.bytedance.sdk.openadsdk.api.plugin.PluginConstants;"),
    ("f.y", "\"body\"",
     "import com.umeng.analytics.pro.f;"),
]

# PushUIConfig.dismissTime：广告关闭/跳转延时，按调用点语义取值
PUSH_UI = [
    ("WidgetConfigActivity.java", "5000"),
    ("MainActivity.java", "3000"),
    ("SplashActivity.java", "3000"),
]

changed = []
for dirpath, _, files in os.walk(ROOT):
    for fn in files:
        if not fn.endswith(".java"):
            continue
        path = os.path.join(dirpath, fn)
        src = io.open(path, encoding="utf-8", errors="replace").read()
        orig = src

        for old, new, imp in REPLACEMENTS:
            if old in src:
                src = src.replace(old, new)
                if imp in src:
                    src = src.replace(imp + "\n", "")

        for fname, val in PUSH_UI:
            if fn == fname and "PushUIConfig.dismissTime" in src:
                src = src.replace("PushUIConfig.dismissTime", val)
                src = src.replace("import com.bytedance.android.live.base.api.push.model.PushUIConfig;\n", "")

        if src != orig:
            io.open(path, "w", encoding="utf-8").write(src)
            changed.append(os.path.relpath(path, ROOT))

print("已修改 %d 个文件:" % len(changed))
for c in changed:
    print("  -", c)

# 残留检查
leftover = []
for dirpath, _, files in os.walk(ROOT):
    for fn in files:
        if fn.endswith(".java"):
            p = os.path.join(dirpath, fn)
            s = io.open(p, encoding="utf-8", errors="replace").read()
            if re.search(r"com\.(bytedance|bykv|getui|umeng)", s):
                leftover.append(os.path.relpath(p, ROOT))
print("\n仍含三方 SDK 引用的文件:")
for l in leftover:
    print("  -", l)
