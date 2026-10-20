#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""从反编译清单生成可编译的文本清单：删除第三方 SDK 组件（M0 阶段以门面替代）。"""
import re
from xml.etree import ElementTree as ET

SRC = r"C:/Users/make/Desktop/文件夹/取件婆婆app/_re/src/resources/AndroidManifest.xml"
DST = r"C:/Users/make/Desktop/文件夹/取件婆婆app/takeit/app/src/main/AndroidManifest.xml"

NS = "http://schemas.android.com/apk/res/android"
ET.register_namespace("android", NS)

DROP_PREFIX = (
    "com.bytedance", "com.getui", "com.umeng", "com.ss.android", "com.bykv",
    "com.byted.live", "com.igexin", "com.journeyapps", "com.androidx.startup",
    "androidx.startup", "com.sidutech.express.androidx_startup",
)
A = "{%s}" % NS


def is_third_party(name: str) -> bool:
    if name.startswith("androidx.") or name.startswith("android."):
        return True   # 由 AAR 清单自动合并
    return any(name.startswith(p) for p in DROP_PREFIX)


tree = ET.parse(SRC)
root = tree.getroot()

for attr in ("package", "compileSdkVersion", "platformBuildVersionCode",
             "platformBuildVersionName", "compileSdkVersionCodename"):
    root.attrib.pop(attr, None)

for child in list(root):
    if child.tag == "uses-sdk":
        root.remove(child)

app = root.find("application")
dropped = []
for child in list(app):
    nm = child.get(A + "name") or ""
    auth = child.get(A + "authorities") or ""
    # 自有 Provider（如 FileProvider）保留：authorities 以本应用 id 开头且不含三方标识
    own_provider = (child.tag == "provider"
                    and nm in ("androidx.core.content.FileProvider",)
                    and auth == "com.sidutech.express.fileprovider")
    if not own_provider and is_third_party(nm):
        app.remove(child)
        dropped.append(f"{child.tag}:{nm}")
        continue
    # 删除指向第三方 SDK 的 meta-data（value/name 中出现 SDK 标识）
    if child.tag == "meta-data":
        val = (child.get(A + "value") or "") + (child.get(A + "name") or "")
        nm = child.get(A + "name") or ""
        if (re.search(r"bytedance|pangle|getui|umeng|openadsdk", val, re.I)
                or nm.startswith("ZEUS_PLUGIN") or nm.startswith("LIVE_")):
            app.remove(child)
            dropped.append(f"meta-data:{child.get(A + 'name')}")

# 删除指向第三方 SDK 的自定义 permission
for child in list(root):
    if child.tag == "permission":
        nm = child.get(A + "name") or ""
        if is_third_party(nm):
            root.remove(child)
            dropped.append(f"permission:{nm}")

tree.write(DST, encoding="utf-8", xml_declaration=True)
print("已删除第三方组件 %d 个:" % len(dropped))
for d in dropped:
    print("  -", d)

# 统计保留的组件
kept = [c.tag for c in app]
print("\n保留的 application 子节点:", len(kept))
for c in app:
    print(f"  {c.tag:12} {c.get(A+'name') or ''}")
