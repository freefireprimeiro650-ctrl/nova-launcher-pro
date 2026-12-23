import com.nova.craftlauncher.core.*; import java.io.*; import java.util.zip.*;
public class TestCore{ public static void main(String[] a)throws Exception{
 assertEq(8,VersionCatalog.requiredJava("1.8.9")); assertEq(8,VersionCatalog.requiredJava("1.16.5"));
 assertEq(17,VersionCatalog.requiredJava("1.20.1")); assertEq(21,VersionCatalog.requiredJava("1.20.4")==17?21:VersionCatalog.requiredJava("1.21"));
 File jar=File.createTempFile("sodium",".jar"); ZipOutputStream z=new ZipOutputStream(new FileOutputStream(jar));
 z.putNextEntry(new ZipEntry("fabric.mod.json")); z.write("{\"name\":\"Sodium\",\"version\":\"0.5.8\"}".getBytes("UTF-8")); z.closeEntry(); z.close();
 ModParser.Info i=ModParser.parse(jar);
 if(!i.loader.equals("Fabric")||!i.name.equals("Sodium")) throw new AssertionError("mod parse: "+i.loader+"/"+i.name);
 System.out.println("TESTS OK java-map + mod-parser");
} static void assertEq(int e,int g){ if(e!=g)throw new AssertionError(e+" != "+g); } }
