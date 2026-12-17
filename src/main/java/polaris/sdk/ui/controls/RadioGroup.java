package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;

public class RadioGroup extends Panel {
 private int selected=-1;
 public RadioGroup(){glass=false;flow=Layout.ROW;gap=Spacing.GAP;padding=0;h=36;w=330;}
 public RadioGroup(String... labels){this();for(String s:labels)option(s);}
 public RadioGroup option(String s){RadioButton b=new RadioButton(s);b.group=this;b.bounds(0,0,105,36);add(b);return this;}
 void choose(RadioButton b){select(children.indexOf(b));}
 public void select(int index){if(index<0||index>=children.size())throw new IllegalArgumentException("index");selected=index;for(int i=0;i<children.size();i++)((RadioButton)children.get(i)).selected(i==index);changed();}
 public int selectedIndex(){return selected;}
 @Override protected void layoutChildren(){if(!children.isEmpty())for(Widget c:children)c.bounds(c.x(),c.y(),Math.max(1,(w-gap*(children.size()-1))/children.size()),h);super.layoutChildren();}
}
