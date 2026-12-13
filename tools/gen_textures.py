#!/usr/bin/env python3
"""Генератор пиксельных текстур 16x16 для мода «Ядерное Оружие».
Не требует внешних зависимостей (чистый Python: zlib + struct)."""

import math
import os
import random
import struct
import zlib

SIZE = 16
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..",
                    "src", "main", "resources", "assets", "nuclearweapons", "textures")


def png(path, pixels):
    raw = b""
    for y in range(SIZE):
        raw += b"\x00"
        for x in range(SIZE):
            raw += bytes(pixels[y][x])

    def chunk(tag, data):
        out = struct.pack(">I", len(data)) + tag + data
        out += struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)
        return out

    ihdr = struct.pack(">IIBBBBB", SIZE, SIZE, 8, 6, 0, 0, 0)
    data = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", ihdr) + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as f:
        f.write(data)
    print("wrote", os.path.relpath(path, os.path.join(ROOT, "..", "..", "..", "..")))


def canvas(color):
    return [[color for _ in range(SIZE)] for _ in range(SIZE)]


def rect(p, x0, y0, x1, y1, color):
    for y in range(max(0, y0), min(SIZE, y1)):
        for x in range(max(0, x0), min(SIZE, x1)):
            p[y][x] = color


def disk(p, cx, cy, r, color):
    for y in range(SIZE):
        for x in range(SIZE):
            if (x - cx) ** 2 + (y - cy) ** 2 <= r * r:
                p[y][x] = color


def ring(p, cx, cy, r, w, color):
    for y in range(SIZE):
        for x in range(SIZE):
            d = math.hypot(x - cx, y - cy)
            if r - w / 2 <= d <= r + w / 2:
                p[y][x] = color


def noise(p, base_var, rng, amount=18):
    for y in range(SIZE):
        for x in range(SIZE):
            r, g, b, a = p[y][x]
            d = rng.randint(-amount, amount)
            p[y][x] = (max(0, min(255, r + d)), max(0, min(255, g + d)), max(0, min(255, b + d)), a)


def speckles(p, rng, color, count, size=1):
    for _ in range(count):
        x = rng.randint(1, SIZE - 2)
        y = rng.randint(1, SIZE - 2)
        rect(p, x, y, x + size, y + size, color)


