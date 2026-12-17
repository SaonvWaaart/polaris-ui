import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
import polaris.sdk.ui.demo.Gallery;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.util.concurrent.*;

/** Exercise the actual controls with desktop mouse/keyboard events, not model-only setters. */
public final class MaterialSettingsWindowTest {
 static DesktopWindow.Session s;static Robot robot;static Thread app;static volatile Throwable error;static volatile Gallery gallery;static int checks;
 static <T>T query(Callable<T> task)throws Exception{FutureTask<T> f=new FutureTask<T>(task);s.ui.post(f);return f.get(20,TimeUnit.SECONDS);}
 static void ok(boolean good,String text){if(!good)throw new AssertionError(text);System.out.println("PASS SETTINGS WINDOW "+(++checks)+": "+text);}
 static Point point(String id,float x,float y)throws Exception{float[] p=query(()->{Widget w=s.ui.find(id);if(w==null)throw new IllegalStateException("Missing "+id);return new float[]{w.absoluteX()+w.width()*x,w.absoluteY()+w.height()*y};});Point base=s.canvas.getLocationOnScreen();return new Point(base.x+Math.round(p[0]),base.y+Math.round(p[1]));}
 static void click(String id,float x,float y)throws Exception{Point p=point(id,x,y);robot.mouseMove(p.x,p.y);robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);Thread.sleep(90);robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);Thread.sleep(420);}
 static void key(int code)throws Exception{robot.keyPress(code);robot.keyRelease(code);Thread.sleep(300);}
 static BufferedImage backgroundPatch(){Point p=s.canvas.getLocationOnScreen();return robot.createScreenCapture(new Rectangle(p.x+232,p.y+125,12,Math.min(460,s.canvas.getHeight()-180)));}
 static double delta(BufferedImage a,BufferedImage b){long sum=0;for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++)sum+=Math.abs((a.getRGB(x,y)&255)-(b.getRGB(x,y)&255));return sum/(double)(a.getWidth()*a.getHeight());}
 public static void main(String[] args)throws Exception{
  DesktopWindow.Options opts=new DesktopWindow.Options();opts.animate=false;opts.grid=false;opts.maxFps=90;opts.title="LiquidGlass 2.4.3 material regression";
  app=new Thread(()->{try{DesktopWindow.run(opts,ui->gallery=new Gallery(ui,0));}catch(Throwable e){error=e;e.printStackTrace();}},"material-window");app.start();
  try{
   for(int i=0;i<180;i++){s=DesktopWindow.active();if(error!=null)throw new AssertionError(error);if(s!=null&&s.frames>6)break;Thread.sleep(80);}
   ok(s!=null&&s.frames>6,"real demo starts with matching native/shader resources");robot=new Robot();robot.setAutoDelay(18);
   click("openMaterialSettings",.5f,.5f);ok(query(()->s.ui.find("materialSettingsDialog")!=null),"toolbar opens the complete settings window");
   ok(query(()->s.ui.find("materialSigma")!=null&&s.ui.find("materialTint")!=null&&s.ui.find("materialGrid")!=null),"sliders and live background controls are present");
   BufferedImage before=backgroundPatch();click("materialGrid",.5f,.5f);BufferedImage after=backgroundPatch();ok(query(()->s.ui.background().grid()),"grid switch changes live state");ok(delta(before,after)>.1,"GPU background pixels gain a visible grid; not just a log message");
   click("materialSigma",.37f,.5f);float sigma=query(()->s.ui.theme().sigma);ok(sigma>8&&sigma<15,"mouse adjusts blur sigma continuously");
   click("materialBlur",.25f,.5f);ok(query(()->s.ui.theme().blur)<.4f,"blur mixture is independently adjustable");
   click("materialRefraction",.9f,.5f);ok(query(()->s.ui.theme().refraction)>25,"full-range refraction control responds to native mouse input");
   click("materialShine",.4f,.5f);ok(query(()->s.ui.theme().shine)>.45f&&query(()->s.ui.theme().shine)<.8f,"highlight strength slider binding");
   click("materialDispersion",.6f,.5f);ok(query(()->s.ui.theme().dispersion)>1,"color separation slider binding");
   click("materialTint",.45f,.5f);ok(query(()->s.ui.theme().tint)>.3f&&query(()->s.ui.theme().tint)<.6f,"tint slider updates the underlying theme");
   click("materialBlurEnabled",.5f,.5f);ok(query(()->s.ui.theme().sigma)==0,"switch disables the Gaussian pass");click("materialBlurEnabled",.5f,.5f);ok(Math.abs(query(()->s.ui.theme().sigma)-sigma)<.001f,"switch restores prior sigma instead of hardcoding 18");
   click("materialSigmaValue",.5f,.5f);robot.keyPress(KeyEvent.VK_CONTROL);key(KeyEvent.VK_A);robot.keyRelease(KeyEvent.VK_CONTROL);key(KeyEvent.VK_7);key(KeyEvent.VK_PERIOD);key(KeyEvent.VK_5);key(KeyEvent.VK_ENTER);
   ok(Math.abs(query(()->s.ui.theme().sigma)-7.5f)<.001,"editable horizontal numeric control accepts an exact sigma");
   click("materialSigmaValue",.96f,.5f);ok(Math.abs(query(()->s.ui.theme().sigma)-8f)<.001,"right plus button changes sigma by the configured step");
   click("materialSigmaValue",.04f,.5f);ok(Math.abs(query(()->s.ui.theme().sigma)-7.5f)<.001,"left minus button reverses the step");
   click("materialAnimate",.5f,.5f);ok(query(()->s.ui.background().animated()),"animation can resume from the material panel");click("materialAnimate",.5f,.5f);ok(!query(()->s.ui.background().animated()),"animation pauses again");
   key(KeyEvent.VK_ESCAPE);ok(query(()->s.ui.overlayCount())==0,"settings window closes with Escape");
   query(()->{((Sidebar)s.ui.find("navigation")).select(5);return null;});Thread.sleep(400);
   click("openMaterialSettings",.5f,.5f);ok(Math.abs(query(()->s.ui.theme().sigma)-7.5f)<.001,"settings remain accessible and values persist on the data page");
   key(KeyEvent.VK_ESCAPE);click("themeToggle",.5f,.5f);ok(!query(()->s.ui.theme().dark)&&Math.abs(query(()->s.ui.theme().sigma)-7.5f)<.001&&query(()->s.ui.background().grid()),"appearance switch retains optics and grid");
   query(()->{((Sidebar)s.ui.find("navigation")).select(6);return null;});Thread.sleep(350);
   click("fileMenu",.5f,.5f);
   Point base=s.canvas.getLocationOnScreen();float[] menu=query(()->{Widget w=s.ui.topOverlay();return new float[]{w.absoluteX()+90,w.absoluteY()+4+3*32+16};});robot.mouseMove(base.x+(int)menu[0],base.y+(int)menu[1]);robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);Thread.sleep(80);robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);Thread.sleep(450);
   ok(!query(()->s.ui.background().grid()),"the previously fake menu item now toggles the same real grid setting");
   click("openMaterialSettings",.5f,.5f);ok(!query(()->((Switch)s.ui.find("materialGrid")).selected()),"menu-to-settings synchronization");
   click("materialReset",.5f,.5f);ok(query(()->s.ui.theme().sigma)==18&&query(()->s.ui.theme().blur)==.98f,"reset restores the neutral frosted material");
   click("materialGrid",.5f,.5f);query(()->{((Sidebar)s.ui.find("navigation")).select(0);return null;});Thread.sleep(350);
   robot.mouseMove(3,3);Thread.sleep(500);Point loc=s.canvas.getLocationOnScreen();ImageIO.write(robot.createScreenCapture(new Rectangle(loc,s.canvas.getSize())),"PNG",new File("build/settings-light.png"));
   key(KeyEvent.VK_ESCAPE);click("themeToggle",.5f,.5f);click("openMaterialSettings",.5f,.5f);robot.mouseMove(3,3);Thread.sleep(350);ImageIO.write(robot.createScreenCapture(new Rectangle(loc,s.canvas.getSize())),"PNG",new File("build/settings-dark-final.png"));
   EventQueue.invokeAndWait(()->s.window.setSize(1000,690));Thread.sleep(550);ok(query(()->s.ui.find("materialSettingsDialog").absoluteY()+s.ui.find("materialSettingsDialog").height()<=s.ui.height()),"dialog remains within the resized window");
   ok(error==null,"material/background/appearance changes produce no reported GL error");
  }finally{if(s!=null)s.running=false;app.join(20000);}
  ok(!app.isAlive()&&error==null,"normal context and resource cleanup");System.out.println("TOTAL "+checks+" MATERIAL SETTINGS WINDOW CHECKS PASSED");
 }
}
