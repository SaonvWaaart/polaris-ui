import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
import java.util.*;

/** Regression checks for the user's radius / palette / whole-track and smooth-drag report. */
public final class NeutralInteractionTest {
 static int checks;static double now;
 static final class Box {float x,y,w,h,r,blur;int rgb;Box(float x,float y,float w,float h,float r,Theme t,float blur){this.x=x;this.y=y;this.w=w;this.h=h;this.r=r;rgb=t.surface;this.blur=blur;}float cx(){return x+w/2;}float cy(){return y+h/2;}}
 static final class Record implements Painter {
  final List<Box> boxes=new ArrayList<Box>();int strokes;
  public void clip(Rect r){}public void glass(float x,float y,float w,float h,float r,Theme t,float b){boxes.add(new Box(x,y,w,h,r,t,b));}
  public void fill(float x,float y,float w,float h,float r,int c){}public void stroke(float x,float y,float w,float h,float r,float t,int c){strokes++;}
  public void line(float x,float y,float xx,float yy,float t,int c){}public void ring(float x,float y,float s,float t,float p,float a,int c){}public void colorPlane(float x,float y,float w,float h,float a){}
  public void text(String s,float x,float y,float size,int c){}public float textWidth(String s,float size){return s.length()*size*.5f;}public void backdrop(){}
 }
 static void ok(boolean b,String s){if(!b)throw new AssertionError(s);System.out.println("PASS NEUTRAL "+(++checks)+": "+s);}
 static Ui attach(Widget w){now=0;Ui ui=new Ui();ui.resize(900,700);ui.root().add(w);draw(ui,0);return ui;}
 static Record draw(Ui u,double dt){now+=dt;Record p=new Record();u.render(p,900,700,now);return p;}
 static void mouse(Ui u,UiEvent.Type t,float x,float y){UiEvent e=new UiEvent(t).at(x,y);e.button=t==UiEvent.Type.MOVE?0:1;u.input(e);}
 static boolean gray(int argb){return ((argb>>16)&255)==((argb>>8)&255)&&((argb>>8)&255)==(argb&255);}
 static void settle(Ui u){for(int i=0;i<80;i++)draw(u,1./120);}
 public static void main(String[] args){
  for(Theme t:new Theme[]{Theme.dark(),Theme.light()}){int[] colors={t.text,t.muted,t.accent,t.accentText,t.surface,t.field,t.hover,t.border,t.selected,t.danger,t.success,t.shade};boolean neutral=true;for(int color:colors)neutral&=gray(color);ok(neutral,(t.dark?"dark":"light")+" theme is neutral RGB in every UI color slot");}
  Theme t=Theme.dark();ok(t.sigma==18&&t.blur>=.98f&&t.surfaceOpacity==1,"stronger blur and no sharp-backdrop alpha leak by default");ok(t.shine==.82f&&t.dispersion==.85f,"2.4.3 resolves neutral reflection and enables optical dispersion without changing the monochrome palette");
  Button button=new Button("Radius");button.bounds(40,40,240,36);Ui u=attach(button);Record p=draw(u,.03);ok(p.boxes.get(0).r==9,"ordinary button uses 9-unit corner, not a pill");ok(p.strokes==0,"no focus or selection border overlay");
  Panel panel=new Panel();panel.bounds(40,40,300,180);u=attach(panel);ok(draw(u,.02).boxes.get(0).r==18,"panel radius is independently 18 units");
  Slider slider=new Slider();slider.bounds(40,40,240,32);u=attach(slider);Record start=draw(u,.02);float before=start.boxes.get(0).cx();
  mouse(u,UiEvent.Type.DOWN,91.123f,56);double precise=slider.value();ok(Math.abs(precise-Math.rint(precise))>.05,"pointer values are continuous, not implicitly rounded to integers");
  mouse(u,UiEvent.Type.MOVE,225,56);float logical=54.5f+211*(float)(slider.value()/100);p=draw(u,1./240);float middle=p.boxes.get(0).cx();ok(middle>before&&middle<logical,"held drag has an actual intermediate rendered position");
  mouse(u,UiEvent.Type.UP,225,56);boolean monotonic=true;float previous=middle;for(int i=0;i<80;i++){float x=draw(u,1./240).boxes.get(0).cx();monotonic&=x>=previous-.001f&&x<=logical+.01f;previous=x;}ok(monotonic,"release does not jump backwards or overshoot the target");ok(Math.abs(previous-logical)<.02,"display settles exactly to the target");
  mouse(u,UiEvent.Type.DOWN,100,56);mouse(u,UiEvent.Type.MOVE,1200,660);mouse(u,UiEvent.Type.UP,1200,660);ok(slider.value()==100,"captured dragging reaches maximum even outside the widget and screen");
  mouse(u,UiEvent.Type.DOWN,70,56);mouse(u,UiEvent.Type.MOVE,-200,-100);mouse(u,UiEvent.Type.UP,-200,-100);ok(slider.value()==0,"full track reaches minimum without a dead zone");
  mouse(u,UiEvent.Type.DOWN,110,56);double saved=slider.value();u.clearInput();mouse(u,UiEvent.Type.MOVE,500,56);ok(slider.value()==saved,"losing capture cancels a drag");
  slider.step(5);mouse(u,UiEvent.Type.DOWN,121.43f,56);mouse(u,UiEvent.Type.UP,121.43f,56);ok(slider.value()%5==0,"explicit step still supports deliberate quantized controls");
  slider.continuous();mouse(u,UiEvent.Type.DOWN,121.43f,56);mouse(u,UiEvent.Type.MOVE,111.13f,56);mouse(u,UiEvent.Type.UP,111.13f,56);ok(Math.abs(slider.value()-Math.rint(slider.value()))>.01,"continuous mode can be restored");
  RangeSlider range=new RangeSlider();range.bounds(40,40,240,32);range.values(25,75);u=attach(range);p=draw(u,.02);float left=p.boxes.get(0).cx(),right=p.boxes.get(1).cx(),center=(left+right)/2;
  mouse(u,UiEvent.Type.DOWN,center,56);mouse(u,UiEvent.Type.MOVE,center+28,56);ok(range.low()>25&&range.high()>75&&Math.abs(range.high()-range.low()-50)<1e-6,"dragging the selected middle moves the entire interval without changing its span");
  p=draw(u,1./240);ok(p.boxes.get(0).cx()>left&&p.boxes.get(1).cx()>right,"both range handles animate during whole-interval dragging");
  mouse(u,UiEvent.Type.MOVE,1200,56);mouse(u,UiEvent.Type.UP,1200,56);ok(range.high()==100&&Math.abs(range.low()-50)<1e-6,"whole range clamps together at the maximum");
  settle(u);p=draw(u,.02);mouse(u,UiEvent.Type.DOWN,p.boxes.get(0).cx(),56);mouse(u,UiEvent.Type.MOVE,500,56);mouse(u,UiEvent.Type.UP,500,56);ok(range.low()<=range.high(),"individual handles cannot cross");
  u.input(UiEvent.key(32,0));u.input(UiEvent.key(36,0));ok(range.low()<=range.high(),"active-endpoint keyboard interaction preserves the range");
  ScrollBar horizontal=new ScrollBar().vertical(false).page(.3f);horizontal.bounds(40,40,240,18);horizontal.value(50);u=attach(horizontal);p=draw(u,.02);Box thumb=p.boxes.get(0);
  mouse(u,UiEvent.Type.DOWN,thumb.x+5,49);ok(horizontal.value()==50,"horizontal scrollbar preserves the exact grab point");mouse(u,UiEvent.Type.MOVE,thumb.x+35,49);ok(horizontal.value()>50,"horizontal scroll value advances continuously");
  float targetX=40+168*(float)(horizontal.value()/100);p=draw(u,1./240);ok(p.boxes.get(0).x>thumb.x&&p.boxes.get(0).x<targetX,"horizontal scrollbar remains animated while held");
  mouse(u,UiEvent.Type.MOVE,1500,49);mouse(u,UiEvent.Type.UP,1500,49);ok(horizontal.value()==100,"horizontal scrollbar travels through its full range");
  ScrollBar vertical=new ScrollBar().page(.25f);vertical.bounds(40,40,14,200);vertical.value(25);u=attach(vertical);p=draw(u,.02);thumb=p.boxes.get(0);mouse(u,UiEvent.Type.DOWN,47,thumb.y+3);ok(vertical.value()==25,"vertical scrollbar does not center-jump on grab");
  mouse(u,UiEvent.Type.MOVE,47,800);mouse(u,UiEvent.Type.UP,47,800);ok(vertical.value()==100,"vertical capture continues beyond its track");
  SplitPane split=new SplitPane();split.bounds(40,40,400,180);split.add(new Panel());split.add(new Panel());u=attach(split);split.ratio(1);draw(u,.002);ok(split.children().get(0).width()>196&&split.children().get(0).width()<392,"split divider moves through intermediate layouts");settle(u);ok(split.ratio()==1&&split.children().get(1).width()>=0,"split divider reaches the far edge without negative child sizes");split.ratio(0);settle(u);ok(split.ratio()==0&&split.children().get(0).width()>=0,"split divider also reaches the near edge");
  Panel movable=new Panel().draggable(true);movable.bounds(40,40,280,160);Label label=new Label("drag through this label");label.bounds(10,20,240,28);movable.add(label);u=attach(movable);
  mouse(u,UiEvent.Type.DOWN,80,72);mouse(u,UiEvent.Type.MOVE,170,182);ok(movable.x()==130&&movable.y()==150,"whole panel dragging works on a non-interactive label, not just the bar");
  draw(u,1./240);ok(movable.absoluteX()>40&&movable.absoluteX()<130,"whole-panel movement is animated during drag");ok(Math.abs(label.absoluteX()-movable.absoluteX()-10)<.01,"child content moves with the same panel layout");
  mouse(u,UiEvent.Type.UP,170,182);settle(u);ok(Math.abs(movable.absoluteX()-130)<.01,"panel settles without release recoil");
  DragBar bar=new DragBar("Whole bar");bar.bounds(10,70,220,32);movable.add(bar);draw(u,.02);mouse(u,UiEvent.Type.DOWN,movable.absoluteX()+20,movable.absoluteY()+85);mouse(u,UiEvent.Type.MOVE,720,620);mouse(u,UiEvent.Type.UP,720,620);ok(movable.x()>500,"drag bar keeps capture when pointer leaves both bar and parent");
  MotionValue a=new MotionValue(),b=new MotionValue();a.snap(0,0);b.snap(0,0);for(int i=1;i<=60;i++)a.follow(1,i/60.,70,false);for(int i=1;i<=144;i++)b.follow(1,i/144.,70,false);ok(Math.abs(a.value()-b.value())<.00001,"drag smoothing is frame-rate independent for a fixed target");
  a.snap(.5f,0);ok(a.follow(.7f,.001,70,true)==.7f,"reduced-motion preference removes drag animation without changing values");
  System.out.println("TOTAL "+checks+" NEUTRAL / CONTINUOUS-DRAG CHECKS PASSED");
 }
}
