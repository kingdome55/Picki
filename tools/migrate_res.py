#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
M0 资源迁移：从 jadx 反编译产物中提取"应用自有"资源闭包，写入新工程。
策略：以自有 Java 代码中的 R.<type>.<name> 引用 + 清单引用为种子，
      沿 XML 内的 @type/name 引用做传递闭包；
      values 文件按 name 逐条过滤（避免与 AAR 库资源重名冲突）。
"""
import os, re, shutil, sys
from collections import defaultdict
from xml.etree import ElementTree as ET

SRC_ROOT = r"C:/Users/make/Desktop/文件夹/取件婆婆app/_re/src"
SRC_RES = os.path.join(SRC_ROOT, "resources", "res")
SRC_MANIFEST = os.path.join(SRC_ROOT, "resources", "AndroidManifest.xml")
JAVA_DIRS = [
    os.path.join(SRC_ROOT, "sources", "com", "sidutech"),
    os.path.join(SRC_ROOT, "sources", "cn", "pickup"),
]
DST_RES = r"C:/Users/make/Desktop/文件夹/取件婆婆app/takeit/app/src/main/res"

TYPE_DIR = re.compile(r"^(layout|menu|drawable|mipmap|anim|animator|color|xml|raw|font|interpolator|transition|navigation)(-.*)?$")
VAL_TYPES = {"string", "color", "dimen", "style", "bool", "integer", "array", "string-array",
             "integer-array", "plurals", "attr", "fraction", "drawable"}

# ---------- 1. 建立资源索引 ----------
index = defaultdict(lambda: defaultdict(list))   # type -> name -> [paths]
val_entries = defaultdict(lambda: defaultdict(list))  # type -> name -> [(file, element)]

for d in sorted(os.listdir(SRC_RES)):
    dpath = os.path.join(SRC_RES, d)
    if not os.path.isdir(dpath):
        continue
    m = TYPE_DIR.match(d)
    if m:
        rtype = m.group(1)
        for f in os.listdir(dpath):
            fp = os.path.join(dpath, f)
            if not os.path.isfile(fp):
                continue
            base = f
            for ext in (".9.png", ".png", ".jpg", ".webp", ".xml", ".json", ".ttf", ".otf", ".mp3", ".ogg", ".wav", ".bin", ".dat"):
                if base.endswith(ext):
                    base = base[: -len(ext)]
                    break
            index[rtype][base].append(fp)
    elif d.startswith("values"):
        for f in os.listdir(dpath):
            if not f.endswith(".xml"):
                continue
            fp = os.path.join(dpath, f)
            try:
                root = ET.parse(fp).getroot()
            except Exception as e:
                print(f"[WARN] values 解析失败 {fp}: {e}")
                continue
            for el in list(root):
                if el.tag == "item" and el.get("type"):
                    t = el.get("type")
                else:
                    t = el.tag
                nm = el.get("name")
                if nm:
                    val_entries[t][nm].append((fp, el))

# ---------- 2. 种子 ----------
need = defaultdict(set)          # type -> names
R_REF = re.compile(r"\bR\.([a-z]+)\.([A-Za-z0-9_]+)\b")
for jd in JAVA_DIRS:
    for root, _, files in os.walk(jd):
        for f in files:
            if not f.endswith(".java") or f in ("R.java", "BuildConfig.java"):
                continue
            txt = open(os.path.join(root, f), encoding="utf-8", errors="replace").read()
            for t, n in R_REF.findall(txt):
                if t in ("id", "styleable"):
                    continue
                need[t].add(n)

man = open(SRC_MANIFEST, encoding="utf-8", errors="replace").read()
REF = re.compile(r'(?<!@android:)@(?:\+)?(?!android:|\*android:)(?:[\w.]+:)?([a-z]+)/([A-Za-z0-9_.]+)')
for t, n in REF.findall(man):
    if t in ("id", "styleable") or t == "android":
        continue
    need[t].add(n)

print("种子统计:", {k: len(v) for k, v in sorted(need.items())})

# ---------- 3. 传递闭包 ----------
copied = []          # 目标相对路径
resolve_fail = defaultdict(set)
seen_pair = set()
queue = [(t, n) for t in list(need) for n in list(need[t])]


LIB_PREFIXES = (
    "abc_", "mtrl_", "m3_", "material_", "design_", "tt_", "ttdownload", "zxing_",
    "androidx_", "bottomsheet_", "live_", "notification_", "preference", "ec_",
)
LIB_STYLE_PREFIXES = (
    "Theme.AppCompat", "Theme.Material", "Theme.MaterialComponents", "Theme.Material3",
    "Widget.", "Base.", "TextAppearance.", "Animation.", "Platform.", "AlertDialog.",
    "Dialog", "Toolbar.", "TabLayout", "CardView", "SwitchCompat", "Preference",
)
PLATFORM_NAMES = {"transparent", "holo_red_dark", "primary_text_light", "darker_gray",
                  "state_checked", "divider_horizontal_dark", "fade_in", "fade_out",
                  "accelerate_cubic", "accelerate_quad", "decelerate_cubic", "decelerate_quad",
                  "decelerate_interpolator"}

def is_lib(type_, name):
    if name in PLATFORM_NAMES:
        return True
    low = name.lower()
    if any(low.startswith(p) for p in LIB_PREFIXES):
        return True
    if type_ == "style" and any(name.startswith(p) for p in LIB_STYLE_PREFIXES):
        return True
    return False

def enqueue_refs(text):
    for t, n in REF.findall(text):
        if t in ("id", "styleable") or is_lib(t, n):
            continue
        if (t, n) not in seen_pair:
            queue.append((t, n))

while queue:
    t, n = queue.pop()
    if (t, n) in seen_pair:
        continue
    seen_pair.add((t, n))

    if t in index and n in index[t]:
        for fp in index[t][n]:
            rel = os.path.relpath(fp, SRC_RES)
            copied.append(rel)
            if fp.endswith(".xml"):
                try:
                    enqueue_refs(open(fp, encoding="utf-8", errors="replace").read())
                except Exception:
                    pass
        continue

    if t in val_entries and n in val_entries[t]:
        for fp, el in val_entries[t][n]:
            copied.append(("VAL", fp, el))
            enqueue_refs(ET.tostring(el, encoding="unicode"))
        continue

    resolve_fail[t].add(n)

# ---------- 4. 落盘 ----------
if os.path.isdir(DST_RES):
    shutil.rmtree(DST_RES)
os.makedirs(DST_RES, exist_ok=True)

file_count = 0
val_group = defaultdict(list)     # src values file -> [(type, element)]
for item in copied:
    if isinstance(item, tuple):
        val_group[item[1]].append((item[0], item[2]))
        continue
    src = os.path.join(SRC_RES, item)
    dst = os.path.join(DST_RES, item)
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    shutil.copy2(src, dst)
    file_count += 1

# values：按源文件分组重写（同名去重）
for srcfile, entries in val_group.items():
    rel = os.path.relpath(srcfile, SRC_RES)          # values/strings.xml
    dst = os.path.join(DST_RES, rel)
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    lines = ['<?xml version="1.0" encoding="utf-8"?>', "<resources>"]
    if os.path.exists(dst):
        # 已写入的合并进来
        pass
    written = []
    existing_names = set()
    if os.path.exists(dst):
        try:
            ex = ET.parse(dst).getroot()
            for el in list(ex):
                written.append(ET.tostring(el, encoding="unicode").rstrip())
                existing_names.add((el.tag, el.get("name")))
        except Exception:
            pass
    body = []
    for _, el in entries:
        key = (el.tag, el.get("name"))
        if key in existing_names:
            continue
        existing_names.add(key)
        body.append("    " + ET.tostring(el, encoding="unicode").rstrip())
    xml = ['<?xml version="1.0" encoding="utf-8"?>', "<resources>"] + written + body + ["</resources>"]
    open(dst, "w", encoding="utf-8").write("\n".join(xml) + "\n")
    file_count += 1

print(f"\n已复制文件 {file_count} 个")
print("\n=== 未解析到的引用（库资源属正常）===")
for t in sorted(resolve_fail):
    names = sorted(resolve_fail[t])
    print(f"{t} ({len(names)}): {', '.join(names[:12])}{' ...' if len(names) > 12 else ''}")
print(f"\n目标目录: {DST_RES}")
