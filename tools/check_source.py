from pathlib import Path
import re, json, xml.etree.ElementTree as ET
root=Path(__file__).resolve().parents[1]/'app/src/main'
res=root/'res'
xmls=list(root.rglob('*.xml'))
for f in xmls: ET.parse(f)
layouts={f.stem for f in (res/'layout').glob('*.xml')}
drawables={f.stem for f in (res/'drawable').glob('*.xml')}
attrs='{http://schemas.android.com/apk/res/android}'
ids=set()
for f in (res/'layout').glob('*.xml'):
    for e in ET.parse(f).iter():
        v=e.get(attrs+'id','')
        if v.startswith('@+id/'): ids.add(v[5:])
for f in root.rglob('*.java'):
    s=f.read_text()
    for pattern,available in [(r'(?<!android\.)R\.id\.(\w+)',ids),
                              (r'(?<!android\.)R\.layout\.(\w+)',layouts)]:
        for name in re.findall(pattern,s): assert name in available,(f,name)
for f in xmls:
    for name in re.findall(r'@drawable/(\w+)',f.read_text()):
        assert name in drawables,(f,name)
json.loads((res/'raw/air_pulse.json').read_text())
print(f'Parsed {len(xmls)} XML files; verified Java resource IDs/layout references and drawable references; Lottie JSON valid JSON.')