def diag_stripes(p, color_a, color_b, width=3):
    for y in range(SIZE):
        for x in range(SIZE):
            p[y][x] = color_a if ((x + y) // width) % 2 == 0 else color_b


def trefoil(p, cx, cy, color, scale=1.0):
    """Символ радиации: три сектора кольца."""
    for y in range(SIZE):
        for x in range(SIZE):
            dx, dy = x - cx, y - cy
            d = math.hypot(dx, dy)
            if 2.2 * scale <= d <= 4.6 * scale:
                ang = math.degrees(math.atan2(dy, dx)) % 360
                for wedge in (0, 120, 240):
                    if wedge - 27 <= ang <= wedge + 27:
                        p[y][x] = color
    disk(p, cx, cy, 1.2 * scale, color)


def shadow(p, x0, y0, x1, y1, color):
    for y in range(y1, min(SIZE, y1 + 1)):
        for x in range(x0, x1):
            p[y][x] = color


GOLD = (255, 200, 40, 255)
BLACK = (25, 25, 28, 255)
DARK = (38, 38, 42, 255)
STEEL = (122, 122, 130, 255)
STEEL_DARK = (84, 84, 92, 255)
STEEL_LIGHT = (168, 168, 176, 255)
GREEN = (98, 200, 60, 255)
GREEN_DARK = (52, 130, 36, 255)
GREEN_GLOW = (168, 255, 110, 255)
URANIUM = (120, 220, 80, 255)
URANIUM_DARK = (70, 150, 48, 255)
CYAN = (90, 230, 255, 255)
CYAN_DARK = (30, 140, 180, 255)
PURPLE = (150, 80, 200, 255)
PURPLE_DARK = (90, 40, 130, 255)
RED = (210, 50, 40, 255)
RED_DARK = (140, 30, 26, 255)
WHITE = (235, 235, 240, 255)
BROWN = (110, 82, 52, 255)
BROWN_DARK = (78, 58, 38, 255)
DIRT = (134, 96, 67, 255)
STONE = (128, 128, 128, 255)
STONE_D = (96, 96, 96, 255)
DEEPSLATE = (80, 80, 84, 255)
DEEPSLATE_D = (56, 56, 60, 255)


def gen_uranium_ore():
    rng = random.Random(1)
    p = canvas(STONE)
    noise(p, STONE, rng, 14)
    for _ in range(9):
        x, y = rng.randint(1, 13), rng.randint(1, 13)
        disk(p, x, y, rng.uniform(1.2, 2.2), URANIUM_DARK)
        disk(p, x, y, rng.uniform(0.6, 1.2), URANIUM)
    speckles(p, rng, GREEN_GLOW, 6)
    return p


def gen_deepslate_uranium_ore():
    rng = random.Random(2)
    p = canvas(DEEPSLATE)
    noise(p, DEEPSLATE, rng, 10)
    for _ in range(9):
        x, y = rng.randint(1, 13), rng.randint(1, 13)
        disk(p, x, y, rng.uniform(1.2, 2.2), URANIUM_DARK)
        disk(p, x, y, rng.uniform(0.6, 1.2), URANIUM)
    speckles(p, rng, GREEN_GLOW, 5)
    return p


def gen_nuclear_charge():
    rng = random.Random(3)
    p = canvas((70, 76, 60, 255))
    noise(p, (70, 76, 60, 255), rng, 10)
    rect(p, 0, 0, 16, 2, STEEL_DARK)
    rect(p, 0, 14, 16, 16, STEEL_DARK)
    diag_stripes_row = [(x + 14) // 2 % 2 for x in range(16)]
    for x in range(16):
        if diag_stripes_row[x] == 0:
            rect(p, x, 12, x + 1, 14, GOLD)
    trefoil(p, 8, 7.5, BLACK, 1.15)
    rect(p, 2, 3, 3, 4, STEEL_LIGHT)
    return p


def gen_thermonuclear_charge():
    rng = random.Random(4)
    p = canvas((200, 208, 220, 255))
    noise(p, (200, 208, 220, 255), rng, 8)
    rect(p, 0, 0, 16, 2, STEEL)
    rect(p, 0, 14, 16, 16, STEEL)
    for x in range(0, 16, 4):
        rect(p, x, 2, x + 2, 3, CYAN_DARK)
    trefoil(p, 8, 8, CYAN_DARK, 1.2)
    rect(p, 12, 3, 14, 5, CYAN)
    return p


def gen_tsar_bomba():
    rng = random.Random(5)
    p = canvas((60, 30, 28, 255))
    noise(p, (60, 30, 28, 255), rng, 10)
    rect(p, 0, 0, 16, 3, RED_DARK)
    rect(p, 0, 13, 16, 16, RED_DARK)
    for x in range(16):
        if (x // 2) % 2 == 0:
            rect(p, x, 3, x + 1, 5, GOLD)
            rect(p, x, 11, x + 1, 13, GOLD)
    trefoil(p, 8, 8, GOLD, 1.5)
    rect(p, 7, 7, 9, 9, RED)
    return p


def gen_missile_launcher_side():
    rng = random.Random(6)
    p = canvas((72, 74, 82, 255))
    noise(p, (72, 74, 82, 255), rng, 8)
    rect(p, 0, 0, 16, 1, STEEL_DARK)
    rect(p, 0, 15, 16, 16, STEEL_DARK)
    rect(p, 0, 4, 16, 5, GOLD)
    for x in (1, 7, 13):
        for y in (2, 7, 12):
            rect(p, x, y, x + 1, y + 1, STEEL_LIGHT)
    return p


def gen_missile_launcher_top():
    rng = random.Random(7)
    p = canvas((72, 74, 82, 255))
    noise(p, (72, 74, 82, 255), rng, 6)
    ring(p, 8, 8, 5.5, 2.0, STEEL_DARK)
    disk(p, 8, 8, 4.2, (24, 24, 28, 255))
    ring(p, 8, 8, 6.8, 1.0, STEEL_LIGHT)
    return p


def gen_missile_launcher_bottom():
    p = canvas((52, 54, 60, 255))
    rng = random.Random(8)
    noise(p, (52, 54, 60, 255), rng, 6)
    rect(p, 1, 1, 15, 15, (44, 46, 52, 255))
    return p


def gen_radioactive_soil():
    rng = random.Random(9)
    p = canvas(DIRT)
    noise(p, DIRT, rng, 16)
    speckles(p, rng, GREEN_DARK, 14, 2)
    speckles(p, rng, GREEN_GLOW, 7, 1)
    speckles(p, rng, BROWN_DARK, 8, 2)
    return p


def gen_raw_uranium():
    rng = random.Random(10)
    p = canvas((0, 0, 0, 0))
    disk(p, 8, 9, 5.2, URANIUM_DARK)
    disk(p, 7, 8, 3.6, URANIUM)
    disk(p, 6, 7, 1.6, GREEN_GLOW)
    rect(p, 9, 4, 11, 7, URANIUM_DARK)
    disk(p, 10, 4, 1.2, URANIUM)
    return p


def gen_ingot(base, dark, light, glow=None):
    rng = random.Random(11)
    p = canvas((0, 0, 0, 0))
    rect(p, 3, 6, 13, 12, dark)
    rect(p, 2, 7, 14, 11, base)
    rect(p, 3, 6, 13, 8, light)
    rect(p, 4, 9, 12, 11, dark)
    if glow:
        rect(p, 5, 7, 11, 8, glow)
    return p


def gen_nuclear_core():
    p = canvas((0, 0, 0, 0))
    disk(p, 8, 8, 6.2, STEEL_DARK)
    disk(p, 8, 8, 5.0, (60, 62, 70, 255))
    disk(p, 8, 8, 3.6, CYAN_DARK)
    disk(p, 8, 8, 2.4, CYAN)
    disk(p, 7, 7, 1.1, WHITE)
    for ang in range(0, 360, 45):
        x = 8 + int(6.6 * math.cos(math.radians(ang)))
        y = 8 + int(6.6 * math.sin(math.radians(ang)))
        rect(p, x, y, x + 1, y + 1, STEEL_LIGHT)
    return p


def gen_missile(body, body_dark, tip, fin, stripe):
    p = canvas((0, 0, 0, 0))
    rect(p, 6, 1, 10, 14, body)
    rect(p, 6, 1, 7, 14, body_dark)
    rect(p, 9, 1, 10, 14, body_dark)
    # носовой конус
    rect(p, 6, 1, 10, 2, tip)
    rect(p, 7, 0, 9, 1, tip)
    # стабилизаторы
    rect(p, 3, 11, 6, 14, fin)
    rect(p, 10, 11, 13, 14, fin)
    # полоса
    rect(p, 6, 8, 10, 9, stripe)
    # сопло
    rect(p, 7, 14, 9, 15, (50, 50, 55, 255))
    return p


def gen_dosimeter():
    p = canvas((0, 0, 0, 0))
    rect(p, 3, 3, 13, 14, (58, 60, 66, 255))
    rect(p, 3, 3, 13, 4, (88, 90, 96, 255))
    rect(p, 4, 5, 12, 10, (30, 46, 32, 255))
    rect(p, 5, 6, 11, 9, (80, 220, 90, 255))
    rect(p, 5, 6, 8, 7, (160, 255, 170, 255))
    rect(p, 4, 11, 6, 13, RED)
    rect(p, 8, 11, 10, 13, (40, 42, 48, 255))
    rect(p, 11, 11, 13, 13, (40, 42, 48, 255))
    rect(p, 12, 0, 13, 3, STEEL_LIGHT)
    rect(p, 11, 0, 14, 1, GOLD)
    return p


def main():
    out = os.path.join(ROOT, "block")
    out_i = os.path.join(ROOT, "item")

    png(os.path.join(out, "uranium_ore.png"), gen_uranium_ore())
    png(os.path.join(out, "deepslate_uranium_ore.png"), gen_deepslate_uranium_ore())
    png(os.path.join(out, "nuclear_charge.png"), gen_nuclear_charge())
    png(os.path.join(out, "thermonuclear_charge.png"), gen_thermonuclear_charge())
    png(os.path.join(out, "tsar_bomba.png"), gen_tsar_bomba())
    png(os.path.join(out, "missile_launcher_side.png"), gen_missile_launcher_side())
    png(os.path.join(out, "missile_launcher_top.png"), gen_missile_launcher_top())
    png(os.path.join(out, "missile_launcher_bottom.png"), gen_missile_launcher_bottom())
    png(os.path.join(out, "radioactive_soil.png"), gen_radioactive_soil())

    png(os.path.join(out_i, "raw_uranium.png"), gen_raw_uranium())
    png(os.path.join(out_i, "uranium_ingot.png"), gen_ingot((150, 190, 120, 255), (96, 130, 82, 255), (190, 226, 160, 255), (168, 255, 110, 255)))
    png(os.path.join(out_i, "enriched_uranium.png"), gen_ingot((110, 220, 250, 255), CYAN_DARK, (180, 245, 255, 255), WHITE))
    png(os.path.join(out_i, "plutonium_ingot.png"), gen_ingot(PURPLE, PURPLE_DARK, (196, 130, 240, 255), (230, 190, 255, 255)))
    png(os.path.join(out_i, "nuclear_core.png"), gen_nuclear_core())
    png(os.path.join(out_i, "nuclear_missile.png"), gen_missile((150, 156, 140, 255), (108, 114, 100, 255), GREEN, (90, 96, 84, 255), GOLD))
    png(os.path.join(out_i, "thermonuclear_missile.png"), gen_missile((215, 220, 230, 255), (150, 156, 168, 255), CYAN, (120, 128, 142, 255), CYAN_DARK))
    png(os.path.join(out_i, "tsar_missile.png"), gen_missile((190, 70, 60, 255), RED_DARK, (60, 30, 28, 255), (120, 42, 36, 255), GOLD))
    png(os.path.join(out_i, "dosimeter.png"), gen_dosimeter())

    print("all textures generated")


if __name__ == "__main__":
    main()
