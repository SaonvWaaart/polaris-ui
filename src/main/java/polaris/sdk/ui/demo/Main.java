package polaris.sdk.ui.demo;
import polaris.sdk.ui.*;
import polaris.sdk.ui.samples.SceneExamples;
import java.io.*;
/** Offline runnable gallery. Argument parsing does not initialize AWT for --help. */
public final class Main {
 public static void main(String[] args){
  for(String a:args)if(a.equals("--help")){System.out.println("LiquidGlass UI 2.4.5\njava -jar liquidglass-ui-demo.jar [--page=0..9] [--scene=food|chat|client|music|settings|files] [--frames=N] [--screenshot=file.png] [--no-animation] [--grid] [--light] [--material-settings] [--aa=OFF|ANALYTIC|HIGH] [--text=AUTO|COVERAGE|SDF]\nJava 8 / 21 builds; desktop x64; OpenGL 3.3+; Windows or Linux X11. Ctrl K opens commands.");return;}
  try{
   try{final PrintStream log=new PrintStream(new FileOutputStream("liquidglass-ui.log"),true,"UTF-8"),original=System.err;PrintStream tee=new PrintStream(new OutputStream(){@Override public synchronized void write(int b){original.write(b);log.write(b);}@Override public synchronized void write(byte[] b,int o,int n){original.write(b,o,n);log.write(b,o,n);}},true,"UTF-8");System.setOut(tee);System.setErr(tee);}catch(IOException ignored){}
   DesktopWindow.Options options=new DesktopWindow.Options();options.title="LiquidGlass UI — SDF Graphics Library";int page=0,scene=-1;boolean materialSettings=false;Antialiasing aa=Antialiasing.HIGH;TextMode textMode=TextMode.AUTO;
   for(String a:args){if(a.startsWith("--aa="))aa=Antialiasing.valueOf(a.substring(5).toUpperCase(java.util.Locale.ROOT));else if(a.startsWith("--text="))textMode=TextMode.valueOf(a.substring(7).toUpperCase(java.util.Locale.ROOT));else if(a.startsWith("--scene=")){scene=SceneExamples.indexOf(a.substring(8));page=9;}else if(a.startsWith("--page="))page=Integer.parseInt(a.substring(7));else if(a.startsWith("--frames="))options.frames=Integer.parseInt(a.substring(9));else if(a.startsWith("--screenshot="))options.screenshot=a.substring(13);else if(a.equals("--no-animation"))options.animate=false;else if(a.equals("--grid"))options.grid=true;else if(a.equals("--material-settings"))materialSettings=true;else if(a.startsWith("--fps="))options.maxFps=Integer.parseInt(a.substring(6));else if(a.equals("--reduce-motion"))System.setProperty("liquidglass.reducedMotion","true");else if(a.equals("--light"))options.light=true;else throw new IllegalArgumentException("Unknown argument "+a);}
   if(scene>=0)page=9;if(page<0||page>9||options.frames<0)throw new IllegalArgumentException("Page must be 0..9; frames must be nonnegative");if(options.screenshot!=null&&options.frames==0)options.frames=8;
   final boolean openSettings=materialSettings;final int selected=page,chosenScene=scene;final Antialiasing chosenAA=aa;final TextMode chosenText=textMode;DesktopWindow.run(options,ui->{ui.theme().antialiasing(chosenAA).textMode(chosenText);Gallery gallery=new Gallery(ui,selected);if(chosenScene>=0)gallery.openScene(chosenScene);if(openSettings)gallery.openMaterialSettings();});
  }catch(Throwable e){e.printStackTrace();System.err.println("See liquidglass-ui.log. Requires desktop x64 Java 8+ and OpenGL 3.3+.");System.exit(1);}
 }
 private Main(){}
}
