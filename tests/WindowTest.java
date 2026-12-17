import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
import polaris.sdk.ui.controls.Button;
import polaris.sdk.ui.controls.Dialog;
import polaris.sdk.ui.controls.Label;
import polaris.sdk.ui.controls.TextField;
import polaris.sdk.ui.demo.Gallery;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import javax.imageio.ImageIO;

/** Real AWT/OpenGL window tests using native desktop mouse/keyboard events. */
public final class WindowTest {
 static DesktopWindow.Session s;static Robot robot;static int checks;static Thread app;static final AtomicReference<Throwable> error=new AtomicReference<Throwable>();
 interface Query<T>{T run();}
 static <T>T query(Query<T> q)throws Exception{FutureTask<T> t=new FutureTask<T>(()->q.run());s.ui.post(t);return t.get(8,TimeUnit.SECONDS);}
 static void ok(boolean cond,String label){if(!cond)throw new AssertionError(label);System.out.println("PASS WINDOW "+(++checks)+": "+label);}
 static void pause()throws Exception{Thread.sleep(350);}
 static Widget widget(String id)throws Exception{return query(()->s.ui.find(id));}
 static void page(int index)throws Exception{query(()->{((Sidebar)s.ui.find("navigation")).select(index);return null;});pause();}
 static Point point(String id,float rx,float ry)throws Exception{float[] box=query(()->{Widget w=s.ui.find(id);if(w==null)throw new IllegalStateException("Missing "+id);return new float[]{w.absoluteX(),w.absoluteY(),w.width(),w.height()};});Point o=s.canvas.getLocationOnScreen();return new Point(o.x+Math.round(box[0]+box[2]*rx),o.y+Math.round(box[1]+box[3]*ry));}
 static void click(String id)throws Exception{clickAt(point(id,.5f,.5f),InputEvent.BUTTON1_DOWN_MASK);}
 static void clickAt(Point p,int button)throws Exception{robot.mouseMove(p.x,p.y);robot.mousePress(button);robot.delay(90);robot.mouseRelease(button);pause();}
 static void key(int k)throws Exception{robot.keyPress(k);robot.delay(50);robot.keyRelease(k);pause();}
 static void chord(int mod,int k)throws Exception{robot.keyPress(mod);robot.keyPress(k);robot.delay(60);robot.keyRelease(k);robot.keyRelease(mod);pause();}
 static void type(String text)throws Exception{for(char c:text.toCharArray()){int k=KeyEvent.getExtendedKeyCodeForChar(c);boolean shift=Character.isUpperCase(c);if(shift)robot.keyPress(KeyEvent.VK_SHIFT);robot.keyPress(k);robot.keyRelease(k);if(shift)robot.keyRelease(KeyEvent.VK_SHIFT);}pause();}
 static void clickFocusedButton(String text)throws Exception{float[] b=query(()->{Widget w=findText(s.ui.topOverlay(),text);if(w==null)throw new IllegalStateException(text);return new float[]{w.absoluteX()+w.width()/2,w.absoluteY()+w.height()/2};});Point o=s.canvas.getLocationOnScreen();clickAt(new Point(o.x+(int)b[0],o.y+(int)b[1]),InputEvent.BUTTON1_DOWN_MASK);}
 static Widget findText(Widget root,String text){if(root==null)return null;if(root.text().equals(text))return root;for(Widget c:root.children()){Widget w=findText(c,text);if(w!=null)return w;}return null;}
 static void snapshot(String name)throws Exception{Point o=s.canvas.getLocationOnScreen();BufferedImage img=robot.createScreenCapture(new Rectangle(o,s.canvas.getSize()));ImageIO.write(img,"PNG",new File("build/"+name+".png"));}
 public static void main(String[] args)throws Exception{
  DesktopWindow.Options options=new DesktopWindow.Options();options.animate=false;options.title="LiquidGlass UI — Window Tests";
  app=new Thread(()->{try{DesktopWindow.run(options,ui->new Gallery(ui,0));}catch(Throwable e){error.set(e);e.printStackTrace();}},"renderer");app.start();
  try{
   for(int i=0;i<100;i++){s=DesktopWindow.active();if(s!=null&&s.frames>=2)break;if(error.get()!=null)throw new RuntimeException(error.get());Thread.sleep(100);}
   ok(s!=null&&s.frames>=2,"real OpenGL gallery creates and renders");robot=new Robot();robot.setAutoDelay(35);robot.mouseMove(5,5);pause();
   page(1);click("basicCheckbox");ok(query(()->((CheckBox)s.ui.find("basicCheckbox")).selected()),"native mouse checkbox toggle");key(KeyEvent.VK_SPACE);ok(!query(()->((CheckBox)s.ui.find("basicCheckbox")).selected()),"Space activates focused checkbox");
   click("basicToggle");ok(query(()->((ToggleButton)s.ui.find("basicToggle")).selected()),"toggle button retains state");
   Widget old=query(()->s.ui.focused());key(KeyEvent.VK_TAB);ok(query(()->s.ui.focused())!=old,"Tab reaches toolkit instead of AWT traversal");
   page(2);click("textEditor");chord(KeyEvent.VK_CONTROL,KeyEvent.VK_A);type("Glass");ok(query(()->((TextField)s.ui.find("textEditor")).value().equals("Glass")),"text selection replacement via actual keyboard");
   chord(KeyEvent.VK_CONTROL,KeyEvent.VK_Z);ok(!query(()->((TextField)s.ui.find("textEditor")).value().equals("Glass")),"Ctrl Z undo");chord(KeyEvent.VK_CONTROL,KeyEvent.VK_Y);ok(query(()->((TextField)s.ui.find("textEditor")).value().equals("Glass")),"Ctrl Y redo");
   chord(KeyEvent.VK_CONTROL,KeyEvent.VK_A);chord(KeyEvent.VK_CONTROL,KeyEvent.VK_C);key(KeyEvent.VK_END);chord(KeyEvent.VK_CONTROL,KeyEvent.VK_V);ok(query(()->((TextField)s.ui.find("textEditor")).value().equals("GlassGlass")),"system clipboard copy/paste");
   click("passwordEditor");chord(KeyEvent.VK_CONTROL,KeyEvent.VK_A);type("secret");ok(query(()->((PasswordField)s.ui.find("passwordEditor")).value().equals("secret")),"password editor receives keyboard events");
   click("hotkeyEditor");chord(KeyEvent.VK_CONTROL,KeyEvent.VK_J);ok(query(()->((KeyBindingField)s.ui.find("hotkeyEditor")).text().contains("J")),"shortcut capture receives chord");
   query(()->{s.ui.focus(s.ui.find("comboSelect"));return null;});pause();click("comboSelect");ok(query(()->s.ui.overlayCount())==1,"dropdown opens a real overlay");key(KeyEvent.VK_DOWN);key(KeyEvent.VK_ENTER);ok(query(()->((ComboSelect)s.ui.find("comboSelect")).selectedIndex())==1,"dropdown keyboard selection commits");
   page(3);Point a=point("valueSlider",.15f,.5f),b=point("valueSlider",.8f,.5f);robot.mouseMove(a.x,a.y);robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);for(int i=1;i<=8;i++)robot.mouseMove(a.x+(b.x-a.x)*i/8,a.y);robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);pause();
   ok(query(()->((Slider)s.ui.find("valueSlider")).value())>60,"slider drag changes numeric value");
   page(4);boolean expanded=query(()->((Accordion)s.ui.find("accordion")).expanded());clickAt(point("accordion",.5f,.12f),InputEvent.BUTTON1_DOWN_MASK);ok(query(()->((Accordion)s.ui.find("accordion")).expanded())!=expanded,"accordion toggles visibility");
   page(5);clickAt(point("dataTable",.85f,.07f),InputEvent.BUTTON1_DOWN_MASK);ok(query(()->((Table)s.ui.find("dataTable")).cell(0,2).value()).equals("3"),"numeric table header sorting");
   Point cell=point("dataTable",.15f,.25f);robot.mouseMove(cell.x,cell.y);for(int i=0;i<2;i++){robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);robot.delay(70);}pause();
   ok(query(()->s.ui.topOverlay() instanceof Modal),"double-click table cell opens editor");type("Edited");key(KeyEvent.VK_ENTER);ok(query(()->s.ui.overlayCount())==0,"Enter commits cell editor and closes modal");
   page(6);click("showModal");ok(query(()->s.ui.topOverlay() instanceof Modal),"modal opens");snapshot("window-modal");
   click("rightClickTarget");ok(query(()->s.ui.overlayCount())==1,"modal blocks background activation");click("closeModal");ok(query(()->s.ui.overlayCount())==0,"modal close button works");
   clickAt(point("rightClickTarget",.5f,.5f),InputEvent.BUTTON3_DOWN_MASK);ok(query(()->s.ui.topOverlay() instanceof RightClickMenu),"right-click context menu");key(KeyEvent.VK_ESCAPE);ok(query(()->s.ui.overlayCount())==0,"Escape dismisses context menu");
   page(7);click("datePicker");ok(query(()->s.ui.overlayCount())==1,"date calendar opens");key(KeyEvent.VK_RIGHT);key(KeyEvent.VK_ENTER);ok(query(()->((DatePicker)s.ui.find("datePicker")).value().toString()).equals("2026-09-28"),"date keyboard movement and commit");
   click("colorPicker");ok(query(()->s.ui.topOverlay()!=null),"GPU color picker popup opens");snapshot("window-color");int beforeColor=query(()->((ColorPicker)s.ui.find("colorPicker")).color());float[] area=query(()->new float[]{s.ui.topOverlay().absoluteX()+90,s.ui.topOverlay().absoluteY()+75});Point origin=s.canvas.getLocationOnScreen();clickAt(new Point(origin.x+(int)area[0],origin.y+(int)area[1]),InputEvent.BUTTON1_DOWN_MASK);ok(query(()->((ColorPicker)s.ui.find("colorPicker")).color())!=beforeColor,"color plane drag/select updates ARGB value");key(KeyEvent.VK_ESCAPE);
   click("filePicker");ok(query(()->s.ui.topOverlay() instanceof FileBrowser),"in-library file browser opens without Swing chooser");Thread.sleep(500);snapshot("window-file");key(KeyEvent.VK_ESCAPE);
   chord(KeyEvent.VK_CONTROL,KeyEvent.VK_K);ok(query(()->s.ui.topOverlay() instanceof CommandPalette),"global Ctrl K opens command palette");snapshot("window-commands");key(KeyEvent.VK_ESCAPE);
   EventQueue.invokeAndWait(()->s.window.setSize(1030,740));Thread.sleep(650);ok(s.canvas.getWidth()<1360,"real native canvas resizes");snapshot("window-resized");
   ok(error.get()==null&&s.frames>20,"continued OpenGL rendering reports no exception");
  }finally{if(s!=null)s.running=false;app.join(12000);}
  ok(!app.isAlive(),"context and window cleanly close");if(error.get()!=null)throw new AssertionError(error.get());System.out.println("TOTAL "+checks+" REAL WINDOW CHECKS PASSED");
 }
}
