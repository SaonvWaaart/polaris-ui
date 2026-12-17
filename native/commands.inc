JNIEXPORT jint JNICALL Java_polaris_sdk_ui_render_NativeGpu_protocolVersion(JNIEnv *e,jclass cls){return 24164;}
static float maxf(float a,float b){return a>b?a:b;}static float minf(float a,float b){return a<b?a:b;}
JNIEXPORT void JNICALL Java_polaris_sdk_ui_render_NativeGpu_attach(JNIEnv *e,jclass cls,jobjectArray shaders){
 if(opened){fail(e,"Only one GPU backend is supported per process.");return;}
#ifdef _WIN32
 gl_lib=LoadLibraryExW(L"opengl32.dll",0,0x800);if(!gl_lib){fail_win(e,"Load opengl32.dll failed");return;}wglGetProcAddress_=(void*)GetProcAddress(gl_lib,"wglGetProcAddress");
#else
 gl_lib=dlopen("libGL.so.1",RTLD_NOW|RTLD_GLOBAL);if(!gl_lib){fail(e,"libGL.so.1 not available");return;}glXGetProcAddress_=dlsym(gl_lib,"glXGetProcAddressARB");
#endif
 if(!load_gl(e))return;Guard saved;save_state(&saved);int success=init_resources(e,shaders);restore_state(&saved);if(success)opened=1;
}
JNIEXPORT void JNICALL Java_polaris_sdk_ui_render_NativeGpu_background(JNIEnv *e,jclass cls,jint width,jint height,jfloat time,jboolean grid,jboolean light,jint background,jint accent){if(!opened)return;Guard saved;save_state(&saved);prepare_state(&saved);glBindFramebuffer_(0x8CA9,0);glDrawBuffer_(0x0405);glViewport_(0,0,width,height);glUseProgram_(program_bg);glUniform2f_(bg_res,width,height);glUniform1f_(bg_time,time);glUniform1f_(bg_grid,grid?1:0);glUniform1f_(bg_palette,light?1:0);glUniform4f_(bg_color,((background>>16)&255)/255.f,((background>>8)&255)/255.f,(background&255)/255.f,1);glUniform4f_(bg_accent,((accent>>16)&255)/255.f,((accent>>8)&255)/255.f,(accent&255)/255.f,1);glDrawArrays_(4,0,3);restore_state(&saved);}
JNIEXPORT void JNICALL Java_polaris_sdk_ui_render_NativeGpu_submit(JNIEnv *e,jclass cls,jobject buffer,jint count,jint target,jint colorBuffer,jint width,jint height,jfloat uiWidth,jfloat uiHeight,jfloat sigma,jfloat mx,jfloat my){
 if(!opened){fail(e,"Renderer is not initialized");return;}float *commands=(*e)->GetDirectBufferAddress(e,buffer);jlong capacity=(*e)->GetDirectBufferCapacity(e,buffer);if(!commands||count<0||capacity<(jlong)count*64||width<1||height<1||uiWidth<=0||uiHeight<=0||sigma<0||sigma>32){fail(e,"Invalid draw buffer or framebuffer parameters");return;}
 // Validate the clip stream before touching any caller GL state.
 int checkedDepth=0;
 for(int i=0;i<count;i++){int k=(int)commands[i*64];if(k==10){if(++checkedDepth>32){fail(e,"Shaped clip depth exceeds 32");return;}}else if(k==11&&--checkedDepth<0){fail(e,"Unbalanced shaped clip pop");return;}}
 if(checkedDepth){fail(e,"Unbalanced shaped clip pushes");return;}
 Guard saved;save_state(&saved);GLint readRoute=0,drawRoutes[32],routeCount=0,samples=0;glBindFramebuffer_(0x8CA9,target);glGetIntegerv_(0x80A9,&samples);if(samples>0){restore_state(&saved);fail(e,"Resolve MSAA to a single-sample framebuffer before drawing UI");return;}
 glBindFramebuffer_(0x8CA8,target);glGetIntegerv_(0x0C02,&readRoute);glGetIntegerv_(0x8824,&routeCount);if(routeCount>32){restore_state(&saved);fail(e,"More than 32 draw buffers is not supported");return;}for(int i=0;i<routeCount;i++)glGetIntegerv_(0x8825+i,&drawRoutes[i]);
 prepare_state(&saved);if(!resize_textures(e,width,height)){restore_state(&saved);return;}GLuint blurred=snapshot(target,colorBuffer,width,height,sigma);
 GLuint active=0;float sx=width/uiWidth,sy=height/uiHeight;
 GLfloat clipRects[128],clipRadii[128],clipHandles[128],clipInfo[128];
 int clipDepth=0,clipRevision=1,uploadedRevision[3]={0,0,0};
 for(int i=0;i<count;i++){
  float *c=commands+i*64;int kind=(int)c[0];
  if(kind==10){int offset=clipDepth*4;for(int j=0;j<4;j++){clipRects[offset+j]=c[1+j];clipRadii[offset+j]=c[28+j];clipHandles[offset+j]=c[32+j];clipInfo[offset+j]=0;}clipInfo[offset]=c[44];clipInfo[offset+1]=c[27];clipDepth++;clipRevision++;continue;}
  if(kind==11){clipDepth--;clipRevision++;continue;}
  if(kind==9){blurred=snapshot(target,colorBuffer,width,height,sigma);active=0;continue;}
  float left=maxf(0,c[18]*sx),right=minf(width,(c[18]+c[20])*sx),top=maxf(0,c[19]*sy),bottom=minf(height,(c[19]+c[21])*sy);
  if(saved.enabled[3]){left=maxf(left,saved.scissor[0]);right=minf(right,saved.scissor[0]+saved.scissor[2]);top=maxf(top,height-saved.scissor[1]-saved.scissor[3]);bottom=minf(bottom,height-saved.scissor[1]);}
  if(right<=left||bottom<=top||c[9]<=0)continue;
  glEnable_(0x0C11);int l=(int)left,b=(int)(height-bottom),r=(int)(right+.999f),t=(int)(height-top+.999f);glScissor_(l,b,r-l,t-b);
  GLuint program=kind==0?program_glass:kind==2?program_text:program_shape;Uniforms *u=kind==0?&ug:kind==2?&ut:&us;
  if(active!=program){glUseProgram_(program);active=program;glUniform2f_(u->view,uiWidth,uiHeight);}
  int slot=kind==0?0:kind==2?1:2;
  if(uploadedRevision[slot]!=clipRevision){
   glUniform1i_(u->clipCount,clipDepth);
   if(clipDepth){glUniform4fv_(u->clipRects,clipDepth,clipRects);glUniform4fv_(u->clipRadii,clipDepth,clipRadii);glUniform4fv_(u->clipHandles,clipDepth,clipHandles);glUniform4fv_(u->clipInfo,clipDepth,clipInfo);}
   uploadedRevision[slot]=clipRevision;
  }
  glUniform4f_(u->rect,c[1],c[2],c[3],c[4]);glUniform1i_(u->kind,kind);glUniform4f_(u->extra,c[10],c[11],c[12],0);glUniform4f_(u->ink,c[6],c[7],c[8],c[9]);glUniform1f_(u->radius,c[5]);glUniform4f_(u->corners,c[28],c[29],c[30],c[31]);glUniform4f_(u->handles,c[32],c[33],c[34],c[35]);glUniform4f_(u->quality,c[27],c[44],c[45],0);
  if(kind==0){glActiveTexture_(0x84C0);glBindTexture_(0x0DE1,scene_tex);glActiveTexture_(0x84C1);glBindTexture_(0x0DE1,blurred);glUniform4f_(u->optics,c[23],c[26],sigma>.01f?c[22]:0,c[5]);glUniform4f_(u->material,c[25],c[24],0,0);glUniform4f_(u->pointer,mx,my,1,0);glUniform4f_(u->highlight,c[36],c[37],c[38],c[39]);glUniform4f_(u->shadow,c[40],c[41],c[42],c[43]);}
  else if(kind==2){union{float f;GLuint id;} tex;tex.f=c[17];glActiveTexture_(0x84C0);glBindTexture_(0x0DE1,tex.id);glUniform4f_(u->texrect,c[13],c[14],c[15],c[16]);}
  glDrawArrays_(4,0,6);
 }
 glBindFramebuffer_(0x8CA8,target);glReadBuffer_(readRoute);glBindFramebuffer_(0x8CA9,target);
 if(target==0)glDrawBuffer_(drawRoutes[0]);else {void(*drawbuffers)(GLsizei,const GLenum*)=(void*)proc("glDrawBuffers");if(drawbuffers)drawbuffers(routeCount,(const GLenum*)drawRoutes);}
 restore_state(&saved);
}
JNIEXPORT jint JNICALL Java_polaris_sdk_ui_render_NativeGpu_createTexture(JNIEnv *e,jclass cls,jint width,jint height){if(!opened||width<1||height<1){fail(e,"Invalid texture creation");return 0;}GLint active=0,texture=0,unpack=0;glGetIntegerv_(0x84E0,&active);glActiveTexture_(0x84C0);glGetIntegerv_(0x8069,&texture);glGetIntegerv_(0x88EF,&unpack);glBindBuffer_(0x88EC,0);GLuint id;glGenTextures_(1,&id);configure_tex(id,width,height);glBindTexture_(0x0DE1,texture);glBindBuffer_(0x88EC,unpack);glActiveTexture_(active);return id;}
JNIEXPORT void JNICALL Java_polaris_sdk_ui_render_NativeGpu_upload(JNIEnv *e,jclass cls,jint texture,jint x,jint y,jint width,jint height,jobject pixels){void *data=(*e)->GetDirectBufferAddress(e,pixels);jlong size=(*e)->GetDirectBufferCapacity(e,pixels);if(!data||width<1||height<1||size<(jlong)width*height*4){fail(e,"Invalid texture upload buffer");return;}
 GLint active=0,binding=0,unpack=0,align=0,row=0,skipx=0,skipy=0;glGetIntegerv_(0x84E0,&active);glActiveTexture_(0x84C0);glGetIntegerv_(0x8069,&binding);glGetIntegerv_(0x88EF,&unpack);glGetIntegerv_(0x0CF5,&align);glGetIntegerv_(0x0CF2,&row);glGetIntegerv_(0x0CF4,&skipx);glGetIntegerv_(0x0CF3,&skipy);glBindBuffer_(0x88EC,0);glPixelStorei_(0x0CF5,1);glPixelStorei_(0x0CF2,0);glPixelStorei_(0x0CF4,0);glPixelStorei_(0x0CF3,0);glBindTexture_(0x0DE1,texture);glTexSubImage2D_(0x0DE1,0,x,y,width,height,0x1908,0x1401,data);glBindTexture_(0x0DE1,binding);glBindBuffer_(0x88EC,unpack);glPixelStorei_(0x0CF5,align);glPixelStorei_(0x0CF2,row);glPixelStorei_(0x0CF4,skipx);glPixelStorei_(0x0CF3,skipy);glActiveTexture_(active);
}
JNIEXPORT void JNICALL Java_polaris_sdk_ui_render_NativeGpu_deleteTexture(JNIEnv *e,jclass cls,jint texture){GLuint t=texture;glDeleteTextures_(1,&t);}
JNIEXPORT void JNICALL Java_polaris_sdk_ui_render_NativeGpu_readPixels(JNIEnv *e,jclass cls,jint width,jint height,jobject pixels){void *data=(*e)->GetDirectBufferAddress(e,pixels);if(!data||(*e)->GetDirectBufferCapacity(e,pixels)<(jlong)width*height*4){fail(e,"Screenshot buffer is too small");return;}GLint read=0,pack=0,align=0;glGetIntegerv_(0x8CAA,&read);glGetIntegerv_(0x88ED,&pack);glGetIntegerv_(0x0D05,&align);glBindFramebuffer_(0x8CA8,0);glReadBuffer_(0x0405);glBindBuffer_(0x88EB,0);glPixelStorei_(0x0D05,1);glReadPixels_(0,0,width,height,0x1908,0x1401,data);glPixelStorei_(0x0D05,align);glBindBuffer_(0x88EB,pack);glBindFramebuffer_(0x8CA8,read);}
