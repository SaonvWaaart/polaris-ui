import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
import polaris.sdk.ui.samples.*;
import polaris.sdk.ui.demo.Gallery;
import java.awt.event.KeyEvent;
import java.util.*;

/** Deterministic input/layout and session-model tests for actual composed scenes. */
public final class SceneExamplesTest {
 static int checks;static double clock;
 static class NullPainter implements Painter {
  public void clip(Rect r){}public void glass(float x,float y,float w,float h,float r,Theme t,float b){}public void fill(float x,float y,float w,float h,float r,int c){}public void stroke(float x,float y,float w,float h,float r,float s,int c){}public void line(float x,float y,float x2,float y2,float s,int c){}public void ring(float x,float y,float s,float t,float p,float a,int c){}public void colorPlane(float x,float y,float w,float h,float hue){}public void text(String t,float x,float y,float s,int c){}public float textWidth(String t,float s){return t.codePointCount(0,t.length())*s*.62f;}public void backdrop(){}
 }
 static void ok(boolean value,String message){if(!value)throw new AssertionError(message);System.out.println("PASS SCENES "+(++checks)+": "+message);}
 static void draw(Ui ui){clock+=.1;ui.render(new NullPainter(),ui.width(),ui.height(),clock);}
 static Widget get(Ui ui,String id){Widget w=ui.find(id);if(w==null)throw new AssertionError("Missing "+id);return w;}
 static void activate(Ui ui,String id){get(ui,id).activate();for(int i=0;i<3;i++)draw(ui);}
 static void change(Ui ui,String id,String value){TextField t=(TextField)get(ui,id);t.value(value);t.changed();draw(ui);}
 static void click(Ui ui,Widget w,float fx,float fy){UiEvent d=new UiEvent(UiEvent.Type.DOWN).at(w.absoluteX()+w.width()*fx,w.absoluteY()+w.height()*fy);d.button=1;ui.input(d);UiEvent u=new UiEvent(UiEvent.Type.UP).at(d.x,d.y);u.button=1;ui.input(u);draw(ui);}
 public static void main(String[] args){
  FoodScene.Cart prices=new FoodScene.Cart();ok(prices.total()==0,"empty cart has no delivery fee");prices.quantity(0,2);ok(prices.subtotal()==4800&&prices.fee()==300,"cart uses exact integer cents");prices.coupon(true);ok(prices.total()==4700,"coupon eligibility and delivery total");prices.fulfillment(1);ok(prices.total()==4400,"pickup removes delivery charge");prices.quantity(0,100);ok(prices.quantity(0)==20,"quantity upper bound");prices.quantity(0,-1);ok(prices.total()==0,"non-negative quantity and empty fee reset");
  Ui ui=new Ui();ui.resize(1360,870);Gallery gallery=new Gallery(ui,9);for(int i=0;i<8;i++)draw(ui);
  SceneExamples scenes=gallery.sceneExamples();ok(Gallery.PAGES.length==10&&Gallery.PAGES[9].equals("场景示例"),"separate top-level examples category");ok(scenes!=null&&scenes.selectedIndex()==0,"examples opens on food");
  for(int i=0;i<6;i++)ok(SceneExamples.indexOf(SceneExamples.IDS[i])==i,"named launch argument "+SceneExamples.IDS[i]);
  boolean invalid=false;try{SceneExamples.indexOf("unknown");}catch(IllegalArgumentException e){invalid=true;}ok(invalid,"invalid scene name is rejected");
  FoodScene food=(FoodScene)scenes.scene(0);activate(ui,"food.add.0");ok(food.cart().quantity(0)==1,"add button changes cart model");activate(ui,"food.add.1");ok(food.cart().total()==5900,"two products update summary");
  click(ui,get(ui,"food.coupon"),.2f,.5f);ok(food.cart().total()==5500,"checkbox applies demo coupon");
  ((ButtonGroup)get(ui,"food.fulfillment")).select(1);draw(ui);ok(food.cart().total()==5200,"fulfillment control updates fee");
  change(ui,"food.search","柠檬");ok(food.visibleProducts()==1,"menu search filters product controls");change(ui,"food.search","");
  ((ButtonGroup)get(ui,"food.categories")).select(3);draw(ui);ok(food.visibleProducts()==2,"menu category filter");((ButtonGroup)get(ui,"food.categories")).select(0);
  activate(ui,"food.checkout");ok(ui.topOverlay()!=null&&ui.topOverlay().id().equals("food.confirm"),"checkout opens real modal");activate(ui,"food.cancel");ok(food.cart().count()==2&&food.orderCount()==0,"cancel preserves cart and creates no order");
  activate(ui,"food.checkout");activate(ui,"food.commit");ok(food.orderCount()==1&&food.cart().count()==0,"confirmation commits and clears cart");ok(food.lastOrder().contains("¥52.00"),"receipt preserves integer-cent total");ok(!get(ui,"food.checkout").enabled(),"empty cart cannot submit");
  gallery.openScene(1);for(int i=0;i<4;i++)draw(ui);ChatScene chat=(ChatScene)scenes.scene(1);ok(!get(ui,"chat.send").enabled(),"empty chat message is disabled");
  change(ui,"chat.composer","   ");ok(!get(ui,"chat.send").enabled(),"whitespace message is disabled");
  int before=chat.messages(0).size();change(ui,"chat.composer","你好，这是一条测试消息。");activate(ui,"chat.send");ok(chat.messages(0).size()==before+1,"send button appends only one outgoing message");ok(((TextField)get(ui,"chat.composer")).value().isEmpty(),"composer clears after send");for(int i=0;i<10;i++)draw(ui);ok(chat.messages(0).size()==before+2&&!chat.messages(0).get(before+1).own,"explicit local reply arrives after delay");
  change(ui,"chat.composer","草稿 A");chat.selectContact(1);draw(ui);ok(!((TextField)get(ui,"chat.composer")).value().equals("草稿 A"),"drafts isolated per contact");change(ui,"chat.composer","草稿 B");chat.selectContact(0);draw(ui);ok(((TextField)get(ui,"chat.composer")).value().equals("草稿 A"),"returning to contact restores draft");
  change(ui,"chat.search","产品");ok(((ListBox)get(ui,"chat.list")).items().size()==1,"contact search");change(ui,"chat.search","");
  ((CheckBox)get(ui,"chat.autoReply")).selected(false);get(ui,"chat.autoReply").changed();before=chat.messages(0).size();change(ui,"chat.composer","不需要回复");chat.send();for(int i=0;i<20;i++)draw(ui);ok(chat.messages(0).size()==before+1,"automatic reply can be disabled");
  gallery.openScene(2);for(int i=0;i<4;i++)draw(ui);ClientScene client=(ClientScene)scenes.scene(2);int enabled=client.enabledCount();activate(ui,"client.toggle.KillAura");ok(client.enabledCount()==enabled+1,"module toggle updates local enabled count");
  activate(ui,"client.inspect.Velocity");ok(client.selectedModule().name.equals("Velocity"),"module inspector selection");
  Slider strength=(Slider)get(ui,"client.strength");strength.value(72.5);strength.changed();ok(client.selectedModule().strength==72.5,"module strength stored per module");
  RangeSlider range=(RangeSlider)get(ui,"client.range");range.values(12.5,62.5);range.changed();ok(client.selectedModule().low==12.5&&client.selectedModule().high==62.5,"range endpoints update module model");
  ui.focus(get(ui,"client.key"));ui.input(UiEvent.key(KeyEvent.VK_F6,0));ok(client.selectedModule().shortcut.contains("F6"),"keybinding widget updates selected module");activate(ui,"client.save");strength.value(3);strength.changed();activate(ui,"client.restore");ok(client.selectedModule().strength==72.5,"snapshot restores parameter state");
  change(ui,"client.search","HUD");ok(get(ui,"client.toggle.HUD").parent().visible(),"module search crosses categories");change(ui,"client.search","");
  ((ComboSelect)get(ui,"client.profile")).select(2);ok(client.enabledCount()==0,"all-off profile updates module tiles");
  gallery.openScene(3);for(int i=0;i<4;i++)draw(ui);MusicScene music=(MusicScene)scenes.scene(3);activate(ui,"music.play");ok(music.playing(),"play control starts simulated progress");double first=music.position();for(int i=0;i<7;i++)draw(ui);ok(music.position()>first,"progress clock advances");activate(ui,"music.play");first=music.position();for(int i=0;i<5;i++)draw(ui);ok(music.position()==first,"pause freezes clock");
  ((Slider)get(ui,"music.progress")).value(125);get(ui,"music.progress").changed();ok(Math.abs(music.position()-125)<.001,"seeking sets position");activate(ui,"music.next");ok(music.trackIndex()==1&&music.position()==0,"next track resets progress");activate(ui,"music.like");ok(music.liked(1),"favorite state stored per track");change(ui,"music.search","night");ok(((ListBox)get(ui,"music.tracks")).items().size()==1,"playlist search");
  gallery.openScene(4);for(int i=0;i<4;i++)draw(ui);SettingsScene settings=(SettingsScene)scenes.scene(4);change(ui,"settings.nickname","Mia");activate(ui,"settings.apply");ok(settings.applyCount()==1&&settings.savedName().equals("Mia"),"settings apply stores name");change(ui,"settings.nickname","changed");activate(ui,"settings.undo");ok(((TextField)get(ui,"settings.nickname")).value().equals("Mia"),"undo restores saved input");
  float shine=ui.theme().shine,dispersion=ui.theme().dispersion,sigma=ui.theme().sigma;((ButtonGroup)get(ui,"settings.appearance")).select(1);ok(!ui.theme().dark,"settings appearance changes actual theme");ok(ui.theme().shine==shine&&ui.theme().dispersion==dispersion&&ui.theme().sigma==sigma,"appearance preserves glass optics");
  ((ColorPicker)get(ui,"settings.accent")).color(0xffaabbcc);get(ui,"settings.accent").changed();ok(ui.theme().accent==0xffaabbcc,"color picker changes theme accent");change(ui,"settings.nickname","");activate(ui,"settings.apply");ok(settings.applyCount()==1,"empty name does not apply");
  gallery.openScene(5);for(int i=0;i<5;i++)draw(ui);FilesScene files=(FilesScene)scenes.scene(5);ok(files.currentFolder()==0&&files.shownCount()==6,"virtual explorer initial entries");files.navigate(1);draw(ui);ok(files.shownCount()==1,"folder navigation uses virtual children");activate(ui,"files.up");ok(files.currentFolder()==0,"up button navigates to parent");
  change(ui,"files.search","开始");ok(files.shownCount()==1,"file search filters current folder");change(ui,"files.search","");activate(ui,"files.create");ok(ui.topOverlay()!=null&&ui.topOverlay().id().equals("files.nameDialog"),"new folder opens name modal");change(ui,"files.nameInput","演示目录");activate(ui,"files.nameCommit");ok(files.shownCount()==7,"new folder stored in memory");
  activate(ui,"files.create");change(ui,"files.nameInput","演示目录");activate(ui,"files.nameCommit");ok(ui.overlayCount()==1&&files.shownCount()==7,"duplicate folder names are rejected");ui.close(ui.topOverlay());
  ((ButtonGroup)get(ui,"files.views")).select(1);draw(ui);ok(get(ui,"files.grid").visible()&&!get(ui,"files.table").visible(),"table/grid mode switch");
  int id=-1;for(int i=0;i<((GridView)get(ui,"files.grid")).items().size();i++)if(((GridView)get(ui,"files.grid")).items().get(i).equals("演示目录"))id=i;
  ((GridView)get(ui,"files.grid")).select(id);activate(ui,"files.rename");change(ui,"files.nameInput","已重命名");activate(ui,"files.nameCommit");boolean renamed=false;for(FilesScene.Entry e:files.entries())if(e.name.equals("已重命名"))renamed=true;ok(renamed,"rename updates virtual model");
  // State must not disappear when switching scenarios, or when visiting an old showcase page.
  gallery.openScene(0);draw(ui);ok(((FoodScene)scenes.selectedScene()).orderCount()==1,"scene switch preserves order session");gallery.page(0);draw(ui);gallery.openScene(1);draw(ui);ok(((ChatScene)scenes.selectedScene()).messages(0).size()>3,"top-level navigation preserves conversation state");
  // Narrow scenes stack rather than causing negative bounds or horizontal overflow.
  for(float width:new float[]{1040,790,660,560})for(int i=0;i<6;i++){
   SceneExamples separate=new SceneExamples();Ui test=new Ui();test.resize(width+32,1500);test.root().add(separate);separate.bounds(16,16,width,1400);separate.select(i);for(int j=0;j<8;j++)draw(test);
   Widget app=separate.selectedScene();for(Widget c:app.children())if(c.visible())ok(c.x()>=-.01&&c.x()+c.width()<=width+.1,"top-level scene horizontal bounds "+SceneExamples.IDS[i]+" at "+(int)width+" / "+c.getClass().getSimpleName());
  }
  System.out.println("TOTAL "+checks+" SCENE EXAMPLE CHECKS PASSED");
 }
}
