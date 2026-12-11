package com.screenshot.threefingers;
import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.*;
import android.widget.*;
import android.graphics.PixelFormat;
import android.os.*;
public class ScreenshotService extends AccessibilityService {
 static ScreenshotService instance;
 private WindowManager wm; private Button button; private Handler handler=new Handler(Looper.getMainLooper());
 @Override protected void onServiceConnected(){super.onServiceConnected();instance=this;refresh();}
 void refresh(){
  if(wm==null)wm=(WindowManager)getSystemService(WINDOW_SERVICE);
  boolean show=getSharedPreferences("prefs",0).getBoolean("floating",true);
  if(!show){remove();return;} if(button!=null)return;
  button=new Button(this);button.setText("📷");button.setTextSize(20);button.setContentDescription("Снимок экрана");button.setPadding(0,0,0,0);
  int size=(int)(52*getResources().getDisplayMetrics().density);
  WindowManager.LayoutParams lp=new WindowManager.LayoutParams(size,size,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);
  lp.gravity=Gravity.TOP|Gravity.RIGHT;lp.y=(int)(180*getResources().getDisplayMetrics().density);
  button.setOnClickListener(v->capture());
  button.setOnTouchListener(new View.OnTouchListener(){float x,y;int sx,sy;boolean moved;
   public boolean onTouch(View v,MotionEvent e){switch(e.getActionMasked()){
   case MotionEvent.ACTION_DOWN:x=e.getRawX();y=e.getRawY();sx=lp.x;sy=lp.y;moved=false;return true;
   case MotionEvent.ACTION_MOVE:float dx=e.getRawX()-x,dy=e.getRawY()-y;if(Math.abs(dx)+Math.abs(dy)>12)moved=true;if(moved){lp.x=sx-(int)dx;lp.y=sy+(int)dy;wm.updateViewLayout(button,lp);}return true;
   case MotionEvent.ACTION_UP:if(!moved)v.performClick();return true;
   case MotionEvent.ACTION_CANCEL:return true;}return false;}});
  try{wm.addView(button,lp);}catch(Exception e){button=null;}
 }
 void capture(){if(button!=null)button.setVisibility(View.INVISIBLE);handler.postDelayed(()->{if(instance!=this)return;boolean ok=performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT);if(!ok)Toast.makeText(this,"Не удалось сделать снимок",Toast.LENGTH_SHORT).show();handler.postDelayed(()->{if(button!=null)button.setVisibility(View.VISIBLE);},900);},350);}
 private void remove(){if(button!=null){try{wm.removeView(button);}catch(Exception ignored){}button=null;}}
 @Override public void onDestroy(){handler.removeCallbacksAndMessages(null);remove();if(instance==this)instance=null;super.onDestroy();}
 @Override public void onAccessibilityEvent(AccessibilityEvent e){}
 @Override public void onInterrupt(){}
}