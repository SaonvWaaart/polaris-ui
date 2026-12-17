package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;

public class Callout extends Widget {private String message="";public Callout(){this("提示","");}public Callout(String title,String body){super(title);message=body;w=320;h=68;}public Callout message(String s){message=s;return this;}@Override protected void paint(Painter p){glassPart(p,ax,ay,w,h,14,.065f,theme().accent,.34f,theme().blur);p.textWeight(text,ax+16,ay+12,14,ink(),500);p.text(message,ax+16,ay+37,12,theme().muted);}}
