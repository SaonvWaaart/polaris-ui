package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;
/** Rounded content clipping with a scrollbar gutter only when content overflows. */
public class ScrollPane extends Panel {
 protected float scrollY,contentHeight;private float shownScroll;private boolean snapReveal,dragging;private float grab;
 private static final float GUTTER=12,TRACK=7;
 public ScrollPane(){clipChildren=true;w=320;h=180;}
 public void reveal(Widget widget){snapReveal=true;float top=widget.absoluteY(),bottom=top+widget.height();if(top<ay+padding)scroll(scrollY+top-ay-padding);else if(bottom>ay+h-padding)scroll(scrollY+bottom-ay-h+padding);}
 public float scroll(){return scrollY;}
 public ScrollPane scroll(float value){scrollY=Math.max(0,Math.min(maxScroll(),value));return this;}
 protected float maxScroll(){return Math.max(0,contentHeight+padding-h);}
 public boolean hasScrollbar(){return maxScroll()>.001f;}
 /** Layout width, with equal base insets and a conditional scrollbar gutter. */
 public float contentWidth(){return Math.max(0,w-2*padding-(hasScrollbar()?GUTTER:0));}
 @Override protected float offsetY(){return -shownScroll;}
 @Override protected Rect childClip(){return clip.intersect(new Rect(ax,ay,Math.max(0,w-(hasScrollbar()?padding+GUTTER:0)),h));}
 @Override protected void layoutChildren(){
  float outerWidth=w;boolean before=hasScrollbar();
  try{if(before)w=Math.max(0,w-GUTTER);super.layoutChildren();}finally{w=outerWidth;}
  contentHeight=0;for(Widget c:children)if(c.visible())contentHeight=Math.max(contentHeight,c.y()+c.height());
  // Updating the gutter does not leave stale wide content after resizing.
  if(before!=hasScrollbar()){try{if(hasScrollbar())w=Math.max(0,w-GUTTER);super.layoutChildren();}finally{w=outerWidth;}}
  scroll(scrollY);if(snapReveal){snapMotion("scroll",scrollY);shownScroll=scrollY;snapReveal=false;}else shownScroll=Math.max(0,Math.min(maxScroll(),follow("scroll",scrollY,dragging?72:36)));
 }
 @Override public Widget hit(float x,float y){if(visible&&enabled&&hasScrollbar()&&contains(x,y)&&x>=ax+w-padding-GUTTER)return this;return super.hit(x,y);}
 private float trackHeight(){return Math.max(0,h-2*padding);}
 private float trackX(){return ax+w-padding-TRACK;}
 private float thumbLength(){float track=trackHeight();return Math.min(track,Math.max(24,track*h/Math.max(h,contentHeight+padding)));}
 @Override protected void paintOverlay(Painter p){if(hasScrollbar()){
  pushContentClip(p);try{float track=trackHeight(),thumb=thumbLength();p.fill(trackX(),ay+padding,TRACK,track,TRACK/2,theme().field);p.fill(trackX(),ay+padding+(track-thumb)*shownScroll/maxScroll(),TRACK,thumb,TRACK/2,theme().selected);}finally{popContentClip(p);}
 }}
 private void dragTo(float py){float travel=Math.max(0,trackHeight()-thumbLength());scroll(travel>0?(py-ay-padding-grab)/travel*maxScroll():0);changed();}
 @Override public void event(UiEvent e){
  if(e.type==UiEvent.Type.WHEEL){scroll(scrollY+e.wheel*30);e.handled=true;changed();}
  else if(e.type==UiEvent.Type.DOWN&&e.button==1&&hasScrollbar()&&e.x>=ax+w-padding-GUTTER){float start=ay+padding+(trackHeight()-thumbLength())*shownScroll/maxScroll();boolean inside=e.y>=start&&e.y<=start+thumbLength();grab=inside?e.y-start:thumbLength()/2;dragging=true;pressed=true;if(!inside)dragTo(e.y);e.handled=true;}
  else if((e.type==UiEvent.Type.MOVE||e.type==UiEvent.Type.UP&&e.button==1)&&dragging){dragTo(e.y);e.handled=true;}
  if(e.type==UiEvent.Type.UP||e.type==UiEvent.Type.BLUR){dragging=false;pressed=false;}
 }
}
