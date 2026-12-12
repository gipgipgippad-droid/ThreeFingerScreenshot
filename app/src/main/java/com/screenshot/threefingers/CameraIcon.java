package com.screenshot.threefingers;
import android.content.Context;
import android.graphics.*;
import android.view.View;
public class CameraIcon extends View {
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 private int color=0xff808080,kind=0;
 public static final String[] NAMES={"Фотоаппарат","Контур камеры","Рамка снимка","Круг","Квадрат","Крестик","Звезда","Кошачья мордочка","Кошка — контур","Лапка","Сидящая кошка","Спящий кот","Кот с усами","Весёлый кот","Кот подмигивает","Кот в коробке","Кот и сердце","Кот в профиль","Котёнок","Кошачьи глаза"};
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
 case 11:{
 p.setStyle(Paint.Style.STROKE);c.drawOval(2,10,22,22,p);c.drawArc(6,5,16,16,160,225,false,p);c.drawLine(7,8,7,3,p);c.drawLine(7,3,11,7,p);c.drawLine(13,7,16,4,p);c.drawLine(16,4,16,9,p);c.drawArc(8,10,13,13,0,180,false,p);c.drawArc(15,13,21,20,20,260,false,p);break;}
 case 12:case 13:case 14:case 18:{
 Path face=new Path();face.moveTo(4,10);face.lineTo(3,2);face.lineTo(9,6);face.quadTo(12,5,15,6);face.lineTo(21,2);face.lineTo(20,10);face.quadTo(24,22,12,22);face.quadTo(0,22,4,10);face.close();p.setStyle(Paint.Style.STROKE);c.drawPath(face,p);
 if(kind==13){c.drawArc(6,10,11,15,180,180,false,p);c.drawArc(13,10,18,15,180,180,false,p);c.drawArc(9,14,15,19,0,180,false,p);}else if(kind==14){c.drawLine(6,13,10,13,p);c.drawCircle(16,13,1.3f,p);c.drawArc(9,15,15,19,0,180,false,p);}else{p.setStyle(Paint.Style.FILL);c.drawCircle(8,13,kind==18?2:1.3f,p);c.drawCircle(16,13,kind==18?2:1.3f,p);c.drawCircle(12,16,1,p);p.setStyle(Paint.Style.STROKE);if(kind==12){c.drawLine(1,14,6,16,p);c.drawLine(1,19,6,18,p);c.drawLine(18,16,23,14,p);c.drawLine(18,18,23,19,p);}}break;}
 case 15:{
 p.setStyle(Paint.Style.STROKE);Path f=new Path();f.moveTo(6,11);f.lineTo(6,2);f.lineTo(10,6);f.lineTo(14,6);f.lineTo(18,2);f.lineTo(18,11);c.drawPath(f,p);c.drawRect(3,11,21,23,p);c.drawLine(3,11,12,16,p);c.drawLine(12,16,21,11,p);p.setStyle(Paint.Style.FILL);c.drawCircle(9,9,1,p);c.drawCircle(15,9,1,p);break;}
 case 16:{
 Path heart=new Path();heart.moveTo(12,23);heart.cubicTo(1,16,-1,8,6,8);heart.cubicTo(9,8,11,10,12,12);heart.cubicTo(13,10,15,8,18,8);heart.cubicTo(25,8,23,16,12,23);heart.close();c.drawPath(heart,p);Path ears=new Path();ears.moveTo(5,8);ears.lineTo(5,1);ears.lineTo(11,6);ears.lineTo(13,6);ears.lineTo(19,1);ears.lineTo(19,8);ears.close();c.drawPath(ears,p);break;}
 case 17:{
 Path profile=new Path();profile.moveTo(4,19);profile.quadTo(1,12,6,8);profile.lineTo(6,1);profile.lineTo(12,6);profile.quadTo(17,6,18,11);profile.lineTo(23,14);profile.lineTo(18,17);profile.quadTo(16,23,4,23);profile.close();Path eye=new Path();eye.addCircle(15,11,1.4f,Path.Direction.CW);profile.op(eye,Path.Op.DIFFERENCE);c.drawPath(profile,p);break;}
 case 19:{
 p.setStyle(Paint.Style.STROKE);c.drawOval(1,8,11,16,p);c.drawOval(13,8,23,16,p);p.setStyle(Paint.Style.FILL);c.drawOval(5,9,7,15,p);c.drawOval(17,9,19,15,p);break;}
 default:Path shape=new Path();shape.addRoundRect(new RectF(1,5,23,21),2,2,Path.Direction.CW);shape.addRect(8,2,16,6,Path.Direction.CW);Path lens=new Path();lens.addCircle(12,13,5,Path.Direction.CW);shape.op(lens,Path.Op.DIFFERENCE);c.drawPath(shape,p);c.drawCircle(12,13,3,p);
 }c.restore();
 }
}