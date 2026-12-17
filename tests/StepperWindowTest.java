import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
import polaris.sdk.ui.demo.Gallery;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import javax.imageio.ImageIO;

/** Uses actual native window events and captures actual framebuffer presentation. */
public final class StepperWindowTest {
 static DesktopWindow.Session session;static Robot robot;static Thread app;static int passed,index;
 static final AtomicReference<Throwable> error=new AtomicReference<Throwable>();
 static final java.util.List<Long> stamps=new ArrayList<Long>();static long start;
 static <T>T query(Callable<T> q)throws Exception{FutureTask<T> t=new FutureTask<T>(q);session.ui.post(t);return t.get(10,TimeUnit.SECONDS);}
 static void ok(boolean b,String name){if(!b)throw new AssertionError(name);System.out.println("PASS STEPPER WINDOW "+(++passed)+": "+name);}
 static void pause()throws Exception{Thread.sleep(230);}
 static Point at(String id,float x,float y)throws Exception{float[] rect=query(()->{Widget w=session.ui.find(id);if(w==null)throw new IllegalStateException(id);return new float[]{w.absoluteX(),w.absoluteY(),w.width(),w.height()};});Point o=session.canvas.getLocationOnScreen();return new Point(o.x+Math.round(rect[0]+x*rect[2]),o.y+Math.round(rect[1]+y*rect[3]));}
 static void move(String id,float x)throws Exception{Point p=at(id,x,.5f);robot.mouseMove(p.x,p.y);}
 static void click(String id,float x)throws Exception{move(id,x);robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);robot.delay(45);robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);pause();}
 static void key(int key)throws Exception{robot.keyPress(key);robot.delay(20);robot.keyRelease(key);pause();}
 static void chord(int mod,int key)throws Exception{robot.keyPress(mod);robot.keyPress(key);robot.delay(25);robot.keyRelease(key);robot.keyRelease(mod);pause();}
 static void capture(String file,boolean entire)throws Exception{
  Point origin=session.canvas.getLocationOnScreen();Rectangle region;
  if(entire)region=new Rectangle(origin,session.canvas.getSize());
  else{float[] b=query(()->{Widget w=session.ui.topOverlay();return new float[]{w.absoluteX(),w.absoluteY(),w.width(),w.height()};});region=new Rectangle(origin.x+(int)b[0]-10,origin.y+(int)b[1]-10,(int)b[2]+20,(int)b[3]+20);}
  ImageIO.write(robot.createScreenCapture(region),"PNG",new File(file));
 }
 static Rectangle crop;
 static void frames(int n)throws Exception{for(int i=0;i<n;i++){Thread.sleep(22);BufferedImage img=robot.createScreenCapture(crop);stamps.add(System.nanoTime()-start);ImageIO.write(img,"PNG",new File(String.format("build/stepper-frames/%03d.png",index++)));}}
 public static void main(String[] args)throws Exception{
  new File("build/stepper-frames").mkdirs();DesktopWindow.Options options=new DesktopWindow.Options();options.animate=false;options.title="LiquidGlass — horizontal stepper";
  app=new Thread(()->{try{DesktopWindow.run(options,u->new Gallery(u,7));}catch(Throwable t){error.set(t);t.printStackTrace();}},"stepper-render");app.start();
  try{
   for(int i=0;i<150;i++){session=DesktopWindow.active();if(session!=null&&session.frames>3)break;if(error.get()!=null)throw new RuntimeException(error.get());Thread.sleep(100);}
   ok(session!=null&&session.frames>3,"gallery starts on the native OpenGL backend");robot=new Robot();robot.setAutoDelay(6);robot.mouseMove(5,5);Thread.sleep(550);
   click("timePicker",.5f);Thread.sleep(450);ok(query(()->session.ui.topOverlay()!=null&&session.ui.find("timeHour")!=null),"time picker opens three horizontal editors");
   capture("build/stepper-time-dark.png",false);capture("build/stepper-overview.png",true);
   ok(query(()->{Widget a=session.ui.find("timeHour"),b=session.ui.find("timeMinute"),c=session.ui.find("timeSecond");return Math.abs(a.width()-c.width())<.02&&Math.abs(b.x()-a.x()-a.width()-12)<.02&&Math.abs(c.x()-b.x()-b.width()-12)<.02;}),"real modal contains equal-width columns separated by 12 logical units");
   click("timeHour",.12f);ok(query(()->((Spinner)session.ui.find("timeHour")).number()==13),"left minus receives native click and decrements hours");
   click("timeMinute",.88f);ok(query(()->((Spinner)session.ui.find("timeMinute")).number()==31),"right plus increments minutes");
   click("timeSecond",.88f);ok(query(()->((Spinner)session.ui.find("timeSecond")).number()==1),"seconds uses the same action layout");
   click("timeHour",.5f);chord(KeyEvent.VK_CONTROL,KeyEvent.VK_A);key(KeyEvent.VK_2);key(KeyEvent.VK_2);key(KeyEvent.VK_ENTER);
   ok(query(()->((Spinner)session.ui.find("timeHour")).number()==22),"center field still supports select-all and direct typing");
   key(KeyEvent.VK_UP);click("timeHour",.88f);ok(query(()->((Spinner)session.ui.find("timeHour")).number()==23),"keyboard and pointer respect the upper hour limit");
   click("timeApply",.5f);ok(query(()->((TimePicker)session.ui.find("timePicker")).value().equals(LocalTime.of(23,31,1))&&session.ui.overlayCount()==0),"confirm returns the exact values and closes modal");
   query(()->{((TimePicker)session.ui.find("timePicker")).value(LocalTime.of(14,30));return null;});click("timePicker",.5f);Thread.sleep(450);
   query(()->{session.ui.theme(Theme.light());return null;});Thread.sleep(450);robot.mouseMove(10,10);capture("build/stepper-time-light.png",false);
   ok(query(()->!session.ui.theme().dark&&session.ui.find("timeHour")!=null),"light appearance renders the same frameless editor");
   query(()->{session.ui.theme(Theme.dark());return null;});Thread.sleep(450);
   float[] b=query(()->{Widget w=session.ui.topOverlay();return new float[]{w.absoluteX(),w.absoluteY(),w.width(),w.height()};});Point origin=session.canvas.getLocationOnScreen();crop=new Rectangle(origin.x+(int)b[0]-10,origin.y+(int)b[1]-10,(int)b[2]+20,(int)b[3]+20);start=System.nanoTime();
   robot.mouseMove(5,5);frames(6);
   move("timeHour",.12f);frames(3);robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);frames(5);robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);frames(9);
   move("timeMinute",.88f);frames(2);robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);frames(5);robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);frames(9);
   move("timeSecond",.88f);robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);frames(4);robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);frames(9);
   robot.mouseMove(5,5);frames(6);capture("build/stepper-time-after.png",false);
   ok(query(()->((Spinner)session.ui.find("timeHour")).number()==13&&((Spinner)session.ui.find("timeMinute")).number()==31&&((Spinner)session.ui.find("timeSecond")).number()==1),"recorded animation corresponds to real pointer-driven value changes");
   PrintWriter times=new PrintWriter(new File("build/stepper-frames/timestamps-ns.txt"));for(long t:stamps)times.println(t);times.close();System.out.println("Captured "+index+" real window frames");
   query(()->{session.ui.topOverlay().bounds(410,300,368,session.ui.topOverlay().height());session.ui.layout();return null;});pause();capture("build/stepper-time-narrow.png",false);
   ok(query(()->{Widget a=session.ui.find("timeHour"),c=session.ui.find("timeSecond"),d=session.ui.topOverlay();return Math.abs(a.width()-c.width())<.02&&Math.abs(d.width()-c.x()-c.width()-16)<.02;}),"narrower modal preserves equal gaps and final right inset");
   key(KeyEvent.VK_ESCAPE);click("colorPicker",.5f);pause();capture("build/stepper-color.png",false);
   ok(query(()->session.ui.find("colorHex")!=null&&session.ui.find("colorDone")!=null),"color picker composite remains interactive with shared spacing");
   click("colorDone",.5f);ok(query(()->session.ui.overlayCount()==0),"color picker done action remains reachable");
   ok(error.get()==null&&session.frames>25,"all checked frames render without reported GL error");
  }finally{if(session!=null)session.running=false;app.join(15000);}
  ok(!app.isAlive()&&error.get()==null,"renderer and native context close cleanly");System.out.println("TOTAL "+passed+" STEPPER WINDOW CHECKS PASSED");
 }
}
