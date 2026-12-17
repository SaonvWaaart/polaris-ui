package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;

public class Accordion extends Panel {
 private boolean expanded=true;private float expandedHeight=160;private boolean initialized;private float progress=1;
 public Accordion(){this("Accordion");}public Accordion(String s){super(s);h=expandedHeight;focusable=true;}
 public boolean expanded(){return expanded;}public Accordion expanded(boolean e){expanded=e;return this;}
 @Override protected float contentTop(){return 36+gap;}
 @Override protected Rect childClip(){return clip.intersect(rect());}
 @Override public Widget hit(float px,float py){if(!expanded)return contains(px,py)?this:null;return super.hit(px,py);}
 @Override protected void layoutChildren(){if(!initialized){expandedHeight=Math.max(36,h);initialized=true;}progress=MotionValue.clamp(motion("expansion",expanded?1:0,23,.96f));h=36+(expandedHeight-36)*progress;for(Widget c:children)c.visible(progress>.003f);super.layoutChildren();}
 @Override protected void paint(Painter p){super.paint(p);float midX=ax+21,midY=ay+18,tilt=motion("arrow",expanded?1:0,23,.85f);p.line(midX-4,midY-2+4*tilt,midX,midY+2-4*tilt,1.4f,theme().text);p.line(midX,midY+2-4*tilt,midX+4,midY-2+4*tilt,1.4f,theme().text);p.textWeight(text,ax+39,ay+11,14,ink(),500);}
 @Override public void event(UiEvent e){if(e.type==UiEvent.Type.DOWN)pressed=true;if(e.type==UiEvent.Type.UP){if(pressed&&e.y<ay+36){expanded=!expanded;changed();}pressed=false;}else if(e.type==UiEvent.Type.KEY&&(e.key==10||e.key==32)){expanded=!expanded;changed();e.handled=true;}}
}
