package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;

public class GroupBox extends Panel {public GroupBox(){this("Group");}public GroupBox(String title){super(title);padding=Spacing.INSET;}@Override protected float contentTop(){return padding+Spacing.LABEL_HEIGHT+gap;}@Override protected void paint(Painter p){super.paint(p);p.textWeight(text,ax+padding,ay+padding,13,ink(),600);}}
