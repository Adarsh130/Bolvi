package com.adarshpaswan.bolvi;
import android.content.SharedPreferences;
final class Channels {
 static final String[] names={"Instagram","WhatsApp","Facebook Messenger"};
 static final String[] packages={"com.instagram.android","com.whatsapp","com.facebook.orca","com.facebook.katana"};
 static int index(String pkg){
  for(int i=0;i<packages.length;i++)if(packages[i].equals(pkg))return Math.min(i,2);
  return -1;
 }
 static boolean enabled(SharedPreferences p,int i){return i>=0&&i<3&&p.getBoolean("channel"+i,false);}
 static boolean live(SharedPreferences p,int i){
  return p.getBoolean("consent",false)&&enabled(p,i)&&p.getBoolean("personal",false)&&p.contains("sealed")&&p.getInt("mode",0)==2;
 }
}
