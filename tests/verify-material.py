"""Source guards only; real pixels are checked by QualityGpuTest/NeutralGpuTest."""
from pathlib import Path
import hashlib,json
r=Path(__file__).resolve().parents[1]
s=(r/'resources/shaders/glass.frag').read_text();g=(r/'resources/shaders/geometry.glsl').read_text()
assert '#include "geometry.glsl"' in s and 'boxField(pui,rect)' in s
assert s.index('dFdx(pui)')<s.index('discard')
assert 'g=mix(g,highlightColor.rgb,reflection*highlightColor.a)' in s and 'rim=exp2(-2.*pow(d/edgeWidth,2.))' in s
assert 'delta-=vec3(dot(delta,LUMA))' in s and 'float ch=clamp(optics.y,0.,2.)*bend' in s
assert 'texture(sharpTex,tuv(rp+n*ch))' in s
assert 'normalize(vec3(' in s and 'cubicCorner' in g and 'cubicDerivative' in g
assert 'd+1.2' not in '\n'.join(line.split('//')[0] for line in s.splitlines())
result={'version':'2.4.3','shader_sha256':hashlib.sha256(s.encode()).hexdigest(),'geometry_sha256':hashlib.sha256(g.encode()).hexdigest(),'guards':'PASS','pixel_validation':'separate GPU tests'}
(r/'tests/results/2.4.3/material-source-check.json').write_text(json.dumps(result,indent=2)+'\n')
print('PASS: cubic contour shared, derivatives before discard, bounded palette-aware light; source guards only')
