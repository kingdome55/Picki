#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
M0 反编译语法修复：
1) lambda 合成字段 f$0 —— 按方法声明所在类回填正确限定名（支持嵌套/匿名类）
2) extends 泛型里的简单类名 —— 补全为 外层类.内部类
3) catch (Exception unused) 变量名与 catch 体不一致
4) 非法 multi-catch（子类同列）
"""
import io, os, re
from collections import defaultdict

ROOT = r"C:/Users/make/Desktop/文件夹/取件婆婆app/takeit/app/src/main/java"

CLASS_RE = re.compile(r'\b(class|interface|enum)\s+([A-Za-z0-9_]+)')
LAMBDA_DECL = re.compile(r'\b(m\d+lambda\$[A-Za-z0-9_$]+)\s*\(')
CALL_SITE = re.compile(r'([A-Za-z0-9_$.]+)\.this\.(m\d+lambda\$[A-Za-z0-9_$]+)\s*\(')


def scan_classes(src):
    """返回 {lambda 方法名: 声明所在类名}"""
    out = {}
    stack = []
    depth = 0
    pending = None
    for raw in src.splitlines():
        line = raw
        m = CLASS_RE.search(line)
        if m:
            pending = m.group(2)
        # 统计大括号，用于确定类作用域
        opens = line.count('{')
        closes = line.count('}')
        if pending and opens > 0:
            stack.append((pending, depth + 1))
            pending = None
        depth += opens - closes
        while stack and depth < stack[-1][1]:
            stack.pop()
        lm = LAMBDA_DECL.search(line)
        if lm:
            owner = stack[-1][0] if stack else None
            if owner:
                out[lm.group(1)] = owner
    return out


def fix_catch(src):
    """catch (Exception unused) 但体内用 e/th/throwable 时改名"""
    out = []
    i = 0
    pattern = re.compile(r'catch\s*\(\s*([A-Za-z0-9_.|\s]+?)\s+(unused\d*)\s*\)\s*\{')
    while True:
        m = pattern.search(src, i)
        if not m:
            out.append(src[i:])
            break
        out.append(src[i:m.start()])
        # 找到 catch 体结束位置
        brace = src.find('{', m.start())
        d = 0
        j = brace
        while j < len(src):
            if src[j] == '{':
                d += 1
            elif src[j] == '}':
                d -= 1
                if d == 0:
                    break
            j += 1
        body = src[brace + 1:j]
        var = m.group(2)
        types = m.group(1)
        # 非法 multi-catch（含 Exception 与其它子类）→ 只保留 Exception
        if '|' in types:
            parts = [p.strip() for p in types.split('|')]
            if any(p.endswith('Exception') and p != 'ActivityNotFoundException' for p in parts) or 'Exception' in parts:
                types = 'Exception'
            elif len(parts) > 1:
                # 去掉可能互为子类的项：保留首个
                types = parts[0]
        new_var = var
        for cand in ('e', 'th', 'throwable', 'ex'):
            if re.search(r'(?<![A-Za-z0-9_$.])' + cand + r'(?![A-Za-z0-9_])', body):
                new_var = cand
                break
        out.append(f"catch ({types} {new_var}) " + '{')
        i = brace + 1
    return ''.join(out)


def fix_generic_extends(src, cls_name):
    """extends RecyclerView.Adapter<ViewHolder> → <Cls.ViewHolder>"""
    def repl(m):
        inner = m.group(2)
        if '.' in inner:
            return m.group(0)
        if re.search(r'\bclass\s+' + re.escape(inner) + r'\b', src):
            return m.group(1) + cls_name + '.' + inner + m.group(3)
        return m.group(0)
    return re.sub(r'(\.Adapter<)\s*([A-Za-z0-9_]+)\s*(>)', repl, src)


changed = 0
for dp, _, fs in os.walk(ROOT):
    for fn in fs:
        if not fn.endswith('.java'):
            continue
        p = os.path.join(dp, fn)
        src = io.open(p, encoding='utf-8', errors='replace').read()
        orig = src
        cls_name = fn[:-5]

        owners = scan_classes(src)
        if owners:
            def call_repl(m):
                qual, meth = m.group(1), m.group(2)
                owner = owners.get(meth)
                if owner and qual.split('.')[-1] != owner:
                    return owner + '.this.' + meth + '('
                return m.group(0)
            src = CALL_SITE.sub(call_repl, src)

        src = fix_generic_extends(src, cls_name)
        if 'catch' in src:
            src = fix_catch(src)

        if src != orig:
            io.open(p, 'w', encoding='utf-8').write(src)
            changed += 1
            print('修复:', os.path.relpath(p, ROOT))

print('\n共修复文件:', changed)
