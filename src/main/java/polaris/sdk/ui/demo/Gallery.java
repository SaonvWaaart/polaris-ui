package polaris.sdk.ui.demo;
import polaris.sdk.ui.*;
import polaris.sdk.ui.samples.SceneExamples;
import polaris.sdk.ui.controls.*;
import java.time.*;
import java.util.*;
import java.util.function.Consumer;

/** Interactive catalogue. Every client-area surface/text/control is submitted to the OpenGL painter. */
public final class Gallery {
 public static final String[] PAGES={"概览","基础控件","文本输入","数值反馈","容器导航","数据视图","菜单弹窗","选择器","绘制与配色","场景示例"};
 private final Ui ui;private final Sidebar navigation=new Sidebar(PAGES);private final ScrollPane viewport=new ScrollPane();private Panel content;private SceneExamples sceneExamples;
 private final Label heading=new Label(),description=new Label();private final StatusBar status=new StatusBar("准备就绪");private final Button commands=new Button("命令面板  Ctrl K");private final IconButton themeButton=new IconButton("◐");private int category,events;private float rememberedSigma=18;
 private final CommandPalette palette=new CommandPalette();
 private final Button materialButton=new Button("LiquidGlass 设置");
 private final GlassSettingsDialog materialDialog=new GlassSettingsDialog();
 private static final class Section extends Panel {
  final String title,subtitle;final int span;private final Map<Widget,Integer> full=new IdentityHashMap<Widget,Integer>();
  Section(String t,String s,int height,int span){title=t;subtitle=s;this.span=span;h=height;w=490;}
  <T extends Widget>T at(T widget,float x,float y,float w,float h){widget.bounds(x,y,w,h);add(widget);return widget;}
  <T extends Widget>T full(T widget,float y,float h){at(widget,Spacing.INSET,y,w-2*Spacing.INSET,h);full.put(widget,(int)Spacing.INSET);return widget;}
  @Override protected void layoutChildren(){for(Map.Entry<Widget,Integer> e:full.entrySet()){Widget c=e.getKey();c.bounds(e.getValue(),c.y(),Math.max(0,w-e.getValue()*2),c.height());}}
  @Override protected void paint(Painter p){super.paint(p);p.textWeight(title,ax+Spacing.INSET,ay+Spacing.INSET,16,theme().text,600);p.text(subtitle,ax+Spacing.INSET,ay+44,11.5f,theme().muted);}
 }
 private static final class Page extends Panel {
  Page(){glass=false;padding=0;}
  @Override protected void layoutChildren(){float y=0,rowHeight=0;int col=0;boolean one=w<860;for(Widget node:children){Section section=(Section)node;if(one||section.span==2){if(col>0){y+=rowHeight+Spacing.GAP;col=0;rowHeight=0;}section.bounds(0,y,w,section.height());y+=section.height()+Spacing.GAP;}else{float each=(w-Spacing.GAP)/2;section.bounds(col*(each+Spacing.GAP),y,each,section.height());rowHeight=Math.max(rowHeight,section.height());col++;if(col==2){y+=rowHeight+Spacing.GAP;col=0;rowHeight=0;}}}h=0;for(Widget node:children)if(node.visible())h=Math.max(h,node.y()+node.height());}
 }
 public Gallery(Ui ui,int initial){this.ui=ui;navigation.id("navigation");navigation.onSelection(i->{if(i>=0)page(i);});viewport.glass(false).layout(Panel.Layout.COLUMN).padding(Spacing.INSET).gap(0);viewport.id("pageViewport");
  Label brand=new Label("LiquidGlass").size(24).weight(600);brand.bounds(24,22,195,30);ui.root().add(brand);Label edition=new Label("BEZIER GLASS  /  2.4.5").size(9).color(ui.theme().muted);edition.bounds(25,58,205,20);ui.root().add(edition);
  heading.size(25).weight(600);description.size(11);ui.root().add(heading);ui.root().add(description);ui.root().add(commands);ui.root().add(themeButton);ui.root().add(materialButton);ui.root().add(navigation);ui.root().add(viewport);ui.root().add(status);
  commands.id("openCommandPalette");commands.onClick(w->palette.open(ui));themeButton.id("themeToggle");themeButton.tooltip("切换浅色 / 深色外观");themeButton.onClick(w->{toggleAppearance();log("外观已切换；材质参数已保留");});
  materialButton.id("openMaterialSettings");materialButton.tooltip("调整模糊、折射、高光、色散、tint 和网格背景");materialButton.onClick(w->openMaterialSettings());
  for(int i=0;i<PAGES.length;i++){final int page=i;palette.command("前往 · "+PAGES[i],()->navigation.select(page));}palette.command("LiquidGlass 设置 · 模糊 / 折射 / tint",this::openMaterialSettings);palette.command("显示 / 隐藏背景网格",()->ui.background().grid(!ui.background().grid()));palette.command("暂停 / 继续背景动画",()->ui.background().animated(!ui.background().animated()));palette.command("切换外观",themeButton::activate);palette.command("显示欢迎通知",()->ui.notify("LiquidGlass UI","68 种控件 · 解析 SDF · OpenGL"));
  for(int i=0;i<SceneExamples.IDS.length;i++){final int scene=i;palette.command("场景示例 · "+SceneExamples.TITLES[i],()->openScene(scene));}
  ui.commandAction=()->palette.open(ui);ui.onResize=this::layout;navigation.select(Math.max(0,Math.min(PAGES.length-1,initial)));layout();
 }
 /** Open the same live material controller from any gallery page. */
 public void openMaterialSettings(){materialDialog.open(ui);}
 /** Open one of the reusable scene examples by index. */
 public void openScene(int scene){if(category!=9)navigation.select(9);sceneExamples.select(scene);viewport.scroll(0);}
 public SceneExamples sceneExamples(){return sceneExamples;}
 private void toggleAppearance(){
  Theme t=ui.theme().copy(),palette=t.dark?Theme.light():Theme.dark();t.dark=palette.dark;
  t.text=palette.text;t.muted=palette.muted;t.accent=palette.accent;t.accentText=palette.accentText;
  t.surface=palette.surface;t.field=palette.field;t.hover=palette.hover;t.border=palette.border;
  t.selected=palette.selected;t.danger=palette.danger;t.success=palette.success;t.shade=palette.shade;
  t.background=palette.background;t.backgroundAccent=palette.backgroundAccent;t.highlight=palette.highlight;t.shadow=palette.shadow;
  t.disabledText=palette.disabledText;t.warning=palette.warning;ui.theme(t);
 }
 public void page(int index){category=index;heading.text(PAGES[index]);description.text("交互式控件展示  /  GPU 曲线 · 全局抗锯齿 · Java 8 / 21");viewport.clear();if(index==9){if(sceneExamples==null){sceneExamples=new SceneExamples();sceneExamples.onChange(v->viewport.scroll(0));}content=sceneExamples;}else content=new Page();viewport.add(content);content.appear();viewport.scroll(0);switch(index){case 0:overview();break;case 1:basic();break;case 2:inputs();break;case 3:feedback();break;case 4:containers();break;case 5:data();break;case 6:menus();break;case 7:pickers();break;case 8:quality();break;case 9:description.text("外卖 · 聊天 · 外挂面板 · 音乐 · 设置 · 文件 / 本地交互示例");break;default:break;}layout();log("打开 "+PAGES[index]);}
 private void layout(){float width=ui.width(),height=ui.height();navigation.bounds(16,109,206,Math.max(300,height-165));heading.bounds(258,23,Math.max(120,width-694),37);description.bounds(260,65,width-530,25);materialButton.bounds(width-418,30,161,36);commands.bounds(width-245,30,168,36);themeButton.bounds(width-62,30,37,36);viewport.bounds(250,111,width-271,height-156);if(content!=null)content.bounds(Spacing.INSET,Spacing.INSET,viewport.contentWidth(),content.height());status.bounds(0,height-30,width,30);status.right("68 控件  ·  SDF / OpenGL 3.3+  ·  Java 8 / 21");}
 private Section section(String title,String subtitle,int height){return section(title,subtitle,height,1);}private Section section(String title,String subtitle,int height,int span){Section s=new Section(title,subtitle,height,span);content.add(s);return s;}
 private void log(String text){status.text("["+(++events)+"] "+text);}
 private void watch(Widget w,String name){w.onChange(v->log(name+" 已变更"));}
 private void overview(){
  Section hero=section("让光线成为界面的一部分。","保留式 Java 控件树，背景折射与模糊在 OpenGL 中完成。",200,2);
  Label big=hero.at(new Label("68").size(49),24,82,120,65);hero.at(new Label("种控件 / 统一事件模型").size(12),25,155,240,24);
  hero.at(new Label("SDF").size(34),225,94,150,45);hero.at(new Label("三次贝塞尔 · GPU 高光").size(12),228,155,240,24);
  hero.at(new Label("8 / 21").size(34),492,94,190,45);hero.at(new Label("离线运行 · Windows / Linux x64").size(12),494,155,370,24);
  Section control=section("材质控制台","这些是实际控件，不是截图。",298);
  Switch blur=control.full(new Switch("背景模糊"){@Override protected void paint(Painter p){selected=ui.theme().sigma>0;super.paint(p);}},78,34);blur.id("overviewBlur");blur.selected(ui.theme().sigma>0);blur.onChange(w->{if(blur.selected())ui.theme().sigma=rememberedSigma;else{if(ui.theme().sigma>0)rememberedSigma=ui.theme().sigma;ui.theme().sigma=0;}log("背景模糊 "+blur.selected());});
  Slider refraction=control.full(new Slider(){@Override protected void paint(Painter p){if(!pressed)value(ui.theme().refraction);super.paint(p);}},145,31);refraction.range(0,30).value(ui.theme().refraction);refraction.id("overviewRefraction");refraction.onChange(w->ui.theme().refraction=(float)refraction.value());control.at(new Label("折射强度").size(12),20,122,210,22);
  TextField field=control.full(new TextField("Hello, LiquidGlass"),205,38);field.id("overviewInput");field.onChange(w->log("文本："+field.value()));control.at(new Label("鼠标移动可改变玻璃边缘的受光方向").size(11),20,261,440,23);
  Section actions=section("轻触、选择与反馈","键盘 Tab 可移动焦点，Ctrl K 打开命令面板。",298);
  Button button=actions.at(new Button("发送通知").primary(true),20,82,164,38);button.id("overviewNotify");button.onClick(w->ui.notify("操作成功","玻璃、文本和事件已连接。"));
  IconButton icon=actions.at(new IconButton("↗"),197,82,40,38);icon.tooltip("打开控件目录");icon.onClick(w->navigation.select(1));
  RadioGroup radio=actions.full(new RadioGroup("通透","柔和","染色"),142,36);radio.select(1);radio.onChange(w->{ui.theme().blur=radio.selectedIndex()==0?.18f:radio.selectedIndex()==1?.98f:1;log("材质预设已更新");});
  ProgressBar progress=actions.at(new ProgressBar().value(.68),20,221,282,10);RingProgress ring=actions.at(new RingProgress(),350,198,68,68);ring.value(.68);actions.at(new Label("核心组件与展示程序集成完成").size(11),20,248,320,24);
  Section note=section("开始探索","左侧切换分类，所有面板均支持裁剪和滚动。",139,2);note.full(new Callout("关于这份库","图形由 GPU 着色器绘制；字体使用系统字体缓存。平台验证范围详见 TEST-REPORT。"),66,55);
 }

