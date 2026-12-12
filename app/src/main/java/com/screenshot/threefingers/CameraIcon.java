package com.screenshot.threefingers;
import android.content.Context;
import android.graphics.*;
import android.view.View;
public class CameraIcon extends View {
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 private int color=0xff808080,kind=0;
 public static final String[] NAMES={"Фотоаппарат","Контур камеры","Рамка снимка","Круг","Квадрат","Крестик","Звезда","Кошачья мордочка","Кошка — контур","Лапка","Сидящая кошка"};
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
 case 7:case 8:
 Path cat=new Path();cat.moveTo(3,10);cat.lineTo(3,2);cat.lineTo(9,6);cat.quadTo(12,5,15,6);cat.lineTo(21,2);cat.lineTo(21,10);cat.quadTo(25,21,12,22);cat.quadTo(-1,21,3,10);cat.close();
 if(kind==8){p.setStyle(Paint.Style.STROKE);c.drawPath(cat,p);p.setStyle(Paint.Style.FILL);c.drawCircle(8,13,1.3f,p);c.drawCircle(16,13,1.3f,p);c.drawCircle(12,16,1,p);}else{Path eyes=new Path();eyes.addCircle(8,13,1.4f,Path.Direction.CW);eyes.addCircle(16,13,1.4f,Path.Direction.CW);eyes.addCircle(12,16,1.1f,Path.Direction.CW);cat.op(eyes,Path.Op.DIFFERENCE);c.drawPath(cat,p);}break;
 case 9:c.drawOval(5,11,19,23,p);c.drawOval(1,5,6,12,p);c.drawOval(6,1,11,9,p);c.drawOval(13,1,18,9,p);c.drawOval(18,5,23,12,p);break;
 case 10:Path head=new Path();head.moveTo(5,7);head.lineTo(5,1);head.lineTo(10,4);head.lineTo(14,4);head.lineTo(19,1);head.lineTo(19,7);head.quadTo(20,14,12,14);head.quadTo(4,14,5,7);head.close();c.drawPath(head,p);c.drawOval(6,12,17,23,p);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.4f);Path tail=new Path();tail.moveTo(15,21);tail.cubicTo(24,22,23,13,20,16);c.drawPath(tail,p);break;
 default:Path shape=new Path();shape.addRoundRect(new RectF(1,5,23,21),2,2,Path.Direction.CW);shape.addRect(8,2,16,6,Path.Direction.CW);Path lens=new Path();lens.addCircle(12,13,5,Path.Direction.CW);shape.op(lens,Path.Op.DIFFERENCE);c.drawPath(shape,p);c.drawCircle(12,13,3,p);
 }c.restore();
 }
}