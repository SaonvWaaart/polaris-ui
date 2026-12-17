package polaris.sdk.ui;

/** Mutable standalone-background settings, separate from the UI's material/palette.
 * Host integrations may read these settings, but remain responsible for their own scene.
 * Mutate on the Ui/render thread, or through Ui.post().
 */
public final class BackgroundSettings {
 private boolean grid,animated=true;
 private double elapsed,previous=Double.NaN;
 public boolean grid(){return grid;}
 public BackgroundSettings grid(boolean enabled){grid=enabled;return this;}
 public boolean animated(){return animated;}
 public BackgroundSettings animated(boolean enabled){animated=enabled;return this;}
 /** Advance the background clock; pausing freezes the current frame instead of resetting to zero. */
 public float time(double now){
  if(!Double.isFinite(now))throw new IllegalArgumentException("Background time must be finite");
  if(!Double.isNaN(previous)&&animated)elapsed+=Math.max(0,Math.min(.25,now-previous));
  previous=now;return (float)elapsed;
 }
 /** Explicitly restart the background animation. Does not change grid or pause settings. */
 public void resetTime(){elapsed=0;previous=Double.NaN;}
}
