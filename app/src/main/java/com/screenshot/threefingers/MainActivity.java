package com.screenshot.threefingers;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.widget.*;
public class MainActivity extends Activity {
 @Override public void onCreate(Bundle b){super.onCreate(b);
 LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(32,48,32,32);
 TextView t=new TextView(this);t.setTextSize(20);t.setText("Скриншот 2.0\n\nВключите службу в специальных возможностях. Нажмите плавающую кнопку камеры для снимка. Удерживайте и перемещайте кнопку.\n\nДля плитки откройте шторку, нажмите редактирование и добавьте «Скриншот».");l.addView(t);
 Button k=new Button(this);k.setText("Включить службу");k.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));l.addView(k);
 Switch s=new Switch(this);s.setText("Плавающая кнопка");s.setChecked(getSharedPreferences("prefs",0).getBoolean("floating",true));s.setOnCheckedChangeListener((v,on)->{getSharedPreferences("prefs",0).edit().putBoolean("floating",on).apply();if(ScreenshotService.instance!=null)ScreenshotService.instance.refresh();});l.addView(s);setContentView(l);
 }
}