package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;

public class Separator extends Widget {private boolean vertical;public Separator(){h=1;w=180;}public Separator vertical(boolean v){vertical=v;return this;}@Override protected void paint(Painter p){if(vertical)p.line(ax,ay,ax,ay+h,1,theme().border);else p.line(ax,ay,ax+w,ay,1,theme().border);}}
