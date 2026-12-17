import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
import polaris.sdk.ui.render.*;
import java.util.*;
import java.io.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

/** Executes the production GLSL clipping on a host-owned OpenGL 3.3 context/FBO. */
public final class RoundedClipGpuTest {
 static NativeBackend backend;static NativePainter p;static int fbo,n;
 static Theme theme=Theme.dark().antialiasing(Antialiasing.HIGH);
 static Rect shape=new Rect(80.3f,60.4f,360,280);
 static CornerRadii corners=CornerRadii.of(40,70,18,55,.7f);
 static void ok(boolean value,String text){if(!value)throw new AssertionError(text);backend.checkError();System.out.println("PASS ROUNDED CLIP GPU "+(++n)+": "+text);}
 static void begin(Theme t,float scale){GpuTest.pattern(1);p.begin(GpuTest.W/scale,GpuTest.H/scale,GpuTest.W,GpuTest.H);p.configure(t);p.fill(-4,-4,GpuTest.W/scale+8,GpuTest.H/scale+8,0,0xff000000);}
 static byte[] end(float sigma){p.flush(fbo,0x8CE0,GpuTest.W,GpuTest.H,sigma,50,80);backend.checkError();return GpuTest.pixels();}
 static int value(byte[] data,int x,int y){return GpuTest.value(data,x,y,0);}
 static int difference(byte[] a,byte[] b){int result=0;for(int i=0;i<a.length;i++)result=Math.max(result,Math.abs((a[i]&255)-(b[i]&255)));return result;}
 static byte[] mask(Rect rect,CornerRadii cr,Theme t,float scale,boolean clipping){
  begin(t,scale);Rect r=new Rect(rect.x/scale,rect.y/scale,rect.w/scale,rect.h/scale);CornerRadii profile=cr==null?null:cr.scale(1/scale);
  if(clipping){p.pushShapeClip(r,48/scale,profile);p.fill(0,0,GpuTest.W/scale,GpuTest.H/scale,0,0xffffffff);p.popShapeClip();}
  else {p.corners(profile);p.fill(r.x,r.y,r.w,r.h,48/scale,0xffffffff);p.corners(null);}
  return end(0);
 }
 static void save(byte[] data,String name)throws Exception{BufferedImage image=new BufferedImage(GpuTest.W,GpuTest.H,BufferedImage.TYPE_INT_RGB);for(int y=0;y<GpuTest.H;y++)for(int x=0;x<GpuTest.W;x++)image.setRGB(x,y,GpuTest.value(data,x,y,0)<<16|GpuTest.value(data,x,y,1)<<8|GpuTest.value(data,x,y,2));ImageIO.write(image,"PNG",new File(name));}
 static void primitive(int kind){switch(kind){
  case 0:Theme m=theme.copy();m.surface=0xffffffff;m.tint=1;m.shine=0;m.refraction=0;m.surfaceOpacity=1;p.glass(0,0,GpuTest.W,GpuTest.H,0,m,1);break;
  case 1:p.fill(0,0,GpuTest.W,GpuTest.H,0,0xffffffff);break;
  case 2:for(int y=45;y<350;y+=25)p.text("MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM",60,y,20,0xffffffff);break;
  case 3:p.ring(10,10,440,80,1,0,0xffffffff);break;
  case 4:for(int y=40;y<380;y+=12)p.line(30,y,500,y,8,0xffffffff);break;
  case 5:p.colorPlane(30,30,500,400,.62f);break;
  default:throw new AssertionError();
 }}
 public static void main(String[] args)throws Exception{
  fbo=GpuTest.init(GpuTest.W,GpuTest.H);
  try{backend=NativeBackend.attachCurrentContext();p=new NativePainter(backend);System.out.println(backend.renderer()+" / "+backend.version());
   for(Antialiasing aa:Antialiasing.values()){
    Theme t=theme.copy().antialiasing(aa);byte[] control=mask(shape,corners,t,1,false),clipped=mask(shape,corners,t,1,true);
    ok(difference(control,clipped)<=1,aa+" mask matches the visible four-cubic contour with no displacement");
   }
   byte[] reference=mask(shape,corners,theme,1,true),twice=mask(shape,corners,theme,2,true);
   ok(difference(reference,twice)<=3,"2x framebuffer scaling preserves mask geometry and anti-aliasing");
   Rect moved=new Rect(113.3f,81.4f,360,280);byte[] translated=mask(moved,corners,theme,1,true);int delta=0;
   for(int y=45;y<350;y++)for(int x=65;x<445;x++)delta=Math.max(delta,Math.abs(value(reference,x,y)-value(translated,x+33,y+21)));
   ok(delta<=3,"integer translation moves the outline and its clip together");
   byte[] circle=mask(shape,null,theme.copy().cubicCorners(false),1,false),circleClip=mask(shape,null,theme.copy().cubicCorners(false),1,true);
   ok(difference(circle,circleClip)<=1,"circular-mode clipping stays circular instead of silently switching to cubic");
   Rect second=new Rect(140.8f,91.1f,350,270);CornerRadii cr2=CornerRadii.of(80,21,72,15,.3f);
   byte[] a=mask(shape,corners,theme,1,true),b=mask(second,cr2,theme,1,true);
   begin(theme,1);p.pushShapeClip(shape,48,corners);p.pushShapeClip(second,48,cr2);p.fill(0,0,640,480,0,0xffffffff);p.popShapeClip();p.popShapeClip();byte[] nested=end(0);int max=0;
   for(int y=0;y<GpuTest.H;y++)for(int x=0;x<GpuTest.W;x++)max=Math.max(max,Math.abs(value(nested,x,y)-Math.min(value(a,x,y),value(b,x,y))));
   ok(max<=1,"two unequal rounded masks intersect instead of replacing each other");
   begin(theme,1);p.pushShapeClip(shape,48,corners);p.clip(new Rect(200,100,80,140));p.fill(0,0,640,480,0,0xffffffff);p.popShapeClip();p.clip(new Rect(0,0,640,480));p.fill(500,20,30,30,0,0xffff0000);byte[] scissor=end(0);
   ok(value(scissor,220,150)>250&&value(scissor,160,150)==0&&value(scissor,300,150)==0,"rectangular scissor still intersects the curved clip");
   ok(value(scissor,515,35)>250&&GpuTest.value(scissor,515,35,1)==0,"popping the mask restores later sibling output");
   for(int kind=0;kind<6;kind++){
    begin(theme,1);p.pushShapeClip(shape,48,corners);primitive(kind);p.popShapeClip();byte[] pixels=end(12);int leaks=0,visible=0;
    for(int y=0;y<GpuTest.H;y++)for(int x=0;x<GpuTest.W;x++){
     int rgb=GpuTest.value(pixels,x,y,0)+GpuTest.value(pixels,x,y,1)+GpuTest.value(pixels,x,y,2);
     if(value(reference,x,y)==0&&rgb>0)leaks++;if(value(reference,x,y)>250&&rgb>20)visible++;
    }
    ok(leaks==0&&visible>150,"primitive "+kind+" (glass/fill/text/ring/line/color plane) respects the same clip, including corners");
   }
   begin(theme,1);p.pushShapeClip(shape,48,corners);p.fill(0,0,640,480,0,0xff663322);p.backdrop();Theme tint=theme.copy();tint.tint=0;tint.refraction=0;tint.shine=0;tint.surfaceOpacity=1;p.glass(0,0,640,480,0,tint,1);p.popShapeClip();p.fill(520,40,40,40,0,0xff00ff00);byte[] barrier=end(10);
   ok(value(barrier,20,20)==0&&GpuTest.value(barrier,535,55,1)==255,"backdrop barrier preserves the active mask but does not leak it to a later popup/sibling");
   begin(theme,1);p.pushShapeClip(new Rect(80.3f,60.4f,0,100),40,corners);p.fill(0,0,640,480,0,0xffffffff);p.popShapeClip();byte[] empty=end(0);boolean black=true;for(int y=0;y<GpuTest.H;y++)for(int x=0;x<GpuTest.W;x++)black&=value(empty,x,y)==0;
   ok(black,"empty fractional mask rejects every fragment without a stray pixel strip");
   begin(theme,1);for(int i=0;i<32;i++)p.pushShapeClip(shape,48,corners);boolean tooDeep=false;try{p.pushShapeClip(shape,48,corners);}catch(IllegalStateException expected){tooDeep=true;}p.fill(0,0,640,480,0,0xffffffff);for(int i=0;i<32;i++)p.popShapeClip();byte[] deep=end(0);
   ok(tooDeep&&difference(reference,deep)<=1,"32 nested masks have identical coverage, and excess depth is rejected without corruption");
   begin(theme,1);boolean underflow=false;try{p.popShapeClip();}catch(IllegalStateException expected){underflow=true;}ok(underflow,"clip underflow is caught before native submission");
   p.pushShapeClip(shape,48,corners);boolean unbalanced=false;try{p.flush(fbo,0x8CE0,640,480,0,0,0);}catch(IllegalStateException expected){unbalanced=true;}p.popShapeClip();end(0);ok(unbalanced,"unbalanced scopes cannot leak into the next frame");
   begin(theme,1);TransformPainter movedPainter=new TransformPainter(p,200,170,.88f,13,-7,1,new Rect(0,0,640,480));movedPainter.pushShapeClip(shape,48,corners);movedPainter.fill(-500,-500,1800,1800,0,0xffffffff);movedPainter.popShapeClip();byte[] transform=end(0);
   Rect tr=new Rect(shape.x*.88f+200*.12f+13,shape.y*.88f+170*.12f-7,shape.w*.88f,shape.h*.88f);
   byte[] direct=mask(tr,corners.scale(.88f),theme,1,false);ok(difference(transform,direct)<=3,"animated clip uses exactly the transformed panel contour, not a smaller rectangular viewport");
   Ui ui=new Ui();ui.theme().reducedMotion=true;Panel panel=new Panel().glass(false);panel.bounds(shape.x,shape.y,shape.w,shape.h);panel.corners(corners);Widget fill=new Widget(){@Override protected void paint(Painter paint){paint.fill(ax-100,ay-100,700,700,0,0xffffffff);}};fill.bounds(0,0,400,300);panel.add(fill);ui.root().add(panel);
   begin(theme,1);ui.render(p,640,480,1);byte[] auto=end(0);ok(difference(auto,reference)<=1,"normal Ui/Panel traversal applies and balances descendant clipping automatically");
   GpuTest.pattern(1);GpuTest.sentinel();int[] before=GpuTest.state();p.begin(640,480);p.configure(theme);p.pushShapeClip(shape,48,corners);p.text("状态保护 / State",100,100,16,0xffffffff);p.glass(0,0,640,480,0,theme,.98f);p.popShapeClip();p.flush(fbo,0x8CE0,640,480,8,50,80);backend.checkError();
   ok(Arrays.equals(before,GpuTest.state()),"shaped clips and text retain host FBO/viewport/scissor/stencil/blend/texture state restoration");
   save(reference,"build/241-rounded-clip.png");save(nested,"build/241-nested-clips.png");
   System.out.println("TOTAL "+n+" ROUNDED CLIPPING GPU CHECKS PASSED");
  }finally{if(p!=null)p.close();if(backend!=null)backend.close();GpuTest.shutdown();}
 }
}
