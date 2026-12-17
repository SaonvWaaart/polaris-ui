import polaris.sdk.ui.*;
import polaris.sdk.ui.render.*;

/** Actual readback of the production shader, including the previously flat refraction range. */
public final class MaterialSettingsGpuTest {
 static int fbo,n;static NativeBackend backend;static NativePainter painter;
 static void ok(boolean good,String name){backend.checkError();if(!good)throw new AssertionError(name);System.out.println("PASS SETTINGS GPU "+(++n)+": "+name);}
 static byte[] render(float strength,float sigma,float mix,float tint){
  Theme t=Theme.dark();t.refraction(strength).sigma(sigma).blur(mix).tint(tint).shine(0).dispersion(0).opacity(1);
  GpuTest.pattern(0);painter.begin(GpuTest.W,GpuTest.H);painter.configure(t);painter.glass(60,60,520,360,9,t,mix);
  painter.flush(fbo,0x8CE0,GpuTest.W,GpuTest.H,sigma,0,0);backend.checkError();return GpuTest.pixels();
 }
 static double edgeDelta(byte[] a,byte[] b){long sum=0;int count=0;for(int y=61;y<68;y++)for(int x=100;x<540;x++){sum+=Math.abs(GpuTest.value(a,x,y,0)-GpuTest.value(b,x,y,0));count++;}return sum/(double)count;}
 public static void main(String[] args)throws Exception{
  fbo=GpuTest.init(GpuTest.W,GpuTest.H);
  try{backend=NativeBackend.attachCurrentContext();painter=new NativePainter(backend);
   byte[] zero=render(0,0,0,0),ten=render(10,0,0,0),twenty=render(20,0,0,0),thirty=render(30,0,0,0);
   System.out.println("Edge mean deltas 0->10="+edgeDelta(zero,ten)+"; 10->20="+edgeDelta(ten,twenty)+"; 20->30="+edgeDelta(twenty,thirty));
   ok(edgeDelta(zero,ten)>1,"refraction zero vs 10 changes edge pixels");
   ok(edgeDelta(ten,twenty)>.2,"upper half 10->20 is no longer clamped flat");
   ok(edgeDelta(twenty,thirty)>.1,"upper tail 20->30 remains responsive on a small-radius control");
   ok(GpuTest.same(zero,thirty,240,180)&&GpuTest.same(zero,thirty,10,10),"center and outside remain aligned; no whole-widget displacement");
   byte[] a=render(0,0,1,0),b=render(0,18,1,0),c=render(0,18,0,0),half=render(0,18,.5f,0);
   double av=GpuTest.variation(a),bv=GpuTest.variation(b),cv=GpuTest.variation(c),hv=GpuTest.variation(half);
   ok(bv<av*.1,"sigma control changes real Gaussian blur output");
   ok(cv>av*.95&&hv>bv&&hv<cv,"blur mix independently blends sharp and blurred pixels");
   byte[] tinted=render(0,0,0,.6f);ok(!GpuTest.same(zero,tinted,240,180),"tint changes material rather than a decorative UI-only indicator");
   System.out.println("TOTAL "+n+" MATERIAL SETTINGS GPU CHECKS PASSED");
  }finally{if(painter!=null)painter.close();if(backend!=null)backend.close();GpuTest.shutdown();}
 }
}
