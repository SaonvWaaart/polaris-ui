#include <jni.h>
#include <jawt.h>
#include <stddef.h>
#include <stdint.h>
#ifdef _WIN32
#include "win_min.h"
#ifdef LG_NO_CRT
int _fltused=0;
#endif
typedef struct { HWND hwnd; HDC hdc; void *hpalette; } WinSurface;
static HMODULE gl_lib,jawt_lib; static HWND hwnd; static HDC hdc; static HGLRC glrc;
static HGLRC (__stdcall *wglCreateContext_)(HDC);
static BOOL (__stdcall *wglDeleteContext_)(HGLRC);
static BOOL (__stdcall *wglMakeCurrent_)(HDC,HGLRC);
static void* (__stdcall *wglGetProcAddress_)(const char*);
#else
#include <dlfcn.h>
#include <stdlib.h>
#include <X11/Xlib.h>
#include <X11/Xutil.h>
#include <jawt_md.h>
static void *gl_lib,*jawt_lib,*glrc; static Display *display; static Drawable drawable; static VisualID visual_id;
static void *(*glXCreateContext_)(Display*,XVisualInfo*,void*,int);
static void (*glXDestroyContext_)(Display*,void*);
static int (*glXMakeCurrent_)(Display*,Drawable,void*);
static void (*glXSwapBuffers_)(Display*,Drawable);
static void *(*glXGetProcAddress_)(const unsigned char*);
#endif

typedef unsigned int GLenum,GLuint,GLbitfield; typedef int GLint,GLsizei; typedef float GLfloat; typedef unsigned char GLboolean;
static JAWT awt; static jobject retained_canvas; static int opened,resources_ready;

static void fail(JNIEnv *e,const char *msg){
    if(!(*e)->ExceptionCheck(e)){jclass c=(*e)->FindClass(e,"java/lang/IllegalStateException");if(c){(*e)->ThrowNew(e,c,msg);(*e)->DeleteLocalRef(e,c);}}
}
#ifdef _WIN32
static char win_error_buf[160];
static void fail_win(JNIEnv *e,const char *stage){
    DWORD code=GetLastError(); int n=0; const char *p=stage; while(*p&&n<110)win_error_buf[n++]=*p++;
    p=" (GetLastError=0x"; while(*p&&n<130)win_error_buf[n++]=*p++;
    for(int shift=28;shift>=0;shift-=4){int v=(code>>shift)&15;win_error_buf[n++]=(char)(v<10?'0'+v:'A'+v-10);}
    win_error_buf[n++]=')';win_error_buf[n]=0;fail(e,win_error_buf);
}
#endif

static void *proc(const char *name){
#ifdef _WIN32
    void *p=wglGetProcAddress_?wglGetProcAddress_(name):0;
    if(!p||p==(void*)1||p==(void*)2||p==(void*)3||p==(void*)(intptr_t)-1)p=(void*)GetProcAddress(gl_lib,name);
    return p;
#else
    void *p=dlsym(gl_lib,name);return p?p:(glXGetProcAddress_?glXGetProcAddress_((const unsigned char*)name):0);
#endif
}

