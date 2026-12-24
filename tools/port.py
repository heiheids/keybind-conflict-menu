from pathlib import Path
import sys,re,shutil
root=Path(__file__).resolve().parent.parent
v=sys.argv[1]; mc,loader=v.split('-'); fabric=loader=='Fabric'; old=mc=='1.21.1'
p=root/'ports'; target=root/v; lite=v=='26.4.1-Fabric'
def read(f):return Path(f).read_text(encoding='utf-8-sig')
version=re.search(r'^mod_version=(\d+\.\d+\.\d+)$',read(root/'gradle.properties'),re.M)[1]
def put(f,s):
    dest=target/f;dest.parent.mkdir(parents=True,exist_ok=True);dest.write_text(s,encoding='utf-8')
def section(s,a,b,x):return s[:s.index(a)]+x+s[s.index(b,s.index(a)):]
for item in (p/v).iterdir():
    if item.is_dir():shutil.copytree(item,target/item.name,dirs_exist_ok=True)
    else:shutil.copy2(item,target/item.name)
res=Path('src/main/resources'); src=Path('src/main/java/com/heishan/keybindconflict')
shutil.copytree(root/res/'assets',target/res/'assets',dirs_exist_ok=True)
mix=read(root/res/'keybindconflictmenu.mixins.json')
if fabric:
    loom,api=('1.19.7','0.169.2') if mc=='26.4' else ('1.20.1','0.170.0')
    put('settings.gradle',read(p/'fabric.settings'));put('build.gradle',read(p/'fabric.gradle'))
    put('gradle.properties',f'org.gradle.jvmargs=-Xmx3G -Dfile.encoding=UTF-8\norg.gradle.daemon=false\nmod_version={version}\nminecraft_version={mc}\nloom_version={loom}\nfabric_api_version={api}+{mc}\n')
    put(res/'fabric.mod.json',read(p/'fabric.mod.json'))
else:
    neo='21.1.266' if old else '26.4.1.3-beta'
    put('settings.gradle',read(root/'settings.gradle').replace('26.4',mc))
    gradle=read(root/'build.gradle');props=read(root/'gradle.properties').replace('26.4.0.0-beta','NEO').replace('26.4',mc).replace('NEO',neo)
    meta=Path('src/main/templates/META-INF/neoforge.mods.toml');toml=read(root/meta)
    if old:
        gradle=gradle.replace('25','21');props=props.replace('[13,)','[4,)');toml=toml.replace('iconFile','logoFile')
        mix=mix.replace('JAVA_25','JAVA_21').replace('"GlobalKeys", ','')
    put('build.gradle',gradle);put('gradle.properties',props);put(meta,toml)
if lite:
    mix=mix.replace('"KeyMappingAccessor"','"KeyMappingAccessor", "LitematicaCallbackMixin"')
    shutil.copytree(p/'litematica',target/src,dirs_exist_ok=True)
put(res/'keybindconflictmenu.mixins.json',mix)
if old:exec(compile(read(p/'legacy.py'),'legacy.py','exec'))
for f in (root/src).rglob('*.java'):
    rel=f.relative_to(root/src);n=f.stem;s=read(f)
    if fabric:
        if n=='ClientSetup':continue
        if n=='KeybindConflictMenu':s=read(p/'FabricEntry.java')
        if n=='ConfigStore':s=s.replace('net.neoforged.fml.loading.FMLPaths','net.fabricmc.loader.api.FabricLoader').replace('FMLPaths.CONFIGDIR.get()','FabricLoader.getInstance().getConfigDir()')
        if n=='KeyConflictController':s=section(s,'if (mapping != null && (mapping ==','result.add(mapping);','if (mapping != null && mapping.matches(key)) {\n                    ')
        if lite and n=='KeyConflictController':
            marker='if (extra != null) entries.add(extra);'
            assert s.count(marker)==1
            s=s.replace(marker, marker+'\n            else if (LitematicaBridge.defer(key, ctrl, entries)) return true;')
            tick='public static void onClientTick() {'
            assert s.count(tick)==1
            s=s.replace(tick, tick+'\n        LitematicaBridge.tick();')
        if n=='ModIcons':
            s=s.replace('net.neoforged.fml.ModList','net.fabricmc.loader.api.FabricLoader').replace('ModList.get()','FabricLoader.getInstance()').replace('mods.isLoaded','mods.isModLoaded')
            s=section(s,'            var info =','                int w =','''            var container = FabricLoader.getInstance().getModContainer(mod).orElseThrow();
            var info = container.getMetadata();
            names.put(mod, info.getName());
            String path = info.getIconPath(64).orElse("");
            if (path.isBlank() || path.contains("..") || path.startsWith("/") || path.contains(":")) return;
            try (var stream = java.nio.file.Files.newInputStream(container.findPath(path).orElseThrow());
                 var image = NativeImage.read(stream)) {
''')
    if old:
        if n=='GlobalKeys':continue
        s=legacy(n,s)
    put(src/rel,s)
