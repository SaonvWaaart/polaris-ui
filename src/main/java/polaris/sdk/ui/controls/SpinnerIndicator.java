package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;

public class SpinnerIndicator extends Widget {public SpinnerIndicator(){w=h=32;}@Override protected void paint(Painter p){float s=Math.min(w,h);p.ring(ax,ay,s,3,.7f,ui==null?0:(float)(ui.time()*.3%1),theme().accent);}}
