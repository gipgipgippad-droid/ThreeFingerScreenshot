package com.screenshot.threefingers;
import android.service.quicksettings.TileService;
import android.service.quicksettings.Tile;
import android.content.Intent;
import android.provider.Settings;
import android.os.Handler;
import android.os.Looper;
public class ScreenshotTile extends TileService {
 @Override public void onStartListening(){super.onStartListening();if(getQsTile()!=null){getQsTile().setState(Tile.STATE_ACTIVE);getQsTile().updateTile();}}
 @Override public void onClick(){super.onClick();if(ScreenshotService.instance==null){startActivityAndCollapse(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));return;}
 startActivityAndCollapse(new Intent(this,CollapseActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}
}