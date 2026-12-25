package com.adarshpaswan.bolvi;
import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.widget.Toast;
import java.util.*;

// All mutations run on the main looper. Drafts never survive a dead listener.
final class Drafts {
 static final String CHANNEL="approvals";
 static final Map<String,Draft> pending=new LinkedHashMap<>();
 static final Handler timer=new Handler(Looper.getMainLooper());
 static Runnable observer;
 static final class Draft {
  final String token=UUID.randomUUID().toString();
  final Rules.Ticket ticket=new Rules.Ticket(SystemClock.elapsedRealtime());
  String contact,key,title,text,answer;
  int ch; Runnable send,expiry;
 }
 static NotificationManager manager(Context c){
  NotificationManager m=c.getSystemService(NotificationManager.class);
  NotificationChannel channel=new NotificationChannel(CHANNEL,"Reply approvals",NotificationManager.IMPORTANCE_DEFAULT);
  channel.setLockscreenVisibility(Notification.VISIBILITY_SECRET);
  m.createNotificationChannel(channel);
  return m;
 }
 static boolean enabled(Context c){
  NotificationManager m=manager(c);
  return m.areNotificationsEnabled()&&m.getNotificationChannel(CHANNEL).getImportance()!=NotificationManager.IMPORTANCE_NONE;
 }
 static PendingIntent action(Context c,Draft d,String act){
  Intent i=new Intent(c,DraftReceiver.class).setAction(act).setData(Uri.parse("bolvi://draft/"+d.token));
  return PendingIntent.getBroadcast(c,0,i,PendingIntent.FLAG_IMMUTABLE);
 }
 static void add(Context ctx,String contact,String key,int ch,String title,String text,String answer,Runnable send){
  Context c=ctx.getApplicationContext();
  cancel(c,contact,key);
  Draft d=new Draft();d.contact=contact;d.key=key;d.ch=ch;d.title=title;d.text=text;d.answer=answer;d.send=send;
  pending.put(d.token,d);
  d.expiry=()->{if(remove(c,d.token)!=null)log(c,d,"Skipped · Draft expired");};
  timer.postDelayed(d.expiry,Rules.TTL);
  log(c,d,"Awaiting approval");
  try{
   if(enabled(c)){
    String body=title+"\n"+text+"\n\nDraft: "+answer;
    Notification.Builder b=new Notification.Builder(c,CHANNEL).setSmallIcon(android.R.drawable.ic_dialog_email)
     .setVisibility(Notification.VISIBILITY_SECRET).setTimeoutAfter(Rules.TTL)
     .setContentTitle(Channels.names[ch]+" · "+title).setContentText(text)
     .setStyle(new Notification.BigTextStyle().bigText(body))
     .setContentIntent(PendingIntent.getActivity(c,0,new Intent(c,Main.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP),PendingIntent.FLAG_IMMUTABLE));
    for(String a:new String[]{"send","skip"}){
     Notification.Action.Builder button=new Notification.Action.Builder((android.graphics.drawable.Icon)null,a.equals("send")?"Send":"Skip",action(c,d,a));
     if(Build.VERSION.SDK_INT>=31)button.setAuthenticationRequired(true);
     b.addAction(button.build());
    }
    manager(c).notify(d.token,1,b.build());
   }
  }catch(RuntimeException ignored){}
  if(observer!=null)observer.run();
 }
 static void log(Context c,Draft d,String reason){ActivityLog.record(c.getSharedPreferences("gemini",0),d.ch,reason,d.contact);}
 static Draft remove(Context c,String token){
  Draft d=pending.remove(token);
  c.getSystemService(NotificationManager.class).cancel(token,1);
  if(d!=null){timer.removeCallbacks(d.expiry);if(observer!=null)observer.run();}
  return d;
 }
 static void prune(Context c){
  for(Draft d:new ArrayList<>(pending.values()))if(SystemClock.elapsedRealtime()-d.ticket.created>=Rules.TTL)d.expiry.run();
 }
 static void cancel(Context c,String id,String key){
  for(Draft d:new ArrayList<>(pending.values()))if(id==null||id.equals(d.contact)||d.key.equals(key)){
   remove(c,d.token);log(c,d,"Skipped · Draft cancelled");
  }
 }
 static void decide(Context c,String token,boolean send){
  if(send&&c.getSystemService(KeyguardManager.class).isDeviceLocked()){Toast.makeText(c,"Unlock to approve",Toast.LENGTH_SHORT).show();return;}
  Draft d=remove(c,token);
  if(d==null){Toast.makeText(c,"Draft no longer available",Toast.LENGTH_SHORT).show();return;}
  if(!d.ticket.claim(SystemClock.elapsedRealtime())){log(c,d,"Skipped · Draft expired");return;}
  if(send)d.send.run();else log(c,d,"Skipped · Draft dismissed");
 }
}
