package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;
/** Selection modifies the underlying glass tint, without a second fill or selection stroke. */
public class ToggleButton extends Button {
 protected boolean selected;
 public ToggleButton(){this("Toggle");}public ToggleButton(String s){super(s);}
 public ToggleButton selected(boolean b){selected=b;return this;}public boolean selected(){return selected;}
 @Override public void activate(){if(!enabled)return;selected=!selected;changed();super.activate();}
 @Override protected float selectedAmount(){return MotionValue.clamp(motion("selected",selected?1:0,25,.80f));}
}
