package com.nova.craftlauncher.core;
import java.io.*; import java.util.zip.*;
public final class ModParser {
    public static class Info{ public String name="",loader="desconhecido",version="",mcVersion=""; }
    public static Info parse(File jar){
        Info info=new Info(); info.name=jar.getName().replace(".jar.disabled","").replace(".jar","");
        try(ZipFile z=new ZipFile(jar)){
            ZipEntry f=z.getEntry("fabric.mod.json");
            ZipEntry q=z.getEntry("quilt.mod.json");
            ZipEntry t=z.getEntry("META-INF/mods.toml");
            ZipEntry n=z.getEntry("META-INF/neoforge.mods.toml");
            if(f!=null){ info.loader="Fabric"; String s=read(z,f); info.name=pick(s,"name",info.name); info.version=pick(s,"version",""); }
            else if(q!=null){ info.loader="Quilt"; String s=read(z,q); info.name=pick(s,"name",info.name); }
            else if(n!=null){ info.loader="NeoForge"; String s=read(z,n); info.name=pickToml(s,"displayName",info.name); info.version=pickToml(s,"version",""); }
            else if(t!=null){ info.loader="Forge"; String s=read(z,t); info.name=pickToml(s,"displayName",info.name); info.version=pickToml(s,"version",""); }
        }catch(Exception ignored){}
        return info;
    }
    static String read(ZipFile z,ZipEntry e)throws Exception{ InputStream in=z.getInputStream(e); ByteArrayOutputStream o=new ByteArrayOutputStream(); byte[] b=new byte[4096]; int r; while((r=in.read(b))>0)o.write(b,0,r); return o.toString("UTF-8"); }
    static String pick(String s,String key,String def){ String pat="\""+key+"\""; int i=s.indexOf(pat); if(i<0)return def; int c=s.indexOf(':',i+pat.length()); int q1=s.indexOf('"',c); int q2=s.indexOf('"',q1+1); if(q1<0||q2<0)return def; return s.substring(q1+1,q2); }
    static String pickToml(String s,String key,String def){ for(String line:s.split("\n")){ line=line.trim(); if(line.startsWith(key)){ int q1=line.indexOf('"'); int q2=line.indexOf('"',q1+1); if(q1>=0&&q2>q1)return line.substring(q1+1,q2);} } return def; }
}
