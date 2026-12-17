import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.Slider;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.concurrent.*;
import javax.imageio.ImageIO;
import java.io.File;

/** End-to-end test of the published OpticsComparison example and real input/GL framebuffer. */
public final class EdgeOpticsWindowTest {
 static DesktopWindow.Session session;static volatile Throwable failure;static Thread app;static Robot robot;static int checks;
 static <T>T query(Callable<T> c)throws Exception{FutureTask<T> f=new FutureTask<T>(c);session.ui.post(f);return f.get(20,TimeUnit.SECONDS);}
 static void ok(boolean yes,String text){if(!yes)throw new AssertionError(text);System.out.println("PASS EDGE OPTICS WINDOW "+(++checks)+": "+text);}
 static Point control(String id)throws Exception{float[] p=query(()->{Widget w=session.ui.find(id);return new float[]{w.absoluteX()+w.width()/2,w.absoluteY()+w.height()/2};});Point a=session.canvas.getLocationOnScreen();return new Point(a.x+Math.round(p[0]),a.y+Math.round(p[1]));}
 static void keyEnd(String id,int key)throws Exception{Point p=control(id);robot.mouseMove(p.x,p.y);robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);Thread.sleep(80);robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);Thread.sleep(100);robot.keyPress(key);robot.keyRelease(key);robot.mouseMove(2,2);Thread.sleep(650);}
 static BufferedImage screen(){return robot.createScreenCapture(new Rectangle(session.canvas.getLocationOnScreen(),session.canvas.getSize()));}
 static int chroma(BufferedImage a,int x,int y,int w,int h){int max=0;for(int j=y;j<y+h;j++)for(int i=x;i<x+w;i++){int p=a.getRGB(i,j),r=(p>>16)&255,g=(p>>8)&255,b=p&255;max=Math.max(max,Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b)));}return max;}
 static int delta(BufferedImage a,BufferedImage b,int x,int y,int w,int h){int max=0;for(int j=y;j<y+h;j++)for(int i=x;i<x+w;i++)for(int c=0;c<3;c++)max=Math.max(max,Math.abs(((a.getRGB(i,j)>>(8*c))&255)-((b.getRGB(i,j)>>(8*c))&255)));return max;}
 public static void main(String[] args)throws Exception{
  DesktopWindow.Options options=new DesktopWindow.Options();options.width=1360;options.height=850;options.animate=false;options.grid=true;options.maxFps=90;options.title="LiquidGlass 2.4.3 optics input test";
  app=new Thread(()->{try{DesktopWindow.run(options,OpticsComparison::create);}catch(Throwable t){failure=t;t.printStackTrace();}},"optics-window");app.start();
  try{
   for(int i=0;i<200;i++){session=DesktopWindow.active();if(failure!=null)throw new AssertionError(failure);if(session!=null&&session.frames>6)break;Thread.sleep(100);}
   ok(session!=null&&session.frames>6,"comparison example opens using the actual packaged rendering backend");robot=new Robot();robot.setAutoDelay(20);robot.mouseMove(2,2);Thread.sleep(450);
   ok(query(()->session.ui.theme().shine)>0&&query(()->session.ui.theme().dispersion)>0,"both effects are active without any manual slider adjustment");
   keyEnd("materialDispersion",KeyEvent.VK_HOME);ok(query(()->session.ui.theme().dispersion)==0,"native keyboard/input route sets chromatic offset exactly to zero");BufferedImage noColor=screen();
   keyEnd("materialDispersion",KeyEvent.VK_END);ok(query(()->session.ui.theme().dispersion)==2,"end-of-slider reaches the complete RGB range");BufferedImage color=screen();
   int noChroma=chroma(noColor,44,432,258,158),yesChroma=chroma(color,44,432,258,158);
   System.out.println("Actual window edge color spread: OFF="+noChroma+", ON="+yesChroma);
   ok(noChroma<=1&&yesChroma>=8,"actual glass edge pixels respond to RGB control while the background stays frosted");
   ok(query(()->session.ui.theme().sigma)==18&&query(()->session.ui.theme().blur)==.98f,"adjusting dispersion leaves the requested strong blur unchanged");
   keyEnd("materialShine",KeyEvent.VK_HOME);BufferedImage unlit=screen();keyEnd("materialShine",KeyEvent.VK_END);BufferedImage lit=screen();
   int gain=delta(unlit,lit,338,182,258,158);System.out.println("Actual window contour highlight pixel delta="+gain);
   ok(query(()->session.ui.theme().shine)==1.5f&&gain>=12,"real highlight slider changes contour pixels, not only a numeric label");
   ok(chroma(lit,338,182,258,158)<=1,"highlight-only comparison stays monochrome even when global dispersion is enabled");
   query(()->{session.ui.find("materialReset").activate();return null;});Thread.sleep(450);
   ok(query(()->session.ui.theme().shine)==.82f&&query(()->session.ui.theme().dispersion)==.85f,"restore-default restores both nonzero effects");
   ImageIO.write(screen(),"PNG",new File("build/243-optics-live-window.png"));
   ok(failure==null,"all live optical input operations render without reported GL errors");
  }finally{if(session!=null)session.running=false;app.join(20000);}
  ok(!app.isAlive()&&failure==null,"example exits and releases its context normally");
  System.out.println("TOTAL "+checks+" EDGE OPTICS WINDOW CHECKS PASSED");
 }
}
