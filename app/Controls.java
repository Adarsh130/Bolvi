package com.adarshpaswan.bolvi;
import android.content.*;
import java.time.*;
import java.util.*;
final class Controls {
 static boolean open(SharedPreferences p){
  return Rules.window(ZonedDateTime.now(),p.getInt("days",-1),p.getInt("from",540),p.getInt("to",1080));
 }
 static boolean eligible(SharedPreferences p,String id){
  // A legacy WhatsApp exclusion may be keyed by an account/peer pair.
  // If it cannot be mapped safely, never let a missing account bypass it.
  if(id.startsWith("w.")&&unresolvedBlock(p))return false;
  return open(p)&&!cooling(p,id)&&Rules.allowed(id,p.getBoolean("block."+id,false),p.getLong("manual."+id,0),p.getInt("cool",0),System.currentTimeMillis());
 }
 static boolean cooling(SharedPreferences p,String id){
  return !id.isEmpty()&&!Rules.allowed(id,false,p.getLong("auto."+id,0),p.getInt("between",0),System.currentTimeMillis());
 }
 static boolean unresolvedBlock(SharedPreferences p){
  for(String key:p.getAll().keySet())if(key.startsWith("block.t.")&&p.getBoolean(key,false)){
   try{
    if(Vault.open(p.getString("who."+key.substring(6),"")).startsWith("WhatsApp · "))return true;
   }catch(Exception ignored){return true;}
  }
  return false;
 }
 static boolean approve(SharedPreferences p){return p.getBoolean("approve",false);}
 static SharedPreferences.Editor edit(SharedPreferences p){
  return p.edit().putLong("rulesVersion",p.getLong("rulesVersion",0)+1);
 }
 static List<String> ids(SharedPreferences p){
  List<String> ids=new ArrayList<>();
  for(String k:p.getAll().keySet())if(k.startsWith("who."))ids.add(k.substring(4));
  ids.sort((a,b)->Long.compare(p.getLong("recent."+b,0),p.getLong("recent."+a,0)));
  return ids;
 }
 static void remember(SharedPreferences p,String id,String encrypted){
  try{
   SharedPreferences.Editor e=p.edit().putLong("recent."+id,System.currentTimeMillis());
   if(!p.contains("who."+id))e.putString("who."+id,encrypted);
   e.apply();
   int count=0;
   for(String key:ids(p))if(!p.getBoolean("block."+key,false)&&++count>100)
    p.edit().remove("who."+key).remove("recent."+key).remove("auto."+key).apply();
  }catch(Exception ignored){}
 }
}
