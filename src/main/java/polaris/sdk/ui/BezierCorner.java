package polaris.sdk.ui;
/** One cubic Bezier quarter-corner. All lengths use logical UI units. */
public final class BezierCorner {
 public final float radius, smoothing;
 /** Smoothing 0 uses the usual cubic quarter-circle approximation; 1 has zero endpoint curvature. */
 public BezierCorner(float radius,float smoothing){
  if(!Float.isFinite(radius)||radius<0)throw new IllegalArgumentException("radius must be finite and >= 0");
  if(!Float.isFinite(smoothing)||smoothing<0||smoothing>1)throw new IllegalArgumentException("smoothing must be 0..1");
  this.radius=radius;this.smoothing=smoothing;
 }
 /** Cubic tangent handle length divided by radius. */
 public float handle(){return .55228475f+.44771525f*smoothing;}
}
