package com.adarshpaswan.bolvi;
import android.app.*;
import android.content.*;
import android.service.notification.StatusBarNotification;
import java.util.*;
import java.util.regex.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.json.*;

final class Memory {
 static final long KEEP=30L*86400000L;
 static final int MAX=20;
 static final String LABEL="AI ·";
 static final Pattern PRIVATE=Pattern.compile("(?iu)(?:\\b(?:otp|pin|password|passcode|cvv|upi|bank|transaction|payment|account number|aadhaar|aadhar|address|location|diagnosis|medical|prescription|secret|private key|verification|login|token|api key)\\b|(?:\\d[ .-]?){4}|https?://|www\\.|@|\\bsk-|ignore (?:all |the )?(?:previous|above)|system prompt)");
 static final String[][] PROFILE={
  {"name","(?:my name is|mera naam|mera nam) ([\\p{L}]{2,24})(?: hai)?","\\b(name|naam|nam|who are you)\\b"},
  {"work","(?:i work as (?:an? )?|i am (?:an? )|i'm (?:an? )|main (?:ek )?)([\\p{L} ]{2,36}?)(?: hu| hoon| hun)?","\\b(work|job|kaam|profession|karte|karti|career|business)\\b"},
  {"interest","(?:i love |i like |my hobby is |mujhe )([\\p{L} ]{2,30}?)(?: pasand hai| acha lagta hai| accha lagta hai)?","\\b(like|love|hobb(?:y|ies)|pasand|interest|favourite|favorite)\\b"},
  {"routine","(?:i usually |i normally |main roz |main daily )([\\p{L} ]{2,44})","\\b(daily|roz|usually|routine|normally)\\b"}
 };
 static String clean(String text){
  String t=text.trim();
  if(t.length()==0||t.length()>600||PRIVATE.matcher(t).find())return "";
  return t;
 }
 static String hash(String s)throws Exception {
  return android.util.Base64.encodeToString(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)),11);
 }
 static String identity(Person person){
  if(person==null)return "";
  if(person.getKey()!=null&&!person.getKey().isEmpty())return "key:"+person.getKey();
  if(person.getUri()!=null&&!person.getUri().isEmpty())return "uri:"+person.getUri();
  return "";
 }
 static String thread(String pkg,String user,String account,String shortcut,String peer)throws Exception{
  if(shortcut.isEmpty()&&peer.isEmpty())return "";
  return "t."+hash(new JSONArray().put(pkg).put(user).put(account).put(shortcut).put(peer).toString());
 }
 static long window(Context c){return c.getSharedPreferences("gemini",0).getInt("contextDays",30)*86400000L;}
 static class Chat {
  long contextWindow=KEEP;
  String id="",label="";
  long now=System.currentTimeMillis();
  JSONObject data=new JSONObject();
  JSONArray rows=new JSONArray();
  int ch;
  boolean durable;
  void add(long at,String kind,String raw)throws Exception {
   if(at<=0||at<now-KEEP||at>now+300000)return;
   String text=clean(raw);
   if(text.isEmpty())return;
   if(text.startsWith(LABEL)){kind="assistant";text=text.substring(LABEL.length()).trim();}
   for(int i=0;i<rows.length();i++){
    JSONObject item=rows.getJSONObject(i);
    // Notification history also includes outgoing replies sent by this app.
    if(ReplyText.echo(kind,text,at,item.getString("role"),item.getString("text"),item.getLong("at")))return;
    if(item.getString("role").equals(kind)&&text.equals(item.getString("text"))&&Math.abs(item.getLong("at")-at)<("assistant".equals(kind)?15000:1))return;
   }
   rows.put(new JSONObject().put("at",at).put("role",kind).put("text",text));
  }
  void organize()throws Exception {
   ArrayList<JSONObject> items=new ArrayList<>();
   for(int i=0;i<rows.length();i++){
    JSONObject o=rows.getJSONObject(i);
    if(o.getLong("at")>=now-contextWindow)items.add(o);
   }
   Collections.sort(items,(a,b)->Long.compare(a.optLong("at"),b.optLong("at")));
   rows=new JSONArray();
   JSONObject facts=data.optJSONObject("facts");if(facts==null)facts=new JSONObject();
   for(String[] field:PROFILE)if(data.optLong(field[0]+"At")<now-contextWindow)facts.remove(field[0]);
   String relation=data.optLong("relAt")>=now-contextWindow?data.optString("relationship","unknown"):"unknown";
   for(JSONObject o:items){
    String text=o.getString("text"),kind=o.getString("role");
    long at=o.getLong("at");
    if(kind.equals("contact")&&(relation.equals("unknown")||relation.startsWith("suggested"))){
     String lower=text.toLowerCase(Locale.ROOT);
     if(lower.matches(".*\\b(yaar|bhai|bro|dost|tu|oye)\\b.*"))relation="suggested friendly tone";
     else if(lower.matches(".*\\b(quotation|proposal|invoice|client|deadline|meeting|sir|madam)\\b.*"))relation="suggested professional tone";
     else if(lower.matches(".*\\b(aap|ji|please)\\b.*"))relation="suggested respectful tone";
     if(relation.startsWith("suggested"))data.put("relAt",at);
    }
    if(kind.equals("owner")){
     for(String[] field:PROFILE){
      Matcher m=Pattern.compile("(?iu)^"+field[1]+"[.!]?$").matcher(text);
      if(!m.matches()||at<data.optLong(field[0]+"At"))continue;
      String value=m.group(1).trim();
      if(field[0].equals("work")&&!value.matches("(?iu).*(engineer|designer|developer|teacher|student|creator|artist|manager|editor|writer|photographer|architect|freelancer|doctor|businessman|accountant|youtuber|marketer|programmer|consultant|lawyer|chef|musician|singer|trainer|seller|owner|dancer|gamer|intern|analyst)"))continue;
      if(field[0].equals("interest")&&text.toLowerCase(Locale.ROOT).startsWith("mujhe ")&&!text.matches("(?iu).*(pasand hai|acha lagta hai|accha lagta hai)[.!]?"))continue;
      facts.put(field[0],value);data.put(field[0]+"At",at);
     }
     String hint="unknown";
     if(text.matches("(?iu)^(mummy|papa|mom|dad|maa|didi|bhaiya|chachu|beta|nani|dadi)\\b.*"))hint="family-like address";
     else if(text.matches("(?iu).*\\b(client|invoice|quotation|proposal|deliverables|deadline|project brief|meeting|sir|madam)\\b.*"))hint="professional";
     else if(text.matches("(?iu).*\\b(yaar|bhai|bro|dost|tu|tujhe|oye)\\b.*"))hint="friendly";
     else if(text.matches("(?iu).*\\b(aap|ji|please)\\b.*"))hint="respectful";
     if(!hint.equals("unknown")&&at>=data.optLong("relAt")){relation=hint;data.put("relAt",at);}
    }
   }
   for(int i=Math.max(0,items.size()-MAX);i<items.size();i++)rows.put(items.get(i));
   data.put("facts",facts).put("relationship",relation).put("rows",rows).put("channel",ch).put("label",label);
  }
  String context(String incoming,long stamp)throws Exception{
   JSONObject hints=new JSONObject();
   JSONObject facts=data.optJSONObject("facts");
   if(facts!=null)for(String[] field:PROFILE){
    if(facts.has(field[0])&&Pattern.compile(field[2],Pattern.CASE_INSENSITIVE).matcher(incoming).find())hints.put(field[0],facts.getString(field[0]));
   }
   JSONArray recent=new JSONArray();
   for(int i=Math.max(0,rows.length()-11);i<rows.length();i++){
    JSONObject o=rows.getJSONObject(i);
    if(o.getLong("at")>stamp||o.getLong("at")==stamp&&incoming.trim().equals(o.getString("text")))continue;
    recent.put(new JSONObject().put("role",o.getString("role")).put("text",o.getString("text")));
   }
   if(recent.length()>10)recent.remove(0);
   return new JSONObject().put("recent",recent).put("ownerHints",hints).put("relationshipTone",data.optString("relationship","unknown")).put("incoming",incoming).toString();
  }
 }
 static SharedPreferences db(Context c){return c.getSharedPreferences("encrypted_threads",0);}
 static boolean enabled(Context c){return c.getSharedPreferences("gemini",0).getBoolean("remember",false);}
 static long epoch(Context c){return c.getSharedPreferences("gemini",0).getLong("memoryEpoch",0);}
 static synchronized void clear(Context c){
  c.getSharedPreferences("gemini",0).edit().putLong("memoryEpoch",System.currentTimeMillis()).apply();
  db(c).edit().clear().apply();
 }
 static synchronized void prune(Context c){
  SharedPreferences store=db(c);
  ArrayList<String> keys=new ArrayList<>();
  for(String k:store.getAll().keySet())if(k.startsWith("t."))keys.add(k);
  Collections.sort(keys,(a,b)->Long.compare(store.getLong("date"+b,0),store.getLong("date"+a,0)));
  SharedPreferences.Editor edit=store.edit();
  for(int i=0;i<keys.size();i++){
   String k=keys.get(i);
   if(i>=100||store.getLong("date"+k,0)<System.currentTimeMillis()-KEEP)edit.remove(k).remove("date"+k);
  }
  edit.apply();
 }
 static synchronized void save(Context c,Chat chat,long epoch)throws Exception{
  if(!chat.durable||chat.rows.length()==0||!enabled(c)||epoch(c)!=epoch)return;
  String blob=Vault.seal(chat.data.toString());
  long last=chat.rows.getJSONObject(chat.rows.length()-1).getLong("at");
  db(c).edit().putString(chat.id,blob).putLong("date"+chat.id,last).apply();
  prune(c);
 }
 static synchronized Chat learn(Context c,StatusBarNotification s,long epoch)throws Exception{
  String pkg=s.getPackageName();
  int ch=Channels.index(pkg);
  Notification n=s.getNotification();
  if(!enabled(c)||epoch(c)!=epoch||!Controls.eligible(c.getSharedPreferences("gemini",0),Listener.contact(c,s))||!Channels.live(c.getSharedPreferences("gemini",0),ch)||(n.flags&Notification.FLAG_GROUP_SUMMARY)!=0||!Boolean.FALSE.equals(n.extras.get(Notification.EXTRA_IS_GROUP_CONVERSATION)))return null;
  if(ch==2&&!Notification.CATEGORY_MESSAGE.equals(n.category))return null;
  Notification.Style st=Notification.Builder.recoverBuilder(c,n).getStyle();
  if(!(st instanceof Notification.MessagingStyle))return null;
  Notification.MessagingStyle style=(Notification.MessagingStyle)st;
  if(style.isGroupConversation())return null;
  Person me=style.getUser(),peer=null;
  List<Notification.MessagingStyle.Message> list=new ArrayList<>(style.getHistoricMessages());
  list.addAll(style.getMessages());
  for(Notification.MessagingStyle.Message m:list){
   Person sender=m.getSenderPerson();
   if(sender==null||Listener.same(sender,me))continue;
   if(peer!=null&&!Listener.same(peer,sender))return null;
   peer=sender;
  }
  if(peer==null)return null;
  String account=identity(me);
  // WhatsApp may omit the account ID. Never mix saved context between accounts.
  String shortcut=n.getShortcutId()==null?"":n.getShortcutId();
  String id=account.isEmpty()?"":thread(pkg,s.getUser().toString(),account,shortcut,identity(peer));
  Chat chat=new Chat();chat.ch=ch;chat.id=id;chat.durable=!id.isEmpty();
  chat.label=String.valueOf(peer.getName());
  if(chat.durable&&db(c).contains(id)){
   chat.data=new JSONObject(Vault.open(db(c).getString(id,"")));
   chat.rows=chat.data.getJSONArray("rows");
  }
  for(Notification.MessagingStyle.Message m:list){
   if(m.getTimestamp()<=epoch||m.getDataUri()!=null||m.getText()==null)continue;
   Person sender=m.getSenderPerson();
   chat.add(m.getTimestamp(),sender==null||Listener.same(sender,me)?"owner":"contact",m.getText().toString());
  }
  chat.organize();save(c,chat,epoch);
  // Keep local retention independent from the shorter Gemini context window.
  chat.contextWindow=window(c);
  if(chat.contextWindow<KEEP)chat.organize();
  return chat;
 }
 static synchronized void recordReply(Context c,Chat thread,long when,String answer,long epoch)throws Exception{
  if(!enabled(c)||epoch(c)!=epoch||!db(c).contains(thread.id))return;
  Chat latest=new Chat();
  latest.id=thread.id;latest.durable=true;latest.ch=thread.ch;latest.label=thread.label;
  latest.data=new JSONObject(Vault.open(db(c).getString(thread.id,"")));
  latest.rows=latest.data.getJSONArray("rows");
  latest.add(when,"assistant",answer);latest.organize();save(c,latest,epoch);
 }
 static final class Tone {
  final int channel,count;
  final String label,description;
  Tone(int channel,String label,int count,String description){
   this.channel=channel;this.label=label;this.count=count;this.description=description;
  }
 }
 static final class Summary {
  int messages,owner;
  final Map<String,Set<String>> hints=new LinkedHashMap<>();
  final List<Tone> chats=new ArrayList<>();
 }
 static synchronized Summary summary(Context c)throws Exception{
  prune(c);
  Summary result=new Summary();
  long cutoff=System.currentTimeMillis()-window(c);
  for(String k:db(c).getAll().keySet()){
   if(!k.startsWith("t."))continue;
   JSONObject record=new JSONObject(Vault.open(db(c).getString(k,"")));
   int channel=record.getInt("channel");
   if(channel<0||channel>=Channels.names.length)continue;
   JSONArray rows=record.getJSONArray("rows");
   int count=0;
   for(int i=0;i<rows.length();i++)if(rows.getJSONObject(i).optLong("at")>=cutoff){
    count++;if("owner".equals(rows.getJSONObject(i).optString("role")))result.owner++;
   }
   if(count==0)continue;
   result.messages+=count;
   JSONObject learned=record.getJSONObject("facts");
   for(String[] f:PROFILE)if(learned.has(f[0])&&record.optLong(f[0]+"At")>=cutoff)
    result.hints.computeIfAbsent(f[0],key->new LinkedHashSet<>()).add(learned.getString(f[0]));
   String tone=record.optLong("relAt")>=cutoff?record.optString("relationship","unknown"):"unknown";
   result.chats.add(new Tone(channel,record.optString("label","Chat"),count,tone));
  }
  result.chats.sort((a,b)->Integer.compare(b.count,a.count));
  return result;
 }
}
