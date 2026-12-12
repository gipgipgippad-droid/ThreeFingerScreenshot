package com.screenshot.threefingers;
import android.service.quicksettings.TileService;
import android.service.quicksettings.Tile;
import android.accessibilityservice.AccessibilityService;
import android.widget.Toast;
import android.os.Handler;
import android.os.Looper;
public class ScreenshotTile extends TileService {
 @Override public void onStartListening(){super.onStartListening();if(getQsTile()!=null){getQsTile().setState(ScreenshotService.instance!=null?Tile.STATE_ACTIVE:Tile.STATE_INACTIVE);getQsTile().updateTile();}}
 @Override public void onClick(){super.onClick();
 if(isLocked()){unlockAndRun(()->captureFromTile());return;}captureFromTile();}
 private void captureFromTile(){
 ScreenshotService s=ScreenshotService.instance;
 if(s==null){Toast.makeText(this,"Включите службу «Скриншот» в специальных возможностях",Toast.LENGTH_LONG).show();return;}
 if(!s.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)){Toast.makeText(this,"Не удалось закрыть шторку",Toast.LENGTH_SHORT).show();return;}
 new Handler(Looper.getMainLooper()).postDelayed(()->{if(ScreenshotService.instance==s)s.capture();},800);
 }
}