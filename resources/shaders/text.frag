#version 330 core
in vec2 uv;in vec2 pui;out vec4 color;
uniform sampler2D atlas;uniform vec4 texRect,ink,extra;
#include "geometry.glsl"
// extra.y: SDF flag. extra.z: half-range in atlas pixels. quality.x: global AA; z: contrast.
float sdfCoverage(vec2 coord,float screenRange){
 float d=texture(atlas,coord).r-.5;
 if(quality.x<.5)return step(0.,d);
 return clamp(.5+d*screenRange*quality.z,0.,1.);
}
void main(){
 vec2 coord=texRect.xy+uv*texRect.zw;float coverage;
 if(extra.y>.5){
  vec2 unitRange=vec2(2.*extra.z)/vec2(textureSize(atlas,0));
  vec2 footprint=max(fwidth(coord),vec2(1e-8));
  float screenRange=max(.5*dot(unitRange,1./footprint),1.);
  coverage=sdfCoverage(coord,screenRange);
  if(quality.x>1.5){vec2 dx=dFdx(coord)*.25,dy=dFdy(coord)*.25;
   coverage=.25*(sdfCoverage(coord+dx+dy,screenRange)+sdfCoverage(coord+dx-dy,screenRange)+sdfCoverage(coord-dx+dy,screenRange)+sdfCoverage(coord-dx-dy,screenRange));
  }
 }else{
  coverage=texture(atlas,coord).a;
  coverage=quality.x<.5?step(.5,coverage):clamp((coverage-.5)*quality.z+.5,0.,1.);
 }
 float a=coverage*contentCoverage(pui)*ink.a;color=vec4(ink.rgb*a,a);
}
