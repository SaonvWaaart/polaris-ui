package polaris.sdk.ui;
/** Text cache/reconstruction policy; applies to every text-producing control. */
public enum TextMode {
 /** Native-DPI grayscale glyphs for small resting text; SDF for larger/strongly scaled text. */
 AUTO,
 /** Native-DPI hinted grayscale coverage; most useful for fixed-size small labels. */
 COVERAGE,
 /** A genuine single-channel signed-distance atlas, reconstructed by the GPU. Not MSDF. */
 SDF
}
