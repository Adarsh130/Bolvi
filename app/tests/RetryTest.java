package com.adarshpaswan.bolvi;
import java.util.*;
import java.net.SocketTimeoutException;
public class RetryTest {
 static void scenario(int code,int failures,int expected,String header,boolean cancel)throws Exception{
  int[] tries={0};
  boolean[] active={true};
  List<Long> waits=new ArrayList<>();
  try{
   String result=GeminiRetry.run(t->{
    if(++tries[0]<=failures){
     if(code==0)throw new SocketTimeoutException();
     throw new GeminiRetry.HttpError(code,header);
    }
    return "ok";
   },()->active[0],ms->{waits.add(ms);if(cancel)active[0]=false;},System.currentTimeMillis()+60000);
   assert !cancel&&expected>failures&&result.equals("ok");
  }catch(GeminiRetry.Stale stale){assert cancel;}
   catch(GeminiRetry.HttpError ex){assert !cancel&&ex.code==code&&expected<=failures;}
  assert tries[0]==expected;
  if(waits.size()==2)assert waits.get(1)>waits.get(0);
  if("5".equals(header))assert waits.get(0)>=5000;
 }
 public static void main(String[] args)throws Exception{
  scenario(503,2,3,null,false);
  scenario(503,4,3,null,false);
  scenario(503,1,1,null,true);
  scenario(503,1,2,"5",false);
  scenario(503,1,1,"120",false);
  scenario(429,1,1,null,false);
  scenario(401,1,1,null,false);
  scenario(0,1,2,null,false);
  scenario(502,1,2,null,false);
  scenario(200,0,1,null,false);
  System.out.println("10 retry scenarios passed");
 }
}
