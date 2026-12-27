package com.adarshpaswan.bolvi;
import android.content.SharedPreferences;
import java.util.*;
import org.json.*;

final class ActivityLog {
 static final String KEY="reply_history_v1";
 static final String SAVE_REPLIES="saveActivityReplies";
 static final String[] labels={"Replied","Skipped","Error","Working"};
 static final int[] colors={0xff087353,0xff915109,0xffb12c42,0xff5238c8};
 static final int[] backgrounds={0xffdcf7ec,0xffffefd7,0xffffe5eb,0xffede9ff};
 static final class Item {
  int app,kind;
  long at;
  String reason,contact="",sealedReply="";
  Item(int app,long at,String s){
   this.app=app;this.at=at;reason=s;
   kind=s.equals("Awaiting approval")?3:s.equals("Reply passed to app")?0:s.startsWith("Skipped")||s.contains("skipped")||s.endsWith("Skipped.")||s.equals("Rate limit reached")?1:s.equals("Preparing reply")||s.equals("Retrying Gemini")?3:2;
  }
  String detail(){
   if(reason.equals("Gemini API error 503"))return "Gemini was busy (503)";
   if(kind==0)return "Reply passed to "+Channels.names[app];
   if(reason.contains("Sender matches")||reason.contains("Outgoing"))return "Your own message";
   if(reason.contains("Sensitive")||reason.contains("sensitive"))return "Sensitive or unsupported message";
   if(reason.contains("group chat"))return "Group chat";
   if(reason.equals("Notification changed. Skipped."))return "Chat changed before sending";
   if(reason.equals("Rate limit reached"))return "One-minute reply limit reached";
   if(reason.startsWith("Skipped · "))return reason.substring(10);
   if(reason.contains("Interrupted"))return "Service restarted before sending";
   return reason;
  }
 }
 static List<Item> load(SharedPreferences p){
  List<Item> rows=new ArrayList<>();
  if(!p.contains(KEY)){
   for(int i=0;i<3;i++){
    long sent=p.getLong("handoff"+i,0),last=p.getLong("when"+i,0);
    String msg=p.getString("event"+i,"");
    if(sent>0)rows.add(new Item(i,sent,"Reply passed to app"));
    if(last>0&&!msg.isEmpty()&&(!msg.equals("Reply passed to app")||sent==0)&&(!echo(msg)||sent==0||Math.abs(last-sent)>10000))rows.add(new Item(i,last,msg));
   }
   Collections.sort(rows,(a,b)->Long.compare(b.at,a.at));
  }else try{
   JSONArray data=new JSONArray(p.getString(KEY,"[]"));
   for(int i=0;i<data.length();i++){
    JSONArray e=data.getJSONArray(i);
    Item row=new Item(e.getInt(0),e.getLong(1),e.getString(2));row.contact=e.optString(3,"");
    if(row.kind==0)row.sealedReply=e.optString(4,"");
    rows.add(row);
   }
  }catch(JSONException ignored){}
  return rows;
 }
 static boolean echo(String s){return s.contains("Sender matches account")||s.contains("Outgoing message");}
 static void record(SharedPreferences p,int app,String reason){record(p,app,reason,"");}
 static void record(SharedPreferences p,int app,String reason,String contact){
  append(p,app,reason,contact,"");
 }
 static String prepareReply(SharedPreferences p,String answer){
  if(answer==null||!p.getBoolean(SAVE_REPLIES,true))return "";
  try{return Vault.seal(answer);}catch(Exception unavailable){return "";}
 }
 static void handedOff(SharedPreferences p,int app,String contact,String sealed){
  append(p,app,"Reply passed to app",contact,sealed);
 }
 private static synchronized void append(SharedPreferences p,int app,String reason,String contact,String sealed){
  long now=System.currentTimeMillis();
  if(echo(reason)&&now-p.getLong("handoff"+app,0)<10000)return;
  boolean migrating=!p.contains(KEY);
  List<Item> list=load(p);
  Item item=new Item(app,now,reason);item.contact=contact;
  if(p.getBoolean(SAVE_REPLIES,true))item.sealedReply=sealed;
  list.removeIf(e->e.app==app&&((e.kind==3&&(contact.isEmpty()||contact.equals(e.contact)))||(migrating&&item.kind==0&&e.kind==0&&e.at==p.getLong("handoff"+app,0))||(item.kind==1&&reason.equals(e.reason)&&now-e.at<3000)));
  list.add(0,item);
  p.edit().putString(KEY,encode(list)).putString("event"+app,reason).putLong("when"+app,now).apply();
 }
 static synchronized void clearReplies(SharedPreferences p){
  List<Item> list=load(p);
  for(Item item:list)item.sealedReply="";
  p.edit().putString(KEY,encode(list)).apply();
 }
 private static String encode(List<Item> list){
  JSONArray out=new JSONArray();
  for(int i=0;i<Math.min(100,list.size());i++){
   Item e=list.get(i);
   JSONArray entry=new JSONArray().put(e.app).put(e.at).put(e.reason).put(e.contact);
   if(!e.sealedReply.isEmpty())entry.put(e.sealedReply);
   out.put(entry);
  }
  return out.toString();
 }
}
