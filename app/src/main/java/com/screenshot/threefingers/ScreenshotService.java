package com.screenshot.threefingers;
import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.*;
import android.widget.*;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
public class ScreenshotService extends AccessibilityService {
 static ScreenshotService instance;
 private View gestureZone; private WindowManager wm; private CameraIcon button; private WindowManager.LayoutParams lp; private boolean capturing; private Handler handler=new Handler(Looper.getMainLooper());
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private SharedPreferences prefs(){return getSharedPreferences("prefs",0);}
 @Override protected void onServiceConnected(){super.onServiceConnected();instance=this;refresh();}
 private void clamp(){Point p=new Point();wm.getDefaultDisplay().getSize(p);lp.x=Math.max(0,Math.min(lp.x,Math.max(0,p.x-lp.width)));lp.y=Math.max(0,Math.min(lp.y,Math.max(0,p.y-lp.height-dp(32))));}
 void refresh(){
 if(wm==null)wm=(WindowManager)getSystemService(WINDOW_SERVICE);
 refreshGestureZone();
 if(!prefs().getBoolean("floating",true)){remove();return;}
 int size=Math.max(1,Math.min(dp(84),prefs().getInt("size_px",dp(prefs().getInt("size",52)))));
 boolean fresh=button==null;
 if(fresh){
 button=new CameraIcon(this);button.setContentDescription("Снимок экрана");button.setBackgroundColor(Color.TRANSPARENT);button.setClickable(true);
 lp=new WindowManager.LayoutParams(size,size,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);
 lp.gravity=Gravity.TOP|Gravity.RIGHT;
 button.setOnClickListener(v->capture());
 button.setOnTouchListener(new View.OnTouchListener(){float x,y;int sx,sy;boolean moved;
 public boolean onTouch(View v,MotionEvent e){switch(e.getActionMasked()){
 case MotionEvent.ACTION_DOWN:x=e.getRawX();y=e.getRawY();sx=lp.x;sy=lp.y;moved=false;return true;
 case MotionEvent.ACTION_MOVE:float dx=e.getRawX()-x,dy=e.getRawY()-y;if(Math.abs(dx)+Math.abs(dy)>ViewConfiguration.get(ScreenshotService.this).getScaledTouchSlop())moved=true;if(moved){lp.x=sx-(int)dx;lp.y=sy+(int)dy;clamp();wm.updateViewLayout(button,lp);}return true;
 case MotionEvent.ACTION_UP:if(!moved)v.performClick();else save();return true;
 case MotionEvent.ACTION_CANCEL:if(moved)save();return true;}return false;}
 private void save(){prefs().edit().putInt("x",lp.x).putInt("y",lp.y).apply();}});
 }
 lp.width=size;lp.height=size;lp.x=prefs().getInt("x",dp(8));lp.y=prefs().getInt("y",dp(180));clamp();
 button.configure(prefs().getInt("icon_color",0xff808080),prefs().getInt("icon_kind",0));button.setAlpha(prefs().getInt("alpha",100)/100f);button.setVisibility(capturing?View.INVISIBLE:View.VISIBLE);
 try{if(fresh)wm.addView(button,lp);else wm.updateViewLayout(button,lp);}catch(Exception e){remove();}
 }
 @Override public void onConfigurationChanged(Configuration c){super.onConfigurationChanged(c);refresh();}
 void capture(){if(capturing)return;capturing=true;if(gestureZone!=null)gestureZone.setVisibility(View.INVISIBLE);if(button!=null)button.setVisibility(View.INVISIBLE);handler.postDelayed(()->{if(instance!=this)return;boolean ok=performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT);if(!ok)Toast.makeText(this,"Не удалось сделать снимок",Toast.LENGTH_SHORT).show();handler.postDelayed(()->{capturing=false;if(gestureZone!=null)gestureZone.setVisibility(View.VISIBLE);if(button!=null)button.setVisibility(View.VISIBLE);},900);},350);}
 private void removeGestureZone(){if(gestureZone!=null){try{wm.removeView(gestureZone);}catch(Exception ignored){}gestureZone=null;}}
 private void refreshGestureZone(){
 removeGestureZone();if(!prefs().getBoolean("gestures",false)||prefs().getInt("gesture_mask",15)==0)return;
 int w=dp(Math.max(12,Math.min(64,prefs().getInt("gesture_width",24)))),h=dp(Math.max(64,Math.min(240,prefs().getInt("gesture_height",140))));
 Point screen=new Point();wm.getDefaultDisplay().getSize(screen);h=Math.min(h,Math.max(1,screen.y-dp(64)));
 WindowManager.LayoutParams gp=new WindowManager.LayoutParams(w,h,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);
 gp.gravity=Gravity.TOP|(prefs().getInt("gesture_side",0)==0?Gravity.RIGHT:Gravity.LEFT);gp.x=dp(12);gp.y=dp(32)+Math.max(0,screen.y-h-dp(64))*Math.max(0,Math.min(100,prefs().getInt("gesture_y",50)))/100;
 View zone=new View(this);zone.setBackgroundColor(prefs().getBoolean("gesture_visible",true)?0x663080cc:Color.TRANSPARENT);zone.setContentDescription("Зона жестов скриншота");
 zone.setOnTouchListener(new View.OnTouchListener(){final java.util.ArrayList<android.graphics.PointF> pts=new java.util.ArrayList<>();boolean canceled;long start;
 public boolean onTouch(View v,MotionEvent e){switch(e.getActionMasked()){
 case MotionEvent.ACTION_DOWN:pts.clear();canceled=false;start=e.getEventTime();add(e.getRawX(),e.getRawY());return true;
 case MotionEvent.ACTION_POINTER_DOWN:canceled=true;return true;
 case MotionEvent.ACTION_MOVE:if(!canceled){for(int i=0;i<e.getHistorySize();i++)add(e.getHistoricalX(i)+e.getRawX()-e.getX(),e.getHistoricalY(i)+e.getRawY()-e.getY());add(e.getRawX(),e.getRawY());}return true;
 case MotionEvent.ACTION_UP:add(e.getRawX(),e.getRawY());if(!canceled&&e.getEventTime()-start<5000&&GestureMatcher.matches(pts,prefs().getInt("gesture_mask",15),dp(24)))capture();pts.clear();return true;
 case MotionEvent.ACTION_CANCEL:pts.clear();canceled=true;return true;}return true;}
 private void add(float x,float y){if(pts.size()<2048)pts.add(new android.graphics.PointF(x,y));}});
 try{wm.addView(zone,gp);gestureZone=zone;zone.setVisibility(capturing?View.INVISIBLE:View.VISIBLE);}catch(Exception ignored){gestureZone=null;}
 }
 private void remove(){if(button!=null){try{wm.removeView(button);}catch(Exception ignored){}button=null;}}
 @Override public void onDestroy(){handler.removeCallbacksAndMessages(null);removeGestureZone();remove();if(instance==this)instance=null;super.onDestroy();}
 @Override public void onAccessibilityEvent(AccessibilityEvent e){}
 @Override public void onInterrupt(){}
}