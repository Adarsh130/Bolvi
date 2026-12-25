package com.adarshpaswan.bolvi;
import java.io.*;
import java.net.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

final class GeminiRetry {
 static final class HttpError extends IOException{
  final int code;
  final long waitMs;
  HttpError(int code,String header){
   this.code=code;
   long delay=0;
   if(header!=null){
    try{delay=TimeUnit.SECONDS.toMillis(Long.parseLong(header.trim()));}
    catch(NumberFormatException ignored){
     try{delay=java.time.ZonedDateTime.parse(header,java.time.format.DateTimeFormatter.RFC_1123_DATE_TIME).toInstant().toEpochMilli()-System.currentTimeMillis();}
     catch(Exception invalid){delay=Long.MAX_VALUE;}
    }
   }
   waitMs=Math.max(0,delay);
  }
 }
 interface Call {String request(int timeout)throws Exception;}
 interface Guard {boolean current();}
 interface Wait {void pause(long ms)throws InterruptedException;}
 static final class Stale extends IOException{}
 static boolean temporary(IOException ex){
  if(ex instanceof HttpError){
   int n=((HttpError)ex).code;
   return n==408||n==500||n==502||n==503||n==504;
  }
  return ex instanceof SocketTimeoutException||ex instanceof SocketException||ex instanceof EOFException||ex instanceof UnknownHostException;
 }
 static String run(Call call,Guard guard,Wait wait,long until)throws Exception{
  for(int attempt=0;;attempt++){
   long remaining=until-System.currentTimeMillis();
   if(remaining<3000||!guard.current())throw new Stale();
   try{
    String response=call.request((int)Math.min(24000,remaining));
    if(!guard.current()||System.currentTimeMillis()>=until)throw new Stale();
    return response;
   }catch(IOException failed){
    if(attempt>=2||!temporary(failed))throw failed;
    long delay=(1800L<<attempt)+ThreadLocalRandom.current().nextInt(600);
    if(failed instanceof HttpError)delay=Math.max(delay,((HttpError)failed).waitMs);
    if(delay>until-System.currentTimeMillis()-4000)throw failed;
    if(!guard.current())throw new Stale();
    wait.pause(delay);
   }
  }
 }
}
