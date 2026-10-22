#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
设计 Token 巡检（M1）

规则（针对 **新增/改写的布局** 与资源）：
  R1 颜色：layout 中出现 "#RRGGBB"        → 违规
  R2 字号：layout 中出现 textSize="Nsp"   → 违规
  R3 间距：layout 中 margin/padding 使用非 @dimen 且非 0dp 的字面量 → 违规
  R4 圆角：drawable 中 android:radius 不在 {6,14,16,99}dp   → 违规
  R5 组件 id：comp_*.xml 中的 id 必须以 app_ 开头

用法：
  python tools/check_design_tokens.py            # 只检查新增/组件资源（M1 门禁）
  python tools/check_design_tokens.py --all      # 全量扫描，输出存量基线
  python tools/check_design_tokens.py --json     # 机器可读
"""
import io
import json
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res")

HEX = re.compile(r'"#[0-9a-fA-F]{6,8}"')
SP = re.compile(r'android:textSize="(\d+(?:\.\d+)?)sp"')
SPACING = re.compile(r'android:(layout_margin\w*|padding\w*)="([^"]+)"')
RADIUS = re.compile(r'android:radius="(\d+(?:\.\d+)?)dp"')
ID = re.compile(r'android:id="@\+id/([A-Za-z0-9_]+)"')

ALLOWED_RADIUS = {"6", "14", "16", "99"}
TOKEN_DIMEN = re.compile(r"@dimen/[\w]+")


def iter_files(subdir, pattern):
    d = os.path.join(RES, subdir)
    if not os.path.isdir(d):
        return []
    return [os.path.join(d, f) for f in sorted(os.listdir(d)) if re.match(pattern, f)]


def check_file(path, rules):
    text = io.open(path, encoding="utf-8", errors="replace").read()
    name = os.path.basename(path)
    out = []

    if "R1" in rules:
        for m in HEX.finditer(text):
            line = text.count("\n", 0, m.start()) + 1
            out.append(("R1", name, line, m.group().strip('"'), "改用 @color/color_* 语义 token"))

    if "R2" in rules:
        for m in SP.finditer(text):
            line = text.count("\n", 0, m.start()) + 1
            out.append(("R2", name, line, m.group(1) + "sp", "改用 @dimen/text_* 或 textAppearance"))

    if "R3" in rules:
        for m in SPACING.finditer(text):
            value = m.group(2)
            if value.startswith("@dimen/") or value.startswith("?") or value == "0dp":
                continue
            line = text.count("\n", 0, m.start()) + 1
            out.append(("R3", name, line, m.group(1) + "=" + value, "改用 @dimen/space_*"))

    if "R4" in rules:
        for m in RADIUS.finditer(text):
            if m.group(1) not in ALLOWED_RADIUS:
                line = text.count("\n", 0, m.start()) + 1
                out.append(("R4", name, line, m.group(1) + "dp", "圆角只允许 6/14/16/99dp"))

    if "R5" in rules:
        for m in ID.finditer(text):
            if not m.group(1).startswith("app_"):
                line = text.count("\n", 0, m.start()) + 1
                out.append(("R5", name, line, m.group(1), "组件 id 必须以 app_ 开头"))

    return out


def main():
    full = "--all" in sys.argv
    as_json = "--json" in sys.argv

    violations = []
    if full:
        rules = {"R1", "R2", "R3"}
        for p in iter_files("layout", r".*\.xml$"):
            violations += check_file(p, rules)
        for p in iter_files("drawable", r".*\.xml$"):
            violations += check_file(p, {"R4"})
    else:
        # 门禁模式：只看 M1 新增的组件与主题资源
        for p in iter_files("layout", r"^comp_.*\.xml$"):
            violations += check_file(p, {"R1", "R2", "R3", "R5"})

    if as_json:
        print(json.dumps({"total": len(violations),
                          "items": [dict(zip(("rule", "file", "line", "value", "fix"), v)) for v in violations]},
                         ensure_ascii=False, indent=2))
    else:
        print("设计 Token 巡检 · %s" % ("全量" if full else "M1 门禁（comp_* 组件）"))
        print("违规：%d 条" % len(violations))
        for rule, name, line, value, fix in violations:
            print("  [%s] %s:%d  %s  →  %s" % (rule, name, line, value, fix))
        if not violations:
            print("  ✅ 全部通过")

    sys.exit(1 if violations else 0)


if __name__ == "__main__":
    main()
