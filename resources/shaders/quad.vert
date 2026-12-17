#version 330 core
uniform vec4 rect;uniform vec2 view;uniform int kind;uniform vec4 extra;
out vec2 pui;out vec2 uv;
const vec2 P[6]=vec2[6](vec2(0),vec2(1,0),vec2(0,1),vec2(0,1),vec2(1,0),vec2(1));
void main(){uv=P[gl_VertexID];vec2 pos=rect.xy,sz=rect.zw;float pad=2.;if(kind==4){pos=min(rect.xy,rect.xy+rect.zw);sz=abs(rect.zw);pad=max(2.,extra.x*.5+2.);}
pui=pos-vec2(pad)+uv*(sz+vec2(pad*2.));if(kind==2||kind==5)pui=rect.xy+uv*rect.zw;vec2 n=pui/view*2.-1.;gl_Position=vec4(n.x,-n.y,0,1);}
