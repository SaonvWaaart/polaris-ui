package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;

import java.nio.file.*;
import java.util.function.Consumer;
public class FilePicker extends Button {
 protected boolean directoriesOnly;private Path selected;private Consumer<Path> selection;
 public FilePicker(){super("选择文件…");w=260;}public Path path(){return selected;}public FilePicker onSelect(Consumer<Path> c){selection=c;return this;}
 public FilePicker path(Path path){selected=path;text=path==null?(directoriesOnly?"选择目录…":"选择文件…"):path.getFileName()==null?path.toString():path.getFileName().toString();return this;}
 @Override public void activate(){if(ui!=null){Path start=selected==null?Paths.get(System.getProperty("user.home",".")):directoriesOnly?selected:selected.getParent();ui.show(new FileBrowser(directoriesOnly,start,p->{path(p);changed();if(selection!=null)selection.accept(p);}));}}
}
