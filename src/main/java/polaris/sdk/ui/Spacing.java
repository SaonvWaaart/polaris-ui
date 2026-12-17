package polaris.sdk.ui;
/** Shared logical-unit rhythm. Does not rewrite host-authored absolute coordinates. */
public final class Spacing {
 private Spacing(){}
 public static final float INSET=16f, GAP=12f, COMPACT_INSET=4f, CONTROL_HEIGHT=38f, LABEL_HEIGHT=20f;
 public static float columnWidth(float width,float inset,float gap,int columns){
  if(columns<1)throw new IllegalArgumentException("columns");
  return Math.max(0,(width-2*inset-gap*(columns-1))/columns);
 }
}
