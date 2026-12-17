package polaris.sdk.ui;
/** UI-wide edge coverage. No fullscreen blur or FXAA is used. */
public enum Antialiasing {
 /** Hard geometry and glyph edges, primarily for pixel tests or deliberate pixel styling. */
 OFF,
 /** One screen-pixel analytic SDF / glyph coverage. */
 ANALYTIC,
 /** Four subpixel coverage samples for SDF geometry and distance-field text. */
 HIGH
}
