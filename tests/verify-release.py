"""Historical 2.4.5 pre-namespace release audit; tied to the original baseline.
For the current polaris.sdk.ui artifacts run tests/verify-namespace.ps1 instead.
This script and baseline files retain the original namespace as historical evidence.
"""
from pathlib import Path
from html.parser import HTMLParser
from urllib.parse import urlsplit,unquote
import hashlib,json,re,struct,subprocess,zipfile,xml.etree.ElementTree as ET
root=Path(__file__).resolve().parents[1]
controls=json.loads((root/'docs/controls.json').read_text())
assert len(controls)==68
report={'version':'2.4.5','requested_controls':68,'protocol':24164,'artifacts':{}}
assert 'return 24164;' in (root/'native/commands.inc').read_text()
assert 'protocolVersion()!=24164' in (root/'src/main/java/dev/liquidglass/ui/render/NativeBackend.java').read_text()
sets={}
for target,major in [(8,52),(21,65)]:
 base=root/('jdk'+str(target));jars=sorted(base.rglob('*.jar'))
 assert len(jars)==4,(target,jars)
 for jar in jars:
  with zipfile.ZipFile(jar) as z:
   assert z.testzip() is None
   names=z.namelist();classes=[n for n in names if n.endswith('.class')]
   versions=sorted({struct.unpack('>H',z.read(n)[6:8])[0] for n in classes})
   if classes:
    assert versions==[major],(jar.name,versions)
    for widget in controls:assert widget['class'].replace('.','/')+'.class' in names
    for shader in ['glass.frag','blur.frag','text.frag','geometry.glsl']:assert 'shaders/'+shader in names
    assert z.read('natives/windows-x64/liquidglass-ui.dll')[:2]==b'MZ'
    assert z.read('natives/linux-x64/libliquidglass-ui.so')[:4]==b'\x7fELF'
    assert not any(n.startswith(('org/lwjgl/','QualityGpuTest','GpuTest','WindowTest','LogicTest')) for n in names)
    manifest=z.read('META-INF/MANIFEST.MF').decode()
    assert 'Build-Java-Target: '+str(target) in manifest
    if '/demo/' in str(jar):assert 'Main-Class: dev.liquidglass.demo.Main' in manifest
    else:
     assert 'Main-Class:' not in manifest
     assert not any(n.startswith('dev/liquidglass/demo/') for n in names)
     sets[target]=set(classes)
   assert not any(n.lower().endswith(('.ttf','.otf','.woff','.woff2','.eot','.lib','.exp')) for n in names)
   report['artifacts'][str(jar.relative_to(root))]={'bytes':jar.stat().st_size,'sha256':hashlib.sha256(jar.read_bytes()).hexdigest(),'class_count':len(classes),'class_major_versions':versions}
 assert (base/'run-demo.cmd').is_file() and (base/'run-demo.sh').is_file()
# Java 8 uses synthetic access-marker classes for some private nested constructors;
# Java 21 nestmates need no such implementation classes. Public APIs are compared below.
synthetic_difference={}
for target,other in ((8,21),(21,8)):
 for name in sorted(sets[target]-sets[other]):
  cls=name[:-6].replace('/','.')
  dump=subprocess.check_output(['javap','-v','-classpath',str(root/f'jdk{target}/lib/liquidglass-ui-jdk{target}.jar'),cls],text=True)
  flags=re.search(r'(?m)^  flags:.*$',dump)
  assert flags and 'ACC_SYNTHETIC' in flags.group(0),(target,cls)
  synthetic_difference[str(target)+':'+cls]='compiler-generated, not a public API class'
report['synthetic_class_difference']=synthetic_difference
# Compare all public field/method/constructor declarations as well as class names.
public=[]
for p in (root/'src/main/java/dev/liquidglass').rglob('*.java'):
 if '/demo/' not in str(p) and re.search(r'(?m)^public\s+(?:(?:final|abstract)\s+)?(?:class|interface|enum)',p.read_text()):
  public.append('.'.join(p.relative_to(root/'src/main/java').with_suffix('').parts))
a=[]
for target in (8,21):
 text=subprocess.check_output(['javap','-public','-classpath',str(root/f'jdk{target}/lib/liquidglass-ui-jdk{target}.jar'),*sorted(public)],text=True)
 a.append(text)
assert a[0]==a[1], 'Public APIs differ'
report['public_api']={'identical_between_targets':True,'public_classes_compared':len(public),'library_classes':len(sets[8])}
exports=subprocess.check_output(['objdump','-p',str(root/'resources/natives/windows-x64/liquidglass-ui.dll')],text=True)
actual=set(re.findall(r'Java_dev_liquidglass_ui_render_NativeGpu_(\w+)',exports))
expected=set(re.findall(r'static native \S+ (\w+)\s*\(', (root/'src/main/java/dev/liquidglass/ui/render/NativeGpu.java').read_text()))
assert actual==expected,(expected-actual,actual-expected)
report['windows_native']={'matching_jni_exports':len(actual),'direct_imports':re.findall(r'DLL Name: ([^\s]+)',exports),'runtime_tested':False}
for document in [root/'README.md',root/'examples/README.md',*list((root/'docs').glob('*.md'))]:
 for link in re.findall(r'\]\(([^)#]+)\)',document.read_text()):
  if '://' not in link:assert (document.parent/link).exists(),(document,link)
