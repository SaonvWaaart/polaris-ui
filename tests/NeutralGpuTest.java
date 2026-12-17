import polaris.sdk.ui.*;
import polaris.sdk.ui.render.*;
import java.util.*;

/** Actual shader readback tests for contour alignment, bounded glare and stronger blur. */
public final class NeutralGpuTest {
 static NativeBackend backend;static NativePainter painter;static int fbo,checks;
 static void ok(boolean b,String text){if(!b)throw new AssertionError(text);if(GpuTest.glError()!=0)throw new AssertionError("GL error: "+text);System.out.println("PASS NEUTRAL GPU "+(++checks)+": "+text);}
 static byte[] material(Theme t,float x,float y,float w,float h,float radius,float mx,float my,float scale){
  GpuTest.pattern(1);painter.begin(GpuTest.W/scale,GpuTest.H/scale);
  painter.fill(0,0,GpuTest.W/scale,GpuTest.H/scale,0,0xff606060);painter.backdrop();
  painter.glass(x/scale,y/scale,w/scale,h/scale,radius/scale,t,t.blur);
  painter.flush(fbo,0x8CE0,GpuTest.W,GpuTest.H,t.sigma,mx/scale,my/scale);backend.checkError();return GpuTest.pixels();
 }
 static int diff(byte[] a,byte[] b,int x,int y){return GpuTest.value(a,x,y,0)-GpuTest.value(b,x,y,0);}
 static byte[] checker(Theme theme){
  GpuTest.pattern(0);painter.begin(GpuTest.W,GpuTest.H);painter.glass(30,30,570,410,18,theme,theme.blur);
  painter.flush(fbo,0x8CE0,GpuTest.W,GpuTest.H,theme.sigma,70,80);backend.checkError();return GpuTest.pixels();
 }
 public static void main(String[] args)throws Exception{
  fbo=GpuTest.init(GpuTest.W,GpuTest.H);
  try{
   backend=NativeBackend.attachCurrentContext();painter=new NativePainter(backend);
   Theme lit=Theme.dark();lit.sigma=0;lit.refraction=0;lit.blur=0;
   Theme plain=lit.copy();plain.shine=0;
   byte[] base=material(plain,100,90,200,150,18,20,20,1),a=material(lit,100,90,200,150,18,20,20,1);
   int maxGain=0,maxPixel=0,chroma=0;
   for(int y=70;y<260;y++)for(int x=80;x<320;x++){
    maxGain=Math.max(maxGain,diff(a,base,x,y));maxPixel=Math.max(maxPixel,GpuTest.value(a,x,y,0));
    chroma=Math.max(chroma,Math.abs(GpuTest.value(a,x,y,0)-GpuTest.value(a,x,y,2)));
   }
   ok(chroma==0,"neutral tint and reflection produce no blue fringe on a gray backdrop");
   System.out.println("Default reflection: max luminance gain="+maxGain+"/255, max sampled value="+maxPixel+"/255");
   ok(maxGain>=20&&maxGain<=64&&maxPixel<220,"2.4.3 resolved rim stays within the 64/255 gain budget and never clips to white");
   int peak=-1,gain=-1;for(int y=90;y<=99;y++){int g=diff(a,base,200,y);if(g>gain){gain=g;peak=y;}}
   ok(peak<=91,"top reflection peak lies on the actual contour rather than a displaced inner band (y="+peak+")");
   ok(GpuTest.same(a,base,101,91)&&GpuTest.same(a,base,94,150),"rounded corner exterior and outside pixels have no added glow outline");
   byte[] shifted=material(lit,173,127,200,150,18,93,57,1);int translationError=0;
   for(int y=85;y<246;y++)for(int x=95;x<306;x++)translationError=Math.max(translationError,Math.abs(GpuTest.value(a,x,y,0)-GpuTest.value(shifted,x+73,y+37,0)));
   ok(translationError<=1,"moving geometry and pointer together does not offset its reflection (max error "+translationError+")");
   byte[] twice=material(lit,100,90,200,150,18,20,20,2),twiceBase=material(plain,100,90,200,150,18,20,20,2);peak=-1;gain=-1;
   for(int y=90;y<=99;y++){int g=diff(twice,twiceBase,200,y);if(g>gain){gain=g;peak=y;}}
   ok(peak<=91,"2x framebuffer scaling keeps highlight on the same contour");
   byte[] again=material(lit,100,90,200,150,18,20,20,1);ok(Arrays.equals(a,again),"identical static frames are bit-exact (no stochastic material flicker)");
   byte[] p1=material(lit,100,90,200,150,18,269.9f,255,1),p2=material(lit,100,90,200,150,18,270.1f,255,1);int delta=0;
   for(int y=88;y<242;y++)for(int x=98;x<302;x++)delta=Math.max(delta,Math.abs(GpuTest.value(p1,x,y,0)-GpuTest.value(p2,x,y,0)));
   ok(delta<=1,"crossing the old 2D light singularity cannot invert/flash the rim");
   Theme old=Theme.dark();old.sigma=8;old.blur=.78f;old.surfaceOpacity=.94f;old.refraction=0;old.shine=0;old.tint=0;
   Theme strong=old.copy();strong.sigma=18;strong.blur=.98f;strong.surfaceOpacity=1;
   double v1=GpuTest.variation(checker(old)),v2=GpuTest.variation(checker(strong));
   System.out.printf(Locale.ROOT,"Old/new default blur variation: %.5f -> %.5f%n",v1,v2);
   ok(v2<v1*.15,"new defaults suppress checker detail substantially more than old .78/8px settings");
   Theme white=Theme.light();byte[] day=material(white,100,90,200,150,18,20,20,1);chroma=0;
   for(int y=100;y<230;y++)for(int x=115;x<280;x++)chroma=Math.max(chroma,Math.abs(GpuTest.value(day,x,y,0)-GpuTest.value(day,x,y,2)));
   ok(chroma==0,"light glass is neutral as well as dark glass");
   System.out.println("TOTAL "+checks+" NEUTRAL GPU CHECKS PASSED");
  }finally{if(painter!=null)painter.close();if(backend!=null)backend.close();GpuTest.shutdown();}
 }
}
