import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
import polaris.sdk.ui.demo.Gallery;
import polaris.sdk.ui.samples.*;
import java.awt.*;
import polaris.sdk.ui.controls.ScrollPane;
import polaris.sdk.ui.controls.TextField;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.util.concurrent.*;

/** Native window / GPU / Robot interactions for the scene category, not static screenshots. */
public final class SceneExamplesWindowTest {
 static DesktopWindow.Session s;static Gallery gallery;static Robot robot;static Thread app;static volatile Throwable error;static int checks;
 static <T>T query(Callable<T> c)throws Exception{FutureTask<T> f=new FutureTask<T>(c);s.ui.post(f);return f.get(25,TimeUnit.SECONDS);}
 static void ok(boolean value,String text){if(!value)throw new AssertionError(text);System.out.println("PASS SCENE WINDOW "+(++checks)+": "+text);}
 static void waitFrames()throws Exception{Thread.sleep(380);}
 static Point point(String id,float x,float y)throws Exception{float[] p=query(()->{Widget w=s.ui.find(id);if(w==null)throw new IllegalArgumentException("Missing "+id);return new float[]{w.absoluteX()+w.width()*x,w.absoluteY()+w.height()*y};});Point a=s.canvas.getLocationOnScreen();return new Point(a.x+Math.round(p[0]),a.y+Math.round(p[1]));}
 static void clickPoint(Point p)throws Exception{robot.mouseMove(p.x,p.y);robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);Thread.sleep(75);robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);waitFrames();}
 static void click(String id,float x,float y)throws Exception{clickPoint(point(id,x,y));}
 static void key(int key)throws Exception{robot.keyPress(key);robot.keyRelease(key);waitFrames();}
 static void type(String id,String text)throws Exception{click(id,.5f,.5f);Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text),null);robot.keyPress(KeyEvent.VK_CONTROL);key(KeyEvent.VK_A);key(KeyEvent.VK_V);robot.keyRelease(KeyEvent.VK_CONTROL);waitFrames();}
 static void scene(String id)throws Exception{query(()->{((ScrollPane)s.ui.find("pageViewport")).scroll(0);return null;});waitFrames();click("scene.tab."+id,.5f,.5f);}
 static void reveal(String id)throws Exception{query(()->{s.ui.focus(s.ui.find(id));return null;});waitFrames();}
 static void drag(String id,float from,float to)throws Exception{Point a=point(id,from,.5f),b=point(id,to,.5f);robot.mouseMove(a.x,a.y);robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);for(int i=1;i<=14;i++){robot.mouseMove(a.x+(b.x-a.x)*i/14,a.y+(b.y-a.y)*i/14);Thread.sleep(16);}robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);waitFrames();}
 static void shot(String name)throws Exception{robot.mouseMove(2,2);Thread.sleep(450);Point p=s.canvas.getLocationOnScreen();ImageIO.write(robot.createScreenCapture(new Rectangle(p,s.canvas.getSize())),"PNG",new File("build/scenes/"+name+".png"));}
 public static void main(String[] args)throws Exception{
  new File("build/scenes").mkdirs();DesktopWindow.Options options=new DesktopWindow.Options();options.grid=true;options.animate=false;options.maxFps=90;
  app=new Thread(()->{try{DesktopWindow.run(options,ui->gallery=new Gallery(ui,0));}catch(Throwable e){error=e;e.printStackTrace();}},"scene-window");app.start();
  try{
   for(int i=0;i<200;i++){s=DesktopWindow.active();if(error!=null)throw new AssertionError(error);if(s!=null&&s.frames>=6)break;Thread.sleep(70);}ok(s!=null&&s.frames>=6,"published gallery opens in a real OpenGL window");robot=new Robot();robot.setAutoDelay(14);
   float[] nav=query(()->{Rect r=((Sidebar)s.ui.find("navigation")).rowBounds(9);return new float[]{r.x+r.w*.5f,r.y+r.h*.5f};});Point base=s.canvas.getLocationOnScreen();clickPoint(new Point(base.x+(int)nav[0],base.y+(int)nav[1]));
   ok(query(()->s.ui.find("scene.food")!=null),"sidebar click opens a separate scene examples category");
   click("food.add.0",.5f,.5f);click("food.add.1",.5f,.5f);ok(query(()->((FoodScene)gallery.sceneExamples().scene(0)).cart().count())==2,"food add buttons update the cart");
   click("food.coupon",.1f,.5f);ok(query(()->((FoodScene)gallery.sceneExamples().scene(0)).cart().total())==5500,"coupon updates displayed checkout amount");
   click("food.qty.0",.97f,.5f);ok(query(()->((FoodScene)gallery.sceneExamples().scene(0)).cart().quantity(0))==2,"embedded horizontal plus button changes cart quantity");
   type("food.search","柠檬");ok(query(()->((FoodScene)gallery.sceneExamples().scene(0)).visibleProducts())==1,"menu search responds to actual text input");type("food.search","");
   shot("food-live");click("food.checkout",.5f,.5f);ok(query(()->s.ui.find("food.confirm")!=null),"checkout confirmation modal opens");shot("food-order");click("food.commit",.5f,.5f);
   ok(query(()->((FoodScene)gallery.sceneExamples().scene(0)).orderCount())==1&&query(()->((FoodScene)gallery.sceneExamples().scene(0)).cart().count())==0,"confirm creates local receipt and clears cart");
   scene("chat");ok(query(()->s.ui.find("chat.composer")!=null),"chat scene selected through segmented navigation");
   type("chat.composer","收到，我们来测试一下真实输入与消息气泡。");click("chat.send",.5f,.5f);Thread.sleep(1100);
   ok(query(()->((ChatScene)gallery.sceneExamples().scene(1)).messages(0).size())==5,"sent message and local automatic reply appear");
   type("chat.composer","留在这个会话的草稿");Rect contact=query(()->((ListBox)s.ui.find("chat.list")).rowBounds(1));base=s.canvas.getLocationOnScreen();clickPoint(new Point(base.x+(int)contact.x+60,base.y+(int)contact.y+20));
   ok(query(()->((ChatScene)gallery.sceneExamples().scene(1)).selectedContact())==1,"native contact row click changes conversation");
   contact=query(()->((ListBox)s.ui.find("chat.list")).rowBounds(0));base=s.canvas.getLocationOnScreen();clickPoint(new Point(base.x+(int)contact.x+60,base.y+(int)contact.y+20));
   ok(query(()->((TextField)s.ui.find("chat.composer")).value()).contains("草稿"),"conversation draft survives switching");shot("chat-live");
   scene("client");int count=query(()->((ClientScene)gallery.sceneExamples().scene(2)).enabledCount());click("client.toggle.KillAura",.1f,.5f);
   ok(query(()->((ClientScene)gallery.sceneExamples().scene(2)).enabledCount())==count+1,"client module switch changes local state");click("client.inspect.Velocity",.5f,.5f);
   ok(query(()->((ClientScene)gallery.sceneExamples().scene(2)).selectedModule().name).equals("Velocity"),"module parameter button changes inspector");
   drag("client.strength",.5f,.77f);double strength=query(()->((ClientScene)gallery.sceneExamples().scene(2)).selectedModule().strength);ok(strength>70&&strength<90,"inspector strength responds to continuous drag");
   click("client.key",.5f,.5f);key(KeyEvent.VK_F6);ok(query(()->((ClientScene)gallery.sceneExamples().scene(2)).selectedModule().shortcut).contains("F6"),"actual key press is captured by binding control");
   click("client.save",.5f,.5f);drag("client.strength",.76f,.2f);reveal("client.restore");click("client.restore",.5f,.5f);ok(Math.abs(query(()->((ClientScene)gallery.sceneExamples().scene(2)).selectedModule().strength)-strength)<.01,"snapshot restores changed module value");
   query(()->{((ScrollPane)s.ui.find("pageViewport")).scroll(0);return null;});waitFrames();shot("client-live");
   scene("music");click("music.play",.5f,.5f);Thread.sleep(650);double position=query(()->((MusicScene)gallery.sceneExamples().scene(3)).position());ok(position>.3,"play action advances simulated timeline");click("music.play",.5f,.5f);position=query(()->((MusicScene)gallery.sceneExamples().scene(3)).position());Thread.sleep(450);ok(Math.abs(query(()->((MusicScene)gallery.sceneExamples().scene(3)).position())-position)<.001,"pause holds timeline");
   drag("music.progress",.03f,.6f);ok(query(()->((MusicScene)gallery.sceneExamples().scene(3)).position())>110,"seeking works through actual slider drag");click("music.next",.5f,.5f);ok(query(()->((MusicScene)gallery.sceneExamples().scene(3)).trackIndex())==1,"next control changes track");click("music.like",.5f,.5f);ok(query(()->((MusicScene)gallery.sceneExamples().scene(3)).liked(1)),"track can be favorited");shot("music-live");
   scene("settings");type("settings.nickname","测试用户");reveal("settings.apply");click("settings.apply",.5f,.5f);ok(query(()->((SettingsScene)gallery.sceneExamples().scene(4)).savedName()).equals("测试用户"),"preferences form applies typed values");
   type("settings.nickname","未应用");click("settings.undo",.5f,.5f);ok(query(()->((TextField)s.ui.find("settings.nickname")).value()).equals("测试用户"),"undo restores applied state");
   query(()->{((ScrollPane)s.ui.find("pageViewport")).scroll(0);return null;});waitFrames();float shine=query(()->s.ui.theme().shine),dispersion=query(()->s.ui.theme().dispersion);
   click("settings.appearance",.75f,.5f);ok(!query(()->s.ui.theme().dark),"real theme is changed by sample appearance selector");ok(query(()->s.ui.theme().shine)==shine&&query(()->s.ui.theme().dispersion)==dispersion,"optical parameters survive appearance change");shot("settings-light");
   scene("files");ok(query(()->((FilesScene)gallery.sceneExamples().scene(5)).shownCount())==6,"virtual workspace opens with sample entries");
   click("files.create",.5f,.5f);type("files.nameInput","窗口测试目录");click("files.nameCommit",.5f,.5f);ok(query(()->((FilesScene)gallery.sceneExamples().scene(5)).shownCount())==7,"create folder uses the actual modal and input controls");
   type("files.search","窗口测试");ok(query(()->((FilesScene)gallery.sceneExamples().scene(5)).shownCount())==1,"explorer filter is connected");click("files.views",.75f,.5f);ok(query(()->s.ui.find("files.grid").visible()),"grid view is a real control switch");click("files.grid",.14f,.13f);click("files.rename",.5f,.5f);
   ok(query(()->s.ui.find("files.nameDialog")!=null),"selected grid item opens rename dialog");type("files.nameInput","已重命名");click("files.nameCommit",.5f,.5f);type("files.search","");ok(query(()->{for(FilesScene.Entry e:((FilesScene)gallery.sceneExamples().scene(5)).entries())if(e.name.equals("已重命名"))return true;return false;}),"rename persists in in-memory file model");shot("files-light");
   // The existing material controller must remain reachable from the new category.
   click("openMaterialSettings",.5f,.5f);ok(query(()->s.ui.find("materialShine")!=null&&s.ui.find("materialDispersion")!=null),"complete LiquidGlass controller remains available");key(KeyEvent.VK_ESCAPE);
   scene("food");ok(query(()->((FoodScene)gallery.sceneExamples().selectedScene()).orderCount())==1,"session state retained after visiting all six scenes");
   click("themeToggle",.5f,.5f);EventQueue.invokeAndWait(()->s.window.setSize(1000,700));Thread.sleep(700);
   ok(query(()->s.ui.find("food.bag").x())==0,"narrow window stacks the shopping bag instead of squeezing controls");
   // Scroll with native wheel; bottom content is reachable, rather than clipped by an incorrect extent.
   Point cp=point("pageViewport",.87f,.65f);robot.mouseMove(cp.x,cp.y);robot.mouseWheel(18);Thread.sleep(850);ok(query(()->((ScrollPane)s.ui.find("pageViewport")).scroll())>200,"actual wheel scroll reaches stacked content");shot("food-narrow");
   ok(error==null,"no Java exceptions or reported GL errors through interactions");
  }finally{if(s!=null)s.running=false;app.join(25000);}
  ok(!app.isAlive()&&error==null,"normal rendering shutdown and resource cleanup");System.out.println("TOTAL "+checks+" SCENE WINDOW CHECKS PASSED");
 }
}
