import javax.tools.*;
import com.sun.source.util.JavacTask;
import java.nio.file.*;
import java.util.*;
public class SourceCheck {
  public static void main(String[] args) throws Exception {
    var compiler=ToolProvider.getSystemJavaCompiler();
    var diagnostics=new DiagnosticCollector<JavaFileObject>();
    try(var manager=compiler.getStandardFileManager(diagnostics,null,null)){
      List<java.io.File> files=new ArrayList<>();
      try(var walk=Files.walk(Path.of(args[0]))){
        walk.filter(p->p.toString().endsWith(".java")).forEach(p->files.add(p.toFile()));
      }
      var task=(JavacTask)compiler.getTask(null,manager,diagnostics,
          List.of("-proc:none"),null,manager.getJavaFileObjectsFromFiles(files));
      for(var unit:task.parse()) {}
      boolean failed=false;
      for(var d:diagnostics.getDiagnostics()){
        System.out.println(d);
        if(d.getKind()==Diagnostic.Kind.ERROR) failed=true;
      }
      if(failed) System.exit(1);
      System.out.println("Java syntax parsed: "+files.size()+" files.");
    }
  }
}
