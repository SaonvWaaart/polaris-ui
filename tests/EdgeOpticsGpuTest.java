import polaris.sdk.ui.*;
import polaris.sdk.ui.render.*;
import java.io.File;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.*;

/** 2.4.3 production-shader pixel checks. Readback is for tests only, never normal UI drawing. */
public final class EdgeOpticsGpuTest {
 static NativeBackend backend;static NativePainter painter;static int fbo,checks;
 static final int X=80,Y=70,W=470,H=330;
 static void ok(boolean good,String message){backend.checkError();if(!good)throw new AssertionError(message);System.out.println("PASS EDGE OPTICS GPU "+(++checks)+": "+message);}
 static Theme optics(){return Theme.dark().sigma(18).blur(.98f).refraction(10).tint(.20f).opacity(1);}
 static byte[] render(Theme t,int uniform,float mx,float my){
  GpuTest.pattern(0);painter.begin(GpuTest.W,GpuTest.H,GpuTest.W,GpuTest.H);painter.configure(t);
  if(uniform>=0){int gray=uniform&255;painter.fill(0,0,GpuTest.W,GpuTest.H,0,0xff000000|(gray<<16)|(gray<<8)|gray);painter.backdrop();}
  painter.glass(X,Y,W,H,18,t,t.blur);
  painter.flush(fbo,0x8CE0,GpuTest.W,GpuTest.H,t.sigma,mx,my);backend.checkError();return GpuTest.pixels();
 }
 static boolean rim(int x,int y){return x>=X+28&&x<X+W-28&&(y>=Y&&y<Y+7||y>=Y+H-7&&y<Y+H)||y>=Y+28&&y<Y+H-28&&(x>=X&&x<X+7||x>=X+W-7&&x<X+W);}
 static double chroma(byte[] a,boolean edge){long sum=0,n=0;for(int y=Y+1;y<Y+H-1;y++)for(int x=X+1;x<X+W-1;x++)if(edge?rim(x,y):(x>X+24&&x<X+W-24&&y>Y+24&&y<Y+H-24)){int r=GpuTest.value(a,x,y,0),g=GpuTest.value(a,x,y,1),b=GpuTest.value(a,x,y,2);sum+=Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b));n++;}return sum/(double)n;}
 static double delta(byte[] a,byte[] b,boolean edge){long sum=0,n=0;for(int y=Y+1;y<Y+H-1;y++)for(int x=X+1;x<X+W-1;x++)if(edge?rim(x,y):(x>X+24&&x<X+W-24&&y>Y+24&&y<Y+H-24)){for(int c=0;c<3;c++)sum+=Math.abs(GpuTest.value(a,x,y,c)-GpuTest.value(b,x,y,c));n+=3;}return sum/(double)n;}
 static double contourDelta(byte[] a,byte[] b){long sum=0,n=0;for(int x=X+28;x<X+W-28;x++){sum+=Math.abs(GpuTest.value(a,x,Y,0)-GpuTest.value(b,x,Y,0));n++;}return sum/(double)n;}
 static int maxDifference(byte[] a,byte[] b){int d=0;for(int i=0;i<a.length;i++)d=Math.max(d,Math.abs((a[i]&255)-(b[i]&255)));return d;}
 static double luma(byte[] a,int x,int y){return .2126*GpuTest.value(a,x,y,0)+.7152*GpuTest.value(a,x,y,1)+.0722*GpuTest.value(a,x,y,2);}
 static void save(byte[] a,String path)throws Exception{BufferedImage im=new BufferedImage(GpuTest.W,GpuTest.H,BufferedImage.TYPE_INT_RGB);for(int y=0;y<GpuTest.H;y++)for(int x=0;x<GpuTest.W;x++)im.setRGB(x,y,(GpuTest.value(a,x,y,0)<<16)|(GpuTest.value(a,x,y,1)<<8)|GpuTest.value(a,x,y,2));ImageIO.write(im,"PNG",new File(path));}
 public static void main(String[] args)throws Exception{
  fbo=GpuTest.init(GpuTest.W,GpuTest.H);
  try{backend=NativeBackend.attachCurrentContext();painter=new NativePainter(backend);System.out.println(backend.renderer()+" | "+backend.version());
   Theme t=optics().shine(0).dispersion(0);byte[] none=render(t,-1,40,20);
   ok(chroma(none,true)==0,"dispersion=0 is an actual achromatic bypass on a gray checkerboard");
   t.dispersion(.85f);byte[] defaults=render(t,-1,40,20);double defaultChroma=chroma(defaults,true);
   System.out.printf(Locale.ROOT,"Chroma spread at sigma18/mix.98: OFF %.4f / default %.4f%n",chroma(none,true),defaultChroma);
   ok(defaultChroma>2,"default RGB separation remains visible with sigma18 and blurMix .98");
   ok(chroma(defaults,false)==0&&delta(defaults,none,false)==0,"body stays fully blurred and achromatic; only the edge chromatic differential changes");
   double maxLuma=0;for(int y=Y+1;y<Y+H-1;y++)for(int x=X+1;x<X+W-1;x++)if(rim(x,y))maxLuma=Math.max(maxLuma,Math.abs(luma(defaults,x,y)-luma(none,x,y)));
   ok(maxLuma<1.2,"dispersion does not reintroduce sharp grayscale detail (maximum luminance delta "+maxLuma+")");
   t.sigma(32).blur(1);byte[] opaque=render(t,-1,40,20);ok(chroma(opaque,true)>2,"maximum Gaussian blur cannot erase the independently sampled edge color separation");
   t.sigma(18).blur(.98f).dispersion(1);byte[] one=render(t,-1,40,20);t.dispersion(2);byte[] two=render(t,-1,40,20);
   ok(delta(one,two,true)>1,"RGB slider 1->2 changes real edge pixels rather than hitting an early .7px cap");
   t.dispersion(0);ok(Arrays.equals(none,render(t,-1,40,20)),"returning RGB slider to zero restores the exact no-dispersion image");
   t.dispersion(2);byte[] uniform=render(t,128,40,20);ok(chroma(uniform,true)==0,"uniform gray does not acquire an invented blue tint or rainbow border");
   Theme plain=optics().shine(0).dispersion(0);Theme lit=optics().dispersion(0);
   byte[] darkBase=render(plain,96,40,20),darkLit=render(lit,96,40,20);
   int gain=0,peak=0;for(int y=Y;y<Y+H;y++)for(int x=X;x<X+W;x++){gain=Math.max(gain,GpuTest.value(darkLit,x,y,0)-GpuTest.value(darkBase,x,y,0));peak=Math.max(peak,GpuTest.value(darkLit,x,y,0));}
   System.out.println("Default contour gain="+gain+"/255; maximum gray value="+peak+"/255");
   ok(gain>=20&&gain<=64&&peak<200,"default dark-theme highlight is resolved but not a clipped white halo");
   ok(chroma(darkLit,true)==0,"neutral highlight color stays neutral on gray content");
   int bestY=-1,bestGain=-1;for(int y=Y;y<Y+8;y++){int q=GpuTest.value(darkLit,260,y,0)-GpuTest.value(darkBase,260,y,0);if(q>bestGain){bestGain=q;bestY=y;}}
   ok(bestY<=Y+1,"maximum top highlight is at the existing d=0 contour, not an inset secondary outline");
   ok(GpuTest.same(darkLit,darkBase,X+1,Y+1)&&GpuTest.same(darkLit,darkBase,X-2,Y+50),"Bezier exterior corner and pixels outside the contour are not lit");
   Theme day=Theme.light().dispersion(0),dayPlain=day.copy().shine(0);byte[] dayBase=render(dayPlain,232,40,20),dayLit=render(day,232,40,20);
   int contrast=0;for(int y=Y+10;y<Y+H-10;y++)for(int x=X+W-4;x<X+W;x++)contrast=Math.max(contrast,GpuTest.value(dayBase,x,y,0)-GpuTest.value(dayLit,x,y,0));
   System.out.println("Pale-surface opposite reflection contrast="+contrast+"/255");
   ok(contrast>=5&&contrast<=48,"light glass has a restrained opposite environment reflection instead of disappearing on white");
   Theme mid=optics().dispersion(0).shine(.5f),max=mid.copy().shine(1.5f);byte[] m=render(mid,96,40,20),hi=render(max,96,40,20);
   System.out.println("Highlight contour delta .5->1.5="+contourDelta(m,hi));
   ok(contourDelta(m,hi)>5,"highlight slider .5->1.5 changes the real contour pixels continuously");
   ok(delta(hi,darkBase,false)<3,"maximum highlight strength does not flash/whitewash the entire glass body");
   ok(Arrays.equals(hi,render(max,96,40,20)),"identical material frames are deterministic");
   byte[] p1=render(max,96,314.9f,235),p2=render(max,96,315.1f,235);
   ok(maxDifference(p1,p2)<=1,"crossing the widget center changes no channel by more than one level; no light singularity");
   Theme custom=optics().dispersion(0).highlight(0xffff7755).shadow(0xff122030);byte[] palette=render(custom,96,40,20);
   int paletteChroma=0;for(int x=X+28;x<X+W-28;x++)paletteChroma=Math.max(paletteChroma,Math.abs(GpuTest.value(palette,x,Y,0)-GpuTest.value(palette,x,Y,2)));
   ok(paletteChroma>5,"public highlight/shadow palette settings drive actual contour colors, not only theme fields");
   // Zero channels on a color without luminance variation must still be bounded and valid SDR.
   t=optics().dispersion(2).shine(1.5f).tint(1f);byte[] saturated=render(t,255,40,20);
   ok(chroma(saturated,false)==0,"opaque neutral material does not leak chromatic scene samples into its body");
   save(render(optics(),-1,40,20),"build/edge-optics-default.png");save(render(optics().shine(0).dispersion(0),-1,40,20),"build/edge-optics-off.png");
   save(render(optics().shine(1.15f).dispersion(1.7f),-1,40,20),"build/edge-optics-enhanced.png");save(dayLit,"build/edge-optics-light.png");
   ok(true,"production-rendered default/off/enhanced/light reference images saved");
   System.out.println("TOTAL "+checks+" EDGE OPTICS GPU CHECKS PASSED");
  }finally{if(painter!=null)painter.close();if(backend!=null)backend.close();GpuTest.shutdown();}
 }
}
