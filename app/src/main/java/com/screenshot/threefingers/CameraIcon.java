package com.screenshot.threefingers;
import android.content.Context;
import android.graphics.*;
import android.view.View;
public class CameraIcon extends View {
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 private int color=0xff808080,kind=0;
 public static final String[] NAMES={"Фотоаппарат","Контур камеры","Рамка снимка","Круг","Квадрат","Крестик","Звезда"};
 public CameraIcon(Context c){super(c);}
 public void configure(int color,int kind){this.color=color;this.kind=kind;invalidate();}
 @Override protected void onDraw(Canvas c){
 super.onDraw(c);p.setColor(color);p.setStyle(Paint.Style.FILL);p.setStrokeWidth(1.8f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
 if(getWidth()<=2||getHeight()<=2){c.drawColor(color);return;}
 c.save();c.scale(getWidth()/24f,getHeight()/24f);
 switch(kind){
 case 1:p.setStyle(Paint.Style.STROKE);c.drawRoundRect(2,6,22,21,2,2,p);c.drawLine(8,3,16,3,p);c.drawCircle(12,13,4,p);break;
 case 2:p.setStyle(Paint.Style.STROKE);for(int i=0;i<4;i++){c.save();c.rotate(i*90,12,12);c.drawLine(3,8,3,3,p);c.drawLine(3,3,8,3,p);c.restore();}break;
 case 3:c.drawCircle(12,12,10,p);break;
 case 4:c.drawRect(2,2,22,22,p);break;
 case 5:p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);c.drawLine(5,5,19,19,p);c.drawLine(19,5,5,19,p);break;
 case 6:Path star=new Path();for(int i=0;i<10;i++){double a=Math.PI*i/5-Math.PI/2;float rad=i%2==0?11:4.8f;float x=12+(float)Math.cos(a)*rad,y=12+(float)Math.sin(a)*rad;if(i==0)star.moveTo(x,y);else star.lineTo(x,y);}star.close();c.drawPath(star,p);break;
 default:Path shape=new Path();shape.addRoundRect(new RectF(1,5,23,21),2,2,Path.Direction.CW);shape.addRect(8,2,16,6,Path.Direction.CW);Path lens=new Path();lens.addCircle(12,13,5,Path.Direction.CW);shape.op(lens,Path.Op.DIFFERENCE);c.drawPath(shape,p);c.drawCircle(12,13,3,p);
 }c.restore();
 }
}