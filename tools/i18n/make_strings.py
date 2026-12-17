# Writes app/src/main/res/values*/strings.xml from catalog.py.
import os, re, sys
sys.path.insert(0, os.path.dirname(__file__))
from catalog import S, P
RES = os.path.join(os.path.dirname(__file__), '..', '..', 'app', 'src', 'main', 'res')
DIRS = dict(en='values', es='values-es', de='values-de', fr='values-fr', pt='values-pt-rBR', id='values-in')
def esc(s):
    s = s.replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;')
    s = s.replace('\\', '\\\\').replace("'", "\\'").replace('"', '\\"').replace('\n', '\\n')
    if s[:1] in ('@', '?'): s = '\\' + s
    return s
def fmt_attr(s):
    # a % that isn't a %1$s-style placeholder: mark the string as not formatted
    plain = re.sub(r'%\d+\$[sd]|%d', '', s)
    return ' formatted="false"' if '%' in plain else ''
for lang, d in DIRS.items():
    os.makedirs(os.path.join(RES, d), exist_ok=True)
    out = ['<?xml version="1.0" encoding="utf-8"?>',
           '<!-- Made by tools/i18n/make_strings.py from tools/i18n/catalog.py. Edit the catalog, not this file. -->',
           '<resources>']
    for k, v in S.items():
        extra = ' translatable="false"' if k == 'app_name' and lang == 'en' else ''
        if k == 'app_name' and lang != 'en': continue
        out.append(f'    <string name="{k}"{extra}{fmt_attr(v[lang])}>{esc(v[lang])}</string>')
    for k, v in P.items():
        one, other = v[lang]
        out.append(f'    <plurals name="{k}">')
        out.append(f'        <item quantity="one">{esc(one)}</item>')
        out.append(f'        <item quantity="other">{esc(other)}</item>')
        out.append('    </plurals>')
    out.append('</resources>')
    open(os.path.join(RES, d, 'strings.xml'), 'w', encoding='utf-8').write('\n'.join(out) + '\n')
    print(d, len(S), 'strings', len(P), 'plurals')
