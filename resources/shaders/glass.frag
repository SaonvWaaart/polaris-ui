#version 330 core
// 2.4.3: resolved contour reflection + sharp-source chromatic differential.
// No colored selection outline, no overlay panel, no blur reduction in the glass body.
in vec2 pui;
out vec4 color;
uniform sampler2D sharpTex,blurTex;
uniform vec2 view;
uniform vec4 rect,optics,material,pointerv,ink;
#include "geometry.glsl"
uniform vec4 highlightColor,shadowColor;
const vec3 LUMA=vec3(.2126,.7152,.0722);
vec2 tuv(vec2 p){vec2 u=p/view;return vec2(u.x,1.-u.y);}
vec3 sampleBg(vec2 p){vec2 uv=tuv(p);return mix(texture(sharpTex,uv).rgb,texture(blurTex,uv).rgb,clamp(optics.z,0.,1.));}
// Preserve the direction of a chromatic change when nearing the SDR gamut boundary.
// This is bounded color addition, not extra alpha over the sharp framebuffer.
vec3 addChromatic(vec3 base,vec3 delta){
 float limit=1.;
 for(int i=0;i<3;i++){
  if(delta[i]>.00001)limit=min(limit,(1.-base[i])/delta[i]);
  else if(delta[i]<-.00001)limit=min(limit,-base[i]/delta[i]);
 }
 return base+delta*clamp(limit,0.,1.);
}
void main(){
 vec2 h=rect.zw*.5,c=rect.xy+h;
 vec3 field=boxField(pui,rect);float d=field.z;vec2 n=field.xy;
 vec2 dx=dFdx(pui),dy=dFdy(pui),gradient=vec2(dot(n,dx),dot(n,dy));
 float aa=max(abs(gradient.x)+abs(gradient.y),.001);
 float cov=min(coverageAt(d,gradient),contentCoverage(pui));if(cov<=0.)discard;
 float rr=max(max(cornerRadii.x,cornerRadii.y),max(cornerRadii.z,cornerRadii.w));
 float bevel=min(clamp(rr*.45+2.,3.,10.),min(h.x,h.y)*.46);
 float edge=1.-clamp(-d/max(bevel,.001),0.,1.);
 float bend=edge*edge;
 float refraction=(1.-exp(-max(optics.x,0.)/12.))*bevel*.80;
 vec2 rp=pui-n*bend*refraction;
 float tint=clamp(material.x,0.,1.);
 vec3 g=mix(sampleBg(rp),ink.rgb,tint);
 // optics.y is the actual single-channel offset at the contour, in logical UI units.
 // Three samples from the SHARP frozen scene survive sigma=18/32 and blurMix=1.
 // Only the chromatic difference is injected; high-frequency luminance stays blurred.
 float ch=clamp(optics.y,0.,2.)*bend;
 if(ch>.0001){
  vec3 source=texture(sharpTex,tuv(rp)).rgb;
  vec3 split=vec3(texture(sharpTex,tuv(rp+n*ch)).r,source.g,texture(sharpTex,tuv(rp-n*ch)).b);
  vec3 delta=split-source;
  delta-=vec3(dot(delta,LUMA));
  g=addChromatic(g,delta*(.90*edge)*(1.-tint));
 }
 // Fixed positive Z makes pointer-driven light continuous, including at widget center.
 vec2 mouse=clamp((pointerv.xy-c)/max(view,vec2(1)),vec2(-1),vec2(1));
 vec3 light=normalize(vec3(vec2(-.42,-.70)+mouse*.42,1.));
 float facing=dot(n,light.xy),front=max(facing,0.),back=max(-facing,0.);
 // The lobe maximum is d=0. Width follows physical coverage, not an inset white stroke.
 float edgeWidth=max(aa*.85,.65);
 float rim=exp2(-2.*pow(d/edgeWidth,2.));
 float strength=clamp(material.y,0.,1.5);
 float reflected=(.085+.78*front*front)*rim+.060*pow(edge,4.)*front;
 float reflection=1.-exp(-reflected*strength);
 // A restrained opposite environment reflection keeps pale surfaces readable as glass.
 // Its direction is optical, not focus/selection; both colors remain user-configurable.
 float luminance=dot(g,LUMA);
 float occlusion=((.040*luminance+.24*back*back+.045*back)*rim+.022*pow(edge,3.)*back)*strength;
 g=mix(g,shadowColor.rgb,(1.-exp(-occlusion))*shadowColor.a);
 g=mix(g,highlightColor.rgb,reflection*highlightColor.a);
 // Broad sheen deliberately remains subtle; changing shine cannot whitewash the panel.
 vec2 q=(pui-pointerv.xy)/max(vec2(110),h);
 g=mix(g,highlightColor.rgb,exp(-dot(q,q)*2.)*.008*strength*highlightColor.a);
 float a=cov*ink.a;
 color=vec4(clamp(g,0.,1.)*a,a);
}
