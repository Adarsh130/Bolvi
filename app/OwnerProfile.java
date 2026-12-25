package com.adarshpaswan.bolvi;
import android.content.SharedPreferences;
import org.json.JSONObject;
import java.util.regex.Pattern;

final class OwnerProfile {
 static final String KEY="ownerProfileV1",DONE="profileSetupDone";
 static final String[] TONES={"Match chat","Friendly","Professional"};
 static final String[] LANGS={"Match chat","Hinglish","Hindi","English"};
 static final String[] IDS={"name","age","work","interests","style"};
 static final String[] LABELS={"Name or nickname","Age","Work or studies","Interests","Reply preferences"};
 static final String[] HINTS={"What should we call you?","Years","e.g. Video editor or student","e.g. Cricket, travel, photography","e.g. Keep it short, use aap and avoid emojis"};
 static final int[] MAX={48,3,100,140,200};
 static JSONObject read(SharedPreferences p)throws Exception{
  String stored=p.getString(KEY,"");
  return stored.isEmpty()?new JSONObject():new JSONObject(Vault.open(stored));
 }
 static String validate(JSONObject o){
  String name=o.optString("name").trim(),age=o.optString("age").trim();
  if(name.isEmpty()||!name.matches(".*[\\p{L}].*"))return "Enter your name or nickname";
  if(!age.isEmpty()&&(!age.matches("[1-9][0-9]{0,2}")||Integer.parseInt(age)<18||Integer.parseInt(age)>120))return "Enter an age from 18 to 120 or leave it blank";
  return "";
 }
 static String ageBand(String age){
  if(age.isEmpty())return "";
  int years=Integer.parseInt(age);
  return years<18?"under 18":years<25?"young adult":years<60?"adult":"older adult";
 }
 static boolean matches(String text,String words){return Pattern.compile(words,Pattern.CASE_INSENSITIVE|Pattern.UNICODE_CASE).matcher(text).find();}
 static JSONObject hints(JSONObject o,String text)throws Exception{
  JSONObject h=new JSONObject();
  if(o.length()==0)return h;
  for(String field:new String[]{"tone","language","style"})if(!o.optString(field).isEmpty())h.put(field,o.optString(field));
  String band=ageBand(o.optString("age"));
  if(!band.isEmpty())h.put("toneAgeGroup",band);
  boolean share=o.optBoolean("share",false);
  h.put("shareOnTopic",share);
  if(share){
   if(matches(text,"\\b(name|naam|nam|who is|kaun|kon)\\b|नाम|कौन"))h.put("nickname",o.optString("name"));
   if(!o.optString("work").isEmpty()&&matches(text,"\\b(work|job|business|profession|project|service|career|study|studies|studying|college|school|kaam|kam|karte|krte|karti|krti|padhai|course|occupation|what do you do)\\b|काम|पढ़ाई|करते|करती"))h.put("occupation",o.optString("work"));
   if(!o.optString("interests").isEmpty()&&matches(text,"\\b(interests?|hobbies|hobby|pasand|shauk|like|enjoy|favourite|favorite|free time)\\b|पसंद|शौक"))h.put("interests",o.optString("interests"));
  }
  return h;
 }
 static String payload(SharedPreferences p,String raw,String context)throws Exception{
  if(!p.contains(KEY))return context==null?raw:context;
  return compose(read(p),raw,context);
 }
 static String compose(JSONObject profile,String raw,String context)throws Exception{
  JSONObject body=context==null?new JSONObject().put("incoming",raw):new JSONObject(context);
  JSONObject h=hints(profile,raw);
  body.put("ownerProfile",h);
  JSONObject learned=body.optJSONObject("ownerHints");
  if(learned!=null){
   learned.remove("name");learned.remove("work");learned.remove("interest");learned.remove("age");
  }
  return body.toString();
 }
}
