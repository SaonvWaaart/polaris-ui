import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;

/** Isolate the two optical effects without changing blur or the monochrome UI palette. */
public final class OpticsComparison {
 public static void main(String[] args)throws Exception{
  DesktopWindow.Options options=new DesktopWindow.Options();options.title="LiquidGlass — 高光 / 色散对照";
  options.width=1360;options.height=850;options.grid=true;options.animate=false;
  for(String a:args){if(a.startsWith("--frames="))options.frames=Integer.parseInt(a.substring(9));else if(a.startsWith("--screenshot="))options.screenshot=a.substring(13);else if(a.equals("--light"))options.light=true;else throw new IllegalArgumentException("Unknown argument "+a);}
  if(options.screenshot!=null&&options.frames==0)options.frames=16;
  DesktopWindow.run(options,OpticsComparison::create);
 }
 public static void create(Ui ui){
  Label title=new Label("同样的背景模糊，不同的边缘光学").size(25).weight(600);title.bounds(32,24,980,40);ui.root().add(title);
  Label subtitle=new Label("四块玻璃共享当前模糊 / 折射参数。边缘色散只来自背景色差，不是额外的彩色描边。").size(12);subtitle.bounds(32,72,1260,30);ui.root().add(subtitle);
  String[] names={"高光关闭 · 色散关闭","只有边缘高光","只有 RGB 色散","高光 + 色散"};
  for(int i=0;i<4;i++){Tile tile=new Tile(names[i],(i&1)!=0,(i&2)!=0);tile.bounds(32+(i%2)*294,130+(i/2)*250,282,236);ui.root().add(tile);}
  GlassSettingsPanel settings=new GlassSettingsPanel();settings.bounds(644,126,684,settings.preferredHeight(684));ui.root().add(settings);
  Label explanation=new Label("边缘高光 = 0 时完全关闭反光；RGB 色散 = 0 时关闭通道分离。\n设为 sigma 32 / 混合 1，也不会把色散一起抹掉；中心的明暗细节仍然模糊。\n此示例用高对比条纹便于观察，默认控件配色仍然是黑白灰。").size(12);
  explanation.bounds(32,671,1280,82);ui.root().add(explanation);
 }
 private static final class Tile extends Widget {
  private final String title;private final boolean reflection,chromatic;
  Tile(String title,boolean reflection,boolean chromatic){this.title=title;this.reflection=reflection;this.chromatic=chromatic;}
  @Override protected void paint(Painter p){
   p.textWeight(title,ax,ay,14,theme().text,500);
   // The stripes are background scene content, not extra overlays on the glass surface.
   float gy=ay+40;int colorA=theme().dark?0xff424242:0xff858585,colorB=theme().dark?0xffc7c7c7:0xfff8f8f8;
   p.fill(ax,gy,w,182,0,colorA);
   for(int row=0;row<10;row++)for(int col=0;col<16;col++)if((row+col)%2==0)p.fill(ax+col*18,gy+row*18,Math.min(18,w-col*18),18,0,colorB);
   p.backdrop();Theme surface=theme().copy();
   if(!reflection)surface.shine(0);if(!chromatic)surface.dispersion(0);
   p.glass(ax+12,gy+12,w-24,158,18,surface,surface.blur);
   p.textWeight("LiquidGlass",ax+38,gy+63,23,theme().text,500);
   p.text("文字与图标最后绘制",ax+38,gy+103,12,theme().muted);
  }
 }
}