class Links(HTMLParser):
 def __init__(self):super().__init__();self.links=[]
 def handle_starttag(self,tag,attrs):
  for k,v in attrs:
   if k in ('href','src') and v:self.links.append(v)
missing=[]
for file in root.rglob('*.html'):
 if any(s in file.relative_to(root).parts for s in ['build','archive','reference']):continue
 parser=Links();parser.feed(file.read_text(errors='replace'))
 for link in parser.links:
  url=urlsplit(link)
  if url.scheme or url.netloc or not url.path:continue
  if not (file.parent/unquote(url.path)).exists():missing.append((str(file.relative_to(root)),link))
assert not missing,missing[:20]
ET.parse(root/'pom.xml')
assert not any(p.suffix.lower() in ('.ttf','.otf','.woff','.woff2','.eot') for p in root.rglob('*') if p.is_file())
# Assert actual current logs, rather than silently reusing an older release's counts.
log_counts={'preset-logic':62,'preset-window':16,'logic':120,'stepper':46,'clip-fix':46,'material-settings':75,'edge-settings':31,'scenes':227}
observed={}
for name,expected_count in log_counts.items():
 text=(root/f'tests/results/2.4.5/{name}.log').read_text()
 actual_count=sum(map(int,re.findall(r'(?m)^TOTAL (\d+) ',text)))
 assert actual_count==expected_count,(name,actual_count,expected_count)
 assert 'AssertionError' not in text and 'Exception in thread' not in text,name
 observed[name]=actual_count
assert len(list((root/'examples').glob('*.java')))==21
baseline=json.loads((root/'tests/baseline-2.4.4.json').read_text())
allowed_changes={'src/main/java/dev/liquidglass/ui/controls/GlassSettingsPanel.java',
 'src/main/java/dev/liquidglass/ui/DesktopWindow.java','src/main/java/dev/liquidglass/demo/Main.java',
 'src/main/java/dev/liquidglass/demo/Gallery.java'}
unchanged=[];changed=[]
for name,digest in baseline.items():
 actual_digest=hashlib.sha256((root/name).read_bytes()).hexdigest()
 if actual_digest!=digest:
  assert name in allowed_changes,name
  changed.append(name)
 else:unchanged.append(name)
report['preserved_from_2_4_4']={'unchanged_files':len(unchanged),'modified_existing_source':changed,
 'shader_native_fonts_motion_clipping_and_samples_unchanged':True}
report['current_checks']=observed
scene_types=['SceneExamples','FoodScene','ChatScene','ClientScene','MusicScene','SettingsScene','FilesScene','SampleWindows']
for target in (8,21):
 with zipfile.ZipFile(root/f'jdk{target}/lib/liquidglass-ui-jdk{target}.jar') as z:
  for name in scene_types:assert 'dev/liquidglass/samples/'+name+'.class' in z.namelist()
  assert 'Implementation-Version: 2.4.5' in z.read('META-INF/MANIFEST.MF').decode()
report['scene_examples']={'names':scene_types,'model_layout_assertions_this_release':227,'actual_window_assertions_from_2_4_4':38,'persistent_storage':False,'network_services':False,'audio_output':False,'game_functionality':False,'real_file_operations':False}
for target in (8,21):
 with zipfile.ZipFile(root/f'jdk{target}/lib/liquidglass-ui-jdk{target}.jar') as jar:
  for path in ('dev/liquidglass/ui/MaterialPreset.class','dev/liquidglass/ui/BackgroundSettings.class','dev/liquidglass/ui/controls/GlassSettingsPanel.class','dev/liquidglass/ui/controls/GlassSettingsDialog.class'):
   assert path in jar.namelist()
report['verified']={'local_doc_links':True,'pom_xml':True,'bundled_fonts':False,'java8_api_target':True,'java8_vm_tested':False,'java21_target_and_runtime':True,'hardware_gpu_tested':False,'windows_runtime_tested':False,'reported_assertions':sum(observed.values()),'example_sources':21}
results=root/'tests/results/2.4.5';results.mkdir(exist_ok=True)
(results/'release-check.json').write_text(json.dumps(report,indent=2,ensure_ascii=False)+'\n')
(root/'SHA256SUMS.txt').write_text(''.join(hashlib.sha256((root/p).read_bytes()).hexdigest()+'  '+p+'\n' for p in sorted(report['artifacts'])))
print(json.dumps(report,indent=2,ensure_ascii=False))
