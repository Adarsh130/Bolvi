package com.adarshpaswan.bolvi;

public final class LabelTest {
 public static void main(String[] args){
  for(boolean enabled:new boolean[]{false,true}){
   for(String input:new String[]{null,"","  ","SKIP","AI · SKIP","AI · "})
    assert ReplyText.outgoing(input,enabled)==null;
   String plain="Haan bhai 😊";
   String expected=enabled?"AI · "+plain:plain;
   for(String prefix:new String[]{"","AI · ","AI: ","ai: AI · "})
    assert expected.equals(ReplyText.outgoing(prefix+plain,enabled));
   assert expected.equals(ReplyText.outgoing(expected,enabled));
   assert plain.equals(ReplyText.format(expected));
  }
  System.out.println("Label on/off, duplicate prefixes, Unicode and skipped replies passed");
 }
}
