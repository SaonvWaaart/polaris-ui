/* Shared OpenGL renderer. WGL/GLX context ownership lives in platform-open.inc. */
static GLuint vao,program_bg,program_blur,program_glass,program_shape,program_text;
static GLuint scene_tex,blur_a_tex,blur_b_tex,scene_fbo,blur_a_fbo,blur_b_fbo;
static int tex_w,tex_h,blur_w,blur_h;
static GLint bg_res,bg_time,bg_grid,bg_palette,bg_color,bg_accent,bl_src,bl_step,bl_sigma;
typedef struct {GLint rect,view,kind,extra,radius,ink,texrect,optics,material,pointer,corners,handles,quality,highlight,shadow,clipCount,clipRects,clipRadii,clipHandles,clipInfo;} Uniforms;
static Uniforms ug,us,ut;
static void (*blendFuncIndexed)(GLuint,GLenum,GLenum,GLenum,GLenum);
static void (*blendEquationIndexed)(GLuint,GLenum,GLenum);
static const GLenum caps[]={0x0B71,0x0B90,0x0B44,0x0C11,0x0BF2,0x8C89,0x809E,0x809F,0x80A0,0x8E51,0x8DB9};
typedef struct {
 GLint program,vao,draw,read,active,unpack,viewport[4],scissor[4],polygon[2],mask[4],texture[2],sampler[2];
 GLint blend[6];GLboolean enabled[11],blendEnabled,alphaTest,clips[32];GLint clipCount,compat;
} Guard;
static void save_state(Guard *g){
 glGetIntegerv_(0x8B8D,&g->program);glGetIntegerv_(0x85B5,&g->vao);glGetIntegerv_(0x8CA6,&g->draw);glGetIntegerv_(0x8CAA,&g->read);glGetIntegerv_(0x84E0,&g->active);glGetIntegerv_(0x88EF,&g->unpack);
 glGetIntegerv_(0x0BA2,g->viewport);glGetIntegerv_(0x0C10,g->scissor);glGetIntegerv_(0x0B40,g->polygon);glGetIntegeri_v_(0x0C23,0,g->mask);
 GLenum bs[]={0x80C9,0x80C8,0x80CB,0x80CA,0x8009,0x883D};for(int i=0;i<6;i++){if(blendFuncIndexed)glGetIntegeri_v_(bs[i],0,&g->blend[i]);else glGetIntegerv_(bs[i],&g->blend[i]);}g->blendEnabled=glIsEnabledi_(0x0BE2,0);
 for(int i=0;i<11;i++)g->enabled[i]=glIsEnabled_(caps[i]);glGetIntegerv_(0x0D32,&g->clipCount);if(g->clipCount>32)g->clipCount=32;for(int i=0;i<g->clipCount;i++)g->clips[i]=glIsEnabled_(0x3000+i);
 glGetIntegerv_(0x9126,&g->compat);g->compat=(g->compat&2)!=0;g->alphaTest=g->compat?glIsEnabled_(0x0BC0):0;
 for(int i=0;i<2;i++){glActiveTexture_(0x84C0+i);glGetIntegerv_(0x8069,&g->texture[i]);glGetIntegerv_(0x8919,&g->sampler[i]);}glActiveTexture_(g->active);
}
static void blend_functions(GLint a,GLint b,GLint c,GLint d,GLint e,GLint f){if(blendFuncIndexed){blendFuncIndexed(0,a,b,c,d);blendEquationIndexed(0,e,f);}else{glBlendFuncSeparate_(a,b,c,d);glBlendEquationSeparate_(e,f);}}
static void prepare_state(const Guard *g){for(int i=0;i<11;i++)glDisable_(caps[i]);for(int i=0;i<g->clipCount;i++)glDisable_(0x3000+i);if(g->compat)glDisable_(0x0BC0);glDisablei_(0x0BE2,0);glColorMaski_(0,1,1,1,1);glPolygonMode_(0x0408,0x1B02);glBindBuffer_(0x88EC,0);glBindSampler_(0,0);glBindSampler_(1,0);glBindVertexArray_(vao);}
static void restore_state(const Guard *g){
 glUseProgram_(g->program);glBindVertexArray_(g->vao);glBindFramebuffer_(0x8CA9,g->draw);glBindFramebuffer_(0x8CA8,g->read);glViewport_(g->viewport[0],g->viewport[1],g->viewport[2],g->viewport[3]);glScissor_(g->scissor[0],g->scissor[1],g->scissor[2],g->scissor[3]);
 if(g->polygon[0]==g->polygon[1])glPolygonMode_(0x0408,g->polygon[0]);else{glPolygonMode_(0x0404,g->polygon[0]);glPolygonMode_(0x0405,g->polygon[1]);}glColorMaski_(0,g->mask[0]!=0,g->mask[1]!=0,g->mask[2]!=0,g->mask[3]!=0);
 blend_functions(g->blend[0],g->blend[1],g->blend[2],g->blend[3],g->blend[4],g->blend[5]);if(g->blendEnabled)glEnablei_(0x0BE2,0);else glDisablei_(0x0BE2,0);
 for(int i=0;i<11;i++){if(g->enabled[i])glEnable_(caps[i]);else glDisable_(caps[i]);}for(int i=0;i<g->clipCount;i++){if(g->clips[i])glEnable_(0x3000+i);else glDisable_(0x3000+i);}if(g->compat){if(g->alphaTest)glEnable_(0x0BC0);else glDisable_(0x0BC0);}
 for(int i=0;i<2;i++){glActiveTexture_(0x84C0+i);glBindTexture_(0x0DE1,g->texture[i]);glBindSampler_(i,g->sampler[i]);}glActiveTexture_(g->active);glBindBuffer_(0x88EC,g->unpack);
}
static int equal_text(const char *a,const char *b){while(*a&&*a==*b){a++;b++;}return *a==*b;}
static GLuint compile_shader(JNIEnv *e,GLenum type,const char *src){GLuint s=glCreateShader_(type);glShaderSource_(s,1,&src,0);glCompileShader_(s);GLint ok=0;glGetShaderiv_(s,0x8B81,&ok);if(!ok){char log[2048];GLsizei n=0;glGetShaderInfoLog_(s,2047,&n,log);log[n<2047?n:2047]=0;glDeleteShader_(s);fail(e,log);return 0;}return s;}
static GLuint make_program(JNIEnv *e,const char *vs,const char *fs){GLuint a=compile_shader(e,0x8B31,vs);if(!a)return 0;GLuint b=compile_shader(e,0x8B30,fs);if(!b){glDeleteShader_(a);return 0;}GLuint p=glCreateProgram_();glAttachShader_(p,a);glAttachShader_(p,b);glLinkProgram_(p);GLint ok=0;glGetProgramiv_(p,0x8B82,&ok);glDeleteShader_(a);glDeleteShader_(b);if(!ok){char log[2048];GLsizei n=0;glGetProgramInfoLog_(p,2047,&n,log);log[n<2047?n:2047]=0;glDeleteProgram_(p);fail(e,log);return 0;}return p;}
static Uniforms locations(GLuint program){Uniforms u;u.rect=glGetUniformLocation_(program,"rect");u.view=glGetUniformLocation_(program,"view");u.kind=glGetUniformLocation_(program,"kind");u.extra=glGetUniformLocation_(program,"extra");u.radius=glGetUniformLocation_(program,"radius");u.ink=glGetUniformLocation_(program,"ink");u.texrect=glGetUniformLocation_(program,"texRect");u.optics=glGetUniformLocation_(program,"optics");u.material=glGetUniformLocation_(program,"material");u.pointer=glGetUniformLocation_(program,"pointerv");u.corners=glGetUniformLocation_(program,"cornerRadii");u.handles=glGetUniformLocation_(program,"cornerHandles");u.quality=glGetUniformLocation_(program,"quality");u.highlight=glGetUniformLocation_(program,"highlightColor");u.shadow=glGetUniformLocation_(program,"shadowColor");
 u.clipCount=glGetUniformLocation_(program,"shapeClipCount");u.clipRects=glGetUniformLocation_(program,"shapeClipRects[0]");u.clipRadii=glGetUniformLocation_(program,"shapeClipRadii[0]");u.clipHandles=glGetUniformLocation_(program,"shapeClipHandles[0]");u.clipInfo=glGetUniformLocation_(program,"shapeClipInfo[0]");return u;}
