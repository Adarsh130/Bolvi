package com.adarshpaswan.bolvi;

final class ReplyText {
 static String format(String answer){
  if(answer==null)return null;
  String text=answer.trim().replaceFirst("(?i)^(?:AI\\s*[·:]\\s*)+","").trim();
  return text.isEmpty()||text.equalsIgnoreCase("SKIP")?null:text;
 }
 static boolean echo(String role,String text,long at,String earlierRole,String earlierText,long earlierTime){
  return "owner".equals(role)&&"assistant".equals(earlierRole)&&text.equals(earlierText)
   &&Math.abs(at-earlierTime)<15000;
 }
}
