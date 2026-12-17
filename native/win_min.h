#ifndef LG_WIN_MIN_H
#define LG_WIN_MIN_H
#define WIN_IMPORT __declspec(dllimport)
typedef void* HWND; typedef void* HDC; typedef void* HGLRC; typedef void* HMODULE; typedef unsigned long DWORD; typedef int BOOL;
typedef struct { long left,top,right,bottom; } RECT;
typedef struct {
    unsigned short nSize,nVersion; unsigned long dwFlags;
    unsigned char iPixelType,cColorBits,cRedBits,cRedShift,cGreenBits,cGreenShift,cBlueBits,cBlueShift,cAlphaBits,cAlphaShift;
    unsigned char cAccumBits,cAccumRedBits,cAccumGreenBits,cAccumBlueBits,cAccumAlphaBits,cDepthBits,cStencilBits,cAuxBuffers,iLayerType,bReserved;
    unsigned long dwLayerMask,dwVisibleMask,dwDamageMask;
} PIXELFORMATDESCRIPTOR;
typedef char lg_pfd_size_must_be_40[(sizeof(PIXELFORMATDESCRIPTOR)==40)?1:-1];
WIN_IMPORT HMODULE __stdcall LoadLibraryW(const unsigned short*);
WIN_IMPORT HMODULE __stdcall LoadLibraryExW(const unsigned short*,void*,DWORD);
WIN_IMPORT void* __stdcall GetProcAddress(HMODULE,const char*);
WIN_IMPORT DWORD __stdcall GetLastError(void);
WIN_IMPORT HWND __stdcall GetDesktopWindow(void);
WIN_IMPORT HDC __stdcall GetDC(HWND);
WIN_IMPORT int __stdcall ReleaseDC(HWND,HDC);
WIN_IMPORT BOOL __stdcall GetClientRect(HWND,RECT*);
WIN_IMPORT int __stdcall ChoosePixelFormat(HDC,const PIXELFORMATDESCRIPTOR*);
WIN_IMPORT BOOL __stdcall SetPixelFormat(HDC,int,const PIXELFORMATDESCRIPTOR*);
WIN_IMPORT int __stdcall GetPixelFormat(HDC);
WIN_IMPORT int __stdcall DescribePixelFormat(HDC,int,unsigned int,PIXELFORMATDESCRIPTOR*);
WIN_IMPORT BOOL __stdcall SwapBuffers(HDC);
#endif