static int init_resources(JNIEnv *e,jobjectArray source){
 if((*e)->GetArrayLength(e,source)!=7){fail(e,"Seven shader sources are required.");return 0;}
 jstring strings[7];const char *src[7];for(int i=0;i<7;i++){strings[i]=(jstring)(*e)->GetObjectArrayElement(e,source,i);src[i]=(*e)->GetStringUTFChars(e,strings[i],0);}
 resources_ready=1;glGenVertexArrays_(1,&vao);
 program_bg=make_program(e,src[0],src[1]);program_blur=make_program(e,src[0],src[2]);program_glass=make_program(e,src[3],src[4]);program_shape=make_program(e,src[3],src[5]);program_text=make_program(e,src[3],src[6]);
 for(int i=0;i<7;i++){(*e)->ReleaseStringUTFChars(e,strings[i],src[i]);(*e)->DeleteLocalRef(e,strings[i]);}
 if(!program_bg||!program_blur||!program_glass||!program_shape||!program_text)return 0;
 bg_res=glGetUniformLocation_(program_bg,"res");bg_time=glGetUniformLocation_(program_bg,"time");bg_grid=glGetUniformLocation_(program_bg,"grid");bg_palette=glGetUniformLocation_(program_bg,"palette");bg_color=glGetUniformLocation_(program_bg,"backgroundColor");bg_accent=glGetUniformLocation_(program_bg,"backgroundAccent");
 bl_src=glGetUniformLocation_(program_blur,"src");bl_step=glGetUniformLocation_(program_blur,"stepv");bl_sigma=glGetUniformLocation_(program_blur,"sigma");glUseProgram_(program_blur);glUniform1i_(bl_src,0);
 ug=locations(program_glass);us=locations(program_shape);ut=locations(program_text);glUseProgram_(program_glass);glUniform1i_(glGetUniformLocation_(program_glass,"sharpTex"),0);glUniform1i_(glGetUniformLocation_(program_glass,"blurTex"),1);glUseProgram_(program_text);glUniform1i_(glGetUniformLocation_(program_text,"atlas"),0);
 glGenTextures_(1,&scene_tex);glGenTextures_(1,&blur_a_tex);glGenTextures_(1,&blur_b_tex);glGenFramebuffers_(1,&scene_fbo);glGenFramebuffers_(1,&blur_a_fbo);glGenFramebuffers_(1,&blur_b_fbo);
 GLint major=0,count=0;glGetIntegerv_(0x821B,&major);glGetIntegerv_(0x821D,&count);int indexed=major>=4;for(int i=0;i<count&&!indexed;i++)indexed=equal_text((const char*)glGetStringi_(0x1F03,i),"GL_ARB_draw_buffers_blend");
 if(indexed){blendFuncIndexed=(void*)proc("glBlendFuncSeparatei");blendEquationIndexed=(void*)proc("glBlendEquationSeparatei");if(!blendFuncIndexed||!blendEquationIndexed){blendFuncIndexed=(void*)proc("glBlendFuncSeparateiARB");blendEquationIndexed=(void*)proc("glBlendEquationSeparateiARB");}if(!blendEquationIndexed)blendFuncIndexed=0;}
 return 1;
}
static void configure_tex(GLuint t,int w,int h){glBindTexture_(0x0DE1,t);glTexParameteri_(0x0DE1,0x2801,0x2601);glTexParameteri_(0x0DE1,0x2800,0x2601);glTexParameteri_(0x0DE1,0x2802,0x812F);glTexParameteri_(0x0DE1,0x2803,0x812F);glTexImage2D_(0x0DE1,0,0x8058,w,h,0,0x1908,0x1401,0);}
static int attach_fbo(JNIEnv *e,GLuint fbo,GLuint tex){glBindFramebuffer_(0x8CA9,fbo);glFramebufferTexture2D_(0x8CA9,0x8CE0,0x0DE1,tex,0);glDrawBuffer_(0x8CE0);if(glCheckFramebufferStatus_(0x8CA9)!=0x8CD5){fail(e,"Internal LiquidGlass framebuffer is incomplete.");return 0;}return 1;}
static int resize_textures(JNIEnv *e,int w,int h){if(w==tex_w&&h==tex_h)return 1;GLint limit=0;glGetIntegerv_(0x0D33,&limit);if(w>limit||h>limit){fail(e,"Framebuffer exceeds GL_MAX_TEXTURE_SIZE");return 0;}int bw=(w+1)/2,bh=(h+1)/2;glActiveTexture_(0x84C0);configure_tex(scene_tex,w,h);if(!attach_fbo(e,scene_fbo,scene_tex))return 0;configure_tex(blur_a_tex,bw,bh);if(!attach_fbo(e,blur_a_fbo,blur_a_tex))return 0;configure_tex(blur_b_tex,bw,bh);if(!attach_fbo(e,blur_b_fbo,blur_b_tex))return 0;tex_w=w;tex_h=h;blur_w=bw;blur_h=bh;return 1;}
static void blur_pass(GLuint input,GLuint fbo,float dx,float dy,float sigma){glBindFramebuffer_(0x8CA9,fbo);glViewport_(0,0,blur_w,blur_h);glActiveTexture_(0x84C0);glBindTexture_(0x0DE1,input);glUseProgram_(program_blur);glUniform2f_(bl_step,dx,dy);glUniform1f_(bl_sigma,sigma);glDrawArrays_(4,0,3);}
static GLuint snapshot(GLuint target,GLenum buffer,int w,int h,float sigma){
 glDisable_(0x0C11);glDisablei_(0x0BE2,0);glBindFramebuffer_(0x8CA8,target);glReadBuffer_(buffer);glBindFramebuffer_(0x8CA9,scene_fbo);glBlitFramebuffer_(0,0,w,h,0,0,w,h,0x4000,0x2600);GLuint blurred=scene_tex;
 if(sigma>.01f){glBindFramebuffer_(0x8CA8,scene_fbo);glReadBuffer_(0x8CE0);glBindFramebuffer_(0x8CA9,blur_a_fbo);glBlitFramebuffer_(0,0,w,h,0,0,blur_w,blur_h,0x4000,0x2601);blur_pass(blur_a_tex,blur_b_fbo,1.f/blur_w,0,sigma*((float)blur_w/w));blur_pass(blur_b_tex,blur_a_fbo,0,1.f/blur_h,sigma*((float)blur_h/h));blurred=blur_a_tex;}
 glBindFramebuffer_(0x8CA9,target);glDrawBuffer_(buffer);glViewport_(0,0,w,h);glEnablei_(0x0BE2,0);blend_functions(1,0x0303,1,0x0303,0x8006,0x8006);return blurred;
}
static void destroy_resources(void){glDeleteFramebuffers_(1,&scene_fbo);glDeleteFramebuffers_(1,&blur_a_fbo);glDeleteFramebuffers_(1,&blur_b_fbo);glDeleteTextures_(1,&scene_tex);glDeleteTextures_(1,&blur_a_tex);glDeleteTextures_(1,&blur_b_tex);glDeleteProgram_(program_bg);glDeleteProgram_(program_blur);glDeleteProgram_(program_glass);glDeleteProgram_(program_shape);glDeleteProgram_(program_text);glDeleteVertexArrays_(1,&vao);resources_ready=0;vao=0;program_bg=program_blur=program_glass=program_shape=program_text=0;scene_tex=blur_a_tex=blur_b_tex=scene_fbo=blur_a_fbo=blur_b_fbo=0;tex_w=tex_h=0;blendFuncIndexed=0;blendEquationIndexed=0;}
