package com.screenshot.threefingers;
import android.graphics.PointF;
import java.util.ArrayList;
public final class GestureMatcher {
 private static final int N=48;
 private static float dist(PointF a,PointF b){return (float)Math.hypot(a.x-b.x,a.y-b.y);}
 private static PointF[] normalize(ArrayList<PointF> pts){
 float total=0;for(int i=1;i<pts.size();i++)total+=dist(pts.get(i-1),pts.get(i));
 if(total<0.001f)return null;
 PointF[] out=new PointF[N];out[0]=new PointF(pts.get(0).x,pts.get(0).y);int k=1;float traveled=0;
 for(int i=1;i<pts.size()&&k<N;i++){PointF a=pts.get(i-1),b=pts.get(i);float d=dist(a,b);if(d==0)continue;while(k<N&&k*total/(N-1)<=traveled+d){float t=(k*total/(N-1)-traveled)/d;out[k++]=new PointF(a.x+t*(b.x-a.x),a.y+t*(b.y-a.y));}traveled+=d;}
 while(k<N){out[k++]=new PointF(pts.get(pts.size()-1).x,pts.get(pts.size()-1).y);}
 float minX=Float.MAX_VALUE,minY=Float.MAX_VALUE,maxX=-Float.MAX_VALUE,maxY=-Float.MAX_VALUE;
 for(PointF p:out){minX=Math.min(minX,p.x);minY=Math.min(minY,p.y);maxX=Math.max(maxX,p.x);maxY=Math.max(maxY,p.y);}
 float scale=Math.max(maxX-minX,maxY-minY);if(scale==0)return null;
 for(PointF p:out){p.x=(p.x-(minX+maxX)/2)/scale;p.y=(p.y-(minY+maxY)/2)/scale;}return out;
 }
 private static ArrayList<PointF> points(float... xy){ArrayList<PointF> p=new ArrayList<>();for(int i=0;i<xy.length;i+=2)p.add(new PointF(xy[i],xy[i+1]));return p;}
 private static float score(PointF[] a,ArrayList<PointF> b){PointF[] q=normalize(b);float sum=0;for(int i=0;i<N;i++)sum+=dist(a[i],q[i]);return sum/N;}
 public static boolean matches(ArrayList<PointF> p,int mask,float min){
 if(p.size()<5)return false;float x0=Float.MAX_VALUE,y0=Float.MAX_VALUE,x1=-Float.MAX_VALUE,y1=-Float.MAX_VALUE,length=0;for(int i=0;i<p.size();i++){PointF q=p.get(i);x0=Math.min(x0,q.x);y0=Math.min(y0,q.y);x1=Math.max(x1,q.x);y1=Math.max(y1,q.y);if(i>0)length+=dist(q,p.get(i-1));}
 if(Math.min(x1-x0,y1-y0)<min||length<min*2)return false;PointF[] a=normalize(p);if(a==null)return false;
 float best=Float.MAX_VALUE;int kind=-1;float[] scores={score(a,points(0,0,0,1,1,1)),score(a,points(0,0,.5f,1,1,0)),Float.MAX_VALUE,score(a,points(0,0,1,0,0,1,1,1))};
 if(dist(p.get(0),p.get(p.size()-1))<Math.max(x1-x0,y1-y0)*.35f){for(int phase=0;phase<8;phase++)for(int dir:new int[]{-1,1}){ArrayList<PointF> c=new ArrayList<>();for(int i=0;i<=64;i++){double t=phase*Math.PI/4+dir*i*2*Math.PI/64;c.add(new PointF((float)Math.cos(t),(float)Math.sin(t)));}scores[2]=Math.min(scores[2],score(a,c));}}
 for(int i=0;i<4;i++)if(scores[i]<best){best=scores[i];kind=i;}return kind>=0&&best<.19f&&(mask&(1<<kind))!=0;
 }
}