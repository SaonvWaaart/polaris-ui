package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;

public class Badge extends Label {public Badge(){this("3");}public Badge(String s){super(s);w=38;h=24;size=11;}
 @Override protected void paint(Painter p){glassPart(p,ax,ay,w,h,h/2,.30f,theme().accent,.65f,theme().blur);p.textWeight(text,ax+(w-p.textWidth(text,size,500))/2,ay+(h-size)/2,size,ink(),500);}}
