package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;

/** Identical absolute drag mapping for horizontal and vertical scrollbars, without a grab jump. */
public class ScrollBar extends Slider {
 private boolean vertical=true;private float page=.25f,grab,shown;private boolean painted;
 public ScrollBar(){w=14;h=130;value=0;}
 public ScrollBar vertical(boolean v){vertical=v;return this;}
 public ScrollBar page(float ratio){if(!Float.isFinite(ratio))throw new IllegalArgumentException("page");page=Math.max(.04f,Math.min(1,ratio));return this;}
 private float length(){return vertical?h:w;}
 private float thumbLength(){return Math.min(length(),Math.max(18,length()*page));}
 private float origin(){return vertical?ay:ax;}
 private void drag(float pointer){float travel=length()-thumbLength();double old=value;value(travel<=0?min:min+Math.max(0,Math.min(1,(pointer-origin()-grab)/travel))*(max-min));if(value!=old)changed();}
 @Override public void event(UiEvent e){
  float pointer=vertical?e.y:e.x;
  if(e.type==UiEvent.Type.DOWN&&e.button==1){downX=pointer;pointerMoved=false;float start=origin()+(length()-thumbLength())*(painted?shown:fraction());boolean onThumb=pointer>=start&&pointer<=start+thumbLength();grab=onThumb?pointer-start:thumbLength()/2;pressed=true;if(!onThumb)drag(pointer);e.handled=true;return;}
  if(e.type==UiEvent.Type.MOVE&&pressed){pointerMoved|=Math.abs(pointer-downX)>.0001f;if(pointerMoved)drag(pointer);e.handled=true;return;}
  if(e.type==UiEvent.Type.UP&&e.button==1&&pressed){if(pointerMoved||Math.abs(pointer-downX)>.0001f)drag(pointer);pressed=false;e.handled=true;return;}
  if(e.type==UiEvent.Type.KEY&&vertical&&(e.key==38||e.key==40)){double old=value;value(value+(e.key==40?step:-step));if(old!=value)changed();e.handled=true;return;}
  super.event(e);
 }
 @Override protected void paint(Painter p){
  shown=MotionValue.clamp(follow("scrollThumb",fraction(),72));painted=true;
  p.fill(ax,ay,w,h,Math.min(6,Math.min(w,h)/2),Theme.alpha(theme().field,.65f));
  float travel=length()-thumbLength(),radius=Math.min(5,Math.min(w,h)/2);
  if(vertical)glassPart(p,ax+1,ay+travel*shown,Math.max(0,w-2),thumbLength(),radius,.42f+pressAmount()*.03f,theme().accent,1,theme().blur);
  else glassPart(p,ax+travel*shown,ay+1,thumbLength(),Math.max(0,h-2),radius,.42f+pressAmount()*.03f,theme().accent,1,theme().blur);
 }
}
