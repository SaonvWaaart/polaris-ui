package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;

public class ListItem extends ToggleButton {public ListItem(){this("List item");}public ListItem(String s){super(s);h=34;}@Override protected void paint(Painter p){float a=selectedAmount();glassPart(p,ax,ay,w,h,theme().radius,theme().selectedTint*a+theme().hoverTint*hoverAmount()+theme().pressTint*pressAmount(),theme().accent,.36f*a,theme().blur);p.textWeight(text,ax+12,ay+(h-14)/2,14,ink(),selected?500:400);}}
