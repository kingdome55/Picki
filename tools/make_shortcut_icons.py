# -*- coding: utf-8 -*-
"""重新生成桌面快捷方式图标（拼多多 / 淘宝 / 菜鸟）——与「取取」图标同一视觉家族。

设计：奶油底圆角方块 + 平台品牌色汉字，去掉原来的纯色大色块。
"""
import os
from PIL import Image, ImageDraw, ImageFont

OUT = r"C:\Users\make\Desktop\文件夹\取件婆婆app\takeit\app\src\main\res\mipmap-xxhdpi"
SIZE = 192
SCALE = 4  # 4 倍超采样再缩小，边缘更干净

FONT_BOLD = r"C:\Windows\Fonts\msyhbd.ttc"
FONT_FALLBACK = r"C:\Windows\Fonts\msyh.ttc"

ICONS = [
    ("ic_shortcut_pdd.png",     "拼", (255, 240, 238), (224, 46, 36),  (238, 206, 202)),
    ("ic_shortcut_taobao.png",  "淘", (255, 243, 236), (255, 80, 0),   (240, 214, 200)),
    ("ic_shortcut_cainiao.png", "菜", (236, 247, 254), (0, 138, 205),  (198, 222, 236)),
]


def rounded_mask(size, radius):
    m = Image.new("L", (size, size), 0)
    d = ImageDraw.Draw(m)
    d.rounded_rectangle([0, 0, size - 1, size - 1], radius=radius, fill=255)
    return m


def main():
    big = SIZE * SCALE
    radius = int(big * 0.235)
    font = None
    for fp in (FONT_BOLD, FONT_FALLBACK):
        if os.path.exists(fp):
            font = ImageFont.truetype(fp, int(big * 0.56))
            break
    if font is None:
        raise SystemExit("找不到中文字体")

    for name, char, bg, fg, border in ICONS:
        img = Image.new("RGBA", (big, big), (0, 0, 0, 0))
        d = ImageDraw.Draw(img)
        d.rounded_rectangle([0, 0, big - 1, big - 1], radius=radius, fill=bg + (255,),
                            outline=border + (255,), width=max(1, int(big * 0.008)))

        # 文字居中（按实际 bbox 校准，避免基线偏移）
        bbox = d.textbbox((0, 0), char, font=font)
        w = bbox[2] - bbox[0]
        h = bbox[3] - bbox[1]
        pos = ((big - w) / 2 - bbox[0], (big - h) / 2 - bbox[1])
        d.text(pos, char, font=font, fill=fg + (255,))

        img = img.resize((SIZE, SIZE), Image.LANCZOS)
        img.putalpha(rounded_mask(SIZE, int(radius / SCALE)))
        path = os.path.join(OUT, name)
        img.save(path, "PNG")
        print("written", path, SIZE, "x", SIZE)


if __name__ == "__main__":
    main()
