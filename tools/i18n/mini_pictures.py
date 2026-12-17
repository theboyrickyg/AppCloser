# The user guide's little CLOSE ALL & CLEAN and PREVIOUS CLEAN RESULTS pictures, in each language.
# English stays in drawable-nodpi; the others go in drawable-<lang>-nodpi. Run from the repo root.
import os, sys
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, os.path.dirname(__file__))
from catalog import S
RES = 'app/src/main/res'
FB = RES + '/font/rajdhani_bold.ttf'
DIRS = dict(es='drawable-es-nodpi', de='drawable-de-nodpi', fr='drawable-fr-nodpi', pt='drawable-pt-rBR-nodpi', id='drawable-in-nodpi')
SS = 4
def fit(text, size, room):
    while size > 8:
        f = ImageFont.truetype(FB, size)
        if f.getlength(text) <= room: return f
        size -= 1
    return ImageFont.truetype(FB, size)
def box(im, x0, y0, x1, y1, edge, top, bot, cutTL, cutBR, W):
    b = 3 * SS
    poly = [(x0+cutTL, y0), (x1, y0), (x1, y1-cutBR), (x1-cutBR, y1), (x0, y1), (x0, y0+cutTL)]
    ImageDraw.Draw(im).polygon(poly, fill=edge)
    inner = [(x0+cutTL+b*0.6, y0+b), (x1-b, y0+b), (x1-b, y1-cutBR-b*0.4), (x1-cutBR-b*0.4, y1-b), (x0+b, y1-b), (x0+b, y0+cutTL+b*0.6)]
    g = Image.new('RGBA', im.size); gd = ImageDraw.Draw(g)
    for y in range(int(y0), int(y1)+1):
        t = (y-y0)/max(1, (y1-y0)); gd.line([(0, y), (W*SS, y)], fill=tuple(int(top[i]*(1-t)+bot[i]*t) for i in range(3))+(255,))
    m = Image.new('L', im.size, 0); ImageDraw.Draw(m).polygon(inner, fill=255); im.paste(g, (0, 0), m)
for lang, d in DIRS.items():
    os.makedirs(f'{RES}/{d}', exist_ok=True)
    ca, pr = S['close_all_clean'][lang], S['previous_clean_results'][lang]
    # mini CLOSE ALL & CLEAN button
    W, H = 440, 84; c = 16*SS
    im = Image.new('RGBA', (W*SS, H*SS), (0, 0, 0, 0))
    box(im, 0, 0, W*SS-1, H*SS-1, (53, 140, 255, 255), (20, 48, 108), (12, 34, 78), c, c, W)
    ImageDraw.Draw(im).text((W*SS/2, H*SS/2+2*SS), ca, font=fit(ca, 44*SS, (W-40)*SS), fill=(235, 247, 255, 255), anchor='mm')
    im.resize((W, H), Image.LANCZOS).save(f'{RES}/{d}/close_all_mini.png')
    # green PREVIOUS CLEAN RESULTS tab behind the blue button
    BH, TAB = 84, 46; H = BH + TAB
    im = Image.new('RGBA', (W*SS, H*SS), (0, 0, 0, 0))
    box(im, c+4*SS, 0, W*SS-1, (TAB+30)*SS, (46, 230, 138, 255), (16, 60, 40), (8, 30, 20), 12*SS, 0, W)
    ImageDraw.Draw(im).text(((c+4*SS+W*SS)/2, TAB*SS/2+2*SS), pr, font=fit(pr, 30*SS, (W-60)*SS), fill=(46, 230, 138, 255), anchor='mm')
    box(im, 0, TAB*SS, W*SS-1, H*SS-1, (53, 140, 255, 255), (20, 48, 108), (12, 34, 78), c, c, W)
    ImageDraw.Draw(im).text((W*SS/2, (TAB+BH/2)*SS+2*SS), ca, font=fit(ca, 44*SS, (W-40)*SS), fill=(235, 247, 255, 255), anchor='mm')
    im.resize((W, H), Image.LANCZOS).save(f'{RES}/{d}/results_mini.png')
    print(d)
