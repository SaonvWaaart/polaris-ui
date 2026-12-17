import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
import polaris.sdk.ui.demo.Gallery;
import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.image.BufferedImage;
import java.util.concurrent.*;
import javax.imageio.ImageIO;
import java.io.*;
/** Captures actual OpenGL window frames; no synthesized motion or post-drawn controls. */
public final class MotionCapture {
 static DesktopWindow.Session s;static Robot robot;static Thread app;static int index;
 static <T>T query(Callable<T> task)throws Exception{FutureTask<T> f=new FutureTask<T>(task);s.ui.post(f);return f.get(10,TimeUnit.SECONDS);}
 static Point point(String id)throws Exception{float[] p=query(()->{Widget w=s.ui.find(id);return new float[]{w.absoluteX()+w.width()/2,w.absoluteY()+w.height()/2};});Point o=s.canvas.getLocationOnScreen();return new Point(o.x+Math.round(p[0]),o.y+Math.round(p[1]));}
 static void frames(int count)throws Exception{Point o=s.canvas.getLocationOnScreen();for(int i=0;i<count;i++){Thread.sleep(35);BufferedImage image=robot.createScreenCapture(new Rectangle(o.x+253,o.y+113,1067,254));ImageIO.write(image,"PNG",new File(String.format("build/motion-frames/%03d.png",index++)));}}
 public static void main(String[] args)throws Exception{
  new File("build/motion-frames").mkdirs();DesktopWindow.Options o=new DesktopWindow.Options();o.animate=false;o.title="LiquidGlass / Material + Motion";
  app=new Thread(()->{try{DesktopWindow.run(o,u->new Gallery(u,1));}catch(Exception e){throw new RuntimeException(e);}},"capture-render");app.start();
  try{for(int i=0;i<150;i++){s=DesktopWindow.active();if(s!=null&&s.frames>4)break;Thread.sleep(80);}robot=new Robot();robot.setAutoDelay(5);robot.mouseMove(10,10);Thread.sleep(700);
   Point origin=s.canvas.getLocationOnScreen();ImageIO.write(robot.createScreenCapture(new Rectangle(origin,s.canvas.getSize())),"PNG",new File("build/material-motion-preview.png"));
   frames(7);Point toggle=point("basicToggle");robot.mouseMove(toggle.x,toggle.y);frames(5);robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);frames(6);robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);frames(12);
   Point sw=query(()->{Widget root=s.ui.find("basicSwitch");if(root==null){return null;}return new Point((int)root.absoluteX()+20,(int)root.absoluteY()+18);});
   if(sw!=null){robot.mouseMove(origin.x+sw.x,origin.y+sw.y);robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);frames(3);robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);frames(10);}
   robot.mouseMove(toggle.x,toggle.y);robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);frames(4);robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);frames(12);robot.mouseMove(10,10);frames(5);
   System.out.println("Captured "+index+" real window frames");
  }finally{if(s!=null)s.running=false;app.join(12000);}
 }
}
