package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;

public class Card extends Panel {private String subtitle="";public Card(){this("Card");}public Card(String title){super(title);}public Card subtitle(String s){subtitle=s;return this;}@Override protected void paint(Painter p){super.paint(p);p.text(text,ax+16,ay+16,16,ink());if(!subtitle.isEmpty())p.text(subtitle,ax+16,ay+44,12,theme().muted);}}
