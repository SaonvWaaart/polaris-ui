package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;

public class StatusBar extends Widget {private String right="";public StatusBar(){this("Ready");}public StatusBar(String text){super(text);h=28;w=400;}public StatusBar right(String value){right=value;return this;}@Override protected void paint(Painter p){p.fill(ax,ay,w,h,0,theme().field);p.line(ax,ay,ax+w,ay,1,theme().border);p.text(text,ax+10,ay+8,11,theme().muted);p.text(right,ax+w-10-p.textWidth(right,11),ay+8,11,theme().muted);}}
