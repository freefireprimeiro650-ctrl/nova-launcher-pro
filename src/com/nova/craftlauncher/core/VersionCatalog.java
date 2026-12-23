package com.nova.craftlauncher.core;
public final class VersionCatalog {
    public static final String[] FEATURED = {"1.8.9","1.12.2","1.16.5","1.18.2","1.19.2","1.20.1","1.20.4","1.21","1.21.1","1.21.4"};
    public static int requiredJava(String v){
        if(v==null) return 21;
        try{
            String[] p=v.replaceAll("[^0-9.]","").split("\\.");
            int minor=p.length>1?Integer.parseInt(p[1]):0;
            int patch=p.length>2?Integer.parseInt(p[2]):0;
            if(minor>=21) return 21;
            if(minor==20 && patch>=5) return 21;
            if(minor>=17) return 17;
            if(minor==16) return 8;
            return 8;
        }catch(Exception e){ return 21; }
    }
    public static String loaderHint(String loader){
        if("Fabric".equals(loader)||"Quilt".equals(loader)) return "Leve, recomendado para desempenho (Sodium/Lithium).";
        if("Forge".equals(loader)) return "Muito mod antigo; instalação do instalador Forge pendente no MVP.";
        if("NeoForge".equals(loader)) return "Sucessor do Forge nas versões novas; instalador pendente no MVP.";
        return "Vanilla, sem mods.";
    }
}
