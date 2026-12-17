import javax.tools.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

/** Compile the SDK examples against the shipped library JAR, not against source code. */
public final class BuildExamples {
    public static void main(String[] args) throws Exception {
        int target=args.length==0?8:Integer.parseInt(args[0]);if(target!=8&&target!=21)throw new IllegalArgumentException("Expected 8 or 21");
        Path jar=Paths.get("jdk"+target+"/lib/liquidglass-ui-jdk"+target+".jar");
        if(!Files.isRegularFile(jar)) throw new IOException("Run the script from the unpacked SDK; missing "+jar);
        JavaCompiler compiler=ToolProvider.getSystemJavaCompiler();
        if(compiler==null) throw new IOException("Compiling examples needs a full JDK 8 or newer, not a JRE.");
        Path output=Paths.get("build/examples-jdk"+target);
        Files.createDirectories(output);
        List<File> sources=new ArrayList<File>();
        try(Stream<Path> paths=Files.walk(Paths.get("examples"))){
            paths.filter(p->p.toString().endsWith(".java")).sorted().forEach(p->sources.add(p.toFile()));
        }
        if(sources.isEmpty()) throw new IOException("No example sources found.");
        List<String> options=new ArrayList<String>(Arrays.asList("-encoding","UTF-8","-d",output.toString(),"-classpath",jar.toString()));
        if(compiler.isSupportedOption("--release")>=0) options.addAll(Arrays.asList("--release",String.valueOf(target)));
        else options.addAll(Arrays.asList("-source","1.8","-target","1.8"));
        try(StandardJavaFileManager fm=compiler.getStandardFileManager(null,Locale.ROOT,null)){
            if(!Boolean.TRUE.equals(compiler.getTask(null,fm,null,options,null,fm.getJavaFileObjectsFromFiles(sources)).call()))
                throw new IOException("Example compilation failed.");
        }
        System.out.println("PASS: "+sources.size()+" example source files compiled against "+jar);
        System.out.println("Output: "+output);
    }
}