 private void quality(){
  Section rendering=section("全局抗锯齿与文字","只处理 UI 边缘，不给整幅画面加模糊。",340);
  rendering.at(new Label("几何 / 文字抗锯齿").size(12),16,76,350,24);
  ButtonGroup aa=rendering.full(new ButtonGroup("关闭","解析 AA","4 子样本"),106,36);aa.id("qualityAA");aa.select(ui.theme().antialiasing.ordinal());
  aa.onChange(w->{ui.theme().antialiasing(Antialiasing.values()[aa.selectedIndex()]);log("抗锯齿 "+ui.theme().antialiasing);});
  rendering.at(new Label("字体路径").size(12),16,156,350,24);
  ButtonGroup mode=rendering.full(new ButtonGroup("自动","像素覆盖","SDF"),186,36);mode.id("qualityText");mode.select(ui.theme().textMode.ordinal());
  mode.onChange(w->{ui.theme().textMode(TextMode.values()[mode.selectedIndex()]);log("文字路径 "+ui.theme().textMode);});
  Switch snap=rendering.full(new Switch("小字号静止时对齐物理像素"),234,34);snap.id("qualitySnap");snap.selected(ui.theme().textPixelSnap);snap.onChange(w->ui.theme().pixelSnap(snap.selected()));
  TextField sample=rendering.full(new TextField("清晰的中文输入 / sharp text 123"),282,38);sample.id("qualityInput");
  Section curves=section("四段三次贝塞尔圆角","每角一条三次曲线；圆形滑块仍然保持圆形。",340);
  Button asym=curves.at(new Button("12 · 28 · 6 · 20"),20,81,260,72);asym.id("qualityAsymmetric");asym.radius(12,28,6,20);asym.onClick(w->ui.notify("四角独立","TL 12 / TR 28 / BR 6 / BL 20"));
  curves.at(new Label("曲率形状 / smoothing").size(12),20,179,330,25);
  Slider smooth=curves.full(new Slider().range(0,1).value(ui.theme().cornerSmoothing),211,34);smooth.id("qualityCurve");smooth.onChange(w->{float v=(float)smooth.value();ui.theme().cornerSmoothing(v);asym.corners(CornerRadii.of(12,28,6,20,v));});
  curves.at(new Label("四个角的半径与曲线控制柄均可独立设置。\n描边、玻璃轮廓与高光共用同一距离函数。").size(12),20,266,410,45);
  Section typography=section("文本尺寸与缩放","原生 DPI 覆盖 + 缩放用 SDF；不是 MSDF。",270);
  typography.full(new Label("12px 中文 English Aa 012345").size(12),80,25);
  typography.full(new Label("16px 中文 English Aa 012345").size(16),116,29);
  typography.full(new Label("24px 中文 / LiquidGlass").size(24).weight(500),159,37);
  typography.full(new Label("36px 轻盈的光").size(36).weight(600),205,47);
  Section palette=section("自定义配色","ARGB；更改材质色，不叠额外底板。",270);
  colorRow(palette,"强调色",80,ui.theme().accent,c->ui.theme().accent(c));
  colorRow(palette,"玻璃 tint",128,ui.theme().surface,c->ui.theme().surface(c));
  colorRow(palette,"边缘高光",176,ui.theme().highlight,c->ui.theme().highlight(c));
  colorRow(palette,"背景",224,ui.theme().background,c->ui.theme().background(c));
 }
 private void colorRow(Section panel,String label,float y,int color,java.util.function.IntConsumer changed){
  panel.at(new Label(label).size(12),20,y+10,120,25);
  ColorPicker picker=panel.at(new ColorPicker().color(color),143,y,Math.max(180,panel.width()-163),36);
  picker.id("palette"+label);picker.onChange(w->changed.accept(picker.color()));
 }
 private void basic(){
  Section buttons=section("按钮家族","Button / IconButton / ToggleButton / ButtonGroup",256);
  Button primary=buttons.at(new Button("主要操作").primary(true),18,79,155,38);primary.id("basicButton");primary.onClick(w->{log("按钮点击");ui.notify("Button","收到点击事件");});Button secondary=buttons.at(new Button("普通按钮"),184,79,150,38);secondary.onClick(w->log("普通按钮点击"));buttons.at(new IconButton("+"),346,79,38,38);
  ToggleButton toggle=buttons.at(new ToggleButton("切换状态"),18,134,170,36);toggle.id("basicToggle");watch(toggle,"切换按钮");Button disabled=buttons.at(new Button("禁用状态"),205,134,170,36);disabled.enabled(false);
  ButtonGroup group=buttons.full(new ButtonGroup("日","周","月"),194,35);group.select(1);watch(group,"按钮组");
  Section choices=section("选择控件","CheckBox / RadioButton / Switch / RadioGroup",256);
  CheckBox check=choices.at(new CheckBox("启用自动保存"),20,80,270,34);check.id("basicCheckbox");watch(check,"复选框");RadioButton single=choices.at(new RadioButton("单选按钮"),20,124,200,34);watch(single,"单选按钮");Switch sw=choices.at(new Switch("后台通知"),245,124,220,34);sw.id("basicSwitch");sw.selected(true);watch(sw,"开关");RadioGroup radios=choices.full(new RadioGroup("标准","高级","自定义"),190,36);radios.id("radioGroup");radios.select(0);watch(radios,"单选组");
  Section info=section("信息与装饰","Label / Avatar / Badge / Separator / ListItem",247);
  info.at(new Avatar("LG"),20,85,56,56);info.at(new Label("Polaris workspace").size(17),91,88,300,32);info.at(new Label("原生 OpenGL 界面组件").size(12),91,120,300,24);info.at(new Badge("8"),397,91,31,24);info.full(new Separator(),159,1);ListItem item=info.full(new ListItem("可选择的列表项"),185,36);watch(item,"列表项");
  Section card=section("卡片与悬停提示","Card / Tooltip",247);Card c=card.full(new Card("工作区卡片").subtitle("可在其中组合任意子控件"),77,125);Button more=new Button("查看详情");more.bounds(17,76,142,34);more.tooltip("这是延迟显示的 Tooltip，跟随当前指针。");more.onClick(w->new MessageBox("卡片","此按钮属于 Card 的子控件。",null).open(ui));c.add(more);card.at(new Tooltip("也可直接创建 Tooltip 控件"),20,211,300,28);
 }
 private void inputs(){
  Section fields=section("文本编辑","选择 / 剪贴板 / 撤销重做 / 键盘光标",330);
  TextField text=fields.full(new TextField("可编辑文本"),82,38);text.id("textEditor");text.tooltip("支持 Ctrl A / C / V / X / Z / Y");watch(text,"输入框");
  PasswordField pass=fields.full(new PasswordField("liquidglass"),137,38);pass.id("passwordEditor");watch(pass,"密码框");
  SearchField search=fields.full(new SearchField(),192,38);search.placeholder("搜索内容（右侧 × 清空）");watch(search,"搜索框");KeyBindingField hotkey=fields.full(new KeyBindingField(),247,38);hotkey.id("hotkeyEditor");watch(hotkey,"快捷键");
  Section multiline=section("多行文本框","换行、选择、滚动及 IME 提交文本",330);TextArea area=multiline.full(new TextArea("LiquidGlass UI\n\n文字最后绘制，保持清晰。\n支持选择、撤销、剪贴板与滚动。\n\n这里可以继续输入…"),80,220);area.id("textArea");watch(area,"多行文本");
  Section combos=section("选择与建议","只读下拉、可编辑组合框、搜索建议",282);
  ComboSelect select=combos.full(new ComboSelect("默认模式","高对比度","自定义"),80,38);select.id("comboSelect");watch(select,"下拉框");
  ComboBox combo=combos.full(new ComboBox("北京","上海","东京","杭州","深圳"),138,38);combo.id("editableCombo");watch(combo,"组合框");AutoComplete auto=combos.full(new AutoComplete("Button 按钮","Blur 背景模糊","Badge 徽章","Breadcrumb 面包屑","Card 卡片","CommandPalette 命令面板"),196,38);auto.placeholder("输入 b 或 card 显示建议");auto.id("autocomplete");watch(auto,"搜索建议");
  Section numbers=section("数字输入","横向加减 / 无底板 / 连续动效",282);NumberField number=numbers.full(new NumberField(128.5),80,38);number.range(0,9999).decimals(2);number.id("numberField");watch(number,"数字输入");Spinner spinner=numbers.full(new Spinner(8),142,38);spinner.range(0,100).step(1);spinner.id("numberSpinner");watch(spinner,"微调器");numbers.full(new Callout("数值提交","方向键调整；失去焦点后校验范围。"),204,60);
 }
 private void feedback(){
  Section values=section("滑块与范围","Slider / RangeSlider / ScrollBar",270);
  Slider slider=values.at(new Slider(),20,89,385,32);slider.id("valueSlider");watch(slider,"滑动条");RangeSlider range=values.at(new RangeSlider(),20,160,385,32);range.id("rangeSlider");range.values(20,78);watch(range,"范围滑块");values.at(new Label("拖动两端 / 整段；空格切换手柄").size(11),21,207,380,25);
  ScrollBar bar=values.at(new ScrollBar(),438,81,13,153);bar.range(0,100);watch(bar,"滚动条");
  Section progress=section("进度反馈","ProgressBar / RingProgress / SpinnerIndicator",270);ProgressBar track=progress.full(new ProgressBar().value(.62),95,12);progress.at(new Label("下载进度 62%").size(12),20,125,280,24);RingProgress circle=progress.at(new RingProgress(),22,164,70,70);circle.value(.62);progress.at(new SpinnerIndicator(),132,180,39,39);progress.at(new Label("加载指示器").size(12),192,189,230,30);
  Section feedback=section("提示与通知","Callout / Notification / MessageBox",257);feedback.full(new Callout("变更已保存","这是一条持久的面板内提示。"),77,65);Button notify=feedback.at(new Button("弹出通知"),20,170,173,38);notify.id("showNotification");notify.onClick(w->new Notification("操作完成","通知会自动消失，不抢占输入焦点。").show(ui));Button message=feedback.at(new Button("消息框"),212,170,173,38);message.onClick(w->new MessageBox("确认操作","这是带确认 / 取消的消息框。",ok->log("消息框结果 "+ok)).open(ui));
  Section drag=section("拖动条","整块面板可拖动，指针离开后仍连续跟随",257);Panel floating=drag.at(new Panel().draggable(true),65,99,298,122);floating.id("floatingPanel");DragBar handle=new DragBar("拖动这条玻璃把手");handle.bounds(Spacing.INSET,Spacing.INSET,266,32);handle.id("dragHandle");floating.add(handle);Label body=new Label("空白处和把手都能拖动整个面板。");body.bounds(Spacing.INSET,Spacing.INSET+32+Spacing.GAP,266,25);floating.add(body);
 }
 private void containers(){
  Section groups=section("分组与折叠","Panel / GroupBox / Accordion",323);
  GroupBox group=groups.full(new GroupBox("渲染配置"),75,98);CheckBox cb=new CheckBox("启用清晰前景");cb.selected(true);cb.bounds(Spacing.INSET,Spacing.INSET+Spacing.LABEL_HEIGHT+Spacing.GAP,310,35);group.add(cb);
  Accordion accordion=groups.full(new Accordion("展开 / 收起面板"),189,106);accordion.id("accordion");Label child=new Label("隐藏内容不参与命中或键盘导航。");child.bounds(Spacing.INSET,36+Spacing.GAP,390,28);accordion.add(child);
  Section splits=section("分割与滚动","SplitPane / ScrollPane",323);
  SplitPane split=splits.full(new SplitPane(),78,115);split.id("splitPane");Panel left=new Panel(),right=new Panel();Label a=new Label("左侧视图"),b=new Label("右侧视图");a.bounds(15,45,150,24);b.bounds(15,45,150,24);left.add(a);right.add(b);split.add(left);split.add(right);
  ScrollPane scroll=splits.full(new ScrollPane(),208,92);scroll.id("nestedScroll");for(int i=0;i<18;i++){Label row=new Label("滚动项目 "+(i+1));row.bounds(Spacing.INSET,Spacing.INSET+i*(25+Spacing.GAP),290,25);scroll.add(row);}
  Section tabSection=section("标签页","Tabs / TabPage",250);Tabs tabs=tabSection.full(new Tabs(),74,152);tabs.id("tabs");for(String name:new String[]{"概况","活动","设置"}){TabPage page=new TabPage(name);Label label=new Label(name+"页面的内容");label.bounds(Spacing.INSET,Spacing.INSET,330,25);page.add(label);tabs.page(page);}
  Section nav=section("导航组件","NavBar / Breadcrumb / Paginator",250);NavBar bar=nav.full(new NavBar("首页","项目","团队"),77,36);bar.select(0);watch(bar,"导航栏");Breadcrumb crumb=nav.full(new Breadcrumb("工作区","Polaris","组件库"),133,30);crumb.onNavigate(i->log("面包屑第 "+(i+1)+" 级"));Paginator pager=nav.full(new Paginator().pages(12),185,34);pager.id("paginator");watch(pager,"分页器");
 }
 private void data(){
  Section rows=section("列表与网格","ListBox / ListItem / GridView",300);ListBox list=rows.at(new ListBox("Renderer.java","Controls.java","Theme.java","README.md","shaders/","examples/","native/","tests/"),18,79,210,196);list.id("listBox");watch(list,"列表");GridView grid=rows.at(new GridView(),242,79,235,196);grid.items("图片","字体","图标","主题","着色器","项目");grid.columns(2);grid.id("gridView");watch(grid,"网格");
  Section trees=section("树状视图","TreeView / TreeNode · 展开、选择与键盘导航",300);TreeNode project=new TreeNode("LiquidGlassUI");project.node(new TreeNode("src").node(new TreeNode("controls")).node(new TreeNode("render")));project.node(new TreeNode("resources").node(new TreeNode("shaders")));project.node(new TreeNode("README.md"));TreeView tree=trees.full(new TreeView().root(project),77,198);tree.id("treeView");watch(tree,"树节点");
  Section tableSection=section("表格","Table / TableCell · 点击表头排序，双击单元格编辑",307);Table table=tableSection.full(new Table().columns("控件","类型","数量"),79,203);table.row("Button","交互","12").row("TextField","输入","8").row("Panel","容器","5").row("Table","数据","3").row("Slider","数值","6");table.id("dataTable");table.onEdit((r,c,v)->log("表格 ["+r+","+c+"] = "+v));
  Section props=section("属性表","按数据类型生成布尔、数值与文本编辑器",307);PropertyGrid properties=props.full(new PropertyGrid(),79,202);properties.property("项目名称","LiquidGlass").property("模糊强度",18.0).property("可见",true).property("版本","2.3 stepper-spacing").property("阴影",true);properties.id("propertyGrid");properties.onPropertyChange((name,value)->log("属性 "+name+" = "+value));
  Section cell=section("独立单元格","TableCell 同时可以作为独立编辑控件",141,2);TableCell value=cell.at(new TableCell("可直接编辑的表格单元格"),20,76,405,37);watch(value,"独立单元格");
 }
 private PopupMenu commonMenu(){return new PopupMenu(){@Override protected void paint(Painter p){if(entries.size()>3)entries.get(3).checked=Gallery.this.ui.background().grid();super.paint(p);}}.item("新建项目",()->log("新建项目")).item("保存配置",()->ui.notify("示例命令","已触发保存回调；演示不会写入文件。")).separator().checked("显示网格",ui.background().grid(),()->{ui.background().grid(!ui.background().grid());log("背景网格 "+ui.background().grid());}).disabled("撤销（不可用）").submenu("更多",new PopupMenu().item("关于 LiquidGlass",()->new MessageBox("关于","Java 8 / OpenGL / GPU SDF",null).open(ui)));}
 private void menus(){
  Section menu=section("菜单栏与工具栏","MenuBar / DropDownMenu / ToolBar / StatusBar",299);
  MenuBar menubar=menu.full(new MenuBar(),77,44);DropDownMenu file=new DropDownMenu("文件").menu(commonMenu());file.id("fileMenu");menubar.add(file);menubar.add(new DropDownMenu("编辑").item("复制示例",()->log("复制菜单命令")));menubar.add(new DropDownMenu("视图").item("切换外观",themeButton::activate));
  ToolBar toolbar=menu.full(new ToolBar(),142,47);for(String icon:new String[]{"+","↶","↷","⋯"}){IconButton b=new IconButton(icon);b.tooltip("工具 "+icon);b.onClick(w->log("工具栏 "+icon));toolbar.add(b);}menu.full(new StatusBar("Workspace ready").right("UTF-8"),226,29);
  Section popup=section("弹出与上下文菜单","PopupMenu / ContextMenu / RightClickMenu",299);
  Button open=popup.full(new Button("打开弹出菜单"),80,38);open.id("showPopup");PopupMenu ordinary=commonMenu();open.onClick(w->ui.popup(ordinary,w.absoluteX(),w.absoluteY()+w.height()+5));
  RightClickMenu right=new RightClickMenu();right.item("右键命令 A",()->log("RightClickMenu A")).item("右键命令 B",()->log("RightClickMenu B"));Button target=popup.full(new Button("在这里单击鼠标右键"),139,40);target.id("rightClickTarget");target.context(right);
  ContextMenu context=new ContextMenu();context.item("打开上下文命令",()->log("ContextMenu"));Button secondary=popup.full(new Button("另一个上下文目标"),202,39);secondary.context(context);
  Section windows=section("窗口与反馈","Dialog / Modal / MessageBox / Notification",300);
  Button dialog=windows.full(new Button("非模态对话框"),78,38);dialog.id("showDialog");dialog.onClick(w->{Dialog d=new Dialog("非模态对话框");Label label=new Label("可以拖动标题栏；底层界面仍然可交互。");label.bounds(22,81,415,55);d.add(label);d.open(ui);});
  Button modal=windows.full(new Button("模态对话框"),133,38);modal.id("showModal");modal.onClick(w->{Modal d=new Modal("模态对话框");TextField field=new TextField("焦点被限制在这个窗口");field.bounds(22,78,416,39);d.add(field);Button close=new Button("完成").primary(true);close.bounds(315,211,120,36);close.id("closeModal");close.onClick(b->d.close());d.add(close);d.open(ui);});
  Button message=windows.at(new Button("消息框"),18,198,204,37);message.onClick(w->new MessageBox("确认","是否继续这个示例操作？",ok->log("确认结果 "+ok)).open(ui));Button toast=windows.at(new Button("通知框"),238,198,204,37);toast.onClick(w->new Notification("通知","这条消息会自动消失。").show(ui));
  Section tips=section("提示与命令","Callout / Tooltip / CommandPalette",300);tips.full(new Callout("键盘也能操作","Ctrl K 打开可搜索命令面板。"),78,68);Button tooltip=tips.full(new Button("将指针停在这里"),167,38);tooltip.tooltip("Tooltip 延迟出现，不会抢走焦点。");tips.full(new Button("打开命令面板"),224,38).onClick(w->palette.open(ui));
 }
 private void pickers(){
  Section color=section("颜色选择器","ColorPicker · GPU 颜色面板、色相、透明度和十六进制",235);
  ColorPicker picker=color.full(new ColorPicker(),86,42);picker.id("colorPicker");picker.onChange(w->log(String.format("颜色 #%08X",picker.color())));color.full(new Callout("颜色模型","点击按钮打开饱和度 / 明度平面。"),154,62);
  Section date=section("日期与时间","DatePicker / TimePicker",235);DatePicker dates=date.full(new DatePicker().value(LocalDate.of(2026,9,27)),85,41);dates.id("datePicker");dates.onChange(w->log("日期 "+dates.value()));TimePicker time=date.full(new TimePicker().value(LocalTime.of(14,30)),154,41);time.id("timePicker");time.onChange(w->log("时间 "+time.value()));
  Section files=section("文件与目录","只读本地浏览，不会上传、删除或覆盖内容。",257,2);FilePicker file=files.full(new FilePicker(),82,40);file.id("filePicker");file.onSelect(p->log("文件 "+p));DirectoryPicker directory=files.full(new DirectoryPicker(),143,40);directory.id("directoryPicker");directory.onSelect(p->log("目录 "+p));files.at(new Label("目录内容异步读取；高频操作不会阻塞渲染线程。最多显示 2000 项。").size(12),20,205,850,26);
 }
}
