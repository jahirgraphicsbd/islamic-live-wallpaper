package com.jahirgraphicsbd.islamicwallpaper;

import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;
import android.graphics.*;
import android.os.*;
import android.content.SharedPreferences;
import org.json.*;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;

public class IslamicWallpaperService extends WallpaperService {
 @Override public Engine onCreateEngine(){return new ClockEngine();}
 private class ClockEngine extends Engine {
  Handler handler=new Handler(Looper.getMainLooper());
  ExecutorService io=Executors.newSingleThreadExecutor();
  Paint p=new Paint(3); boolean visible; JSONObject prayer;
  String hijriBn="হিজরি তারিখ লোড হচ্ছে...",hijriEn="Loading Hijri date...";
  String weatherBn="আবহাওয়া লোড হচ্ছে...",weatherEn="Loading weather...",loaded="";
  Runnable tick=new Runnable(){public void run(){if(!visible)return;String d=new SimpleDateFormat("dd-MM-yyyy",Locale.US).format(new Date());if(!d.equals(loaded))daily();draw();handler.postDelayed(this,1000);}};
  @Override public void onCreate(SurfaceHolder h){super.onCreate(h);daily();weather();handler.postDelayed(new Runnable(){public void run(){if(!isDestroyed())weather();handler.postDelayed(this,900000);}},900000);}
  boolean isDestroyed(){return io.isShutdown();}
  @Override public void onVisibilityChanged(boolean v){visible=v;handler.removeCallbacks(tick);if(v)tick.run();}
  @Override public void onSurfaceChanged(SurfaceHolder h,int f,int w,int ht){super.onSurfaceChanged(h,f,w,ht);if(visible)draw();}
  @Override public void onSurfaceDestroyed(SurfaceHolder h){visible=false;handler.removeCallbacks(tick);super.onSurfaceDestroyed(h);}
  @Override public void onDestroy(){visible=false;handler.removeCallbacks(tick);io.shutdownNow();super.onDestroy();}
  String get(String u)throws Exception{HttpURLConnection c=(HttpURLConnection)new URL(u).openConnection();c.setConnectTimeout(10000);c.setReadTimeout(10000);try{BufferedReader b=new BufferedReader(new InputStreamReader(c.getInputStream(),"UTF-8"));StringBuilder s=new StringBuilder();String l;while((l=b.readLine())!=null)s.append(l);b.close();return s.toString();}finally{c.disconnect();}}
  void daily(){io.execute(()->{try{String d=new SimpleDateFormat("dd-MM-yyyy",Locale.US).format(new Date());JSONObject r=new JSONObject(get("https://api.aladhan.com/v1/timingsByCity/"+d+"?city=Shariatpur&country=Bangladesh&method=1&school=1"));if(r.optInt("code")==200){JSONObject data=r.getJSONObject("data");prayer=data.getJSONObject("timings");JSONObject h=data.getJSONObject("date").getJSONObject("hijri");int day=Integer.parseInt(h.optString("day","1")),yr=Integer.parseInt(h.optString("year","1"));String mn=h.getJSONObject("month").optString("en","");hijriBn=bn(day)+" "+monthBn(mn)+" "+bn(yr)+" হিজরি";hijriEn=day+" "+mn+" "+yr+" AH";loaded=d;}}catch(Exception e){e.printStackTrace();}handler.post(this::draw);});}
  void weather(){io.execute(()->{try{String u="https://api.open-meteo.com/v1/forecast?latitude=23.22&longitude=90.35&current=temperature_2m,relative_humidity_2m,weather_code&hourly=precipitation_probability&timezone=Asia%2FDhaka&forecast_days=1";JSONObject r=new JSONObject(get(u)),c=r.getJSONObject("current"),h=r.getJSONObject("hourly");int t=(int)Math.round(c.optDouble("temperature_2m")),hum=c.optInt("relative_humidity_2m"),code=c.optInt("weather_code"),rain=-1;String now=c.optString("time","");JSONArray ts=h.getJSONArray("time"),ps=h.getJSONArray("precipitation_probability");for(int i=0;i<ts.length();i++)if(ts.optString(i).startsWith(now.substring(0,Math.min(13,now.length())))){rain=ps.optInt(i,-1);break;}String[] cond=condition(code);weatherBn="শরীয়তপুর "+bn(t)+"°C "+cond[0]+" | আর্দ্রতা "+bn(hum)+"%"+(rain<0?"":" | বৃষ্টি "+bn(rain)+"%");weatherEn="Shariatpur "+t+"°C "+cond[1]+" | Humidity "+hum+"%"+(rain<0?"":" | Rain "+rain+"%");}catch(Exception e){weatherBn="আবহাওয়ার তথ্য পাওয়া যায়নি";weatherEn="Weather unavailable";}handler.post(this::draw);});}
  String[] condition(int c){if(c==0)return new String[]{"পরিষ্কার আকাশ","Clear sky"};if(c<=2)return new String[]{"আংশিক মেঘলা","Partly cloudy"};if(c==3)return new String[]{"মেঘলা","Overcast"};if(c==45||c==48)return new String[]{"কুয়াশা","Fog"};if(c<=55)return new String[]{"গুঁড়ি বৃষ্টি","Drizzle"};if(c<=65)return new String[]{"বৃষ্টি","Rain"};if(c<=82)return new String[]{"বৃষ্টির ঝরনা","Rain showers"};if(c>=95)return new String[]{"বজ্রবৃষ্টি","Thunderstorm"};return new String[]{"আবহাওয়া","Weather"};}
  String monthBn(String s){String m=s.toLowerCase(Locale.ROOT);if(m.contains("muharram"))return "মুহাররম";if(m.contains("safar"))return "সফর";if(m.contains("jumada"))return m.contains("awwal")?"জমাদিউল আউয়াল":"জমাদিউস সানি";if(m.contains("rabi")&&m.contains("awwal"))return "রবিউল আউয়াল";if(m.contains("rabi")&&(m.contains("thani")||m.contains("akhir")))return "রবিউস সানি";if(m.contains("rajab"))return "রজব";if(m.contains("sha"))return "শাবান";if(m.contains("ramadan"))return "রমজান";if(m.contains("shawwal"))return "শাওয়াল";if(m.contains("qadah"))return "জিলকদ";if(m.contains("hijjah"))return "জিলহজ";return s;}
  String bn(int n){return (""+n).replace("0","০").replace("1","১").replace("2","২").replace("3","৩").replace("4","৪").replace("5","৫").replace("6","৬").replace("7","৭").replace("8","৮").replace("9","৯");}
  String bd(Date d){String[] ms={"বৈশাখ","জ্যৈষ্ঠ","আষাঢ়","শ্রাবণ","ভাদ্র","আশ্বিন","কার্তিক","অগ্রহায়ণ","পৌষ","মাঘ","ফাল্গুন","চৈত্র"};Calendar c=Calendar.getInstance();c.setTime(d);int y=c.get(Calendar.YEAR);Calendar a=(Calendar)c.clone(),b=(Calendar)c.clone();a.set(y,3,14,0,0,0);a.set(Calendar.MILLISECOND,0);b.set(y,c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH),0,0,0);b.set(Calendar.MILLISECOND,0);int days=(int)((b.getTimeInMillis()-a.getTimeInMillis())/86400000L),by=y-593;if(days<0){by--;days+=c.getActualMaximum(Calendar.DAY_OF_YEAR);}int[] len={31,31,31,31,31,31,30,30,30,30,29,30};if(c.getActualMaximum(Calendar.DAY_OF_YEAR)==366)len[10]=30;int m=0;while(m<11&&days>=len[m]){days-=len[m++];}return bn(days+1)+" "+ms[m]+" "+bn(by)+" বঙ্গাব্দ";}
  String raw(String k){return prayer==null?"--:--":prayer.optString(k,"--:--");}
  String tm(String k,boolean b){try{String[] a=raw(k).split(":");int h=Integer.parseInt(a[0]),m=Integer.parseInt(a[1].substring(0,2)),h12=h%12;if(h12==0)h12=12;String s=String.format(Locale.US,"%02d:%02d %s",h12,m,h>=12?"PM":"AM");return b?s.replace("0","০").replace("1","১").replace("2","২").replace("3","৩").replace("4","৪").replace("5","৫").replace("6","৬").replace("7","৭").replace("8","৮").replace("9","৯"):s;}catch(Exception e){return "--:--";}}
  String[] next(boolean b){String[] k={"Fajr","Dhuhr","Asr","Maghrib","Isha"},bnN={"ফজর","যোহর","আসর","মাগরিব","ইশা"};long now=System.currentTimeMillis(),best=Long.MAX_VALUE;int ix=0;Calendar c=Calendar.getInstance();for(int i=0;i<k.length;i++)try{String[] a=raw(k[i]).split(":");c.setTimeInMillis(now);c.set(Calendar.HOUR_OF_DAY,Integer.parseInt(a[0]));c.set(Calendar.MINUTE,Integer.parseInt(a[1].substring(0,2)));c.set(Calendar.SECOND,0);long z=c.getTimeInMillis();if(z>now&&z<best){best=z;ix=i;}}catch(Exception ignored){}if(best==Long.MAX_VALUE){try{String[] a=raw("Fajr").split(":");c.setTimeInMillis(now);c.add(Calendar.DAY_OF_YEAR,1);c.set(Calendar.HOUR_OF_DAY,Integer.parseInt(a[0]));c.set(Calendar.MINUTE,Integer.parseInt(a[1].substring(0,2)));best=c.getTimeInMillis();}catch(Exception e){best=now+3600000;}}long d=Math.max(0,(best-now)/1000);String countdown=String.format(Locale.US,"%02d:%02d:%02d",d/3600,(d%3600)/60,d%60);return new String[]{b?bnN[ix]:k[ix],b?bn(Integer.parseInt(String.format(Locale.US,"%02d",d/3600)))+":"+bn(Integer.parseInt(String.format(Locale.US,"%02d",(d%3600)/60)))+":"+bn(Integer.parseInt(String.format(Locale.US,"%02d",d%60))):countdown};}
  void text(Canvas c,String s,float x,float y,float z,int color,boolean bold){p.setColor(color);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(z);p.setTypeface(Typeface.create(bold?"sans-serif-medium":"sans-serif",0));c.drawText(s,x,y,p);}
  void rr(Canvas c,float l,float t,float r,float b,float rad,int color,boolean stroke){
   p.setColor(color);p.setStyle(stroke?Paint.Style.STROKE:Paint.Style.FILL);p.setStrokeWidth(1.1f);c.drawRoundRect(l,t,r,b,rad,rad,p);p.setStyle(Paint.Style.FILL);
  }
  void leftText(Canvas c,String s,float x,float y,float z,int color,boolean bold){
   p.setColor(color);p.setTextAlign(Paint.Align.LEFT);p.setTextSize(z);p.setTypeface(Typeface.create(bold?"sans-serif-medium":"sans-serif",0));c.drawText(s,x,y,p);
  }
  void draw(){
   SurfaceHolder sh=getSurfaceHolder();Canvas c=null;
   try{
    c=sh.lockCanvas();if(c==null)return;
    int w=c.getWidth(),h=c.getHeight();
    SharedPreferences sp=getSharedPreferences("WallpaperSettings",MODE_PRIVATE);
    boolean b=sp.getString("language","bn").equals("bn");
    int th=Math.max(0,Math.min(5,sp.getInt("theme",0)));
    int[][] co={{0xFF003E37,0xFFD4AF37,0xFFE1DCC3},{0xFFF2E8D5,0xFF171717,0xFF5A5041},{0xFFF5DCE5,0xFF172B4D,0xFF50465A},{0xFF172B4D,0xFFE8C978,0xFFCDD2E1},{0xFF282828,0xFFE8E8E8,0xFFB4B4B4},{0xFFE6E8DC,0xFF526044,0xFF646955}};
    int bg=co[th][0],gold=co[th][1],light=co[th][2];
    c.drawColor(bg);
    float margin=Math.max(18f,w*.045f),cw=w-2*margin,ch=cw*1.48f;
    float maxH=h*.88f;if(ch>maxH){ch=maxH;cw=ch/1.48f;}
    float l=(w-cw)/2f,t=(h-ch)/2f,r=l+cw,bot=t+ch;
    float u=cw/360f,rad=14*u;
    int panel=th==0?0xFF07372F:(th==1?0xFFF8F1E4:(th==2?0xFFF9E7ED:(th==3?0xFF203653:(th==4?0xFF333333:0xFFEDF0E5))));
    int tile=th==0?0xFF123F35:(th==1?0xFFEDE2CF:(th==2?0xFFF2D8E2:(th==3?0xFF293F5C:(th==4?0xFF3B3B3B:0xFFDDE3D3))));
    rr(c,l,t,r,bot,rad,panel,true);
    Date now=new Date();Locale loc=b?new Locale("bn","BD"):Locale.ENGLISH;
    float pad=16*u,innerL=l+pad,innerR=r-pad;
    String ownerName=sp.getString("owner_name","MD. JAHIRUL ISLAM");
    p.setTextAlign(Paint.Align.LEFT);p.setTextSize(13.5f*u);p.setTypeface(Typeface.create("sans-serif-medium",0));
    float nameSize=13.5f*u;
    while(p.measureText(ownerName)>cw-112*u && nameSize>8*u){nameSize-=.5f*u;p.setTextSize(nameSize);}
    leftText(c,ownerName,innerL,t+36*u,nameSize,light,true);
    float wx=innerR-78*u,wy=t+16*u;
    rr(c,wx,wy,innerR,wy+98*u,9*u,tile,true);
    text(c,"☀",wx+39*u,wy+24*u,21*u,gold,true);
    text(c,weatherBn.contains("°C")?weatherBn.substring(weatherBn.indexOf("°C")-2,weatherBn.indexOf("°C")+2):"--°C",wx+39*u,wy+51*u,15*u,light,true);
    String weatherShort=b?weatherBn:weatherEn;
    text(c,weatherShort.length()>23?weatherShort.substring(0,23):weatherShort,wx+39*u,wy+68*u,6.5f*u,light,false);
    text(c,b?"শরীয়তপুর":"Shariatpur",wx+39*u,wy+82*u,7*u,gold,false);
    String clock=new SimpleDateFormat("hh:mm:ss a",loc).format(now);
    leftText(c,clock,innerL,t+84*u,37*u,gold,true);
    leftText(c,new SimpleDateFormat("EEEE, dd MMMM yyyy",loc).format(now),innerL,t+105*u,12*u,light,false);
    float rowY=t+139*u;
    leftText(c,bd(now),innerL,rowY,12*u,gold,true);
    p.setTextAlign(Paint.Align.RIGHT);p.setTextSize(8*u);p.setTypeface(Typeface.create("sans-serif",0));p.setColor(light);
    c.drawText(b?hijriBn:hijriEn,innerR,rowY,p);
    p.setColor(gold);p.setStrokeWidth(.7f*u);c.drawLine(innerL,rowY+13*u,innerR,rowY+13*u,p);
    text(c,b?"শরীয়তপুর, বাংলাদেশ":"Shariatpur, Bangladesh",w/2f,rowY+30*u,9*u,light,false);
    text(c,b?"নামাজের সময়সূচি":"PRAYER TIMES",w/2f,rowY+52*u,13*u,gold,true);
    String[] keys={"Fajr","Sunrise","Dhuhr","Asr","Maghrib","Isha"};
    String[] bnNames={"ফজর","সূর্যোদয়","যোহর","আসর","মাগরিব","ইশা"};
    float gap=7*u,gridTop=rowY+64*u,cellW=(cw-2*pad-gap*2)/3f,cellH=67*u;
    for(int i=0;i<6;i++){
     int col=i%3,row=i/3;float x=innerL+col*(cellW+gap),y=gridTop+row*(cellH+6*u);
     rr(c,x,y,x+cellW,y+cellH,8*u,tile,true);
     text(c,new String[]{"☀","☼","☀","☀","☾","☾"}[i],x+cellW/2,y+22*u,14*u,gold,false);
     text(c,b?bnNames[i]:keys[i],x+cellW/2,y+42*u,11*u,light,true);
     text(c,tm(keys[i],b),x+cellW/2,y+56*u,11*u,gold,true);
    }
    float nextY=gridTop+2*(cellH+6*u)+5*u;
    String[] nx=next(b);
    rr(c,innerL,nextY,innerR,nextY+34*u,7*u,tile,true);
    leftText(c,b?"পরবর্তী নামাজ: "+nx[0]:"Next prayer: "+nx[0],innerL+9*u,nextY+22*u,9.5f*u,gold,true);
    p.setTextAlign(Paint.Align.RIGHT);p.setTextSize(16*u);p.setTypeface(Typeface.create("sans-serif-medium",0));p.setColor(light);c.drawText(nx[1],innerR-9*u,nextY+23*u,p);
    float boxY=nextY+44*u,boxGap=8*u,boxW=(cw-2*pad-boxGap)/2f,boxH=76*u;
    rr(c,innerL,boxY,innerL+boxW,boxY+boxH,8*u,tile,true);
    rr(c,innerL+boxW+boxGap,boxY,innerR,boxY+boxH,8*u,tile,true);
    text(c,"☾",innerL+boxW/2,boxY+28*u,19*u,gold,true);
    text(c,b?"সেহরির শেষ সময়":"SEHRI ENDS",innerL+boxW/2,boxY+48*u,9.5f*u,light,true);
    text(c,tm("Fajr",b),innerL+boxW/2,boxY+65*u,11.5f*u,gold,true);
    float ix=innerL+boxW+boxGap;
    text(c,"🌅",ix+boxW/2,boxY+28*u,16*u,gold,true);
    text(c,b?"ইফতারের সময়":"IFTAR TIME",ix+boxW/2,boxY+48*u,9.5f*u,light,true);
    text(c,tm("Maghrib",b),ix+boxW/2,boxY+65*u,11.5f*u,gold,true);
    text(c,b?"শরীয়তপুর, বাংলাদেশ":"Shariatpur, Bangladesh",w/2f,bot-15*u,8*u,light,false);
   }catch(Exception e){e.printStackTrace();}
   finally{if(c!=null)sh.unlockCanvasAndPost(c);}
  }
 }
}