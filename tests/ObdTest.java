package it.obd.telemetry;
public class ObdTest { public static void main(String[] args){
 if(!Obd.decode(0x2F,Obd.parse("41 2F 80\r",0x2F,1)).equals("50,2 %"))throw new AssertionError();
 if(!Obd.decode(0x0C,Obd.parse("410C0D48",12,2)).equals("850 rpm"))throw new AssertionError();
 if(Obd.parse("NO DATA",47,1)!=null)throw new AssertionError();
 if(!Obd.supports(new byte[]{0,2,0,0},32,47))throw new AssertionError();
 if(Obd.ALLOWED.contains("04"))throw new AssertionError();
 try{Obd.parse("412F80\r412F81",47,1);throw new AssertionError();}catch(IllegalArgumentException expected){}
 System.out.println("6 checks passed");}}
