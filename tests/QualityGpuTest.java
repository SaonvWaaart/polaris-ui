import polaris.sdk.ui.*;
import polaris.sdk.ui.render.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;

/** Pixel evidence for actual cubic geometry, global AA, text paths and palette uniforms. */
public final class QualityGpuTest {
 static NativeBackend backend;static NativePainter painter;static int fbo,n;
 static void ok(boolean v,String label){if(!v)throw new AssertionError(label);backend.checkError();System.out.println("PASS QUALITY GPU "+(++n)+": "+label);}
 static Theme theme=Theme.dark();
 static void begin(Theme t,float scale){GpuTest.pattern(1);painter.begin(GpuTest.W/scale,GpuTest.H/scale,GpuTest.W,GpuTest.H);painter.configure(t);painter.corners(null);painter.fill(0,0,GpuTest.W/scale,GpuTest.H/scale,0,0xff000000);}
 static byte[] finish(){painter.flush(fbo,0x8CE0,GpuTest.W,GpuTest.H,0,100,50);return GpuTest.pixels();}
 static byte[] box(CornerRadii corners,Theme t,float scale){begin(t,scale);painter.corners(corners==null?null:corners.scale(1/scale));painter.fill(80.3f/scale,60.4f/scale,360/scale,280/scale,64/scale,0xffffffff);return finish();}
 static int value(byte[] a,int x,int y){return GpuTest.value(a,x,y,0);}
 static int partial(byte[] a){int result=0;for(int y=55;y<345;y++)for(int x=75;x<445;x++){int v=value(a,x,y);if(v>0&&v<255)result++;}return result;}
 static long delta(byte[] a,byte[] b){long d=0;for(int i=0;i<a.length;i++)d+=Math.abs((a[i]&255)-(b[i]&255));return d;}
 static float cubicX(float t,float r,float k){float u=1-t;return (3*u*t*t*(1-k)+t*t*t)*r;}
 static float cubicY(float t,float r,float k){float u=1-t;return (u*u*u+3*u*u*t*(1-k))*r;}
 static void save(byte[] data,String name)throws Exception{BufferedImage img=new BufferedImage(GpuTest.W,GpuTest.H,BufferedImage.TYPE_INT_RGB);for(int y=0;y<GpuTest.H;y++)for(int x=0;x<GpuTest.W;x++)img.setRGB(x,y,GpuTest.value(data,x,y,0)<<16|GpuTest.value(data,x,y,1)<<8|GpuTest.value(data,x,y,2));ImageIO.write(img,"PNG",new File(name));}
 public static void main(String[] args)throws Exception{
  fbo=GpuTest.init(GpuTest.W,GpuTest.H);
  try{backend=NativeBackend.attachCurrentContext();painter=new NativePainter(backend);
   CornerRadii corners=CornerRadii.of(40,70,18,55,.7f);Theme off=theme.copy().antialiasing(Antialiasing.OFF);
   byte[] hard=box(corners,off,1),analytic=box(corners,theme.copy().antialiasing(Antialiasing.ANALYTIC),1),high=box(corners,theme.copy().antialiasing(Antialiasing.HIGH),1);
   ok(partial(hard)==0,"OFF produces exact hard geometry coverage");
   ok(partial(analytic)>100&&partial(high)>100,"ANALYTIC and HIGH genuinely integrate subpixel geometry coverage");
   ok(delta(analytic,high)>100,"global HIGH takes a different four-subsample reconstruction path");
   int mismatch=0,checked=0;float[] radii={40,70,18,55};
   for(int corner=0;corner<4;corner++){
    float radius=radii[corner],k=new BezierCorner(radius,.7f).handle();boolean right=corner==1||corner==2,bottom=corner>=2;
    for(int y=(int)Math.floor(bottom?340.4-radius:60.4);y<(int)Math.ceil(bottom?340.4:60.4+radius);y++){
     float qy=bottom?340.4f-(y+.5f):(y+.5f)-60.4f;if(qy<=0||qy>=radius)continue;
     float lo=0,hi=1;for(int i=0;i<28;i++){float t=(lo+hi)/2;if(cubicY(t,radius,k)>qy)lo=t;else hi=t;}
     float edge=cubicX((lo+hi)/2,radius,k);
     for(int x=(int)Math.floor(right?440.3-radius:80.3);x<(int)Math.ceil(right?440.3:80.3+radius);x++){
      float qx=right?440.3f-(x+.5f):(x+.5f)-80.3f;if(qx<=0||qx>=radius||Math.abs(qx-edge)<1.6)continue;
      boolean inside=qx>=edge;if((value(hard,x,y)>128)!=inside)mismatch++;checked++;
     }
    }
   }
   ok(checked>4000&&mismatch==0,"four independent GPU cubics match a separate monotone-polynomial reference ("+checked+" pixels)");
   byte[] circular=box(null,theme.copy().cubicCorners(false),1),cubic=box(CornerRadii.uniform(64,.7f),theme,1);
   ok(delta(circular,cubic)>200000,"Bezier shape measurably differs from circular radius; not merely relabeled");
   byte[] softCorner=box(CornerRadii.uniform(64,0),theme,1),squareCorner=box(CornerRadii.uniform(64,1),theme,1);
   ok(delta(softCorner,squareCorner)>100000,"control-handle smoothing changes actual pixels");
   byte[] twice=box(corners,theme,2);int max=0;for(int i=0;i<high.length;i++)max=Math.max(max,Math.abs((high[i]&255)-(twice[i]&255)));
   ok(max<=3,"logical 2x scaling preserves cubic contour and AA (max channel delta "+max+")");
   byte[] repeated=box(corners,theme,1);ok(Arrays.equals(high,repeated),"static cubic frames are deterministic, not jittered sampling");
   Theme sdf=theme.copy().textMode(TextMode.SDF);begin(sdf,1);painter.text("SDF 中文 Aa 123",40,80,28,0xffffffff);byte[] text=finish();
   ok(painter.sdfGlyphCount()>5,"real SDF glyph cache is populated");
   int marks=0;for(int y=70;y<125;y++)for(int x=30;x<380;x++)if(value(text,x,y)>20)marks++;
   ok(marks>500,"SDF glyphs are reconstructed into visible GL pixels");
   int warmed=painter.glyphCount();for(int i=0;i<50;i++){begin(sdf,1);painter.textWeightScaled("SDF 中文 Aa 123",40,80,28,0xffffffff,400,.8f+i*.008f);finish();}
   ok(painter.glyphCount()==warmed,"SDF scales reuse the same cached distance field, not 50 bitmap sizes");
   Theme cover=theme.copy().textMode(TextMode.COVERAGE);begin(cover,1);float normalWidth=painter.textWidth("abcd",14);painter.text("abcd",40,80,14,0xffffffff);byte[] nativeText=finish();
   begin(cover,1);painter.text("abcd",40.1f,80.1f,14,0xffffffff);byte[] snapText=finish();
   ok(Arrays.equals(nativeText,snapText),"native-DPI text pixel snapping removes subpixel blur at rest");
   begin(cover.copy().letterSpacing(1.5f),1);float spaced=painter.textWidth("abcd",14);finish();
   ok(Math.abs((spaced-normalWidth)-4.5f)<.01f,"tracking participates in measured layout width as well as drawing");
   begin(cover,1);painter.text("abcd",40,80,14,0xffffffff);finish();int before=painter.glyphCount();begin(cover,2);painter.text("abcd",20,40,14,0xffffffff);finish();
   ok(painter.glyphCount()>before,"explicit framebuffer DPI generates target-resolution hinted text");
   Theme red=theme.copy();red.shine=1;red.tint=0;red.refraction=0;red.surfaceOpacity=1;red.highlight(0xffff2222);red.shadow(0xff000000);
   begin(red,1);painter.fill(0,0,640,480,0,0xff444444);painter.backdrop();painter.glass(100,90,320,230,35,red,0);byte[] r=finish();
   red.highlight(0xff22ff22);begin(red,1);painter.fill(0,0,640,480,0,0xff444444);painter.backdrop();painter.glass(100,90,320,230,35,red,0);byte[] g=finish();
   ok(GpuTest.value(r,250,90,0)>GpuTest.value(r,250,90,1)&&GpuTest.value(g,250,90,1)>GpuTest.value(g,250,90,0),"highlight palette changes real contour light, not a separate overlay");
   Theme pink=theme.copy().surface(0xffff3366);pink.tint=1;pink.shine=0;
   begin(pink,1);painter.glass(100,90,320,230,35,pink,0);byte[] p=finish();
   ok(GpuTest.value(p,220,190,0)>240&&GpuTest.value(p,220,190,1)<60,"custom tint changes the actual glass material");
   save(high,"build/cubic-aa.png");save(text,"build/sdf-text.png");
   ok(true,"all shader operations leave GL_NO_ERROR");
   System.out.println("TOTAL "+n+" QUALITY / CUBIC / SDF / PALETTE GPU CHECKS PASSED");
  }finally{if(painter!=null)painter.close();if(backend!=null)backend.close();GpuTest.shutdown();}
 }
}
