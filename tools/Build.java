import javax.tools.*;
import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.jar.*;
import java.util.stream.Stream;
/** Offline build using the local JDK only. No Maven, download or C compilation required. */
public final class Build {
 private static final String VERSION="2.4.5";
 private static int target=8;
 public static void main(String[] args)throws Exception{
  if(!Files.isDirectory(Paths.get("src/main/java")))throw new IOException("Run from the project root");
  JavaCompiler compiler=ToolProvider.getSystemJavaCompiler();if(compiler==null)throw new IOException("Building requires a full JDK, not a JRE");
  String request=args.length==0?(currentJava()>=21?"all":"8"):args[0];
  if(!request.equals("all")&&!request.equals("8")&&!request.equals("21"))throw new IllegalArgumentException("Build [8|21|all]");
  if((request.equals("21")||request.equals("all"))&&currentJava()<21)throw new IOException("Building the Java 21 artifact requires JDK 21+. Use build.sh 8 on an older JDK.");
  if(request.equals("8")||request.equals("all"))build(compiler,8);
  if(request.equals("21")||request.equals("all"))build(compiler,21);
  System.out.println("PASS: requested libraries, demos, source JARs and all integration examples compiled.");
 }
 private static int currentJava(){String value=System.getProperty("java.specification.version");return Integer.parseInt(value.startsWith("1.")?value.substring(2):value);}
 private static void build(JavaCompiler compiler,int release)throws Exception{
  target=release;Path classes=Paths.get(release==8?"build/classes":"build/classes21"),examples=Paths.get("build/examples-jdk"+release);
  clean(classes);clean(examples);Path base=Paths.get("jdk"+release);Files.createDirectories(base.resolve("lib"));Files.createDirectories(base.resolve("demo"));
  compile(compiler,classes,null,Paths.get("src/main/java"));copy(Paths.get("resources"),classes);
  Files.write(classes.resolve("liquidglass-build.properties"),Arrays.asList("version="+VERSION,"java.target="+release),java.nio.charset.StandardCharsets.UTF_8);
  compile(compiler,examples,classes,Paths.get("examples"));
  pack(base.resolve("lib/liquidglass-ui-jdk"+release+".jar"),null,true,classes);
  pack(base.resolve("demo/liquidglass-ui-demo-jdk"+release+".jar"),"polaris.sdk.ui.demo.Main",false,classes);
  pack(base.resolve("lib/liquidglass-ui-jdk"+release+"-sources.jar"),null,true,Paths.get("src/main/java"),Paths.get("resources/shaders"));
 }
 private static void compile(JavaCompiler compiler,Path out,Path cp,Path source)throws IOException{
  List<File> files=new ArrayList<File>();try(Stream<Path> paths=Files.walk(source)){paths.filter(p->p.toString().endsWith(".java")).sorted().forEach(p->files.add(p.toFile()));}if(files.isEmpty())return;
  List<String> options=new ArrayList<String>(Arrays.asList("-encoding","UTF-8","-d",out.toString(),"-Xlint:-options"));if(compiler.isSupportedOption("--release")>=0)options.addAll(Arrays.asList("--release",String.valueOf(target)));else options.addAll(Arrays.asList("-source","1.8","-target","1.8"));if(cp!=null)options.addAll(Arrays.asList("-classpath",cp.toString()));
  try(StandardJavaFileManager fm=compiler.getStandardFileManager(null,Locale.ROOT,null)){if(!Boolean.TRUE.equals(compiler.getTask(null,fm,null,options,null,fm.getJavaFileObjectsFromFiles(files)).call()))throw new IOException("Compilation failed for "+source);}
 }
 private static boolean allowed(Path p){String s=p.getFileName().toString().toLowerCase(Locale.ROOT);return !s.endsWith(".lib")&&!s.endsWith(".exp")&&!s.endsWith(".woff")&&!s.endsWith(".woff2")&&!s.endsWith(".ttf")&&!s.endsWith(".otf")&&!s.equals(".ds_store");}
 private static void clean(Path p)throws IOException{if(Files.exists(p))Files.walkFileTree(p,new SimpleFileVisitor<Path>(){@Override public FileVisitResult visitFile(Path file,BasicFileAttributes a)throws IOException{Files.delete(file);return FileVisitResult.CONTINUE;}@Override public FileVisitResult postVisitDirectory(Path dir,IOException e)throws IOException{if(e!=null)throw e;Files.delete(dir);return FileVisitResult.CONTINUE;}});Files.createDirectories(p);}
 private static void copy(final Path from,final Path to)throws IOException{Files.walkFileTree(from,new SimpleFileVisitor<Path>(){@Override public FileVisitResult preVisitDirectory(Path d,BasicFileAttributes a)throws IOException{Files.createDirectories(to.resolve(from.relativize(d)));return FileVisitResult.CONTINUE;}@Override public FileVisitResult visitFile(Path f,BasicFileAttributes a)throws IOException{if(allowed(f))Files.copy(f,to.resolve(from.relativize(f)),StandardCopyOption.REPLACE_EXISTING);return FileVisitResult.CONTINUE;}});}
 private static void pack(Path file,String main,boolean excludeDemo,Path... roots)throws IOException{
  Manifest mf=new Manifest();mf.getMainAttributes().putValue("Manifest-Version","1.0");mf.getMainAttributes().putValue("Implementation-Title","LiquidGlass UI");mf.getMainAttributes().putValue("Implementation-Version",VERSION);mf.getMainAttributes().putValue("Build-Java-Target",String.valueOf(target));mf.getMainAttributes().putValue("PolarisUI-License","MIT");if(main!=null)mf.getMainAttributes().putValue("Main-Class",main);
  final Set<String> entries=new HashSet<String>();try(final JarOutputStream out=new JarOutputStream(Files.newOutputStream(file),mf)){licenseFiles(out,entries);for(final Path root:roots)Files.walkFileTree(root,new SimpleFileVisitor<Path>(){@Override public FileVisitResult visitFile(Path f,BasicFileAttributes a)throws IOException{String n=root.relativize(f).toString().replace('\\','/');if(root.getFileName().toString().equals("shaders"))n="shaders/"+n;if(excludeDemo&&n.startsWith("polaris/sdk/ui/demo/"))return FileVisitResult.CONTINUE;if(!allowed(f)||!entries.add(n))return FileVisitResult.CONTINUE;JarEntry entry=new JarEntry(n);entry.setTime(0);out.putNextEntry(entry);Files.copy(f,out);out.closeEntry();return FileVisitResult.CONTINUE;}});}
  System.out.println(file+" ("+Files.size(file)+" bytes)");
 }
 private static void licenseFiles(JarOutputStream out,Set<String> entries)throws IOException{
  for(String name:new String[]{"LICENSE","THIRD-PARTY-NOTICES.md","licenses/MIT-legacy.txt","licenses/PolarisUI-NC-FullSource-1.0-legacy.txt"}){
   String entryName="META-INF/"+name;entries.add(entryName);JarEntry entry=new JarEntry(entryName);entry.setTime(0);out.putNextEntry(entry);Files.copy(Paths.get(name),out);out.closeEntry();
  }
 }
}
