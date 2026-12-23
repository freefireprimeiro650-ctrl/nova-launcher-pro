package com.nova.craftlauncher;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import com.nova.craftlauncher.core.*;
import org.json.*;
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.*;

public class MainActivity extends Activity {
    static final int BG=0xFF0B0E1A, CARD=0xFF171C33, PURPLE=0xFF7C3AED, BLUE=0xFF2563EB, TXT=0xFFF3F4F6, MUT=0xFF9CA3AF, GREEN=0xFF16A34A, RED=0xFFDC2626;
    SharedPreferences prefs;
    LinearLayout root, content;
    TextView status;
    String selectedVersion="1.20.1", selectedLoader="Vanilla";
    JSONArray manifestVersions=null;
    static final int REQ_MOD=10, REQ_PACK=11, REQ_RUNTIME=12;

    File baseDir(){ File f=new File(getExternalFilesDir(null),"novacraft"); f.mkdirs(); return f; }
    File profileDir(){ File f=new File(baseDir(),"profiles/"+selectedVersion+"-"+selectedLoader.toLowerCase()); f.mkdirs();
        new File(f,"mods").mkdirs(); new File(f,"saves").mkdirs(); new File(f,"resourcepacks").mkdirs(); new File(f,"shaderpacks").mkdirs(); return f; }
    File versionDir(String v){ File f=new File(baseDir(),"versions/"+v); f.mkdirs(); return f; }

    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        prefs=getSharedPreferences("nova",MODE_PRIVATE);
        selectedVersion=prefs.getString("version","1.20.1");
        selectedLoader=prefs.getString("loader","Vanilla");
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(BG);
        TextView title=tv("NOVA LAUNCHER PRO",30,TXT,true); title.setPadding(36,36,36,0); root.addView(title);
        TextView sub=tv("Minecraft Java otimizado • biblioteca de jogos • feito pro A16",14,MUT,false); sub.setPadding(36,0,36,16); root.addView(sub);
        HorizontalScrollView hs=new HorizontalScrollView(this); LinearLayout tabs=new LinearLayout(this); tabs.setOrientation(LinearLayout.HORIZONTAL);
        String[] names={"Jogar","Biblioteca","Versões","Mods","Controles","Desempenho","Arquivos","Diagnóstico","Config"};
        for(final String n:names){ Button btn=btn(n,PURPLE); btn.setOnClickListener(v->show(n)); tabs.addView(btn); }
        hs.addView(tabs); root.addView(hs);
        status=tv("",14,0xFFA5B4FC,false); status.setPadding(36,14,36,14); root.addView(status);
        ScrollView sv=new ScrollView(this); content=new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); content.setPadding(28,10,28,60);
        sv.addView(content); root.addView(sv,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
        show("Jogar");
    }

    TextView tv(String s,int size,int color,boolean bold){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if(bold)t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    Button btn(String s,int color){ Button b=new Button(this); b.setText(s); b.setTextColor(Color.WHITE); b.setBackgroundColor(color);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2); lp.setMargins(8,8,8,8); b.setLayoutParams(lp); return b; }
    void card(String title,String body){ LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setBackgroundColor(CARD); c.setPadding(28,24,28,24);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.setMargins(0,10,0,10); c.setLayoutParams(lp);
        c.addView(tv(title,19,TXT,true)); if(body!=null&&!body.isEmpty())c.addView(tv(body,15,MUT,false)); content.addView(c); }
    void addBtn(String label,int color,View.OnClickListener l){ Button b=btn(label,color); b.setLayoutParams(new LinearLayout.LayoutParams(-1,-2)); b.setOnClickListener(l); content.addView(b); }
    void setStatus(String s){ runOnUiThread(()->status.setText(s)); }
    void toast(String s){ runOnUiThread(()->Toast.makeText(this,s,Toast.LENGTH_LONG).show()); }

    void show(String tab){
        content.removeAllViews(); setStatus("");
        if(tab.equals("Jogar")) tabPlay();
        else if(tab.equals("Biblioteca")) tabLibrary();
        else if(tab.equals("Versões")) tabVersions();
        else if(tab.equals("Mods")) tabMods();
        else if(tab.equals("Controles")) tabControls();
        else if(tab.equals("Desempenho")) tabPerf();
        else if(tab.equals("Arquivos")) tabFiles();
        else if(tab.equals("Diagnóstico")) tabDiag();
        else tabConfig();
    }


    // ---------- BIBLIOTECA ----------
    void tabLibrary(){
        card("Biblioteca de jogos","Versões do Minecraft por finalidade, mundos e os jogos instalados no teu celular — tudo num lugar só.");
        String[][] vers={{"1.8.9","PvP e minigames"},{"1.12.2","Mods clássicos"},{"1.16.5","Modpacks"},{"1.20.1","Modpacks modernos (recomendada pro A16)"},{"1.21.4","Minecraft atualizado"}};
        for(String[] v:vers){
            final String ver=v[0];
            addBtn("Minecraft "+ver+" — "+v[1], ver.equals(selectedVersion)?GREEN:PURPLE, x->{
                selectedVersion=ver; prefs.edit().putString("version",ver).apply();
                toast("Versão "+ver+" selecionada. Baixe na aba Versões se ainda não baixou."); show("Biblioteca"); });
        }
        card("Pacotes recomendados","Performance Pack (Fabric): Sodium + Lithium + FerriteCore + ImmediatelyFast + Entity Culling. Baixe os .jar oficiais e importe na aba Mods — o app confere o loader de cada um.");
        card("Jogos instalados no aparelho","Toque pra abrir. A lista é real, lida do teu celular.");
        try{
            android.content.pm.PackageManager pm=getPackageManager();
            Intent main=new Intent(Intent.ACTION_MAIN); main.addCategory(Intent.CATEGORY_LAUNCHER);
            java.util.List<android.content.pm.ResolveInfo> apps=pm.queryIntentActivities(main,0);
            java.util.Collections.sort(apps,(a,b)->a.loadLabel(pm).toString().compareToIgnoreCase(b.loadLabel(pm).toString()));
            int shown=0;
            for(android.content.pm.ResolveInfo ri:apps){
                final String pkg=ri.activityInfo.packageName;
                if(pkg.equals(getPackageName())) continue;
                String label=ri.loadLabel(pm).toString();
                addBtn("▶ "+label, BLUE, x->{
                    Intent i=pm.getLaunchIntentForPackage(pkg);
                    if(i!=null) startActivity(i); else toast("Não consegui abrir "+label); });
                if(++shown>=60) break;
            }
            if(shown==0) card("Nenhum jogo encontrado","Instale um jogo e volte aqui.");
        }catch(Exception e){ card("Erro ao listar jogos", String.valueOf(e.getMessage())); }
    }

    // ---------- JOGAR ----------
    void tabPlay(){
        card("Minecraft Java "+selectedVersion+" • "+selectedLoader,
            "Java necessário: "+VersionCatalog.requiredJava(selectedVersion)+"\n"+VersionCatalog.loaderHint(selectedLoader)+
            "\nConta Microsoft: "+(prefs.getString("msUser","").isEmpty()?"não conectada (Config)":prefs.getString("msUser",""))+
            "\nArquivos da versão: "+(new File(versionDir(selectedVersion),selectedVersion+".jar").exists()?"baixados":"não baixados (aba Versões)")+
            "\nMotor de execução (JRE ARM64 + tradução OpenGL): "+(runtimeReady()?"importado":"PENDENTE — importe o pacote em Config"));
        Button play=btn("▶  JOGAR",GREEN); play.setTextSize(26); play.setLayoutParams(new LinearLayout.LayoutParams(-1,190));
        play.setOnClickListener(v->tryPlay()); content.addView(play);
        addBtn("Baixar/atualizar arquivos oficiais da "+selectedVersion,BLUE,v->downloadVersion(selectedVersion));
        addBtn("Recomendação automática pro meu celular",PURPLE,v->autoConfig());
        card("Limite honesto do MVP","Baixar arquivos oficiais, mods, controles, desempenho, arquivos e diagnóstico já funcionam de verdade. Executar o jogo exige o motor nativo (JRE ARM64 + LWJGL/OpenGL traduzido, tipo o núcleo aberto do Pojav/Zalith, licença GPL) — essa integração é a próxima etapa e NÃO está simulada aqui: o botão Jogar confere tudo e diz exatamente o que falta.");
    }
    boolean runtimeReady(){ File r=new File(baseDir(),"runtime"); return r.exists()&&r.list()!=null&&r.list().length>0; }
    void tryPlay(){
        StringBuilder falta=new StringBuilder();
        if(prefs.getString("msUser","").isEmpty()) falta.append("• Conta Microsoft com Minecraft Java (Config)\n");
        if(!new File(versionDir(selectedVersion),selectedVersion+".jar").exists()) falta.append("• Arquivos da versão (aba Versões → baixar)\n");
        if(!runtimeReady()) falta.append("• Motor de execução nativo (pendente no MVP — Config → importar runtime)\n");
        if(falta.length()==0) toast("Tudo pronto, mas a integração do motor ainda é pendente nesta versão.");
        else new AlertDialog.Builder(this).setTitle("Ainda falta pra jogar").setMessage(falta.toString()).setPositiveButton("Entendi",null).show();
    }
    void autoConfig(){
        ActivityManager am=(ActivityManager)getSystemService(ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi=new ActivityManager.MemoryInfo(); am.getMemoryInfo(mi);
        long ramGB=mi.totalMem/(1024*1024*1024);
        String gpu=Build.HARDWARE+" / "+Build.BOARD;
        int alloc = ramGB>=7?2048:(ramGB>=5?1536:1024);
        prefs.edit().putInt("ramMB",alloc).putInt("renderDist",ramGB>=7?6:4).putString("perfMode","Equilibrado").apply();
        card("Configuração automática aplicada","Aparelho: "+Build.MANUFACTURER+" "+Build.MODEL+" ("+gpu+")\nRAM total: ~"+ramGB+" GB → alocar "+alloc+" MB pro jogo\nDistância de renderização: "+prefs.getInt("renderDist",6)+" chunks\nModo: Equilibrado\nNo Galaxy A16 5G (Exynos 1330/Mali-G68): vanilla ou Fabric+Sodium, sem shader pesado, resolução 75–100%.");
    }

    // ---------- VERSÕES ----------
    void tabVersions(){
        card("Versões em destaque","Toque numa versão pra selecionar. O download vem das fontes oficiais da Mojang (piston-meta/piston-data), com verificação SHA-1.");
        for(final String v:VersionCatalog.FEATURED){
            addBtn((v.equals(selectedVersion)?"● ":"○ ")+"Minecraft "+v+"  (Java "+VersionCatalog.requiredJava(v)+")",v.equals(selectedVersion)?GREEN:CARD,vv->{
                selectedVersion=v; prefs.edit().putString("version",v).apply(); show("Versões"); });
        }
        String[] loaders={"Vanilla","Fabric","Quilt","Forge","NeoForge"};
        card("Modloader do perfil","Atual: "+selectedLoader+". Fabric/Quilt: gerenciador de mods já funciona. Forge/NeoForge: instalador pendente no MVP.");
        for(final String l:loaders) addBtn((l.equals(selectedLoader)?"● ":"○ ")+l,l.equals(selectedLoader)?PURPLE:CARD,v->{
            selectedLoader=l; prefs.edit().putString("loader",l).apply(); show("Versões"); });
        addBtn("Baixar arquivos oficiais da "+selectedVersion,BLUE,v->downloadVersion(selectedVersion));
        addBtn("Buscar TODAS as versões (inclui snapshots e antigas)",PURPLE,v->fetchManifest());
        if(manifestVersions!=null){
            card("Todas as versões ("+manifestVersions.length()+")","Primeiras 60 da lista oficial:");
            for(int i=0;i<Math.min(60,manifestVersions.length());i++){
                try{ final String id=manifestVersions.getJSONObject(i).getString("id"); final String type=manifestVersions.getJSONObject(i).optString("type","");
                    addBtn(id+"  ("+type+")",CARD,v->{ selectedVersion=id; prefs.edit().putString("version",id).apply(); show("Versões"); });
                }catch(Exception ignored){}
            }
        }
    }
    void fetchManifest(){
        setStatus("Buscando lista oficial de versões…");
        new Thread(()->{ try{
            String s=httpGet("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json");
            manifestVersions=new JSONObject(s).getJSONArray("versions");
            setStatus(manifestVersions.length()+" versões encontradas."); runOnUiThread(()->show("Versões"));
        }catch(Exception e){ setStatus("Erro ao buscar versões: "+e.getMessage()); } }).start();
    }
    void downloadVersion(final String v){
        setStatus("Preparando download da "+v+"…");
        new Thread(()->{ try{
            String s=httpGet("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json");
            JSONArray arr=new JSONObject(s).getJSONArray("versions"); String url=null;
            for(int i=0;i<arr.length();i++) if(arr.getJSONObject(i).getString("id").equals(v)) url=arr.getJSONObject(i).getString("url");
            if(url==null) throw new Exception("versão não encontrada no manifesto oficial");
            String vjson=httpGet(url);
            File vd=versionDir(v); writeFile(new File(vd,v+".json"),vjson.getBytes("UTF-8"));
            JSONObject jo=new JSONObject(vjson);
            JSONObject client=jo.getJSONObject("downloads").getJSONObject("client");
            downloadFile(client.getString("url"),new File(vd,v+".jar"),client.optString("sha1",""),"cliente "+v);
            // bibliotecas
            JSONArray libs=jo.optJSONArray("libraries"); int ok=0,total=0;
            if(libs!=null) for(int i=0;i<libs.length();i++){
                JSONObject lib=libs.getJSONObject(i); JSONObject dl=lib.optJSONObject("downloads"); if(dl==null)continue;
                JSONObject art=dl.optJSONObject("artifact"); if(art==null)continue; total++;
                File out=new File(baseDir(),"libraries/"+art.getString("path")); out.getParentFile().mkdirs();
                if(!out.exists()) downloadFile(art.getString("url"),out,art.optString("sha1",""),null);
                ok++; if(ok%10==0) setStatus("Bibliotecas: "+ok+"/"+total);
            }
            // índice de assets
            JSONObject ai=jo.optJSONObject("assetIndex");
            if(ai!=null){ File out=new File(baseDir(),"assets/indexes/"+ai.getString("id")+".json"); out.getParentFile().mkdirs();
                downloadFile(ai.getString("url"),out,ai.optString("sha1",""),"índice de assets"); }
            setStatus("✔ "+v+" baixada: cliente + "+ok+" bibliotecas + índice de assets (SHA-1 conferido). Assets individuais baixam na primeira execução do motor.");
            toast("Versão "+v+" pronta nos arquivos.");
        }catch(Exception e){ setStatus("Erro no download: "+e.getMessage()); } }).start();
    }

    // ---------- MODS ----------
    void tabMods(){
        File mods=new File(profileDir(),"mods"); File[] files=mods.listFiles();
        card("Mods do perfil "+selectedVersion+"-"+selectedLoader,"Pasta: "+mods.getAbsolutePath()+"\nImporte .jar do armazenamento. Ativar/desativar renomeia pra .jar.disabled (de verdade, igual launcher de PC).");
        addBtn("＋ Importar mod .jar",GREEN,v->pickFile(REQ_MOD));
        addBtn("Exportar perfil (modpack .zip)",BLUE,v->exportPack());
        addBtn("Importar modpack .zip",PURPLE,v->pickFile(REQ_PACK));
        if(files==null||files.length==0){ card("Nenhum mod ainda","Importe um .jar compatível com "+selectedVersion+" / "+selectedLoader+"."); return; }
        Arrays.sort(files);
        for(final File f:files){
            boolean active=f.getName().endsWith(".jar");
            ModParser.Info info=ModParser.parse(f);
            String warn="";
            if(!info.loader.equals("desconhecido")&&!selectedLoader.equals("Vanilla")&&!info.loader.equalsIgnoreCase(selectedLoader))
                warn="\n⚠ Mod de "+info.loader+" num perfil "+selectedLoader+" — provavelmente não carrega.";
            card((active?"✔ ":"✖ ")+info.name,"Loader: "+info.loader+(info.version.isEmpty()?"":" • v"+info.version)+"\nArquivo: "+f.getName()+warn);
            LinearLayout row=new LinearLayout(this);
            Button t=btn(active?"Desativar":"Ativar",active?RED:GREEN);
            t.setOnClickListener(v->{ File dest=new File(f.getParent(),active?f.getName()+".disabled":f.getName().replace(".disabled",""));
                if(f.renameTo(dest)) show("Mods"); else toast("Não consegui renomear."); });
            Button d=btn("Excluir",RED);
            d.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Excluir mod?").setMessage(f.getName())
                .setPositiveButton("Excluir",(di,w)->{ if(f.delete())show("Mods"); }).setNegativeButton("Cancelar",null).show());
            row.addView(t); row.addView(d); content.addView(row);
        }
        card("CurseForge","Busca oficial exige chave de API sua (grátis em console.curseforge.com). Cole a chave em Config e a busca real é ativada — sem chave, nada de biblioteca falsa. Mod sem permissão de distribuição: baixe na página oficial do CurseForge e importe o .jar aqui.");
        addBtn("Abrir CurseForge oficial",BLUE,v->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.curseforge.com/minecraft/search"))));
        if(!prefs.getString("cfKey","").isEmpty()) addBtn("Buscar mods no CurseForge (API oficial)",PURPLE,v->curseSearch());
    }
    void curseSearch(){
        EditText et=new EditText(this); et.setHint("Nome do mod (ex.: sodium)");
        new AlertDialog.Builder(this).setTitle("Buscar no CurseForge").setView(et).setPositiveButton("Buscar",(d,w)->{
            final String q=et.getText().toString().trim(); setStatus("Buscando '"+q+"' no CurseForge…");
            new Thread(()->{ try{
                String u="https://api.curseforge.com/v1/mods/search?gameId=432&searchFilter="+URLEncoder.encode(q,"UTF-8")+"&pageSize=10";
                HttpURLConnection c=(HttpURLConnection)new URL(u).openConnection();
                c.setRequestProperty("x-api-key",prefs.getString("cfKey","")); c.setRequestProperty("Accept","application/json");
                String s=readAll(c.getInputStream()); JSONArray data=new JSONObject(s).optJSONArray("data");
                StringBuilder sb=new StringBuilder();
                if(data!=null) for(int i=0;i<data.length();i++){ JSONObject m=data.getJSONObject(i);
                    sb.append("• ").append(m.optString("name")).append(" — ").append(m.optString("summary")).append("\n"); }
                final String out=sb.length()==0?"Nada encontrado.":sb.toString();
                runOnUiThread(()->new AlertDialog.Builder(this).setTitle("Resultados").setMessage(out).setPositiveButton("OK",null).show());
                setStatus("");
            }catch(Exception e){ setStatus("Erro CurseForge: "+e.getMessage()+" (confira a chave)"); } }).start();
        }).setNegativeButton("Cancelar",null).show();
    }
    void exportPack(){
        new Thread(()->{ try{
            File out=new File(baseDir(),"modpack-"+selectedVersion+"-"+selectedLoader+".zip");
            ZipOutputStream z=new ZipOutputStream(new FileOutputStream(out));
            zipDir(z,profileDir(),profileDir().getAbsolutePath()); z.close();
            setStatus("✔ Modpack exportado: "+out.getAbsolutePath()+" ("+(out.length()/1024)+" KB)");
        }catch(Exception e){ setStatus("Erro ao exportar: "+e.getMessage()); } }).start();
    }
    void zipDir(ZipOutputStream z,File dir,String root)throws Exception{
        File[] fs=dir.listFiles(); if(fs==null)return;
        for(File f:fs){ if(f.isDirectory()) zipDir(z,f,root);
            else{ z.putNextEntry(new ZipEntry(f.getAbsolutePath().substring(root.length()+1)));
                FileInputStream in=new FileInputStream(f); byte[] b=new byte[8192]; int r; while((r=in.read(b))>0)z.write(b,0,r); in.close(); z.closeEntry(); } }
    }

    // ---------- CONTROLES ----------
    void tabControls(){
        card("Editor de controles","Arraste os botões pra posição que quiser. Tamanho, transparência e sensibilidade ficam salvos por perfil. Perfis: Sobrevivência, PvP, Construção, Exploração.");
        final String[] profiles={"Sobrevivência","PvP","Construção","Exploração"};
        String cur=prefs.getString("ctrlProfile","Sobrevivência");
        for(final String p:profiles) addBtn((p.equals(cur)?"● ":"○ ")+"Perfil "+p,p.equals(cur)?PURPLE:CARD,v->{prefs.edit().putString("ctrlProfile",p).apply();show("Controles");});
        // área de edição
        final FrameLayout area=new FrameLayout(this); area.setBackgroundColor(0xFF111827);
        content.addView(area,new LinearLayout.LayoutParams(-1,760));
        String[] labels={"◀ ▶\njoystick","PULAR","AGACHAR","CORRER","ATACAR","USAR","MOCHILA","CHAT"};
        int size=prefs.getInt("btnSize",170);
        for(int i=0;i<labels.length;i++){
            final Button b=btn(labels[i],PURPLE); b.setAlpha(prefs.getInt("btnAlpha",85)/100f);
            FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(size,size);
            lp.leftMargin=prefs.getInt("cx_"+cur+"_"+i,40+(i%4)*230); lp.topMargin=prefs.getInt("cy_"+cur+"_"+i,60+(i/4)*300);
            b.setLayoutParams(lp); area.addView(b);
            final int idx=i; final String prof=cur;
            b.setOnTouchListener(new View.OnTouchListener(){ float dx,dy;
                public boolean onTouch(View v,MotionEvent e){
                    FrameLayout.LayoutParams p=(FrameLayout.LayoutParams)v.getLayoutParams();
                    if(e.getAction()==MotionEvent.ACTION_DOWN){ dx=e.getRawX()-p.leftMargin; dy=e.getRawY()-p.topMargin; }
                    else if(e.getAction()==MotionEvent.ACTION_MOVE){ p.leftMargin=(int)(e.getRawX()-dx); p.topMargin=(int)(e.getRawY()-dy); v.setLayoutParams(p); }
                    else if(e.getAction()==MotionEvent.ACTION_UP){ prefs.edit().putInt("cx_"+prof+"_"+idx,p.leftMargin).putInt("cy_"+prof+"_"+idx,p.topMargin).apply(); }
                    return true; } });
        }
        addSlider("Tamanho dos botões",120,260,prefs.getInt("btnSize",170),v->prefs.edit().putInt("btnSize",v).apply());
        addSlider("Transparência (%)",30,100,prefs.getInt("btnAlpha",85),v->prefs.edit().putInt("btnAlpha",v).apply());
        addSlider("Sensibilidade câmera horizontal",10,200,prefs.getInt("sensX",100),v->prefs.edit().putInt("sensX",v).apply());
        addSlider("Sensibilidade câmera vertical",10,200,prefs.getInt("sensY",100),v->prefs.edit().putInt("sensY",v).apply());
        addBtn("Exportar layout (copiar JSON)",BLUE,v->{
            StringBuilder sb=new StringBuilder("{\"profile\":\""+cur+"\",\"buttons\":[");
            for(int i=0;i<8;i++) sb.append("[").append(prefs.getInt("cx_"+cur+"_"+i,0)).append(",").append(prefs.getInt("cy_"+cur+"_"+i,0)).append("]").append(i<7?",":"");
            sb.append("]}"); copy(sb.toString()); toast("Layout copiado."); });
        card("Teclado, mouse e controle Bluetooth","O Android reconhece esses dispositivos nativamente; o mapeamento dentro do jogo depende do motor de execução (pendente). Botões personalizados de tecla entram junto com o motor — não vou fingir que já funcionam no jogo.");
    }
    interface IntCb{ void run(int v); }
    void addSlider(String label,int min,int max,int cur,final IntCb cb){
        final TextView t=tv(label+": "+cur,15,TXT,false); content.addView(t);
        SeekBar sb=new SeekBar(this); sb.setMax(max-min); sb.setProgress(cur-min);
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar s,int p,boolean u){ int v=p+min; t.setText(label+": "+v); cb.run(v); }
            public void onStartTrackingTouch(SeekBar s){} public void onStopTrackingTouch(SeekBar s){} });
        content.addView(sb);
    }

    // ---------- DESEMPENHO ----------
    void tabPerf(){
        String mode=prefs.getString("perfMode","Equilibrado");
        card("Modo de desempenho","Atual: "+mode+". Sem promessa de FPS: o ganho real depende do aparelho e do mundo.");
        String[][] modes={{"Economia","Menos bateria e calor: render 4, FPS 30, resolução 60%."},
            {"Equilibrado","Estabilidade: render 6, FPS 60, resolução 85%."},
            {"Máximo desempenho","Prioriza FPS. ⚠ Gasta mais bateria e esquenta: render 8, FPS livre, resolução 100%."}};
        for(final String[] m:modes) addBtn((m[0].equals(mode)?"● ":"○ ")+m[0]+" — "+m[1],m[0].equals(mode)?PURPLE:CARD,v->{
            SharedPreferences.Editor e=prefs.edit().putString("perfMode",m[0]);
            if(m[0].equals("Economia")) e.putInt("renderDist",4).putInt("fpsLimit",30).putInt("resScale",60);
            if(m[0].equals("Equilibrado")) e.putInt("renderDist",6).putInt("fpsLimit",60).putInt("resScale",85);
            if(m[0].equals("Máximo desempenho")) e.putInt("renderDist",8).putInt("fpsLimit",0).putInt("resScale",100);
            e.apply(); show("Desempenho"); });
        addSlider("RAM alocada (MB)",512,4096,prefs.getInt("ramMB",2048),v->prefs.edit().putInt("ramMB",v).apply());
        addSlider("Distância de renderização (chunks)",2,16,prefs.getInt("renderDist",6),v->prefs.edit().putInt("renderDist",v).apply());
        addSlider("Escala de resolução (%)",40,100,prefs.getInt("resScale",85),v->prefs.edit().putInt("resScale",v).apply());
        addSlider("Limite de FPS (0 = livre)",0,120,prefs.getInt("fpsLimit",60),v->prefs.edit().putInt("fpsLimit",v).apply());
        card("Mods de desempenho recomendados","Fabric "+selectedVersion+": Sodium, Lithium, FerriteCore, ImmediatelyFast. Baixe os .jar oficiais (Modrinth/CurseForge) e importe na aba Mods. Renderizador: no Mali (A16) evite depender de driver Adreno/Turnip; OpenGL traduzido é o caminho, Vulkan quando o motor suportar.");
        addBtn("Abrir Modrinth (Sodium)",BLUE,v->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://modrinth.com/mod/sodium"))));
    }

    // ---------- ARQUIVOS ----------
    void tabFiles(){
        long total=dirSize(baseDir());
        card("Armazenamento do launcher","Total usado: "+(total/(1024*1024))+" MB\nPasta: "+baseDir().getAbsolutePath());
        File saves=new File(profileDir(),"saves"); File[] worlds=saves.listFiles();
        card("Mundos do perfil ("+(worlds==null?0:worlds.length)+")",worlds==null||worlds.length==0?"Nenhum mundo ainda — mundos aparecem aqui quando o jogo rodar.":"");
        if(worlds!=null) for(final File w:worlds){
            addBtn("Backup do mundo: "+w.getName(),BLUE,v->new Thread(()->{ try{
                File out=new File(baseDir(),"backup-"+w.getName()+"-"+System.currentTimeMillis()+".zip");
                ZipOutputStream z=new ZipOutputStream(new FileOutputStream(out)); zipDir(z,w,w.getParentFile().getAbsolutePath()); z.close();
                setStatus("✔ Backup salvo: "+out.getName());
            }catch(Exception e){ setStatus("Erro no backup: "+e.getMessage()); } }).start());
        }
        addBtn("Limpar cache temporário (não apaga mundos)",RED,v->{
            File cache=new File(baseDir(),"cache"); long freed=dirSize(cache); deleteDir(cache);
            toast("Cache limpo: "+(freed/1024)+" KB liberados."); show("Arquivos"); });
        String[] subs={"mods","resourcepacks","shaderpacks","saves"};
        for(String s:subs){ File d=new File(profileDir(),s); File[] fs=d.listFiles();
            card(s+" ("+(fs==null?0:fs.length)+" itens)",d.getAbsolutePath()); }
    }
    long dirSize(File f){ if(f==null||!f.exists())return 0; if(f.isFile())return f.length();
        long s=0; File[] fs=f.listFiles(); if(fs!=null)for(File c:fs)s+=dirSize(c); return s; }
    void deleteDir(File f){ if(f==null||!f.exists())return; File[] fs=f.listFiles(); if(fs!=null)for(File c:fs)deleteDir(c); f.delete(); }

    // ---------- DIAGNÓSTICO ----------
    void tabDiag(){
        final String report=buildReport();
        card("Relatório de diagnóstico",report);
        addBtn("Copiar relatório",BLUE,v->{ copy(report); toast("Relatório copiado."); });
        addBtn("Verificar arquivos da "+selectedVersion,PURPLE,v->verifyFiles());
    }
    String buildReport(){
        ActivityManager am=(ActivityManager)getSystemService(ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi=new ActivityManager.MemoryInfo(); am.getMemoryInfo(mi);
        Intent bat=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int level=bat!=null?bat.getIntExtra(BatteryManager.EXTRA_LEVEL,-1):-1;
        StringBuilder sb=new StringBuilder();
        sb.append("Aparelho: ").append(Build.MANUFACTURER).append(" ").append(Build.MODEL).append(" (").append(Build.HARDWARE).append(")\n");
        sb.append("Android: ").append(Build.VERSION.RELEASE).append(" • ABIs: ").append(Arrays.toString(Build.SUPPORTED_ABIS)).append("\n");
        sb.append("RAM total/livre: ").append(mi.totalMem/(1024*1024)).append(" MB / ").append(mi.availMem/(1024*1024)).append(" MB\n");
        sb.append("Bateria: ").append(level).append("%\n");
        sb.append("Versão selecionada: ").append(selectedVersion).append(" (Java ").append(VersionCatalog.requiredJava(selectedVersion)).append(") • ").append(selectedLoader).append("\n");
        sb.append("Cliente baixado: ").append(new File(versionDir(selectedVersion),selectedVersion+".jar").exists()?"sim":"NÃO — aba Versões").append("\n");
        sb.append("Motor de execução: ").append(runtimeReady()?"importado":"PENDENTE no MVP").append("\n");
        sb.append("Conta Microsoft: ").append(prefs.getString("msUser","").isEmpty()?"não conectada":"conectada").append("\n");
        File[] mods=new File(profileDir(),"mods").listFiles();
        sb.append("Mods no perfil: ").append(mods==null?0:mods.length).append("\n");
        if(mods!=null) for(File m:mods){ ModParser.Info i=ModParser.parse(m);
            if(!i.loader.equals("desconhecido")&&!selectedLoader.equals("Vanilla")&&!i.loader.equalsIgnoreCase(selectedLoader))
                sb.append("⚠ ").append(m.getName()).append(" é de ").append(i.loader).append(", perfil é ").append(selectedLoader).append("\n"); }
        sb.append("Sugestões: baixe a versão, confira o loader dos mods, aloque RAM segura (aba Desempenho) e importe o motor quando disponível. Nada é apagado automaticamente.");
        return sb.toString();
    }
    void verifyFiles(){
        setStatus("Verificando SHA-1 do cliente…");
        new Thread(()->{ try{
            File jar=new File(versionDir(selectedVersion),selectedVersion+".jar");
            if(!jar.exists()){ setStatus("Cliente não baixado ainda."); return; }
            String sha=sha1(jar);
            String vjson=readAll(new FileInputStream(new File(versionDir(selectedVersion),selectedVersion+".json")));
            String expected=new JSONObject(vjson).getJSONObject("downloads").getJSONObject("client").optString("sha1","");
            setStatus(sha.equalsIgnoreCase(expected)?"✔ Cliente íntegro (SHA-1 confere).":"✖ SHA-1 NÃO confere — baixe a versão de novo.");
        }catch(Exception e){ setStatus("Erro na verificação: "+e.getMessage()); } }).start();
    }

    // ---------- CONFIG ----------
    void tabConfig(){
        card("Conta Microsoft (oficial)","Login pelo fluxo oficial de código de dispositivo. Exige um Client ID de aplicativo Azure seu (grátis) com permissão XboxLive.signin — cole abaixo. Sem isso, não há login falso: o jogo exige conta com Minecraft Java comprado.");
        final EditText cid=new EditText(this); cid.setHint("Client ID do Azure"); cid.setText(prefs.getString("msClientId","")); cid.setTextColor(TXT); content.addView(cid);
        addBtn("Salvar Client ID e conectar conta",GREEN,v->{
            prefs.edit().putString("msClientId",cid.getText().toString().trim()).apply(); msDeviceCode(); });
        card("CurseForge API","Chave grátis em console.curseforge.com → Create API Key. Fica só no seu celular.");
        final EditText cf=new EditText(this); cf.setHint("Chave da API do CurseForge"); cf.setText(prefs.getString("cfKey","")); cf.setTextColor(TXT); content.addView(cf);
        addBtn("Salvar chave CurseForge",BLUE,v->{ prefs.edit().putString("cfKey",cf.getText().toString().trim()).apply(); toast("Chave salva. Busca liberada na aba Mods."); });
        card("Motor de execução (runtime)","Importe um pacote .zip de runtime compatível (JRE ARM64 + bibliotecas gráficas) quando tiver um. A integração nativa do motor aberto (núcleo Pojav/Zalith, GPL-3.0) é a próxima etapa do projeto.");
        addBtn("Importar pacote de runtime .zip",PURPLE,v->pickFile(REQ_RUNTIME));
        card("Sobre","NOVA Craft Launcher MVP • identidade visual própria (roxo/azul) • sem arquivos proprietários do Minecraft embutidos • downloads só das fontes oficiais da Mojang.");
    }
    void msDeviceCode(){
        final String clientId=prefs.getString("msClientId","");
        if(clientId.isEmpty()){ toast("Cole primeiro o Client ID do Azure."); return; }
        setStatus("Pedindo código de login à Microsoft…");
        new Thread(()->{ try{
            String body="client_id="+URLEncoder.encode(clientId,"UTF-8")+"&scope="+URLEncoder.encode("XboxLive.signin offline_access","UTF-8");
            HttpURLConnection c=(HttpURLConnection)new URL("https://login.microsoftonline.com/consumers/oauth2/v2.0/devicecode").openConnection();
            c.setRequestMethod("POST"); c.setDoOutput(true); c.setRequestProperty("Content-Type","application/x-www-form-urlencoded");
            c.getOutputStream().write(body.getBytes("UTF-8"));
            String s=readAll(c.getResponseCode()<400?c.getInputStream():c.getErrorStream());
            JSONObject jo=new JSONObject(s);
            if(jo.has("user_code")){
                final String msg="Abra "+jo.optString("verification_uri")+" e digite o código: "+jo.getString("user_code");
                runOnUiThread(()->new AlertDialog.Builder(this).setTitle("Login Microsoft").setMessage(msg)
                    .setPositiveButton("Abrir site",(d,w)->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(jo.optString("verification_uri")))))
                    .setNegativeButton("Depois",null).show());
                setStatus("Código gerado. A troca do token + verificação de posse do Minecraft entra na etapa do motor.");
            } else setStatus("Microsoft recusou: "+jo.optString("error_description",s));
        }catch(Exception e){ setStatus("Erro no login: "+e.getMessage()); } }).start();
    }

    // ---------- arquivos / rede ----------
    void pickFile(int req){ Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.setType("*/*"); i.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(i,req); }
    @Override protected void onActivityResult(int req,int res,Intent data){
        super.onActivityResult(req,res,data);
        if(res!=RESULT_OK||data==null||data.getData()==null)return;
        final Uri uri=data.getData();
        new Thread(()->{ try{
            String name=queryName(uri);
            if(req==REQ_MOD){ File out=new File(profileDir(),"mods/"+name); copyUri(uri,out); setStatus("✔ Mod importado: "+name); runOnUiThread(()->show("Mods")); }
            else if(req==REQ_PACK){ unzipUri(uri,profileDir()); setStatus("✔ Modpack importado pro perfil."); runOnUiThread(()->show("Mods")); }
            else if(req==REQ_RUNTIME){ File dir=new File(baseDir(),"runtime"); dir.mkdirs(); unzipUri(uri,dir); setStatus("✔ Runtime importado."); }
        }catch(Exception e){ setStatus("Erro ao importar: "+e.getMessage()); } }).start();
    }
    String queryName(Uri uri){ String n="arquivo"; try(android.database.Cursor c=getContentResolver().query(uri,null,null,null,null)){
        if(c!=null&&c.moveToFirst()){ int i=c.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME); if(i>=0)n=c.getString(i); } }catch(Exception ignored){} return n; }
    void copyUri(Uri uri,File out)throws Exception{ out.getParentFile().mkdirs();
        InputStream in=getContentResolver().openInputStream(uri); FileOutputStream o=new FileOutputStream(out);
        byte[] b=new byte[8192]; int r; while((r=in.read(b))>0)o.write(b,0,r); in.close(); o.close(); }
    void unzipUri(Uri uri,File dest)throws Exception{ dest.mkdirs();
        ZipInputStream z=new ZipInputStream(getContentResolver().openInputStream(uri)); ZipEntry e;
        String root=dest.getCanonicalPath();
        while((e=z.getNextEntry())!=null){ File out=new File(dest,e.getName());
            if(!out.getCanonicalPath().startsWith(root)) continue; // zip-slip
            if(e.isDirectory()) out.mkdirs(); else { out.getParentFile().mkdirs();
                FileOutputStream o=new FileOutputStream(out); byte[] b=new byte[8192]; int r; while((r=z.read(b))>0)o.write(b,0,r); o.close(); } }
        z.close(); }
    String httpGet(String u)throws Exception{ HttpURLConnection c=(HttpURLConnection)new URL(u).openConnection();
        c.setRequestProperty("User-Agent","NovaCraftLauncher/0.1"); c.setConnectTimeout(20000); c.setReadTimeout(60000);
        return readAll(c.getInputStream()); }
    void downloadFile(String u,File out,String sha,String label)throws Exception{
        if(label!=null)setStatus("Baixando "+label+"…");
        HttpURLConnection c=(HttpURLConnection)new URL(u).openConnection();
        c.setRequestProperty("User-Agent","NovaCraftLauncher/0.1"); c.setConnectTimeout(20000); c.setReadTimeout(120000);
        InputStream in=c.getInputStream(); File tmp=new File(out.getParent(),out.getName()+".part");
        FileOutputStream o=new FileOutputStream(tmp); byte[] b=new byte[16384]; int r; long done=0; int total=c.getContentLength();
        while((r=in.read(b))>0){ o.write(b,0,r); done+=r; if(label!=null&&total>0)setStatus("Baixando "+label+": "+(done*100/total)+"%"); }
        o.close(); in.close();
        if(sha!=null&&!sha.isEmpty()&&!sha1(tmp).equalsIgnoreCase(sha)){ tmp.delete(); throw new Exception("SHA-1 não confere em "+out.getName()); }
        if(out.exists())out.delete(); if(!tmp.renameTo(out))throw new Exception("não consegui salvar "+out.getName());
    }
    String sha1(File f)throws Exception{ MessageDigest md=MessageDigest.getInstance("SHA-1");
        FileInputStream in=new FileInputStream(f); byte[] b=new byte[16384]; int r; while((r=in.read(b))>0)md.update(b,0,r); in.close();
        StringBuilder sb=new StringBuilder(); for(byte x:md.digest())sb.append(String.format("%02x",x)); return sb.toString(); }
    String readAll(InputStream in)throws Exception{ ByteArrayOutputStream o=new ByteArrayOutputStream(); byte[] b=new byte[8192]; int r;
        while((r=in.read(b))>0)o.write(b,0,r); in.close(); return o.toString("UTF-8"); }
    void writeFile(File f,byte[] data)throws Exception{ f.getParentFile().mkdirs(); FileOutputStream o=new FileOutputStream(f); o.write(data); o.close(); }
    void copy(String s){ ClipboardManager cm=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("nova",s)); }
}
