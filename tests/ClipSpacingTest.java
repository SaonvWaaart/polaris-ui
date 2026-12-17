import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
import java.util.*;

/** Regression for asymmetric list padding, hidden gutters, and animated clipping scopes. */
public final class ClipSpacingTest {
 static int n;
 static void ok(boolean pass,String text){if(!pass)throw new AssertionError(text);System.out.println("PASS CLIP/LAYOUT "+(++n)+": "+text);}
 static boolean near(float a,float b){return Math.abs(a-b)<.001f;}
 static class Record implements Painter{
  List<Rect> surfaces=new ArrayList<Rect>(),masks=new ArrayList<Rect>();List<Float> radii=new ArrayList<Float>();List<CornerRadii> profiles=new ArrayList<CornerRadii>();
  Rect scissor;int depth,maxDepth;
  public void clip(Rect r){scissor=r;}public void pushShapeClip(Rect r,float radius,CornerRadii profile){masks.add(r);radii.add(radius);profiles.add(profile);maxDepth=Math.max(maxDepth,++depth);}public void popShapeClip(){if(--depth<0)throw new AssertionError("clip underflow");}
  public void glass(float x,float y,float w,float h,float r,Theme t,float b){surfaces.add(new Rect(x,y,w,h));}
  public void fill(float x,float y,float w,float h,float r,int c){}public void stroke(float x,float y,float w,float h,float r,float t,int c){}
  public void line(float x,float y,float xx,float yy,float t,int c){}public void ring(float x,float y,float s,float t,float p,float a,int c){}public void colorPlane(float x,float y,float w,float h,float hue){}
  public void text(String s,float x,float y,float size,int c){}public float textWidth(String s,float size){return s.length()*size*.5f;}public void backdrop(){}
 }
 static Ui attach(Widget w){Ui ui=new Ui();ui.theme().reducedMotion=true;ui.resize(640,480);ui.root().add(w);draw(ui);return ui;}
 static Record draw(Ui ui){Record p=new Record();for(int i=0;i<3;i++){p=new Record();ui.render(p,640,480,1+i*.05);}return p;}
 static void click(Ui ui,float x,float y){UiEvent down=new UiEvent(UiEvent.Type.DOWN).at(x,y);down.button=1;ui.input(down);UiEvent up=new UiEvent(UiEvent.Type.UP).at(x,y);up.button=1;ui.input(up);}
 public static void main(String[] args){
  Sidebar sidebar=new Sidebar("概览","基础控件","文本输入");sidebar.bounds(20,30,206,280);Ui ui=attach(sidebar);Record p=draw(ui);
  ok(p.surfaces.size()==1,"sidebar paints only the selected glass row, not a second backing plate");
  Rect row=sidebar.rowBounds(0),content=sidebar.contentBounds();
  ok(near(row.x-sidebar.absoluteX(),sidebar.absoluteX()+sidebar.width()-row.x-row.w),"selected row left/right insets are identical");
  ok(near(row.y-sidebar.absoluteY(),sidebar.padding()),"first row starts at the shared inset, not +4/+5/+6");
  ok(near(content.w,sidebar.width()-2*sidebar.padding()),"no scrollbar means no reserved gutter");
  sidebar.select(1);draw(ui);Rect second=sidebar.rowBounds(1);click(ui,second.x+10,second.y+second.h/2);ok(sidebar.selectedIndex()==1,"pointer selection uses the same row coordinates as painting");
  click(ui,second.x+10,second.y+second.h+sidebar.rowGap()/2);ok(sidebar.selectedIndex()==1,"the inter-row gap is not a hidden click target");
  sidebar.bounds(20,30,206,75);draw(ui);ok(sidebar.hasScrollbar(),"overflow activates a visible scrollbar");ok(near(sidebar.contentBounds().w,sidebar.width()-2*sidebar.padding()-12),"only a visible scrollbar reserves 12 logical units");
  sidebar.bounds(20,30,206,280);draw(ui);ok(!sidebar.hasScrollbar()&&near(sidebar.contentBounds().w,182),"resizing to fit reclaims the whole scrollbar gutter");
  ListBox list=new ListBox("A","B","C");list.bounds(20,20,230,160);ui=attach(list);ok(draw(ui).surfaces.size()==2,"standalone ListBox keeps its intentional surface plus selected row");
  list.glass(false);ok(draw(ui).surfaces.size()==1,"ListBox glass(false) removes the surface without losing selection");
  list.padding(18);draw(ui);ok(near(list.contentBounds().x,38)&&near(list.contentBounds().w,194),"custom list padding consistently changes both sides");
  list.items(new String[0]);p=draw(ui);ok(list.selectedIndex()==-1&&p.surfaces.isEmpty()&&p.depth==0,"empty transparent list balances its clip stack");
  Panel outer=new Panel();outer.bounds(40,30,320,240);outer.radius(40,12,32,7);Panel child=new Panel();child.bounds(0,0,300,200);child.add(new Label("nested"));outer.add(child);ui=attach(outer);p=draw(ui);
  ok(p.maxDepth>=3&&p.depth==0,"nested panel clips intersect and always unwind");
  boolean profile=false;for(CornerRadii corners:p.profiles)if(corners!=null&&corners.topLeft.radius==40&&corners.bottomLeft.radius==7)profile=true;
  ok(profile,"parent clipping uses its exact four independent corner profile");
  outer.glass(false).corners(null);p=draw(ui);int at=-1;for(int i=0;i<p.masks.size();i++)if(near(p.masks.get(i).x,40))at=i;ok(at>=0&&p.radii.contains(0f),"glass-free layout panels do not invent a rounded backing-mask profile");
  outer.clipChildren(false);p=draw(ui);ok(p.depth==0&&p.maxDepth==2,"explicit clipChildren(false) remains an escape hatch");
  ScrollPane scroll=new ScrollPane();scroll.bounds(20,20,260,180);scroll.layout(Panel.Layout.COLUMN);Button item=new Button("one");item.bounds(0,0,100,35);scroll.add(item);ui=attach(scroll);draw(ui);
  ok(!scroll.hasScrollbar()&&near(item.x(),16)&&near(item.width(),228),"short scroll panels preserve equal content insets without a phantom gutter");
  for(int i=0;i<10;i++){Button b=new Button("row "+i);b.bounds(0,0,100,35);scroll.add(b);}draw(ui);
  ok(scroll.hasScrollbar()&&near(item.width(),216),"overflow narrows automatic layout only by its real scrollbar gutter");
  scroll.clear();scroll.add(item);draw(ui);ok(!scroll.hasScrollbar()&&near(item.width(),228),"removing overflowing content restores layout width");
  Record recorded=new Record();Rect viewport=new Rect(0,0,500,400);TransformPainter transformed=new TransformPainter(recorded,120,100,.9f,0,0,1,viewport);
  transformed.clip(new Rect(0,0,500,400));ok(recorded.scissor==viewport,"press/appear transform does not shrink inherited viewport");
  transformed.pushShapeClip(new Rect(20,30,200,140),20,CornerRadii.uniform(20,.6f));Rect transformedMask=recorded.masks.get(0);
  ok(near(transformedMask.x,30)&&near(transformedMask.y,37)&&near(transformedMask.w,180)&&near(recorded.profiles.get(0).topLeft.radius,18),"content mask moves/scales with the same geometry as the panel");
  transformed.popShapeClip();ok(recorded.depth==0,"transformed clip pop delegates to the original stack");
  System.out.println("TOTAL "+n+" CLIP / LAYOUT REGRESSION CHECKS PASSED");
 }
}
