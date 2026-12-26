package com.adarshpaswan.bolvi;
import java.time.*;
final class Rules {
 static final int REPLY_ATTEMPTS_PER_MINUTE=15;
 static int attemptsInWindow(long now,long start,int count){
  return now<start||now-start>=60000L?0:count;
 }
 static boolean directWhatsApp(String pkg,String shortcut,String tag,boolean personal){
  return personal&&"com.whatsapp".equals(pkg)&&shortcut!=null&&tag!=null
   &&shortcut.matches("[0-9]{5,24}@(lid|s[.]whatsapp[.]net)")
   &&tag.trim().matches("[a-zA-Z0-9+/]{43}=");
 }
 static boolean window(ZonedDateTime now,int days,int from,int to){
  if(days<0)return true;
  int m=now.getHour()*60+now.getMinute(),day=now.getDayOfWeek().getValue()-1;
  if(from==to)return false;
  if(from>to&&m<to)day=(day+6)%7;
  return (days&(1<<day))!=0&&(from<to?m>=from&&m<to:m>=from||m<to);
 }
 static boolean allowed(String id,boolean excluded,long last,int minutes,long now){
  return !id.isEmpty()&&!excluded&&(minutes==0||last==0||now-last>=minutes*60000L);
 }
 static final long TTL=600000L;
 static final class Ticket {
  final long created;
  private boolean consumed;
  Ticket(long now){created=now;}
  synchronized boolean claim(long now){
   if(consumed)return false;
   consumed=true;
   return now>=created&&now-created<TTL;
  }
 }
}
