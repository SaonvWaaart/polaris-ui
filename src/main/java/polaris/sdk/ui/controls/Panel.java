package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;

/** Container supporting absolute, row, column and grid layouts. */
public class Panel extends Widget {
 public enum Layout{ABSOLUTE,ROW,COLUMN,GRID}
 private boolean draggable,dragging;private float dragX,dragY,baseX,baseY;
 protected Layout flow=Layout.ABSOLUTE;protected float padding=Spacing.INSET,gap=Spacing.GAP;protected int columns=2;protected boolean glass=true;
 public Panel(){w=320;h=220;clipChildren=true;} public Panel(String title){super(title);w=320;h=220;clipChildren=true;}
 public Panel glass(boolean b){glass=b;return this;} public Panel layout(Layout l){flow=l;return this;}
 public Panel padding(float p){padding=Math.max(0,p);return this;} public Panel gap(float g){gap=Math.max(0,g);return this;}
 public float padding(){return padding;}public float gap(){return gap;}
 public Panel columns(int n){if(n<1)throw new IllegalArgumentException("columns");columns=n;return this;}
 /** Opt-in whole-surface dragging; interactive descendants retain their own input. */
 public Panel draggable(boolean value){draggable=value;return this;}
 @Override public Widget hit(float px,float py){Widget hit=super.hit(px,py);if(!draggable||hit==null)return hit;
  if(hit==this||hit instanceof Label&&!(hit instanceof Button))return this;return hit;}
 @Override public void event(UiEvent e){
  if(!draggable){super.event(e);return;}
  if(e.type==UiEvent.Type.DOWN&&e.button==1){dragging=true;dragX=e.x;dragY=e.y;beginPositionDrag();baseX=x;baseY=y;e.handled=true;}
  else if((e.type==UiEvent.Type.MOVE||e.type==UiEvent.Type.UP&&e.button==1)&&dragging){bounds(baseX+e.x-dragX,baseY+e.y-dragY,w,h);changed();e.handled=true;}
  if(e.type==UiEvent.Type.UP||e.type==UiEvent.Type.BLUR)dragging=false;
 }
 protected float contentTop(){return padding;}
 @Override protected float contentClipRadius(){return glass?theme().panelRadius:0;}
 @Override protected void layoutChildren(){float x=padding,y=contentTop(),cw=Math.max(0,w-2*padding);int i=0;float rowTop=contentTop(),rowMax=0;
  for(Widget c:children){if(!c.visible())continue;
   if(flow==Layout.COLUMN){c.bounds(x,y,cw,c.height());y+=c.height()+gap;}
   else if(flow==Layout.ROW){c.bounds(x,y,c.width(),Math.max(0,h-contentTop()-padding));x+=c.width()+gap;}
   else if(flow==Layout.GRID){float cell=(cw-gap*(columns-1))/columns;int col=i%columns;c.bounds(padding+col*(cell+gap),rowTop,Math.max(0,cell),c.height());rowMax=Math.max(rowMax,c.height());i++;if(i%columns==0){rowTop+=rowMax+gap;rowMax=0;}}
  }
 }
 @Override protected void paint(Painter p){if(glass)glassPart(p,ax,ay,w,h,theme().panelRadius,0,theme().surface,0,theme().blur);}
}
