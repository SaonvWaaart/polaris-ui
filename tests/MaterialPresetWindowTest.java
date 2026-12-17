import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
import polaris.sdk.ui.demo.Gallery;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.util.concurrent.*;

/** Actual desktop mouse/keyboard interaction, followed by model and rendered-pixel checks. */
public final class MaterialPresetWindowTest {
    static DesktopWindow.Session s;static Robot robot;static Thread app;static volatile Throwable error;static volatile Gallery gallery;static int checks;
    static <T>T query(Callable<T> task)throws Exception{FutureTask<T> f=new FutureTask<T>(task);s.ui.post(f);return f.get(25,TimeUnit.SECONDS);}
    static void ok(boolean value,String message){if(!value)throw new AssertionError(message);System.out.println("PASS PRESET WINDOW "+(++checks)+": "+message);}
    static void settle()throws Exception{long target=s.frames+4;for(int i=0;i<160&&s.frames<target;i++){if(error!=null)throw new AssertionError(error);Thread.sleep(30);}if(s.frames<target)throw new AssertionError("render thread stalled");}
    static Point point(String id)throws Exception{float[] xy=query(()->{Widget w=s.ui.find(id);if(w==null)throw new IllegalStateException(id);return new float[]{w.absoluteX()+w.width()/2,w.absoluteY()+w.height()/2};});Point p=s.canvas.getLocationOnScreen();return new Point(p.x+Math.round(xy[0]),p.y+Math.round(xy[1]));}
    static void click(String id)throws Exception{Point p=point(id);robot.mouseMove(p.x,p.y);robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);Thread.sleep(85);robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);settle();}
    static void escape()throws Exception{robot.keyPress(KeyEvent.VK_ESCAPE);robot.keyRelease(KeyEvent.VK_ESCAPE);settle();}
    static BufferedImage capture(String name)throws Exception{robot.mouseMove(4,4);settle();Point p=s.canvas.getLocationOnScreen();BufferedImage image=robot.createScreenCapture(new Rectangle(p,s.canvas.getSize()));ImageIO.write(image,"PNG",new File("build/presets-"+name+".png"));return image;}
    static double delta(BufferedImage a,BufferedImage b){long sum=0,n=0;for(int y=30;y<a.getHeight()-30;y+=3)for(int x=30;x<a.getWidth()-30;x+=3){int av=a.getRGB(x,y),bv=b.getRGB(x,y);for(int k=0;k<3;k++)sum+=Math.abs((av>>(k*8)&255)-(bv>>(k*8)&255));n+=3;}return sum/(double)n;}
    public static void main(String[] args)throws Exception{
        DesktopWindow.Options options=new DesktopWindow.Options();options.animate=false;options.grid=true;options.maxFps=60;options.title="LiquidGlass 2.4.5 — Material Presets";
        app=new Thread(()->{try{DesktopWindow.run(options,ui->gallery=new Gallery(ui,0));}catch(Throwable e){error=e;e.printStackTrace();}},"preset-window");app.start();
        try{
            for(int i=0;i<200;i++){s=DesktopWindow.active();if(error!=null)throw new AssertionError(error);if(s!=null&&s.frames>5)break;Thread.sleep(80);}
            ok(s!=null&&s.frames>5,"real OpenGL gallery is running");robot=new Robot();robot.setAutoDelay(15);
            click("openMaterialSettings");ok(query(()->s.ui.find("materialMorden")!=null&&s.ui.find("materialLiquidGlass")!=null&&s.ui.find("materialNormal")!=null),"all three named buttons are visible in the shared settings panel");
            BufferedImage[] images=new BufferedImage[3];
            for(int i=0;i<3;i++){final int preset=i;click(MaterialPresetTest.IDS[i]);
                ok(query(()->MaterialPresetTest.exact(s.ui.theme(),preset)&&MaterialPresetTest.synchronizedFields(s.ui,preset)),"mouse activation applies every requested value: "+MaterialPresetTest.NAMES[i]);
                ok(query(()->s.ui.background().grid()&&!s.ui.background().animated()),"grid and background animation unchanged");
                images[i]=capture(MaterialPresetTest.NAMES[i].toLowerCase(java.util.Locale.ROOT));
            }
            ok(delta(images[0],images[1])>.2,"Morden / LiquidGlass produce different actual OpenGL pixels");
            ok(delta(images[1],images[2])>.2,"Normal is rendered differently, not just relabeled");
            click("materialLiquidGlass");escape();click("themeToggle");click("openMaterialSettings");
            ok(query(()->!s.ui.theme().dark&&MaterialPresetTest.exact(s.ui.theme(),1)),"selected material survives light appearance toggle and reopening");
            capture("light");escape();query(()->{gallery.openScene(0);return null;});settle();click("openMaterialSettings");
            click("materialMorden");ok(query(()->MaterialPresetTest.exact(s.ui.theme(),0)&&gallery.sceneExamples()!=null),"same templates work over composed application scenes");
            escape();click("themeToggle");query(()->{gallery.page(0);return null;});settle();click("openMaterialSettings");click("materialLiquidGlass");
            capture("final");
            EventQueue.invokeAndWait(()->s.window.setSize(990,680));settle();
            ok(query(()->{Widget d=s.ui.find("materialSettingsDialog");return d.absoluteX()+d.width()<=s.ui.width()+1&&d.absoluteY()+d.height()<=s.ui.height()+1;}),"settings dialog stays within a resized window");
            click("materialNormal");ok(query(()->MaterialPresetTest.exact(s.ui.theme(),2)),"templates remain clickable after resize");
            ok(error==null,"no reported shader or OpenGL error");
        }finally{if(s!=null)s.running=false;app.join(25000);}
        ok(!app.isAlive()&&error==null,"normal render-thread / context cleanup");
        System.out.println("TOTAL "+checks+" MATERIAL PRESET WINDOW CHECKS PASSED");
    }
}
