package polaris.sdk.ui;

/**
 * Named material-only presets used by the demo settings panel.
 * The label "Morden" intentionally preserves the requested spelling.
 * Applying a preset changes exactly the eight material values; it does not
 * replace the Theme, palette, type settings, geometry, motion, or background.
 */
public enum MaterialPreset {
    /** Sigma 15, refraction 15, dispersion 1, opacity 1, shine 1.5, blur 1, tint .5, selected tint .5. */
    MORDEN("Morden", 15f, 15f, 1f, 1f, 1.5f, 1f, .5f, .5f),
    /** Sigma 1.5, refraction 30, dispersion 2, opacity 1, shine 1.5, blur 1, tint .5, selected tint .5. */
    LIQUID_GLASS("LiquidGlass", 1.5f, 30f, 2f, 1f, 1.5f, 1f, .5f, .5f),
    /** Sigma/refraction/dispersion/blur 0, opacity/tint/selected tint 1, shine 1.5. */
    NORMAL("Normal", 0f, 0f, 0f, 1f, 1.5f, 0f, 1f, 1f);

    private final String displayName;
    private final float sigma,refraction,dispersion,opacity,shine,blur,tint,selectedTint;

    MaterialPreset(String name,float sigma,float refraction,float dispersion,float opacity,
                   float shine,float blur,float tint,float selectedTint){
        displayName=name;this.sigma=sigma;this.refraction=refraction;this.dispersion=dispersion;
        this.opacity=opacity;this.shine=shine;this.blur=blur;this.tint=tint;this.selectedTint=selectedTint;
    }
    /** Exact label displayed by the settings panel. */
    public String displayName(){return displayName;}
    /**
     * Apply the eight stored values to an existing theme, on its UI thread.
     * No values are inherited from the previously selected preset.
     * @param theme the current mutable theme; must not be null
     * @return the same theme instance, for chaining
     */
    public Theme applyTo(Theme theme){
        if(theme==null)throw new NullPointerException("theme");
        return theme.sigma(sigma).refraction(refraction).dispersion(dispersion).opacity(opacity)
            .shine(shine).blur(blur).tint(tint).selectedTint(selectedTint);
    }
}
