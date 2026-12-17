package polaris.sdk.ui;
public final class UiEvent {
 public enum Type{MOVE,DOWN,UP,WHEEL,KEY,TEXT,BLUR}
 public final Type type;public float x,y,wheel;public int button,key,modifiers,clicks=1;public String text="";public boolean handled;
 public UiEvent(Type type){this.type=type;}
 public boolean shift(){return (modifiers&64)!=0;} public boolean ctrl(){return (modifiers&128)!=0;} public boolean alt(){return (modifiers&512)!=0;}
 public UiEvent at(float x,float y){this.x=x;this.y=y;return this;}
 public static UiEvent key(int code,int mods){UiEvent e=new UiEvent(Type.KEY);e.key=code;e.modifiers=mods;return e;}
 public static UiEvent text(String text){UiEvent e=new UiEvent(Type.TEXT);e.text=text;return e;}
}
