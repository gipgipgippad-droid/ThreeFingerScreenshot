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
 private WindowManager wm; private View button; private WindowManager.LayoutParams lp; private boolean capturing; private Handler handler=new Handler(Looper.getMainLooper());
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private SharedPreferences prefs(){return getSharedPreferences("prefs",0);}
 @Override protected void onServiceConnected(){super.onServiceConnected();instance=this;refresh();}
 private void clamp(){Point p=new Point();wm.getDefaultDisplay().getSize(p);lp.x=Math.max(0,Math.min(lp.x,Math.max(0,p.x-lp.width)));lp.y=Math.max(0,Math.min(lp.y,Math.max(0,p.y-lp.height-dp(32))));}
 void refresh(){
 if(wm==null)wm=(WindowManager)getSystemService(WINDOW_SERVICE);
 if(!prefs().getBoolean("floating",true)){remove();return;}
 int size=Math.max(1,Math.min(dp(84),prefs().getInt("size_px",dp(prefs().getInt("size",52)))));
 boolean fresh=button==null;
 if(fresh){
 button=new View(this){
 private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
 @Override protected void onDraw(Canvas c){
  super.onDraw(c);paint.setColor(0xff808080);paint.setStyle(Paint.Style.FILL);
  if(getWidth()<=2||getHeight()<=2){c.drawColor(0xff808080);return;}
  c.save();c.scale(getWidth()/24f,getHeight()/24f);
  Path shape=new Path();shape.addRoundRect(new RectF(1,5,23,21),2,2,Path.Direction.CW);
  shape.addRect(8,2,16,6,Path.Direction.CW);shape.op(circle(),Path.Op.DIFFERENCE);
  c.drawPath(shape,paint);c.drawCircle(12,13,3,paint);c.restore();
 }
 private Path circle(){Path p=new Path();p.addCircle(12,13,5,Path.Direction.CW);return p;}
 };button.setContentDescription("Снимок экрана");button.setBackgroundColor(Color.TRANSPARENT);button.setClickable(true);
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
 button.invalidate();button.setAlpha(prefs().getInt("alpha",100)/100f);button.setVisibility(capturing?View.INVISIBLE:View.VISIBLE);
 try{if(fresh)wm.addView(button,lp);else wm.updateViewLayout(button,lp);}catch(Exception e){remove();}
 }
 @Override public void onConfigurationChanged(Configuration c){super.onConfigurationChanged(c);refresh();}
 void capture(){if(capturing)return;capturing=true;if(button!=null)button.setVisibility(View.INVISIBLE);handler.postDelayed(()->{if(instance!=this)return;boolean ok=performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT);if(!ok)Toast.makeText(this,"Не удалось сделать снимок",Toast.LENGTH_SHORT).show();handler.postDelayed(()->{capturing=false;if(button!=null)button.setVisibility(View.VISIBLE);},900);},350);}
 private void remove(){if(button!=null){try{wm.removeView(button);}catch(Exception ignored){}button=null;}}
 @Override public void onDestroy(){handler.removeCallbacksAndMessages(null);remove();if(instance==this)instance=null;super.onDestroy();}
 @Override public void onAccessibilityEvent(AccessibilityEvent e){}
 @Override public void onInterrupt(){}
}