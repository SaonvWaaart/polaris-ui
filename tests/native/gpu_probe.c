/* Test-only host-owned EGL context. Not included in the published JARs. */
#include <jni.h>
#include <dlfcn.h>
#include <stdlib.h>
#include <stdint.h>
#include <stdio.h>
static void *E,*G,*display,*surface,*context;static void *(*getProc)(const char*);
static unsigned int fbo,tex,vao,sampler,pbo,multisample,renderbuffer;static int W,H;
static void *proc(const char *n){void *p=dlsym(G,n);return p?p:getProc(n);}
#define CALL(ret,n,args) ((ret(*)args)proc(#n))
static void fail(JNIEnv *e,const char *s){(*e)->ThrowNew(e,(*e)->FindClass(e,"java/lang/IllegalStateException"),s);}
JNIEXPORT jint JNICALL Java_GpuTest_init(JNIEnv *e,jclass c,jint w,jint h){
 E=dlopen("libEGL.so.1",RTLD_NOW|RTLD_GLOBAL);G=dlopen("libGL.so.1",RTLD_NOW|RTLD_GLOBAL);if(!E||!G){fail(e,"EGL/GL missing");return 0;}getProc=dlsym(E,"eglGetProcAddress");
 void *(*platform)(unsigned int,void*,const int*)=getProc("eglGetPlatformDisplayEXT");display=platform(0x31DD,0,0);int major,minor;
 if(!((unsigned int(*)(void*,int*,int*))dlsym(E,"eglInitialize"))(display,&major,&minor)){fail(e,"eglInitialize failed");return 0;}
 ((unsigned int(*)(unsigned int))dlsym(E,"eglBindAPI"))(0x30A2);
 int configAttrs[]={0x3033,1,0x3040,8,0x3024,8,0x3023,8,0x3022,8,0x3021,8,0x3038};void *config;int count;
 if(!((unsigned int(*)(void*,const int*,void**,int,int*))dlsym(E,"eglChooseConfig"))(display,configAttrs,&config,1,&count)||!count){fail(e,"No EGL config");return 0;}
 int pb[]={0x3057,w,0x3056,h,0x3038},ca[]={0x3098,3,0x30FB,3,0x30FD,1,0x3038};
 surface=((void*(*)(void*,void*,const int*))dlsym(E,"eglCreatePbufferSurface"))(display,config,pb);
 context=((void*(*)(void*,void*,void*,const int*))dlsym(E,"eglCreateContext"))(display,config,0,ca);
 if(!context||!((unsigned int(*)(void*,void*,void*,void*))dlsym(E,"eglMakeCurrent"))(display,surface,surface,context)){fail(e,"EGL context failed");return 0;}
 W=w;H=h;CALL(void,glGenTextures,(int,unsigned int*))(1,&tex);CALL(void,glBindTexture,(unsigned int,unsigned int))(0x0DE1,tex);
 CALL(void,glTexParameteri,(unsigned int,unsigned int,int))(0x0DE1,0x2801,0x2601);CALL(void,glTexParameteri,(unsigned int,unsigned int,int))(0x0DE1,0x2800,0x2601);
 CALL(void,glTexImage2D,(unsigned int,int,int,int,int,int,unsigned int,unsigned int,const void*))(0x0DE1,0,0x8058,w,h,0,0x1908,0x1401,0);
 CALL(void,glGenFramebuffers,(int,unsigned int*))(1,&fbo);CALL(void,glBindFramebuffer,(unsigned int,unsigned int))(0x8D40,fbo);
 CALL(void,glFramebufferTexture2D,(unsigned int,unsigned int,unsigned int,unsigned int,int))(0x8D40,0x8CE0,0x0DE1,tex,0);
 CALL(void,glGenVertexArrays,(int,unsigned int*))(1,&vao);CALL(void,glGenSamplers,(int,unsigned int*))(1,&sampler);CALL(void,glGenBuffers,(int,unsigned int*))(1,&pbo);
 return fbo;
}
JNIEXPORT void JNICALL Java_GpuTest_pattern(JNIEnv *e,jclass c,jint mode){
 CALL(void,glBindBuffer,(unsigned int,unsigned int))(0x88EC,0);CALL(void,glActiveTexture,(unsigned int))(0x84C0);CALL(void,glBindTexture,(unsigned int,unsigned int))(0x0DE1,tex);
 unsigned char *data=malloc((size_t)W*H*4);for(int y=0;y<H;y++)for(int x=0;x<W;x++){int i=(y*W+x)*4;unsigned char v=((x/5+y/5)&1)?230:25;data[i]=mode==0?v:20;data[i+1]=mode==0?v:40;data[i+2]=mode==0?v:70;data[i+3]=255;}
 CALL(void,glTexSubImage2D,(unsigned int,int,int,int,int,int,unsigned int,unsigned int,const void*))(0x0DE1,0,0,0,W,H,0x1908,0x1401,data);free(data);
 CALL(void,glBindFramebuffer,(unsigned int,unsigned int))(0x8D40,fbo);CALL(void,glDrawBuffer,(unsigned int))(0x8CE0);CALL(void,glReadBuffer,(unsigned int))(0x8CE0);
 CALL(void,glViewport,(int,int,int,int))(0,0,W,H);unsigned int caps[]={0x0C11,0x0BE2,0x0B71,0x0B44,0x8C89,0x3000,0x8DB9};for(int i=0;i<7;i++)CALL(void,glDisable,(unsigned int))(caps[i]);
 CALL(void,glColorMaski,(unsigned int,unsigned char,unsigned char,unsigned char,unsigned char))(0,1,1,1,1);CALL(void,glBindSampler,(unsigned int,unsigned int))(0,0);CALL(void,glBindSampler,(unsigned int,unsigned int))(1,0);
}
JNIEXPORT void JNICALL Java_GpuTest_read(JNIEnv *e,jclass c,jobject buffer){CALL(void,glBindFramebuffer,(unsigned int,unsigned int))(0x8CA8,fbo);CALL(void,glReadBuffer,(unsigned int))(0x8CE0);CALL(void,glReadPixels,(int,int,int,int,unsigned int,unsigned int,void*))(0,0,W,H,0x1908,0x1401,(*e)->GetDirectBufferAddress(e,buffer));}
JNIEXPORT void JNICALL Java_GpuTest_sentinel(JNIEnv *e,jclass c){
 CALL(void,glUseProgram,(unsigned int))(0);CALL(void,glBindVertexArray,(unsigned int))(vao);CALL(void,glBindFramebuffer,(unsigned int,unsigned int))(0x8CA8,0);CALL(void,glBindFramebuffer,(unsigned int,unsigned int))(0x8CA9,0);
 CALL(void,glViewport,(int,int,int,int))(13,17,391,273);CALL(void,glScissor,(int,int,int,int))(5,6,W-10,H-12);
 unsigned int caps[]={0x0C11,0x0BE2,0x0B71,0x0B44,0x8C89,0x3000,0x8DB9};for(int i=0;i<7;i++)CALL(void,glEnable,(unsigned int))(caps[i]);
 CALL(void,glColorMaski,(unsigned int,unsigned char,unsigned char,unsigned char,unsigned char))(0,1,0,1,0);
 CALL(void,glBlendFuncSeparate,(unsigned int,unsigned int,unsigned int,unsigned int))(0x0302,1,1,0);CALL(void,glBlendEquationSeparate,(unsigned int,unsigned int))(0x800A,0x8006);
 CALL(void,glBindBuffer,(unsigned int,unsigned int))(0x88EC,pbo);CALL(void,glActiveTexture,(unsigned int))(0x84C0);CALL(void,glBindTexture,(unsigned int,unsigned int))(0x0DE1,tex);CALL(void,glBindSampler,(unsigned int,unsigned int))(0,sampler);
 CALL(void,glActiveTexture,(unsigned int))(0x84C1);CALL(void,glBindTexture,(unsigned int,unsigned int))(0x0DE1,tex);CALL(void,glBindSampler,(unsigned int,unsigned int))(1,sampler);CALL(void,glActiveTexture,(unsigned int))(0x84C5);
}
JNIEXPORT jintArray JNICALL Java_GpuTest_state(JNIEnv *e,jclass c){
 int result[80],n=0;unsigned int fields[]={0x8B8D,0x85B5,0x8CAA,0x8CA6,0x84E0,0x88EF,0x80C9,0x80C8,0x80CB,0x80CA,0x8009,0x883D};
 for(int i=0;i<12;i++)CALL(void,glGetIntegerv,(unsigned int,int*))(fields[i],&result[n++]);
 CALL(void,glGetIntegerv,(unsigned int,int*))(0x0BA2,result+n);n+=4;CALL(void,glGetIntegerv,(unsigned int,int*))(0x0C10,result+n);n+=4;CALL(void,glGetIntegeri_v,(unsigned int,unsigned int,int*))(0x0C23,0,result+n);n+=4;
 unsigned int caps[]={0x0C11,0x0BE2,0x0B71,0x0B44,0x8C89,0x3000,0x8DB9};for(int i=0;i<7;i++)result[n++]=CALL(unsigned char,glIsEnabled,(unsigned int))(caps[i]);int active=0;CALL(void,glGetIntegerv,(unsigned int,int*))(0x84E0,&active);
 for(int i=0;i<2;i++){CALL(void,glActiveTexture,(unsigned int))(0x84C0+i);CALL(void,glGetIntegerv,(unsigned int,int*))(0x8069,&result[n++]);CALL(void,glGetIntegerv,(unsigned int,int*))(0x8919,&result[n++]);}CALL(void,glActiveTexture,(unsigned int))(active);
 jintArray out=(*e)->NewIntArray(e,n);(*e)->SetIntArrayRegion(e,out,0,n,result);return out;
}
JNIEXPORT jint JNICALL Java_GpuTest_msaa(JNIEnv *e,jclass c){CALL(void,glGenFramebuffers,(int,unsigned int*))(1,&multisample);CALL(void,glBindFramebuffer,(unsigned int,unsigned int))(0x8D40,multisample);CALL(void,glGenRenderbuffers,(int,unsigned int*))(1,&renderbuffer);CALL(void,glBindRenderbuffer,(unsigned int,unsigned int))(0x8D41,renderbuffer);CALL(void,glRenderbufferStorageMultisample,(unsigned int,int,unsigned int,int,int))(0x8D41,4,0x8058,W,H);CALL(void,glFramebufferRenderbuffer,(unsigned int,unsigned int,unsigned int,unsigned int))(0x8D40,0x8CE0,0x8D41,renderbuffer);return multisample;}
JNIEXPORT jint JNICALL Java_GpuTest_glError(JNIEnv *e,jclass c){return CALL(unsigned int,glGetError,(void))();}
JNIEXPORT void JNICALL Java_GpuTest_shutdown(JNIEnv *e,jclass c){
 ((unsigned int(*)(void*,void*,void*,void*))dlsym(E,"eglMakeCurrent"))(display,0,0,0);((unsigned int(*)(void*,void*))dlsym(E,"eglDestroyContext"))(display,context);((unsigned int(*)(void*,void*))dlsym(E,"eglDestroySurface"))(display,surface);((unsigned int(*)(void*))dlsym(E,"eglTerminate"))(display);
}
