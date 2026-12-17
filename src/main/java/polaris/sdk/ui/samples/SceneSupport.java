package polaris.sdk.ui.samples;

import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
import java.util.Locale;

/** Shared composition helpers for the examples; no replacement rendering backend. */
final class SceneSupport {
 static final float INSET=Spacing.INSET,GAP=Spacing.GAP;
 private SceneSupport(){}
 static <T extends Widget>T mount(Widget parent,T child,String id){if(id!=null)child.id(id);parent.add(child);return child;}
 static <T extends Widget>T place(T child,float x,float y,float w,float h){child.bounds(x,y,Math.max(0,w),Math.max(0,h));return child;}
 static Label title(String text){return new Label(text).size(20).weight(600);}
 static Label caption(String text){return new MutedLabel(text);}
 static String money(int cents){return String.format(Locale.ROOT,"¥%.2f",cents/100.0);}
 static String wrap(String text,int columns){
  StringBuilder out=new StringBuilder();int width=0;
  for(int i=0;i<text.length();){int cp=text.codePointAt(i);i+=Character.charCount(cp);
   if(cp=='\n'){out.append('\n');width=0;continue;}
   int units=cp<128?1:2;
   if(width+units>columns){out.append('\n');width=0;}
   out.appendCodePoint(cp);width+=units;
  }return out.toString();
 }
 static void notice(Widget node,String title,String message){if(node.ui()!=null)node.ui().notify(title,message);}
 static final class MutedLabel extends Label {
  MutedLabel(String s){super(s);size=12;}
  @Override protected void paint(Painter p){color=theme().muted;super.paint(p);}
 }
 /** Decorative neutral line-art, assembled with the public SDF Painter primitives. */
 static final class Artwork extends Widget {
  private final String kind;
  Artwork(String kind){this.kind=kind;w=h=64;}
  @Override protected void paint(Painter p){
   float s=Math.min(w,h),cx=ax+w/2,cy=ay+h/2;int ink=Theme.alpha(theme().text,.72f);
   glassPart(p,ax,ay,w,h,Math.min(14,s*.2f),.07f,theme().accent,.10f,theme().blur);
   if(kind.equals("record")){
    for(int i=0;i<5;i++){float r=s*(.36f-i*.037f);p.ring(cx-r,cy-r,r*2,1.2f,1,0,Theme.alpha(theme().text,.10f+i*.025f));}
    p.ring(cx-s*.14f,cy-s*.14f,s*.28f,2f,1,0,ink);p.fill(cx-3,cy-3,6,6,3,ink);
    p.line(cx+s*.23f,cy-s*.22f,cx+s*.1f,cy+s*.13f,2,ink);
   }else if(kind.equals("cup")){
    p.line(cx-s*.18f,cy-s*.12f,cx-s*.13f,cy+s*.24f,1.7f,ink);
    p.line(cx+s*.18f,cy-s*.12f,cx+s*.13f,cy+s*.24f,1.7f,ink);
    p.line(cx-s*.13f,cy+s*.24f,cx+s*.13f,cy+s*.24f,1.7f,ink);
    p.line(cx-s*.23f,cy-s*.13f,cx+s*.23f,cy-s*.13f,1.7f,ink);
    p.line(cx,cy-s*.15f,cx+s*.08f,cy-s*.34f,1.7f,ink);
   }else if(kind.equals("file")){
    p.stroke(cx-s*.18f,cy-s*.26f,s*.36f,s*.5f,3,1.5f,ink);
    for(int i=0;i<3;i++)p.line(cx-s*.10f,cy-s*.1f+i*s*.10f,cx+s*.10f,cy-s*.1f+i*s*.10f,1.3f,ink);
   }else{
    p.ring(cx-s*.24f,cy-s*.08f-s*.24f,s*.48f,1.7f,.5f,.25f,ink);
    p.line(cx-s*.27f,cy-s*.07f,cx+s*.27f,cy-s*.07f,1.7f,ink);
    p.line(cx-s*.12f,cy+s*.18f,cx+s*.12f,cy+s*.18f,1.7f,ink);
    p.line(cx-s*.10f,cy-s*.29f,cx-s*.10f,cy-s*.17f,1.5f,ink);
    p.line(cx+s*.04f,cy-s*.34f,cx+s*.04f,cy-s*.19f,1.5f,ink);
   }
  }
 }
 /** A real app-like scene. Insets remain shared with the existing 16/12 spacing scale. */
 static abstract class AppScene extends Panel {
  final Label brand,subtitle;final Badge local=new Badge("本地示例");
  AppScene(String title,String note){glass(false);padding(0);gap(Spacing.GAP);clipChildren(false);w=1040;h=574;
   brand=mount(this,SceneSupport.title(title),null);subtitle=mount(this,caption(note),null);mount(this,local,null);
  }
  public float preferredHeight(float width){return 574;}
  final void header(){place(brand,0,0,Math.max(0,w-136),30);place(subtitle,0,36,Math.max(0,w-136),22);place(local,w-110,5,110,28);}
 }
}
