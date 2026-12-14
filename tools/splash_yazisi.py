"""Açılış ekranı marka görseli: "İz" (Archivo ExtraBold) + slogan (Inter Medium) -> Android vector drawable.

Vektör çizimler yazı tipi kullanamaz; harflerin dış hatları yazı tipi dosyasından okunup path'e çevrilir.
Kullanım (proje kökünden): pip install fonttools && python tools/splash_yazisi.py app/src/main/res
Çıktı: res/drawable/splash_branding.xml (elle düzenlenmez, yazı değişirse betik yeniden çalıştırılır).
"""
import sys
from pathlib import Path

from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.pens.transformPen import TransformPen
from fontTools.ttLib import TTFont
from fontTools.varLib.instancer import instantiateVariableFont

RES = Path(sys.argv[1])
W, H = 200, 80  # Android'in marka alanı en fazla 200x80 dp


def load(name, weight):
    font = TTFont(RES / "font" / name)
    return instantiateVariableFont(font, {"wght": weight})


def text_path(font, text, size, baseline, letter_spacing=0.0):
    """Metni ortalanmış tek bir path'e çevirir. Basit yerleşim: her harf kendi genişliği kadar ilerler."""
    upm = font["head"].unitsPerEm
    scale = size / upm
    cmap = font.getBestCmap()
    hmtx = font["hmtx"]
    glyphs = font.getGlyphSet()
    names = [cmap[ord(ch)] for ch in text]
    widths = [hmtx[n][0] * scale + letter_spacing for n in names]
    total = sum(widths) - letter_spacing
    x = (W - total) / 2
    pen = SVGPathPen(glyphs, ntos=lambda v: f"{v:.2f}".rstrip("0").rstrip("."))
    for name, width in zip(names, widths):
        # Yazı tipinde y yukarı, ekranda aşağı doğru artar: y ekseni ters çevrilir.
        glyphs[name].draw(TransformPen(pen, (scale, 0, 0, -scale, x, baseline)))
        x += width
    return pen.getCommands()


archivo = load("archivo_variable.ttf", 800)
inter = load("inter_variable.ttf", 500)

word = text_path(archivo, "İz", size=36, baseline=44, letter_spacing=-0.5)
slogan = text_path(inter, "İzlediğin her filmin izi", size=11.5, baseline=66)

xml = f"""<?xml version="1.0" encoding="utf-8"?>
<!-- Açılış ekranının altındaki marka yazısı (yalnızca Android 12+).
     Vektör çizimler yazı tipi kullanamaz: harfler Archivo ve Inter dosyalarından çizgiye çevrildi.
     Renkler açılış biletiyle aynı kaynaktan gelir, gece/gündüz kendiliğinden değişir. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="{W}dp"
    android:height="{H}dp"
    android:viewportWidth="{W}"
    android:viewportHeight="{H}">
    <path
        android:fillColor="@color/splash_ticket"
        android:pathData="{word}" />
    <path
        android:fillColor="@color/splash_slogan"
        android:pathData="{slogan}" />
</vector>
"""
out = RES / "drawable" / "splash_branding.xml"
out.write_text(xml, encoding="utf-8")
print(out, len(xml), "bayt")
