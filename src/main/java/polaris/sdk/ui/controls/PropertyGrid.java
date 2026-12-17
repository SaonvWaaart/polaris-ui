package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;

import java.util.*;
import java.util.function.BiConsumer;
public class PropertyGrid extends ScrollPane {
 private static final class PropertyLabel extends Label {
  PropertyLabel(String text){super(text);}
  @Override protected void paint(Painter p){p.text(text,ax,ay+(h-size)/2,size,ink());}
 }
 private final java.util.Map<String,Object> values=new LinkedHashMap<String,Object>();private BiConsumer<String,Object> listener;
 public PropertyGrid(){w=360;h=210;}
 public PropertyGrid onPropertyChange(BiConsumer<String,Object> c){listener=c;return this;}public Map<String,Object> values(){return Collections.unmodifiableMap(values);}
 public PropertyGrid property(String name,Object value){if(values.containsKey(name))throw new IllegalArgumentException("Duplicate property "+name);values.put(name,value);Label label=new PropertyLabel(name);label.bounds(12,12+(values.size()-1)*45,130,28);add(label);Widget editor;
  if(value instanceof Boolean){Switch box=new Switch("");box.selected((Boolean)value);box.onChange(w->update(name,box.selected()));editor=box;}
  else if(value instanceof Number){NumberField number=new NumberField(((Number)value).doubleValue());number.onChange(w->update(name,number.number()));editor=number;}
  else {TextField text=new TextField(String.valueOf(value));text.onChange(w->update(name,text.value()));editor=text;}
  editor.bounds(145,8+(values.size()-1)*45,Math.max(80,w-165),34);add(editor);return this;
 }
 private void update(String name,Object value){values.put(name,value);changed();if(listener!=null)listener.accept(name,value);}
 @Override protected void layoutChildren(){
  float content=Math.max(0,w-2*padding),labelWidth=Math.max(0,(content-gap)*.40f);
  for(int i=0;i<children.size();i++){
   Widget c=children.get(i);float yy=padding+(i/2)*(Spacing.CONTROL_HEIGHT+gap);
   c.bounds(i%2==0?padding:padding+labelWidth+gap,yy,
      i%2==0?labelWidth:Math.max(0,content-labelWidth-gap),Spacing.CONTROL_HEIGHT);
  }
  super.layoutChildren();
 }
}
