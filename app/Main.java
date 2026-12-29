package com.adarshpaswan.bolvi;
import android.app.*;
import android.os.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import java.util.*;
public class Main extends Activity {
 int BG,INK,MUTED,PURPLE,WHITE,GREEN,SOFT,DANGER,WARNING,DIV,SEG;
 boolean dark;
 void palette(){
  int choice=getSharedPreferences("gemini",0).getInt("appearance",0);
  dark=choice==2||(choice==0&&(getResources().getConfiguration().uiMode&48)==32);
  if(dark)setTheme(android.R.style.Theme_Material_NoActionBar);
  BG=dark?0xff000000:0xfff2f2f7;WHITE=dark?0xff1c1c1e:Color.WHITE;
  INK=dark?0xfff5f5f7:0xff111113;MUTED=dark?0xff98989d:0xff6e6e73;
  PURPLE=dark?0xff0a84ff:0xff007aff;GREEN=dark?0xff30d158:0xff248a3d;
  DANGER=dark?0xffff453a:0xffd70015;WARNING=dark?0xffff9f0a:0xffb25000;
  DIV=dark?0xff2c2c2e:0xffe5e5ea;SEG=dark?0xff303034:0xffe5e5ea;SOFT=dark?0xff0a2a4d:0xffebf4ff;
 }
 boolean motion(){return android.animation.ValueAnimator.areAnimatorsEnabled();}
 void press(View t,View.OnClickListener fn){
  t.setOnTouchListener((v,e)->{
   if(motion()){
    float scale=e.getActionMasked()==MotionEvent.ACTION_DOWN?.97f:1;
    if(e.getActionMasked()!=MotionEvent.ACTION_MOVE)v.animate().scaleX(scale).scaleY(scale).setDuration(150);
   }return false;
  });
  t.setOnClickListener(v->{if(p.getBoolean("haptics",true))v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);fn.onClick(v);});
 }
 Typeface regular,medium,heavy,mono;
 int subtle(){return dark?0xff2c2c2e:0xfff9f9fb;}
 int blue(){return dark?0xff0a84ff:0xff005bc1;}
 Typeface font(int weight){
  int id=weight>=700?R.font.afacadflux:R.font.instrumentsans;
  return Typeface.create(getResources().getFont(id),weight,false);
 }
 TextView dayTitle,dayCount;
 TextView screenTitle(LinearLayout parent,String title,int size){
  TextView label=txt(parent,title,size,INK,true);
  label.setTypeface(font(800));label.setLetterSpacing(-.025f);
  return label;
 }
 void header(LinearLayout root){
  LinearLayout bar=layout(root,true);bar.setBackgroundColor(glassBars()?(dark?0xff141415:0xfffafafc):WHITE);
  bar.setPadding(dp(20),dp(12),dp(16),dp(12));bar.setElevation(glassBars()?dp(2):0);
  LinearLayout copy=layout(bar,false);weight(copy);
  if(page!=1){
   dayTitle=txt(copy,page==0?today():page==2?"Last 7 days":"Style sandbox",13,MUTED,true);
   gap(copy,4);
  }
  screenTitle(copy,page==0?"Bolvi":page==2?"Activity":page==7?"Preview":"Settings",34);
 }
 String today(){return android.text.format.DateFormat.format("EEEE, MMM d",System.currentTimeMillis()).toString();}
 void landing(){
  viewport.setFillViewport(true);
  box.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{dark?0xff0a203e:0xffedf0ff,BG,WHITE}));
  LinearLayout center=layout(box,false);center.setLayoutParams(new LinearLayout.LayoutParams(-1,-2,1));center.setGravity(Gravity.CENTER);center.setPadding(0,dp(28),0,dp(28));
  LinearLayout logo=layout(center,true);logo.setGravity(Gravity.CENTER);logo.setLayoutParams(lp(dp(96),dp(96)));
  logo.setBackground(shape(0xff005bc1,21));logo.setElevation(dp(7));glyph(logo,"bubble",Color.WHITE,0,58);
  gap(center,16);txt(center,"Bolvi",32,INK,true);gap(center,6);txt(center,"Your replies, in your style",16,MUTED,false);
  gap(center,24);LinearLayout row=layout(center,true);
  for(int i:new int[]{1,0,2}){
   if(i!=1)gap(row,6);LinearLayout cell=layout(row,true);weight(cell);cell.setBackground(shape(WHITE,30));cell.setGravity(Gravity.CENTER);
   socialIcon(cell,i,21);gap(cell,4);TextView label=txt(cell,apps[i],12,INK,true);label.setSingleLine();label.setAutoSizeTextTypeUniformWithConfiguration(9,12,1,android.util.TypedValue.COMPLEX_UNIT_SP);
   cell.setMinimumHeight(dp(34));
  }
  full(button(box,"Get started",Color.WHITE,blue(),v->{p.edit().putBoolean("welcomeSeen",true).apply();open(5);}));
  gap(box,12);TextView caption=txt(box,"Powered by Gemini · You control notification access",12,MUTED,false);full(caption);caption.setGravity(Gravity.CENTER);
 }
 final String[] apps={"Instagram","WhatsApp","Facebook"};
 final int[] socialResources={R.drawable.social_instagram_android,R.drawable.social_whatsapp,
   R.drawable.social_facebook_orca,R.drawable.social_facebook_katana};
 int socialPackage(int channel){
  if(channel!=2)return channel;
  return installed(Channels.packages[3])||!installed(Channels.packages[2])?3:2;
 }
 void setSocialIcon(ImageView icon,int channel){
  int index=socialPackage(channel);
  if(Integer.valueOf(index).equals(icon.getTag()))return;
  icon.setTag(index);
  Drawable source=null;
  try{source=getPackageManager().getApplicationIcon(Channels.packages[index]);}
  catch(android.content.pm.PackageManager.NameNotFoundException|SecurityException ignored){}
  if(source!=null)icon.setImageDrawable(source);else icon.setImageResource(socialResources[index]);
 }
 ImageView socialIcon(LinearLayout parent,int channel,int size){
  ImageView icon=new ImageView(this);
  icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
  icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
  icon.setBackground(shape(Color.TRANSPARENT,Math.max(4,size/4)));
  icon.setClipToOutline(true);
  parent.addView(icon,lp(dp(size),dp(size)));
  setSocialIcon(icon,channel);
  return icon;
 }
 SharedPreferences p;
 LinearLayout box,events;
 TextView heading,desc,badge,power,info,keyStatus,accessStatus;
 TextView[] subtitles=new TextView[3];
 Switch[] switches=new Switch[3];
 EditText key;
 boolean settings;
 long check;
 int dp(int f){return Math.round(f*getResources().getDisplayMetrics().density);}
 GradientDrawable shape(int c,int r){
  GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;
 }
 LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w,h);}
 void gap(LinearLayout v,int n){v.addView(new Space(this),lp(dp(n),dp(n)));}
 LinearLayout layout(LinearLayout v,boolean row){
  LinearLayout l=new LinearLayout(this);l.setOrientation(row?0:1);if(row)l.setGravity(Gravity.CENTER_VERTICAL);
  v.addView(l,lp(-1,-2));return l;
 }
 LinearLayout card(){
  LinearLayout c=layout(box,false);GradientDrawable d=shape(WHITE,20);c.setBackground(d);if(!dark)c.setElevation(dp(1));
  c.setPadding(dp(17),dp(6),dp(17),dp(6));return c;
 }
 void line(LinearLayout v,int left){
  View d=new View(this);d.setBackgroundColor(DIV);LinearLayout.LayoutParams a=lp(-1,1);a.leftMargin=dp(left);v.addView(d,a);
 }
 TextView txt(LinearLayout v,String s,int size,int color,boolean bold){
  TextView t=new TextView(this);t.setText(s);t.setTextColor(color);t.setTextSize(size);t.setIncludeFontPadding(false);
  t.setTypeface(bold?(size>=20?heavy:medium):regular);t.setLetterSpacing(size>=20?-.014f:0f);t.setLineSpacing(dp(2),1);
  v.addView(t,lp(-2,-2));return t;
 }
 void weight(View v){v.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));}
 TextView button(LinearLayout v,String s,int color,int bg,View.OnClickListener fn){
  TextView t=txt(v,s,16,color,true);t.setGravity(Gravity.CENTER);t.setPadding(dp(14),dp(10),dp(14),dp(10));
  t.setMinHeight(dp(48));t.setBackground(new RippleDrawable(ColorStateList.valueOf(0x226346d8),shape(bg,14),null));
  if(fn!=null)press(t,fn);return t;
 }
 void section(String s){gap(box,23);txt(box,s,20,INK,true);gap(box,11);}
 void note(String s){gap(box,8);txt(box,s,14,MUTED,false).setPadding(dp(12),0,dp(10),0);}
 void full(TextView t){t.setLayoutParams(lp(-1,-2));}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 void launch(Intent i){try{startActivity(i);}catch(Exception e){toast("No app available");}}
 boolean access(){return getSystemService(NotificationManager.class).isNotificationListenerAccessGranted(new ComponentName(this,Listener.class));}
 boolean installed(String pkg){try{return getPackageManager().getApplicationInfo(pkg,0).enabled;}catch(Exception e){return false;}}
 boolean available(int i){return installed(Channels.packages[i])||(i==2&&installed(Channels.packages[3]));}
 static final String CONTACT="adarshpaswan314@gmail.com";
 static final String REPORT_URL="";
 void consent(){
  if(p.getBoolean("consent",false)&&access()){openAccess();return;}
  LinearLayout content=new LinearLayout(this);content.setOrientation(1);content.setPadding(dp(20),dp(20),dp(20),dp(14));
  txt(content,"Before you connect",23,INK,true);gap(content,12);
  txt(content,"Android notification access lets Bolvi read notifications from every app, even in the background. Bolvi processes only supported personal chat notifications from apps you enable.",15,INK,false);
  gap(content,10);txt(content,"Bolvi sends incoming text, your reply preferences, age group and any permitted profile hints to Google Gemini. With memory enabled, it also saves encrypted chat context on this phone and sends up to 10 earlier messages from the same chat.",15,INK,false);
  gap(content,10);txt(content,"Full auto sends from your account without review. Approve mode shows private drafts on Home and optionally in notifications. Recent contact labels are stored encrypted for exclusions. AI can be wrong. Use only adult business conversations you are authorized to process. Exclude sensitive or confidential chats.",15,INK,false);
  gap(content,10);txt(content,"You can pause replies, clear memory or revoke access anytime.",14,MUTED,false);
  CheckBox confirm=new CheckBox(this);confirm.setText("I am 18+ and authorized to use Gemini for this work.");confirm.setTextColor(INK);content.addView(confirm);
  ScrollView window=new ScrollView(this);window.addView(content);
  AlertDialog dlg=new AlertDialog.Builder(this).setView(window).setNegativeButton("Decline",null).setPositiveButton("Agree & continue",null).create();
  dlg.show();
  dlg.getButton(-1).setOnClickListener(v->{
   if(!confirm.isChecked()){toast("Confirm eligibility to continue");return;}
   p.edit().putBoolean("consent",true).apply();dlg.dismiss();openAccess();
  });
 }
 void privacyPage(){
  overview("lock","Private by design","Notifications are filtered on-device before eligible text goes to Gemini.");
  cap("Sensitive content guards");LinearLayout guards=card();
  pill(info(guards,"OTP & banking filters","Skip detected sensitive alerts"),"Always on",blue(),SOFT);
  line(guards,0);pill(info(guards,"Group chats","Only personal chats are eligible"),"Skipped",blue(),SOFT);
  line(guards,0);info(guards,"Crash diagnostics","No automatic sharing. Feedback is sent manually.");
  cap("Activity history");LinearLayout history=card();
  setting(history,"Save sent replies","Keep outgoing reply text encrypted on this phone within the last 100 activity updates. Separate from chat memory.",p.getBoolean(ActivityLog.SAVE_REPLIES,true))
   .setOnCheckedChangeListener((b,on)->p.edit().putBoolean(ActivityLog.SAVE_REPLIES,on).apply());
  line(history,0);
  full(button(history,"Clear saved replies",DANGER,WHITE,v->confirm("Clear saved replies?","Remove reply text from Home and Activity. Statuses, chat memory and messages in other apps stay unchanged.","Clear",()->{
   ActivityLog.clearReplies(p);toast("Saved reply text cleared");
  })));
  gap(box,16);LinearLayout support=card();
  menu(support,"messages","Report an AI reply","",0,0,v->report());line(support,0);
  menu(support,"document","Privacy policy & terms","",0,0,v->open(TERMS));
  gap(box,16);full(button(box,"Withdraw consent & pause",DANGER,WHITE,v->confirm("Withdraw consent?","Pause replies and cancel drafts.","Withdraw",()->{
   p.edit().putBoolean("consent",false).putBoolean("personal",false).putInt("mode",0).putLong("start",System.currentTimeMillis()).apply();
   toast("Paused. Turn off Bolvi access in Android settings.");openAccess();
  })));
  gap(box,10);full(button(box,"Delete all Bolvi data",DANGER,pink(),v->new AlertDialog.Builder(this).setTitle("Erase all Bolvi data?").setMessage("Deletes the key, profile, memory and activity on this phone. It cannot remove messages or data already sent.").setNegativeButton("Cancel",null).setPositiveButton("Erase",(d,w)->{
   check++;Drafts.cancel(this,null,null);customDraft=previewTone=previewLang="";custom=null;sampleIndex=1;p.edit().clear().putLong("memoryEpoch",System.currentTimeMillis()).apply();Memory.clear(this);open(5);recreate();
  }).show()));
 }
 void report(){
  String[] topics={"Harmful or offensive","Incorrect information","Privacy issue","Other"};
  LinearLayout form=new LinearLayout(this);form.setOrientation(1);form.setPadding(dp(20),dp(16),dp(20),dp(10));
  txt(form,"Flag an AI reply",22,INK,true);gap(form,10);
  Spinner topic=new Spinner(this);topic.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,topics));form.addView(topic,lp(-1,dp(48)));
  EditText comment=new EditText(this);comment.setHint("Describe the problem");comment.setMinLines(2);comment.setMaxLines(4);comment.setTextSize(16);comment.setSaveEnabled(false);
  comment.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(600)});
  form.addView(comment,lp(-1,-2));
  txt(form,"Only include a short, anonymized description. Do not paste private messages or API keys. No chat is attached.",14,MUTED,false);
  boolean live=REPORT_URL.startsWith("https://");
  AlertDialog dlg=new AlertDialog.Builder(this).setView(form).setNegativeButton("Cancel",null).setPositiveButton(live?"Send report":"Open email",null).create();
  dlg.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);dlg.show();
  dlg.getButton(-1).setOnClickListener(v->{
   String text=topics[topic.getSelectedItemPosition()]+"\n"+comment.getText().toString().trim();
   if(!live){
    launch(new Intent(Intent.ACTION_SENDTO,android.net.Uri.parse("mailto:"+CONTACT+"?subject=Bolvi%20report&body="+android.net.Uri.encode(text))));
    dlg.dismiss();return;
   }
   v.setEnabled(false);
   new Thread(()->{
    boolean ok=false;
    try{
     java.net.HttpURLConnection conn=(java.net.HttpURLConnection)new java.net.URL(REPORT_URL).openConnection();
     try{
      conn.setConnectTimeout(10000);conn.setReadTimeout(15000);conn.setRequestProperty("Content-Type","application/json");conn.setDoOutput(true);
      try(java.io.OutputStream out=conn.getOutputStream()){out.write(new org.json.JSONObject().put("report",text).toString().getBytes("UTF-8"));}
      try(java.io.BufferedReader in=new java.io.BufferedReader(new java.io.InputStreamReader(conn.getInputStream(),"UTF-8"))){ok="OK".equals(in.readLine());}
     }finally{conn.disconnect();}
    }catch(Exception ignored){}
    boolean sent=ok;
    runOnUiThread(()->{if(!isDestroyed()){v.setEnabled(true);if(sent)dlg.dismiss();toast(sent?"Report received":"Could not confirm. Please contact support.");}});
   }).start();
  });
 }

 void openAccess(){launch(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));}
 protected void onCreate(Bundle state){
  palette();super.onCreate(state);getWindow().setBackgroundDrawable(new ColorDrawable(BG));getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);getWindow().getDecorView().setSystemUiVisibility(dark?0:8208);regular=font(400);medium=font(570);heavy=font(700);mono=Typeface.create(getResources().getFont(R.font.sourcecodepro),500,false);
  p=getSharedPreferences("gemini",0);
  if(!p.contains("handoff0")&&p.contains("handoff"))p.edit().putLong("handoff0",p.getLong("handoff",0)).apply();

  if(state!=null)try{sampleIndex=state.getInt("sample",1);previewTone=state.getString("tone","");previewLang=state.getString("language","");if(state.containsKey("custom"))customDraft=Vault.open(state.getString("custom"));}catch(Exception ignored){}
  if(state!=null){week=state.getBoolean("week",true);filter=state.getInt("filter",-1);appFilter=state.getInt("appFilter",-1);limit=state.getInt("limit",20);}
  historySource=state==null?0:state.getInt("origin");
  profileOrigin=state==null?0:state.getInt("profileOrigin");restoreDraft=state;
  editingProfile=state!=null&&state.getBoolean("editingProfile");
  open(state==null?(p.getBoolean(OwnerProfile.DONE,false)?0:p.getBoolean("welcomeSeen",false)?5:10):state.getInt("screen"));
  restoreDraft=null;
 }
 Bundle restoreDraft;
 protected void onSaveInstanceState(Bundle out){
  out.putInt("supportOrigin",supportOrigin);out.putBoolean("fullPolicy",fullPolicy);
  if(page==FEEDBACK){
   out.putInt("feedbackTopic",feedbackTopic);out.putBoolean("includeInfo",includeInfo.isChecked());
   try{out.putString("feedbackDraft",Vault.seal(feedbackText.getText().toString()));}catch(Exception ignored){}
  }
  if(page==11){out.putInt("between",between);out.putBoolean("batch",batch.isChecked());out.putInt("manualDraft",manualDraft);}
  if(page==8){out.putBoolean("activeHours",activeHours.isChecked());int mask=0;for(int j=0;j<7;j++)if(scheduleChecks[j].isChecked())mask|=1<<j;out.putInt("dayDraft",mask);out.putIntArray("timeDraft",scheduleValues);}
  if(page==7)try{out.putInt("sample",sampleIndex);out.putString("tone",previewTone);out.putString("language",previewLang);out.putString("custom",Vault.seal(custom.getText().toString()));}catch(Exception ignored){}
  out.putBoolean("week",week);out.putInt("filter",filter);out.putInt("appFilter",appFilter);out.putInt("limit",limit);
  out.putBoolean("editingProfile",editingProfile);out.putInt("profileOrigin",profileOrigin);out.putInt("stage",stage);
  if(page==5&&profileFields!=null)try{collectProfile();out.putString("profileDraft",Vault.seal(form.toString()));}catch(Exception ignored){}
  out.putInt("screen",page);out.putInt("origin",historySource);super.onSaveInstanceState(out);}
 int historySource,profileOrigin;
 public void onBackPressed(){if(page==LEARNED){open(4);return;}if(page>=NEWS&&page<=FEEDBACK){open(supportOrigin);return;}if(page==5){leaveProfile();return;}if(page==0||page==10)super.onBackPressed();else open(page==7?0:page==2?historySource:page>=3?1:0);}
 int page,filter=-1,appFilter=-1,limit=20;
 TextView memoryStatus,accessHint;

 String lastLog;
 ScrollView viewport;
 void show(boolean config){open(config?1:0);}
 void open(int dest){
  if(dest>=NEWS&&dest<=FEEDBACK&&dest!=page){
   supportOrigin=restoreDraft==null?page:restoreDraft.getInt("supportOrigin",13);
   fullPolicy=restoreDraft!=null&&restoreDraft.getBoolean("fullPolicy");
  }
  if(page==FEEDBACK){feedbackText=null;includeInfo=null;}
  if(page==7&&custom!=null)customDraft=custom.getText().toString();
  if(dest==0&&page!=0)dayCount=null;
  if(dest==5&&page!=5&&restoreDraft==null)profileOrigin=page;
  int prior=page;if((prior==5||prior==7||prior==9||prior==FEEDBACK)&&getCurrentFocus()!=null)getSystemService(android.view.inputmethod.InputMethodManager.class).hideSoftInputFromWindow(getCurrentFocus().getWindowToken(),0);page=dest;settings=dest==1||dest>=3;check++;
  if(key!=null)key.setText("");
  if(dest!=2)getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  ScrollView scroll=new ScrollView(this);viewport=scroll;scroll.setVerticalScrollBarEnabled(false);scroll.setBackgroundColor(BG);
  boolean primary=dest<3||dest==7;
  boolean nested=!primary&&dest!=10&&(dest!=5||p.getBoolean(OwnerProfile.DONE,false));
  box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(20),dp(16),dp(20),dp(primary?106:nested?12:32));scroll.addView(box);
  LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(BG);
  if(primary)header(root);else if(nested)subHeader(root);
  FrameLayout body=new FrameLayout(this);root.addView(body,new LinearLayout.LayoutParams(-1,0,1));body.addView(scroll,new FrameLayout.LayoutParams(-1,-1));
  if(dest==10)landing();
  root.setOnApplyWindowInsetsListener((v,in)->{
   v.setPadding(0,Build.VERSION.SDK_INT>=35?in.getSystemWindowInsetTop():0,0,Build.VERSION.SDK_INT>=35?in.getSystemWindowInsetBottom():0);return in;
  });
  lastLog=null;
  if(dest==0)dashboard();
  if(dest==1)settingsHome();
  if(dest==2)historyPage();
  if(dest==7)previewPage();
  if(dest==3)connectionPage();
  if(dest==4)memoryPage();
  if(dest==6)privacyPage();if(dest==8)schedule();if(dest==9)contacts();
  if(dest==5)profilePage(restoreDraft);else{editingProfile=false;form=null;profileFields=null;stage=0;}
  if(dest==11)cooldown();if(dest==12)appearance();if(dest==13)about();
  if(dest==NEWS)whatsNew();if(dest==TERMS)terms();if(dest==LICENSES)licenses();if(dest==FEEDBACK)feedback();
  if(dest==LEARNED)learnedPage();
  if(primary||nested){
   LinearLayout dock=new LinearLayout(this);dock.setOrientation(1);dock.setClipToPadding(false);dock.setClipChildren(false);
   if(nested)root.addView(dock,lp(-1,-2));else body.addView(dock,new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM));
   tabBar(dock,prior);
  }
  setContentView(root);refresh();
  if(prior!=dest&&motion()){
   box.setAlpha(.35f);box.setTranslationX(dest>=3?dp(36):prior>=3?-dp(16):0);
   box.animate().translationX(0).alpha(1f).setDuration(190).start();
  }
  if(dest==2)getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
 }
 View glyph(LinearLayout parent,String type,int ink,int base,int size){
  View icon=new View(this){
   protected void onDraw(Canvas c){
    c.save();float scale=getWidth()/40f;c.scale(scale,scale);c.translate(8,8);
    Paint a=new Paint(1);a.setColor(ink);a.setStyle(Paint.Style.STROKE);a.setStrokeWidth(1.8f);a.setStrokeCap(Paint.Cap.ROUND);a.setStrokeJoin(Paint.Join.ROUND);
    Path q=new Path();
    switch(type){
     case "mail":c.drawRoundRect(2,5,22,19,2,2,a);q.moveTo(3,6);q.lineTo(12,13);q.lineTo(21,6);break;
     case "code":q.moveTo(8,7);q.lineTo(3,12);q.lineTo(8,17);q.moveTo(16,7);q.lineTo(21,12);q.lineTo(16,17);break;
     case "document":q.moveTo(5,2);q.lineTo(14,2);q.lineTo(19,7);q.lineTo(19,22);q.lineTo(5,22);q.close();c.drawLine(8,12,16,12,a);c.drawLine(8,16,16,16,a);break;
     case "messages":c.drawRoundRect(2,3,16,13,3,3,a);q.moveTo(4,13);q.lineTo(3,16);q.lineTo(7,13);q.moveTo(20,8);q.lineTo(20,20);q.lineTo(16,17);q.lineTo(9,17);break;
     case "bolt":q.moveTo(14,2);q.lineTo(4,14);q.lineTo(11,14);q.lineTo(10,22);q.lineTo(20,10);q.lineTo(13,10);q.close();break;
     case "bubble":a.setStyle(Paint.Style.FILL);c.drawRoundRect(2,3,22,19,4,4,a);q.moveTo(5,17);q.lineTo(5,23);q.lineTo(12,17);c.drawPath(q,a);q.reset();a.setColor(0xff005bc1);for(int i=7;i<18;i+=5)c.drawCircle(i,11,1.4f,a);break;
     case "back": a.setStrokeWidth(2.5f);q.moveTo(16,4);q.lineTo(8,12);q.lineTo(16,20);break;
     case "search":c.drawCircle(10,10,6,a);c.drawLine(15,15,21,21,a);break;
     case "profile":c.drawCircle(12,7,4,a);c.drawArc(3,14,21,27,180,180,false,a);break;
     case "home":q.moveTo(2,11);q.lineTo(12,2.5f);q.lineTo(22,11);q.lineTo(20,11);q.lineTo(20,21);q.lineTo(14.5f,21);q.lineTo(14.5f,14);q.lineTo(9.5f,14);q.lineTo(9.5f,21);q.lineTo(4,21);q.lineTo(4,11);q.close();if(ink==Color.WHITE)a.setStyle(Paint.Style.FILL_AND_STROKE);break;
     case "activity":a.setStrokeWidth(3.2f);c.drawLine(5,20,5,13,a);c.drawLine(12,20,12,4,a);c.drawLine(19,20,19,9,a);break;
     case "gear":c.drawCircle(12,12,7.7f,a);c.drawCircle(12,12,3,a);a.setStrokeWidth(2.8f);for(int i=0;i<8;i++){c.drawLine(12,2,12,4,a);c.rotate(45,12,12);}break;
     case "next": q.moveTo(9,6);q.lineTo(15,12);q.lineTo(9,18);break;
     case "key": c.drawCircle(8,9,5,a);q.moveTo(12,12);q.lineTo(21,21);q.moveTo(16,16);q.lineTo(19,13);q.moveTo(19,19);q.lineTo(21,17);break;
     case "memory": c.drawOval(3,3,21,10,a);c.drawLine(3,6,3,17,a);c.drawLine(21,6,21,17,a);c.drawArc(3,9,21,16,0,180,false,a);c.drawArc(3,14,21,21,0,180,false,a);break;
     case "bell": q.moveTo(3,17);q.quadTo(6,15,6,10);q.cubicTo(6,1,18,1,18,10);q.quadTo(18,15,21,17);q.close();c.drawLine(10,21,14,21,a);c.drawLine(12,2,12,3,a);break;
     case "calendar":c.drawRoundRect(3,5,21,21,3,3,a);c.drawLine(3,10,21,10,a);c.drawLine(8,3,8,7,a);c.drawLine(16,3,16,7,a);break;
     case "clock":c.drawCircle(12,12,9,a);q.moveTo(12,6);q.lineTo(12,12);q.lineTo(16,14);break;
     case "spark":q.moveTo(11,2);q.quadTo(12,11,21,12);q.quadTo(12,13,11,22);q.quadTo(10,13,1,12);q.quadTo(10,11,11,2);a.setStyle(Paint.Style.FILL);c.drawCircle(20,4,2,a);break;
     case "settings": for(int i=0;i<3;i++){float y=5+7*i,x=i==1?16:8;c.drawLine(2,y,x-3,y,a);c.drawLine(x+3,y,22,y,a);c.drawCircle(x,y,2.5f,a);}break;
     case "lock":c.drawRoundRect(4,10,20,21,3,3,a);c.drawArc(7,2,17,15,180,180,false,a);c.drawLine(12,14,12,17,a);break;
     case "check":q.moveTo(4,12);q.lineTo(10,18);q.lineTo(20,6);break;
     case "empty":c.drawRoundRect(2,3,22,18,4,4,a);c.drawLine(7,18,7,22,a);c.drawLine(7,22,11,18,a);c.drawLine(7,9,17,9,a);c.drawLine(7,13,13,13,a);break;
    }
    c.drawPath(q,a);c.restore();
   }
  };
  icon.setBackground(shape(base,size>=40?13:9));parent.addView(icon,lp(dp(size),dp(size)));return icon;
 }
 void tabBar(LinearLayout root,int prior){
  LinearLayout frame=layout(root,true);frame.setClipToPadding(false);frame.setClipChildren(false);frame.setPadding(dp(20),dp(10),dp(20),dp(16));
  frame.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{BG&0xffffff,(BG&0xffffff)|0x99000000,BG}));
  LinearLayout tabs=layout(frame,true);GradientDrawable glass=shape(glassBars()?(dark?0xee242427:0xf2ffffff):WHITE,36);glass.setStroke(dp(1),dark?0xff48484b:Color.WHITE);tabs.setBackground(glass);tabs.setElevation(glassBars()?dp(9):0);frame.setClipChildren(false);
  tabs.setPadding(dp(5),dp(5),dp(5),dp(5));
  String[] names={"Home","Activity","Preview","Settings"},icons={"home","activity","empty","gear"};
  int[] pages={0,2,7,1};for(int slot=0;slot<pages.length;slot++){int i=pages[slot];
   boolean current=page==i||(i==1&&page>=3&&page!=7);int color=current?Color.WHITE:INK;
   LinearLayout tab=layout(tabs,false);weight(tab);tab.setGravity(Gravity.CENTER);tab.setPadding(0,dp(1),0,dp(5));
   if(current){
    GradientDrawable indicator=shape(0xff005bc1,36);
    tab.setBackground(indicator);
    int old=slot;for(int k=0;k<pages.length;k++)if(pages[k]==prior)old=k;
    int delta=old-slot;
    if(motion()&&delta!=0){
     tabs.setClipChildren(false);
     tab.setBackground(null);
     tabs.setBackground(new LayerDrawable(new Drawable[]{glass,indicator}));
     tab.addOnLayoutChangeListener(new View.OnLayoutChangeListener(){
      public void onLayoutChange(View v,int l,int t,int r,int b,int ol,int ot,int or,int ob){
       if(r==l)return;
       v.removeOnLayoutChangeListener(this);
       android.animation.ValueAnimator slide=android.animation.ValueAnimator.ofInt(delta*(r-l),0);
       slide.addUpdateListener(a->{int x=(int)a.getAnimatedValue();indicator.setBounds(l+x,t,r+x,b);tabs.invalidate();});slide.setDuration(180);slide.start();
      }
     });
    }
   }
   glyph(tab,icons[slot],color,0,31);TextView nav=txt(tab,names[slot],14,color,true);
   nav.setTypeface(Typeface.create(heavy,current?800:620,false));nav.setLetterSpacing(-.01f);
   nav.setSingleLine();nav.setAutoSizeTextTypeUniformWithConfiguration(10,14,1,android.util.TypedValue.COMPLEX_UNIT_SP);
   tab.setSelected(current);tab.setContentDescription(names[slot]);tab.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
   press(tab,v->{if(page==i){viewport.smoothScrollTo(0,0);return;}if(i==2)history();else open(i);});
  }
 }
 boolean glassBars(){return p.getBoolean("glassBars",true);}
 int pink(){return dark?0xff401e23:0xfffdebec;}
 void subHeader(LinearLayout root){
  String[] names={"","","","Gemini connection","Chat memory","My profile","Privacy","","Schedule","Excluded contacts","","Cooldown","Appearance","About","What’s new","Terms & privacy","Open-source licenses","Send feedback","Learned details"};
  LinearLayout bar=layout(root,true);bar.setPadding(dp(16),dp(10),dp(16),dp(10));
  bar.setBackgroundColor(glassBars()?(dark?0xff141415:0xfffafafc):WHITE);bar.setElevation(glassBars()?dp(2):0);
  LinearLayout back=layout(bar,true);back.setLayoutParams(lp(dp(48),dp(48)));back.setGravity(Gravity.CENTER);
  View mark=glyph(back,"back",INK,0,40);GradientDrawable circle=shape(WHITE,40);circle.setStroke(1,DIV);mark.setBackground(circle);mark.setElevation(dp(1));
  back.setContentDescription("Back");press(back,v->onBackPressed());gap(bar,8);
  String title=page==5?(editingProfile?"Edit profile":!p.contains(OwnerProfile.KEY)?"Create profile":"My profile"):names[page];
  weight(screenTitle(bar,title,24));
  if(page==5&&editingProfile)button(bar,"Cancel",blue(),0,v->showProfile());
 }
 LinearLayout info(LinearLayout parent,String title,String body){
  LinearLayout row=layout(parent,true);row.setPadding(0,dp(12),0,dp(12));
  LinearLayout copy=layout(row,false);weight(copy);txt(copy,title,16,INK,true);
  if(!body.isEmpty()){gap(copy,4);txt(copy,body,14,MUTED,false);}
  return row;
 }
 Switch iosSwitch(String title){
  Switch sw=new Switch(this){
   final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
   float position;
   android.animation.ValueAnimator travel;
   public void setChecked(boolean on){
    boolean changed=isChecked()!=on;
    super.setChecked(on);
    if(!changed)return;
    if(travel!=null)travel.cancel();
    float end=isChecked()?1f:0f;
    if(!motion()||!isAttachedToWindow()){position=end;invalidate();return;}
    travel=android.animation.ValueAnimator.ofFloat(position,end);
    travel.setDuration(180);
    travel.addUpdateListener(anim->{position=(float)anim.getAnimatedValue();invalidate();});
    travel.start();
   }
   protected void onDraw(Canvas canvas){
    float y=getHeight()/2f,x=getWidth()/2f;
    pen.setColor((Integer)new android.animation.ArgbEvaluator().evaluate(position,dark?0xff48484b:0xffe5e5ea,PURPLE));
    canvas.drawRoundRect(x-dp(25),y-dp(15),x+dp(25),y+dp(15),dp(15),dp(15),pen);
    pen.setColor(Color.WHITE);
    canvas.drawCircle(x+(2*position-1)*dp(10),y,dp(13),pen);
   }
  };sw.setShowText(false);sw.setContentDescription(title);
  sw.setMinHeight(dp(48));sw.setSwitchMinWidth(dp(48));
  int[][] states={{android.R.attr.state_checked},{}};
  GradientDrawable thumb=shape(Color.WHITE,12);thumb.setSize(dp(22),dp(22));
  GradientDrawable track=shape(WHITE,15);track.setSize(dp(48),dp(28));
  sw.setThumbDrawable(new InsetDrawable(thumb,dp(3)));sw.setTrackDrawable(track);
  sw.setSplitTrack(false);
  sw.setThumbTintList(ColorStateList.valueOf(Color.WHITE));
  sw.setTrackTintList(new ColorStateList(states,new int[]{PURPLE,0xffc3c3d4}));
  sw.setHapticFeedbackEnabled(p.getBoolean("haptics",true));return sw;
 }
 Switch setting(LinearLayout parent,String title,String body,boolean value){
  LinearLayout row=info(parent,title,body);row.setPadding(0,dp(7),0,dp(7));gap(row,8);
  Switch control=iosSwitch(title);control.setChecked(value);
  row.addView(control,lp(dp(52),dp(48)));press(row,v->control.toggle());return control;
 }
 TextView overview(String icon,String title,String body){
  LinearLayout row=layout(card(),true);row.setPadding(dp(3),dp(14),dp(3),dp(14));
  glyph(row,icon,blue(),SOFT,48);gap(row,16);LinearLayout copy=layout(row,false);weight(copy);
  TextView heading=txt(copy,title,18,INK,true);gap(copy,5);txt(copy,body,14,MUTED,false);return heading;
 }
 void options(String[] labels,String[] hints,int selected,java.util.function.IntConsumer changed){
  LinearLayout list=card();list.setPadding(0,0,0,0);list.setClipToOutline(true);
  for(int i=0;i<labels.length;i++){
   int index=i;if(i>0)line(list,0);
   LinearLayout row=layout(list,true);row.setPadding(dp(16),dp(12),dp(16),dp(12));row.setMinimumHeight(dp(page==11?50:56));
   LinearLayout copy=layout(row,false);weight(copy);txt(copy,labels[i],16,INK,false);
   if(!hints[i].isEmpty()){gap(copy,4);txt(copy,hints[i],14,i==selected?blue():MUTED,false);}
   TextView tick=txt(row,"",15,Color.WHITE,true);tick.setGravity(Gravity.CENTER);tick.setLayoutParams(lp(dp(23),dp(23)));
   press(row,v->{markChoice(list,index);changed.accept(index);});
  }
  markChoice(list,selected);
 }
 void markChoice(LinearLayout list,int index){
  for(int i=0;i<list.getChildCount();i+=2){
   LinearLayout row=(LinearLayout)list.getChildAt(i);boolean on=i==index*2;
   row.setSelected(on);row.setBackgroundColor(on?(dark?SOFT:0xfff6faff):WHITE);
   TextView tick=(TextView)row.getChildAt(1);tick.setText(on?"✓":"");
   GradientDrawable d=shape(on?PURPLE:WHITE,20);if(!on)d.setStroke(dp(2),DIV);tick.setBackground(d);
  }
 }
 void appearance(){
  txt(box,"Theme",13,MUTED,true);gap(box,9);LinearLayout group=layout(box,true);
  for(int i:new int[]{1,2,0}){
   if(i!=1)gap(group,12);boolean selected=p.getInt("appearance",0)==i;
   LinearLayout tile=layout(group,false);weight(tile);tile.setGravity(Gravity.CENTER_HORIZONTAL);tile.setPadding(dp(12),dp(12),dp(12),dp(12));
   GradientDrawable border=shape(WHITE,20);border.setStroke(selected?dp(2):1,selected?PURPLE:DIV);tile.setBackground(border);
   LinearLayout sample=layout(tile,false);sample.setPadding(dp(5),dp(5),dp(5),dp(5));
   GradientDrawable bg=shape(i==2?Color.BLACK:0xfff2f2f7,12);
   if(i==0){bg.setOrientation(GradientDrawable.Orientation.LEFT_RIGHT);bg.setColors(new int[]{0xfff2f2f7,0xfff2f2f7,Color.BLACK});}
   sample.setBackground(bg);View stripe=new View(this);stripe.setBackground(shape(i==2?0xff0a84ff:0xff005bc1,5));sample.addView(stripe,lp(dp(30),dp(8)));
   gap(sample,30);View dock=new View(this);dock.setBackground(shape(i==2?0xff1c1c1e:0xcaffffff,10));sample.addView(dock,lp(-1,dp(16)));
   gap(tile,10);txt(tile,appearances[i],13,INK,true);tile.setSelected(selected);
   press(tile,v->{if(!selected){p.edit().putInt("appearance",i).apply();recreate();}});
  }
  cap("Liquid glass & motion");LinearLayout prefs=card();
  setting(prefs,"Liquid glass bars","Translucent navigation and raised headers",glassBars()).setOnCheckedChangeListener((b,on)->{p.edit().putBoolean("glassBars",on).apply();open(12);});
  line(prefs,0);setting(prefs,"Haptic feedback","Subtle vibration on taps",p.getBoolean("haptics",true)).setOnCheckedChangeListener((b,on)->{p.edit().putBoolean("haptics",on).apply();open(12);});
 }
 private static final int NEWS=14, TERMS=15, LICENSES=16, FEEDBACK=17, LEARNED=18;
 int supportOrigin=13,feedbackTopic;
 boolean fullPolicy;
 EditText feedbackText;
 Switch includeInfo;
 android.content.pm.PackageInfo appVersion(){
  try{return getPackageManager().getPackageInfo(getPackageName(),0);}
  catch(android.content.pm.PackageManager.NameNotFoundException e){throw new IllegalStateException(e);}
 }
 void about(){
  android.content.pm.PackageInfo version=appVersion();
  LinearLayout brand=card();brand.setGravity(Gravity.CENTER_HORIZONTAL);gap(brand,18);
  ImageView logo=new ImageView(this);logo.setImageResource(R.mipmap.launcher);brand.addView(logo,lp(dp(68),dp(68)));
  gap(brand,9);screenTitle(brand,"Bolvi",23);gap(brand,8);
  txt(brand,"Your replies, in your style",14,MUTED,false);gap(brand,10);
  TextView build=pill(brand,"Version "+version.versionName+" (Build "+version.getLongVersionCode()+")",MUTED,subtle());
  build.setTypeface(mono);build.setTextSize(12);gap(brand,18);
  cap("Resources & legal");LinearLayout list=card();
  menu(list,"spark","What’s new in v"+version.versionName,"",0,0,v->open(NEWS));
  line(list,0);menu(list,"document","Terms & privacy policy","",0,0,v->open(TERMS));
  line(list,0);menu(list,"code","Open-source licenses","",0,0,v->open(LICENSES));
  line(list,0);menu(list,"mail","Send feedback","",0,0,v->open(FEEDBACK));
  gap(box,22);TextView credit=txt(box,"Build with ❤️ by Adarsh Paswan",14,MUTED,true);full(credit);credit.setGravity(Gravity.CENTER);
  full(button(box,CONTACT,blue(),0,v->launch(new Intent(Intent.ACTION_SENDTO,android.net.Uri.parse("mailto:"+CONTACT)))));
 }
 LinearLayout releaseGroup(String version,String label,boolean current){
  LinearLayout bar=layout(box,true);
  TextView number=txt(bar,"Version "+version,13,current?blue():MUTED,true);number.setTypeface(mono);weight(number);
  txt(bar,label,13,MUTED,true);gap(box,9);return card();
 }
 void releaseItem(LinearLayout parent,String icon,String title,String text){
  LinearLayout row=layout(parent,true);row.setGravity(Gravity.TOP);row.setPadding(0,dp(13),0,dp(13));
  glyph(row,icon,blue(),SOFT,40);gap(row,12);LinearLayout copy=layout(row,false);weight(copy);
  txt(copy,title,17,INK,true);gap(copy,5);txt(copy,text,14,MUTED,false);
 }
 void whatsNew(){
  LinearLayout current=releaseGroup(appVersion().versionName,"Installed",true);
  releaseItem(current,"spark","Optional AI label","Turn on AI label in Settings to prefix new replies with AI · across all connected apps.");
  gap(box,18);current=releaseGroup("2.1.8","Earlier release",false);
  releaseItem(current,"memory","Learned details","Open View learned details in Chat memory for a full page of profile hints, message counts and chat tones.");
  gap(box,18);current=releaseGroup("2.1.6","Earlier release",false);
  releaseItem(current,"messages","Reply details","Tap a reply to open its details in the center of the screen. Contact controls now have their own confirmation.");
  gap(box,18);current=releaseGroup("2.1.5","Earlier release",false);
  releaseItem(current,"messages","View sent replies","Tap View reply on Home or in Activity to read a new outgoing reply. Manage saved replies in Settings under Privacy.");
  gap(box,18);current=releaseGroup("2.1.4","Earlier release",false);
  releaseItem(current,"bolt","More replies per minute","Bolvi can start up to "+Rules.REPLY_ATTEMPTS_PER_MINUTE+" replies per minute across all apps, up from 5. Gemini quotas and contact cooldowns still apply.");
  line(current,0);
  releaseItem(current,"spark","A new support hub","Find release notes, privacy information, licenses and feedback in About.");
  line(current,0);releaseItem(current,"mail","Feedback by topic","Report a bug, suggest an idea or tell us how a reply felt. Choose whether to include app and Android versions.");
  line(current,0);releaseItem(current,"document","Privacy at a glance","Read a short summary or open the full policy for details on data and controls.");
  gap(box,18);LinearLayout previous=releaseGroup("2.1.3","Earlier release",false);
  info(previous,"View your saved profile","Check your details without opening a form. Tap Edit profile to make changes.");
  gap(box,18);LinearLayout earlier=releaseGroup("2.1.2","Earlier release",false);
  info(earlier,"App icons & themes","Recognize connected apps by their icons. Change the theme in Settings under Appearance.");
 }
 void terms(){
  LinearLayout bar=layout(box,true);weight(txt(bar,fullPolicy?"Full privacy policy":"Privacy summary",14,MUTED,true));
  TextView toggle=button(bar,fullPolicy?"Summary":"Full policy",blue(),SOFT,v->{fullPolicy=!fullPolicy;open(TERMS);});
  toggle.setBackground(shape(SOFT,24));
  String[] headings=fullPolicy?new String[]{"Who runs Bolvi","Notification access","Gemini","Chat memory","Activity","Contact controls","Drafts","Replies","Feedback","Your choices"}:
   new String[]{"Notification access & local filtering","AI reply generation","Your controls & terms"};
  String[] body=fullPolicy?Policy.TEXT:new String[]{
   "Android notification access lets Bolvi see notifications across apps. Bolvi filters them on this phone and skips groups, excluded contacts and detected sensitive alerts.",
   "Bolvi sends eligible messages and style settings to Google Gemini using your key. Optional memory can include up to 10 previous messages from the same chat.",
   "Pause replies on Home. Manage your profile, key, memory and consent in Settings. Follow each messaging platform’s rules and review important replies."};
  for(int i=0;i<body.length;i++){
   gap(box,15);LinearLayout section=card();gap(section,12);txt(section,(i+1)+". "+headings[i],16,INK,true);
   gap(section,10);txt(section,body[i],15,MUTED,false).setLineSpacing(dp(4),1);gap(section,12);
  }
  gap(box,16);full(button(box,"Google Gemini terms  ↗",blue(),WHITE,v->launch(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://ai.google.dev/gemini-api/terms")))));
 }
 void licenses(){
  txt(box,"Bolvi uses these open-source typefaces. Tap a font to read its license.",15,MUTED,false);gap(box,16);
  LinearLayout list=card();
  String[] fonts={"Afacad Flux","Instrument Sans","Source Code Pro"},uses={"Headings & tabs","Interface text","Versions & metrics"};
  int[] resources={R.raw.afacadflux_license,R.raw.instrumentsans_license,R.raw.sourcecodepro_license};
  for(int i=0;i<fonts.length;i++){
   int index=i;if(i>0)line(list,0);
   LinearLayout row=info(list,fonts[i],uses[i]);gap(row,6);
   TextView badge=pill(row,"OFL-1.1",INK,subtle());badge.setTypeface(mono);badge.setTextSize(12);
   press(row,v->{
    try(java.util.Scanner s=new java.util.Scanner(getResources().openRawResource(resources[index]),"UTF-8")){
     new AlertDialog.Builder(this).setTitle(fonts[index]).setMessage(s.useDelimiter("\\A").next()).setPositiveButton("Close",null).show();
    }catch(Exception e){toast("License unavailable");}
   });
  }
  note("These licenses cover the fonts. Bolvi itself is proprietary software by Adarsh Paswan.");
 }
 void feedback(){
  String[] topics={"Reply quality","Bug report","Feature idea","Other"};
  feedbackTopic=restoreDraft==null?0:restoreDraft.getInt("feedbackTopic");
  txt(box,"Topic",13,MUTED,true);gap(box,4);chipsRow(box,topics,feedbackTopic,i->feedbackTopic=i);
  gap(box,12);LinearLayout panel=card();gap(panel,10);txt(panel,"Tell us what’s working or what feels off",13,MUTED,true);gap(panel,6);
  EditText message=feedbackText=new EditText(this);message.setHint("Describe your experience with Bolvi…");message.setContentDescription("Feedback message");
  message.setTextSize(15);message.setTypeface(regular);message.setTextColor(INK);message.setHintTextColor(MUTED);
  message.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
  message.setSaveEnabled(false);message.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
  message.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
  message.setGravity(Gravity.TOP|Gravity.START);message.setMinHeight(dp(128));message.setPadding(dp(12),dp(11),dp(12),dp(11));
  GradientDrawable surface=shape(subtle(),12);surface.setStroke(1,DIV);message.setBackground(surface);
  message.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(1000)});
  panel.addView(message,lp(-1,-2));gap(panel,10);
  if(restoreDraft!=null&&restoreDraft.containsKey("feedbackDraft"))try{message.setText(Vault.open(restoreDraft.getString("feedbackDraft")));}catch(Exception e){toast("Could not restore feedback");}
  String details="Bolvi v"+appVersion().versionName+" · Android "+Build.VERSION.RELEASE;
  gap(box,16);includeInfo=setting(card(),"Include device & app info",details,restoreDraft!=null&&restoreDraft.getBoolean("includeInfo"));
  gap(box,16);full(button(box,"Send feedback",Color.WHITE,PURPLE,v->{
   String text=message.getText().toString().trim();
   if(text.isEmpty()){message.requestFocus();message.setError("Describe your feedback first");return;}
   String subject="Bolvi feedback — "+topics[feedbackTopic];
   if(includeInfo.isChecked())text+="\n\n"+details;
   Intent draft=new Intent(Intent.ACTION_SENDTO,android.net.Uri.parse("mailto:"+CONTACT+"?subject="+android.net.Uri.encode(subject)+"&body="+android.net.Uri.encode(text)));
   try{startActivity(draft);}catch(android.content.ActivityNotFoundException e){toast("No email app found. Contact "+CONTACT);}
  }));
  note("Review and send in your email app. No chat is attached. Leave out private messages and API keys.");
  gap(box,10);full(button(box,"Report an AI reply",blue(),WHITE,v->report()));
 }
 void cap(String title){
  gap(box,18);TextView t=txt(box,title,13,MUTED,true);t.setPadding(dp(4),0,0,0);t.setLetterSpacing(.025f);gap(box,9);
 }
 TextView pill(LinearLayout row,String text,int fg,int bg){
  TextView t=txt(row,text,13,fg,true);t.setBackground(shape(bg,18));t.setPadding(dp(10),dp(5),dp(10),dp(5));return t;
 }
 TextView menu(LinearLayout list,String symbol,String name,String detail,int color,int bg,View.OnClickListener fn){
  LinearLayout r=layout(list,true);r.setPadding(0,dp(8),0,dp(8));glyph(r,symbol,blue(),0,30);gap(r,8);
  boolean stack=getResources().getConfiguration().fontScale>1.18f||getResources().getConfiguration().screenWidthDp<350;
  LinearLayout copy=layout(r,!stack);weight(copy);
  TextView label=txt(copy,name,16,INK,false);
  if(!stack)weight(label);
  TextView sub=txt(copy,detail,14,MUTED,false);
  if(!stack){sub.setMaxWidth((int)(getResources().getDisplayMetrics().widthPixels*.33));sub.setGravity(Gravity.END);}
  glyph(r,"next",MUTED,0,22);
  r.setBackground(new RippleDrawable(ColorStateList.valueOf(0x156a49ef),null,shape(WHITE,14)));
  r.setMinimumHeight(dp(56));press(r,fn);return sub;
 }
 LinearLayout checklist,draftBox;
 String[] appearances={"System","Light","Dark"};
 String mode(){return Controls.approve(p)?"Approve before send":"Full auto";}
 String clock(int mins){return String.format(Locale.ROOT,"%02d:%02d",mins/60,mins%60);}
 String hours(){return p.getInt("days",-1)<0?"Always":clock(p.getInt("from",540))+" – "+clock(p.getInt("to",1080));}
 void pick(String title,String[] values,int current,java.util.function.IntConsumer chosen){
  new AlertDialog.Builder(this).setTitle(title).setSingleChoiceItems(values,current,(d,i)->{d.dismiss();chosen.accept(i);}).setNegativeButton("Cancel",null).show();
 }
 void confirm(String title,String message,String action,Runnable yes){
  AlertDialog dlg=new AlertDialog.Builder(this).setTitle(title).setMessage(message).setNegativeButton("Cancel",null).setPositiveButton(action,(d,w)->yes.run()).create();
  dlg.show();dlg.getButton(-1).setTextColor(DANGER);
  Window w=dlg.getWindow();w.setGravity(Gravity.BOTTOM);w.setBackgroundDrawable(shape(WHITE,24));w.setLayout(-1,-2);
 }
 void changeMode(){
  Dialog sheet=new Dialog(this);sheet.requestWindowFeature(Window.FEATURE_NO_TITLE);
  Window w=sheet.getWindow();w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));w.setGravity(Gravity.BOTTOM);w.setDimAmount(.38f);
  ScrollView scroller=new ScrollView(this);
  LinearLayout body=new LinearLayout(this);body.setOrientation(1);
  body.setPadding(dp(20),dp(12),dp(20),dp(24));body.setBackground(shape(dark?0xff151517:0xfff4f4f8,24));scroller.addView(body);
  LinearLayout handle=layout(body,true);handle.setGravity(Gravity.CENTER);
  View grip=new View(this);grip.setBackground(shape(DIV,6));handle.addView(grip,lp(dp(42),dp(4)));
  gap(body,18);txt(body,"Reply mode",23,INK,true);gap(body,6);
  txt(body,"Choose how Bolvi handles incoming messages",14,MUTED,false);gap(body,16);
  int[] selected={Controls.approve(p)?1:0};LinearLayout[] rows=new LinearLayout[2];TextView[] checks=new TextView[2];
  Runnable update=()->{
   for(int j=0;j<2;j++){
    boolean active=selected[0]==j;GradientDrawable bg=shape(WHITE,20);bg.setStroke(dp(active?2:1),active?PURPLE:DIV);
    rows[j].setBackground(bg);rows[j].setSelected(active);
    checks[j].setText(active?"✓":"");checks[j].setTextColor(Color.WHITE);
    GradientDrawable border=shape(active?blue():0,22);if(!active)border.setStroke(dp(2),DIV);checks[j].setBackground(border);
   }
  };
  for(int j=0;j<2;j++){
   int k=j;LinearLayout row=rows[j]=layout(body,true);row.setPadding(dp(16),dp(18),dp(16),dp(18));
   glyph(row,j==0?"bolt":"messages",blue(),SOFT,40);gap(row,12);
   LinearLayout copy=layout(row,false);weight(copy);txt(copy,j==0?"Full auto":"Approve before send",16,INK,true);gap(copy,5);
   txt(copy,j==0?"Send eligible replies automatically without review.":"Review a draft on Home or in a notification before sending.",14,MUTED,false);
   gap(row,8);checks[j]=txt(row,"",14,INK,true);checks[j].setLayoutParams(lp(dp(23),dp(23)));checks[j].setGravity(Gravity.CENTER);
   press(row,v->{selected[0]=k;update.run();});gap(body,12);
  }
  update.run();gap(body,10);
  full(button(body,"Save reply mode",Color.WHITE,blue(),v->{
   int i=selected[0];sheet.dismiss();
   if(i==0&&Controls.approve(p))confirm("Switch to full auto?","New replies will be sent without review. Pending drafts will close.","Use full auto",()->{Controls.edit(p).putBoolean("approve",false).apply();open(1);});
   if(i==1){
    if(!Controls.approve(p))Controls.edit(p).putBoolean("approve",true).apply();
    open(1);
    if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},61);
    else if(!Drafts.enabled(this))toast("Notifications off. Review drafts on Home.");
   }
  }));
  sheet.setContentView(scroller);sheet.setCanceledOnTouchOutside(true);
  w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);sheet.show();w.setLayout(-1,-2);
  if(motion()){body.setTranslationY(dp(90));body.animate().translationY(0).setDuration(220);}
 }
 public void onRequestPermissionsResult(int code,String[] permissions,int[] grants){
  super.onRequestPermissionsResult(code,permissions,grants);
  if(code==61){if(!Drafts.enabled(this))toast("Review drafts on Home. Notifications are off.");open(page);}
 }
 int[] scheduleValues;CheckBox[] scheduleChecks;Switch activeHours,batch;int between,manualDraft;
 void cooldown(){
  int[] minutes={0,1,5,15,60};String[] titles={"Instant (No cooldown)","1 minute","5 minutes","15 minutes","1 hour"};
  between=restoreDraft==null?p.getInt("between",0):restoreDraft.getInt("between",0);
  int selected=0;for(int i=0;i<minutes.length;i++)if(minutes[i]==between)selected=i;
  TextView title=overview("clock",selected==0?"No extra delay":titles[selected]+" between replies","Space out replies per contact.");
  cap("Wait duration per contact");
  options(titles,new String[]{"","","Recommended","",""},selected,i->{between=minutes[i];title.setText(i==0?"No extra delay":titles[i]+" between replies");});
  gap(box,12);LinearLayout controls=card();
  batch=setting(controls,"Batch rapid messages","Wait 8 seconds before drafting",restoreDraft==null?p.getBoolean("batch",false):restoreDraft.getBoolean("batch"));
  line(controls,0);manualDraft=restoreDraft==null?p.getInt("cool",0):restoreDraft.getInt("manualDraft");
  String[] choices={"Off","15 minutes","30 minutes","60 minutes"};
  TextView[] value=new TextView[1];value[0]=menu(controls,"clock","After my reply",manualDraft==0?"Off":manualDraft+" min",0,0,v->pick("After a manual reply visible in notifications",choices,manualDraft==0?0:manualDraft==15?1:manualDraft==30?2:3,i->{
   manualDraft=new int[]{0,15,30,60}[i];value[0].setText(choices[i]);
  }));
  gap(box,12);full(button(box,"Save cooldown",Color.WHITE,PURPLE,v->{
   Controls.edit(p).putInt("cool",manualDraft).putInt("between",between).putBoolean("batch",batch.isChecked()).apply();open(1);
  }));
 }
 void schedule(){
  int days=restoreDraft!=null?restoreDraft.getInt("dayDraft",p.getInt("days",-1)):p.getInt("days",-1);
  activeHours=setting(card(),"Active hours schedule","Only auto-reply during selected hours",restoreDraft==null?days>=0:restoreDraft.getBoolean("activeHours"));
  cap("Time window");LinearLayout times=layout(box,true);
  int[] values=scheduleValues=restoreDraft!=null&&restoreDraft.containsKey("timeDraft")?restoreDraft.getIntArray("timeDraft"):new int[]{p.getInt("from",540),p.getInt("to",1080)};
  for(int i=0;i<2;i++){
   int k=i;if(i>0)gap(times,12);
   LinearLayout tile=layout(times,false);weight(tile);tile.setBackground(shape(WHITE,20));tile.setPadding(dp(16),dp(16),dp(16),dp(16));
   txt(tile,k==0?"Starts at":"Ends at",13,MUTED,true);gap(tile,6);
   TextView field=txt(tile,prettyTime(values[k]),21,INK,true);
   press(tile,v->new TimePickerDialog(this,(d,h,m)->{values[k]=h*60+m;field.setText(prettyTime(values[k]));activeHours.setChecked(true);},values[k]/60,values[k]%60,android.text.format.DateFormat.is24HourFormat(this)).show());
  }
  cap("Active days");LinearLayout panel=card();gap(panel,10);LinearLayout week=layout(panel,true);week.setGravity(Gravity.CENTER);
  CheckBox[] checks=scheduleChecks=new CheckBox[7];
  String[] names={"Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"};
  TextView summary=txt(panel,"",14,MUTED,false);summary.setPadding(0,dp(12),0,dp(10));
  Runnable describe=()->{int n=0;for(CheckBox b:checks)if(b.isChecked())n++;
   summary.setText(!activeHours.isChecked()?"Schedule off · No time restrictions":n==7?"Every day · Local time":n==5&&!checks[5].isChecked()&&!checks[6].isChecked()?"Weekdays only · Paused on weekends":n+" active days · Local time");};
  for(int j=0;j<7;j++){
   CheckBox b=checks[j]=new CheckBox(this);b.setButtonDrawable(null);b.setText(names[j].substring(0,1));b.setContentDescription(names[j]);b.setGravity(Gravity.CENTER);
   b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(0,0,0,0);b.setTextSize(13);b.setTypeface(medium);b.setChecked((days&(1<<j))!=0);
   int size=Math.max(24,Math.min(40,(getResources().getConfiguration().screenWidthDp-100)/7));
   if(j>0)gap(week,4);week.addView(b,lp(dp(size),dp(size)));dayStyle(b);
   b.setOnCheckedChangeListener((v,on)->{dayStyle(b);activeHours.setChecked(true);describe.run();});
  }
  activeHours.setOnCheckedChangeListener((v,on)->describe.run());describe.run();
  gap(box,16);info(card(),"Outside active hours","Replies pause without queuing. Overnight windows belong to the day they start.");
  gap(box,16);full(button(box,"Save schedule",Color.WHITE,PURPLE,v->{
   int mask=0;for(int j=0;j<7;j++)if(checks[j].isChecked())mask|=1<<j;
   if(activeHours.isChecked()&&(mask==0||values[0]==values[1])){toast("Select days and two different times");return;}
   Controls.edit(p).putInt("days",activeHours.isChecked()?mask:-1).putInt("from",values[0]).putInt("to",values[1]).apply();open(1);
  }));
 }
 String prettyTime(int t){return android.text.format.DateFormat.is24HourFormat(this)?clock(t):java.time.LocalTime.of(t/60,t%60).format(java.time.format.DateTimeFormatter.ofPattern("h:mm a",Locale.US));}
 void dayStyle(CheckBox b){
  boolean on=b.isChecked();GradientDrawable shape=shape(on?blue():subtle(),40);if(!on)shape.setStroke(1,DIV);b.setBackground(shape);b.setTextColor(on?Color.WHITE:MUTED);
 }
 String contactLabel(String id){
  try{return Vault.open(p.getString("who."+id,""))+(id.length()>=8?" · "+id.substring(2,8):"");}catch(Exception e){return "Unavailable contact";}
 }
 void exclude(String id){
  if(!p.contains("who."+id)){toast("No stable recent identity available");return;}
  boolean blocked=p.getBoolean("block."+id,false);
  LinearLayout content=popupContent();
  glyph(content,"profile",blocked?blue():DANGER,blocked?SOFT:pink(),46);
  gap(content,12);centerLabel(content,blocked?"Allow this contact?":"Exclude this contact?",22,INK,true);
  gap(content,8);centerLabel(content,contactLabel(id),15,INK,true);
  gap(content,10);centerLabel(content,blocked?"Bolvi can reply again when your other settings allow it.":"Bolvi will skip this chat. You can allow it again in Excluded contacts.",14,MUTED,false);
  showPopup(content,"Cancel",blocked?"Allow":"Exclude",blocked?blue():DANGER,()->{
   if(!p.contains("who."+id)){toast("Contact unavailable");return;}
   Controls.edit(p).putBoolean("block."+id,!blocked).apply();
   if(page==9)open(9);else recent();
   toast(blocked?"Contact allowed":"Contact excluded");
  });
 }
 void watch(EditText field,Runnable update){
  field.addTextChangedListener(new android.text.TextWatcher(){
   public void beforeTextChanged(CharSequence s,int a,int b,int c){}
   public void onTextChanged(CharSequence s,int a,int b,int c){update.run();}
   public void afterTextChanged(android.text.Editable e){}
  });
 }
 void contacts(){
  EditText search=new EditText(this);search.setHint("Search excluded people…");search.setContentDescription("Search excluded people");
  search.setSingleLine();search.setTextSize(15);search.setTypeface(regular);search.setTextColor(INK);search.setHintTextColor(MUTED);
  search.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);search.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
  search.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING|android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
  LinearLayout input=layout(box,true);input.setBackground(shape(WHITE,14));input.setPadding(dp(10),0,dp(10),0);
  glyph(input,"search",MUTED,0,30);search.setBackground(null);search.setPadding(dp(4),0,0,0);input.addView(search,new LinearLayout.LayoutParams(0,dp(48),1));
  gap(box,16);LinearLayout bar=layout(box,true);weight(txt(bar,"Paused for auto-reply",13,MUTED,true));TextView count=txt(bar,"",13,MUTED,true);gap(box,8);
  LinearLayout list=card();List<String> recent=new ArrayList<>(),labels=new ArrayList<>();
  List<View> rows=new ArrayList<>();List<String> names=new ArrayList<>();
  for(String id:Controls.ids(p)){
   String label=contactLabel(id);
   if(!p.getBoolean("block."+id,false)){recent.add(id);labels.add(label);continue;}
   int a=label.indexOf(" · "),b=label.lastIndexOf(" · ");String name=b>a?label.substring(a+3,b):label;
   LinearLayout item=layout(list,false);rows.add(item);names.add(label.toLowerCase(Locale.ROOT));line(item,0);
   LinearLayout row=layout(item,true);row.setPadding(0,dp(12),0,dp(12));
   TextView face=txt(row,initials(name),15,blue(),true);face.setBackground(shape(SOFT,24));face.setGravity(Gravity.CENTER);face.setLayoutParams(lp(dp(40),dp(40)));gap(row,12);
   LinearLayout copy=layout(row,false);weight(copy);txt(copy,name,16,INK,true);gap(copy,3);txt(copy,b>a?label.substring(0,a)+label.substring(b):"Saved contact",13,MUTED,false);
   TextView remove=pill(row,"Remove",INK,subtle());remove.setMinHeight(dp(36));remove.setGravity(Gravity.CENTER);press(remove,v->exclude(id));
  }
  TextView empty=txt(list,"",15,MUTED,false);empty.setPadding(0,dp(14),0,dp(14));
  Runnable filterList=()->{
   String query=search.getText().toString().trim().toLowerCase(Locale.ROOT);int n=0;
   for(int i=0;i<rows.size();i++){
    boolean show=names.get(i).contains(query);LinearLayout item=(LinearLayout)rows.get(i);
    item.setVisibility(show?View.VISIBLE:View.GONE);item.getChildAt(0).setVisibility(n==0?View.GONE:View.VISIBLE);if(show)n++;
   }
   empty.setText(rows.isEmpty()?"No excluded contacts":"No matches");empty.setVisibility(n==0?View.VISIBLE:View.GONE);count.setText(n==1?"1 contact":n+" contacts");
  };watch(search,filterList);filterList.run();
  gap(box,16);pill(info(card(),"Exclude all group chats","Only reply to 1-on-1 messages"),"Always on",blue(),SOFT);
  gap(box,16);full(button(box,"＋  Add contact",Color.WHITE,PURPLE,v->{
   if(recent.isEmpty()){toast("No eligible recent chats yet");return;}
   new AlertDialog.Builder(this).setTitle("Recent contacts").setItems(labels.toArray(new String[0]),(d,i)->exclude(recent.get(i))).setNegativeButton("Cancel",null).show();
  }));
  note("Only recent chats with a stable ID appear. If WhatsApp omits the account ID, exclusions can apply across accounts in this Android profile. Changed IDs may look like new contacts.");
 }
 void drawDrafts(){
  if(page!=0||draftBox==null)return;
  draftBox.removeAllViews();
  if(!Controls.approve(p))return;
  if(!Drafts.enabled(this)){gap(draftBox,12);txt(draftBox,"Notifications off · Review drafts here",14,WARNING,true);}
  if(Drafts.pending.isEmpty())return;
  gap(draftBox,16);txt(draftBox,"Pending drafts",20,INK,true);
  for(Drafts.Draft d:Drafts.pending.values()){
   gap(draftBox,10);LinearLayout c=layout(draftBox,false);c.setBackground(shape(WHITE,20));c.setPadding(dp(16),dp(16),dp(16),dp(8));
   txt(c,d.title,17,INK,true);gap(c,4);txt(c,Channels.names[d.ch]+" · Valid for 10 minutes",13,MUTED,false);gap(c,12);
   chatBubble(c,false).setText(d.text);chatBubble(c,true).setText(d.answer);
   LinearLayout row=layout(c,true);
   weight(button(row,"Skip",DANGER,WHITE,v->Drafts.decide(this,d.token,false)));
   weight(button(row,"Send",Color.WHITE,PURPLE,v->Drafts.decide(this,d.token,true)));
  }
 }
 void setup(boolean saved,boolean selected){
  checklist.removeAllViews();
  if(saved&&selected&&access()&&p.getBoolean("consent",false))return;
  gap(checklist,16);LinearLayout card=layout(checklist,false);card.setBackground(shape(WHITE,20));card.setPadding(dp(16),dp(14),dp(16),dp(6));
  txt(card,"Finish setup",19,INK,true);
  if(!saved)full(button(card,"Connect Gemini",PURPLE,WHITE,v->open(3)));
  if(!p.getBoolean("consent",false))full(button(card,"Review consent",PURPLE,WHITE,v->consent()));
  if(!access())full(button(card,"Allow notification access",PURPLE,WHITE,v->consent()));
  if(!selected)full(button(card,"Choose an app below",PURPLE,WHITE,v->viewport.smoothScrollTo(0,checklist.getBottom())));
 }
 void settingsHome(){
  int excluded=0;for(String id:Controls.ids(p))if(p.getBoolean("block."+id,false))excluded++;
  LinearLayout hero=card(),identity=layout(hero,true);
  identity.setPadding(0,dp(10),0,dp(10));
  String nickname="";
  try{nickname=OwnerProfile.read(p).optString("name");}catch(Exception ignored){}
  avatar=txt(identity,"",22,Color.WHITE,true);avatar.setBackground(shape(0xff005bc1,28));avatar.setGravity(Gravity.CENTER);avatar.setLayoutParams(lp(dp(56),dp(56)));updateAvatar(nickname);gap(identity,14);
  LinearLayout summary=layout(identity,false);weight(summary);
  txt(summary,nickname.isEmpty()?"My profile":nickname,21,INK,true);gap(summary,4);
  txt(summary,p.contains(OwnerProfile.KEY)?"My profile · Tone & language":"Personalize your replies",14,MUTED,false);
  glyph(identity,"next",0xffaaaab3,0,24);identity.setOnClickListener(v->open(5));
  identity.setBackground(new RippleDrawable(ColorStateList.valueOf(0x160078ff),null,shape(WHITE,16)));
  cap("Auto-reply behavior");LinearLayout rules=card();
  menu(rules,"settings","Reply mode",mode()+(Controls.approve(p)&&!Drafts.enabled(this)?" · In-app only":""),PURPLE,SOFT,v->changeMode());
  line(rules,0);
  setting(rules,"AI label","Add “"+ReplyText.LABEL+"” before new replies in all apps.",p.getBoolean(ReplyText.LABEL_PREF,false))
   .setOnCheckedChangeListener((button,on)->p.edit().putBoolean(ReplyText.LABEL_PREF,on).apply());
  line(rules,0);
  menu(rules,"profile","Excluded contacts",excluded+(excluded==1?" contact":" contacts"),0xffe35344,SOFT,v->open(9));
  int cool=p.getInt("cool",0),wait=p.getInt("between",0);
  line(rules,46);menu(rules,"clock","Cooldown",wait>0?wait+" min":cool>0?cool+" min after you":p.getBoolean("batch",false)?"Batching":"Off",0,0,v->open(11));
  line(rules,46);menu(rules,"calendar","Schedule",hours(),0xff5856d6,SOFT,v->open(8));

  cap("Personalization & AI");LinearLayout c=card();
  keyStatus=menu(c,"key","Gemini connection","",PURPLE,SOFT,v->open(3));
  line(c,46);memoryStatus=menu(c,"memory","Chat memory","",0xff5856d6,SOFT,v->open(4));
  cap("App");LinearLayout app=card();
  int style=p.getInt("appearance",0);
  menu(app,"gear","Appearance",appearances[style],0xff595967,SOFT,v->open(12));
  line(app,46);accessStatus=menu(app,"bell","Notification access","",0xffff453a,SOFT,v->consent());
  line(app,46);menu(app,"clock","Reply history","Filter by app or result",PURPLE,SOFT,v->history());
  cap("Support");LinearLayout logs=card();
  menu(logs,"mail","Send feedback","Ideas & issues",0,0,v->open(FEEDBACK));
  line(logs,46);menu(logs,"lock","Privacy","Policy and data controls",0xff168a70,SOFT,v->open(6));
  line(logs,46);menu(logs,"home","About Bolvi","Resources & legal",PURPLE,SOFT,v->open(13));
  gap(box,19);LinearLayout privacy=layout(box,true);glyph(privacy,"lock",MUTED,0,30);gap(privacy,5);
  weight(txt(privacy,"Enabled apps share eligible personal messages with Gemini. Group chats are skipped.",14,MUTED,false));
  gap(box,22);TextView credit=txt(box,"Build with ❤️ by Adarsh Paswan",14,MUTED,true);full(credit);credit.setGravity(Gravity.CENTER);
 }
 void history(){historySource=page>=3&&page!=7?1:page;filter=-1;appFilter=-1;limit=20;open(2);}
 boolean week=true;
 void historyPage(){
  events=layout(box,false);
 }
 void chips(LinearLayout panel){
  LinearLayout row=layout(panel,true);row.setPadding(dp(4),dp(4),dp(4),dp(4));row.setBackground(shape(SEG,40));
  for(int k:new int[]{-1,1,0,2}){
   boolean chosen=appFilter==k;
   TextView b=button(row,k<0?"All":apps[k],INK,chosen?WHITE:0,v->{appFilter=k;limit=20;recent();viewport.scrollTo(0,0);});
   weight(b);b.setPadding(dp(2),0,dp(2),0);b.setMinHeight(dp(44));b.setSelected(chosen);
   b.setSingleLine();b.setMinHeight(dp(42));b.setAutoSizeTextTypeUniformWithConfiguration(10,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);
   if(chosen){b.setBackground(shape(WHITE,28));b.setElevation(dp(1));}else b.setTypeface(regular);
  }
  gap(panel,16);
 }
 void metrics(LinearLayout panel,List<ActivityLog.Item> all){
  int[] counts=new int[3];int total=0;
  for(ActivityLog.Item item:all)if(item.kind==0&&(appFilter<0||item.app==appFilter)){counts[item.app]++;total++;}
  int sum=total;int[] colors={GREEN,PURPLE,dark?0xff9cb7ff:0xff82aaff};
  LinearLayout summary=layout(panel,false);summary.setBackground(shape(WHITE,20));summary.setGravity(Gravity.CENTER_HORIZONTAL);
  if(!dark)summary.setElevation(dp(1));summary.setPadding(dp(14),dp(18),dp(14),dp(16));
  LinearLayout ring=new LinearLayout(this){
   final Paint brush=new Paint(1);
   protected void onDraw(Canvas c){
    float x=getWidth()/2f,y=getHeight()/2f,r=x-dp(11);
    brush.setStyle(Paint.Style.STROKE);brush.setStrokeWidth(dp(17));brush.setColor(SEG);
    c.drawCircle(x,y,r,brush);float start=-90;
    for(int k:new int[]{1,0,2})if(counts[k]>0){
     float angle=360f*counts[k]/sum;
     brush.setColor(colors[k]);c.drawArc(x-r,y-r,x+r,y+r,start,angle,false,brush);start+=angle;
    }
   }
  };
  ring.setOrientation(LinearLayout.VERTICAL);ring.setGravity(Gravity.CENTER);ring.setWillNotDraw(false);summary.addView(ring,lp(dp(158),dp(158)));
  txt(ring,""+sum,30,INK,true);txt(ring,"Total replies",12,MUTED,true);
  ring.setContentDescription(sum+" replies. Tap to filter by result");press(ring,v->resultPicker());
  if(motion()){ring.setScaleX(.88f);ring.setScaleY(.88f);ring.animate().scaleX(1).scaleY(1).setDuration(220);}
  gap(summary,18);LinearLayout keys=layout(summary,true);
  for(int k:new int[]{1,0,2}){
   if(k!=1)gap(keys,5);
   LinearLayout tile=layout(keys,false);weight(tile);tile.setBackground(shape(appFilter==k?SOFT:subtle(),12));tile.setGravity(Gravity.CENTER);tile.setPadding(dp(3),dp(8),dp(3),dp(8));
   LinearLayout title=layout(tile,true);title.setGravity(Gravity.CENTER);
   View dot=new View(this);dot.setBackground(shape(colors[k],4));title.addView(dot,lp(dp(8),dp(8)));gap(title,4);
   TextView label=txt(title,apps[k],12,MUTED,false);label.setSingleLine();label.setAutoSizeTextTypeUniformWithConfiguration(9,12,1,android.util.TypedValue.COMPLEX_UNIT_SP);
   gap(tile,4);txt(tile,""+counts[k],16,INK,true);
   press(tile,v->{appFilter=appFilter==k?-1:k;limit=20;recent();viewport.scrollTo(0,0);});
  }
  LinearLayout toolbar=layout(panel,true);
  TextView range=button(toolbar,week?"Last 7 days ▾":"All history ▾",blue(),0,v->pick("Time range",new String[]{"Last 7 days","All history"},week?0:1,i->{week=i==0;limit=20;recent();}));
  weight(range);range.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);range.setPadding(0,0,0,0);range.setTextSize(13);
  TextView result=button(toolbar,filter<0?"All results ▾":ActivityLog.labels[filter]+" ▾",blue(),0,v->resultPicker());result.setTextSize(13);
  if(appFilter!=-1||filter!=-1||!week){
   TextView reset=button(toolbar,"Reset",DANGER,0,v->clearFilters());reset.setTextSize(13);reset.setPadding(dp(4),0,dp(4),0);
  }
 }
 void clearFilters(){
  confirm("Reset filters?","Show all apps and results for the last seven days. Your history will be kept.","Reset",()->{week=true;filter=appFilter=-1;limit=20;recent();viewport.scrollTo(0,0);});
 }
 void resultPicker(){
  pick("Filter history",new String[]{"All results","Replied","Skipped","Errors","Working"},filter+1,i->{filter=i-1;limit=20;recent();});
 }
 String day(long at){
  Calendar cal=Calendar.getInstance();String fmt="dd MMM yyyy";
  String d=android.text.format.DateFormat.format(fmt,at).toString();
  if(d.equals(android.text.format.DateFormat.format(fmt,cal).toString()))return "Today";
  cal.add(Calendar.DATE,-1);return d.equals(android.text.format.DateFormat.format(fmt,cal).toString())?"Yesterday":d;
 }
 String relative(long time){
  long minutes=Math.max(0,(System.currentTimeMillis()-time)/60000);
  return minutes==0?"Now":minutes<60?minutes+"m ago":minutes<1440?minutes/60+"h ago":minutes/1440+"d ago";
 }
 LinearLayout popupContent(){
  LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
  body.setGravity(Gravity.CENTER_HORIZONTAL);body.setPadding(dp(20),dp(22),dp(20),dp(20));return body;
 }
 void centerLabel(LinearLayout body,String value,int size,int color,boolean bold){
  TextView label=txt(body,value,size,color,bold);label.setGravity(Gravity.CENTER);full(label);
 }
 void showPopup(LinearLayout body,String close,String action,int tint,Runnable confirmAction){
  Dialog dialog=new Dialog(this);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
  Window window=dialog.getWindow();window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));window.setGravity(Gravity.CENTER);
  window.setDimAmount(.42f);
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);
  panel.setBackground(shape(WHITE,26));panel.setClipToOutline(true);
  ScrollView scroll=new ScrollView(this){
   protected void onMeasure(int width,int height){
    int max=(int)(getResources().getDisplayMetrics().heightPixels*.62f);
    super.onMeasure(width,MeasureSpec.makeMeasureSpec(Math.min(max,MeasureSpec.getSize(height)),MeasureSpec.AT_MOST));
   }
  };
  scroll.addView(body);panel.addView(scroll,lp(-1,-2));line(panel,0);
  LinearLayout actions=layout(panel,true);actions.setBaselineAligned(false);
  TextView dismiss=button(actions,close,blue(),0,v->dialog.dismiss());weight(dismiss);dismiss.setMinHeight(dp(54));
  if(confirmAction!=null){
   View divider=new View(this);divider.setBackgroundColor(DIV);actions.addView(divider,lp(1,-1));
   TextView apply=button(actions,action,tint,0,v->{dialog.dismiss();confirmAction.run();});
   weight(apply);apply.setMinHeight(dp(54));
  }
  dialog.setContentView(panel);dialog.setCanceledOnTouchOutside(true);dialog.show();
  window.setLayout(Math.min(dp(352),getResources().getDisplayMetrics().widthPixels-dp(44)),-2);
  if(motion()){
   panel.setScaleX(.95f);panel.setScaleY(.95f);panel.setAlpha(.6f);
   panel.animate().scaleX(1).scaleY(1).alpha(1).setDuration(160).start();
  }
 }
 void viewReply(ActivityLog.Item item){
  boolean known=p.contains("who."+item.contact),blocked=p.getBoolean("block."+item.contact,false);
  LinearLayout content=popupContent();socialIcon(content,item.app,44);gap(content,10);
  String title=Channels.names[item.app];
  if(known)try{
   String label=Vault.open(p.getString("who."+item.contact,""));
   int split=label.indexOf(" · ");if(split>=0&&split+3<label.length())title=label.substring(split+3);
  }catch(Exception ignored){}
  centerLabel(content,title,23,INK,true);gap(content,4);
  centerLabel(content,(known?Channels.names[item.app]+" · ":"")+android.text.format.DateFormat.format("dd MMM, HH:mm",item.at),13,MUTED,false);
  gap(content,18);
  String answer=null;
  if(!item.sealedReply.isEmpty())try{answer=Vault.open(item.sealedReply);}catch(Exception ignored){}
  if(answer!=null){
   LinearLayout bubble=layout(content,false);bubble.setBackground(shape(SOFT,18));bubble.setPadding(dp(16),dp(13),dp(16),dp(15));
   txt(bubble,"Bolvi reply",13,blue(),true);gap(bubble,6);txt(bubble,answer,17,INK,false);
  }else{
   centerLabel(content,item.kind==0?"Reply text unavailable":ActivityLog.labels[item.kind],17,INK,true);gap(content,5);
   centerLabel(content,item.kind!=0?item.detail():item.sealedReply.isEmpty()?"No reply text was saved for this entry.":"This encrypted reply could not be opened.",14,MUTED,false);
  }
  if(item.kind==0){gap(content,14);centerLabel(content,"Passed to "+Channels.names[item.app]+". Check the chat for delivery.",13,MUTED,false);}
  showPopup(content,"Done",blocked?"Allow":"Exclude",blocked?blue():DANGER,known?()->exclude(item.contact):null);
 }
 void recent(){
  events.removeAllViews();
  List<ActivityLog.Item> all=new ArrayList<>(ActivityLog.load(p));
  LinearLayout panel=layout(events,false);
  if(page==2){
   dayTitle.setText(week?"Last 7 days":"Saved history");
   if(week){
    long cutoff=java.time.LocalDate.now().minusDays(6).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
    all.removeIf(item->item.at<cutoff);
   }
   chips(panel);metrics(panel,all);
  }else{
   int total=0;for(ActivityLog.Item item:all)if(item.kind==0&&day(item.at).equals("Today"))total++;
   dayCount.setText(total+(total==1?" reply today":" replies today"));
  }
  int visible=0,matched=0;
  String prev="";LinearLayout group=null;
  for(ActivityLog.Item item:all){
   if(page==2&&((filter!=-1&&item.kind!=filter)||(appFilter!=-1&&item.app!=appFilter)))continue;
   matched++;
   if(visible>=(page==2?limit:5))continue;
   String d=page==2?day(item.at):"Latest";
   if(!prev.equals(d)){
    if(page==2){if(visible>0)gap(panel,16);txt(panel,d,18,INK,true);gap(panel,9);}
    group=layout(panel,false);group.setBackground(shape(WHITE,20));group.setPadding(dp(16),0,dp(16),0);prev=d;
    if(!dark)group.setElevation(dp(1));
   }else line(group,0);
   LinearLayout r=layout(group,true);r.setPadding(0,dp(15),0,dp(15));
   LinearLayout center=layout(r,false);weight(center);
   LinearLayout name=layout(center,true);socialIcon(name,item.app,20);gap(name,7);weight(txt(name,apps[item.app],16,INK,true));
   String stamp=page==2?android.text.format.DateFormat.getTimeFormat(this).format(new Date(item.at)):relative(item.at);
   if(page==2)txt(name,stamp,12,MUTED,true).setTypeface(mono);
   else txt(name,"● "+ActivityLog.labels[item.kind],12,item.kind==0?GREEN:item.kind==3?blue():DANGER,true);
   gap(center,4);LinearLayout description=layout(center,true);
   boolean hasReply=!item.sealedReply.isEmpty();
   weight(txt(description,hasReply?"View reply":item.detail(),14,hasReply?blue():page==2&&item.kind==2?DANGER:MUTED,hasReply));
   if(page==0){gap(description,8);txt(description,stamp,12,MUTED,false);}
   if(item.kind==0||p.contains("who."+item.contact)){
    String action=hasReply?"View reply":item.kind==0?"Reply details":"Activity details";
    r.setContentDescription(apps[item.app]+" · "+action+" · "+stamp);
    press(r,v->viewReply(item));glyph(r,"next",hasReply?blue():MUTED,0,19);
   }
   visible++;
  }
  if(visible==0){
   LinearLayout empty=layout(panel,false);empty.setGravity(Gravity.CENTER_HORIZONTAL);empty.setPadding(dp(16),dp(18),dp(16),dp(18));empty.setBackground(shape(WHITE,18));
   glyph(empty,"activity",PURPLE,SOFT,46);gap(empty,10);
   txt(empty,all.isEmpty()?"No activity yet":"No matching activity",17,INK,true);gap(empty,5);
   TextView hint=txt(empty,all.isEmpty()?"Replies, skips and errors will appear here.":"Try another app or result.",14,MUTED,false);hint.setGravity(Gravity.CENTER);
   if(page==2&&(appFilter!=-1||filter!=-1||!week))button(empty,"Clear filters",blue(),0,v->clearFilters());
  }
  if(page==2){
    if(matched>visible){gap(panel,10);full(button(panel,"Show more",PURPLE,SOFT,v->{limit+=20;recent();}));}
   gap(panel,10);full(button(panel,"Report an AI reply",PURPLE,WHITE,v->report()));
   gap(panel,14);txt(panel,"Counts reflect up to 100 saved updates. Check the chat for delivery confirmation.",14,MUTED,false);
  }
 }
 void dashboard(){
  LinearLayout hero=layout(box,false);
  GradientDrawable grad=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff005bc1,0xff004493});
  grad.setCornerRadius(dp(20));hero.setBackground(grad);hero.setElevation(dp(7));hero.setOutlineSpotShadowColor(0xff005bc1);
  hero.setPadding(dp(20),dp(20),dp(20),dp(16));
  LinearLayout head=layout(hero,true),left=layout(head,false);weight(left);
  badge=pill(left,"",0xff111113,Color.WHITE);
  gap(left,9);heading=txt(left,"",22,Color.WHITE,true);
  View bubbles=new View(this){
   protected void onDraw(Canvas canvas){
    float scale=getWidth()/64f;canvas.scale(scale,scale);Paint paint=new Paint(1);
    paint.setColor(0x39ffffff);canvas.drawRoundRect(0,0,40,28,12,12,paint);
    paint.setColor(0xffedf3ff);canvas.drawRoundRect(16,20,56,48,12,12,paint);
    paint.setColor(0xff005bc1);for(int i=0;i<3;i++)canvas.drawCircle(28+8*i,34,2.6f,paint);
   }
  };
  head.addView(bubbles,lp(dp(64),dp(50)));
  gap(hero,5);desc=txt(hero,"",14,0xffeef5ff,false);
  gap(hero,12);LinearLayout bottom=layout(hero,true);
  dayCount=txt(bottom,"",13,Color.WHITE,true);weight(dayCount);gap(bottom,6);
  power=button(bottom,"",0xff111113,Color.WHITE,v->{
   if(!p.contains("sealed")){open(3);return;}
   if(!p.getBoolean("consent",false)||!access()){consent();return;}
   if(!p.getBoolean("personal",false)&&!Channels.enabled(p,0)&&!Channels.enabled(p,1)&&!Channels.enabled(p,2)){toast("Select a messaging app first");return;}
   boolean on=p.getBoolean("personal",false);
   if(on){p.edit().putBoolean("personal",false).putInt("mode",0).putLong("start",System.currentTimeMillis()).apply();return;}
   new AlertDialog.Builder(this).setTitle("Start "+mode()+"?").setMessage(Controls.approve(p)?"Eligible messages go to Gemini. Review drafts on Home before sending.":"Eligible messages from selected apps will go to Gemini and replies will be sent automatically. Tell recipients you use AI. Pause any other auto-reply apps first to avoid duplicates.").setNegativeButton("Cancel",null).setPositiveButton("Start",(d,w)->p.edit().putBoolean("personal",true).putInt("mode",2).putLong("start",System.currentTimeMillis()).apply()).show();
  });
  power.setTextSize(14);power.setMinWidth(dp(106));
  checklist=layout(box,false);gap(box,18);txt(box,"Connected apps",18,INK,true);gap(box,10);
  LinearLayout list=card();list.setPadding(dp(16),0,dp(16),0);
  for(int i:new int[]{1,0,2}){if(i!=1)line(list,0);channel(list,i);}
  draftBox=layout(box,false);
  gap(box,8);LinearLayout rec=layout(box,true);weight(txt(rec,"Recent updates",18,INK,true));
  button(rec,"See all",blue(),0,v->history());events=layout(box,false);
 }
 ImageView[] appTiles=new ImageView[3];
 void channel(LinearLayout list,int i){
  LinearLayout row=layout(list,true);row.setMinimumHeight(dp(72));row.setPadding(0,dp(10),0,dp(10));
  appTiles[i]=socialIcon(row,i,40);gap(row,12);
  LinearLayout labels=layout(row,false);weight(labels);txt(labels,i==2?Channels.names[i]:apps[i],16,INK,true);gap(labels,3);
  subtitles[i]=txt(labels,"",13,MUTED,false);
  Switch sw=iosSwitch(Channels.names[i]+" auto-reply");switches[i]=sw;
  row.addView(sw,lp(dp(52),dp(48)));
  sw.setOnCheckedChangeListener((v,checked)->{
   if(checked==Channels.enabled(p,i))return;
   if(p.getBoolean("haptics",true))sw.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);boolean yes=sw.isChecked();
   if(yes&&!available(i)){sw.setChecked(false);store(i);return;}
   p.edit().putBoolean("channel"+i,yes).putLong("since"+i,System.currentTimeMillis()).apply();
   if(yes)toast("Eligible personal messages go to Gemini");
  });
  row.setOnClickListener(v->{if(!available(i))store(i);else sw.performClick();});
 }
 void store(int i){launch(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://play.google.com/store/apps/details?id="+Channels.packages[i])));}

 TextView testButton,checkTitle,checkNote,checkTime,checkSpeed,changeButton,removeButton;
 ProgressBar testBusy;
 boolean testingKey;
 String checkSummary(){
  if(!p.contains("sealed"))return "Add a Gemini key";
  if(!p.contains("testedAt"))return "Key saved  ·  Run a test";
  return p.getBoolean("testedOk",false)?"Key saved  ·  Last test passed":"Key saved  ·  Check connection";
 }
 TextView detail(LinearLayout parent,String name,String value){
  LinearLayout row=layout(parent,true);row.setMinimumHeight(dp(48));
  weight(txt(row,name,16,INK,false));return txt(row,value,15,MUTED,false);
 }
 void connectionPage(){
  testingKey=false;
  LinearLayout hero=card();LinearLayout row=layout(hero,true);row.setPadding(0,dp(14),0,dp(14));
  glyph(row,"spark",blue(),SOFT,48);gap(row,12);LinearLayout model=layout(row,false);weight(model);
  txt(model,"Gemini 3.1 Flash-Lite",17,INK,true);gap(model,4);keyStatus=txt(model,"",13,MUTED,false);
  checkTitle=pill(row,"",GREEN,SOFT);checkTitle.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
  testBusy=new ProgressBar(this);testBusy.setIndeterminateTintList(ColorStateList.valueOf(PURPLE));row.addView(testBusy,lp(dp(22),dp(22)));
  checkNote=txt(hero,"",14,MUTED,false);checkNote.setPadding(0,0,0,dp(10));
  cap("Model & usage");LinearLayout stats=card();
  checkSpeed=detail(stats,"Last test latency","");line(stats,0);
  int replies=0;for(ActivityLog.Item item:ActivityLog.load(p))if(item.kind==0&&day(item.at).equals("Today"))replies++;
  detail(stats,"Today’s replies",String.valueOf(replies));line(stats,0);checkTime=detail(stats,"Last test","");
  checkSpeed.setTypeface(mono);checkTime.setTypeface(mono);
  gap(box,16);testButton=button(box,"Test connection",Color.WHITE,PURPLE,null);full(testButton);
  removeButton=button(box,"Disconnect Gemini",DANGER,pink(),v->removeKey());full(removeButton);
  LinearLayout.LayoutParams margin=lp(-1,-2);margin.topMargin=dp(12);removeButton.setLayoutParams(margin);
  note("Disconnecting removes the key and pauses replies. A test uses a sample prompt, never your chats.");
  cap("API key · Android Keystore");LinearLayout keys=card();
  changeButton=button(keys,"Replace key",blue(),WHITE,v->keyDialog());full(changeButton);
  line(keys,0);full(button(keys,"Get a key in Google AI Studio  ↗",blue(),WHITE,v->launch(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://aistudio.google.com/apikey")))));
  note("Keys are saved after a successful test. Gemini API usage may incur charges.");
  updateConnection();
 }
 void updateConnection(){
  boolean saved=p.contains("sealed"),ok=p.getBoolean("testedOk",false);
  long time=p.getLong("testedAt",0);
  keyStatus.setText(saved?"Encrypted key saved":"No key saved");
  testBusy.setVisibility(testingKey?View.VISIBLE:View.GONE);
  checkTitle.setTextColor(testingKey||!saved||time==0?INK:ok?GREEN:DANGER);
  checkTitle.setText(testingKey?"Testing":!saved?"Offline":time==0?"Untested":ok?"● Verified":"Failed");
  checkTitle.setBackground(shape(testingKey||!saved||time==0?subtle():ok?(dark?0xff153c25:0xffe6f4ea):pink(),18));
  checkNote.setVisibility(!testingKey&&saved&&time!=0&&!ok?View.VISIBLE:View.GONE);
  checkNote.setText(p.getString("testIssue","Please try again."));
  checkTime.setText(time>0&&saved?android.text.format.DateFormat.format("dd MMM, HH:mm",time):"Not tested");
  long ms=p.getLong("testedMs",0);
  checkSpeed.setText(ok&&time>0&&saved?(ms<1000?ms+" ms":String.format(Locale.US,"%.1f s",ms/1000.0)):"—");
  testButton.setText(!saved?"Add a key":testingKey?"Testing…":"Test connection");
  press(testButton,v->{if(saved)verifyKey(null,null,null);else keyDialog();});
  changeButton.setText(saved?"Replace key":"Verify & save a key");
  removeButton.setVisibility(saved?View.VISIBLE:View.GONE);
  for(TextView t:new TextView[]{testButton,changeButton,removeButton}){
   t.setEnabled(!testingKey);t.setAlpha(testingKey?.6f:1f);
  }
 }
 void removeKey(){
  new AlertDialog.Builder(this).setTitle("Remove the saved key?").setMessage("Auto-replies will pause on all apps. Your memory and app choices will stay on this phone. This does not revoke the key at Google.").setNegativeButton("Cancel",null).setPositiveButton("Remove",(d,w)->{
   check++;testingKey=false;
   p.edit().remove("sealed").remove("testedAt").remove("testedOk").remove("testedMs").remove("testIssue").putBoolean("personal",false).putInt("mode",0).apply();
   updateConnection();toast("Key removed. Replies paused.");
  }).show();
 }
 void keyDialog(){
  if(testingKey)return;
  LinearLayout form=new LinearLayout(this);form.setOrientation(1);form.setPadding(dp(21),dp(18),dp(21),dp(10));
  txt(form,p.contains("sealed")?"Replace Gemini key":"Add Gemini key",21,INK,true);gap(form,9);
  txt(form,"For professional use, age 18+. Use a paid Gemini project for personal data. Testing sends a sample prompt to Google. A replacement must pass before the current key changes.",15,MUTED,false);
  gap(form,16);
  EditText field=new EditText(this);key=field;
  field.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD|android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
  field.setSingleLine();field.setHint("Paste Gemini API key");field.setContentDescription("New Gemini API key");
  field.setSaveEnabled(false);field.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
  field.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING|android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
  field.setTextColor(INK);field.setHintTextColor(MUTED);field.setTypeface(regular);field.setTextSize(16);
  field.setBackground(shape(BG,14));field.setPadding(dp(14),dp(14),dp(14),dp(14));form.addView(field,lp(-1,-2));
  gap(form,9);TextView note=txt(form,"",14,MUTED,false);note.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
  gap(form,9);
  ScrollView keyScroll=new ScrollView(this);keyScroll.addView(form);
  AlertDialog dialog=new AlertDialog.Builder(this).setView(keyScroll).create();
  dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  TextView save=button(form,"Verify & save",Color.WHITE,PURPLE,v->verifyKey(field,dialog,note));full(save);
  full(button(form,"Cancel",MUTED,WHITE,v->dialog.dismiss()));
  dialog.setOnDismissListener(d->{
   field.setText("");if(key==field)key=null;
   check++;testingKey=false;if(page==3&&!isDestroyed())updateConnection();
  });
  dialog.show();
 }
 static String testError(Exception failure){
  if(failure instanceof GeminiRetry.HttpError){
   int code=((GeminiRetry.HttpError)failure).code;
   if(code==400||code==401)return "Key or request rejected ("+code+"). Check the key in AI Studio.";
   if(code==403||code==404)return "Check model access for this project ("+code+").";
   if(code==429)return "Quota or rate limit reached (429). Check usage in AI Studio.";
   if(code>=500)return "Gemini unavailable ("+code+"). Try again later.";
   return "Gemini request failed ("+code+").";
  }
  if(failure instanceof java.security.GeneralSecurityException||failure instanceof IllegalArgumentException)return "Unable to access the encrypted key. Try replacing it.";
  if(failure instanceof java.net.SocketTimeoutException)return "Timed out. Check the network and retry.";
  if(failure instanceof java.net.UnknownHostException||failure instanceof java.net.SocketException)return "Cannot reach Gemini. Check your internet.";
  return "No usable response. Please test again.";
 }
 void verifyKey(EditText field,AlertDialog dialog,TextView notice){
  if(testingKey)return;
  boolean replace=field!=null;
  String candidate=replace?field.getText().toString().trim():"";
  if(replace){
   if(!candidate.matches("[A-Za-z0-9._~-]{20,512}")||candidate.startsWith("sk-")){
    notice.setTextColor(DANGER);notice.setText("Enter a Gemini API key without spaces.");return;
   }
   field.setEnabled(false);notice.setTextColor(PURPLE);notice.setText("Verifying with Gemini…");
  }
  final String original=p.getString("sealed","");
  long ticket=++check;
  testingKey=true;updateConnection();
  new Thread(()->{
   long begin=SystemClock.elapsedRealtime();
   String problem="",sealed="";
   try{
    sealed=replace?Vault.seal(candidate):original;
    String secret=Vault.open(sealed);
    String answer=Listener.request(secret,"Reply with the word hello.","Instagram",20000);
    if(answer==null||answer.trim().isEmpty())throw new java.io.IOException();
   }catch(Exception failure){problem=testError(failure);}
   final long elapsed=SystemClock.elapsedRealtime()-begin;
   final String error=problem,verified=sealed;
   runOnUiThread(()->{
    if(ticket!=check||page!=3||isDestroyed()||isFinishing())return;
    testingKey=false;
    if(!original.equals(p.getString("sealed",""))){updateConnection();return;}
    if(replace&&!error.isEmpty()){
     field.setEnabled(true);notice.setTextColor(DANGER);notice.setText(error);updateConnection();return;
    }
    SharedPreferences.Editor edit=p.edit().putLong("testedAt",System.currentTimeMillis()).putBoolean("testedOk",error.isEmpty()).putLong("testedMs",elapsed).putString("testIssue",error);
    if(replace)edit.putString("sealed",verified);
    edit.apply();
    if(replace){dialog.dismiss();toast("Key verified and saved");}
    updateConnection();
   });
  }).start();
 }
 EditText[] profileFields;
 boolean onboarding;
 org.json.JSONObject form;
 int stage;
 TextView avatar,example;
 boolean editingProfile;
 void showProfile(){
  editingProfile=false;profileFields=null;form=null;open(5);
 }
 void profileSummary(){
  String name=form.optString("name"),work=form.optString("work");
  LinearLayout hero=card();hero.setGravity(Gravity.CENTER_HORIZONTAL);gap(hero,16);
  TextView face=txt(hero,initials(name),29,Color.WHITE,true);
  GradientDrawable circle=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff378fff,0xff004bad});circle.setShape(GradientDrawable.OVAL);face.setBackground(circle);
  face.setGravity(Gravity.CENTER);face.setLayoutParams(lp(dp(76),dp(76)));
  gap(hero,9);txt(hero,name,26,INK,true).setGravity(Gravity.CENTER);
  if(!work.isEmpty()){gap(hero,4);txt(hero,work,15,MUTED,false).setGravity(Gravity.CENTER);}
  gap(hero,14);TextView edit=button(hero,"Edit profile",blue(),SOFT,v->{editingProfile=true;open(5);});
  edit.setBackground(shape(SOFT,24));edit.setMinWidth(dp(138));gap(hero,12);
  cap("Reply style");LinearLayout style=card();
  detail(style,"Tone",form.optString("tone",OwnerProfile.TONES[0]));line(style,0);
  detail(style,"Language",form.optString("language",OwnerProfile.LANGS[0]));
  String preferences=form.optString("style");
  if(!preferences.isEmpty()){line(style,0);info(style,"Writing preferences",preferences);}
  cap("Personal details");LinearLayout details=card();
  String age=form.optString("age"),interests=form.optString("interests");
  if(!age.isEmpty()){detail(details,"Age",age);line(details,0);}
  if(!interests.isEmpty()){info(details,"Interests",interests);line(details,0);}
  detail(details,"Share details when asked",form.optBoolean("share")?"On":"Off");
  gap(box,14);LinearLayout privacy=layout(box,true);glyph(privacy,"lock",blue(),0,28);gap(privacy,6);
  weight(txt(privacy,"Your profile is encrypted on this phone.",14,MUTED,false));
 }
 void editProfile(){
  LinearLayout row=layout(card(),true);row.setPadding(dp(3),dp(14),dp(3),dp(14));
  avatar=txt(row,"",22,Color.WHITE,true);avatar.setBackground(shape(0xff005bc1,32));avatar.setGravity(Gravity.CENTER);avatar.setLayoutParams(lp(dp(64),dp(64)));gap(row,16);
  LinearLayout copy=layout(row,false);weight(copy);TextView name=txt(copy,"",18,INK,true);gap(copy,5);TextView work=txt(copy,"",14,MUTED,false);
  cap("Personal context for replies");LinearLayout basics=card();gap(basics,6);addField(basics,0);addField(basics,4);
  gap(box,16);LinearLayout style=card();gap(style,8);txt(style,"Writing style",17,INK,true);
  choice(style,"Tone","tone",OwnerProfile.TONES);line(style,0);choice(style,"Language","language",OwnerProfile.LANGS);
  cap("More about you · Optional");LinearLayout more=card();for(int i=1;i<4;i++)addField(more,i);
  Runnable refreshName=()->{
   String nick=profileFields[0].getText().toString().trim(),role=profileFields[2].getText().toString().trim();
   updateAvatar(nick);name.setText(nick.isEmpty()?"My profile":nick);work.setText(role.isEmpty()?"Personal reply profile":role);
  };watch(profileFields[0],refreshName);watch(profileFields[2],refreshName);refreshName.run();
  gap(box,16);setting(card(),"Share details when asked","Allow replies to mention your name, work or interests when relevant.",form.optBoolean("share")).setOnCheckedChangeListener((b,on)->formFlag("share",on));
  note("Encrypted on this phone. Gemini receives a range for age. Keep sensitive details out of writing preferences.");
  gap(box,16);full(button(box,"Save profile",Color.WHITE,PURPLE,v->saveProfile()));
  if(p.contains(OwnerProfile.KEY)){
   gap(box,10);full(button(box,"Delete profile",DANGER,pink(),v->confirm("Delete profile?","Chat memory and your Gemini key are managed separately.","Delete",()->{
    p.edit().remove(OwnerProfile.KEY).putLong("memoryRevision",System.currentTimeMillis()).apply();open(1);toast("Profile removed");
   })));
  }
 }
 void profilePage(Bundle restored){
  onboarding=!p.getBoolean(OwnerProfile.DONE,false);
  try{
   if(form==null)form=restored!=null&&restored.containsKey("profileDraft")?new org.json.JSONObject(Vault.open(restored.getString("profileDraft"))):OwnerProfile.read(p);
  }catch(Exception ex){note("Your encrypted profile could not be opened. Nothing has changed.");return;}
  if(restored!=null)stage=restored.getInt("stage");
  if(!onboarding&&!editingProfile&&p.contains(OwnerProfile.KEY)){profileSummary();return;}
  profileFields=new EditText[5];example=null;
  if(!onboarding){stage=0;editProfile();return;}
  LinearLayout bar=layout(box,true);
  View back=glyph(bar,"back",PURPLE,WHITE,48);
  back.setContentDescription("Back");back.setOnClickListener(v->leaveProfile());
  LinearLayout steps=layout(bar,false);weight(steps);steps.setGravity(Gravity.CENTER);
  txt(steps,stage==0?"About you":"Reply style",17,INK,true);gap(steps,6);
  LinearLayout track=layout(steps,true);track.setGravity(Gravity.CENTER);
  for(int i=0;i<2;i++){
   if(i>0)gap(track,5);
   View dot=new View(this);dot.setBackground(shape(i<=stage?PURPLE:DIV,4));
   track.addView(dot,lp(dp(28),dp(4)));
  }
  track.setContentDescription("Step "+(stage+1)+" of 2");
  {TextView skip=button(bar,"Skip",PURPLE,0,v->skipSetup());skip.setPadding(0,0,0,0);skip.setMinWidth(dp(48));}
  gap(box,18);
  if(stage==0){
   LinearLayout header=layout(box,false);header.setGravity(Gravity.CENTER_HORIZONTAL);
   avatar=txt(header,"",30,Color.WHITE,true);avatar.setGravity(Gravity.CENTER);avatar.setSingleLine();
   avatar.setAutoSizeTextTypeUniformWithConfiguration(12,30,1,android.util.TypedValue.COMPLEX_UNIT_SP);
   GradientDrawable circle=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff58b7ff,0xff0876ff,0xff5654df});
   circle.setShape(GradientDrawable.OVAL);circle.setStroke(dp(3),WHITE);avatar.setBackground(circle);
   avatar.setLayoutParams(lp(dp(78),dp(78)));avatar.setElevation(dp(2));
   gap(header,10);txt(header,"Create your profile",28,INK,true);
   gap(header,5);txt(header,"Only a nickname is required.",15,MUTED,false);
   cap("PERSONAL DETAILS");LinearLayout basics=card();
   addField(basics,0);updateAvatar(profileFields[0].getText().toString());
   profileFields[0].addTextChangedListener(new android.text.TextWatcher(){
    public void beforeTextChanged(CharSequence s,int a,int b,int c){}
    public void onTextChanged(CharSequence s,int a,int b,int c){updateAvatar(s.toString());}
    public void afterTextChanged(android.text.Editable e){}
   });
   line(basics,0);addField(basics,1);
   cap("MORE ABOUT YOU");LinearLayout more=card();addField(more,2);line(more,0);addField(more,3);
   gap(box,16);LinearLayout priv=layout(box,true);glyph(priv,"lock",PURPLE,SOFT,34);gap(priv,10);
   weight(txt(priv,"Encrypted on this phone. Gemini receives an age range if you add your age.",14,MUTED,false));
   gap(box,21);full(button(box,"Next  ·  Reply style",Color.WHITE,PURPLE,v->{
    collectProfile();String invalid=OwnerProfile.validate(form);
    if(!invalid.isEmpty()){EditText f=profileFields[invalid.startsWith("Enter an age")?1:0];f.requestFocus();f.setError(invalid);return;}
    stage=1;open(5);
   }));
  }else{
   txt(box,"Your voice",32,INK,true);gap(box,6);
   txt(box,"Match each conversation or choose your own style.",16,MUTED,false);
   gap(box,18);LinearLayout prefs=card();
   choice(prefs,"Tone","tone",OwnerProfile.TONES);line(prefs,0);choice(prefs,"Language","language",OwnerProfile.LANGS);
   cap("CONVERSATION PREVIEW");LinearLayout demo=card();gap(demo,10);
   TextView bubble=txt(demo,"Can I ask you something?",16,INK,false);
   bubble.setBackground(shape(SEG,19));bubble.setPadding(dp(14),dp(10),dp(14),dp(10));gap(demo,8);
   example=txt(demo,"",16,Color.WHITE,true);example.setPadding(dp(14),dp(10),dp(14),dp(10));example.setBackground(shape(PURPLE,19));
   LinearLayout.LayoutParams params=lp(-2,-2);params.gravity=Gravity.END;example.setLayoutParams(params);gap(demo,10);updateExample();
   gap(box,18);addField(card(),4);
   cap("PRIVACY");LinearLayout privacy=card();LinearLayout row=layout(privacy,true);
   weight(txt(row,"Share details when asked",16,INK,true));
   Switch share=new Switch(this);
   share.setThumbTintList(ColorStateList.valueOf(Color.WHITE));share.setTrackTintList(new ColorStateList(new int[][]{{android.R.attr.state_checked},{}},new int[]{0xff34c759,0xffd0d0d6}));share.setContentDescription("Share details when asked");share.setMinHeight(dp(48));
   share.setChecked(form.optBoolean("share"));share.setOnCheckedChangeListener((b,on)->formFlag("share",on));row.addView(share);
   txt(privacy,"When enabled, Gemini may mention your nickname, work or interests in relevant replies. Keep sensitive details out of your preferences.",14,MUTED,false);gap(privacy,10);
   gap(box,19);full(button(box,"Save & continue",Color.WHITE,PURPLE,v->saveProfile()));
  }
 }
 void skipSetup(){p.edit().putBoolean(OwnerProfile.DONE,true).apply();open(0);}
 void leaveProfile(){
  if(editingProfile){showProfile();return;}
  if(stage==1){collectProfile();stage=0;open(5);}else open(profileOrigin);
 }
 void updateAvatar(String value){avatar.setText(initials(value));}
 String initials(String value){
  String[] words=value.trim().split("\\s+");StringBuilder initials=new StringBuilder();
  for(int i=0;i<Math.min(2,words.length);i++)if(!words[i].isEmpty())initials.appendCodePoint(words[i].codePointAt(0));
  return initials.length()==0?"B":initials.toString().toUpperCase(Locale.ROOT);
 }
 void updateExample(){
  if(example==null)return;
  String lang=form.optString("language"),tone=form.optString("tone");
  int col=tone.equals("Friendly")?1:tone.equals("Professional")?2:0;
  String[][] say={{"Sure, go ahead.","Of course! Ask away 😊","Certainly. What would you like to know?"},{"Haan, pucho.","Haan yaar, bilkul 😊","Ji, aap pooch sakte hain."},{"हाँ, पूछो।","हाँ यार, बिल्कुल 😊","जी, आप पूछ सकते हैं।"}};
  example.setText(say[lang.equals("Hinglish")?1:lang.equals("Hindi")?2:0][col]);
 }
 void addField(LinearLayout parent,int i){
  LinearLayout row=layout(parent,onboarding&&i!=4);row.setPadding(0,dp(4),0,dp(4));
  String title=OwnerProfile.LABELS[i];
  String[] labels={"Name","Age","Work","Interests","Writing preferences"};
  TextView label=txt(row,onboarding?labels[i]:i==0?"Display name":i==4?"About you · Writing preferences":labels[i],onboarding?16:13,onboarding?INK:MUTED,true);
  if(onboarding&&i!=4){label.setLayoutParams(lp(dp(90),-2));gap(row,6);}else gap(row,6);
  EditText field=new EditText(this);profileFields[i]=field;
  field.setSaveEnabled(false);field.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);field.setContentDescription(title);
  field.setBackground(null);field.setHintTextColor(MUTED);field.setTextColor(INK);field.setTextSize(17);
  field.setPadding(0,dp(7),0,dp(8));field.setMinHeight(dp(45));field.setSingleLine(i!=4);
  if(i==1)field.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
  if(i==4){field.setMinLines(2);field.setMaxLines(4);field.setGravity(Gravity.TOP|Gravity.START);}
  field.setTypeface(regular);field.setHint(new String[]{"Name or nickname","18+ (optional)","Role or studies","Music, travel…",OwnerProfile.HINTS[4]}[i]);field.setText(form.optString(OwnerProfile.IDS[i]));
  field.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(OwnerProfile.MAX[i])});
  field.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING|(i>=3?android.view.inputmethod.EditorInfo.IME_ACTION_DONE:android.view.inputmethod.EditorInfo.IME_ACTION_NEXT));
  field.setTextSize(16);field.setMinHeight(dp(i==4?78:48));field.setHintTextColor(MUTED);
  field.setOnFocusChangeListener((view,focused)->label.setTextColor(focused?PURPLE:INK));
  if(!onboarding){
   GradientDrawable input=shape(subtle(),12);input.setStroke(1,DIV);field.setBackground(input);field.setTextSize(15);field.setPadding(dp(12),dp(9),dp(12),dp(9));field.setMinHeight(dp(i==4?78:42));
   field.setOnFocusChangeListener((v,focused)->{input.setStroke(focused?dp(1):1,focused?PURPLE:DIV);label.setTextColor(focused?blue():MUTED);});
  }
  row.addView(field,lp(-1,-2));if(onboarding&&i!=4)weight(field);
  if(i==4){
   TextView count=txt(parent,field.length()+" / "+OwnerProfile.MAX[i],13,MUTED,false);
   full(count);count.setGravity(Gravity.END);gap(parent,6);
   field.addTextChangedListener(new android.text.TextWatcher(){
    public void beforeTextChanged(CharSequence s,int a,int b,int c){}
    public void onTextChanged(CharSequence s,int a,int b,int c){count.setText(s.length()+" / "+OwnerProfile.MAX[4]);}
    public void afterTextChanged(android.text.Editable e){}
   });
  }
 }
 void formFlag(String name,Object value){try{form.put(name,value);}catch(Exception ignored){}}
 void choice(LinearLayout fields,String title,String id,String[] options){
  gap(fields,12);txt(fields,title,16,INK,true);gap(fields,9);
  LinearLayout row=layout(fields,true);row.setBackground(shape(SEG,12));row.setPadding(dp(3),dp(3),dp(3),dp(3));
  String current=form.optString(id,options[0]);formFlag(id,current);
  for(String option:options){
   TextView part=button(row,option,INK,0,v->{formFlag(id,option);highlight(row,option);updateExample();});
   part.setPadding(dp(2),dp(3),dp(2),dp(3));part.setSingleLine();part.setMinHeight(dp(48));part.setAutoSizeTextTypeUniformWithConfiguration(10,14,1,android.util.TypedValue.COMPLEX_UNIT_SP);weight(part);
  }
  highlight(row,current);gap(fields,14);
 }
 void highlight(LinearLayout row,String selected){
  for(int j=0;j<row.getChildCount();j++){
   TextView part=(TextView)row.getChildAt(j);boolean chosen=selected.contentEquals(part.getText());
   if(page==7||page==FEEDBACK){
    GradientDrawable surface=shape(chosen?blue():WHITE,36);if(!chosen)surface.setStroke(1,DIV);
    part.setSelected(chosen);part.setBackground(new InsetDrawable(surface,0,dp(6),0,dp(6)));
    part.setPadding(dp(15),dp(6),dp(15),dp(6));part.setMinHeight(dp(48));part.setTextColor(chosen?Color.WHITE:INK);continue;
   }
   part.setSelected(chosen);part.setBackground(shape(chosen?WHITE:0,10));part.setElevation(chosen?dp(1):0);
   part.setTypeface(chosen?medium:regular);part.setTextColor(chosen?PURPLE:INK);
  }
 }
 void collectProfile(){
  for(int i=0;i<profileFields.length;i++)if(profileFields[i]!=null)formFlag(OwnerProfile.IDS[i],profileFields[i].getText().toString().trim());
 }
 void saveProfile(){
  collectProfile();
  String invalid=OwnerProfile.validate(form);
  if(!invalid.isEmpty()){
   stage=0;open(5);toast(invalid);return;
  }
  try{
   String sealed=Vault.seal(form.toString());
   if(!Vault.open(sealed).equals(form.toString()))throw new java.io.IOException();
   p.edit().putString(OwnerProfile.KEY,sealed).putBoolean(OwnerProfile.DONE,true).putLong("memoryRevision",System.currentTimeMillis()).apply();
   toast("Profile saved");
   if(onboarding)open(p.contains("sealed")?0:3);else showProfile();
  }catch(Exception ex){toast("Could not save your profile. Please try again.");}
 }

 String contextLabel(int days){return days==1?"24 hours":days+" days";}
 void memoryStat(LinearLayout row,int count,String label){
  LinearLayout col=layout(row,false);weight(col);col.setGravity(Gravity.CENTER_HORIZONTAL);
  txt(col,String.valueOf(count),24,blue(),true);gap(col,3);
  centerLabel(col,label,12,MUTED,true);
 }
 void learnedPage(){
  LinearLayout target=box;
  LinearLayout loading=card();info(loading,"Loading details…","Reading saved chats on this phone.");
  new Thread(()->{
   Memory.Summary result=null;
   try{result=Memory.summary(this);}catch(Exception ignored){}
   Memory.Summary data=result;
   runOnUiThread(()->{
    if(box!=target||isFinishing()||isDestroyed())return;
    target.removeView(loading);
    if(data!=null){learnedDetails(data);return;}
    overview("memory","Memory unavailable","Could not read the saved details on this phone.");
    gap(box,16);full(button(box,"Try again",blue(),WHITE,v->open(LEARNED)));
   });
  }).start();
 }
 LinearLayout learnedSection(String name){
  cap(name);LinearLayout section=card();
  section.setPadding(dp(16),dp(16),dp(16),dp(16));return section;
 }
 void learnedDetails(Memory.Summary data){
  LinearLayout summary=card();gap(summary,9);
  LinearLayout header=layout(summary,true);glyph(header,"memory",blue(),SOFT,40);gap(header,12);
  LinearLayout caption=layout(header,false);weight(caption);
  txt(caption,"Last "+contextLabel(p.getInt("contextDays",30)),19,INK,true);gap(caption,3);
  txt(caption,Memory.enabled(this)?"Saved on this phone":"Learning paused",14,MUTED,false);
  gap(summary,14);line(summary,0);LinearLayout stats=layout(summary,true);
  stats.setPadding(0,dp(12),0,dp(10));
  memoryStat(stats,data.chats.size(),"Chats");memoryStat(stats,data.messages,"Messages");memoryStat(stats,data.owner,"From you");
  if(data.chats.isEmpty()){
   gap(box,16);overview("messages","No chats in this window",Memory.enabled(this)?"Profile hints and tone estimates will appear here after eligible chats are saved.":"Choose a time window in Chat memory to resume learning.");
  }else{
   LinearLayout hints=learnedSection("Profile hints");
   if(data.hints.isEmpty())txt(hints,"No hints yet. Bolvi looks for clear statements in your own messages.",14,MUTED,false);
   for(Map.Entry<String,Set<String>> entry:data.hints.entrySet()){
    if(hints.getChildCount()>0){gap(hints,10);line(hints,0);gap(hints,10);}
    String key=entry.getKey();
    txt(hints,Character.toUpperCase(key.charAt(0))+key.substring(1),13,blue(),true);
    gap(hints,3);txt(hints,android.text.TextUtils.join(" · ",entry.getValue()),15,INK,false);
   }
   LinearLayout tones=learnedSection("Chat tone");
   for(Memory.Tone chat:data.chats){
    if(tones.getChildCount()>0){gap(tones,11);line(tones,0);gap(tones,11);}
    LinearLayout row=layout(tones,true);socialIcon(row,chat.channel,32);gap(row,10);
    LinearLayout copy=layout(row,false);weight(copy);
    txt(copy,chat.label,16,INK,true);gap(copy,3);
    String tone=chat.description.equals("unknown")?"No estimate yet":chat.description;
    txt(copy,chat.count+(chat.count==1?" message · ":" messages · ")+tone,13,MUTED,false);
   }
   note("Tone is estimated from recent messages.");
  }
 }
 void memoryPage(){
  boolean enabled=Memory.enabled(this);int days=p.getInt("contextDays",30);
  int chats=0;long bytes=0;
  for(Map.Entry<String,?> entry:Memory.db(this).getAll().entrySet())if(entry.getKey().startsWith("t.")){
   chats++;bytes+=String.valueOf(entry.getValue()).length();
  }
  overview("memory",enabled?contextLabel(days)+" of context":"Chat memory paused",chats+(chats==1?" saved chat":" saved chats")+" · "+android.text.format.Formatter.formatShortFileSize(this,bytes)+" encrypted locally");
  cap("Remember conversation context for");
  options(new String[]{"24 hours","7 days","30 days","Don’t store new memory"},new String[]{"","Balance context and privacy","","Pause learning and recall"},!enabled?3:days==1?0:days==7?1:2,i->{
   int next=new int[]{1,7,30,days}[i];
   p.edit().putBoolean("remember",i!=3).putInt("contextDays",next).putLong("memoryRevision",System.currentTimeMillis()).apply();open(4);
  });
  gap(box,16);LinearLayout mem=card();
  menu(mem,"memory","View learned details","",blue(),SOFT,v->open(LEARNED));
  gap(box,18);full(button(box,"Clear cached chat memory",DANGER,pink(),v->new AlertDialog.Builder(this).setTitle("Forget all saved chats?").setMessage("Removes profile hints, relationships and history from this app. New messages can still be learned.").setNegativeButton("Cancel",null).setPositiveButton("Clear",(d,w)->{Memory.clear(this);open(4);toast("Memory cleared");}).show()));
  note("Gemini can use up to 10 previous notification messages from the same chat. Changing the window or pausing does not erase saved chats. Up to 20 messages per chat and 100 chats are stored locally, with stale chats pruned after 30 days.");
 }
 int sampleIndex=1;
 final String[] examples={"bhai poster ka colour kya final tha?","bhai ek baat puchu?","Thanks for the update!","aap kaun hain?"};
 ImageView previewIcon;
 TextView sampleBubble,platformLabel,contextBubble,generateButton;
 LinearLayout scenarios;
 EditText custom;
 TextView latency;
 String previewTone="",previewLang="",customDraft="";
 LinearLayout toneRow,langRow;
 LinearLayout chipsRow(LinearLayout parent,String[] values,int selected,java.util.function.IntConsumer fn){
  LinearLayout row=new LinearLayout(this){
   protected void onMeasure(int w,int h){
    int max=MeasureSpec.getSize(w),x=0,y=0,line=0;
    for(int j=0;j<getChildCount();j++){
     View child=getChildAt(j);child.measure(MeasureSpec.makeMeasureSpec(max,MeasureSpec.AT_MOST),MeasureSpec.makeMeasureSpec(0,MeasureSpec.UNSPECIFIED));
     if(x>0&&x+child.getMeasuredWidth()>max){x=0;y+=line;line=0;}
     line=Math.max(line,child.getMeasuredHeight());x+=child.getMeasuredWidth()+dp(8);
    }
    setMeasuredDimension(max,y+line);
   }
   protected void onLayout(boolean changed,int l,int t,int r,int b){
    int x=0,y=0,line=0;
    for(int j=0;j<getChildCount();j++){
     View child=getChildAt(j);int w=child.getMeasuredWidth(),h=child.getMeasuredHeight();
     if(x>0&&x+w>r-l){x=0;y+=line;line=0;}
     child.layout(x,y,x+w,y+h);line=Math.max(line,h);x+=w+dp(8);
    }
   }
  };
  parent.addView(row,lp(-1,-2));
  for(int j=0;j<values.length;j++){
   int k=j;TextView part=button(row,values[j],INK,0,v->{highlight(row,values[k]);fn.accept(k);});
   part.setTextSize(13);part.setSingleLine(true);part.setPadding(dp(16),dp(6),dp(16),dp(6));
  }
  highlight(row,values[selected]);return row;
 }
 void previewPage(){
  txt(box,"Sample message",13,MUTED,true);gap(box,3);
  scenarios=chipsRow(box,new String[]{"Context","Casual","Thanks","Intro","Custom"},sampleIndex,i->{sampleIndex=i;selectSample();});
  custom=new EditText(this);custom.setTextSize(16);custom.setTextColor(INK);custom.setHintTextColor(MUTED);
  custom.setHint("Test message · up to 600 characters");custom.setContentDescription("Custom test message");
  custom.setMinLines(2);custom.setMaxLines(5);custom.setPadding(dp(14),dp(14),dp(14),dp(14));custom.setBackground(shape(WHITE,20));
  custom.setSaveEnabled(false);custom.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
  custom.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(600)});custom.setText(customDraft);gap(box,8);box.addView(custom,lp(-1,-2));
  if(previewTone.isEmpty())try{
   org.json.JSONObject profile=OwnerProfile.read(p);previewTone=profile.optString("tone","Match chat");previewLang=profile.optString("language","Match chat");
  }catch(Exception ignored){previewTone=previewLang="Match chat";}
  gap(box,8);LinearLayout chat=card();gap(chat,12);
  LinearLayout incoming=layout(chat,true);previewIcon=socialIcon(incoming,0,20);platformLabel=txt(incoming,"",13,MUTED,true);gap(chat,6);
  contextBubble=chatBubble(chat,true);contextBubble.setText("navy blue final hai");
  sampleBubble=chatBubble(chat,false);
  TextView label=txt(chat,"Bolvi reply",13,MUTED,true);full(label);label.setGravity(Gravity.END);gap(chat,5);
  info=chatBubble(chat,true);info.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
  latency=txt(chat,"",13,MUTED,false);gap(chat,10);
  cap("Tone");toneRow=chipsRow(box,OwnerProfile.TONES,Math.max(0,Arrays.asList(OwnerProfile.TONES).indexOf(previewTone)),i->{previewTone=OwnerProfile.TONES[i];selectSample();});
  cap("Language");langRow=chipsRow(box,OwnerProfile.LANGS,Math.max(0,Arrays.asList(OwnerProfile.LANGS).indexOf(previewLang)),i->{previewLang=OwnerProfile.LANGS[i];selectSample();});
  gap(box,12);
  generateButton=button(box,"",Color.WHITE,blue(),v->test(v));full(generateButton);
  note("Generate sends this test to Gemini. Use fictional details. Overrides apply only here. No message will be sent to a contact.");
  selectSample();
 }
 TextView chatBubble(LinearLayout chat,boolean right){
  TextView t=txt(chat,"",15,INK,false);
  t.setPadding(dp(15),dp(11),dp(15),dp(11));t.setBackground(shape(right?SOFT:subtle(),13));
  LinearLayout.LayoutParams params=lp(-2,-2);params.gravity=right?Gravity.END:Gravity.START;
  params.bottomMargin=dp(10);if(right)params.leftMargin=dp(30);else params.rightMargin=dp(30);
  t.setLayoutParams(params);return t;
 }
 void selectSample(){
  highlight(scenarios,((TextView)scenarios.getChildAt(sampleIndex)).getText().toString());
  previewIcon.setVisibility(sampleIndex==4?View.GONE:View.VISIBLE);
  if(sampleIndex!=4)setSocialIcon(previewIcon,Math.max(0,sampleIndex-1));
  platformLabel.setPadding(sampleIndex==4?0:dp(6),0,0,0);
  latency.setText("Ready to preview");custom.setVisibility(sampleIndex==4?View.VISIBLE:View.GONE);platformLabel.setText(sampleIndex==4?"Custom message":"Incoming · "+apps[Math.max(0,sampleIndex-1)]);
  contextBubble.setVisibility(sampleIndex==0?View.VISIBLE:View.GONE);
  sampleBubble.setVisibility(sampleIndex==4?View.GONE:View.VISIBLE);if(sampleIndex!=4)sampleBubble.setText(examples[sampleIndex]);info.setVisibility(View.VISIBLE);info.setText("Generate to see a reply here");
  generateButton.setText(p.contains("sealed")?"Generate reply":"Connect Gemini");
 }
 void test(View v){
  if(!p.contains("sealed")){open(3);return;}
  if(!Controls.open(p)){toast("Outside your schedule. Change the window in Settings.");return;}
  int i=sampleIndex;
  String sample=i==4?custom.getText().toString().trim():examples[i];String platform=Channels.names[i==4?0:Math.max(0,i-1)];
  if(i==4&&Memory.clean(sample).isEmpty()){custom.setError("Enter a non-sensitive test message without links or numbers");return;}
  String tone=previewTone,language=previewLang;
  sampleBubble.setText(sample);sampleBubble.setVisibility(View.VISIBLE);
  custom.setEnabled(false);for(LinearLayout row:new LinearLayout[]{scenarios,toneRow,langRow})for(int j=0;j<row.getChildCount();j++)row.getChildAt(j).setEnabled(false);
  info.setVisibility(View.VISIBLE);info.setText("Thinking…");latency.setText("");
  v.setEnabled(false);generateButton.setText("Generating…");long attempt=++check;
  long begin=SystemClock.elapsedRealtime();
  if(motion())info.postDelayed(new Runnable(){
   int dots;
   public void run(){if(check==attempt&&!v.isEnabled()&&!isDestroyed()){info.setText("Thinking"+"...".substring(0,++dots%4));info.postDelayed(this,350);}}
  },350);
  new Thread(()->{
   try{
    String payload=i==0?new org.json.JSONObject().put("incoming",sample).put("recent",new org.json.JSONArray().put(new org.json.JSONObject().put("role","owner").put("text","navy blue final hai"))).toString():sample;
    payload=OwnerProfile.compose(OwnerProfile.read(p).put("tone",tone).put("language",language),sample,i==0?payload:null);
    String secret=Vault.open(p.getString("sealed","")),body=payload;
    String generated=GeminiRetry.run(timeout->Listener.request(secret,body,platform,timeout),()->Controls.open(p),Thread::sleep,System.currentTimeMillis()+60000);
    String r=ReplyText.outgoing(generated,p.getBoolean(ReplyText.LABEL_PREF,false));
    runOnUiThread(()->{if(attempt==check)info.setText(r==null?"No reply suggested.":r);});
   }catch(Exception e){runOnUiThread(()->{if(attempt==check)info.setText(Listener.error(e));});}
   finally{runOnUiThread(()->{
    if(attempt!=check)return;
    latency.setText((SystemClock.elapsedRealtime()-begin)+" ms · Preview only");custom.setEnabled(true);for(LinearLayout row:new LinearLayout[]{scenarios,toneRow,langRow})for(int j=0;j<row.getChildCount();j++)row.getChildAt(j).setEnabled(true);
    v.setEnabled(true);generateButton.setText("Try again");
   });}
  }).start();
 }
 final android.os.Handler clockHandler=new android.os.Handler(Looper.getMainLooper());
 final Runnable tick=new Runnable(){public void run(){
  if(page==0||page==2)refresh();
  clockHandler.postDelayed(this,60000-System.currentTimeMillis()%60000);
 }};
 final Runnable redraw=this::drawDrafts;
 final SharedPreferences.OnSharedPreferenceChangeListener changes=(prefs,k)->{
  if(k==null||k.equals(ActivityLog.KEY)||k.equals("sealed")||k.equals("remember")||k.equals("listener")||k.equals("personal")||k.startsWith("channel"))refresh();
 };
 protected void onPause(){clockHandler.removeCallbacks(tick);if(Drafts.observer==redraw)Drafts.observer=null;p.unregisterOnSharedPreferenceChangeListener(changes);super.onPause();}
 protected void onResume(){super.onResume();Drafts.observer=redraw;p.registerOnSharedPreferenceChangeListener(changes);refresh();clockHandler.postDelayed(tick,60000-System.currentTimeMillis()%60000);}
 void refresh(){
  Drafts.prune(this);
  boolean allowed=access()&&p.getBoolean("consent",false),saved=p.contains("sealed"),on=p.getBoolean("personal",false);
  if(page>=7)return;
  if(page==1){
   keyStatus.setText(!saved?"Add key":!p.contains("testedAt")?"Test key":p.getBoolean("testedOk",false)?"Verified":"Check key");keyStatus.setTextColor(saved&&p.getBoolean("testedOk",false)?GREEN:MUTED);
   memoryStatus.setText(Memory.enabled(this)?"On · "+contextLabel(p.getInt("contextDays",30)):"Paused");
   accessStatus.setText(!allowed?"Permission needed":Listener.connected?"Connected":"Waiting for Android");return;
  }
  if(page==3){updateConnection();return;}
  if(page==4||page==5||page==6)return;
  String stamp=p.getString(ActivityLog.KEY,"initial")+android.text.format.DateFormat.format("dd MM HH:mm",System.currentTimeMillis());
  if(!stamp.equals(lastLog)){lastLog=stamp;recent();}
  if(page==2)return;
  int count=0;
  for(int i=0;i<3;i++){
   boolean enabled=Channels.enabled(p,i),exists=available(i);
   if(enabled&&exists)count++;
   switches[i].setChecked(enabled);
   setSocialIcon(appTiles[i],i);
   subtitles[i].setText(!exists?"Tap to install":!enabled?"Paused":on&&allowed&&saved&&Listener.connected&&Controls.open(p)?(Controls.approve(p)?"Approval required":"Auto-reply enabled"):"Paused");
  }
  setup(saved,count>0);drawDrafts();
  boolean window=Controls.open(p);
  boolean ready=window&&on&&saved&&allowed&&count>0&&Listener.connected;
  boolean setupMissing=!saved||!allowed||count==0;
  dayTitle.setText(today());
  badge.setText(setupMissing?"●  Setup":ready?"●  Active":"●  Paused");
  badge.setTextColor(ready?0xff207c38:setupMissing?0xff005bc1:0xffc62030);
  heading.setText(!saved?"Connect Gemini":!allowed?"Access needed":count==0?"Choose an app":!on?"Replies paused":!window?"Outside schedule":!Listener.connected?"Connecting…":Controls.approve(p)?"Review drafts":"Auto-replying");
  desc.setText("Reply mode · "+mode());
  power.setText(!saved?"Set up":!allowed?"Allow access":on?"Ⅱ  Pause":"▶  Resume");
 }
}
