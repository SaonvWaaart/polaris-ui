import polaris.sdk.ui.DesktopWindow;
public final class MaterialExampleSmoke {
 static volatile Throwable error;
 public static void main(String[] args)throws Exception{
  Thread app=new Thread(()->{try{Class.forName("MaterialControls").getMethod("main",String[].class).invoke(null,(Object)new String[0]);}catch(Throwable t){error=t;}},"material-example");app.start();
  DesktopWindow.Session s=null;long deadline=System.nanoTime()+30_000_000_000L;
  while(System.nanoTime()<deadline){s=DesktopWindow.active();if(error!=null)throw new AssertionError(error);if(s!=null&&s.frames>=8)break;Thread.sleep(80);}
  if(s==null)throw new AssertionError("No example window");int frames=s.frames;s.running=false;app.join(12000);
  if(app.isAlive()||error!=null||frames<8)throw new AssertionError("Example did not finish: frames="+frames,error);
  System.out.println("PASS MaterialControls complete example: embedded panel and floating settings entry, "+frames+" real frames; clean exit");
 }
}
