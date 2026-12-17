package polaris.sdk.ui;
/** Immutable logical-pixel rectangle. Top-left coordinates, bottom/right excluded. */
public final class Rect {
 public final float x,y,w,h;
 public Rect(float x,float y,float w,float h){this.x=x;this.y=y;this.w=Math.max(0,w);this.h=Math.max(0,h);}
 public boolean contains(float px,float py){return px>=x&&py>=y&&px<x+w&&py<y+h;}
 public Rect intersect(Rect b){float l=Math.max(x,b.x),t=Math.max(y,b.y);return new Rect(l,t,Math.max(0,Math.min(x+w,b.x+b.w)-l),Math.max(0,Math.min(y+h,b.y+b.h)-t));}
 public Rect inset(float v){return new Rect(x+v,y+v,Math.max(0,w-v*2),Math.max(0,h-v*2));}
 public boolean empty(){return w<=0||h<=0;}
}
