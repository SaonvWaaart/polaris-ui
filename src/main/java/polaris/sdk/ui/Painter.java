package polaris.sdk.ui;
/** Draw-list target. Host renderers may implement this interface instead of the bundled JNI backend. */
public interface Painter {
 /** Called by Ui.render before any widget drawing; custom backends may override. */
 default void configure(Theme theme){}
 /** Scoped profile for the current widget. Null restores its normal radius argument. */
 default void corners(CornerRadii profile){}
 void clip(Rect r);
 /** Push an intersecting rounded content clip. Coordinates are logical/absolute.
  * A null profile follows the active theme, with the supplied radius. Max native depth: 32.
  * Custom painters that do not override these methods retain the existing rectangular clips. */
 default void pushShapeClip(Rect bounds,float radius,CornerRadii profile){}
 /** Pop only the last shaped content clip; does not change the rectangular scissor. */
 default void popShapeClip(){}
 void glass(float x,float y,float w,float h,float radius,Theme t,float blur);
 void fill(float x,float y,float w,float h,float radius,int color);
 void stroke(float x,float y,float w,float h,float radius,float thickness,int color);
 void line(float x,float y,float x2,float y2,float thickness,int color);
 void ring(float x,float y,float size,float thickness,float progress,float start,int color);
 void colorPlane(float x,float y,float w,float h,float hue);
 default void colorPlaneAlpha(float x,float y,float w,float h,float hue,float alpha){colorPlane(x,y,w,h,hue);}
 void text(String text,float x,float y,float size,int color);
 float textWidth(String text,float size);
 /** Affine text scaling without regenerating rasterized glyphs on every animated frame. */
 default void textScaled(String text,float x,float y,float size,int color,float scale){text(text,x,y,size*scale,color);}
 default void textWeight(String text,float x,float y,float size,int color,int weight){text(text,x,y,size,color);}
 default void textWeightScaled(String text,float x,float y,float size,int color,int weight,float scale){textScaled(text,x,y,size,color,scale);}
 default float textWidth(String text,float size,int weight){return textWidth(text,size);}

 /** Freeze the already drawn UI into a new backdrop for overlays. */
 void backdrop();
}
