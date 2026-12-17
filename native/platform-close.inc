JNIEXPORT void JNICALL Java_polaris_sdk_ui_render_NativeGpu_swap(JNIEnv *e,jclass c){if(!opened)return;
#ifdef _WIN32
    if(!SwapBuffers(hdc))fail_win(e,"SwapBuffers failed");
#else
    glXSwapBuffers_(display,drawable);
#endif
}
JNIEXPORT jstring JNICALL Java_polaris_sdk_ui_render_NativeGpu_rendererString(JNIEnv *e,jclass c){const char *s=(const char*)glGetString_(0x1F01);return (*e)->NewStringUTF(e,s?s:"unknown renderer");}
JNIEXPORT jstring JNICALL Java_polaris_sdk_ui_render_NativeGpu_contextInfo(JNIEnv *e,jclass c){const char *s=(const char*)glGetString_(0x1F02);return (*e)->NewStringUTF(e,s?s:"unknown OpenGL version");}
JNIEXPORT jint JNICALL Java_polaris_sdk_ui_render_NativeGpu_glError(JNIEnv *e,jclass c){return opened?(jint)glGetError_():0;}
JNIEXPORT void JNICALL Java_polaris_sdk_ui_render_NativeGpu_close(JNIEnv *e,jclass c){if(!retained_canvas&&!opened&&!resources_ready)return;if(resources_ready){destroy_resources();}

#ifdef _WIN32
    if(glrc){wglMakeCurrent_(0,0);wglDeleteContext_(glrc);glrc=0;}if(hdc){ReleaseDC(hwnd,hdc);hdc=0;}hwnd=0;
#else
    if(glrc){glXMakeCurrent_(display,0,0);glXDestroyContext_(display,glrc);glrc=0;}drawable=0;display=0;
#endif
    if(retained_canvas){(*e)->DeleteGlobalRef(e,retained_canvas);retained_canvas=0;}opened=0;tex_w=tex_h=0;
}
