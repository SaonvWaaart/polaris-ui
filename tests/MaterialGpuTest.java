import polaris.sdk.ui.*;
import polaris.sdk.ui.render.*;
/** Extra real GPU checks: tint uniforms, continuously transformed text and fading HSV content. */
public final class MaterialGpuTest {
 static NativeBackend backend;static NativePainter painter;static int fbo,checks;
 static void ok(boolean good,String label){if(!good)throw new AssertionError(label);if(GpuTest.glError()!=0)throw new AssertionError("GL error: "+label);System.out.println("PASS MATERIAL GPU "+(++checks)+": "+label);}
 static void flush(){painter.flush(fbo,0x8CE0,GpuTest.W,GpuTest.H,0,60,80);backend.checkError();}
 public static void main(String[] args)throws Exception{
  fbo=GpuTest.init(GpuTest.W,GpuTest.H);
  try{backend=NativeBackend.attachCurrentContext();painter=new NativePainter(backend);Theme theme=Theme.dark();theme.refraction=0;theme.shine=0;theme.tint=.05f;theme.surface=0xffffffff;
   GpuTest.pattern(1);painter.begin(GpuTest.W,GpuTest.H);painter.glass(40,40,450,330,30,theme,0);flush();byte[] a=GpuTest.pixels();
   theme.tint=.7f;GpuTest.pattern(1);painter.begin(GpuTest.W,GpuTest.H);painter.glass(40,40,450,330,30,theme,0);flush();byte[] b=GpuTest.pixels();
   ok(GpuTest.value(b,160,160,0)>GpuTest.value(a,160,160,0)+30,"actual glass tint uniform changes the material pixels");
   GpuTest.pattern(1);painter.begin(GpuTest.W,GpuTest.H);painter.textWeightScaled("Glass 动效",80,90,14,0xffffffff,500,1);flush();int count=painter.glyphCount();
   for(int i=0;i<100;i++){GpuTest.pattern(1);painter.begin(GpuTest.W,GpuTest.H);painter.textWeightScaled("Glass 动效",80,90,14,0xffffffff,500,.95f+i*.0006f);flush();}
   ok(painter.glyphCount()==count,"100 animation scales reuse existing glyphs; no per-frame rerasterization");
   GpuTest.pattern(1);byte[] base=GpuTest.pixels();painter.begin(GpuTest.W,GpuTest.H);painter.colorPlaneAlpha(80,80,200,200,.1f,1);flush();byte[] full=GpuTest.pixels();
   GpuTest.pattern(1);painter.begin(GpuTest.W,GpuTest.H);painter.colorPlaneAlpha(80,80,200,200,.1f,.5f);flush();byte[] half=GpuTest.pixels();
   boolean good=true;for(int c=0;c<3;c++){double expected=(GpuTest.value(base,220,130,c)+GpuTest.value(full,220,130,c))*.5;good&=Math.abs(GpuTest.value(half,220,130,c)-expected)<2;}
   ok(good,"HSV picker plane honors parent popup fade, not just its border/text");
   System.out.println("Font selection: "+painter.fontFamily());System.out.println("TOTAL "+checks+" MATERIAL GPU CHECKS PASSED");
  }finally{if(painter!=null)painter.close();if(backend!=null)backend.close();GpuTest.shutdown();}
 }
}
