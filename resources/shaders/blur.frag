#version 330 core
in vec2 uv;out vec4 color;uniform sampler2D src;uniform vec2 stepv;uniform float sigma;
void main(){if(sigma<.01){color=texture(src,uv);return;}float r=ceil(3.*sigma);float inv=.5/(sigma*sigma);vec4 sum=texture(src,uv);float total=1.;
for(int i=1;i<=64;i++){float f=float(i);if(f>r)break;float w=exp(-f*f*inv);vec2 d=stepv*f;sum+=(texture(src,uv+d)+texture(src,uv-d))*w;total+=2.*w;}color=sum/total;}
