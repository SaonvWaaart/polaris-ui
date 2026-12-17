package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;

/** Drag either endpoint, or drag the selected interval as a whole without changing its span. */
public class RangeSlider extends Slider {
 private double upper=75,grabLow,grabHigh;private boolean upperActive,wholeRange;
 private float grabX,shownLow=.25f,shownHigh=.75f;private boolean painted;
 public RangeSlider(){value=25;}
 public RangeSlider values(double low,double high){if(!Double.isFinite(low)||!Double.isFinite(high)||low>high)throw new IllegalArgumentException("range values");value(low);upper=Math.max(value,Math.min(max,Math.max(min,high)));return this;}
 @Override public RangeSlider range(double a,double b){super.range(a,b);upper=Math.max(value,Math.min(max,upper));return this;}
 public double low(){return value;}public double high(){return upper;}
 @Override protected void setFromPointer(float px){
  double oldLow=value,oldHigh=upper;
  if(wholeRange){double delta=(px-grabX)/trackLength()*(max-min);if(snapToStep)delta=Math.round(delta/step)*step;
   delta=Math.max(min-grabLow,Math.min(max-grabHigh,delta));value=grabLow+delta;upper=grabHigh+delta;
  }else{double v=pointerValue(px);if(upperActive)upper=Math.max(value,v);else value=Math.min(upper,v);}
  if(oldLow!=value||oldHigh!=upper)changed();
 }
 @Override public void event(UiEvent e){
  if(e.type==UiEvent.Type.DOWN&&e.button==1){
   downX=e.x;pointerMoved=false;
   float x1=trackStart()+trackLength()*(painted?shownLow:fraction()),x2=trackStart()+trackLength()*(painted?shownHigh:(float)((upper-min)/(max-min)));
   float reach=thumbSize()/2+3;boolean nearLow=Math.abs(e.x-x1)<=reach,nearHigh=Math.abs(e.x-x2)<=reach;
   wholeRange=!nearLow&&!nearHigh&&e.x>x1&&e.x<x2;
   upperActive=Math.abs(e.x-x2)<Math.abs(e.x-x1);pressed=true;
   if(wholeRange){grabX=e.x;grabLow=value;grabHigh=upper;dragOffset=0;}
   else{float selected=upperActive?x2:x1;boolean grabbed=Math.abs(e.x-selected)<=reach;dragOffset=grabbed?e.x-selected:0;if(!grabbed)setFromPointer(e.x);}
   e.handled=true;return;
  }
  if(e.type==UiEvent.Type.KEY){
   if(e.key==32){upperActive=!upperActive;e.handled=true;return;}
   double oldLow=value,oldHigh=upper,delta=(e.key==37||e.key==40)?-step:(e.key==39||e.key==38)?step:0;
   if(delta!=0){if(upperActive)upper=Math.max(value,Math.min(max,upper+delta));else value=Math.max(min,Math.min(upper,value+delta));}
   else if(e.key==36){if(upperActive)upper=value;else value=min;}
   else if(e.key==35){if(upperActive)upper=max;else value=upper;}else return;
   if(oldLow!=value||oldHigh!=upper)changed();e.handled=true;return;
  }
  super.event(e);if(e.type==UiEvent.Type.UP||e.type==UiEvent.Type.BLUR)wholeRange=false;
 }
 @Override protected void paint(Painter p){
  shownLow=MotionValue.clamp(follow("rangeLow",fraction(),70));shownHigh=MotionValue.clamp(follow("rangeHigh",(float)((upper-min)/(max-min)),70));painted=true;
  drawTrack(p,shownLow,shownHigh);float pressure=pressAmount();
  drawThumb(p,shownLow,wholeRange||!upperActive?pressure:0);drawThumb(p,shownHigh,wholeRange||upperActive?pressure:0);
 }
}
