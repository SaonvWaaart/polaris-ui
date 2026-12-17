package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;
import java.awt.event.KeyEvent;

/** Horizontal, frameless stepper: minus / centered editable value / plus.
 * Actions have full-height hit regions but no separate plates, fills or borders.
 * Logical value changes immediately; only its displayed transition is animated.
 */
public class Spinner extends NumberField {
 private boolean framed,editing,painted;
 private int heldPart;
 private double minusPulse,plusPulse,valueStart=-1;
 private String outgoing;
 private int direction=1;
 public Spinner(){this(0);}
 public Spinner(double value){super(value);w=180;h=Spacing.CONTROL_HEIGHT;decimals(0);snapMotion("minusPress",0);snapMotion("plusPress",0);}
 /** Optional ONE outer glass surface. Bare by default; +/- never get their own backing. */
 public Spinner framed(boolean value){framed=value;return this;}
 public boolean framed(){return framed;}
 @Override public Spinner number(double value){
  String old=text;double before=number();super.number(value);
  if(painted&&!editing&&old!=null&&!old.equals(text)){
   outgoing=old;valueStart=clock();direction=lastValid>=before?1:-1;
  }
  return this;
 }
 @Override public Spinner range(double min,double max){super.range(min,max);return this;}
 @Override public Spinner step(double value){super.step(value);return this;}
 @Override public Spinner decimals(int value){super.decimals(value);return this;}
 private float innerGap(){return Math.min(Spacing.GAP,Math.max(0,(w-40)/4));}
 private float sideWidth(){return Math.min(Math.min(36,h),Math.max(0,(w-2*innerGap()-28)/2));}
 private float actionX(int part){return part<0?ax:ax+w-sideWidth();}
 private boolean available(int part){return enabled&&!readOnly&&(part<0?number()>min:number()<max);}
 private int actionAt(float px,float py){
  if(!contains(px,py))return 0;
  if(px<ax+sideWidth())return -1;
  if(px>=ax+w-sideWidth())return 1;
  return 0;
 }
 @Override protected float textInsetLeft(){return sideWidth()+innerGap();}
 @Override protected float textInsetRight(){return textInsetLeft();}
 @Override protected float textOriginX(){
  float content=Math.max(0,w-textInsetLeft()-textInsetRight());
  return ax+textInsetLeft()+Math.max(0,(content-measure(text))/2)-scrollX;
 }
 @Override protected Rect textClip(){return new Rect(ax+textInsetLeft(),ay+4,Math.max(0,w-textInsetLeft()-textInsetRight()),Math.max(0,h-8)).intersect(clip);}
 @Override protected boolean showCaret(){return focused()&&(editing||ui!=null&&ui.keyboardMode());}
 private void changeBy(int part){
  if(!available(part))return;
  editing=false;selecting=false;
  if(part<0)minusPulse=clock()+.105;else plusPulse=clock()+.105;
  double previous=number();
  number(Math.max(min,Math.min(max,previous+part*step)));
  if(number()!=previous)changed();
 }
 @Override public void event(UiEvent e){
  if(!enabled||!visible)return;
  if(e.type==UiEvent.Type.DOWN&&e.button==1){
   int part=actionAt(e.x,e.y);
   if(part!=0){heldPart=available(part)?part:0;selecting=false;editing=false;changeBy(part);e.handled=true;return;}
   editing=true;outgoing=null;valueStart=-1;
  }
  if(e.type==UiEvent.Type.MOVE&&heldPart!=0){e.handled=true;return;}
  if(e.type==UiEvent.Type.UP&&e.button==1&&heldPart!=0){heldPart=0;selecting=false;e.handled=true;return;}
  if(e.type==UiEvent.Type.KEY&&(e.key==KeyEvent.VK_UP||e.key==KeyEvent.VK_DOWN)){
   changeBy(e.key==KeyEvent.VK_UP?1:-1);e.handled=true;return;
  }
  if(e.type==UiEvent.Type.TEXT||e.type==UiEvent.Type.KEY){editing=true;outgoing=null;valueStart=-1;}
  if(e.type==UiEvent.Type.BLUR){heldPart=0;selecting=false;if(editing)super.event(e);editing=false;return;}
  super.event(e);
 }
 @Override public void resetPress(){super.resetPress();heldPart=0;minusPulse=plusPulse=0;selecting=false;}
 @Override protected void paint(Painter p){
  metrics=p;painted=true;
  if(framed)surface(p);
  if(outgoing!=null&&!editing&&!theme().reducedMotion){
   float t=MotionValue.clamp((float)((clock()-valueStart)/.16));
   if(t<1){
    float ease=1-(float)Math.pow(1-t,3);float travel=Math.min(9,h*.22f);
    Rect c=textClip();p.clip(c);
    drawValue(p,outgoing,-direction*travel*ease,1-ease);
    drawValue(p,text,direction*travel*(1-ease),ease);
    p.clip(clip);
   }else{outgoing=null;paintText(p);}
  }else{outgoing=null;paintText(p);}
  p.clip(rect().intersect(clip));paintAction(p,-1);paintAction(p,1);p.clip(clip);
 }
 private void drawValue(Painter p,String value,float offset,float opacity){
  Rect c=textClip();float x=c.x+Math.max(0,(c.w-p.textWidth(value,14))/2);
  p.text(value,x,ay+(h-14)/2+offset,14,Theme.alpha(ink(),opacity));
 }
 private void paintAction(Painter p,int part){
  boolean down=heldPart==part;
  if(ui!=null&&down)down=actionAt(ui.pointerX(),ui.pointerY())==part;
  float target=down||clock()<(part<0?minusPulse:plusPulse)?1:0;
  float press=motion(part<0?"minusPress":"plusPress",target,39,.63f);
  float hover=motion(part<0?"minusHover":"plusHover",ui!=null&&actionAt(ui.pointerX(),ui.pointerY())==part&&available(part)?1:0,26,.96f);
  float scale=Math.max(.72f,Math.min(1.06f,1-.20f*press+.035f*hover));
  float cx=actionX(part)+sideWidth()/2,cy=ay+h/2;
  float extent=Math.min(5.5f,Math.max(0,sideWidth()/2-3))*scale;
  int color=Theme.alpha(Theme.mix(theme().muted,ink(),.65f+.35f*MotionValue.clamp(hover)),available(part)?1:.30f);
  // Both signs are analytic SDF line primitives, not font glyphs or button rectangles.
  p.line(cx-extent,cy,cx+extent,cy,1.5f*scale,color);
  if(part>0)p.line(cx,cy-extent,cx,cy+extent,1.5f*scale,color);
 }
}
