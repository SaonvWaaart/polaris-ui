// Shared by glass and filled/stroked geometry. The same contour drives all highlights.
// One cubic per corner + four straight sides. No CPU tessellation or distance bitmap.
uniform vec4 cornerRadii,cornerHandles;
uniform vec4 quality; // x = OFF / ANALYTIC / HIGH, y = cubic, z = contrast
vec2 cubicPoint(float t,float r,float k){
 float u=1.0-t;
 return vec2(3.0*u*t*t*(1.0-k)+t*t*t,u*u*u+3.0*u*u*t*(1.0-k))*r;
}
vec2 cubicDerivative(float t,float r,float k){
 float u=1.0-t;
 return 3.0*r*vec2(2.0*u*t*(1.0-k)+t*t*k,-u*u*k-2.0*u*t*(1.0-k));
}
float cubicDistance2(vec2 q,float t,float r,float k){vec2 delta=cubicPoint(t,r,k)-q;return dot(delta,delta);}
// A bounded coarse bracket followed by a deterministic golden-section nearest-point search.
// This is a numerical distance to the cubic, not a renamed circular/superellipse SDF.
vec3 cubicCorner(vec2 q,float r,float k){
 float bestT=0.0,bestD=cubicDistance2(q,0.0,r,k);
 for(int i=1;i<=8;i++){float t=float(i)*0.125,d=cubicDistance2(q,t,r,k);if(d<bestD){bestD=d;bestT=t;}}
 float lo=max(0.0,bestT-.125),hi=min(1.0,bestT+.125);
 float a=mix(lo,hi,.38196601125),b=mix(lo,hi,.61803398875);
 float fa=cubicDistance2(q,a,r,k),fb=cubicDistance2(q,b,r,k);
 for(int i=0;i<14;i++){
  if(fa<fb){hi=b;b=a;fb=fa;a=mix(lo,hi,.38196601125);fa=cubicDistance2(q,a,r,k);}
  else{lo=a;a=b;fa=fb;b=mix(lo,hi,.61803398875);fb=cubicDistance2(q,b,r,k);}
 }
 float t=(lo+hi)*.5,d=cubicDistance2(q,t,r,k);
 if(d>bestD){t=bestT;d=bestD;}
 vec2 point=cubicPoint(t,r,k),tangent=cubicDerivative(t,r,k),outward=normalize(vec2(tangent.y,-tangent.x));
 vec2 delta=q-point;float side=dot(delta,outward)>=0.0?1.0:-1.0;
 float distance=sqrt(max(d,0.0));
 vec2 normal=distance>1e-5?side*delta/distance:outward;
 return vec3(normal,side*distance);
}
vec3 boxFieldProfile(vec2 point,vec4 box,vec4 cornerRadii,vec4 cornerHandles,float cubic){
 vec2 halfSize=box.zw*.5,local=point-box.xy-halfSize;
 bool right=local.x>=0.0,bottom=local.y>=0.0;
 int index=bottom?(right?2:3):(right?1:0);
 float radius=clamp(cornerRadii[index],0.0,min(halfSize.x,halfSize.y));
 vec2 inward=halfSize-abs(local),orientation=mix(vec2(1.0),vec2(-1.0),step(vec2(0.0),local));
 if(cubic>.5 && radius>1e-5 && inward.x<radius && inward.y<radius){
  vec3 field=cubicCorner(inward,radius,clamp(cornerHandles[index],.55228475,1.0));
  return vec3(field.xy*orientation,field.z);
 }
 // In cubic mode, non-corner regions are exact straight sides. Circular mode preserves circles/capsules.
 float rr=cubic>.5?0.0:radius;
 vec2 q=abs(local)-halfSize+rr,o=max(q,vec2(0));
 float d=length(o)+min(max(q.x,q.y),0.0)-rr;
 vec2 n=dot(o,o)>1e-9?normalize(o):(q.x>q.y?vec2(1,0):vec2(0,1));
 n*=mix(vec2(-1),vec2(1),step(vec2(0),local));
 return vec3(n,d);
}
vec3 boxField(vec2 point,vec4 box){return boxFieldProfile(point,box,cornerRadii,cornerHandles,quality.y);}
float coverageMode(float d,vec2 gradient,float mode){
 if(mode<.5)return d<=0.0?1.0:0.0;
 if(mode<1.5){float width=max(abs(gradient.x)+abs(gradient.y),1e-5);return clamp(.5-d/width,0.0,1.0);}
 float width=max(length(gradient)*.80,1e-5);
 vec2 o=gradient*.25;
 return .25*(clamp(.5-(d+o.x+o.y)/width,0.0,1.0)+clamp(.5-(d+o.x-o.y)/width,0.0,1.0)
            +clamp(.5-(d-o.x+o.y)/width,0.0,1.0)+clamp(.5-(d-o.x-o.y)/width,0.0,1.0));
}

float coverageAt(float d,vec2 gradient){return coverageMode(d,gradient,quality.x);}
// Logical clip shapes are uploaded as push/pop commands, never baked into CPU masks.
// The same cubic distance function drives the visible surface and its content clip.
uniform int shapeClipCount;
uniform vec4 shapeClipRects[32],shapeClipRadii[32],shapeClipHandles[32],shapeClipInfo[32];
float contentCoverage(vec2 point){
 vec2 dx=dFdx(point),dy=dFdy(point);float result=1.0;
 for(int i=0;i<32;i++){
  if(i>=shapeClipCount)break;
  if(shapeClipRects[i].z<=0.0||shapeClipRects[i].w<=0.0)return 0.0;
  vec3 f=boxFieldProfile(point,shapeClipRects[i],shapeClipRadii[i],shapeClipHandles[i],shapeClipInfo[i].x);
  vec2 gradient=vec2(dot(f.xy,dx),dot(f.xy,dy));
  result=min(result,coverageMode(f.z,gradient,shapeClipInfo[i].y));
 }
 return result;
}
