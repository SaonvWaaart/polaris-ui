package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;

/** A standalone tip widget, or use anyWidget.tooltip(text) for delayed hover display. */
public class Tooltip extends Label {public Tooltip(){this("Tooltip");}public Tooltip(String s){super(s);w=200;h=32;size=12;}@Override protected void paint(Painter p){glassPart(p,ax,ay,w,h,8,.07f,theme().surface,0,theme().blur);p.text(text,ax+10,ay+9,12,ink());}}
