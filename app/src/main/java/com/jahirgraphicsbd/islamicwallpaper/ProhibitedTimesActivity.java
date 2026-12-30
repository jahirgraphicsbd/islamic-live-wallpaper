package com.jahirgraphicsbd.islamicwallpaper;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProhibitedTimesActivity extends Activity {
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());
    private LinearLayout content;
    private boolean bn;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        bn = getSharedPreferences("WallpaperSettings", MODE_PRIVATE)
                .getString("language", "bn").equals("bn");
        buildScreen();
        loadTimes();
    }

    private void buildScreen() {
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(24, 30, 24, 24);
        content.setGravity(Gravity.TOP);
        content.setBackgroundColor(Color.rgb(0, 62, 55));

        TextView title = new TextView(this);
        title.setText(bn ? "নামাজের নিষিদ্ধ সময়" : "Prohibited Prayer Times");
        title.setTextColor(Color.rgb(212,175,55));
        title.setTextSize(24);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        content.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText(bn ? "শরীয়তপুর, বাংলাদেশ" : "Shariatpur, Bangladesh");
        subtitle.setTextColor(Color.WHITE);
        subtitle.setTextSize(15);
        subtitle.setGravity(Gravity.CENTER);
        content.addView(subtitle);

        TextView loading = new TextView(this);
        loading.setTag("loading");
        loading.setText(bn ? "সময় লোড হচ্ছে..." : "Loading times...");
        loading.setTextColor(Color.WHITE);
        loading.setTextSize(17);
        loading.setGravity(Gravity.CENTER);
        loading.setPadding(0, 28, 0, 20);
        content.addView(loading);

        TextView note = new TextView(this);
        note.setText(bn
                ? "গুরুত্বপূর্ণ: নিচের সময়গুলো আনুমানিক হিসাব। স্থানীয় নির্ভরযোগ্য আলেম/মসজিদের সময়সূচি অনুসরণ করুন।"
                : "Important: These periods are approximate calculations. Follow a trusted local scholar or mosque timetable.");
        note.setTextColor(Color.rgb(255,220,150));
        note.setTextSize(13);
        note.setPadding(0, 26, 0, 12);
        content.addView(note);

        TextView back = new TextView(this);
        back.setText(bn ? "← মূল মেনুতে ফিরে যান" : "← Back to main menu");
        back.setTextColor(Color.rgb(212,175,55));
        back.setTextSize(16);
        back.setPadding(0, 22, 0, 10);
        back.setOnClickListener(v -> finish());
        content.addView(back);
        setContentView(content);
    }

    private void loadTimes() {
        io.execute(() -> {
            String result;
            try {
                String date = new SimpleDateFormat("dd-MM-yyyy", Locale.US).format(new Date());
                URL url = new URL("https://api.aladhan.com/v1/timingsByCity/" + date
                        + "?city=Shariatpur&country=Bangladesh&method=1&school=1");
                HttpURLConnection con = (HttpURLConnection) url.openConnection();
                con.setConnectTimeout(12000);
                con.setReadTimeout(12000);
                try {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(con.getInputStream(), "UTF-8"));
                    StringBuilder body = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) body.append(line);
                    reader.close();
                    JSONObject root = new JSONObject(body.toString());
                    JSONObject times = root.getJSONObject("data").getJSONObject("timings");
                    Date sunrise = parse(times.getString("Sunrise"));
                    Date dhuhr = parse(times.getString("Dhuhr"));
                    Date maghrib = parse(times.getString("Maghrib"));
                    result = "🌅 " + (bn ? "সূর্যোদয়ের সময়" : "After sunrise")
                            + "\n" + fmt(sunrise) + " – " + fmt(add(sunrise, 15))
                            + "\n" + (bn ? "সূর্য ওঠার পর আনুমানিক ১৫ মিনিট" : "Approximately 15 minutes after sunrise")
                            + "\n\n☀️ " + (bn ? "জাওয়ালের সময়" : "Zawal")
                            + "\n" + fmt(add(dhuhr, -5)) + " – " + fmt(dhuhr)
                            + "\n" + (bn ? "যোহরের আগে আনুমানিক ৫ মিনিট" : "Approximately 5 minutes before Dhuhr")
                            + "\n\n🌇 " + (bn ? "সূর্যাস্তের সময়" : "Before sunset")
                            + "\n" + fmt(add(maghrib, -15)) + " – " + fmt(maghrib)
                            + "\n" + (bn ? "সূর্যাস্তের আগের আনুমানিক ১৫ মিনিট" : "Approximately 15 minutes before sunset");
                } finally { con.disconnect(); }
            } catch (Exception e) {
                result = bn ? "সময় লোড করা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করুন।"
                        : "Could not load times. Please check your internet connection.";
            }
            final String display = result;
            main.post(() -> {
                TextView card = new TextView(this);
                card.setText(display);
                card.setTextColor(Color.WHITE);
                card.setTextSize(17);
                card.setLineSpacing(8, 1.0f);
                card.setPadding(18, 22, 18, 22);
                card.setBackgroundColor(Color.rgb(17, 82, 72));
                content.removeViewAt(2);
                content.addView(card, 2);
            });
        });
    }

    private Date parse(String raw) throws Exception {
        String t = raw.replaceAll("[^0-9:].*", "");
        return new SimpleDateFormat("H:mm", Locale.US).parse(t);
    }
    private Date add(Date d, int minutes) { return new Date(d.getTime() + minutes * 60000L); }
    private String fmt(Date d) {
        String s = new SimpleDateFormat("hh:mm a", Locale.US).format(d);
        return bn ? digits(s.replace("AM","পূর্বাহ্ণ").replace("PM","অপরাহ্ণ")) : s;
    }
    private String digits(String s) {
        String[] en={"0","1","2","3","4","5","6","7","8","9"};
        String[] bd={"০","১","২","৩","৪","৫","৬","৭","৮","৯"};
        for(int i=0;i<10;i++) s=s.replace(en[i],bd[i]);
        return s;
    }
    @Override protected void onDestroy() { io.shutdownNow(); super.onDestroy(); }
}