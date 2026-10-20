#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
修复 jadx 的 try-with-resources 还原残留：
形如 `catch (Throwable th2) { th = th2; }` 里 `th` 从未声明。
做法：把 `th` / `e` 提升为所在方法开头的局部变量（语义不变，仅为可编译）。
"""
import io, os, re

ROOT = r"C:/Users/make/Desktop/文件夹/取件婆婆app/takeit/app/src/main/java"
UNDECLARED = {
    'th': ('Throwable th = null;', re.compile(r'^\s*th = th\d+;\s*$')),
    'e': ('Exception e = null;', re.compile(r'^\s*e = e\d+;\s*$')),
}
METHOD_START = re.compile(r'^    (public|private|protected|static|final|synchronized|@|\s).*[)]\s*(throws [\w, ]+)?\s*\{\s*$')


def enclosing_method(lines, idx):
    for j in range(idx, -1, -1):
        line = lines[j]
        if line.startswith('    ') and not line.startswith('     ') and line.rstrip().endswith('{'):
            stripped = line.strip()
            if re.match(r'^(if|for|while|switch|try|catch|else|do|synchronized)\b', stripped):
                continue
            if re.match(r'^(public|private|protected|static|final|synchronized|abstract)?\s*(static\s+)?[\w<>\[\], .]+\s+\w+\s*\(', stripped):
                return j
    return None


total = 0
for dp, _, fs in os.walk(ROOT):
    for fn in fs:
        if not fn.endswith('.java'):
            continue
        p = os.path.join(dp, fn)
        src = io.open(p, encoding='utf-8', errors='replace').read()
        lines = src.splitlines()
        inserts = {}
        for var, (decl, pat) in UNDECLARED.items():
            # 已声明则跳过
            if re.search(r'\b' + var + r'\s*=\s*null;', src):
                continue
            hits = [i for i, l in enumerate(lines) if pat.match(l)]
            for h in hits:
                m = enclosing_method(lines, h)
                if m is not None:
                    inserts.setdefault(m, set()).add(decl)
        if not inserts:
            continue
        for m in sorted(inserts, reverse=True):
            indent = '        '
            for decl in sorted(inserts[m]):
                lines.insert(m + 1, indent + decl)
            total += 1
        io.open(p, 'w', encoding='utf-8').write('\n'.join(lines) + '\n')
        print('提升局部变量:', os.path.relpath(p, ROOT), [d for s in inserts.values() for d in s])
print('处理方法数:', total)
