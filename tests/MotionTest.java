import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
import java.util.*;
/** Deterministic checks for material-only states and continuous input-driven animation. */
public final class MotionTest {
 static int checks;static double time;
 static final class Surface {float x,y,w,h,tint,alpha;int rgb;Surface(float x,float y,float w,float h,Theme t){this.x=x;this.y=y;this.w=w;this.h=h;tint=t.tint;alpha=t.surfaceOpacity;rgb=t.surface;}}
 static final class Record implements Painter {
  List<Surface> glass=new ArrayList<Surface>();int fills,strokes,texts;float size;
  public void clip(Rect r){}public void glass(float x,float y,float w,float h,float radius,Theme t,float blur){glass.add(new Surface(x,y,w,h,t));}
  public void fill(float x,float y,float w,float h,float r,int c){fills++;}public void stroke(float x,float y,float w,float h,float r,float thickness,int c){strokes++;}
  public void line(float x,float y,float x2,float y2,float thickness,int c){}public void ring(float x,float y,float size,float t,float p,float s,int c){}public void colorPlane(float x,float y,float w,float h,float hue){}
  public void text(String s,float x,float y,float size,int c){texts++;this.size=size;}public float textWidth(String s,float size){return s.length()*size*.5f;}public void backdrop(){}
 }
 static Ui ui(Widget w){time=0;Ui ui=new Ui();ui.resize(800,600);w.bounds(40,40,240,42);ui.root().add(w);render(ui,0);return ui;}
 static Record render(Ui u,double dt){time+=dt;Record r=new Record();u.render(r,800,600,time);return r;}
 static void ok(boolean b,String m){if(!b)throw new AssertionError(m);System.out.println("PASS MOTION "+(++checks)+": "+m);}
 static void event(Ui u,UiEvent.Type t){UiEvent e=new UiEvent(t).at(80,60);e.button=1;u.input(e);}
 public static void main(String[] args){
  Theme theme=Theme.dark();ok(theme.tint==.20f&&theme.refraction==10&&theme.shine==.82f&&theme.dispersion==.85f,"neutral material with restored 2.4.3 optical defaults");
  Button b=new Button("Button");Ui u=ui(b);Record r=render(u,.02);ok(r.glass.size()==1&&r.fills==0&&r.strokes==0,"idle button uses one glass pass, no surface overlays");
  u.focus(b);r=render(u,.04);ok(r.strokes==0,"focus does not draw the old extra outline");
  event(u,UiEvent.Type.DOWN);r=render(u,.03);float downW=r.glass.get(0).w;ok(downW<240&&downW>224,"press shrinks the real glass geometry");
  ok(r.size<14,"foreground text participates in the same press transform");ok(b.width()==240&&b.contains(279,60),"logical/hit bounds remain unchanged by press animation");
  for(int i=0;i<24;i++)r=render(u,1./120);float held=r.glass.get(0).w;ok(held<232,"held press settles to its compressed shape");
  event(u,UiEvent.Type.UP);float largest=0;for(int i=0;i<100;i++){r=render(u,1./120);largest=Math.max(largest,r.glass.get(0).w);}ok(largest>240.1,"release exhibits a small spring overshoot rather than a color jump");ok(Math.abs(r.glass.get(0).w-240)<.08,"release settles back to normal size");
  event(u,UiEvent.Type.DOWN);event(u,UiEvent.Type.UP);r=render(u,.10);ok(r.glass.get(0).w<239,"fast click between frames still produces a visible press pulse");
  ToggleButton toggle=new ToggleButton("Selected");u=ui(toggle);float initial=render(u,.05).glass.get(0).tint;toggle.selected(true);r=render(u,.025);float middle=r.glass.get(0).tint;for(int i=0;i<60;i++)r=render(u,1./120);ok(middle>initial&&middle<r.glass.get(0).tint,"selection tint interpolates over time");ok(r.fills==0&&r.strokes==0&&r.texts==1,"selected toggle has no overlay, no outline and no duplicate label");
  Button primary=new Button("Primary").primary(true);u=ui(primary);r=render(u,.05);ok(r.glass.size()==1&&r.fills==0,"primary prominence is glass tint, not an opaque fill");
  primary.enabled(false);r=render(u,.05);ok(r.glass.get(0).alpha<.5f,"disabled surface fades without adding a covering rectangle");
  Switch sw=new Switch("Switch");u=ui(sw);r=render(u,.05);float x0=r.glass.get(1).x;sw.selected(true);r=render(u,.025);float xm=r.glass.get(1).x;for(int i=0;i<60;i++)r=render(u,1./120);ok(xm>x0&&xm<r.glass.get(1).x,"switch thumb moves through intermediate positions");ok(r.strokes==0,"switch has no selected stroke");
  Tabs tabs=new Tabs();tabs.page(new TabPage("One")).page(new TabPage("Two"));u=ui(tabs);r=render(u,.05);x0=r.glass.get(1).x;tabs.select(1);r=render(u,.025);xm=r.glass.get(1).x;for(int i=0;i<60;i++)r=render(u,1./120);ok(xm>x0&&xm<r.glass.get(1).x,"tab selector travels instead of teleporting");
  u=new Ui();u.resize(800,600);time=0;render(u,0);Dialog dialog=new Dialog("Popup");u.show(dialog);r=render(u,.04);float openedAlpha=r.glass.get(0).alpha;for(int i=0;i<35;i++)r=render(u,1./120);ok(openedAlpha>0&&openedAlpha<r.glass.get(0).alpha,"popup entrance has intermediate material opacity");u.close(dialog);ok(u.overlayCount()==0,"popup interaction closes immediately, no invisible input capture");r=render(u,.03);ok(!r.glass.isEmpty(),"closing popup retains a short non-interactive exit animation");r=render(u,.20);ok(r.glass.isEmpty(),"closed popup visual is released after the exit finishes");
  u.notify("Notice","Body");r=render(u,.04);float noticeAlpha=r.glass.get(0).alpha;r=render(u,.25);ok(noticeAlpha<r.glass.get(0).alpha&&r.fills==0,"notification fades in as glass without a background fill");
  Theme reduced=Theme.dark();reduced.reducedMotion=true;toggle=new ToggleButton("Reduce");u=ui(toggle);u.theme(reduced);toggle.selected(true);r=render(u,.02);ok(Math.abs(r.glass.get(0).tint-(reduced.tint+reduced.selectedTint))<.00001,"reduced-motion setting snaps to the final tint");
  MotionValue a=new MotionValue(),c=new MotionValue();a.snap(0,0);c.snap(0,0);for(int i=1;i<=60;i++)a.to(1,i/60.,25,.7f,false);for(int i=1;i<=144;i++)c.to(1,i/144.,25,.7f,false);ok(Math.abs(a.value()-c.value())<.00002,"spring trajectory is independent of 60 versus 144 Hz sampling");
  ok(a.to(0,1.1,25,.7f,false)>0&&a.to(0,1.2,25,.7f,false)<.7,"reverse target changes remain continuous");
  System.out.println("TOTAL "+checks+" MATERIAL / MOTION CHECKS PASSED");
 }
}
