import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
import polaris.sdk.ui.controls.TextField;
import polaris.sdk.ui.demo.Gallery;
import java.awt.*;
import java.awt.event.*;
import java.util.concurrent.*;
import java.io.File;
import javax.imageio.ImageIO;

/** Actual window events on the new ninth gallery page. */
public final class QualityWindowTest {
 static DesktopWindow.Session s;static Robot robot;static Thread app;static volatile Throwable error;static int n;
 static <T>T query(Callable<T> task)throws Exception{FutureTask<T> f=new FutureTask<T>(task);s.ui.post(f);return f.get(15,TimeUnit.SECONDS);}
 static void ok(boolean b,String msg){if(!b)throw new AssertionError(msg);System.out.println("PASS QUALITY WINDOW "+(++n)+": "+msg);}
 static Point point(String id,float fx,float fy)throws Exception{float[] a=query(()->{Widget w=s.ui.find(id);return new float[]{w.absoluteX()+w.width()*fx,w.absoluteY()+w.height()*fy};});Point p=s.canvas.getLocationOnScreen();return new Point(p.x+Math.round(a[0]),p.y+Math.round(a[1]));}
 static void click(String id,float fx,float fy)throws Exception{Point p=point(id,fx,fy);robot.mouseMove(p.x,p.y);robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);Thread.sleep(75);robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);Thread.sleep(500);}
 public static void main(String[] args)throws Exception{
  DesktopWindow.Options o=new DesktopWindow.Options();o.animate=false;o.title="LiquidGlass 2.4 / quality and palette test";
  app=new Thread(()->{try{DesktopWindow.run(o,ui->new Gallery(ui,8));}catch(Throwable e){error=e;e.printStackTrace();}},"quality-window");app.start();
  try{
   for(int i=0;i<150;i++){s=DesktopWindow.active();if(error!=null)throw new AssertionError(error);if(s!=null&&s.frames>6)break;Thread.sleep(80);}
   ok(s!=null&&s.frames>6,"new drawing-quality page opens in the real native GL window");robot=new Robot();robot.setAutoDelay(15);
   click("qualityAA",.15f,.5f);ok(query(()->s.ui.theme().antialiasing)==Antialiasing.OFF,"AA OFF control changes the actual global setting");
   click("qualityAA",.85f,.5f);ok(query(()->s.ui.theme().antialiasing)==Antialiasing.HIGH,"HIGH AA is re-enabled without recreating the window");
   click("qualityText",.84f,.5f);ok(query(()->s.ui.theme().textMode)==TextMode.SDF,"font path switches to real SDF rendering");
   click("qualityText",.5f,.5f);ok(query(()->s.ui.theme().textMode)==TextMode.COVERAGE,"font path switches back to native-DPI coverage");
   click("qualityInput",.4f,.5f);query(()->{TextField t=(TextField)s.ui.find("qualityInput");t.value("编辑内容 2.4");return null;});
   click("qualityText",.15f,.5f);ok(query(()->((TextField)s.ui.find("qualityInput")).value()).equals("编辑内容 2.4"),"switching text quality preserves the text model");
   Point a=point("qualityCurve",.5f,.5f),b=point("qualityCurve",.89f,.5f);robot.mouseMove(a.x,a.y);robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
   for(int i=1;i<=10;i++)robot.mouseMove(a.x+(b.x-a.x)*i/10,a.y);robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);Thread.sleep(400);
   ok(query(()->s.ui.theme().cornerSmoothing)>.80f,"native drag updates the actual Bezier handle control");
   ok(query(()->s.ui.find("qualityAsymmetric").corners().topRight.smoothing)>.80f,"independent corner profile follows the shape control");
   click("palette强调色",.5f,.5f);ok(query(()->s.ui.overlayCount())==1,"palette editor uses a real popup");
   query(()->{TextField field=(TextField)s.ui.find("colorHex");field.value("#FFCCAAEE");s.ui.focus(field);return null;});
   robot.keyPress(KeyEvent.VK_ENTER);robot.keyRelease(KeyEvent.VK_ENTER);Thread.sleep(500);
   ok(query(()->s.ui.theme().accent)==0xffccaaee,"hex color submission updates the global palette");
   ok(query(()->s.ui.overlayCount())==0,"palette confirmation closes cleanly");
   robot.mouseMove(5,5);Thread.sleep(350);Point p=s.canvas.getLocationOnScreen();ImageIO.write(robot.createScreenCapture(new Rectangle(p,s.canvas.getSize())),"PNG",new File("build/quality-window.png"));
   ok(error==null,"AA, text, Bezier and palette transitions produce no reported GL error");
  }finally{if(s!=null)s.running=false;app.join(12000);}
  ok(!app.isAlive()&&error==null,"window and GPU resources close normally");System.out.println("TOTAL "+n+" QUALITY WINDOW CHECKS PASSED");
 }
}
