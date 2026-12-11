package com.screenshot.threefingers;
import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
public class CollapseActivity extends Activity {
 @Override protected void onCreate(Bundle b){super.onCreate(b);finish();new Handler(Looper.getMainLooper()).postDelayed(()->{if(ScreenshotService.instance!=null)ScreenshotService.instance.capture();},600);}
}