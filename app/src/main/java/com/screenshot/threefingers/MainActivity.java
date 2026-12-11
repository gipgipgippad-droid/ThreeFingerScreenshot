package com.screenshot.threefingers;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.widget.*;
public class MainActivity extends Activity {
 @Override public void onCreate(Bundle b) { super.onCreate(b);
 LinearLayout l=new LinearLayout(this); l.setOrientation(1); l.setPadding(32,48,32,32);
 TextView t=new TextView(this); t.setTextSize(21); t.setText("Скриншот тремя пальцами\n\nПроведите тремя пальцами вниз.\n\nВнимание: служба включает режим исследования касанием, который изменяет обычное управление. Для возврата отключите службу в специальных возможностях.");
 l.addView(t); Button k=new Button(this); k.setText("Настройки специальных возможностей"); k.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))); l.addView(k); setContentView(l);
 }
}