import javax.tools.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.jar.*;
import java.util.regex.*;
import java.util.stream.Stream;

/** Build offline Javadoc and readable HTML from this SDK's actual source and Markdown. JDK only. */
public final class BuildDocs {
 public static void main(String[] args)throws Exception{
  DocumentationTool tool=ToolProvider.getSystemDocumentationTool();if(tool==null)throw new IOException("A full JDK is required for Javadoc");
  final Path docs=Paths.get("docs/javadoc");if(Files.exists(docs))try(Stream<Path> s=Files.walk(docs)){Path[] all=s.sorted(Comparator.reverseOrder()).toArray(Path[]::new);for(Path p:all)Files.delete(p);}Files.createDirectories(docs);
  List<File> java=new ArrayList<File>();final Path demo=Paths.get("src/main/java/polaris/sdk/ui/demo");try(Stream<Path> paths=Files.walk(Paths.get("src/main/java/polaris/sdk/ui"))){paths.filter(p->p.toString().endsWith(".java")&&!p.startsWith(demo)).sorted().forEach(p->java.add(p.toFile()));}
  List<String> options=new ArrayList<String>(Arrays.asList("-d",docs.toString(),"-quiet","-Xdoclint:none","-encoding","UTF-8","-docencoding","UTF-8","-charset","UTF-8","-linksource","-notimestamp","-doctitle","LiquidGlass UI 2.4.5 — Java 8 / Java 21"));
  if(tool.isSupportedOption("--release")>=0)options.addAll(Arrays.asList("--release","8"));else options.addAll(Arrays.asList("-source","8"));
  try(StandardJavaFileManager fm=tool.getStandardFileManager(null,Locale.ROOT,StandardCharsets.UTF_8)){
   if(!Boolean.TRUE.equals(tool.getTask(null,fm,null,null,options,fm.getJavaFileObjectsFromFiles(java)).call()))throw new IOException("Javadoc failed");
  }
  // JDK Javadoc implementations may copy their own web fonts. This SDK ships NO font files.
  try(Stream<Path> paths=Files.walk(docs)){for(Path p:paths.filter(Files::isRegularFile).toArray(Path[]::new)){
   if(font(p))Files.delete(p);else if(p.toString().endsWith(".css")){String css=read(p).replaceAll("(?s)@font-face\\s*\\{.*?\\}","");Files.write(p,css.getBytes(StandardCharsets.UTF_8));}
  }}
  Files.copy(Paths.get("LICENSE"),docs.resolve("license.txt"));
  Files.copy(Paths.get("THIRD-PARTY-NOTICES.md"),docs.resolve("THIRD-PARTY-NOTICES.md"));
  Files.createDirectories(docs.resolve("licenses"));Files.copy(Paths.get("licenses/MIT-legacy.txt"),docs.resolve("licenses/MIT-legacy.txt"));Files.copy(Paths.get("licenses/PolarisUI-NC-FullSource-1.0-legacy.txt"),docs.resolve("licenses/PolarisUI-NC-FullSource-1.0-legacy.txt"));
  for(int target:new int[]{8,21}){
   Path out=Paths.get("jdk"+target+"/lib/liquidglass-ui-jdk"+target+"-javadoc.jar");Files.createDirectories(out.getParent());
   try(JarOutputStream jar=new JarOutputStream(Files.newOutputStream(out));Stream<Path> stream=Files.walk(docs)){
    for(String name:new String[]{"LICENSE","THIRD-PARTY-NOTICES.md","licenses/MIT-legacy.txt","licenses/PolarisUI-NC-FullSource-1.0-legacy.txt"}){JarEntry e=new JarEntry("META-INF/"+name);e.setTime(0);jar.putNextEntry(e);Files.copy(Paths.get(name),jar);jar.closeEntry();}
    for(Path p:stream.filter(Files::isRegularFile).sorted().toArray(Path[]::new)){JarEntry e=new JarEntry(docs.relativize(p).toString().replace('\\','/'));e.setTime(0);jar.putNextEntry(e);Files.copy(p,jar);jar.closeEntry();}
   }
  }
  List<Path> markdown=new ArrayList<Path>();for(Path root:new Path[]{Paths.get("docs"),Paths.get("examples"),Paths.get("jdk8"),Paths.get("jdk21")})try(Stream<Path> paths=Files.walk(root)){paths.filter(p->p.toString().endsWith(".md")&&!p.startsWith(docs)).forEach(markdown::add);}
  try(Stream<Path> paths=Files.list(Paths.get("."))){paths.filter(p->p.toString().endsWith(".md")).forEach(markdown::add);}
  for(Path p:markdown)html(p);
  System.out.println("PASS: Javadoc from "+java.size()+" API source files; "+markdown.size()+" Markdown pages; two IDE Javadoc JARs; no font binaries.");
 }
 private static boolean font(Path p){String n=p.toString().toLowerCase(Locale.ROOT);return n.endsWith(".ttf")||n.endsWith(".otf")||n.endsWith(".woff")||n.endsWith(".woff2")||n.endsWith(".eot");}
 private static String read(Path p)throws IOException{return new String(Files.readAllBytes(p),StandardCharsets.UTF_8);}
 private static String escape(String s){return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;");}
 private static String inline(String s){
  String text=escape(s);text=text.replaceAll("`([^`]+)`","<code>$1</code>").replaceAll("\\*\\*([^*]+)\\*\\*","<strong>$1</strong>");
  Matcher m=Pattern.compile("\\[([^\\]]+)\\]\\(([^)]+)\\)").matcher(text);StringBuffer b=new StringBuffer();
  while(m.find()){String href=m.group(2);if(href.endsWith(".md"))href=href.substring(0,href.length()-3)+".html";if(href.startsWith("javascript:"))href="#";m.appendReplacement(b,Matcher.quoteReplacement("<a href=\""+href+"\">"+m.group(1)+"</a>"));}m.appendTail(b);return b.toString();
 }
 private static void html(Path markdown)throws IOException{
  List<String> lines=Files.readAllLines(markdown,StandardCharsets.UTF_8);String title=markdown.getFileName().toString();StringBuilder body=new StringBuilder();boolean code=false,list=false,paragraph=false,table=false;
  for(String line:lines){
   boolean tableLine=!code&&line.trim().startsWith("|")&&line.trim().endsWith("|");
   if(tableLine){
    if(paragraph){body.append("</p>\n");paragraph=false;}if(list){body.append("</ul>\n");list=false;}
    String raw=line.trim();if(raw.matches("[| :\\-]+"))continue;
    boolean heading=!table;if(!table){body.append("<table>\n");table=true;}body.append("<tr>");
    String[] cells=raw.substring(1,raw.length()-1).split("\\|",-1);String tag=heading?"th":"td";
    for(String cell:cells)body.append("<").append(tag).append(">").append(inline(cell.trim())).append("</").append(tag).append(">");
    body.append("</tr>\n");continue;
   }
   if(table){body.append("</table>\n");table=false;}
   if(line.startsWith("```")){if(paragraph){body.append("</p>\n");paragraph=false;}if(list){body.append("</ul>\n");list=false;}body.append(code?"</code></pre>\n":"<pre><code>");code=!code;continue;}
   if(code){body.append(escape(line)).append('\n');continue;}
   if(line.trim().isEmpty()){if(paragraph){body.append("</p>\n");paragraph=false;}if(list){body.append("</ul>\n");list=false;}continue;}
   if(line.startsWith("#")){if(paragraph){body.append("</p>\n");paragraph=false;}int level=0;while(level<line.length()&&line.charAt(level)=='#')level++;level=Math.min(6,level);String heading=line.substring(level).trim();if(level==1)title=heading;body.append("<h").append(level).append('>').append(inline(heading)).append("</h").append(level).append(">\n");continue;}
   if(line.startsWith("- ")||line.startsWith("* ")){if(paragraph){body.append("</p>\n");paragraph=false;}if(!list){body.append("<ul>\n");list=true;}body.append("<li>").append(inline(line.substring(2))).append("</li>\n");continue;}
   if(!paragraph){body.append("<p>");paragraph=true;}else body.append(' ');body.append(inline(line));
  }
  if(table)body.append("</table>");if(code)body.append("</code></pre>");if(paragraph)body.append("</p>");if(list)body.append("</ul>");
  Path absolute=markdown.toAbsolutePath().normalize(),root=Paths.get(".").toAbsolutePath().normalize();String css=absolute.getParent().relativize(root.resolve("docs/sdk-style.css")).toString().replace('\\','/');String home=absolute.getParent().relativize(root.resolve("index.html")).toString().replace('\\','/');
  String out="<!doctype html><html lang=\"zh-CN\"><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"><title>"+escape(title)+"</title><link rel=\"stylesheet\" href=\""+css+"\"><body><header><div><a href=\""+home+"\">LiquidGlass UI 2.4.5 / SDK</a></div></header><main>"+body+"</main><footer>离线文档 · 源码生成的 API 与可编译示例</footer></body></html>";
  String file=markdown.getFileName().toString();Files.write(markdown.resolveSibling(file.substring(0,file.length()-3)+".html"),out.getBytes(StandardCharsets.UTF_8));
 }
}
