#!/usr/bin/env python3
"""Player-aid pages from a PDF without quality loss (from CCN UE's tools/build_aids.py; cc-ue-core docs/seeding.md,
audit of 16 Nov 2026; repo standard "No quality loss").

Each page is rendered once by pdftoppm straight to PNG: no lossy step at all. A page that is a single embedded image
can be taken as that image, byte for byte, with --extract (pdfimages -all).

Usage:
  python3 tools/aids/pdf_pages.py <pdf> <out prefix> <art folder> [--dpi 300] [--pages 1,2] [--extract]
Writes <art folder>/<prefix>-<page>.png (or the extracted image's own format). Nothing is deleted or overwritten
without a .bak beside it.
"""
import argparse, glob, os, shutil, subprocess, sys

ap = argparse.ArgumentParser()
ap.add_argument('pdf'); ap.add_argument('prefix'); ap.add_argument('art')
ap.add_argument('--dpi', default='300'); ap.add_argument('--pages', default='')
ap.add_argument('--extract', action='store_true', help='take each page\'s embedded image as it is (pdfimages -all)')
a = ap.parse_args()
os.makedirs(a.art, exist_ok=True)
pages = [int(x) for x in a.pages.split(',') if x.strip()]
if not pages:
    info = subprocess.run(['pdfinfo', a.pdf], capture_output=True, text=True).stdout
    pages = list(range(1, 1 + int([l.split()[-1] for l in info.splitlines() if l.startswith('Pages:')][0])))
tmp = os.path.join(a.art, '.pdf_pages_tmp'); os.makedirs(tmp, exist_ok=True)
for p in pages:
    for f in glob.glob(os.path.join(tmp, '*')): os.remove(f)
    if a.extract:
        subprocess.run(['pdfimages', '-all', '-f', str(p), '-l', str(p), a.pdf, os.path.join(tmp, 'x')], check=True)
        got = sorted(glob.glob(os.path.join(tmp, 'x-*')), key=os.path.getsize)
        if not got: print('page %d: no image' % p, file=sys.stderr); continue
        src = got[-1]; ext = os.path.splitext(src)[1]
    else:
        subprocess.run(['pdftoppm', '-r', a.dpi, '-png', '-f', str(p), '-l', str(p), a.pdf, os.path.join(tmp, 'x')], check=True)
        src = glob.glob(os.path.join(tmp, 'x*.png'))[0]; ext = '.png'
    out = os.path.join(a.art, '%s-%d%s' % (a.prefix, p, ext))
    if os.path.exists(out): shutil.copy2(out, out + '.bak')
    shutil.move(src, out); print(out)
shutil.rmtree(tmp)
