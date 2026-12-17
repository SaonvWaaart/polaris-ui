package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;
/** A single tinted glass surface. Press animates the surface and content together. */
public class Button extends Widget {
 protected boolean primary;
 public Button(){this("Button");}public Button(String text){super(text);focusable=true;}
 public Button primary(boolean value){primary=value;return this;}
 protected float selectedAmount(){return 0;}
 @Override protected boolean pressTransform(){return true;}
 @Override protected void paint(Painter p){stateSurface(p,selectedAmount(),primary?1:0);float fs=theme().fontSize;int weight=500;p.textWeight(text,ax+(w-p.textWidth(text,fs,weight))/2,ay+(h-fs)/2,fs,ink(),weight);}
}
