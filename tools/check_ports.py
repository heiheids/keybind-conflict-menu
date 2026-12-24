import zipfile,json,tomllib,sys
from pathlib import Path
for v in ['1.21.1-NeoForge','26.4-Fabric','26.4.1-NeoForge','26.4.1-Fabric']:
    version='0.1.3' if v=='26.4.1-Fabric' else '0.1.2'
    mc,loader=v.split('-');name=f'keybindconflictmenu-{loader.lower()}-{mc}-{version}.jar'
    f=Path(v)/'build/libs'/name
    with zipfile.ZipFile(f) as z:
        assert z.testzip()==None and not any('Smoke' in n for n in z.namelist())
        mix=json.loads(z.read('keybindconflictmenu.mixins.json'))
        for c in mix['client']:assert mix['package'].replace('.','/')+'/'+c+'.class' in z.namelist()
        assert z.read('assets/keybindconflictmenu/icon.png')[:4]==b'\x89PNG'
        langs=[json.loads(z.read('assets/keybindconflictmenu/lang/'+code+'.json')) for code in ('zh_cn','en_us')]
        assert langs[0].keys()==langs[1].keys()
        if loader=='Fabric':
            meta=json.loads(z.read('fabric.mod.json'));assert meta['depends']['minecraft']==mc
            assert not any('neoforged' in str(z.read(n)) for n in z.namelist() if n.endswith('.class'))
        else:
            doc=tomllib.loads(z.read('META-INF/neoforge.mods.toml').decode());meta=doc['mods'][0];assert doc['dependencies']['keybindconflictmenu'][1]['versionRange']==f'[{mc}]'
        if v=='26.4.1-Fabric':
            assert 'LitematicaCallbackMixin' in mix['client'] and 'keybindconflictmenu.litematicaMenu' in langs[0]
            assert not any(n.startswith(('fi/dy/masa/', 'com/heishandashu/')) for n in z.namelist())
        assert meta['version']==version and '黑山大叔' in meta['authors']
        print(name, f.stat().st_size,len(mix['client']))
