package com.screenshot.threefingers;
import android.app.Activity;
import android.os.*;
import android.content.*;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
public class MainActivity extends Activity {
 private TextView status; private Button action; private Handler handler=new Handler(Looper.getMainLooper());
 private final Runnable tick=new Runnable(){public void run(){update();handler.postDelayed(this,500);}};
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private TextView text(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(0xff263449);return t;}
 private GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
 private void update(){boolean on=ScreenshotService.instance!=null;status.setText(on?"●  Служба активна":"○  Служба не активна");status.setTextColor(on?0xff167342:0xff546174);action.setText(on?"Отключить службу":"Включить службу");}
 @Override protected void onResume(){super.onResume();handler.removeCallbacks(tick);tick.run();}
 @Override protected void onPause(){handler.removeCallbacks(tick);super.onPause();}
 @Override public void onCreate(Bundle b){super.onCreate(b);
 ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dp(20),dp(28),dp(20),dp(24));l.setBackgroundColor(0xfff3f6fa);scroll.addView(l);
 TextView title=text("Скриншот 2.2",30);title.setTypeface(null,Typeface.BOLD);l.addView(title);
 TextView sub=text("Быстрый снимок экрана без изменения сенсорного управления.",16);sub.setPadding(0,dp(8),0,dp(20));l.addView(sub);
 LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(16),dp(16),dp(16),dp(16));panel.setBackground(bg(Color.WHITE,16));l.addView(panel);
 status=text("",18);status.setTypeface(null,Typeface.BOLD);panel.addView(status);
 action=new Button(this);action.setAllCaps(false);action.setTextColor(Color.WHITE);action.setBackground(bg(0xff2165c9,12));LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,dp(52));ap.topMargin=dp(12);panel.addView(action,ap);
 action.setOnClickListener(v->{ScreenshotService s=ScreenshotService.instance;if(s!=null){s.disableSelf();}else startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));});
 SharedPreferences prefs=getSharedPreferences("prefs",0);
 TextView section=text("Плавающая кнопка",22);section.setTypeface(null,Typeface.BOLD);section.setPadding(0,dp(24),0,dp(12));l.addView(section);
 Switch sw=new Switch(this);sw.setText("Показывать на экране");sw.setTextSize(17);sw.setChecked(prefs.getBoolean("floating",true));l.addView(sw);sw.setOnCheckedChangeListener((v,on)->{prefs.edit().putBoolean("floating",on).apply();refresh();});
 slider(l,"Размер значка","size_px",1,dp(84),dp(prefs.getInt("size",52))," px",prefs);
 slider(l,"Прозрачность (видимость)","alpha",25,100,100,"%",prefs);
 Button reset=new Button(this);reset.setAllCaps(false);reset.setText("Восстановить размер и положение");l.addView(reset);reset.setOnClickListener(v->{prefs.edit().remove("x").remove("y").putInt("size_px",dp(52)).putInt("alpha",100).putBoolean("floating",true).apply();refresh();recreate();});
 TextView help=text("При размере 1 пиксель значок почти невозможно нажать. Восстановите его размер здесь или используйте плитку в шторке.\n\nНажмите кнопку камеры для снимка. Перетащите её в удобное место — положение сохраняется.\n\nДля скриншота из шторки добавьте плитку «Скриншот» через редактирование быстрых настроек.",16);help.setPadding(0,dp(18),0,0);l.addView(help);setContentView(scroll);update();
 }
 private void refresh(){if(ScreenshotService.instance!=null)ScreenshotService.instance.refresh();}
 private void slider(LinearLayout l,String name,String key,int min,int max,int def,String unit,SharedPreferences p){
 TextView label=text("",16);label.setPadding(0,dp(12),0,0);l.addView(label);SeekBar bar=new SeekBar(this);bar.setMax(max-min);int value=Math.max(min,Math.min(max,p.getInt(key,def)));bar.setProgress(value-min);label.setText(name+": "+value+unit);l.addView(bar);
 bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int progress,boolean user){int n=progress+min;label.setText(name+": "+n+unit);if(user){p.edit().putInt(key,n).apply();refresh();}}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});
 }
}