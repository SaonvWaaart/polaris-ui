package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;
import java.awt.event.KeyEvent;

/** Full-width continuous drag, pointer capture via Ui, monotonic visual following. */
public class Slider extends Widget {
 protected double min=0,max=100,value=50,step=1;
 protected boolean snapToStep,pointerMoved;protected float downX;
 protected float dragOffset,shownFraction=.5f;
 private boolean painted;
 public Slider(){focusable=true;w=230;h=32;}
 public Slider range(double min,double max){if(!Double.isFinite(min)||!Double.isFinite(max)||max<=min)throw new IllegalArgumentException("range");this.min=min;this.max=max;value(value);return this;}
 /** Explicit step enables quantization; defaults are continuous for pointer input. */
 public Slider step(double step){if(!Double.isFinite(step)||step<=0)throw new IllegalArgumentException("step");this.step=step;snapToStep=true;return this;}
 public Slider continuous(){snapToStep=false;return this;}
 public Slider value(double v){if(!Double.isFinite(v))throw new IllegalArgumentException("value");value=Math.max(min,Math.min(max,v));return this;}
 public double value(){return value;}
 public boolean discrete(){return snapToStep;}
 protected float fraction(){return (float)((value-min)/(max-min));}
 protected float thumbSize(){return Math.max(6,Math.min(25,h-4));}
 protected float inset(){return Math.min(w*.5f,thumbSize()*.5f+2);}
 protected float trackStart(){return ax+inset();}
 protected float trackLength(){return Math.max(.0001f,w-2*inset());}
 protected double pointerValue(float px){double f=Math.max(0,Math.min(1,(px-trackStart())/trackLength()));if(f<=0)return min;if(f>=1)return max;double v=min+f*(max-min);return snapToStep?Math.max(min,Math.min(max,min+Math.round((v-min)/step)*step)):v;}
 protected void setFromPointer(float px){double old=value;value(pointerValue(px));if(old!=value)changed();}
 protected float displayedFraction(){return painted?shownFraction:fraction();}
 @Override public void event(UiEvent e){
  if(e.type==UiEvent.Type.DOWN&&e.button==1){
   downX=e.x;pointerMoved=false;
   float thumb=trackStart()+trackLength()*displayedFraction();
   boolean grabbed=Math.abs(e.x-thumb)<=thumbSize()/2+3;
   dragOffset=grabbed?e.x-thumb:0;pressed=true;
   if(!grabbed)setFromPointer(e.x);e.handled=true;
  }else if(e.type==UiEvent.Type.MOVE&&pressed){pointerMoved|=Math.abs(e.x-downX)>.0001f;if(pointerMoved)setFromPointer(e.x-dragOffset);e.handled=true;
  }else if(e.type==UiEvent.Type.UP&&e.button==1&&pressed){if(pointerMoved||Math.abs(e.x-downX)>.0001f)setFromPointer(e.x-dragOffset);pressed=false;e.handled=true;
  }else if(e.type==UiEvent.Type.KEY){double old=value;switch(e.key){
   case KeyEvent.VK_LEFT:case KeyEvent.VK_DOWN:value(value-step);break;
   case KeyEvent.VK_RIGHT:case KeyEvent.VK_UP:value(value+step);break;
   case KeyEvent.VK_HOME:value(min);break;case KeyEvent.VK_END:value(max);break;default:return;
   }if(old!=value)changed();e.handled=true;
  }else if(e.type==UiEvent.Type.BLUR){pressed=false;dragOffset=0;}
 }
 protected void drawTrack(Painter p,float lo,float hi){
  float cy=ay+h/2,trackH=Math.max(3,Math.min(15,h*.48f));
  p.fill(ax,cy-trackH/2,w,trackH,trackH/2,theme().field);
  float a=lo<=0?ax:trackStart()+trackLength()*lo;
  float b=hi>=1?ax+w:trackStart()+trackLength()*hi;
  if(hi>lo)p.fill(a,cy-trackH/2,Math.max(0,b-a),trackH,trackH/2,Theme.alpha(theme().accent,.76f));
 }
 protected void drawThumb(Painter p,float f,float pressure){
  float size=thumbSize()+pressure*1.6f+hoverAmount()*.4f,cx=trackStart()+trackLength()*f,cy=ay+h/2;
  glassPart(p,cx-size/2,cy-size/2,size,size,size/2,.57f+pressure*.025f,theme().accent,1,theme().blur);
 }
 @Override protected void paint(Painter p){
  shownFraction=MotionValue.clamp(follow("dragValue",fraction(),70));painted=true;
  drawTrack(p,0,shownFraction);drawThumb(p,shownFraction,pressAmount());
 }
}
