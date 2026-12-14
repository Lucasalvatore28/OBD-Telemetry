package it.obd.telemetry;

import android.app.*;
import android.widget.Toast;
import android.content.*;
import android.net.Uri;
import org.json.*;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

final class Updater {
 private static final String BASE="https://github.com/Lucasalvatore28/OBD-Telemetry/releases/";
 static void check(Activity a) {
  Toast.makeText(a,"Controllo aggiornamenti…",Toast.LENGTH_SHORT).show();
  new Thread(()->{
   try {
    HttpURLConnection c=(HttpURLConnection)new URL("https://api.github.com/repos/Lucasalvatore28/OBD-Telemetry/releases/latest").openConnection();
    c.setConnectTimeout(10000);c.setReadTimeout(10000);c.setRequestProperty("Accept","application/vnd.github+json");
    int code=c.getResponseCode();
    if(code==404){c.disconnect();show(a,"Nessun aggiornamento pubblicato.");return;}
    if(code!=200){c.disconnect();throw new IOException("GitHub HTTP "+code);}
    String json;
    try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){
     byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1){out.write(buf,0,n);if(out.size()>1048576)throw new IOException("Risposta troppo grande");}
     json=new String(out.toByteArray(),StandardCharsets.UTF_8);
    }finally{c.disconnect();}
    JSONObject release=new JSONObject(json);
    String tag=release.getString("tag_name");
    if(!tag.matches("v[0-9]+\\.[0-9]+\\.[0-9]+"))throw new IOException("Versione non valida");
    String current=a.getPackageManager().getPackageInfo(a.getPackageName(),0).versionName;
    if(compare(tag.substring(1),current)<=0){show(a,"Hai già l'ultima versione: "+current);return;}
    JSONArray assets=release.getJSONArray("assets");String url=null;
    for(int i=0;i<assets.length();i++){JSONObject asset=assets.getJSONObject(i);if(asset.getString("name").equals("OBD-Telemetry.apk")){url=asset.getString("browser_download_url");break;}}
    if(url==null||!url.equals(BASE+"download/"+tag+"/OBD-Telemetry.apk"))throw new IOException("APK ufficiale non disponibile");
    final String download=url;
    a.runOnUiThread(()->{if(a.isFinishing()||a.isDestroyed())return;new AlertDialog.Builder(a).setTitle("Aggiornamento "+tag).setMessage("Versione installata: "+current+"\nScarica l'APK ufficiale. Android richiederà conferma dell'installazione.").setNegativeButton("Annulla",null).setPositiveButton("Scarica e aggiorna",(d,w)->{try{a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(download)));}catch(Exception e){show(a,"Impossibile aprire il download");}}).show();});
   }catch(Exception e){show(a,"Controllo non riuscito: "+e.getMessage());}
  },"release-check").start();
 }
 private static int compare(String a,String b){String[] x=a.split("\\."),y=b.split("\\.");for(int i=0;i<3;i++){int c=Integer.compare(Integer.parseInt(x[i]),Integer.parseInt(y[i]));if(c!=0)return c;}return 0;}
 private static void show(Activity a,String msg){a.runOnUiThread(()->{if(!a.isFinishing()&&!a.isDestroyed())new AlertDialog.Builder(a).setTitle("Aggiornamenti").setMessage(msg).setPositiveButton("OK",null).show();});}
}
