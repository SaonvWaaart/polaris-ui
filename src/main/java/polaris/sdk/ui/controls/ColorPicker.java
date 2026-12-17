package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;
import java.awt.Color;
public class ColorPicker extends Button {
 private int color=0xff77b7ff;
 public ColorPicker(){refresh();}
 public ColorPicker color(int rgba){color=rgba;refresh();return this;}public int color(){return color;}
 private void refresh(){text=String.format("#%08X",color);}
 @Override protected void paint(Painter p){super.paint(p);p.fill(ax+10,ay+8,20,h-16,5,color);}
 @Override public void activate(){if(ui!=null)ui.popup(new ColorPopup(),ax,ay+h+Spacing.COMPACT_INSET);}
 private final class ColorPopup extends Panel {
  float hue,sat,bright,alpha,planeHeight;boolean drag;
  final Slider hueBar=new Slider(),alphaBar=new Slider();final TextField hex=new TextField();final Button done=new Button("完成");
  ColorPopup(){
   w=320;h=326;
   float[] hsv=Color.RGBtoHSB((color>>16)&255,(color>>8)&255,color&255,null);hue=hsv[0];sat=hsv[1];bright=hsv[2];alpha=(color>>>24)/255f;
   hueBar.range(0,1).step(.001).value(hue);hueBar.id("colorHue");hueBar.onChange(w->{hue=(float)hueBar.value();update();});
   alphaBar.range(0,1).step(.001).value(alpha);alphaBar.id("colorAlpha");alphaBar.onChange(w->{alpha=(float)alphaBar.value();update();});
   hex.id("colorHex");hex.value(String.format("#%08X",color));
   hex.onSubmit(s->{try{String raw=s.replace("#","");long n=Long.parseLong(raw,16);if(raw.length()==6)n|=0xff000000L;if(raw.length()!=6&&raw.length()!=8)throw new IllegalArgumentException();ColorPicker.this.color((int)n);ColorPicker.this.changed();ui.close(this);}catch(Exception e){ui.notify("颜色格式","使用 #RRGGBB 或 #AARRGGBB");}});
   done.id("colorDone");done.onClick(w->ui.close(this));add(hueBar);add(alphaBar);add(hex);add(done);
  }
  @Override protected void layoutChildren(){
   float content=Math.max(0,w-2*padding),footer=h-padding-Spacing.CONTROL_HEIGHT;
   float aY=footer-gap-30,hY=aY-gap-30,labelWidth=Spacing.LABEL_HEIGHT;
   planeHeight=Math.max(0,hY-gap-padding);
   hueBar.bounds(padding+labelWidth+gap,hY,Math.max(0,content-labelWidth-gap),30);
   alphaBar.bounds(padding+labelWidth+gap,aY,Math.max(0,content-labelWidth-gap),30);
   float buttonWidth=Math.min(88,Math.max(0,(content-gap)*.34f));
   hex.bounds(padding,footer,Math.max(0,content-buttonWidth-gap),Spacing.CONTROL_HEIGHT);
   done.bounds(w-padding-buttonWidth,footer,buttonWidth,Spacing.CONTROL_HEIGHT);
  }
  void update(){ColorPicker.this.color((Math.round(alpha*255)<<24)|(Color.HSBtoRGB(hue,sat,bright)&0xffffff));hex.value(String.format("#%08X",color));ColorPicker.this.changed();}
  @Override protected void paint(Painter p){
   glassPart(p,ax,ay,w,h,theme().panelRadius,.07f,theme().surface,0,theme().blur);
   float pw=Math.max(0,w-2*padding);p.colorPlane(ax+padding,ay+padding,pw,planeHeight,hue);
   float cx=ax+padding+sat*pw,cy=ay+padding+(1-bright)*planeHeight;
   p.stroke(cx-5,cy-5,10,10,5,2,0xffffffff);
   p.text("H",ax+padding,ay+hueBar.y()+(hueBar.height()-12)/2,12,theme().muted);
   p.text("A",ax+padding,ay+alphaBar.y()+(alphaBar.height()-12)/2,12,theme().muted);
  }
  @Override public void event(UiEvent e){
   if(e.type==UiEvent.Type.DOWN&&e.button==1&&e.x>=ax+padding&&e.x<ax+w-padding&&e.y>=ay+padding&&e.y<ay+padding+planeHeight){drag=true;set(e);e.handled=true;}
   else if(e.type==UiEvent.Type.MOVE&&drag){set(e);e.handled=true;}
   else if(e.type==UiEvent.Type.UP||e.type==UiEvent.Type.BLUR)drag=false;
  }
  void set(UiEvent e){sat=Math.max(0,Math.min(1,(e.x-ax-padding)/Math.max(1,w-2*padding)));bright=1-Math.max(0,Math.min(1,(e.y-ay-padding)/Math.max(1,planeHeight)));update();}
 }
}
