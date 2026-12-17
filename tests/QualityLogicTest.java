import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
import java.util.*;

/** New public API/validation/scoping checks; no native context required. */
public final class QualityLogicTest {
 static int n;
 static void ok(boolean value,String message){if(!value)throw new AssertionError(message);System.out.println("PASS QUALITY "+(++n)+": "+message);}
 static void rejects(Runnable r,String label){boolean rejected=false;try{r.run();}catch(IllegalArgumentException|NullPointerException e){rejected=true;}ok(rejected,label);}
 static final class Probe implements Painter {
  Theme configured;CornerRadii current;final List<CornerRadii> profiles=new ArrayList<CornerRadii>();
  public void configure(Theme t){configured=t;}public void corners(CornerRadii p){current=p;}
  public void clip(Rect r){}public void glass(float x,float y,float w,float h,float radius,Theme t,float blur){profiles.add(current);}
  public void fill(float x,float y,float w,float h,float r,int c){}public void stroke(float x,float y,float w,float h,float r,float z,int c){}
  public void line(float x,float y,float xx,float yy,float z,int c){}public void ring(float x,float y,float s,float z,float a,float b,int c){}
  public void colorPlane(float x,float y,float w,float h,float hue){}public void text(String s,float x,float y,float size,int c){}
  public float textWidth(String s,float size){return s.length()*size*.5f;}public void backdrop(){}
 }
 public static void main(String[] args){
  Theme t=Theme.dark();ok(t.antialiasing==Antialiasing.HIGH&&t.textMode==TextMode.AUTO,"default global HIGH AA and adaptive text policy");
  ok(t.bezierCorners&&t.radius==9&&t.panelRadius==18,"cubic profile retains the requested compact radius defaults");
  ok((t.accent&255)==((t.accent>>16)&255),"neutral default accent is preserved");
  t.antialiasing(Antialiasing.ANALYTIC).textMode(TextMode.SDF).pixelSnap(false).textContrast(1.2f).letterSpacing(.4f).fonts("custom A","custom B").cornerSmoothing(.9f)
   .background(0xff112233).backgroundAccent(0xff556677).surface(0xff171820).text(0xfff0eeff).muted(0xff908090)
   .accent(0xffdac5ee).accentText(0xff171717).highlight(0x80fff0ff).shadow(0x99080610).border(0xff444444).field(0xff28282a)
   .selected(0x4047474a).disabledText(0xff717177).danger(0xffff0000).success(0xff00ff00).warning(0xffffff00)
   .hoverTint(.03f).pressTint(.07f).selectedTint(.2f);
  Theme c=t.copy();ok(c!=t&&c.textMode==t.textMode&&c.antialiasing==t.antialiasing,"theme copy preserves new rendering policy");
  ok(c.background==t.background&&c.highlight==t.highlight&&c.shadow==t.shadow&&c.warning==t.warning&&c.disabledText==t.disabledText,"theme copy preserves new palette fields");
  ok(c.fontFamily.equals("custom A")&&c.cjkFontFamily.equals("custom B")&&c.letterSpacing==.4f&&c.textContrast==1.2f,"theme copy preserves font family, tracking and contrast");
  c.surface(0xff000000);ok(c.surface!=t.surface,"copied material can be edited independently");
  ok(Colors.hex("#123456")==0xff123456&&Colors.hex("80123456")==0x80123456,"hex API explicitly uses ARGB order");
  ok(Colors.rgba(1,2,3,4)==0x04010203,"channel color construction");
  rejects(()->Colors.rgb(256,0,0),"invalid color channel rejected");
  rejects(()->Colors.hex("#1122"),"invalid hex length rejected");
  rejects(()->t.antialiasing(null),"null AA policy rejected");
  rejects(()->t.textMode(null),"null text mode rejected");
  rejects(()->t.textContrast(Float.NaN),"nonfinite text contrast rejected");
  rejects(()->t.cornerSmoothing(1.01f),"out-of-range cubic smoothing rejected");
  rejects(()->new BezierCorner(-1,.5f),"negative Bezier radius rejected");
  rejects(()->new BezierCorner(16,Float.NaN),"nonfinite Bezier smoothing rejected");
  CornerRadii r=CornerRadii.of(12,20,6,30,.5f);ok(r.topLeft.radius==12&&r.topRight.radius==20&&r.bottomRight.radius==6&&r.bottomLeft.radius==30,"clockwise independent corner ordering");
  CornerRadii changed=r.with(Corner.TOP_LEFT,new BezierCorner(40,.9f));ok(r.topLeft.radius==12&&changed.topLeft.radius==40,"corner profiles are immutable");
  ok(Math.abs(new BezierCorner(20,0).handle()-.55228475)<1e-6&&new BezierCorner(20,1).handle()==1,"cubic control handle mapping, not a circular radius rename");
  CornerRadii half=changed.scale(.5f);ok(half.topLeft.radius==20&&half.topLeft.smoothing==.9f,"animated transforms scale radii but retain the actual curve shape");
  Ui ui=new Ui();ui.setTheme(t);ok(ui.theme()==t,"setTheme alias is wired to the actual UI");ui.antialiasing(Antialiasing.OFF);ok(t.antialiasing==Antialiasing.OFF,"global antialias setter edits actual theme");
  Panel panel=new Panel();panel.bounds(20,20,400,220);panel.radius(30,8,6,0);
  Button button=new Button("child");button.bounds(20,50,160,45);panel.add(button);ui.root().add(panel);
  Probe p=new Probe();ui.render(p,700,500,0);ok(p.configured==t,"Ui.render propagates quality and palette to Painter");
  ok(p.profiles.size()==2&&p.profiles.get(0)!=null&&p.profiles.get(1)==null,"parent corner override never leaks into its child controls");
  ok(p.current==null,"corner profile restored after drawing");
  button.radius(14);button.corner(Corner.TOP_RIGHT,new BezierCorner(28,.8f));ok(button.corners().topRight.radius==28&&button.corners().bottomRight.radius==14,"widget API updates one corner without altering the other three");
  Probe scaled=new Probe();Painter x=new TransformPainter(scaled,100,100,.5f,0,0,1,new Rect(0,0,700,500));x.corners(r);
  ok(scaled.current.topLeft.radius==6&&scaled.current.bottomLeft.radius==15,"painter transforms carry all four radius uniforms");
  System.out.println("TOTAL "+n+" QUALITY / PALETTE / CUBIC API CHECKS PASSED");
 }
}
