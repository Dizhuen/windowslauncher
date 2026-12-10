#!/usr/bin/env python3
import glob
import io
import os
import re
from PIL import Image

DEAD_FILES = [
    'app/src/main/java/rocks/gorjan/gokixp/FirstFragment.kt',
    'app/src/main/java/rocks/gorjan/gokixp/SecondFragment.kt',
    'app/src/main/java/rocks/gorjan/gokixp/Win7TaskbarPins.kt',
    'app/src/main/java/rocks/gorjan/gokixp/winui/dialog/Aero7Skin.kt',
    'app/src/main/java/rocks/gorjan/gokixp/winui/dialog/AeroSkin.kt',
    'app/src/main/java/rocks/gorjan/gokixp/winui/dialog/ClassicSkin.kt',
    'app/src/main/java/rocks/gorjan/gokixp/winui/dialog/Win31Skin.kt',
    'app/src/main/res/layout/content_main.xml',
    'app/src/main/res/layout/fragment_first.xml',
    'app/src/main/res/layout/fragment_second.xml',
    'app/src/main/res/navigation/nav_graph.xml',
    'app/src/main/res/values/legacy_compat_ids.xml',
    'app/src/main/res/font/micross.ttf',
    'app/src/main/res/font/micross_block_bold.ttf',
    'app/src/main/res/font/segoeui_bold.ttf',
    'app/src/main/res/font/segoeui_regular.ttf',
    'app/src/main/res/font/segoeui_font_family.xml',
    'app/src/main/res/font/w31_system.ttf',
]

DYNAMIC_KEEP_PREFIXES = (
    'solitare_',
    'minesweeper_grid_',
    'minesweeper_digit_',
    'minesweeper_button',
    'minesweeper_mine',
    'minesweeper_smiley',
)


def remove_dead_files():
    removed = 0
    for fp in DEAD_FILES:
        if os.path.exists(fp):
            os.remove(fp)
            removed += 1
    nav_dir = 'app/src/main/res/navigation'
    if os.path.isdir(nav_dir) and not os.listdir(nav_dir):
        os.rmdir(nav_dir)
    return removed


def collect_referenced_names():
    parts = []
    for root, _, files in os.walk('app/src/main'):
        for fn in files:
            if fn.endswith(('.kt', '.java', '.xml')):
                p = os.path.join(root, fn)
                with open(p, 'r', encoding='utf-8', errors='ignore') as f:
                    parts.append(f.read())
    return '\n'.join(parts)


def prune_unused_drawables():
    corpus = collect_referenced_names()
    removed = 0
    saved = 0
    for folder in glob.glob('app/src/main/res/drawable*'):
        for fp in glob.glob(os.path.join(folder, '*')):
            if not os.path.isfile(fp):
                continue
            name = os.path.basename(fp).split('.')[0]
            if name == 'start' or any(name.startswith(pref) for pref in DYNAMIC_KEEP_PREFIXES):
                continue
            if not re.search(rf'\b{re.escape(name)}\b', corpus):
                saved += os.path.getsize(fp)
                os.remove(fp)
                removed += 1
    return removed, saved


def optimize_png(fp, max_dim=None):
    if fp.endswith('.9.png'):
        return 0
    orig_size = os.path.getsize(fp)
    try:
        with Image.open(fp) as im:
            im.load()
            w, h = im.size
            changed = False
            if max_dim and max(w, h) > max_dim:
                scale = max_dim / float(max(w, h))
                im = im.resize((max(1, int(round(w * scale))), max(1, int(round(h * scale)))), Image.Resampling.LANCZOS)
                changed = True
            buf = io.BytesIO()
            im.save(buf, format='PNG', optimize=True, compress_level=9)
            data = buf.getvalue()
            if len(data) < orig_size or changed:
                with open(fp, 'wb') as f:
                    f.write(data)
                return max(0, orig_size - len(data))
    except Exception:
        pass
    return 0


def optimize_jpg(fp, max_dim=1920, quality=84):
    orig_size = os.path.getsize(fp)
    try:
        with Image.open(fp) as im:
            im.load()
            if im.mode not in ('RGB', 'L'):
                im = im.convert('RGB')
            w, h = im.size
            if max(w, h) > max_dim:
                scale = max_dim / float(max(w, h))
                im = im.resize((max(1, int(round(w * scale))), max(1, int(round(h * scale)))), Image.Resampling.LANCZOS)
            buf = io.BytesIO()
            im.save(buf, format='JPEG', quality=quality, optimize=True, progressive=True)
            data = buf.getvalue()
            if len(data) < orig_size:
                with open(fp, 'wb') as f:
                    f.write(data)
                return orig_size - len(data)
    except Exception:
        pass
    return 0


def main():
    dead_cnt = remove_dead_files()
    removed_cnt, removed_bytes = prune_unused_drawables()
    drawable_saved = 0
    capped_icons = {'xp_logo.png': 256, 'recycle.png': 256}
    for folder in glob.glob('app/src/main/res/drawable*'):
        for fp in glob.glob(os.path.join(folder, '*.png')):
            base = os.path.basename(fp)
            if not base.endswith('.9.png'):
                drawable_saved += optimize_png(fp, max_dim=capped_icons.get(base))
    wp_saved = 0
    for fp in glob.glob('app/src/main/assets/wallpapers/*'):
        low = fp.lower()
        if low.endswith(('.jpg', '.jpeg')):
            wp_saved += optimize_jpg(fp, max_dim=1920, quality=84)
        elif low.endswith('.png'):
            wp_saved += optimize_png(fp, max_dim=1920)
    print(f'Dead files: {dead_cnt}, Pruned drawables: {removed_cnt} ({removed_bytes/1024/1024:.2f} MB), Compressed: {(drawable_saved+wp_saved)/1024/1024:.2f} MB')


if __name__ == '__main__':
    main()
