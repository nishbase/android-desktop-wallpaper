#!/usr/bin/env python3
# SPDX-License-Identifier: Apache-2.0
from pathlib import Path
from PIL import Image, ImageDraw
import sys

out = Path(sys.argv[1] if len(sys.argv) > 1 else "fixtures")
out.mkdir(parents=True, exist_ok=True)
im = Image.new("RGB", (1080, 2410), "white")
d = ImageDraw.Draw(im)
for xy, color, label in [((0,0,539,1204),"red","TOP LEFT"),((540,0,1079,1204),"green","TOP RIGHT"),((0,1205,539,2409),"blue","BOTTOM LEFT"),((540,1205,1079,2409),"orange","BOTTOM RIGHT")]:
    d.rectangle(xy, fill=color)
    d.text((xy[0]+40,xy[1]+200),label,fill="white",font_size=48)
d.polygon([(540,400),(420,650),(500,650),(500,1000),(580,1000),(580,650),(660,650)],fill="black")
T = Image.Transpose
inverse = {1:None,2:T.FLIP_LEFT_RIGHT,3:T.ROTATE_180,4:T.FLIP_TOP_BOTTOM,5:T.TRANSPOSE,6:T.ROTATE_90,7:T.TRANSVERSE,8:T.ROTATE_270}
for orientation, transform in inverse.items():
    raw = im if transform is None else im.transpose(transform)
    exif = Image.Exif()
    exif[274] = orientation
    raw.save(out / f"exif-{orientation}.jpg", exif=exif, quality=90)
Image.new("RGB",(9000,6000),"purple").save(out / "large.jpg",quality=85)
Image.new("RGBA",(1920,1080),(255,0,0,128)).save(out / "transparent.png")
(out / "corrupt.jpg").write_bytes(b"not a JPEG")
print(out.resolve())
