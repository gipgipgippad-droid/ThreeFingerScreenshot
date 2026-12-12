package com.screenshot.threefingers;
import android.app.Activity;
import android.os.*;
import android.content.*;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
public class MainActivity extends Activity {
 private TextView status; private Button action; private Handler handler=new Handler(Looper.getMainLooper());
 private final Runnable tick=new Runnable(){public void run(){update();handler.postDelayed(this,500);}};
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private TextView text(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(0xff263449);return t;}
 private GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
 private void update(){boolean on=ScreenshotService.instance!=null;status.setText(on?"●  Служба активна":"○  Служба не активна");status.setTextColor(on?0xff167342:0xff546174);action.setText(on?"Отключить службу":"Включить службу");}
 @Override protected void onResume(){super.onResume();handler.removeCallbacks(tick);tick.run();}
 @Override protected void onPause(){handler.removeCallbacks(tick);super.onPause();}
 @Override public void onCreate(Bundle b){super.onCreate(b);
 ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dp(20),dp(28),dp(20),dp(24));l.setBackgroundColor(0xfff3f6fa);scroll.addView(l);
 TextView title=text("Скриншот 2.7",30);title.setTypeface(null,Typeface.BOLD);l.addView(title);
 TextView sub=text("Быстрый снимок экрана без изменения сенсорного управления.",16);sub.setPadding(0,dp(8),0,dp(20));l.addView(sub);
 LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(16),dp(16),dp(16),dp(16));panel.setBackground(bg(Color.WHITE,16));l.addView(panel);
 status=text("",18);status.setTypeface(null,Typeface.BOLD);panel.addView(status);
 action=new Button(this);action.setAllCaps(false);action.setTextColor(Color.WHITE);action.setBackground(bg(0xff2165c9,12));LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,dp(52));ap.topMargin=dp(12);panel.addView(action,ap);
 action.setOnClickListener(v->{ScreenshotService s=ScreenshotService.instance;if(s!=null){s.disableSelf();}else startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));});
 SharedPreferences prefs=getSharedPreferences("prefs",0);
 catPanel(l,prefs);
 TextView section=text("Плавающая кнопка",22);section.setTypeface(null,Typeface.BOLD);section.setPadding(0,dp(24),0,dp(12));l.addView(section);
 Switch sw=new Switch(this);sw.setText("Показывать на экране");sw.setTextSize(17);sw.setChecked(prefs.getBoolean("floating",true));l.addView(sw);sw.setOnCheckedChangeListener((v,on)->{prefs.edit().putBoolean("floating",on).apply();refresh();});
 appearance(l,prefs);
 slider(l,"Размер значка","size_px",1,dp(84),dp(prefs.getInt("size",52))," px",prefs);
 slider(l,"Прозрачность (видимость)","alpha",25,100,100,"%",prefs);
 Button reset=new Button(this);reset.setAllCaps(false);reset.setText("Восстановить размер и положение");l.addView(reset);reset.setOnClickListener(v->{prefs.edit().remove("x").remove("y").putInt("size_px",dp(52)).putInt("alpha",100).putBoolean("floating",true).apply();refresh();recreate();});
 TextView help=text("При размере 1 пиксель значок почти невозможно нажать. Восстановите его размер здесь или используйте плитку в шторке.\n\nНажмите кнопку камеры для снимка. Перетащите её в удобное место — положение сохраняется.\n\nДля скриншота из шторки добавьте плитку «Скриншот» через редактирование быстрых настроек.",16);help.setPadding(0,dp(18),0,0);l.addView(help);setContentView(scroll);update();
 }
 private void catPanel(LinearLayout l,SharedPreferences prefs){
 TextView title=text("Кошачий уголок",18);title.setPadding(0,dp(16),0,dp(6));l.addView(title);
 LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(0,dp(4),0,dp(8));l.addView(row);
 ImageView photo=new ImageView(this);photo.setScaleType(ImageView.ScaleType.CENTER_CROP);photo.setBackground(bg(0xffe6eaf0,16));photo.setClipToOutline(true);row.addView(photo,new LinearLayout.LayoutParams(dp(110),dp(90)));
 java.io.File file=new java.io.File(getFilesDir(),"cat_photo.jpg");
 if(file.exists())photo.setImageURI(android.net.Uri.fromFile(file));else {
 try(java.io.InputStream in=getAssets().open("cat_photo.b64");java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream()){
 byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);
 byte[] bytes=android.util.Base64.decode(out.toByteArray(),android.util.Base64.DEFAULT);
 photo.setImageBitmap(android.graphics.BitmapFactory.decodeByteArray(bytes,0,bytes.length));
 }catch(Exception e){photo.setImageResource(android.R.drawable.ic_menu_gallery);}
 }
 TextView caption=text("🐱  😺  🐾\nФото уже встроено. Нажмите, чтобы заменить.",15);caption.setPadding(dp(12),0,0,0);row.addView(caption,new LinearLayout.LayoutParams(0,-2,1));
 photo.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,42);});
 }
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==42&&result==RESULT_OK&&data!=null&&data.getData()!=null){try(java.io.InputStream in=getContentResolver().openInputStream(data.getData())){android.graphics.BitmapFactory.Options opt=new android.graphics.BitmapFactory.Options();opt.inSampleSize=2;android.graphics.Bitmap bitmap=android.graphics.BitmapFactory.decodeStream(in,null,opt);if(bitmap==null)return;float factor=Math.min(1f,600f/Math.max(bitmap.getWidth(),bitmap.getHeight()));android.graphics.Bitmap scaled=android.graphics.Bitmap.createScaledBitmap(bitmap,Math.max(1,Math.round(bitmap.getWidth()*factor)),Math.max(1,Math.round(bitmap.getHeight()*factor)),true);try(java.io.FileOutputStream out=openFileOutput("cat_photo.jpg",MODE_PRIVATE)){scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG,90,out);}recreate();}catch(Exception e){Toast.makeText(this,"Не удалось открыть фото",Toast.LENGTH_SHORT).show();}}}
 private void appearance(LinearLayout l,SharedPreferences prefs){
 TextView h=text("Цвет и значок",18);h.setPadding(0,dp(16),0,dp(8));l.addView(h);
 CameraIcon preview=new CameraIcon(this);LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(dp(64),dp(64));pp.gravity=Gravity.CENTER; l.addView(preview,pp);
 final CameraIcon[] choices=new CameraIcon[CameraIcon.NAMES.length];
 final LinearLayout[] cells=new LinearLayout[choices.length];
 Runnable redraw=()->{
 int color=prefs.getInt("icon_color",0xff808080),kind=prefs.getInt("icon_kind",0);
 preview.configure(color,kind);
 for(int i=0;i<choices.length;i++){if(choices[i]==null)continue;choices[i].configure(color,i);
 int background=(Color.red(color)*299+Color.green(color)*587+Color.blue(color)*114)/1000>190?0xff394452:0xffe6eaf0;
 choices[i].setBackground(bg(background,8));
 GradientDrawable border=bg(Color.WHITE,12);border.setStroke(dp(i==kind?3:1),i==kind?0xff2165c9:0xffccd3dd);
 cells[i].setBackground(border);cells[i].setSelected(i==kind);}
 refresh();};
 TextView guide=text("Нажмите на нужный значок",15);l.addView(guide);
 for(int start=0;start<choices.length;start+=4){
 LinearLayout row=new LinearLayout(this);l.addView(row,new LinearLayout.LayoutParams(-1,-2));
 for(int col=0;col<4;col++){int i=start+col;LinearLayout cell=new LinearLayout(this);cell.setOrientation(1);cell.setGravity(Gravity.CENTER);
 LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,dp(100),1);cp.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(cell,cp);
 if(i>=choices.length)continue;final int index=i;cells[i]=cell;
 CameraIcon glyph=new CameraIcon(this);choices[i]=glyph;
 cell.addView(glyph,new LinearLayout.LayoutParams(dp(42),dp(42)));
 TextView label=text(CameraIcon.NAMES[i],12);label.setGravity(Gravity.CENTER);label.setMaxLines(2);
 cell.addView(label,new LinearLayout.LayoutParams(-1,-2));cell.setContentDescription(CameraIcon.NAMES[i]);
 cell.setOnClickListener(v->{prefs.edit().putInt("icon_kind",index).apply();redraw.run();});}}
 redraw.run();
 int[] colors={0xff808080,0xff000000,0xffffffff,0xffe53935,0xfffb8c00,0xffffd600,0xff43a047,0xff2196f3,0xff8e24aa,0xffec407a};
 String[] names={"Серый","Чёрный","Белый","Красный","Оранжевый","Жёлтый","Зелёный","Синий","Фиолетовый","Розовый"};
 for(int row=0;row<2;row++){LinearLayout line=new LinearLayout(this);line.setOrientation(0);l.addView(line);for(int i=row*5;i<row*5+5;i++){final int value=colors[i];Button sw=new Button(this);sw.setContentDescription(names[i]);GradientDrawable d=bg(value,24);d.setStroke(dp(1),0xff909090);sw.setBackground(d);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(0,dp(42),1);sp.setMargins(dp(4),dp(4),dp(4),dp(4));line.addView(sw,sp);sw.setOnClickListener(v->{prefs.edit().putInt("icon_color",value).apply();redraw.run();});}}
 Button custom=new Button(this);custom.setAllCaps(false);custom.setText("Свой цвет (HEX)");l.addView(custom);custom.setOnClickListener(v->{EditText e=new EditText(this);e.setSingleLine(true);e.setText(String.format(java.util.Locale.US,"#%06X",prefs.getInt("icon_color",0xff808080)&0xffffff));android.app.AlertDialog dialog=new android.app.AlertDialog.Builder(this).setTitle("Цвет #RRGGBB").setView(e).setNegativeButton("Отмена",null).setPositiveButton("Применить",null).create();dialog.setOnShowListener(x->dialog.getButton(-1).setOnClickListener(y->{String value=e.getText().toString().trim();if(!value.matches("#?[0-9a-fA-F]{6}")){e.setError("Введите 6 шестнадцатеричных цифр");return;}int color=Color.parseColor(value.startsWith("#")?value:"#"+value);prefs.edit().putInt("icon_color",color).apply();redraw.run();dialog.dismiss();}));dialog.show();});
 }
 private void refresh(){if(ScreenshotService.instance!=null)ScreenshotService.instance.refresh();}
 private void slider(LinearLayout l,String name,String key,int min,int max,int def,String unit,SharedPreferences p){
 TextView label=text("",16);label.setPadding(0,dp(12),0,0);l.addView(label);SeekBar bar=new SeekBar(this);bar.setMax(max-min);int value=Math.max(min,Math.min(max,p.getInt(key,def)));bar.setProgress(value-min);label.setText(name+": "+value+unit);l.addView(bar);
 bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int progress,boolean user){int n=progress+min;label.setText(name+": "+n+unit);if(user){p.edit().putInt(key,n).apply();refresh();}}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});
 }
}