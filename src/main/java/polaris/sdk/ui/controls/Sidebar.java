package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;
/** Navigation is one selected glass row, not a plate nested inside another plate. */
public class Sidebar extends ListBox {
 public Sidebar(){w=200;h=280;rowHeight=43;rowGap=Spacing.GAP;glass=false;padding=Spacing.GAP;}
 public Sidebar(String... labels){this();items(labels);}
}
