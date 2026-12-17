import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
import polaris.sdk.ui.demo.Gallery;
import java.awt.*;
import java.awt.event.InputEvent;
import java.util.concurrent.*;
import java.io.File;
import javax.imageio.ImageIO;

/** Actual native window: full slider/range/panel drag regression and recorded frames. */
public final class NeutralWindowTest {
 static DesktopWindow.Session s;static Robot robot;static Thread app;static int checks,index;static volatile Throwable error;
 static <T>T query(Callable<T> task)throws Exception{FutureTask<T> f=new FutureTask<T>(task);s.ui.post(f);return f.get(10,TimeUnit.SECONDS);}
 static void ok(boolean b,String label){if(!b)throw new AssertionError(label);System.out.println("PASS NEUTRAL WINDOW "+(++checks)+": "+label);}
 static Point point(String id,float fx,float fy)throws Exception{float[] a=query(()->{Widget w=s.ui.find(id);return new float[]{w.absoluteX()+w.width()*fx,w.absoluteY()+w.height()*fy};});Point p=s.canvas.getLocationOnScreen();return new Point(p.x+Math.round(a[0]),p.y+Math.round(a[1]));}
 static void shot()throws Exception{Thread.sleep(36);Point p=s.canvas.getLocationOnScreen();ImageIO.write(robot.createScreenCapture(new Rectangle(p.x+250,p.y+109,1074,549)),"PNG",new File(String.format("build/neutral-frames/%03d.png",index++)));}
 static void hold(int count)throws Exception{for(int i=0;i<count;i++)shot();}
 static void drag(Point from,Point to,int count)throws Exception{robot.mouseMove(from.x,from.y);robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);for(int i=1;i<=count;i++){robot.mouseMove(from.x+(to.x-from.x)*i/count,from.y+(to.y-from.y)*i/count);shot();}robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);hold(4);}
 public static void main(String[] args)throws Exception{
  new File("build/neutral-frames").mkdirs();DesktopWindow.Options o=new DesktopWindow.Options();o.animate=false;o.title="LiquidGlass / neutral interaction regression";
  app=new Thread(()->{try{DesktopWindow.run(o,ui->new Gallery(ui,3));}catch(Throwable e){error=e;e.printStackTrace();}},"neutral-render");app.start();
  try{
   for(int i=0;i<150;i++){s=DesktopWindow.active();if(error!=null)throw new AssertionError(error);if(s!=null&&s.frames>4)break;Thread.sleep(80);}
   ok(s!=null&&s.frames>4,"actual OpenGL gallery started");robot=new Robot();robot.setAutoDelay(5);robot.mouseMove(10,10);Thread.sleep(500);
   Point origin=s.canvas.getLocationOnScreen();ImageIO.write(robot.createScreenCapture(new Rectangle(origin,s.canvas.getSize())),"PNG",new File("build/neutral-numeric.png"));hold(3);
   Point a=point("valueSlider",.12f,.5f),b=point("valueSlider",.9f,.5f);drag(a,b,16);
   double high=query(()->((Slider)s.ui.find("valueSlider")).value());ok(high>85,"full-width native slider drag reaches the high end");
   drag(b,point("valueSlider",.23f,.5f),11);double low=query(()->((Slider)s.ui.find("valueSlider")).value());ok(low<30&&low>10,"reverse drag updates continuously");
   Point middle=point("rangeSlider",.49f,.5f);double span=query(()->{RangeSlider r=(RangeSlider)s.ui.find("rangeSlider");return r.high()-r.low();});drag(middle,new Point(middle.x+100,middle.y),12);
   double[] range=query(()->{RangeSlider r=(RangeSlider)s.ui.find("rangeSlider");return new double[]{r.low(),r.high()};});ok(range[0]>20&&Math.abs(range[1]-range[0]-span)<.00001,"native middle-segment dragging preserves the whole range");
   Point body=point("floatingPanel",.55f,.72f);float x0=query(()->s.ui.find("floatingPanel").x());drag(body,new Point(body.x-58,body.y+14),10);
   float x1=query(()->s.ui.find("floatingPanel").x());ok(x1<x0-40,"panel can be dragged from its body, not only a narrow handle");
   Point handle=point("dragHandle",.5f,.5f);drag(handle,new Point(handle.x+58,handle.y-14),10);
   ok(Math.abs(query(()->s.ui.find("floatingPanel").x())-x0)<3,"bar moves the complete panel back with its content");
   robot.mouseMove(10,10);hold(4);ok(error==null&&s.frames>30,"continuous rendering did not throw a native or shader exception");
   System.out.println("Recorded "+index+" actual window frames (capture timing is not a GPU performance benchmark)");
  }finally{if(s!=null)s.running=false;app.join(12000);}
  ok(!app.isAlive()&&error==null,"window and renderer release normally");System.out.println("TOTAL "+checks+" NEUTRAL WINDOW CHECKS PASSED");
 }
}