#define GLFUNCS(X) \
X(void,glActiveTexture,(GLenum)) X(void,glAttachShader,(GLuint,GLuint)) X(void,glBindFramebuffer,(GLenum,GLuint)) \
X(void,glBindTexture,(GLenum,GLuint)) X(void,glBindVertexArray,(GLuint)) X(void,glBlendEquationSeparate,(GLenum,GLenum)) \
X(void,glBlendFuncSeparate,(GLenum,GLenum,GLenum,GLenum)) X(void,glBlitFramebuffer,(GLint,GLint,GLint,GLint,GLint,GLint,GLint,GLint,GLbitfield,GLenum)) \
X(void,glCompileShader,(GLuint)) X(GLuint,glCreateProgram,(void)) X(GLuint,glCreateShader,(GLenum)) X(void,glDeleteFramebuffers,(GLsizei,const GLuint*)) \
X(void,glDeleteProgram,(GLuint)) X(void,glDeleteShader,(GLuint)) X(void,glDeleteTextures,(GLsizei,const GLuint*)) X(void,glDeleteVertexArrays,(GLsizei,const GLuint*)) \
X(void,glDisable,(GLenum)) X(void,glDrawArrays,(GLenum,GLint,GLsizei)) X(void,glDrawBuffer,(GLenum)) X(void,glEnable,(GLenum)) \
X(void,glFramebufferTexture2D,(GLenum,GLenum,GLenum,GLuint,GLint)) X(void,glGenFramebuffers,(GLsizei,GLuint*)) X(void,glGenTextures,(GLsizei,GLuint*)) \
X(void,glGenVertexArrays,(GLsizei,GLuint*)) X(GLenum,glCheckFramebufferStatus,(GLenum)) X(GLenum,glGetError,(void)) X(void,glGetIntegerv,(GLenum,GLint*)) \
X(void,glGetProgramInfoLog,(GLuint,GLsizei,GLsizei*,char*)) X(void,glGetProgramiv,(GLuint,GLenum,GLint*)) X(void,glGetShaderInfoLog,(GLuint,GLsizei,GLsizei*,char*)) \
X(void,glGetShaderiv,(GLuint,GLenum,GLint*)) X(const unsigned char*,glGetString,(GLenum)) X(GLint,glGetUniformLocation,(GLuint,const char*)) \
X(void,glLinkProgram,(GLuint)) X(void,glReadBuffer,(GLenum)) X(void,glShaderSource,(GLuint,GLsizei,const char* const*,const GLint*)) \
X(void,glTexImage2D,(GLenum,GLint,GLint,GLsizei,GLsizei,GLint,GLenum,GLenum,const void*)) X(void,glTexParameteri,(GLenum,GLenum,GLint)) \
X(void,glUniform4fv,(GLint,GLsizei,const GLfloat*)) \
X(void,glUniform1f,(GLint,GLfloat)) X(void,glUniform1i,(GLint,GLint)) X(void,glUniform2f,(GLint,GLfloat,GLfloat)) X(void,glUniform4f,(GLint,GLfloat,GLfloat,GLfloat,GLfloat)) \
X(void,glUseProgram,(GLuint)) X(void,glViewport,(GLint,GLint,GLsizei,GLsizei)) \
X(GLboolean,glIsEnabled,(GLenum)) X(void,glScissor,(GLint,GLint,GLsizei,GLsizei)) X(void,glGetIntegeri_v,(GLenum,GLuint,GLint*)) \
X(void,glColorMaski,(GLuint,GLboolean,GLboolean,GLboolean,GLboolean)) X(GLboolean,glIsEnabledi,(GLenum,GLuint)) X(void,glEnablei,(GLenum,GLuint)) X(void,glDisablei,(GLenum,GLuint)) \
X(void,glBindBuffer,(GLenum,GLuint)) X(void,glBindSampler,(GLuint,GLuint)) X(void,glPixelStorei,(GLenum,GLint)) X(void,glPolygonMode,(GLenum,GLenum)) \
X(void,glTexSubImage2D,(GLenum,GLint,GLint,GLint,GLsizei,GLsizei,GLenum,GLenum,const void*)) X(void,glReadPixels,(GLint,GLint,GLsizei,GLsizei,GLenum,GLenum,void*)) \
X(const unsigned char*,glGetStringi,(GLenum,GLuint))
#define DECL(ret,name,args) static ret (*name##_) args;
GLFUNCS(DECL)
#undef DECL
static int load_gl(JNIEnv *e){
#define LOAD(ret,name,args) name##_=(ret(*)args)proc(#name); if(!name##_){fail(e,"Missing OpenGL entry point: " #name);return 0;}
    GLFUNCS(LOAD)
#undef LOAD
    GLint major=0,minor=0;glGetIntegerv_(0x821B,&major);glGetIntegerv_(0x821C,&minor);
    if(major<3||(major==3&&minor<3)){fail(e,"The active driver exposes less than OpenGL 3.3. Update the GPU driver or use a machine with desktop OpenGL 3.3+.");return 0;}
    return 1;
}


#include "gpu.inc"
#include "platform-open.inc"
#include "commands.inc"
#include "platform-close.inc"
