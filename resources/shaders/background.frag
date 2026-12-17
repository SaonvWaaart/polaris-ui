#version 330 core
in vec2 uv;out vec4 color;
uniform vec4 backgroundColor,backgroundAccent;
uniform vec2 res;uniform float time,grid,palette;
void main(){
 vec2 p=uv;
 float wave=sin(p.x*3.8+p.y*2.1+time*.065)*.16+.48;
 float fold=exp(-pow((p.y-wave)*9.,2.));
 float roll=exp(-pow((p.y-(.27+.21*sin(p.x*3.2-time*.045)))*16.,2.));
 float base=.095+.11*p.y+.045*p.x+fold*.14-roll*.045;
 if(palette>.5)base=.91-.095*p.y-.055*fold+.035*roll;
 if(grid>.5){vec2 q=abs(fract(p*res/34.-.5)-.5)*34.;float line=1.-smoothstep(.45,1.25,min(q.x,q.y));base=mix(base,palette>.5?.27:.55,line*.40);}
 float shade=palette>.5?clamp((base-.76)/.18,0.,1.):clamp((base-.07)/.34,0.,1.);
 color=vec4(mix(backgroundColor.rgb,backgroundAccent.rgb,shade),1);
}
