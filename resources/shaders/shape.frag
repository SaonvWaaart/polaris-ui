#version 330 core
in vec2 pui;in vec2 uv;out vec4 color;
uniform vec4 rect;uniform vec4 ink;uniform float radius;uniform int kind;uniform vec4 extra;
#include "geometry.glsl"
vec3 hsv(float h,float s,float v){vec3 rgb=clamp(abs(mod(h*6.+vec3(0,4,2),6.)-3.)-1.,0.,1.);return v*mix(vec3(1),rgb,s);}
void main(){float clipAlpha=contentCoverage(pui);if(kind==5){float a=ink.a*clipAlpha;color=vec4(hsv(extra.y,uv.x,1.-uv.y)*a,a);return;}vec2 p=pui-(rect.xy+rect.zw*.5);float d;
if(kind==4){vec2 a=pui-rect.xy,b=rect.zw;d=length(a-b*clamp(dot(a,b)/max(dot(b,b),.00001),0.,1.))-extra.x*.5;}
else if(kind==3){float r=min(rect.z,rect.w)*.5-extra.x*.5-1.;d=abs(length(p)-r)-extra.x*.5;
 if(extra.y<.9999){float angle=mod(atan(p.x,-p.y)/6.2831853-extra.z+2.,1.);if(angle>extra.y){vec2 a=vec2(sin(extra.z*6.2831853),-cos(extra.z*6.2831853))*r;vec2 b=vec2(sin((extra.z+extra.y)*6.2831853),-cos((extra.z+extra.y)*6.2831853))*r;d=min(length(p-a),length(p-b))-extra.x*.5;}}if(extra.y<=0.)discard;}
else{vec3 field=boxField(pui,rect);d=field.z;if(extra.x>0.)d=abs(d+extra.x*.5)-extra.x*.5;
 vec2 gradient=vec2(dot(field.xy,dFdx(pui)),dot(field.xy,dFdy(pui)));
 float alpha=min(coverageAt(d,gradient),clipAlpha)*ink.a;color=vec4(ink.rgb*alpha,alpha);return;}
vec2 gradient=vec2(dFdx(d),dFdy(d));float alpha=min(coverageAt(d,gradient),clipAlpha)*ink.a;color=vec4(ink.rgb*alpha,alpha);}
