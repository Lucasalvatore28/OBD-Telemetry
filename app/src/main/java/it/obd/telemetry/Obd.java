package it.obd.telemetry;
import java.util.*;
final class Obd {
 static final int[] PIDS={0x0C,0x0D,0x05,0x0F,0x0B,0x04,0x11,0x2F,0x42};
 static final String[] NAMES={"Regime motore","Velocità","Refrigerante","Aria aspirata","Pressione MAP","Carico motore","Farfalla","Carburante","Tensione ECU"};
 static final Set<String> ALLOWED=Set.of("ATZ","ATE0","ATL0","ATS0","ATH0","ATSP0","ATDP","0100","0120","0140","010C","010D","0105","010F","010B","0104","0111","012F","0142","ATRV");
 static String command(int pid){return String.format(Locale.ROOT,"01%02X",pid);}
 static byte[] parse(String response,int pid,int n){
  byte[] result=null; String prefix=String.format(Locale.ROOT,"41%02X",pid);
  for(String raw:response.split("[\\r\\n]+")){
   String s=raw.replace(" ","").trim().toUpperCase(Locale.ROOT);
   if(!s.startsWith(prefix)||s.length()!=4+2*n||!s.matches("[0-9A-F]+"))continue;
   byte[] b=new byte[n];for(int i=0;i<n;i++)b[i]=(byte)Integer.parseInt(s.substring(4+i*2,6+i*2),16);
   if(result!=null&&!Arrays.equals(result,b))throw new IllegalArgumentException("Risposte ECU discordanti");result=b;
  }return result;
 }
 static boolean supports(byte[] bitmap,int offset,int pid){int i=pid-offset-1;return bitmap!=null&&i>=0&&i<32&&(bitmap[i/8]&(0x80>>(i%8)))!=0;}
 static String decode(int pid,byte[] b){if(b==null)return "N/D";int a=b[0]&255;int v=b.length>1?a*256+(b[1]&255):0;
 return switch(pid){case 0x0C->String.format(Locale.ITALY,"%.0f rpm",v/4.0);case 0x0D->a+" km/h";case 0x05,0x0F->(a-40)+" °C";case 0x0B->a+" kPa";case 0x04,0x11,0x2F->String.format(Locale.ITALY,"%.1f %%",a*100.0/255);case 0x42->String.format(Locale.ITALY,"%.2f V",v/1000.0);default->"N/D";};}
}
