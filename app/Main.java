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
  INK=dark?0xfff5f5f7:0xff111113;MUTED=dark?0xff98989f:0xff6e6e73;
  PURPLE=dark?0xff0a84ff:0xff007aff;GREEN=dark?0xff30d158:0xff248a3d;
  DANGER=dark?0xffff453a:0xffd70015;WARNING=dark?0xffff9f0a:0xffb25000;
  DIV=dark?0xff38383a:0xffe5e5ea;SEG=dark?0xff303034:0xffe5e5ea;SOFT=dark?0xff103058:0xffe5f1ff;
 }
 boolean motion(){return android.animation.ValueAnimator.areAnimatorsEnabled();}
 void press(View t,View.OnClickListener fn){
  t.setOnTouchListener((v,e)->{
   if(motion()){
    float scale=e.getActionMasked()==MotionEvent.ACTION_DOWN?.97f:1;
    if(e.getActionMasked()!=MotionEvent.ACTION_MOVE)v.animate().scaleX(scale).scaleY(scale).setDuration(150);
   }return false;
  });
  t.setOnClickListener(v->{v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);fn.onClick(v);});
 }
 Typeface regular,medium,heavy;
 Typeface font(int weight){
  try{
   Typeface f=new Typeface.Builder("/system/fonts/Roboto-Regular.ttf").setFontVariationSettings("'wght' "+weight).setWeight(weight).build();
   if(f!=null)return f;
  }catch(Exception ignored){}
  return Typeface.create(Typeface.SANS_SERIF,weight,false);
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
  t.setTypeface(bold?(size>=20?heavy:medium):regular);t.setLetterSpacing(size>=20?-.032f:-.012f);t.setLineSpacing(dp(2),1);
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
  top("Privacy & support",1);
  LinearLayout c=card();gap(c,12);txt(c,"Bolvi",23,INK,true);
  txt(c,"Build with ❤️ by Adarsh Paswan",16,MUTED,false);
  gap(c,7);txt(c,CONTACT,14,PURPLE,true);gap(c,10);
  full(button(c,"Report an AI reply",Color.WHITE,PURPLE,v->report()));
  gap(c,8);full(button(c,"Contact support",PURPLE,WHITE,v->launch(new Intent(Intent.ACTION_SENDTO,android.net.Uri.parse("mailto:"+CONTACT)))));
  cap("PRIVACY POLICY");
  LinearLayout policy=card();gap(policy,10);
  String[] headings={"Who runs Bolvi","Notification access","Gemini","Chat memory","Activity","Contact controls","Drafts","Replies","Feedback","Your choices"};
  int section=0;
  for(String para:Policy.TEXT){txt(policy, headings[section++],13,PURPLE,true);gap(policy,4);txt(policy,para,16,INK,false);gap(policy,16);}
  full(button(policy,"Google Gemini terms  ↗",PURPLE,WHITE,v->launch(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://ai.google.dev/gemini-api/terms")))));
  gap(box,16);full(button(box,"Withdraw consent & pause",DANGER,WHITE,v->confirm("Withdraw consent?","Pause replies and cancel drafts.","Withdraw",()->{
   p.edit().putBoolean("consent",false).putBoolean("personal",false).putInt("mode",0).putLong("start",System.currentTimeMillis()).apply();
   toast("Paused. Turn off Bolvi access in Android settings.");openAccess();
  })));
  gap(box,10);full(button(box,"Erase local data",DANGER,WHITE,v->new AlertDialog.Builder(this).setTitle("Erase all Bolvi data?").setMessage("Deletes the key, profile, memory and activity on this phone. It cannot remove messages or data already sent.").setNegativeButton("Cancel",null).setPositiveButton("Erase",(d,w)->{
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
  palette();super.onCreate(state);getWindow().setBackgroundDrawable(new ColorDrawable(BG));getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);getWindow().getDecorView().setSystemUiVisibility(dark?0:8208);regular=font(400);medium=font(570);heavy=font(715);
  p=getSharedPreferences("gemini",0);
  if(!p.contains("handoff0")&&p.contains("handoff"))p.edit().putLong("handoff0",p.getLong("handoff",0)).apply();

  if(state!=null)try{sampleIndex=state.getInt("sample",1);previewTone=state.getString("tone","");previewLang=state.getString("language","");if(state.containsKey("custom"))customDraft=Vault.open(state.getString("custom"));}catch(Exception ignored){}
  if(state!=null){filter=state.getInt("filter",-1);appFilter=state.getInt("appFilter",-1);limit=state.getInt("limit",20);}
  historySource=state==null?0:state.getInt("origin");
  profileOrigin=state==null?0:state.getInt("profileOrigin");restoreDraft=state;
  open(state==null?(p.getBoolean(OwnerProfile.DONE,false)?0:5):state.getInt("screen"));
  restoreDraft=null;
 }
 Bundle restoreDraft;
 protected void onSaveInstanceState(Bundle out){
  if(page==8){int mask=0;for(int j=0;j<7;j++)if(scheduleChecks[j].isChecked())mask|=1<<j;out.putInt("dayDraft",mask);out.putIntArray("timeDraft",scheduleValues);}
  if(page==7)try{out.putInt("sample",sampleIndex);out.putString("tone",previewTone);out.putString("language",previewLang);out.putString("custom",Vault.seal(custom.getText().toString()));}catch(Exception ignored){}
  out.putInt("filter",filter);out.putInt("appFilter",appFilter);out.putInt("limit",limit);
  out.putInt("profileOrigin",profileOrigin);out.putInt("stage",stage);
  if(page==5&&profileFields!=null)try{collectProfile();out.putString("profileDraft",Vault.seal(form.toString()));}catch(Exception ignored){}
  out.putInt("screen",page);out.putInt("origin",historySource);super.onSaveInstanceState(out);}
 int historySource,profileOrigin;
 public void onBackPressed(){if(page==5){leaveProfile();return;}if(page==0)super.onBackPressed();else open(page==7?0:page==2?historySource:page>=3?1:0);}
 int page,filter=-1,appFilter=-1,limit=20;
 TextView memoryStatus,accessHint;

 String lastLog;
 ScrollView viewport;
 void show(boolean config){open(config?1:0);}
 void open(int dest){
  if(page==7&&custom!=null)customDraft=custom.getText().toString();
  if(dest==5&&page!=5&&restoreDraft==null)profileOrigin=page;
  int prior=page;if(prior==5&&getCurrentFocus()!=null)getSystemService(android.view.inputmethod.InputMethodManager.class).hideSoftInputFromWindow(getCurrentFocus().getWindowToken(),0);page=dest;settings=dest==1||dest>=3;check++;
  if(key!=null)key.setText("");
  if(dest!=2)getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  ScrollView scroll=new ScrollView(this);viewport=scroll;scroll.setVerticalScrollBarEnabled(false);scroll.setBackgroundColor(BG);
  box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(20),dp(12),dp(20),dp(32));scroll.addView(box);
  LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(BG);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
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
  if(dest==5)profilePage(restoreDraft);else{form=null;profileFields=null;stage=0;}
  if(dest<3||dest==7)tabBar(root,prior);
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
     case "back": a.setStrokeWidth(2.5f);q.moveTo(16,4);q.lineTo(8,12);q.lineTo(16,20);break;
     case "profile":c.drawCircle(12,7,4,a);c.drawArc(3,14,21,27,180,180,false,a);break;
     case "home":q.moveTo(2,11);q.lineTo(12,2.5f);q.lineTo(22,11);q.lineTo(20,11);q.lineTo(20,21);q.lineTo(14.5f,21);q.lineTo(14.5f,14);q.lineTo(9.5f,14);q.lineTo(9.5f,21);q.lineTo(4,21);q.lineTo(4,11);q.close();if(ink==PURPLE)a.setStyle(Paint.Style.FILL_AND_STROKE);break;
     case "activity":a.setStrokeWidth(3.2f);c.drawLine(5,20,5,13,a);c.drawLine(12,20,12,4,a);c.drawLine(19,20,19,9,a);break;
     case "gear":c.drawCircle(12,12,7.7f,a);c.drawCircle(12,12,3,a);a.setStrokeWidth(2.8f);for(int i=0;i<8;i++){c.drawLine(12,2,12,4,a);c.rotate(45,12,12);}break;
     case "next": q.moveTo(9,6);q.lineTo(15,12);q.lineTo(9,18);break;
     case "key": c.drawCircle(8,9,5,a);q.moveTo(12,12);q.lineTo(21,21);q.moveTo(16,16);q.lineTo(19,13);q.moveTo(19,19);q.lineTo(21,17);break;
     case "memory": c.drawOval(3,3,21,10,a);c.drawLine(3,6,3,17,a);c.drawLine(21,6,21,17,a);c.drawArc(3,9,21,16,0,180,false,a);c.drawArc(3,14,21,21,0,180,false,a);break;
     case "bell": q.moveTo(3,17);q.quadTo(6,15,6,10);q.cubicTo(6,1,18,1,18,10);q.quadTo(18,15,21,17);q.close();c.drawLine(10,21,14,21,a);c.drawLine(12,2,12,3,a);break;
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
  LinearLayout frame=layout(root,true);frame.setClipToPadding(false);frame.setClipChildren(false);frame.setPadding(dp(16),dp(6),dp(16),dp(12));
  LinearLayout tabs=layout(frame,true);tabs.setBackground(shape(WHITE,36));tabs.setElevation(dp(2));
  tabs.setPadding(dp(5),dp(5),dp(5),dp(5));
  String[] names={"Home","Activity","Preview","Settings"},icons={"home","activity","spark","gear"};
  int[] pages={0,2,7,1};for(int slot=0;slot<pages.length;slot++){int i=pages[slot];
   boolean current=page==i;int color=current?PURPLE:MUTED;
   LinearLayout tab=layout(tabs,false);weight(tab);tab.setGravity(Gravity.CENTER);tab.setPadding(0,dp(1),0,dp(5));
   if(current){
    GradientDrawable indicator=shape(SOFT,36);
    tab.setBackground(indicator);
    int old=slot;for(int k=0;k<pages.length;k++)if(pages[k]==prior)old=k;
    int delta=old-slot;
    if(motion()&&delta!=0){
     tabs.setClipChildren(false);
     tab.setBackground(null);
     tabs.setBackground(new LayerDrawable(new Drawable[]{shape(WHITE,36),indicator}));
     tab.addOnLayoutChangeListener(new View.OnLayoutChangeListener(){
      public void onLayoutChange(View v,int l,int t,int r,int b,int ol,int ot,int or,int ob){
       if(r==l)return;
       v.removeOnLayoutChangeListener(this);
       android.animation.ValueAnimator slide=android.animation.ValueAnimator.ofInt(delta*(r-l),0);
       slide.addUpdateListener(a->{int x=(int)a.getAnimatedValue();indicator.setBounds(l+x,t,r+x,b);tabs.invalidate();});slide.setDuration(210);slide.start();
      }
     });
    }
   }
   glyph(tab,icons[slot],color,0,37);TextView nav=txt(tab,names[slot],12,color,true);nav.setSingleLine();nav.setAutoSizeTextTypeUniformWithConfiguration(8,12,1,android.util.TypedValue.COMPLEX_UNIT_SP);
   tab.setSelected(current);tab.setContentDescription(names[slot]);tab.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
   press(tab,v->{if(current){viewport.smoothScrollTo(0,0);return;}if(i==2)history();else open(i);});
  }
 }
 void top(String title,int back){
  if(page>=3){
   LinearLayout bar=layout(box,true);View b=glyph(bar,"back",PURPLE,WHITE,48);b.setContentDescription("Back");
   b.setOnClickListener(v->open(back));TextView name=txt(bar,title,19,INK,true);weight(name);name.setGravity(Gravity.CENTER);gap(bar,44);gap(box,19);
  }else{
   gap(box,5);txt(box,title,32,INK,true);gap(box,18);
  }
 }
 void cap(String title){
  gap(box,21);TextView t=txt(box,title,13,MUTED,false);t.setPadding(dp(14),0,0,0);t.setLetterSpacing(.025f);gap(box,9);
 }
 TextView pill(LinearLayout row,String text,int fg,int bg){
  TextView t=txt(row,text,13,fg,true);t.setBackground(shape(bg,18));t.setPadding(dp(10),dp(5),dp(10),dp(5));return t;
 }
 TextView menu(LinearLayout list,String symbol,String name,String detail,int color,int bg,View.OnClickListener fn){
  LinearLayout r=layout(list,true);r.setPadding(0,dp(11),0,dp(11));glyph(r,symbol,Color.WHITE,color,34);gap(r,12);
  LinearLayout copy=layout(r,false);weight(copy);txt(copy,name,17,INK,true);gap(copy,4);
  TextView sub=txt(copy,detail,14,MUTED,false);glyph(r,"next",0xffa6a6ad,0,25);
  r.setBackground(new RippleDrawable(ColorStateList.valueOf(0x156a49ef),null,shape(WHITE,14)));
  r.setMinimumHeight(dp(52));press(r,fn);return sub;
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
  pick("Reply mode",new String[]{"Full auto","Approve before send"},Controls.approve(p)?1:0,i->{
   if(i==0&&Controls.approve(p))confirm("Switch to full auto?","New replies will be sent without review. Pending drafts will close.","Use full auto",()->{Controls.edit(p).putBoolean("approve",false).apply();open(1);});
   if(i==1){
    if(!Controls.approve(p))Controls.edit(p).putBoolean("approve",true).apply();
    open(1);
    if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},61);
    else if(!Drafts.enabled(this))toast("Notifications off. Review drafts on Home.");
   }
  });
 }
 public void onRequestPermissionsResult(int code,String[] permissions,int[] grants){
  super.onRequestPermissionsResult(code,permissions,grants);
  if(code==61){if(!Drafts.enabled(this))toast("Review drafts on Home. Notifications are off.");open(page);}
 }
 int[] scheduleValues;CheckBox[] scheduleChecks;
 void schedule(){
  top("Schedule",1);
  int days=restoreDraft!=null?restoreDraft.getInt("dayDraft",p.getInt("days",-1)):p.getInt("days",-1);
  LinearLayout c=card();
  menu(c,"clock","Always",p.getInt("days",-1)<0?"Selected":"No time restrictions",PURPLE,SOFT,v->{Controls.edit(p).putInt("days",-1).apply();open(8);});
  cap("DAILY WINDOW");LinearLayout times=card();
  int[] values=scheduleValues=restoreDraft!=null&&restoreDraft.containsKey("timeDraft")?restoreDraft.getIntArray("timeDraft"):new int[]{p.getInt("from",540),p.getInt("to",1080)};
  for(int i=0;i<2;i++){
   int k=i;
   TextView field=button(times,(k==0?"Starts   ":"Ends   ")+clock(values[k]),PURPLE,WHITE,null);
   full(field);press(field,v->new TimePickerDialog(this,(d,h,m)->{values[k]=h*60+m;field.setText((k==0?"Starts   ":"Ends   ")+clock(values[k]));},values[k]/60,values[k]%60,true).show());
   line(times,0);
  }
  CheckBox[] checks=scheduleChecks=new CheckBox[7];
  String[] names={"Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"};
  for(int j=0;j<7;j++){
   CheckBox b=checks[j]=new CheckBox(this);b.setText(names[j]);b.setTextColor(INK);b.setMinHeight(dp(48));b.setChecked((days&(1<<j))!=0);times.addView(b,lp(-1,-2));
  }
  note("Uses local time. Overnight windows belong to the day they start. Outside this window, automatic generation and sending stop.");
  gap(box,16);full(button(box,"Save schedule",Color.WHITE,PURPLE,v->{
   int mask=0;for(int j=0;j<7;j++)if(checks[j].isChecked())mask|=1<<j;
   if(mask==0||values[0]==values[1]){toast("Select days and two different times");return;}
   Controls.edit(p).putInt("days",mask).putInt("from",values[0]).putInt("to",values[1]).apply();open(1);
  }));
 }
 String contactLabel(String id){
  try{return Vault.open(p.getString("who."+id,""))+" · "+id.substring(2,8);}catch(Exception e){return "Unavailable contact";}
 }
 void exclude(String id){
  if(!p.contains("who."+id)){toast("No stable recent identity available");return;}
  boolean blocked=p.getBoolean("block."+id,false);
  confirm(blocked?"Allow this contact?":"Exclude this contact?",contactLabel(id),blocked?"Allow":"Exclude",()->{
   Controls.edit(p).putBoolean("block."+id,!blocked).apply();open(page);
  });
 }
 void contacts(){
  top("Excluded contacts",1);
  note("Tap a recent contact to exclude them. When WhatsApp omits the account ID, exclusions for a direct chat shortcut apply across accounts in this Android profile. Unknown chats are skipped. Changed IDs can look like new contacts.");
  for(boolean blocked:new boolean[]{true,false}){
   cap(blocked?"EXCLUDED":"RECENT CONTACTS");LinearLayout list=card();int n=0;
   for(String id:Controls.ids(p))if(p.getBoolean("block."+id,false)==blocked){
    if(n++>0)line(list,0);
    full(button(list,contactLabel(id),blocked?DANGER:PURPLE,WHITE,v->exclude(id)));
   }
   if(n==0){gap(list,12);txt(list,blocked?"No excluded contacts":"Eligible chats will appear here.",15,MUTED,false);gap(list,12);}
  }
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
  top("Settings",0);
  LinearLayout hero=card(),identity=layout(hero,true);
  identity.setPadding(0,dp(10),0,dp(10));
  String nickname="";
  try{nickname=OwnerProfile.read(p).optString("name");}catch(Exception ignored){}
  avatar=txt(identity,"",22,Color.WHITE,true);avatar.setBackground(shape(PURPLE,28));avatar.setGravity(Gravity.CENTER);avatar.setLayoutParams(lp(dp(56),dp(56)));updateAvatar(nickname);gap(identity,14);
  LinearLayout summary=layout(identity,false);weight(summary);
  txt(summary,nickname.isEmpty()?"My profile":nickname,21,INK,true);gap(summary,4);
  txt(summary,p.contains(OwnerProfile.KEY)?"Edit details, tone & language":"Personalize your replies",14,MUTED,false);
  glyph(identity,"next",0xffaaaab3,0,24);identity.setOnClickListener(v->open(5));
  identity.setBackground(new RippleDrawable(ColorStateList.valueOf(0x160078ff),null,shape(WHITE,16)));
  cap("REPLIES");LinearLayout rules=card();
  menu(rules,"spark","Reply mode",mode()+(Controls.approve(p)&&!Drafts.enabled(this)?" · In-app only":""),PURPLE,SOFT,v->changeMode());
  line(rules,46);menu(rules,"profile","Excluded contacts","Manage recent chats",0xffe35344,SOFT,v->open(9));
  int cool=p.getInt("cool",0);
  line(rules,46);menu(rules,"clock","Takeover cooldown",cool==0?"Off":cool+" minutes",0xffef8910,SOFT,v->pick("After a manual reply",new String[]{"Off","15 minutes","30 minutes","60 minutes"},cool==0?0:cool==15?1:cool==30?2:3,i->{
   Controls.edit(p).putInt("cool",new int[]{0,15,30,60}[i]).apply();open(1);
  }));
  line(rules,46);menu(rules,"settings","Schedule",hours(),0xff5856d6,SOFT,v->open(8));
  note("Takeover works only when Android shows your outgoing message in a notification.");
  cap("ASSISTANT");LinearLayout c=card();
  menu(c,"profile","My profile","Details and reply style",0xff3979f7,SOFT,v->open(5));line(c,46);
  keyStatus=menu(c,"key","Gemini connection","",PURPLE,SOFT,v->open(3));
  line(c,46);memoryStatus=menu(c,"memory","Chat memory","",0xff5856d6,SOFT,v->open(4));
  cap("APP");LinearLayout app=card();
  int style=p.getInt("appearance",0);
  menu(app,"gear","Appearance",appearances[style],0xff595967,SOFT,v->pick("Appearance",appearances,style,i->{p.edit().putInt("appearance",i).apply();recreate();}));
  line(app,46);accessStatus=menu(app,"bell","Notification access","",0xffff453a,SOFT,v->consent());
  line(app,46);menu(app,"clock","Reply history","Filter by app or result",PURPLE,SOFT,v->history());
  cap("SUPPORT");LinearLayout logs=card();
  menu(logs,"spark","Feedback","Report an AI reply",0xffff8b14,SOFT,v->report());
  line(logs,46);menu(logs,"lock","Privacy","Policy and data controls",0xff168a70,SOFT,v->open(6));
  line(logs,46);menu(logs,"home","About","Bolvi 2.0",PURPLE,SOFT,v->new AlertDialog.Builder(this).setTitle("Bolvi 2.0").setMessage("Build with ❤️ by Adarsh Paswan\n"+CONTACT).setPositiveButton("Done",null).show());
  gap(box,19);LinearLayout privacy=layout(box,true);glyph(privacy,"lock",MUTED,0,30);gap(privacy,5);
  weight(txt(privacy,"Enabled apps share eligible personal messages with Gemini. Group chats are skipped.",14,MUTED,false));
  gap(box,22);TextView credit=txt(box,"Build with ❤️ by Adarsh Paswan",14,MUTED,true);full(credit);credit.setGravity(Gravity.CENTER);
 }
 void history(){historySource=page;filter=-1;appFilter=-1;limit=20;open(2);}
 void historyPage(){
  top("Activity",historySource);events=layout(box,false);
 }
 void chips(LinearLayout panel,String[] names,boolean apps){
  LinearLayout row=layout(panel,true);row.setPadding(dp(3),dp(3),dp(3),dp(3));row.setBackground(shape(SEG,13));
  for(int i=0;i<names.length;i++){
   int k=i-1;boolean chosen=appFilter==k;
   TextView b=button(row,names[i],INK,chosen?WHITE:0,v->{appFilter=k;limit=20;recent();viewport.scrollTo(0,0);});
   weight(b);b.setTextSize(14);b.setPadding(dp(1),dp(6),dp(1),dp(6));b.setMinHeight(dp(48));b.setSelected(chosen);
   b.setSingleLine();b.setAutoSizeTextTypeUniformWithConfiguration(10,14,1,android.util.TypedValue.COMPLEX_UNIT_SP);
   if(chosen){b.setBackground(shape(WHITE,10));b.setElevation(dp(1));}else b.setTypeface(regular);
  }
  gap(panel,10);
 }
 String day(long at){
  Calendar cal=Calendar.getInstance();String fmt="dd MMM yyyy";
  String d=android.text.format.DateFormat.format(fmt,at).toString();
  if(d.equals(android.text.format.DateFormat.format(fmt,cal).toString()))return "Today";
  cal.add(Calendar.DATE,-1);return d.equals(android.text.format.DateFormat.format(fmt,cal).toString())?"Yesterday":d;
 }
 void metrics(LinearLayout panel,List<ActivityLog.Item> all){
  int[] n=new int[5];
  for(ActivityLog.Item item:all)if(appFilter<0||item.app==appFilter){n[0]++;n[item.kind+1]++;}
  final int[] colors={PURPLE,0xff12a770,0xffff9f0a,0xffff4859,0xff655be9};
  LinearLayout summary=layout(panel,false);summary.setBackground(shape(WHITE,22));
  summary.setPadding(dp(16),dp(15),dp(14),dp(13));
  LinearLayout header=layout(summary,true);weight(txt(header,"Overview",20,INK,true));
  if(filter!=-1||appFilter!=-1){
   TextView reset=button(header,"Reset",PURPLE,SOFT,v->confirm("Reset filters?","Show every app and result. History will be kept.","Reset",()->{filter=appFilter=-1;limit=20;recent();viewport.scrollTo(0,0);}));
   reset.setTextSize(14);reset.setMinHeight(dp(48));
  }else txt(header,"Recent updates",13,MUTED,false);
  gap(summary,10);boolean wide=getResources().getConfiguration().fontScale<1.35f&&getResources().getConfiguration().screenWidthDp>=350;LinearLayout content=layout(summary,wide);if(!wide)content.setGravity(Gravity.CENTER_HORIZONTAL);
  LinearLayout ring=new LinearLayout(this){
   Paint brush=new Paint(Paint.ANTI_ALIAS_FLAG);
   protected void onDraw(Canvas canvas){
    float x=getWidth()/2f,y=getHeight()/2f,r=Math.min(x,y)-dp(8);
    brush.setStyle(Paint.Style.STROKE);brush.setStrokeWidth(dp(11));brush.setColor(SEG);
    canvas.drawCircle(x,y,r,brush);float start=-90f;
    for(int k=1;k<=4;k++)if(n[k]>0){
     float sweep=360f*n[k]/n[0],space=n[k]==n[0]?0:Math.min(3f,sweep*.24f);
     brush.setColor(colors[k]);brush.setAlpha(filter<0||filter==k-1?255:65);
     canvas.drawArc(x-r,y-r,x+r,y+r,start+space/2,sweep-space,false,brush);start+=sweep;
    }
   }
  };
  if(motion()){
   ring.setScaleX(.88f);ring.setScaleY(.88f);ring.setAlpha(.25f);ring.animate().scaleX(1).scaleY(1).alpha(1).setDuration(230);
  }
  ring.setWillNotDraw(false);ring.setGravity(Gravity.CENTER);ring.setOrientation(LinearLayout.VERTICAL);
  int diameter=Math.min(126,Math.max(90,(int)(getResources().getConfiguration().screenWidthDp*.31f)));
  content.addView(ring,lp(dp(diameter),dp(diameter)));
  TextView total=txt(ring,""+n[0],30,INK,true);total.setSingleLine();total.setMaxWidth(dp(diameter-30));
  total.setAutoSizeTextTypeUniformWithConfiguration(13,30,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  txt(ring,"All",13,PURPLE,true);ring.setContentDescription("All updates, "+n[0]);ring.setSelected(filter<0);
  ring.setOnClickListener(v->{filter=-1;limit=20;recent();});
  gap(content,14);LinearLayout legend=layout(content,false);if(wide)weight(legend);
  String[] results={"Replied","Skipped","Errors","Working"};
  for(int i=0;i<4;i++){
   if(i==3&&n[4]==0&&filter!=3)continue;
   int result=i;boolean selected=filter==i;
   LinearLayout entry=layout(legend,true);entry.setMinimumHeight(dp(48));entry.setPadding(dp(8),0,dp(8),0);
   entry.setBackground(new RippleDrawable(ColorStateList.valueOf(0x160078ff),shape(selected?SOFT:0,12),null));
   View dot=new View(this);dot.setBackground(shape(colors[i+1],6));entry.addView(dot,lp(dp(10),dp(10)));gap(entry,8);
   weight(txt(entry,results[i],15,selected?PURPLE:INK,selected));
   txt(entry,""+n[i+1],17,selected?PURPLE:INK,true);entry.setSelected(selected);
   entry.setOnClickListener(v->{filter=selected?-1:result;limit=20;recent();viewport.scrollTo(0,0);});
  }
  gap(summary,8);line(summary,0);gap(summary,10);
  txt(summary,filter<0?"Tap a result to filter the history.":"Showing "+results[filter].toLowerCase(Locale.ROOT)+" only",13,MUTED,false);
 }
 void recent(){
  events.removeAllViews();
  List<ActivityLog.Item> all=ActivityLog.load(p);
  LinearLayout panel=layout(events,false);
  if(page==2){
   chips(panel,new String[]{"All apps","Instagram","WhatsApp","Messenger"},true);
   gap(panel,3);metrics(panel,all);
   gap(panel,12);
  }
  int visible=0,matched=0;
  String prev="";LinearLayout group=null;
  for(ActivityLog.Item item:all){
   if(page==2&&((filter!=-1&&item.kind!=filter)||(appFilter!=-1&&item.app!=appFilter)))continue;
   matched++;
   if(visible>=(page==2?limit:3))continue;
   String d=page==2?day(item.at):"Latest";
   if(!prev.equals(d)){
    if(page==2){
     gap(panel,20);TextView date=txt(panel,d.toUpperCase(Locale.ROOT),13,MUTED,true);
     date.setLetterSpacing(.045f);date.setPadding(dp(13),0,0,0);gap(panel,8);
    }
    group=layout(panel,false);group.setBackground(shape(WHITE,20));group.setPadding(dp(15),dp(3),dp(15),dp(3));prev=d;
   }else line(group,47);
   LinearLayout r=layout(group,true);r.setPadding(0,dp(13),0,dp(13));
   ImageView icon=new ImageView(this);
   try{icon.setImageDrawable(getPackageManager().getApplicationIcon(Channels.packages[item.app]));}catch(Exception ex){icon.setImageResource(R.drawable.chat);}
   r.addView(icon,lp(dp(34),dp(34)));gap(r,12);
   LinearLayout center=layout(r,false);weight(center);
   LinearLayout name=layout(center,true);weight(txt(name,item.app==2?"Messenger":Channels.names[item.app],16,INK,true));
   if(page==2){
    txt(name,android.text.format.DateFormat.getTimeFormat(this).format(new Date(item.at)),13,MUTED,false);
    gap(center,6);LinearLayout result=layout(center,getResources().getConfiguration().fontScale<1.25f);
    pill(result,new String[]{"✓  ","–  ","!  ","…  "}[item.kind]+ActivityLog.labels[item.kind],ActivityLog.colors[item.kind],ActivityLog.backgrounds[item.kind]);
    if(item.kind!=0){gap(center,5);txt(center,item.detail(),14,MUTED,false);}
    if(p.contains("who."+item.contact)){
     gap(result,6);TextView manage=button(result,p.getBoolean("block."+item.contact,false)?"Allow":"Exclude",PURPLE,0,v->exclude(item.contact));
     manage.setTextSize(13);manage.setPadding(dp(4),0,dp(4),0);
    }
    visible++;continue;
   }
   pill(name,ActivityLog.labels[item.kind],ActivityLog.colors[item.kind],ActivityLog.backgrounds[item.kind]);
   gap(center,3);String stamp=android.text.format.DateFormat.format(page==2?"HH:mm:ss":"HH:mm",item.at).toString();
   if(page!=2&&!"Today".equals(day(item.at)))stamp=android.text.format.DateFormat.format("dd MMM, HH:mm",item.at).toString();
   String detail=item.kind==0?"Passed to app":item.detail();
   txt(center,stamp+"  ·  "+detail,14,MUTED,false);visible++;
  }
  if(visible==0){
   LinearLayout empty=layout(panel,false);empty.setGravity(Gravity.CENTER_HORIZONTAL);empty.setPadding(dp(16),dp(18),dp(16),dp(18));empty.setBackground(shape(WHITE,18));
   glyph(empty,"activity",PURPLE,SOFT,46);gap(empty,10);
   txt(empty,all.isEmpty()?"No activity yet":"No matching activity",17,INK,true);gap(empty,5);
   TextView hint=txt(empty,all.isEmpty()?"Replies, skips and errors will appear here.":"Try another app or result.",14,MUTED,false);hint.setGravity(Gravity.CENTER);
   if(!all.isEmpty())button(empty,"Clear filters",PURPLE,0,v->{filter=appFilter=-1;limit=20;recent();});
  }
  if(page==2){
    if(matched>visible){gap(panel,10);full(button(panel,"Show more",PURPLE,SOFT,v->{limit+=20;recent();}));}
   gap(panel,10);full(button(panel,"Report an AI reply",PURPLE,WHITE,v->report()));
   gap(panel,14);txt(panel,"Counts reflect up to 100 saved updates. Check the chat for delivery confirmation.",14,MUTED,false);
  }
 }
 void dashboard(){
  gap(box,5);LinearLayout bar=layout(box,true);
  LinearLayout titles=layout(bar,false);weight(titles);
  txt(titles,android.text.format.DateFormat.format("EEEE, d MMMM",System.currentTimeMillis()).toString(),14,MUTED,true);
  gap(titles,2);txt(titles,"Home",32,INK,true);
  ImageView icon=new ImageView(this);icon.setBackgroundResource(R.drawable.tile);icon.setImageResource(R.drawable.mark);bar.addView(icon,lp(dp(46),dp(46)));
  gap(box,17);
  LinearLayout hero=layout(box,false);
  GradientDrawable grad=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff003d9c,0xff076bdf,0xff36aafe});
  grad.setCornerRadius(dp(25));hero.setBackground(grad);hero.setClipToOutline(true);
  hero.setPadding(dp(19),dp(16),dp(19),dp(16));
  hero.setForeground(new Drawable(){
   public void draw(Canvas c){
    Paint pen=new Paint(1);int w=getBounds().width(),h=getBounds().height();
    pen.setColor(0x1affffff);c.drawCircle(w-dp(7),h+dp(2),dp(121),pen);
    pen.setColor(0x20ffffff);c.drawCircle(w-dp(25),h,dp(82),pen);
    c.save();c.translate(w-dp(65),h-dp(56));c.rotate(-12);pen.setColor(0x50ffffff);
    c.drawRoundRect(-dp(34),-dp(26),dp(34),dp(26),dp(20),dp(20),pen);
    Path tail=new Path();tail.moveTo(-dp(21),dp(21));tail.lineTo(-dp(23),dp(36));tail.lineTo(-dp(5),dp(25));tail.close();c.drawPath(tail,pen);
    pen.setColor(0xfff4faff);for(int i=-1;i<=1;i++)c.drawCircle(i*dp(15),0,dp(4),pen);
    c.restore();
   }
   public void setAlpha(int a){} public void setColorFilter(ColorFilter f){} public int getOpacity(){return PixelFormat.TRANSLUCENT;}
  });
  badge=txt(hero,"",12,0xffcaffda,true);badge.setLetterSpacing(.10f);
  gap(hero,5);heading=txt(hero,"",29,Color.WHITE,true);heading.setTypeface(heavy);
  gap(hero,6);desc=txt(hero,"",15,0xfff0f7ff,false);gap(hero,12);
  power=button(hero,"",0xff005acb,Color.WHITE,v->{
   if(!p.contains("sealed")){open(3);return;}
   if(!p.getBoolean("consent",false)||!access()){consent();return;}
   if(!p.getBoolean("personal",false)&&!Channels.enabled(p,0)&&!Channels.enabled(p,1)&&!Channels.enabled(p,2)){toast("Select a messaging app first");return;}
   boolean on=p.getBoolean("personal",false);
   if(on){p.edit().putBoolean("personal",false).putInt("mode",0).putLong("start",System.currentTimeMillis()).apply();return;}
   new AlertDialog.Builder(this).setTitle("Start "+mode()+"?").setMessage(Controls.approve(p)?"Eligible messages go to Gemini. Review drafts on Home before sending.":"Eligible messages from selected apps will go to Gemini and replies will be sent automatically. Tell recipients you use AI. Pause any other auto-reply apps first to avoid duplicates.").setNegativeButton("Cancel",null).setPositiveButton("Start",(d,w)->p.edit().putBoolean("personal",true).putInt("mode",2).putLong("start",System.currentTimeMillis()).apply()).show();
  });
  checklist=layout(box,false);cap("MESSAGING APPS");
  LinearLayout list=card();
  for(int i=0;i<3;i++){if(i>0)line(list,49);channel(list,i);}
  note("Group messages are skipped.");draftBox=layout(box,false);
  gap(box,10);LinearLayout rec=layout(box,true);weight(txt(rec,"Recent activity",20,INK,true));
  button(rec,"See all",PURPLE,0,v->history());gap(box,4);events=layout(box,false);

 }
 void channel(LinearLayout list,int i){
  LinearLayout row=layout(list,true);row.setMinimumHeight(dp(60));row.setPadding(0,dp(8),0,dp(8));
  ImageView logo=new ImageView(this);
  try{logo.setImageDrawable(getPackageManager().getApplicationIcon(Channels.packages[i]));}
  catch(Exception e){logo=null;}
  if(logo!=null)row.addView(logo,lp(dp(35),dp(35)));
  else glyph(row,"empty",Color.WHITE,new int[]{0xffb73989,0xff178655,0xff306eec}[i],35);
  gap(row,14);
  LinearLayout labels=layout(row,false);weight(labels);txt(labels,Channels.names[i],17,INK,true);gap(labels,4);
  subtitles[i]=txt(labels,"",14,MUTED,false);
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
    travel.setDuration(160);
    travel.addUpdateListener(anim->{position=(float)anim.getAnimatedValue();invalidate();});
    travel.start();
   }
   protected void onDraw(Canvas canvas){
    float y=getHeight()/2f,x=getWidth()/2f;
    pen.setColor(Color.rgb((int)(213-161*position),(int)(213-14*position),(int)(220-131*position)));
    canvas.drawRoundRect(x-dp(25),y-dp(15),x+dp(25),y+dp(15),dp(15),dp(15),pen);
    pen.setColor(Color.WHITE);
    canvas.drawCircle(x+(2*position-1)*dp(10),y,dp(13),pen);
   }
  };switches[i]=sw;sw.setShowText(false);sw.setContentDescription(Channels.names[i]+" auto-reply");
  sw.setMinHeight(dp(48));sw.setSwitchMinWidth(dp(48));
  int[][] states={{android.R.attr.state_checked},{}};
  GradientDrawable thumb=shape(Color.WHITE,12);thumb.setSize(dp(22),dp(22));
  GradientDrawable track=shape(WHITE,15);track.setSize(dp(48),dp(28));
  sw.setThumbDrawable(new InsetDrawable(thumb,dp(3)));sw.setTrackDrawable(track);
  sw.setSplitTrack(false);
  sw.setThumbTintList(ColorStateList.valueOf(Color.WHITE));
  sw.setTrackTintList(new ColorStateList(states,new int[]{PURPLE,0xffc3c3d4}));
  row.addView(sw,lp(dp(52),dp(48)));
  sw.setOnCheckedChangeListener((v,checked)->{
   if(checked==Channels.enabled(p,i))return;
   sw.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);boolean yes=sw.isChecked();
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
  top("Gemini connection",1);
  LinearLayout hero=card();hero.setGravity(Gravity.CENTER_HORIZONTAL);gap(hero,13);
  glyph(hero,"spark",Color.WHITE,0xff327bed,55);gap(hero,10);
  checkTitle=txt(hero,"",24,INK,true);checkTitle.setGravity(Gravity.CENTER);
  checkTitle.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
  gap(hero,6);checkNote=txt(hero,"",15,MUTED,false);checkNote.setGravity(Gravity.CENTER);
  testBusy=new ProgressBar(this);testBusy.setIndeterminateTintList(ColorStateList.valueOf(PURPLE));
  hero.addView(testBusy,lp(dp(25),dp(25)));
  gap(hero,18);line(hero,0);
  detail(hero,"Model","Gemini 3.1 Flash-Lite");line(hero,0);
  checkTime=detail(hero,"Last test","");line(hero,0);
  checkSpeed=detail(hero,"Response time","");line(hero,0);
  testButton=button(hero,"Test connection",PURPLE,WHITE,v->verifyKey(null,null,null));full(testButton);
  note("The test sends a sample prompt to Gemini. It uses no chat history and sends no DMs.");
  cap("API KEY");
  LinearLayout keys=card();gap(keys,10);
  LinearLayout row=layout(keys,true);glyph(row,"lock",Color.WHITE,0xff34b968,36);gap(row,12);
  LinearLayout meta=layout(row,false);weight(meta);keyStatus=txt(meta,"",17,INK,true);gap(meta,4);
  txt(meta,"Protected by Android Keystore",14,MUTED,false);
  gap(keys,13);line(keys,0);
  changeButton=button(keys,"Replace key",PURPLE,WHITE,v->keyDialog());full(changeButton);
  line(keys,0);
  full(button(keys,"Get a key in Google AI Studio  ↗",PURPLE,WHITE,v->launch(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://aistudio.google.com/apikey")))));
  note("A replacement is saved only after a successful test. Gemini API usage may incur charges.");
  gap(box,13);
  removeButton=button(box,"Remove key & pause replies",DANGER,WHITE,v->removeKey());full(removeButton);
  updateConnection();
 }
 void updateConnection(){
  boolean saved=p.contains("sealed"),ok=p.getBoolean("testedOk",false);
  long time=p.getLong("testedAt",0);
  keyStatus.setText(saved?"Encrypted key saved":"No key saved");
  testBusy.setVisibility(testingKey?View.VISIBLE:View.GONE);
  checkTitle.setTextColor(testingKey||!saved||time==0?INK:ok?GREEN:DANGER);
  checkTitle.setText(testingKey?"Testing connection…":!saved?"Set up Gemini":time==0?"Ready to test":ok?"Connection verified":"Test failed");
  checkNote.setText(testingKey?"Waiting for Gemini to respond.":!saved?"Verify a key to start using Gemini.":time==0?"Check whether your saved key works.":ok?"Gemini answered the last test request.":p.getString("testIssue","Please try again."));
  checkTime.setText(time>0&&saved?android.text.format.DateFormat.format("dd MMM, HH:mm",time):"Not tested");
  long ms=p.getLong("testedMs",0);
  checkSpeed.setText(ok&&time>0&&saved?(ms<1000?ms+" ms":String.format(Locale.US,"%.1f s",ms/1000.0)):"—");
  testButton.setText(!saved?"Add a key":testingKey?"Testing…":"Test connection");
  testButton.setOnClickListener(v->{if(saved)verifyKey(null,null,null);else keyDialog();});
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
 void profilePage(Bundle restored){
  onboarding=!p.getBoolean(OwnerProfile.DONE,false);
  try{
   if(form==null)form=restored!=null&&restored.containsKey("profileDraft")?new org.json.JSONObject(Vault.open(restored.getString("profileDraft"))):OwnerProfile.read(p);
  }catch(Exception ex){top("My profile",1);note("Your encrypted profile could not be opened. Nothing has changed.");return;}
  if(restored!=null)stage=restored.getInt("stage");
  profileFields=new EditText[5];example=null;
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
  if(onboarding){TextView skip=button(bar,"Skip",PURPLE,0,v->skipSetup());skip.setPadding(0,0,0,0);skip.setMinWidth(dp(48));}else gap(bar,44);
  gap(box,18);
  if(stage==0){
   LinearLayout header=layout(box,false);header.setGravity(Gravity.CENTER_HORIZONTAL);
   avatar=txt(header,"",30,Color.WHITE,true);avatar.setGravity(Gravity.CENTER);avatar.setSingleLine();
   avatar.setAutoSizeTextTypeUniformWithConfiguration(12,30,1,android.util.TypedValue.COMPLEX_UNIT_SP);
   GradientDrawable circle=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff58b7ff,0xff0876ff,0xff5654df});
   circle.setShape(GradientDrawable.OVAL);circle.setStroke(dp(3),WHITE);avatar.setBackground(circle);
   avatar.setLayoutParams(lp(dp(78),dp(78)));avatar.setElevation(dp(2));
   gap(header,10);txt(header,onboarding?"Create your profile":"My profile",28,INK,true);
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
   if(p.contains(OwnerProfile.KEY)){
    gap(box,7);full(button(box,"Delete profile",DANGER,0,v->new AlertDialog.Builder(this).setTitle("Delete profile?").setMessage("Your saved profile will be removed. Chat memory and the Gemini key are managed separately.").setNegativeButton("Cancel",null).setPositiveButton("Delete",(d,w)->{
     p.edit().remove(OwnerProfile.KEY).putLong("memoryRevision",System.currentTimeMillis()).apply();open(1);toast("Profile removed");
    }).show()));
   }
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
   gap(box,19);full(button(box,onboarding?"Save & continue":"Save profile",Color.WHITE,PURPLE,v->saveProfile()));
  }
 }
 void skipSetup(){p.edit().putBoolean(OwnerProfile.DONE,true).apply();open(0);}
 void leaveProfile(){
  if(stage==1){collectProfile();stage=0;open(5);}else open(profileOrigin);
 }
 void updateAvatar(String value){
  String[] words=value.trim().split("\\s+");StringBuilder initials=new StringBuilder();
  for(int i=0;i<Math.min(2,words.length);i++)if(!words[i].isEmpty())initials.appendCodePoint(words[i].codePointAt(0));
  avatar.setText(initials.length()==0?"B":initials.toString().toUpperCase(Locale.ROOT));
 }
 void updateExample(){
  if(example==null)return;
  String lang=form.optString("language"),tone=form.optString("tone");
  int col=tone.equals("Friendly")?1:tone.equals("Professional")?2:0;
  String[][] say={{"Sure, go ahead.","Of course! Ask away 😊","Certainly. What would you like to know?"},{"Haan, pucho.","Haan yaar, bilkul 😊","Ji, aap pooch sakte hain."},{"हाँ, पूछो।","हाँ यार, बिल्कुल 😊","जी, आप पूछ सकते हैं।"}};
  example.setText(say[lang.equals("Hinglish")?1:lang.equals("Hindi")?2:0][col]);
 }
 void addField(LinearLayout parent,int i){
  LinearLayout row=layout(parent,i!=4);row.setPadding(0,dp(4),0,dp(4));
  String title=OwnerProfile.LABELS[i];
  String[] labels={"Name","Age","Work","Interests","Writing preferences"};
  TextView label=txt(row,labels[i],16,INK,true);
  if(i!=4){label.setLayoutParams(lp(dp(90),-2));gap(row,6);}else gap(row,6);
  EditText field=new EditText(this);profileFields[i]=field;
  field.setSaveEnabled(false);field.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);field.setContentDescription(title);
  field.setBackground(null);field.setHintTextColor(MUTED);field.setTextColor(INK);field.setTextSize(17);
  field.setPadding(0,dp(7),0,dp(8));field.setMinHeight(dp(45));field.setSingleLine(i!=4);
  if(i==1)field.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
  if(i==4){field.setMinLines(2);field.setMaxLines(4);field.setGravity(Gravity.TOP|Gravity.START);}
  field.setTypeface(regular);field.setHint(new String[]{"Name or nickname","18+ (optional)","Role or studies","Music, travel…",OwnerProfile.HINTS[4]}[i]);field.setText(form.optString(OwnerProfile.IDS[i]));
  field.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(OwnerProfile.MAX[i])});
  field.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING|(i>=3?android.view.inputmethod.EditorInfo.IME_ACTION_DONE:android.view.inputmethod.EditorInfo.IME_ACTION_NEXT));
  field.setTextSize(16);field.setMinHeight(dp(48));field.setHintTextColor(MUTED);
  field.setOnFocusChangeListener((view,focused)->label.setTextColor(focused?PURPLE:INK));
  row.addView(field,lp(-1,-2));if(i!=4)weight(field);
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
   part.setPadding(dp(2),dp(3),dp(2),dp(3));part.setMinHeight(dp(48));part.setSingleLine();part.setAutoSizeTextTypeUniformWithConfiguration(10,14,1,android.util.TypedValue.COMPLEX_UNIT_SP);weight(part);
  }
  highlight(row,current);gap(fields,14);
 }
 void highlight(LinearLayout row,String selected){
  for(int j=0;j<row.getChildCount();j++){
   TextView part=(TextView)row.getChildAt(j);boolean chosen=selected.contentEquals(part.getText());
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
   open(onboarding?(p.contains("sealed")?0:3):profileOrigin);
  }catch(Exception ex){toast("Could not save your profile. Please try again.");}
 }

 void memoryPage(){
  top("Chat memory",1);note("Pausing stops learning and recall. Saved threads stay until cleared or pruned.");
  cap("LEARNING & RECALL");
  LinearLayout mem=card();gap(mem,10);
  LinearLayout memTitle=layout(mem,true);glyph(memTitle,"memory",Color.WHITE,0xff5856d6,35);gap(memTitle,12);
  weight(txt(memTitle,"Personalization",20,INK,true));gap(mem,10);
  txt(mem,"Gemini can use up to 10 previous messages from the same chat, its tone and relevant profile hints.",14,MUTED,false);
  gap(mem,12);line(mem,0);detail(mem,"Saved chats","Up to 100");line(mem,0);detail(mem,"Texts per chat","Up to 20");line(mem,0);detail(mem,"Keep for","30 days");line(mem,0);
  TextView toggle=button(mem,Memory.enabled(this)?"Pause learning & recall":"Resume learning & recall",PURPLE,SOFT,v->{
   boolean enabled=!Memory.enabled(this);
   p.edit().putBoolean("remember",enabled).putLong("memoryRevision",System.currentTimeMillis()).apply();
   ((TextView)v).setText(enabled?"Pause learning & recall":"Resume learning & recall");
   toast(enabled?"Memory on":"Memory paused");
  });full(toggle);
  full(button(mem,"View learned details",PURPLE,WHITE,v->{
   new Thread(()->{
    try{
     String details=Memory.summary(this);
     runOnUiThread(()->{
      if(page!=4||isFinishing()||isDestroyed())return;
      AlertDialog dlg=new AlertDialog.Builder(this).setTitle("On this phone").setMessage(details).setPositiveButton("Close",null).create();
      dlg.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);dlg.show();
     });
    }catch(Exception err){runOnUiThread(()->toast("Memory unavailable"));}
   }).start();
  }));
  gap(box,18);full(button(box,"Clear chat memory",DANGER,WHITE,v->new AlertDialog.Builder(this).setTitle("Forget all saved chats?").setMessage("Removes profile hints, relationships and history from this app. New messages can still be learned.").setNegativeButton("Cancel",null).setPositiveButton("Clear",(d,w)->{Memory.clear(this);toast("Memory cleared");}).show()));
  note("Only notification history is available. Chats without a stable ID use the current notification only. Tone is an estimate.");
 }
 int sampleIndex=1;
 final String[] examples={"bhai poster ka colour kya final tha?","bhai ek baat puchu?","Thanks for the update!","aap kaun hain?"};
 TextView sampleBubble,platformLabel,contextBubble,generateButton;
 LinearLayout scenarios;
 EditText custom;
 TextView latency;
 String previewTone="",previewLang="",customDraft="";
 LinearLayout toneRow,langRow;
 LinearLayout chipsRow(LinearLayout parent,String[] values,int selected,java.util.function.IntConsumer fn){
  HorizontalScrollView scroll=new HorizontalScrollView(this);scroll.setHorizontalScrollBarEnabled(false);
  parent.addView(scroll,lp(-1,-2));LinearLayout row=new LinearLayout(this);scroll.addView(row);
  row.setBackground(shape(SEG,24));row.setPadding(dp(4),dp(4),dp(4),dp(4));
  for(int j=0;j<values.length;j++){
   int k=j;TextView part=button(row,values[j],INK,0,v->{highlight(row,values[k]);fn.accept(k);});
   part.setTextSize(14);part.setSingleLine(true);
  }
  highlight(row,values[selected]);return row;
 }
 void previewPage(){
  gap(box,5);txt(box,"Preview",32,INK,true);gap(box,6);
  txt(box,"Try a sample conversation without sending a message.",16,MUTED,false);
  cap("SAMPLE MESSAGE");
  scenarios=chipsRow(box,new String[]{"Context","Casual","Thanks","Intro","Custom"},sampleIndex,i->{sampleIndex=i;selectSample();});
  custom=new EditText(this);custom.setTextSize(16);custom.setTextColor(INK);custom.setHintTextColor(MUTED);
  custom.setHint("Test message · up to 600 characters");custom.setContentDescription("Custom test message");
  custom.setMinLines(2);custom.setMaxLines(5);custom.setPadding(dp(14),dp(14),dp(14),dp(14));custom.setBackground(shape(WHITE,20));
  custom.setSaveEnabled(false);custom.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
  custom.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(600)});custom.setText(customDraft);gap(box,8);box.addView(custom,lp(-1,-2));
  if(previewTone.isEmpty())try{
   org.json.JSONObject profile=OwnerProfile.read(p);previewTone=profile.optString("tone","Match chat");previewLang=profile.optString("language","Match chat");
  }catch(Exception ignored){previewTone=previewLang="Match chat";}
  cap("PREVIEW TONE");toneRow=chipsRow(box,OwnerProfile.TONES,Math.max(0,Arrays.asList(OwnerProfile.TONES).indexOf(previewTone)),i->{previewTone=OwnerProfile.TONES[i];selectSample();});
  cap("PREVIEW LANGUAGE");langRow=chipsRow(box,OwnerProfile.LANGS,Math.max(0,Arrays.asList(OwnerProfile.LANGS).indexOf(previewLang)),i->{previewLang=OwnerProfile.LANGS[i];selectSample();});
  gap(box,18);LinearLayout chat=card();gap(chat,10);
  LinearLayout bar=layout(chat,true);glyph(bar,"spark",Color.WHITE,0xff5956d6,34);gap(bar,10);
  platformLabel=txt(bar,"",16,INK,true);weight(platformLabel);pill(bar,"Sample",PURPLE,SOFT);
  gap(chat,14);line(chat,0);gap(chat,18);
  contextBubble=chatBubble(chat,true);contextBubble.setText("navy blue final hai");
  sampleBubble=chatBubble(chat,false);info=chatBubble(chat,true);
  info.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
  gap(chat,10);gap(box,18);
  latency=txt(box,"",13,MUTED,false);gap(box,8);
  generateButton=button(box,"",Color.WHITE,PURPLE,v->test(v));full(generateButton);
  note("Generate sends this test to Gemini. Use fictional details. Overrides apply only here. No message will be sent to a contact.");
  selectSample();
 }
 TextView chatBubble(LinearLayout chat,boolean right){
  TextView t=txt(chat,"",16,right?Color.WHITE:INK,false);
  t.setPadding(dp(15),dp(11),dp(15),dp(11));t.setBackground(shape(right?PURPLE:SEG,20));
  LinearLayout.LayoutParams params=lp(-2,-2);params.gravity=right?Gravity.END:Gravity.START;
  params.bottomMargin=dp(10);if(right)params.leftMargin=dp(30);else params.rightMargin=dp(30);
  t.setLayoutParams(params);return t;
 }
 void selectSample(){
  highlight(scenarios,((TextView)scenarios.getChildAt(sampleIndex)).getText().toString());
  latency.setText("");custom.setVisibility(sampleIndex==4?View.VISIBLE:View.GONE);platformLabel.setText(sampleIndex==4?"Custom":sampleIndex==3?"Messenger":Channels.names[Math.max(0,sampleIndex-1)]);
  contextBubble.setVisibility(sampleIndex==0?View.VISIBLE:View.GONE);
  sampleBubble.setVisibility(sampleIndex==4?View.GONE:View.VISIBLE);if(sampleIndex!=4)sampleBubble.setText(examples[sampleIndex]);info.setVisibility(View.GONE);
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
    String r=GeminiRetry.run(timeout->Listener.request(secret,body,platform,timeout),()->Controls.open(p),Thread::sleep,System.currentTimeMillis()+60000);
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
   keyStatus.setText(checkSummary());
   memoryStatus.setText(Memory.enabled(this)?"On  ·  View or clear memory":"Paused  ·  Manage memory");
   accessStatus.setText(!allowed?"Permission needed":Listener.connected?"Connected":"Waiting for Android");return;
  }
  if(page==3){updateConnection();return;}
  if(page==4||page==5||page==6)return;
  String stamp=p.getString(ActivityLog.KEY,"initial")+android.text.format.DateFormat.format("dd MM",System.currentTimeMillis());
  if(!stamp.equals(lastLog)){lastLog=stamp;recent();}
  if(page==2)return;
  int count=0;
  for(int i=0;i<3;i++){
   boolean enabled=Channels.enabled(p,i),exists=available(i);
   if(enabled&&exists)count++;
   switches[i].setChecked(enabled);
   subtitles[i].setText(!exists?"Tap to install":!enabled?"Off":on&&allowed&&saved&&Listener.connected&&Controls.open(p)?mode():"Paused");
   subtitles[i].setTextColor(enabled&&exists&&on&&allowed&&saved&&Listener.connected&&Controls.open(p)?GREEN:MUTED);
  }
  setup(saved,count>0);drawDrafts();
  boolean window=Controls.open(p);
  boolean ready=window&&on&&saved&&allowed&&count>0&&Listener.connected;
  boolean setupMissing=!saved||!allowed||count==0;
  badge.setText((setupMissing?"SETUP NEEDED":ready?"●  ACTIVE":"●  PAUSED")+"   ·   "+mode());
  heading.setText(!saved?"Connect Gemini":!allowed?"Access needed":count==0?"Choose an app":!on?"Replies paused":!window?"Outside schedule":!Listener.connected?"Connecting…":Controls.approve(p)?"Review drafts":"Auto-reply is on");
  desc.setText(!saved?"Add your API key to start.":!allowed?"Allow notification access to reply.":count==0?"Turn on a messaging app below.":hours()+"   ·   "+count+(count==1?" app":" apps")+" selected");
  power.setText(!saved?"Set up Gemini":!allowed?"Allow access":on?"Pause replies":"Resume replies");
 }
}
