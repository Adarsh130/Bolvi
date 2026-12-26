package com.adarshpaswan.bolvi;
import java.time.*;
import java.util.concurrent.atomic.AtomicInteger;
public final class RulesTest {
 static ZonedDateTime monday=ZonedDateTime.parse("2026-01-05T00:00:00Z");
 static boolean overnight(int mins){return Rules.window(monday.plusMinutes(mins),1,1320,120);}
 public static void main(String[] args)throws Exception{
  int attempts=0;
  for(int i=0;i<15;i++){
   attempts=Rules.attemptsInWindow(1000+i*4000,1000,attempts);
   assert attempts<Rules.REPLY_ATTEMPTS_PER_MINUTE;
   attempts++;
  }
  assert Rules.attemptsInWindow(60999,1000,attempts)>=Rules.REPLY_ATTEMPTS_PER_MINUTE;
  assert Rules.attemptsInWindow(61000,1000,attempts)==0;
  assert Rules.attemptsInWindow(999,1000,attempts)==0;
  String tag="AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=";
  assert Rules.directWhatsApp("com.whatsapp","123456789012345@lid",tag,true);
  assert Rules.directWhatsApp("com.whatsapp","123456789012345@lid",tag+"\n",true);
  assert Rules.directWhatsApp("com.whatsapp","123456789@s.whatsapp.net",tag,true);
  assert !Rules.directWhatsApp("com.whatsapp","123456789@g.us",tag,true);
  assert !Rules.directWhatsApp("com.whatsapp","123456789@lid",tag,false);
  assert !Rules.directWhatsApp("com.instagram.android","123456789@lid",tag,true);
  assert !Rules.directWhatsApp("com.whatsapp",null,tag,true);
  assert !Rules.directWhatsApp("com.whatsapp","123456789@lid",null,true);
  assert !Rules.directWhatsApp("com.whatsapp","Display Name",tag,true);
  assert Rules.window(monday,-1,0,0);
  assert !Rules.window(monday,1,0,0);
  assert Rules.window(monday.plusHours(9),1,540,1020);
  assert !Rules.window(monday.plusHours(17),1,540,1020);
  assert !Rules.window(monday.plusDays(1).plusHours(9),1,540,1020);
  assert !overnight(119)&&!overnight(1319)&&overnight(1320)&&overnight(1440)&&overnight(1559)&&!overnight(1560);
  assert Rules.window(monday,64,1320,120);
  assert !Rules.window(monday.withZoneSameInstant(ZoneId.of("Asia/Kolkata")),64,1320,120);
  assert Rules.window(ZonedDateTime.parse("2026-03-08T03:30:00-04:00[America/New_York]"),64,60,240);
  assert !Rules.allowed("",false,0,0,1);
  assert !Rules.allowed("a",true,0,0,1);
  assert Rules.allowed("b",false,1,0,2);
  for(int mins:new int[]{15,30,60}){
   assert !Rules.allowed("a",false,1,mins,mins*60000L);
   assert Rules.allowed("a",false,1,mins,mins*60000L+1);
  }
  assert !new Rules.Ticket(10).claim(600010);
  assert new Rules.Ticket(10).claim(600009);
  Rules.Ticket t=new Rules.Ticket(0);
  AtomicInteger sent=new AtomicInteger();
  Runnable send=()->{if(t.claim(95000))sent.incrementAndGet();};
  Thread a=new Thread(send),b=new Thread(send);a.start();b.start();a.join();b.join();
  assert sent.get()==1&&!t.claim(100000);
  System.out.println("Schedule, identity, exclusion, cooldown, expiry and concurrent claim passed");
 }
}
