package com.adarshpaswan.bolvi;
import android.content.*;
public final class DraftReceiver extends BroadcastReceiver {
 public void onReceive(Context c,Intent i){
  if(i.getData()==null)return;
  Drafts.decide(c,i.getData().getLastPathSegment(),"send".equals(i.getAction()));
 }
}
