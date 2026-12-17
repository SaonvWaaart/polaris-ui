import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;

/** Table editing, tree navigation, typed properties and a read-only local file picker. */
public final class DataExample {
 public static void main(String[] args)throws Exception {
  DesktopWindow.run("LiquidGlass Data",1200,780,ui->{
   Table table=new Table().columns("名称","数量","状态").row("Button","12","完成").row("Input","8","完成").row("Table","3","进行中");
   table.bounds(36,72,640,280);ui.root().add(table);
   StatusBar status=new StatusBar("点击表头排序；双击单元格编辑。");status.bounds(0,746,1200,32);ui.root().add(status);
   table.onEdit((row,column,value)->status.text("编辑了第 "+(row+1)+" 行，第 "+(column+1)+" 列："+value));
   TreeNode root=new TreeNode("项目");root.node(new TreeNode("src").node(new TreeNode("controls")).node(new TreeNode("render")));root.node(new TreeNode("README.md"));
   TreeView tree=new TreeView().root(root);tree.bounds(713,72,440,280);ui.root().add(tree);
   PropertyGrid properties=new PropertyGrid();properties.property("项目名称","LiquidGlass").property("启用",true).property("模糊 sigma",18.0).property("版本","2.2.0-neutral-motion");
   properties.bounds(36,385,640,242);properties.onPropertyChange((key,value)->status.text(key+" = "+value));ui.root().add(properties);
   FilePicker file=new FilePicker();file.bounds(713,399,440,40);file.onSelect(path->status.text("已选择文件："+path));ui.root().add(file);
   DirectoryPicker dir=new DirectoryPicker();dir.bounds(713,462,440,40);dir.onSelect(path->status.text("已选择目录："+path));ui.root().add(dir);
   ui.onResize=()->status.bounds(0,ui.height()-32,ui.width(),32);
  });
 }
}
