package polaris.sdk.ui.samples;

import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
import java.util.*;
import static polaris.sdk.ui.samples.SceneSupport.*;

/** ClickGUI-like game-client configuration. UI state only: no injection, game hooks or network. */
public final class ClientScene extends SceneSupport.AppScene {
 public static final class Module {
  public final String name,description;public final int category;public boolean enabled,hold;
  public double strength=50,low=25,high=75;public int mode;public String shortcut="";
  Module(String n,String d,int c,boolean e){name=n;description=d;category=c;enabled=e;}
 }
 private final List<Module> modules=new ArrayList<Module>();private final List<ModuleTile> tiles=new ArrayList<ModuleTile>();
 private final ListBox categories=new ListBox("战斗","移动","视觉","世界","杂项");
 private final SearchField search=new SearchField();private final ComboSelect profile=new ComboSelect("默认演示","录制布局","全部关闭");
 private final Button save=new Button("保存快照");private final Label count=caption("");private final Panel grid=new Panel(),inspector=new Panel();
 private final ScrollPane modulesScroll=new ScrollPane();private final ModuleGrid content=new ModuleGrid();
 private final Label selectedName=title("HUD"),selectedNote=caption(""),strengthLabel=caption("参数强度  /  50"),rangeLabel=caption("区间  /  25 – 75");
 private final Switch enabled=new Switch("启用此模块");private final Slider strength=new Slider();private final RangeSlider range=new RangeSlider();
 private final ComboSelect mode=new ComboSelect("标准","平滑","自定义");private final KeyBindingField key=new KeyBindingField();private final CheckBox hold=new CheckBox("仅按住时启用");
 private final Button reset=new Button("重置当前参数"),restore=new Button("载入快照");
 private int category;private Module selected;private List<Snapshot> snapshot;
 private static final class Snapshot {final boolean enabled,hold;final double strength,low,high;final int mode;final String shortcut;Snapshot(Module m){enabled=m.enabled;hold=m.hold;strength=m.strength;low=m.low;high=m.high;mode=m.mode;shortcut=m.shortcut;}void apply(Module m){m.enabled=enabled;m.hold=hold;m.strength=strength;m.low=low;m.high=high;m.mode=mode;m.shortcut=shortcut;}}
 public ClientScene(){super("POLARIS / ClickGUI","外挂风格客户端面板 / 仅演示配置界面，不接入游戏或执行模块");id("scene.client");
  modules.add(new Module("KillAura","目标配置界面 · 无游戏逻辑",0,false));modules.add(new Module("Velocity","受击参数界面 · 无游戏逻辑",0,false));modules.add(new Module("AutoClicker","点击参数界面 · 不执行点击",0,false));
  modules.add(new Module("Sprint","疾跑选项界面",1,true));modules.add(new Module("Speed","移动选项界面",1,false));modules.add(new Module("Flight","飞行选项界面",1,false));
  modules.add(new Module("HUD","屏幕信息组件",2,true));modules.add(new Module("ESP","轮廓显示选项",2,false));modules.add(new Module("Fullbright","亮度选项界面",2,false));
  modules.add(new Module("Scaffold","方块放置选项",3,false));modules.add(new Module("AutoTool","工具选项界面",3,false));modules.add(new Module("ChestStealer","容器选项界面",3,false));
  modules.add(new Module("Notifications","消息与状态提示",4,true));modules.add(new Module("Theme","外观参数界面",4,true));modules.add(new Module("IRC","聊天配置界面 · 不联网",4,false));
  mount(this,search,"client.search");search.placeholder("搜索模块…");search.onChange(v->filter());mount(this,profile,"client.profile");profile.onChange(v->applyProfile(profile.selectedIndex()));mount(this,save,"client.save");save.onClick(v->{snapshot=new ArrayList<Snapshot>();for(Module m:modules)snapshot.add(new Snapshot(m));restore.enabled(true);notice(this,"配置快照已保存","仅保存在本次展示窗口中。");});mount(this,count,"client.count");
  mount(this,categories,"client.categories");categories.glass(false).padding(0).rowHeight(45).rowGap(8);categories.onSelection(i->{category=Math.max(0,i);filter();});
  mount(this,grid,"client.modules");mount(grid,modulesScroll,"client.moduleScroll");modulesScroll.glass(false).padding(0).layout(Panel.Layout.COLUMN);modulesScroll.add(content);
  for(Module m:modules){ModuleTile t=new ModuleTile(m);tiles.add(t);content.add(t);}
  mount(this,inspector,"client.inspector");mount(inspector,selectedName,"client.selected");mount(inspector,selectedNote,null);mount(inspector,enabled,"client.enabled");
  enabled.onChange(v->{if(selected!=null){selected.enabled=enabled.selected();refresh();}});
  strength.range(0,100).continuous();mount(inspector,strengthLabel,null);mount(inspector,strength,"client.strength");strength.onChange(v->{selected.strength=strength.value();refreshLabels();});
  range.range(0,100);mount(inspector,rangeLabel,null);mount(inspector,range,"client.range");range.onChange(v->{selected.low=range.low();selected.high=range.high();refreshLabels();});
  mount(inspector,mode,"client.mode");mode.onChange(v->{if(selected!=null)selected.mode=mode.selectedIndex();});
  mount(inspector,key,"client.key");key.onChange(v->{if(selected!=null)selected.shortcut=key.value();});
  mount(inspector,hold,"client.hold");hold.onChange(v->selected.hold=hold.selected());
  mount(inspector,reset,"client.reset");reset.onClick(v->{selected.strength=50;selected.low=25;selected.high=75;selected.mode=0;selected.shortcut="";selected.hold=false;selectModule(selected.name);});
  mount(inspector,restore,"client.restore");restore.enabled(false);restore.onClick(v->{if(snapshot!=null){for(int i=0;i<modules.size();i++)snapshot.get(i).apply(modules.get(i));selectModule(selected.name);refresh();}});
  categories.select(0);selectModule("KillAura");refresh();
 }
 public List<Module> modules(){return Collections.unmodifiableList(modules);}
 public Module selectedModule(){return selected;}
 public int enabledCount(){int n=0;for(Module m:modules)if(m.enabled)n++;return n;}
 public void selectModule(String name){for(Module m:modules)if(m.name.equals(name)){selected=m;selectedName.text(m.name);selectedNote.text(m.description);enabled.selected(m.enabled);strength.value(m.strength);range.values(m.low,m.high);mode.select(m.mode);key.value(m.shortcut);hold.selected(m.hold);refreshLabels();return;}throw new IllegalArgumentException(name);}
 private void refreshLabels(){strengthLabel.text("参数强度  /  "+Math.round(selected.strength));rangeLabel.text("区间  /  "+Math.round(selected.low)+" – "+Math.round(selected.high));}
 private void refresh(){for(ModuleTile tile:tiles)tile.toggle.selected(tile.model.enabled);count.text(enabledCount()+" / "+modules.size()+" 已启用 · 界面模拟");if(selected!=null)enabled.selected(selected.enabled);}
 private void filter(){String query=search.value().trim().toLowerCase(Locale.ROOT);for(ModuleTile t:tiles)t.visible((query.isEmpty()?t.model.category==category:true)&&(t.model.name.toLowerCase(Locale.ROOT).contains(query)||t.model.description.contains(query)));}
 private void applyProfile(int index){for(Module m:modules)m.enabled=index==0?(m.name.equals("HUD")||m.name.equals("Sprint")||m.name.equals("Theme")||m.name.equals("Notifications")):index==1?(m.category==2||m.name.equals("Notifications")):false;refresh();}
 @Override public float preferredHeight(float width){return width<900?1060:630;}
 @Override protected void layoutChildren(){header();boolean stacked=w<900;float inspectorWidth=stacked?w:270,side=132,main=stacked?w-side-GAP:w-side-inspectorWidth-2*GAP;
  place(search,0,76,Math.max(120,w-346),36);place(profile,w-334,76,186,36);place(save,w-136,76,136,36);
  place(categories,0,132,side,360);place(grid,side+GAP,132,main,414);place(modulesScroll,16,16,main-32,382);content.bounds(0,0,modulesScroll.contentWidth(),content.height());
  place(inspector,stacked?0:w-inspectorWidth,stacked?562:132,inspectorWidth,414);float iw=inspectorWidth;
  place(selectedName,16,16,iw-32,28);place(selectedNote,16,49,iw-32,22);place(enabled,16,82,iw-32,32);
  place(strengthLabel,16,128,iw-32,20);place(strength,16,153,iw-32,28);place(rangeLabel,16,193,iw-32,20);place(range,16,217,iw-32,28);
  place(mode,16,257,iw-32,32);place(key,16,301,iw-32,32);place(hold,16,345,iw-32,27);
  // Buttons sit below the inspector to preserve a consistent 16 px inset.
  inspector.bounds(inspector.x(),inspector.y(),iw,458);place(reset,16,399,(iw-44)/2,36);place(restore,28+(iw-44)/2,399,(iw-44)/2,36);
  float bottom=Math.max(grid.y()+grid.height(),inspector.y()+inspector.height());place(count,0,bottom+12,w,22);h=bottom+40;
 }
 private final class ModuleGrid extends Panel {
  ModuleGrid(){glass(false);padding(0);clipChildren(false);}
  @Override protected void layoutChildren(){int columns=w>=420?2:1,n=0;float each=(w-(columns-1)*GAP)/columns;for(ModuleTile t:tiles)if(t.visible()){place(t,(n%columns)*(each+GAP),(n/columns)*112,each,100);n++;}h=Math.max(1,((n+columns-1)/columns)*112);}
 }
 private final class ModuleTile extends Panel {
  final Module model;final Switch toggle;final Label note;final Button settings=new Button("参数");
  ModuleTile(Module m){model=m;toggle=new Switch(m.name);toggle.selected(m.enabled);note=caption(m.description);mount(this,toggle,"client.toggle."+m.name);mount(this,note,null);mount(this,settings,"client.inspect."+m.name);
   toggle.onChange(v->{m.enabled=toggle.selected();refresh();});settings.onClick(v->selectModule(m.name));}
  @Override protected void layoutChildren(){place(toggle,12,10,w-24,30);place(note,12,47,w-24,20);place(settings,w-74,71,62,24);}
 }
}
