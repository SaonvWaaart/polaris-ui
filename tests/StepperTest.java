import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
import java.util.*;
import java.time.*;
import java.awt.event.KeyEvent;

/** Deterministic command-level checks; real native window checks are separate. */
public final class StepperTest {
 static int checks;static double time;
 static final class Line {float x,y,x2,y2,thickness;int color;Line(float x,float y,float xx,float yy,float t,int c){this.x=x;this.y=y;x2=xx;y2=yy;thickness=t;color=c;}float width(){return x2-x;}}
 static final class Text {String value;float x,y,size;int color;Text(String s,float x,float y,float z,int c){value=s;this.x=x;this.y=y;size=z;color=c;}}
 static final class Record implements Painter {
  int surfaces,fills,strokes;List<Line> lines=new ArrayList<Line>();List<Text> text=new ArrayList<Text>();List<Rect> clips=new ArrayList<Rect>();
  public void clip(Rect r){clips.add(r);}public void glass(float x,float y,float w,float h,float r,Theme t,float b){surfaces++;}public void fill(float x,float y,float w,float h,float r,int c){fills++;}public void stroke(float x,float y,float w,float h,float r,float t,int c){strokes++;}
  public void line(float x,float y,float xx,float yy,float t,int c){lines.add(new Line(x,y,xx,yy,t,c));}public void ring(float x,float y,float s,float t,float p,float start,int c){}public void colorPlane(float x,float y,float w,float h,float hue){}public void text(String s,float x,float y,float z,int c){text.add(new Text(s,x,y,z,c));}public float textWidth(String s,float z){return s.codePointCount(0,s.length())*z*.5f;}public void backdrop(){}
  Text label(String value){for(Text t:text)if(t.value.equals(value))return t;return null;}
 }
 static void ok(boolean value,String msg){if(!value)throw new AssertionError(msg);System.out.println("PASS STEPPER "+(++checks)+": "+msg);}
 static boolean near(float a,float b){return Math.abs(a-b)<.02;}
 static Ui mount(Widget... controls){time=0;Ui u=new Ui();u.resize(1000,760);for(Widget w:controls)u.root().add(w);render(u,0);return u;}
 static Record render(Ui u,double dt){time+=dt;Record r=new Record();u.render(r,1000,760,time);return r;}
 static void event(Ui u,UiEvent.Type t,float x,float y,int b){UiEvent e=new UiEvent(t).at(x,y);e.button=b;u.input(e);}
 static void click(Ui u,float x,float y){event(u,UiEvent.Type.DOWN,x,y,1);event(u,UiEvent.Type.UP,x,y,1);}
 static void settle(Ui u){for(int i=0;i<60;i++)render(u,1./120);}
 static List<Spinner> spinners(Widget w){List<Spinner> s=new ArrayList<Spinner>();for(Widget c:w.children())if(c instanceof Spinner)s.add((Spinner)c);return s;}
 public static void main(String[] args){
  Spinner s=new Spinner(14).range(0,23);s.bounds(40,40,180,40);Ui u=mount(s);Record r=render(u,.01);
  ok(r.surfaces==0&&r.fills==0&&r.strokes==0,"default stepper has no separate or outer backing/fill/outline");
  ok(r.lines.size()==3&&r.lines.get(0).x<130&&r.lines.get(1).x>130,"minus is left; plus uses two right-side SDF lines");
  ok(near(r.lines.get(0).y,60)&&near(r.lines.get(1).y,60),"both actions share the numerical row centerline");
  Text idle=r.label("14");ok(idle!=null&&near(idle.x+7,130),"numeric value is centered between equal action regions");
  final int[] changes={0};s.onChange(w->changes[0]++);
  event(u,UiEvent.Type.DOWN,202,60,1);ok(s.number()==15&&changes[0]==1,"right plus updates logical value immediately once");
  r=render(u,.025);ok(r.label("14")!=null&&r.label("15")!=null,"value transition draws outgoing and incoming digits");
  ok(r.label("15").y>idle.y&&(r.label("15").color>>>24)>0&&(r.label("15").color>>>24)<255,"incoming increment moves upward and fades into place");
  float down=r.lines.get(r.lines.size()-2).width();ok(down>6&&down<11,"pressed plus smoothly compresses rather than adding a plate");
  ok(r.surfaces==0&&r.fills==0&&r.strokes==0,"pressed state still draws no background or extra border");
  event(u,UiEvent.Type.UP,202,60,1);float widest=0;for(int i=0;i<70;i++){r=render(u,1./120);widest=Math.max(widest,r.lines.get(r.lines.size()-2).width());}
  ok(widest>11,"release gives a subtle spring rebound");ok(r.label("14")==null&&r.label("15")!=null&&near(r.label("15").y,idle.y),"value animation settles without stale outgoing digits");
  click(u,58,60);ok(s.number()==14,"left minus decrements");r=render(u,.03);ok(r.label("14").y<idle.y,"decrement reverses the digit transition direction");settle(u);
  click(u,202,60);r=render(u,.03);ok(r.lines.get(r.lines.size()-2).width()<11,"quick down/up between frames still produces a press pulse");settle(u);
  s.number(23);settle(u);int count=changes[0];click(u,202,60);ok(s.number()==23&&changes[0]==count,"upper limit blocks value/event overflow");
  s.number(0);settle(u);count=changes[0];click(u,58,60);ok(s.number()==0&&changes[0]==count,"lower limit blocks value/event overflow");
  s.number(14);s.readOnly(true);click(u,58,60);u.input(UiEvent.key(38,0));ok(s.number()==14,"read-only blocks pointer and keyboard stepping");s.readOnly(false);
  s.enabled(false);click(u,202,60);ok(s.number()==14,"disabled stepper cannot be activated");s.enabled(true);
  event(u,UiEvent.Type.DOWN,202,60,3);event(u,UiEvent.Type.UP,202,60,3);ok(s.number()==14,"right-click is not a numeric increment");
  click(u,130,60);u.input(UiEvent.key(KeyEvent.VK_A,128));u.input(UiEvent.text("22"));ok(s.number()==22,"center remains a normal editable number field");
  u.input(UiEvent.key(KeyEvent.VK_ENTER,0));r=render(u,.01);ok(r.label("22")!=null&&r.label("14")==null,"typing/commit is not delayed by the display transition");
  u.input(UiEvent.key(KeyEvent.VK_UP,0));ok(s.number()==23,"Up arrow increments");u.input(UiEvent.key(KeyEvent.VK_DOWN,0));ok(s.number()==22,"Down arrow decrements");settle(u);
  click(u,130,60);u.input(UiEvent.key(KeyEvent.VK_A,128));u.input(UiEvent.text("99"));u.focus(null);ok(s.number()==23&&s.value().equals("23"),"center edit clamps and formats on blur");
  s.range(-10,10).decimals(2).step(.25).number(1.25);settle(u);click(u,202,60);ok(s.number()==1.5&&s.value().equals("1.50"),"fractional steps and explicit decimals are retained");
  s.framed(true);settle(u);r=render(u,.01);ok(r.surfaces==1&&r.fills==0&&r.strokes==0,"optional framed mode uses one shared glass surface, never action plates");s.framed(false);
  u.theme().reducedMotion=true;click(u,202,60);r=render(u,.01);ok(r.label("1.75")!=null&&r.label("1.50")==null,"reduced-motion skips the digit transition");
  s.bounds(40,40,88,34);u.layout();r=render(u,.01);boolean clipOK=false;for(Rect c:r.clips)if(c.x>40&&c.x+c.w<128&&c.h>0)clipOK=true;ok(clipOK,"small widths reserve an inner text clip separate from both actions");

  Panel column=new Panel().layout(Panel.Layout.COLUMN);column.bounds(30,30,320,240);Button a=new Button("A"),b=new Button("B"),c=new Button("C");column.add(a);column.add(b);column.add(c);u=mount(column);
  ok(column.padding()==16&&column.gap()==12,"shared panel metrics are 16 inset / 12 sibling gap");
  ok(near(a.x(),16)&&near(a.y(),16)&&near(column.width()-a.x()-a.width(),16),"auto layout uses equal left/right/top insets");
  ok(near(b.y()-a.y()-a.height(),12)&&near(c.y()-b.y()-b.height(),12),"every managed column gap matches");
  column.padding(20).gap(6);u.layout();ok(near(a.x(),20)&&near(b.y()-a.y()-a.height(),6),"explicit host spacing overrides remain supported");
  GroupBox group=new GroupBox("Group");group.layout(Panel.Layout.COLUMN);group.add(new Button("nested"));u=mount(group);ok(near(group.children().get(0).y(),48),"managed group content reserves the title then the shared gap");
  Dialog dialog=new Dialog("Header");dialog.layout(Panel.Layout.COLUMN);dialog.add(new Button("nested"));u=mount(dialog);ok(near(dialog.children().get(0).y(),64),"managed dialog children do not collide with the header");
  Panel grid=new Panel().layout(Panel.Layout.GRID).columns(3);grid.bounds(10,10,470,150);for(int i=0;i<6;i++)grid.add(new Button("x"));u=mount(grid);ok(near(grid.children().get(1).x()-grid.children().get(0).x()-grid.children().get(0).width(),12)&&near(grid.children().get(3).y()-grid.children().get(0).y()-grid.children().get(0).height(),12),"grid horizontal and vertical gutters match");
  TimePicker timePicker=new TimePicker().value(LocalTime.of(14,30,0));timePicker.bounds(30,30,220,38);u=mount(timePicker);timePicker.activate();u.layout();Widget popup=u.topOverlay();List<Spinner> fields=spinners(popup);
  ok(fields.size()==3&&!fields.get(0).framed()&&!fields.get(1).framed()&&!fields.get(2).framed(),"time dialog uses three frameless horizontal steppers");
  ok(near(fields.get(0).width(),fields.get(1).width())&&near(fields.get(1).width(),fields.get(2).width()),"hour/minute/second columns have identical widths");
  ok(near(fields.get(0).x(),16)&&near(popup.width()-fields.get(2).x()-fields.get(2).width(),16),"time editor outer insets are symmetric");
  ok(near(fields.get(1).x()-fields.get(0).x()-fields.get(0).width(),12)&&near(fields.get(2).x()-fields.get(1).x()-fields.get(1).width(),12),"time editor horizontal gaps match");
  Widget label=popup.children().get(0),apply=u.find("timeApply");ok(near(fields.get(0).y()-label.y()-label.height(),12)&&near(apply.y()-fields.get(0).y()-fields.get(0).height(),12),"time label/stepper/footer vertical gaps also match");
  popup.bounds(popup.x(),popup.y(),368,popup.height());u.layout();fields=spinners(popup);ok(near(fields.get(1).width(),fields.get(0).width())&&near(popup.width()-fields.get(2).x()-fields.get(2).width(),16),"time layout recomputes on width changes, without hard-coded offsets");
  fields.get(0).number(15);fields.get(1).number(31);fields.get(2).number(1);apply.activate();ok(timePicker.value().equals(LocalTime.of(15,31,1))&&u.overlayCount()==0,"confirm returns the exact three values and closes the dialog");
  ColorPicker color=new ColorPicker();u=mount(color);color.activate();u.layout();Widget colors=u.topOverlay(),hue=u.find("colorHue"),alpha=u.find("colorAlpha"),hex=u.find("colorHex"),done=u.find("colorDone");
  ok(near(alpha.y()-hue.y()-hue.height(),12)&&near(hex.y()-alpha.y()-alpha.height(),12),"color picker stacked controls use the same vertical gap");
  ok(near(done.x()-hex.x()-hex.width(),12)&&near(hex.x(),16)&&near(colors.width()-done.x()-done.width(),16),"color picker footer shares the same gutter and insets");
  PropertyGrid props=new PropertyGrid().property("one",1).property("two",2);props.bounds(20,20,370,220);u=mount(props);
  Widget l0=props.children().get(0),e0=props.children().get(1),e1=props.children().get(3);
  ok(near(e0.x()-l0.x()-l0.width(),12)&&near(e1.y()-e0.y()-e0.height(),12),"property grid column and row gaps match");
  Panel absolute=new Panel();Button placed=new Button("host bounds");placed.bounds(7,19,101,33);absolute.add(placed);u=mount(absolute);ok(near(placed.x(),7)&&near(placed.y(),19)&&near(placed.width(),101),"explicit absolute host layouts are never silently rewritten");
  System.out.println("TOTAL "+checks+" STEPPER / SPACING CHECKS PASSED");
 }
}
