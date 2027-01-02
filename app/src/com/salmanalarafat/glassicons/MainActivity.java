package com.salmanalarafat.glassicons;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;

public class MainActivity extends Activity {
  FrameLayout root; LinearLayout content; FrameLayout navWrap; LinearLayout nav; View pill;
  NavIcon[] navIcons=new NavIcon[4]; TextView[] navLabels=new TextView[4];
  android.animation.ValueAnimator pillAnim; boolean lensPressed=false;
  TextView title; ImageView dotsView; ScrollView scroll; LinearLayout topBar; int headerH=0; boolean backdropDirty=true;
  List<String> icons=new ArrayList<>(); Map<String,String> iconPkg=new HashMap<>(); Map<String,String> nameCache=new HashMap<>();
  Set<String> supported=new HashSet<>(); int mappings=0;
  Handler handler=new Handler(Looper.getMainLooper()); Random rnd=new Random();
  boolean anim=true; int tab=0; Deque<String> stack=new ArrayDeque<>();
  SharedPreferences pref;
  // theme
  int BG,CARD,CARD2,TXT,MUT,ACC,ACC2; boolean dark=true;
  static final int[][] THEMES={{0xFF8AB4FF,0xFF33509E},{0xFF4DD0E1,0xFF00695C},{0xFFB388FF,0xFF4527A0},
    {0xFF69F0AE,0xFF1B5E20},{0xFFFFAB40,0xFFBF360C},{0xFFFF80AB,0xFF880E4F},{0xFFE0E0E0,0xFF424242}};
  static final String[] THEME_NAMES={"Ocean Blue","Teal","Purple","Emerald","Sunset","Rose","Mono"};
  int styleIdx=1; String lang="system"; int themeIdx=-1, modeIdx=2, customColor=0xFF000000; // defaults: Transparency Liquid Glass + black accent //0 dark 1 light 2 system (default)
  int phoneTotal=-1, phoneSupported=0;
  List<ResolveInfo> cachedApps=null; Map<String,String> appLabels=new HashMap<>();
  synchronized void ensureApps(){if(cachedApps!=null)return;
    PackageManager pm=getPackageManager();
    Intent main=new Intent(Intent.ACTION_MAIN); main.addCategory(Intent.CATEGORY_LAUNCHER);
    List<ResolveInfo> apps=pm.queryIntentActivities(main,0);
    for(ResolveInfo ri:apps){try{appLabels.put(ri.activityInfo.packageName,
      ri.loadLabel(pm).toString());}catch(Exception e){}}
    Collections.sort(apps,(a,b)->{String la=appLabels.get(a.activityInfo.packageName);
      String lb=appLabels.get(b.activityInfo.packageName);
      return (la==null?"":la).compareToIgnoreCase(lb==null?"":lb);});
    cachedApps=apps;}
  int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
  String t(String k){String l=lang.equals("system")?Locale.getDefault().getLanguage():lang;
    Map<String,String> m=STR.get(l); if(m!=null&&m.containsKey(k))return m.get(k);
    m=STR.get("en"); return m.containsKey(k)?m.get(k):k;}
  static Map<String,Map<String,String>> STR=new HashMap<>();
  static void S(String l,String...kv){Map<String,String>m=new HashMap<>();for(int i=0;i<kv.length;i+=2)m.put(kv[i],kv[i+1]);STR.put(l,m);}
  static{
   S("en","home","Home","icons","Icons","apply","Apply","request","Request","summary","Summary","share","Share","rate","Rate",
     "settings","Settings","about","About","help","Help","animations","Animations","language","Language","theme","Theme",
     "color","Accent color","font","Font","version","Version","legal","Legal","launchers","Supported Launchers",
     "installed","Installed — Tap to Apply","applied","Installed • Applied","notinstalled","Not installed","all","All","supported","Supported",
     "unsupported","Unsupported","hexagon","Hexagon","tapcover","Tap to view all icons","moreapps","More Apps",
     "links","Links","followfb","Follow on Facebook","followig","Follow on Instagram","reqsel","Request selected",
     "selecthint","Select unsupported apps, then tap the request button","nothing","Nothing here","dark","Dark","light","Light",
     "system","System","english","English","iconcount","icons","mappings","mappings","supportedapps","supported apps",
     "already","Already supported","openlink","Open","back","Back","allapps","All apps on phone","customcolor","Custom color","more","More","brightness","Brightness","uistyle","UI Style","material","Material UI","glass","Transparency Liquid Glass");
   S("bn","home","হোম","icons","আইকন","apply","অ্যাপ্লাই","request","রিকোয়েস্ট","summary","সারাংশ","share","শেয়ার","rate","রেট",
     "settings","সেটিংস","about","সম্পর্কে","help","সাহায্য","animations","অ্যানিমেশন","language","ভাষা","theme","থিম",
     "color","অ্যাকসেন্ট রঙ","font","ফন্ট","version","ভার্সন","legal","আইনি","launchers","সাপোর্টেড লঞ্চার",
     "installed","ইনস্টল আছে — অ্যাপ্লাই করতে ট্যাপ করো","notinstalled","ইনস্টল নেই","all","সব","supported","সাপোর্টেড",
     "unsupported","আনসাপোর্টেড","hexagon","হেক্সাগন","tapcover","সব আইকন দেখতে ট্যাপ করো","moreapps","আরো অ্যাপ",
     "links","লিংক","followfb","Facebook-এ ফলো করো","followig","Instagram-এ ফলো করো","reqsel","সিলেক্ট করা রিকোয়েস্ট করো",
     "selecthint","আনসাপোর্টেড অ্যাপ সিলেক্ট করে রিকোয়েস্ট বাটনে ট্যাপ করো","nothing","কিছু নেই","dark","ডার্ক","light","লাইট",
     "system","সিস্টেম","english","English","iconcount","আইকন","mappings","ম্যাপিং","supportedapps","সাপোর্টেড অ্যাপ",
     "already","ইতিমধ্যে সাপোর্টেড","openlink","খুলো","back","পিছনে");
   S("hi","home","होम","icons","आइकन","apply","लागू करें","request","अनुरोध","summary","सारांश","share","शेयर","rate","रेट",
     "settings","सेटिंग्स","about","बारे में","help","मदद","animations","एनिमेशन","language","भाषा","theme","थीम",
     "color","एक्सेंट रंग","font","फ़ॉन्ट","version","संस्करण","legal","कानूनी","launchers","समर्थित लॉन्चर",
     "installed","इंस्टॉल है — लागू करने के लिए टैप करें","notinstalled","इंस्टॉल नहीं","all","सभी","supported","समर्थित",
     "unsupported","असमर्थित","hexagon","हेक्सागन","tapcover","सभी आइकन देखने के लिए टैप करें","moreapps","और ऐप्स",
     "links","लिंक","followfb","Facebook पर फ़ॉलो करें","followig","Instagram पर फ़ॉलो करें","reqsel","चुने हुए का अनुरोध करें",
     "selecthint","असमर्थित ऐप चुनें, फिर अनुरोध बटन दबाएँ","nothing","कुछ नहीं","dark","डार्क","light","लाइट",
     "system","सिस्टम","english","English","iconcount","आइकन","mappings","मैपिंग","supportedapps","समर्थित ऐप्स",
     "already","पहले से समर्थित","openlink","खोलें","back","वापस");
   S("es","home","Inicio","icons","Iconos","apply","Aplicar","request","Solicitar","summary","Resumen","share","Compartir","rate","Valorar",
     "settings","Ajustes","about","Acerca de","help","Ayuda","animations","Animaciones","language","Idioma","theme","Tema",
     "color","Color de acento","font","Fuente","version","Versión","legal","Legal","launchers","Lanzadores compatibles",
     "installed","Instalado — toca para aplicar","notinstalled","No instalado","all","Todos","supported","Compatibles",
     "unsupported","No compatibles","hexagon","Hexágono","tapcover","Toca para ver todos los iconos","moreapps","Más apps",
     "links","Enlaces","followfb","Sígueme en Facebook","followig","Sígueme en Instagram","reqsel","Solicitar seleccionados",
     "selecthint","Selecciona apps no compatibles y toca solicitar","nothing","Nada aquí","dark","Oscuro","light","Claro",
     "system","Sistema","english","English","iconcount","iconos","mappings","asignaciones","supportedapps","apps compatibles",
     "already","Ya compatible","openlink","Abrir","back","Atrás");
   S("ar","home","الرئيسية","icons","الأيقونات","apply","تطبيق","request","طلب","summary","الملخص","share","مشاركة","rate","تقييم",
     "settings","الإعدادات","about","حول","help","مساعدة","animations","الرسوم المتحركة","language","اللغة","theme","المظهر",
     "color","لون التمييز","font","الخط","version","الإصدار","legal","قانوني","launchers","المشغلات المدعومة",
     "installed","مثبت — اضغط للتطبيق","notinstalled","غير مثبت","all","الكل","supported","مدعوم",
     "unsupported","غير مدعوم","hexagon","سداسي","tapcover","اضغط لعرض كل الأيقونات","moreapps","تطبيقات أخرى",
     "links","روابط","followfb","تابعني على فيسبوك","followig","تابعني على إنستغرام","reqsel","طلب المحدد",
     "selecthint","اختر التطبيقات غير المدعومة ثم اضغط زر الطلب","nothing","لا شيء هنا","dark","داكن","light","فاتح",
     "system","النظام","english","English","iconcount","أيقونات","mappings","تعيينات","supportedapps","تطبيقات مدعومة",
     "already","مدعوم بالفعل","openlink","فتح","back","رجوع");
   S("fr","home","Accueil","icons","Icônes","apply","Appliquer","request","Demander","summary","Résumé","share","Partager","rate","Noter",
     "settings","Paramètres","about","À propos","help","Aide","animations","Animations","language","Langue","theme","Thème",
     "color","Couleur d'accent","font","Police","version","Version","legal","Légal","launchers","Lanceurs pris en charge",
     "installed","Installé — touchez pour appliquer","notinstalled","Non installé","all","Tous","supported","Pris en charge",
     "unsupported","Non pris en charge","hexagon","Hexagone","tapcover","Touchez pour voir toutes les icônes","moreapps","Plus d'apps",
     "links","Liens","followfb","Suivre sur Facebook","followig","Suivre sur Instagram","reqsel","Demander la sélection",
     "selecthint","Sélectionnez les apps non prises en charge","nothing","Rien ici","dark","Sombre","light","Clair",
     "system","Système","english","English","iconcount","icônes","mappings","mappages","supportedapps","apps prises en charge",
     "already","Déjà pris en charge","openlink","Ouvrir","back","Retour");
  }
  void applyTheme(){
    dark = modeIdx==0 || (modeIdx==2 && (getResources().getConfiguration().uiMode & 0x30)==0x20);
    if(themeIdx<0){ACC=customColor; float[] hsv=new float[3]; Color.colorToHSV(customColor,hsv); hsv[2]*=0.55f; ACC2=Color.HSVToColor(hsv);}else{ACC=THEMES[themeIdx][0]; ACC2=THEMES[themeIdx][1];}
    if(dark){BG=0xFF121218;CARD=0xFF1E1E28;CARD2=0xFF2A2A3A;TXT=0xFFFFFFFF;MUT=0xFFB8B8C8;}
    else{BG=0xFFF4F4F8;CARD=0xFFFFFFFF;CARD2=0xFFE6E6F0;TXT=0xFF16161E;MUT=0xFF5A5A6E;
      if(themeIdx==6)ACC=0xFF424242;}
    if(styleIdx==1){ // Transparency Liquid Glass: translucent cards over wallpaper drawn by app itself.
      // NOTE: FLAG_SHOW_WALLPAPER caused crash/shaking glitch on vivo; do not use it.
      BG=dark?0xFF101018:0xFFF4F4F8; CARD=dark?0x59FFFFFF:0x8CFFFFFF; CARD2=dark?0x66FFFFFF:0x99FFFFFF;
    }
    getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER);
    getWindow().setBackgroundDrawable(new ColorDrawable(BG));
    if(styleIdx==1){getWindow().setStatusBarColor(0x00000000);
      getWindow().setNavigationBarColor(0x00000000);
      getWindow().getDecorView().setSystemUiVisibility(
        View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|
        View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }else{getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG);
      // Clear the fullscreen layout flags Liquid Glass set, otherwise the
      // header stays stuck half-clipped under the status bar in Material UI.
      int f0=getWindow().getDecorView().getSystemUiVisibility();
      f0&=~(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        |View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
      getWindow().getDecorView().setSystemUiVisibility(f0);}
    int flags=getWindow().getDecorView().getSystemUiVisibility();
    flags=getWindow().getDecorView().getSystemUiVisibility();
    if(dark)flags&=~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR; else flags|=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
    getWindow().getDecorView().setSystemUiVisibility(flags);
  }
  Typeface face(boolean bold){return bold?Typeface.create(Typeface.DEFAULT,Typeface.BOLD):Typeface.DEFAULT;}
  protected void onCreate(Bundle b){super.onCreate(b);
    pref=getSharedPreferences("p",0);
    // Final v1.0 defaults (same as v44 app): Transparency Liquid Glass,
    // black accent, animations on, system theme. One-time migration so the
    // corrected build opens with these even over the earlier v1.0 install.
    if(!pref.contains("finalV1Defaults")){pref.edit().putInt("style",1).putBoolean("styleV25",true)
      .putInt("theme",-1).putInt("customColor",0xFF000000).putInt("mode",2)
      .putBoolean("anim",true).putBoolean("finalV1Defaults",true).apply();}
    anim=pref.getBoolean("anim",true); themeIdx=pref.getInt("theme",-1); modeIdx=pref.getInt("mode",2);
    customColor=pref.getInt("customColor",0xFF000000); styleIdx=pref.getInt("style",1); if(themeIdx>=THEMES.length)themeIdx=-1;
    lang=pref.getString("lang","system");
    applyTheme(); loadData(); build();
    new Thread(()->{try{ensureApps();}catch(Exception e){}}).start();
    String resume=pref.getString("resume",null);
    if(resume!=null){pref.edit().remove("resume").apply(); stack.push("home");
      if(resume.equals("settings"))showSettings();}
    // First-open image-permission prompt is shown after the splash (see
    // maybeShowWallpaperPermissionPrompt), not as a bare system dialog.
  }
  protected void onResume(){super.onResume();
    if(tab==0&&stack.isEmpty()&&content!=null&&"home".equals(cur))showHome(false);}
  public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);
    if(r==7&&hasImagePermission()){build();} // reload wallpaper now that it can be read
    else if(tab==0&&stack.isEmpty())showHome(false);}
  boolean hasImagePermission(){
    return checkSelfPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE)==0
      || checkSelfPermission("android.permission.READ_MEDIA_IMAGES")==0;}
  // First-open prompt: Transparency Liquid Glass draws the phone wallpaper,
  // which needs image permission. Shown once if the user taps OK or Cancel;
  // if it is dismissed without choosing (back / tap outside / app closed),
  // it may show one more time on the next open - never more than twice.
  void maybeShowWallpaperPermissionPrompt(){
    if(hasImagePermission()){pref.edit().putBoolean("wallpaperPermPromptDoneV11",true).apply();return;}
    if(pref.getBoolean("wallpaperPermPromptDoneV11",false))return;
    int shown=pref.getInt("wallpaperPermPromptCountV11",0);
    if(shown>=2)return;
    pref.edit().putInt("wallpaperPermPromptCountV11",shown+1).apply();
    LinearLayout box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
    box.setGravity(Gravity.CENTER_HORIZONTAL); box.setPadding(dp(22),dp(20),dp(22),dp(16));
    GradientDrawable pbg=popupBg(); pbg.setCornerRadius(dp(24)); box.setBackground(pbg);
    ImageView iv=iconView("ic_pack_launcher",64); box.addView(iv);
    TextView h=tv("Image permission needed",18,true); h.setGravity(Gravity.CENTER);
    h.setPadding(0,dp(12),0,dp(8)); box.addView(h);
    TextView body=mut("Transparency mode needs image permission to show your wallpaper. "
      +"If you don't allow it, Transparency mode won't work properly.");
    body.setGravity(Gravity.CENTER); body.setLineSpacing(0,1.25f); box.addView(body);
    final AlertDialog dlg=new AlertDialog.Builder(this).setView(box).create();
    dlg.setCanceledOnTouchOutside(true); // dismissing without a choice may re-show once
    LinearLayout btnRow=new LinearLayout(this); btnRow.setPadding(0,dp(18),0,dp(2));
    Button cancel=btn("Cancel"); Button ok=btn("OK");
    for(Button bb:new Button[]{cancel,ok}){GradientDrawable tg2=new GradientDrawable();
      tg2.setColor(0x00000000); tg2.setCornerRadius(dp(26));
      tg2.setStroke(dp(1),dark?0x88FFFFFF:0x66000000); bb.setBackground(tg2); bb.setTextColor(TXT);}
    LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,-2,1);
    bp.setMargins(0,0,dp(10),0); cancel.setLayoutParams(bp);
    ok.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
    cancel.setOnClickListener(v->{bubble(v);
      pref.edit().putBoolean("wallpaperPermPromptDoneV11",true).apply(); dlg.dismiss();});
    ok.setOnClickListener(v->{bubble(v);
      pref.edit().putBoolean("wallpaperPermPromptDoneV11",true).apply(); dlg.dismiss();
      try{requestPermissions(new String[]{"android.permission.READ_MEDIA_IMAGES",
        android.Manifest.permission.READ_EXTERNAL_STORAGE},7);}catch(Exception e){}});
    btnRow.addView(cancel); btnRow.addView(ok); box.addView(btnRow);
    dlg.show();
    if(dlg.getWindow()!=null){dlg.getWindow().setBackgroundDrawable(new ColorDrawable(0x00000000));
      dlg.getWindow().setDimAmount(0.72f);}
    if(anim){box.setAlpha(0f);box.setScaleX(.92f);box.setScaleY(.92f);box.setTranslationY(dp(14));
      box.animate().alpha(1).scaleX(1).scaleY(1).translationY(0).setDuration(340)
       .setInterpolator(new android.view.animation.PathInterpolator(0.22f,1f,0.36f,1f)).start();}}
  Bitmap boxBlur(Bitmap src,int r){int w=src.getWidth(),h=src.getHeight();
    int[] px=new int[w*h]; src.getPixels(px,0,w,0,0,w,h);
    int[] tmp=new int[w*h];
    for(int y=0;y<h;y++)for(int x=0;x<w;x++){long R=0,G=0,B=0;int n=0;
      for(int k=-r;k<=r;k++){int xx=Math.max(0,Math.min(w-1,x+k));int c=px[y*w+xx];
        R+=Color.red(c);G+=Color.green(c);B+=Color.blue(c);n++;}
      tmp[y*w+x]=Color.rgb((int)(R/n),(int)(G/n),(int)(B/n));}
    Bitmap out=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
    int[] res=new int[w*h];
    for(int y=0;y<h;y++)for(int x=0;x<w;x++){long R=0,G=0,B=0;int n=0;
      for(int k=-r;k<=r;k++){int yy=Math.max(0,Math.min(h-1,y+k));int c=tmp[yy*w+x];
        R+=Color.red(c);G+=Color.green(c);B+=Color.blue(c);n++;}
      res[y*w+x]=Color.rgb((int)(R/n),(int)(G/n),(int)(B/n));}
    out.setPixels(res,0,w,0,0,w,h); return out;}
  Bitmap blurARGB(Bitmap src,int r){int w=src.getWidth(),h=src.getHeight();
    int[] px=new int[w*h]; src.getPixels(px,0,w,0,0,w,h);
    for(int pass=0;pass<2;pass++){int[] tmp=new int[w*h];
      for(int y=0;y<h;y++)for(int x=0;x<w;x++){long A=0,R=0,G=0,B=0;int n=0;
        for(int k=-r;k<=r;k++){int xx=pass==0?Math.max(0,Math.min(w-1,x+k)):x;
          int yy=pass==0?y:Math.max(0,Math.min(h-1,y+k));int c=px[yy*w+xx];int a=Color.alpha(c);
          A+=a;R+=Color.red(c)*a/255;G+=Color.green(c)*a/255;B+=Color.blue(c)*a/255;n++;}
        int a=(int)(A/n); int rr=a>0?(int)Math.min(255,(R/n)*255/a):0;
        int gg=a>0?(int)Math.min(255,(G/n)*255/a):0; int bb=a>0?(int)Math.min(255,(B/n)*255/a):0;
        tmp[y*w+x]=Color.argb(a,rr,gg,bb);}
      px=tmp;}
    Bitmap out=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
    out.setPixels(px,0,w,0,0,w,h); return out;}
  void updateHeader(int sy){if(topBar==null)return;
    float f=headerH>0?Math.min(1f,sy/(headerH*0.85f)):0f;
    topBar.setTranslationY(-Math.min(sy,headerH));
    topBar.setAlpha(1f-f);
    topBar.setVisibility(f>=1f?View.INVISIBLE:View.VISIBLE);}
  void build(){
    root=new FrameLayout(this); root.setBackgroundColor(BG); root.setClipChildren(false); root.setClipToPadding(false);
    LinearLayout column=new LinearLayout(this); column.setOrientation(LinearLayout.VERTICAL); column.setClipChildren(false); column.setClipToPadding(false);
    if(styleIdx==1){try{Drawable w=WallpaperManager.getInstance(this).getDrawable();
      if(w!=null){Bitmap small=Bitmap.createBitmap(120,213,Bitmap.Config.ARGB_8888);
        Canvas sc=new Canvas(small); w.setBounds(0,0,120,213); w.draw(sc);
        Bitmap blurred=boxBlur(small,7); blurred=boxBlur(blurred,7);
        Bitmap bm=Bitmap.createScaledBitmap(blurred,720,1280,true);
        Canvas cv=new Canvas(bm);
        // Blur only: keep wallpaper colours, just a light veil (never black).
        cv.drawColor(dark?0x2E101018:0x40FFFFFF);
        root.setBackground(new BitmapDrawable(getResources(),bm));}}catch(Exception e){}}
    LinearLayout top=new LinearLayout(this); topBar=top; int sbH=0; if(styleIdx==1){int rid=getResources().getIdentifier("status_bar_height","dimen","android"); if(rid>0)sbH=getResources().getDimensionPixelSize(rid);}
    top.setPadding(dp(18),dp(14)+sbH,dp(10),dp(8));
    if(styleIdx==1){GradientDrawable fade=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
      dark?new int[]{0x59101018,0x1A101018,0x00101018}:new int[]{0x66FFFFFF,0x26FFFFFF,0x00FFFFFF});
      top.setBackground(fade);}else top.setBackgroundColor(BG);
    top.setElevation(0);
    top.setGravity(Gravity.CENTER_VERTICAL);
    title=tv("Hexagon Glass Icon Pack",18,true);
    title.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1)); top.addView(title);
    ImageView dots=new ImageView(this); dotsView=dots;
    dots.setImageResource(getResources().getIdentifier("ic_more_vert_modern","drawable",getPackageName()));
    dots.setColorFilter(TXT);
    dots.setLayoutParams(new LinearLayout.LayoutParams(dp(40),dp(40)));
    dots.setPadding(dp(8),dp(8),dp(8),dp(8)); top.addView(dots);
    dots.setOnTouchListener(new View.OnTouchListener(){public boolean onTouch(View v,MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN){
      v.animate().scaleX(.78f).scaleY(.78f).setDuration(110).start();}
      else if(e.getActionMasked()==MotionEvent.ACTION_UP||e.getActionMasked()==MotionEvent.ACTION_CANCEL){
      v.animate().scaleX(1).scaleY(1).setDuration(280)
       .setInterpolator(new android.view.animation.OvershootInterpolator(2.2f)).start();
      if(e.getActionMasked()==MotionEvent.ACTION_UP)showMenu(v);} return true;}});
    headerH=dp(62)+sbH; // header is an overlay: fades and scrolls away with content
    top.post(()->{if(top.getHeight()>0&&top.getHeight()!=headerH){headerH=top.getHeight();
      if(content!=null)content.setPadding(dp(16),headerH+dp(6),dp(16),dp(132));
      updateHeader(scroll==null?0:scroll.getScrollY());}});
    FrameLayout body=new FrameLayout(this); body.setClipChildren(true); body.setClipToPadding(true); body.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1));
    scroll=new ScrollView(this); scroll.setClipChildren(true); scroll.setClipToPadding(true);
    scroll.setVerticalScrollBarEnabled(false); scroll.setHorizontalScrollBarEnabled(false);
    scroll.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY); scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
    scroll.setLayoutParams(new FrameLayout.LayoutParams(-1,-1));
    scroll.setOnScrollChangeListener((v,x,y,ox,oy)->{updateHeader(y);
      if(navWrap!=null){backdropDirty=true; navWrap.invalidate();}});
    content=new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL);
    content.setPadding(dp(16),headerH+dp(6),dp(16),dp(132)); content.setClipToPadding(true); content.setClipChildren(true);
    scroll.addView(content); body.addView(scroll);
    fabHolder=new FrameLayout(this); fabHolder.setLayoutParams(new FrameLayout.LayoutParams(-1,-1));
    body.addView(fabHolder); column.addView(body);
    root.addView(column,new FrameLayout.LayoutParams(-1,-1));
    root.addView(topBar,new FrameLayout.LayoutParams(-1,-2,Gravity.TOP));
    // pill nav
    navWrap=new GlassNav(this);
    // Capsule (incl. live blur behind it) is drawn in GlassNav.onDraw in
    // BOTH styles, so Material UI gets the same live-blur pill.
    navWrap.setElevation(0);
    navWrap.setClipChildren(false); navWrap.setClipToPadding(false);
    navWrap.setPadding(dp(12),dp(18),dp(12),dp(18));
    FrameLayout.LayoutParams navLp=new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM);
    navLp.setMargins(dp(6),0,dp(6),dp(3)); navWrap.setLayoutParams(navLp);
    pill=new View(this); GradientDrawable pg=new GradientDrawable();
    if(styleIdx==1){pg.setColor(0x00000000);}
    else pg.setColor(ACC2);
    pg.setCornerRadius(dp(30)); pill.setBackground(pg);
    pill.setLayoutParams(new FrameLayout.LayoutParams(dp(10),dp(10)));
    navWrap.addView(pill);
    nav=new LinearLayout(this); nav.setClipChildren(false); nav.setClipToPadding(false); nav.setLayoutParams(new FrameLayout.LayoutParams(-1,-2));
    String[] keys={"home","icons","apply","request"};
    for(int i=0;i<4;i++){final int idx=i;
      LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
      c.setClipChildren(false); c.setClipToPadding(false);
      c.setGravity(Gravity.CENTER); c.setPadding(0,dp(6),0,dp(6));
      c.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
      NavIcon ic=new NavIcon(this,i); ic.setLayoutParams(new LinearLayout.LayoutParams(dp(26),dp(26)));
      TextView lb=tv(t(keys[i]),12,false); lb.setGravity(Gravity.CENTER);
      c.addView(ic); c.addView(lb); navIcons[i]=ic; navLabels[i]=lb;
      c.setOnClickListener(v->{bubble(c); stack.clear(); select(idx,true);});
      nav.addView(c);}
    navWrap.addView(nav); if(styleIdx==1)navWrap.bringChildToFront(pill); root.addView(navWrap);
    nav.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{if((r-l!=or-ol||b-t!=ob-ot)&&(pillAnim==null||!pillAnim.isRunning()))movePill(tab,false);});
    setContentView(root);
    // Live blur: capture in pre-draw, in the SAME frame that is about to be
    // drawn, whenever the scroll position moved or the screen changed.
    // No Choreographer/throttle queue (that could stall and leave a stuck
    // capture behind the pill); the backdrop therefore scrolls with the
    // content every frame, blurred, while the small pill hole stays clear.
    root.getViewTreeObserver().addOnPreDrawListener(()->{
      if(navWrap!=null)((GlassNav)navWrap).captureIfNeeded();
      return true;});
    backdropDirty=true;
    nav.post(()->{movePill(tab,false); if(navWrap!=null)navWrap.invalidate();});
    select(tab,false);
    if(!splashDone){splashDone=true; showSplash();}
  }
  boolean splashDone=false;
  // Splash: the pack icon grows from small to half size (the icon itself
  // does NOT spin - only the star inside it spins like a fan), then light
  // spreads out from the centre to the corners and the app opens.
  // Shown once per process (not on theme/settings rebuilds).
  void showSplash(){
    if(!anim){maybeShowWallpaperPermissionPrompt();return;}
    final SplashView sv=new SplashView(this);
    sv.setLayoutParams(new FrameLayout.LayoutParams(-1,-1));
    sv.setClickable(true);
    root.addView(sv); sv.bringToFront();
    android.animation.ValueAnimator va=android.animation.ValueAnimator.ofFloat(0f,1f);
    va.setDuration(1750);
    va.addUpdateListener(a->{sv.prog=(Float)a.getAnimatedValue(); sv.invalidate();});
    va.addListener(new android.animation.AnimatorListenerAdapter(){
      public void onAnimationEnd(android.animation.Animator a){
        if(sv.getParent()!=null)((ViewGroup)sv.getParent()).removeView(sv);
        maybeShowWallpaperPermissionPrompt();}});
    va.start();
  }
  class SplashView extends View{
    float prog=0f; Bitmap base,star;
    SplashView(Context c){super(c);
      // Layers split from the 4096x4096 (4K) pack icon; decoded sampled
      // (1024px) so it stays sharp small->big without a 64MB bitmap.
      try{BitmapFactory.Options o=new BitmapFactory.Options(); o.inSampleSize=4;
        base=BitmapFactory.decodeResource(getResources(),
        getResources().getIdentifier("ic_pack_splash_base","drawable",getPackageName()),o);
        star=BitmapFactory.decodeResource(getResources(),
        getResources().getIdentifier("ic_pack_splash_star","drawable",getPackageName()),o);}
      catch(Exception e){}}
    protected void onDraw(Canvas cv){
      float w=getWidth(),h=getHeight(),cx=w/2f,cy=h/2f,t=prog;
      float diag=(float)Math.sqrt(w*w+h*h);
      // Phase 1 (0..0.58): icon small -> half size, no spin.
      float u=Math.min(1f,t/0.58f);
      float ee=1f-(float)Math.pow(1f-u,3);              // ease-out cubic
      float size=Math.min(w,h)*(0.16f+0.34f*ee);         // max = half screen
      // Only the inner star spins, easing to a stop aligned (540 deg).
      float v=Math.min(1f,t/0.64f);
      float rot=540f*(1f-(float)Math.pow(1f-v,4));
      // Phase 2 (0.62..1): light spreads centre -> corners, app revealed.
      float ru=Math.max(0f,Math.min(1f,(t-0.62f)/0.38f));
      float re=ru*ru*(3f-2f*ru);                        // smoothstep
      float radius=diag*0.62f*re;
      // Veil with a soft circular hole punched where the light has spread.
      int layer=cv.saveLayer(0,0,w,h,null);
      Paint bg=new Paint(); bg.setColor(BG);
      cv.drawRect(0,0,w,h,bg);
      if(radius>1f){
        Paint hole=new Paint(Paint.ANTI_ALIAS_FLAG);
        hole.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OUT));
        hole.setShader(new RadialGradient(cx,cy,radius,
          new int[]{0xFF000000,0xFF000000,0x00000000},
          new float[]{0f,0.72f,1f},Shader.TileMode.CLAMP));
        cv.drawCircle(cx,cy,radius,hole);
      }
      cv.restoreToCount(layer);
      // Glow of the spreading light.
      if(ru>0f&&ru<1f){
        Paint glow=new Paint(Paint.ANTI_ALIAS_FLAG);
        int ga=(int)(110*Math.sin(Math.PI*ru));
        glow.setShader(new RadialGradient(cx,cy,Math.max(1f,radius),
          new int[]{Color.argb(ga,255,255,255),Color.argb(ga/2,255,255,255),0x00FFFFFF},
          new float[]{0f,0.72f,1f},Shader.TileMode.CLAMP));
        cv.drawCircle(cx,cy,radius,glow);
      }
      float alpha=t<0.62f?1f:Math.max(0f,1f-(t-0.62f)/0.20f);
      Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
      p.setAlpha((int)(255*alpha));
      RectF dst=new RectF(cx-size/2,cy-size/2,cx+size/2,cy+size/2);
      if(base!=null)cv.drawBitmap(base,null,dst,p);      // icon: no rotation
      if(star!=null){                                    // star only: spins
        // After the spin settles, the star itself bursts big and spreads
        // to the corners with the light, fading as it spreads.
        float starSize=size*(1f+13f*re*re);
        float sa=t<0.82f?1f:Math.max(0f,1f-(t-0.82f)/0.18f);
        Paint sp=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
        sp.setAlpha((int)(255*sa));
        RectF sd=new RectF(cx-starSize/2,cy-starSize/2,cx+starSize/2,cy+starSize/2);
        cv.save(); cv.rotate(rot,cx,cy);
        cv.drawBitmap(star,null,sd,sp);
        cv.restore();
      }
      Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG);
      tp.setColor(TXT); tp.setTextAlign(Paint.Align.CENTER);
      tp.setTextSize(dp(17)); tp.setTypeface(face(true));
      float ta=Math.min(1f,t/0.35f)*(t<0.62f?1f:Math.max(0f,1f-(t-0.62f)/0.22f));
      tp.setAlpha((int)(255*ta));
      cv.drawText("Hexagon Glass Icon Pack",cx,cy+Math.min(w,h)*0.25f+dp(38),tp);
    }
  }
  FrameLayout fabHolder;
  class NavIcon extends View{int kind; int color=0xFFB8B8C8;
    NavIcon(Context c,int k){super(c);kind=k;}
    protected void onDraw(Canvas cv){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
      p.setColor(color); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(kind>=4?dp(2):Math.max(1.6f,dp(2)*0.85f));
      p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND);
      float w=getWidth(),h=getHeight(),u=w/24f;
      Path path=new Path();
      if(kind==0){ // home
        path.moveTo(4*u,11*u); path.lineTo(12*u,4*u); path.lineTo(20*u,11*u);
        path.moveTo(6.5f*u,9.5f*u); path.lineTo(6.5f*u,20*u); path.lineTo(17.5f*u,20*u); path.lineTo(17.5f*u,9.5f*u);
        path.moveTo(10*u,20*u); path.lineTo(10*u,14.5f*u); path.lineTo(14*u,14.5f*u); path.lineTo(14*u,20*u);
      }else if(kind==1){ // grid
        for(int r=0;r<2;r++)for(int c=0;c<2;c++)
          cv.drawRoundRect((4+c*9)*u,(4+r*9)*u,(11+c*9)*u,(11+r*9)*u,2*u,2*u,p);
        return;
      }else if(kind==2){ // apply: arrow up from tray
        path.moveTo(12*u,15*u); path.lineTo(12*u,4*u);
        path.moveTo(7*u,8.5f*u); path.lineTo(12*u,3.5f*u); path.lineTo(17*u,8.5f*u);
        path.moveTo(4*u,15*u); path.lineTo(4*u,19*u); path.quadTo(4*u,20.5f*u,6*u,20.5f*u);
        path.lineTo(18*u,20.5f*u); path.quadTo(20*u,20.5f*u,20*u,19*u); path.lineTo(20*u,15*u);
      }else{ // request: message + plus
        cv.drawRoundRect(3.5f*u,4.5f*u,20.5f*u,16.5f*u,4*u,4*u,p);
        path.moveTo(8*u,16.5f*u); path.lineTo(8*u,20.5f*u); path.lineTo(13*u,16.5f*u);
        path.moveTo(12*u,8*u); path.lineTo(12*u,13*u); path.moveTo(9.5f*u,10.5f*u); path.lineTo(14.5f*u,10.5f*u);
      }
      if(kind==4){ // gear
        cv.drawCircle(12*u,12*u,3.2f*u,p);
        for(int i=0;i<8;i++){double a=i*Math.PI/4;
          path.moveTo((float)(12+5.2*Math.cos(a))*u,(float)(12+5.2*Math.sin(a))*u);
          path.lineTo((float)(12+8.2*Math.cos(a))*u,(float)(12+8.2*Math.sin(a))*u);}
      }else if(kind==5){ // info
        cv.drawCircle(12*u,12*u,8.5f*u,p);
        path.moveTo(12*u,11*u); path.lineTo(12*u,16.5f*u);
        cv.drawCircle(12*u,7.8f*u,1.1f*u,p);
      }else if(kind==7){ // modern vertical dots
        p.setStyle(Paint.Style.FILL);
        cv.drawCircle(12*u,5.5f*u,1.9f*u,p); cv.drawCircle(12*u,12*u,1.9f*u,p);
        cv.drawCircle(12*u,18.5f*u,1.9f*u,p); return;
      }else if(kind==6){ // help
        cv.drawCircle(12*u,12*u,8.5f*u,p);
        path.moveTo(9.5f*u,9.5f*u); path.quadTo(9.5f*u,6.8f*u,12*u,6.8f*u);
        path.quadTo(14.6f*u,6.8f*u,14.6f*u,9.3f*u);
        path.quadTo(14.6f*u,11.5f*u,12*u,12.2f*u); path.lineTo(12*u,14.2f*u);
        cv.drawCircle(12*u,17.2f*u,1.1f*u,p);
      }
      cv.drawPath(path,p);}}
  int blendC(int a,int b,float f){return Color.rgb(
    (int)(Color.red(a)+(Color.red(b)-Color.red(a))*f),
    (int)(Color.green(a)+(Color.green(b)-Color.green(a))*f),
    (int)(Color.blue(a)+(Color.blue(b)-Color.blue(a))*f));}
  void updateLens(){if(nav==null||nav.getWidth()==0)return;
    float itemW=nav.getWidth()/4f;
    float centre=pill.getTranslationX()+dp(5)+(itemW-dp(10))/2f;
    for(int i=0;i<4;i++){if(navIcons[i]==null)continue;
      float ic=itemW*(i+0.5f);
      float prox=Math.max(0f,1f-Math.abs(centre-ic)/itemW);
      float e=prox*prox*(3f-2f*prox); float grow=lensPressed?0.06f:0f;
      navIcons[i].setScaleX(1f+0.36f*e+grow*e); navIcons[i].setScaleY(1f+0.36f*e+grow*e);
      navLabels[i].setScaleX(1f+0.20f*e+grow*e); navLabels[i].setScaleY(1f+0.20f*e+grow*e);
      int c=blendC(MUT,styleIdx==1?ACC:0xFFFFFFFF,e); if(navIcons[i].color!=c){navIcons[i].color=c; navIcons[i].invalidate();}
      if(navLabels[i].getCurrentTextColor()!=c)navLabels[i].setTextColor(c);}}
  class GlassNav extends FrameLayout{
    float downX,lastX; boolean dragging=false;
    final Paint fillP=new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint rimP=new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint oneP=new Paint(Paint.ANTI_ALIAS_FLAG);
    Shader fillShader; int shaderH=-1;
    Bitmap backdrop; Bitmap captureBmp;
    int lastCapScrollY=Integer.MIN_VALUE; String lastCapCur=null;
    final Paint backdropP=new Paint(Paint.FILTER_BITMAP_FLAG);
    final RectF backdropR=new RectF();
    // Live blur, truly live: called from the root pre-draw listener, i.e. in
    // the same frame that is about to be drawn. Whenever the scroll position
    // moved (every scroll/fling frame) or the screen changed, the slice of
    // content behind the capsule is re-captured at the CURRENT scroll offset
    // and blurred, so the background behind the pill scrolls with the page.
    // No throttle queue that can stall on a stuck capture. Idle frames with
    // no scroll/screen change skip the capture, so pill animation stays smooth.
    void captureIfNeeded(){if(scroll==null||content==null)return;
      int sy=scroll.getScrollY();
      if(!backdropDirty&&sy==lastCapScrollY&&cur.equals(lastCapCur))return;
      try{captureBackdrop();}catch(Exception e){}
      lastCapScrollY=sy; lastCapCur=cur; backdropDirty=false;}
    void captureBackdrop(){if(scroll==null||content==null||root==null
        ||getWidth()==0||getHeight()==0)return;
      int sw=Math.max(1,getWidth()/8), sh=Math.max(1,getHeight()/8);
      if(captureBmp==null||captureBmp.getWidth()!=sw||captureBmp.getHeight()!=sh)
        captureBmp=Bitmap.createBitmap(sw,sh,Bitmap.Config.ARGB_8888);
      captureBmp.eraseColor(0);
      Canvas c=new Canvas(captureBmp);
      int[] nl=new int[2], rl=new int[2], sl=new int[2];
      getLocationOnScreen(nl); root.getLocationOnScreen(rl); scroll.getLocationOnScreen(sl);
      c.scale(sw/(float)getWidth(),sh/(float)getHeight());
      c.clipRect(0,0,getWidth(),getHeight());
      c.translate(-(nl[0]-rl[0]),-(nl[1]-rl[1]));
      // Wallpaper/background behind the capsule. The nav itself is never
      // drawn, so there is no feedback and no stuck nav icons.
      Drawable bg=root.getBackground();
      if(bg!=null){Rect ob=new Rect(bg.getBounds());
        bg.setBounds(0,0,root.getWidth(),root.getHeight()); bg.draw(c); bg.setBounds(ob);}
      else c.drawColor(BG);
      // Scrolling content: draw the content layout directly with the current
      // scroll offset applied explicitly, so the captured slice is exactly
      // what is passing behind the pill right now and moves as you scroll.
      c.save(); c.translate(sl[0]-rl[0],sl[1]-rl[1]-scroll.getScrollY());
      content.draw(c); c.restore();
      if(fabHolder!=null&&fabHolder.getChildCount()>0){int[] fl=new int[2];
        fabHolder.getLocationOnScreen(fl);
        c.save(); c.translate(fl[0]-rl[0],fl[1]-rl[1]); fabHolder.draw(c); c.restore();}
      backdrop=blurARGB(blurARGB(captureBmp,3),3);}
    final Path drawPath=new Path(); final RectF outerR=new RectF(), holeR=new RectF(), pillR=new RectF();
    GlassNav(Context c){super(c); setWillNotDraw(false);
      rimP.setStyle(Paint.Style.STROKE); oneP.setStyle(Paint.Style.STROKE);}
    protected void onDraw(Canvas cv){super.onDraw(cv);
      float w=getWidth(),h=getHeight();
      // Visual capsule inset inside transparent headroom: thin like before,
      // uniform dp7 gap to inner pill, room for inner pill to grow past it uncut.
      RectF outer=outerR; outer.set(dp(10),dp(11),w-dp(10),h-dp(11)); float r=outer.height()/2f;
      Path path=drawPath; path.reset(); path.setFillType(Path.FillType.EVEN_ODD);
      path.addRoundRect(outer,r,r,Path.Direction.CW);
      if(styleIdx==1&&pill!=null&&pill.getWidth()>0){
        float pw=pill.getWidth()*pill.getScaleX(), ph=pill.getHeight()*pill.getScaleY();
        float cx=dp(17)+pill.getTranslationX()+pill.getWidth()/2f;
        float cy=getHeight()/2f;
        RectF hole=holeR; hole.set(cx-pw/2f,cy-ph/2f,cx+pw/2f,cy+ph/2f);
        path.addRoundRect(hole,ph/2f,ph/2f,Path.Direction.CW);}
      int save=cv.save(); cv.clipPath(path);
      // Live blur: content scrolling behind the capsule is captured small,
      // blurred and drawn here; the small pill hole stays clear (even-odd).
      if(backdrop!=null){backdropR.set(0,0,w,h); cv.drawBitmap(backdrop,null,backdropR,backdropP);}
      if(fillShader==null||shaderH!=(int)h){shaderH=(int)h;
        // Outer capsule frost/blur intensity increased; small pill hole stays clear.
        // Pill darkness reduced: lighter, more transparent frost over the
        // live-blurred backdrop (small pill hole stays fully clear).
        fillShader=new LinearGradient(0,outer.top,0,outer.bottom,
          styleIdx==1?(dark?new int[]{0x38565E6C,0x2E454D5A,0x33565E6C}
              :new int[]{0x59E4E8F0,0x47D2D8E2,0x52E4E8F0})
            :(dark?new int[]{0xCC1A1A24,0xCC1A1A24,0xCC1A1A24}
              :new int[]{0xCCFFFFFF,0xCCFFFFFF,0xCCFFFFFF}),
          new float[]{0f,0.5f,1f},Shader.TileMode.CLAMP);}
      fillP.setShader(fillShader);
      cv.drawRect(outer,fillP); cv.restoreToCount(save);
      rimP.setStrokeWidth(Math.max(1f,dp(1)));
      rimP.setColor(styleIdx==1?(dark?0x96FFFFFF:0x691E222C):(dark?0x33FFFFFF:0x22000000));
      cv.drawRoundRect(outer,r,r,rimP);
      // Inner pill: ONE single thin outline only, same as Request pill.
      // Inset by half stroke so the full outline stays inside the canvas.
      if(styleIdx==1&&pill!=null&&pill.getWidth()>0){
        float pw=pill.getWidth()*pill.getScaleX(), ph=pill.getHeight()*pill.getScaleY();
        float cx=dp(17)+pill.getTranslationX()+pill.getWidth()/2f, cy=getHeight()/2f;
        float sw=Math.max(1f,dp(1)*1.35f), ins=sw/2f+0.5f;
        RectF pr=pillR; pr.set(cx-pw/2f+ins,cy-ph/2f+ins,cx+pw/2f-ins,cy+ph/2f-ins);
        oneP.setStrokeWidth(sw);
        oneP.setColor(dark?0xAAFFFFFF:0x661E222C);
        cv.drawRoundRect(pr,pr.height()/2f,pr.height()/2f,oneP);}}
    public boolean onInterceptTouchEvent(MotionEvent e){return true;}
    public boolean onTouchEvent(MotionEvent e){
      float itemW=(getWidth()-dp(24))/4f; float pillW=itemW-dp(10);
      int act=e.getActionMasked();
      if(act==MotionEvent.ACTION_DOWN){downX=lastX=e.getX(); dragging=false; lensPressed=true;
        if(pillAnim!=null&&pillAnim.isRunning())pillAnim.cancel();
        if(true)
          pill.animate().scaleX(1.42f).scaleY(1.50f).setDuration(170)
            .setUpdateListener(a->invalidate())
            .setInterpolator(new android.view.animation.PathInterpolator(0.22f,1f,0.36f,1f)).start();
        updateLens(); return true;}
      if(act==MotionEvent.ACTION_MOVE&&Math.abs(e.getX()-downX)>dp(10)){
        if(!dragging){dragging=true; if(pillAnim!=null)pillAnim.cancel();}}
      if(act==MotionEvent.ACTION_MOVE&&dragging){
        float x=Math.max(0,Math.min(itemW*3f,e.getX()-dp(17)-pillW/2f));
        pill.animate().cancel(); pill.setTranslationX(x);
        float vel=Math.abs(e.getX()-lastX);
        pill.setScaleX(1.44f+Math.min(0.18f,vel/dp(120)));
        pill.setScaleY(1.48f+Math.min(0.06f,vel/dp(400)));
        lastX=e.getX(); updateLens(); invalidate(); return true;}
      if(act==MotionEvent.ACTION_UP||act==MotionEvent.ACTION_CANCEL){
        boolean was=dragging; dragging=false; lensPressed=false;
        float centre=pill.getTranslationX()+pillW/2f;
        int idx=was?Math.round(centre/itemW-0.5f)
                   :Math.round((e.getX()-dp(12))/itemW-0.5f);
        idx=Math.max(0,Math.min(3,idx));
        if(act==MotionEvent.ACTION_UP&&idx!=tab){stack.clear(); select(idx,true);}
        else movePill(tab,true);
        return true;}
      return super.onTouchEvent(e);}}
  void movePill(int i,boolean animate){
    if(nav.getWidth()==0)return;
    float w=nav.getWidth()/4f; int h=nav.getHeight();
    int pw=Math.round(w-dp(10));
    if(pill.getWidth()!=pw||pill.getHeight()!=h){
      FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(pw,h);
      lp.leftMargin=dp(5); lp.topMargin=0;
      pill.setLayoutParams(lp);}
    if(animate&&anim){
      if(pillAnim!=null)pillAnim.cancel(); pill.animate().cancel();
      final float from=pill.getTranslationX(), to=i*w, travel=Math.abs(to-from);
      final float startSX=pill.getScaleX(), startSY=pill.getScaleY();
      pillAnim=android.animation.ValueAnimator.ofFloat(from,to);
      pillAnim.setDuration(560);
      pillAnim.setInterpolator(new android.view.animation.PathInterpolator(0.22f,1f,0.36f,1f));
      pillAnim.addUpdateListener(a->{float v=(Float)a.getAnimatedValue(); pill.setTranslationX(v);
        {float f=a.getAnimatedFraction();
          float wide=Math.min(0.52f,0.30f+travel/Math.max(1,w)*0.22f);
          float tSX=1f+wide,tSY=1.26f;
          if(f<0.30f){float u=f/0.30f; float wave=u*u*u*(u*(u*6f-15f)+10f);
            pill.setScaleX(startSX+(tSX-startSX)*wave);pill.setScaleY(startSY+(tSY-startSY)*wave);}
          else if(f>0.70f){float u=(1f-f)/0.30f; float wave=u*u*u*(u*(u*6f-15f)+10f);
            pill.setScaleX(1f+(tSX-1f)*wave);pill.setScaleY(1f+(tSY-1f)*wave);}
          else{pill.setScaleX(tSX);pill.setScaleY(tSY);}
          navWrap.invalidate();}
        updateLens();});
      final android.animation.ValueAnimator self=pillAnim;
      pillAnim.addListener(new android.animation.AnimatorListenerAdapter(){
        public void onAnimationEnd(android.animation.Animator a){
          if(pillAnim!=self||lensPressed)return; // cancelled for drag/press: do not snap scale
          pill.setScaleX(1f);pill.setScaleY(1f);updateLens();navWrap.invalidate();}});
      pillAnim.start();
    }else{pill.setScaleX(1f);pill.setScaleY(1f);pill.setTranslationX(i*w);updateLens();}
    pill.setTag(i);
  }
  // Settings/About/Help are subpages: no 3-dot menu and no bottom pill
  // there (the header title alone is enough). Both fade/slide back in on
  // returning to a main tab.
  void setSubpage(boolean sub){
    if(dotsView!=null){dotsView.animate().cancel();
      if(sub){if(anim)dotsView.animate().alpha(0f).setDuration(200)
          .setInterpolator(new android.view.animation.PathInterpolator(0.22f,1f,0.36f,1f))
          .withEndAction(()->dotsView.setVisibility(View.INVISIBLE)).start();
        else dotsView.setVisibility(View.INVISIBLE);}
      else{dotsView.setVisibility(View.VISIBLE);
        if(anim)dotsView.animate().alpha(1f).setDuration(260)
          .setInterpolator(new android.view.animation.PathInterpolator(0.22f,1f,0.36f,1f)).start();
        else dotsView.setAlpha(1f);}}
    if(navWrap!=null){navWrap.animate().cancel();
      if(sub){if(anim)navWrap.animate().alpha(0f).translationY(dp(28)).setDuration(260)
          .setInterpolator(new android.view.animation.PathInterpolator(0.22f,1f,0.36f,1f))
          .withEndAction(()->navWrap.setVisibility(View.INVISIBLE)).start();
        else navWrap.setVisibility(View.INVISIBLE);}
      else{navWrap.setVisibility(View.VISIBLE);
        if(anim)navWrap.animate().alpha(1f).translationY(0).setDuration(340)
          .setInterpolator(new android.view.animation.PathInterpolator(0.22f,1f,0.36f,1f)).start();
        else{navWrap.setAlpha(1f);navWrap.setTranslationY(0);}}}
    if(content!=null)content.setPadding(dp(16),headerH+dp(6),dp(16),sub?dp(28):dp(132));
  }
  void select(int i,boolean animate){setSubpage(false);tab=i; fabHolder.removeAllViews();
    for(int j=0;j<nav.getChildCount();j++){LinearLayout c=(LinearLayout)nav.getChildAt(j);
      NavIcon ic=(NavIcon)c.getChildAt(0); TextView lb=(TextView)c.getChildAt(1);
      ic.color=j==i?ACC:MUT; if(styleIdx!=1&&j==i)ic.color=0xFFFFFFFF; ic.invalidate();
      lb.setTextColor(j==i?(styleIdx==1?ACC:0xFFFFFFFF):MUT); lb.setTypeface(face(j==i));}
    handler.removeCallbacksAndMessages(null);
    content.animate().cancel(); content.setAlpha(1f); content.setTranslationY(0);
    // Build the (heavy) screen first, then slide the pill: building mid-animation
    // froze frames and blanking old content caused the switch glitch.
    if(i==0)showHome(animate); else if(i==1)showIcons(); else if(i==2)showApply(); else showRequest();
    scroll.scrollTo(0,0); updateHeader(0); backdropDirty=true; if(navWrap!=null)navWrap.invalidate();
    nav.post(()->movePill(i,animate));
  }
  public void onBackPressed(){
    if(!stack.isEmpty()){String prev=stack.pop(); fabHolder.removeAllViews();
      handler.removeCallbacksAndMessages(null);
      if(prev.equals("settings"))showSettings(); else if(prev.equals("about"))showAbout();
      else if(prev.equals("help"))showHelp(); else if(prev.equals("iconsAll"))showIconsAll();
      else select(tab,false);
      return;}
    if(tab!=0){select(0,true);return;}
    super.onBackPressed();
  }
  void go(String screen){stack.push(currentScreen()); fabHolder.removeAllViews();
    handler.removeCallbacksAndMessages(null);
    if(screen.equals("settings"))showSettings(); else if(screen.equals("about"))showAbout();
    else if(screen.equals("help"))showHelp(); else if(screen.equals("iconsAll"))showIconsAll();
    scroll.scrollTo(0,0); updateHeader(0); backdropDirty=true; if(navWrap!=null)navWrap.invalidate();
    if(anim){content.animate().cancel();content.setAlpha(0f);content.setTranslationX(0);
      content.animate().alpha(1).setDuration(320)
        .setInterpolator(new android.view.animation.PathInterpolator(0.22f,1f,0.36f,1f)).start();}}
  String cur="home";
  String currentScreen(){return cur;}
  // ---- helpers
  TextView tv(String s,int sp,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(sp);
    t.setTextColor(TXT); t.setTypeface(face(bold)); return t;}
  TextView mut(String s){TextView t=tv(s,14,false);t.setTextColor(MUT);return t;}
  void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
  void bubble(View v){if(!anim)return; v.animate().cancel();
    v.animate().scaleX(.93f).scaleY(.93f).setDuration(90)
      .setInterpolator(new android.view.animation.PathInterpolator(0.22f,1f,0.36f,1f))
      .withEndAction(()->v.animate().scaleX(1).scaleY(1).setDuration(340)
        .setInterpolator(new android.view.animation.OvershootInterpolator(1.9f)).start()).start();}
  void pop(View v){if(!anim)return; v.setScaleX(.55f);v.setScaleY(.55f);v.setAlpha(0f);
    v.animate().scaleX(1).scaleY(1).alpha(1).setDuration(420)
      .setInterpolator(new android.view.animation.OvershootInterpolator(1.7f)).start();}
  void stagger(ViewGroup g){if(!anim)return; for(int i=0;i<g.getChildCount();i++){View v=g.getChildAt(i);
    if(i>=28){v.setAlpha(1f);continue;}
    v.setAlpha(0f);v.setTranslationY(dp(14));v.setScaleX(.96f);v.setScaleY(.96f);
    v.animate().alpha(1).translationY(0).scaleX(1).scaleY(1).setStartDelay(i*18)
     .setDuration(440).setInterpolator(new android.view.animation.PathInterpolator(0.22f,1f,0.36f,1f)).start();}}
  GradientDrawable cardBg(int c,int r){GradientDrawable g=new GradientDrawable();g.setColor(c);
    g.setCornerRadius(dp(r));
    if(styleIdx==1&&(c==CARD||c==CARD2))g.setStroke(dp(1),dark?0x55FFFFFF:0x88FFFFFF);
    return g;}
  Drawable rippleBg(){GradientDrawable g=new GradientDrawable();g.setColor(0x22FFFFFF);
    g.setCornerRadius(dp(16));
    return new android.graphics.drawable.RippleDrawable(
      android.content.res.ColorStateList.valueOf(ACC),null,g);}
  Button btn(String s){Button b=new Button(this);b.setText(s);b.setTextColor(TXT);
    b.setTypeface(face(true)); b.setAllCaps(false);
    GradientDrawable g=cardBg(CARD2,26);
    b.setBackground(new android.graphics.drawable.RippleDrawable(
      android.content.res.ColorStateList.valueOf(ACC),g,null));
    b.setPadding(dp(18),dp(10),dp(18),dp(10)); return b;}
  Button primaryBtn(String s){Button b=btn(s); b.setTextColor(0xFFFFFFFF);
    GradientDrawable g=cardBg(ACC2,26);
    b.setBackground(new android.graphics.drawable.RippleDrawable(
      android.content.res.ColorStateList.valueOf(0x66FFFFFF),g,null)); return b;}
  void loadData(){try{
      String af=readAsset("appfilter.xml");
      java.util.regex.Matcher m=java.util.regex.Pattern
        .compile("ComponentInfo\\{([^/}]+)/[^}]*\\}\"\\s+drawable=\"([^\"]+)\"").matcher(af);
      Set<String> seen=new HashSet<>();
      while(m.find()){supported.add(m.group(1)); mappings++;
        if(seen.add(m.group(2))){icons.add(m.group(2)); iconPkg.put(m.group(2),m.group(1));}}
      Collections.sort(icons);
    }catch(Exception e){}}
  String readAsset(String n)throws Exception{ByteArrayOutputStream o=new ByteArrayOutputStream();
    InputStream in=getAssets().open(n);byte[] buf=new byte[8192];int k;
    while((k=in.read(buf))>0)o.write(buf,0,k);in.close();return o.toString("UTF-8");}
  ImageView iconView(String name,int size){ImageView iv=new ImageView(this);
    int id=getResources().getIdentifier(name,"drawable",getPackageName());
    if(id!=0)iv.setImageResource(id);
    iv.setLayoutParams(new LinearLayout.LayoutParams(dp(size),dp(size)));return iv;}
  String friendlyName(String drawable){
    String cached=nameCache.get(drawable); if(cached!=null)return cached;
    String pkg=iconPkg.get(drawable);
    if(pkg!=null){try{cached=getPackageManager().getApplicationLabel(
      getPackageManager().getApplicationInfo(pkg,0)).toString();
      nameCache.put(drawable,cached); return cached;}catch(Exception e){}}
    String s=drawable.replaceFirst("^ic_","").replaceAll("_v\\d+$","");
    String[] parts=s.split("_"); String last=parts[parts.length-1];
    if(last.length()<=2&&parts.length>1)last=parts[parts.length-2]+" "+last;
    cached=last.substring(0,1).toUpperCase()+last.substring(1);
    nameCache.put(drawable,cached); return cached;
  }
  void openUrl(String u){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(u)));}
    catch(Exception e){toast(u);}}
  // ---- popups: one shared compact style + placement for BOTH UI styles.
  // Liquid Glass: same translucent colour as the 3-dot popup.
  // Material UI: same solid CARD colour as the Material 3-dot popup.
  GradientDrawable popupBg(){
    GradientDrawable bg=new GradientDrawable();
    bg.setColor(styleIdx==1?(dark?0xD92A2A34:0xE6FFFFFF):CARD);
    bg.setCornerRadius(dp(16));
    bg.setStroke(Math.max(1,dp(1)),dark?0x44FFFFFF:0x22000000);
    return bg;}
  // Open every popup at the SAME place relative to its anchor in both styles:
  // right edge aligned to the anchor's right edge, just below it (above it if
  // there is no room), clamped inside the visible frame so nothing is cut off.
  // (Fixed showAsDropDown offsets landed differently in Liquid vs Material
  // because the window/header insets differ between the two styles.)
  void showPopup(android.widget.PopupWindow pw,View anchor,View box,int widthPx){
    box.measure(View.MeasureSpec.makeMeasureSpec(widthPx,View.MeasureSpec.EXACTLY),
      View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
    int h=box.getMeasuredHeight();
    int[] loc=new int[2]; anchor.getLocationInWindow(loc);
    Rect vf=new Rect(); getWindow().getDecorView().getWindowVisibleDisplayFrame(vf);
    int x=loc[0]+anchor.getWidth()-widthPx;
    x=Math.max(vf.left+dp(12),Math.min(x,vf.right-widthPx-dp(12)));
    int y=loc[1]+anchor.getHeight()+dp(6); boolean below=true;
    if(y+h>vf.bottom-dp(12)){y=loc[1]-h-dp(6); below=false;}
    if(y<vf.top+dp(8))y=vf.top+dp(8);
    pw.setWidth(widthPx); pw.setHeight(-2);
    pw.showAtLocation(anchor,Gravity.NO_GRAVITY,x,y);
    if(anim){box.animate().cancel();
      box.setAlpha(0f); box.setScaleX(.94f); box.setScaleY(.94f);
      box.setPivotX(Math.max(0,Math.min(widthPx,loc[0]+anchor.getWidth()/2-x)));
      box.setPivotY(below?0:h);
      box.setTranslationY(below?-dp(6):dp(6));
      box.animate().alpha(1).scaleX(1).scaleY(1).translationY(0).setDuration(260)
        .setInterpolator(new android.view.animation.PathInterpolator(0.22f,1f,0.36f,1f)).start();}}
  // ---- menu
  void showMenu(View anchor){
    LinearLayout box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
    box.setPadding(dp(4),dp(4),dp(4),dp(4));
    box.setBackground(popupBg());
    final android.widget.PopupWindow pw=new android.widget.PopupWindow(box,dp(168),-2,true);
    pw.setElevation(dp(10));
    String[][] items={{t("settings"),"ic_menu_settings_modern","settings"},
      {t("about"),"ic_menu_info_modern","about"},
      {t("help"),"ic_menu_help_modern","help"}};
    for(String[] it:items){
      LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
      row.setPadding(dp(10),dp(7),dp(10),dp(7));
      ImageView iv=new ImageView(this);
      iv.setImageResource(getResources().getIdentifier(it[1],"drawable",getPackageName()));
      iv.setColorFilter(TXT);
      iv.setLayoutParams(new LinearLayout.LayoutParams(dp(18),dp(18)));
      TextView lb=tv(it[0],14,false); lb.setPadding(dp(10),0,0,0);
      row.addView(iv); row.addView(lb);
      final String dest=it[2];
      row.setOnClickListener(v->{pw.dismiss(); go(dest);});
      box.addView(row);}
    showPopup(pw,anchor,box,dp(168));
  }
  // ---- Home
  void showHome(boolean animate){cur="home"; title.setText("Hexagon Glass Icon Pack");
    content.removeAllViews();
    FrameLayout hero=new FrameLayout(this);
    hero.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(235)));
    GradientDrawable clip=new GradientDrawable(); clip.setColor(0xFF223);
    clip.setCornerRadius(dp(24)); hero.setBackground(clip); hero.setClipToOutline(true);
    ImageView wall=new ImageView(this); wall.setScaleType(ImageView.ScaleType.CENTER_CROP);
    wall.setLayoutParams(new FrameLayout.LayoutParams(-1,-1));
    boolean gotWall=false;
    try{Drawable w=WallpaperManager.getInstance(this).getDrawable();
      if(w!=null){wall.setImageDrawable(w); gotWall=true;}}catch(Exception e){}
    if(!gotWall){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
      new int[]{ACC2,ACC,0xFF0D2B5C}); wall.setImageDrawable(g);}
    hero.addView(wall);
    View dim=new View(this); dim.setBackgroundColor(0x33000000);
    dim.setLayoutParams(new FrameLayout.LayoutParams(-1,-1)); hero.addView(dim);
    LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER);
    row.setLayoutParams(new FrameLayout.LayoutParams(-1,-1));
    final ImageView[] slots=new ImageView[5];
    int availDp=(int)(getResources().getDisplayMetrics().widthPixels/getResources().getDisplayMetrics().density)-32;
    int slot=Math.max(dp(42),Math.min(dp(64),(dp(availDp)-dp(56))/5));
    row.setPadding(dp(8),0,dp(8),0);
    for(int i=0;i<5;i++){slots[i]=new ImageView(this);
      slots[i].setScaleType(ImageView.ScaleType.FIT_CENTER);
      LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(slot,slot);
      lp.setMargins(dp(4),0,dp(4),0); slots[i].setLayoutParams(lp); row.addView(slots[i]);}
    hero.addView(row); content.addView(hero);
    Runnable rotate=new Runnable(){public void run(){
      java.util.Collections.shuffle(icons,new Random(System.nanoTime()));
      int hi=0;
      for(ImageView s:slots){String n=icons.get(hi++%icons.size());
        int id=getResources().getIdentifier(n,"drawable",getPackageName());
        if(id!=0)s.setImageResource(id); pop(s);}
      handler.postDelayed(this,2600);}};
    rotate.run();
    TextView sum=tv(t("summary"),20,true); sum.setPadding(0,dp(18),0,dp(10)); content.addView(sum);
    if(phoneTotal<0){try{ensureApps();
      Set<String> pkgs=new HashSet<>();
      for(ResolveInfo ri:cachedApps)
        pkgs.add(ri.activityInfo.packageName);
      phoneTotal=pkgs.size(); phoneSupported=0;
      for(String pk:pkgs)if(supported.contains(pk))phoneSupported++;
      }catch(Exception e){phoneTotal=0;}}
    LinearLayout stats=new LinearLayout(this);
    stats.addView(stat(phoneTotal+"",t("allapps")));
    stats.addView(stat(phoneSupported+"",t("supportedapps"))); content.addView(stats);
    LinearLayout stats2=new LinearLayout(this);
    LinearLayout.LayoutParams s2lp=new LinearLayout.LayoutParams(-1,-2);
    s2lp.setMargins(0,dp(8),0,0); stats2.setLayoutParams(s2lp);
    stats2.addView(stat(icons.size()+"",t("iconcount")));
    stats2.addView(stat(mappings+"",t("mappings"))); content.addView(stats2);
    LinearLayout br=new LinearLayout(this); br.setPadding(0,dp(16),0,0);
    Button share=primaryBtn(t("share")); Button rate=btn(t("rate")+" ★");
    br.setClipChildren(false); br.setClipToPadding(false);
    for(Button bb:new Button[]{share,rate}){
      GradientDrawable gg=new GradientDrawable(); gg.setColor(styleIdx==1?(dark?0x40FFFFFF:0x80FFFFFF):CARD2);
      gg.setCornerRadius(dp(26)); gg.setStroke(Math.max(1,dp(1)),dark?0x88FFFFFF:0x66000000);
      bb.setBackground(new android.graphics.drawable.InsetDrawable(gg,dp(2),dp(2),dp(2),dp(2)));
      bb.setTextColor(TXT); bb.setElevation(0); bb.setStateListAnimator(null);
      bb.setIncludeFontPadding(false);}
    LinearLayout.LayoutParams bl=new LinearLayout.LayoutParams(0,-2,1);
    bl.setMargins(dp(2),dp(2),dp(8),dp(2)); share.setLayoutParams(bl);
    LinearLayout.LayoutParams rl=new LinearLayout.LayoutParams(0,-2,1);
    rl.setMargins(0,dp(2),dp(2),dp(2)); rate.setLayoutParams(rl);
    share.setOnClickListener(v->{bubble(v); shareApk();});
    rate.setOnClickListener(v->{bubble(v); openUrl("https://github.com/Salman-Al-Arafat");});
    br.addView(share); br.addView(rate); content.addView(br);
    // More Apps
    TextView ma=tv(t("moreapps"),20,true); ma.setPadding(0,dp(22),0,dp(10)); content.addView(ma);
    String[][] apps={
      {"Universal Send","ic_com_salmanalarafat_universalsend","https://github.com/Salman-Al-Arafat/Universal-Send"},
      {t("more"),"","https://github.com/Salman-Al-Arafat"}};
    LinearLayout appRow=new LinearLayout(this);
    for(String[] a:apps){
      LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
      c.setGravity(Gravity.CENTER); c.setPadding(dp(4),dp(12),dp(4),dp(12));
      c.setBackground(cardBg(CARD,18));
      LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
      lp.setMargins(0,0,dp(8),0); c.setLayoutParams(lp);
      if(a[1].isEmpty()){
        TextView badge=tv("›",30,true); badge.setTextColor(TXT); badge.setGravity(Gravity.CENTER);
        badge.setLayoutParams(new LinearLayout.LayoutParams(dp(52),dp(52)));
        badge.setPadding(0,dp(14),0,0); c.addView(badge);
      }else c.addView(iconView(a[1],52));
      TextView n=tv(a[0],11,false); n.setGravity(Gravity.CENTER); n.setPadding(0,dp(7),0,0);
      n.setMaxLines(2); c.addView(n);
      final String url=a[2];
      c.setOnClickListener(v->{bubble(c); openUrl(url);});
      appRow.addView(c);}
    content.addView(appRow);
    // Links
    TextView lk=tv(t("links"),20,true); lk.setPadding(0,dp(22),0,dp(10)); content.addView(lk);
    content.addView(linkRowIcon("ic_com_facebook_katana",t("followfb"),"https://facebook.com/"));
    content.addView(linkRowIcon("ic_com_instagram_android",t("followig"),"https://instagram.com/"));
    stagger(content);
  }
  LinearLayout linkRowIcon(String drawable,String label,String url){
    LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
    row.setPadding(dp(16),dp(12),dp(16),dp(12)); row.setBackground(cardBg(CARD,18));
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
    lp.setMargins(0,0,0,dp(10)); row.setLayoutParams(lp);
    row.addView(iconView(drawable,48));
    TextView t=tv(label,16,false); t.setPadding(dp(14),0,0,0);
    t.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1)); row.addView(t);
    TextView arrow=tv("›",26,true); arrow.setTextColor(MUT); row.addView(arrow);
    row.setOnClickListener(v->{bubble(row); openUrl(url);});
    return row;
  }
  LinearLayout linkRow(String glyph,int color,String label,String url){
    LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
    row.setPadding(dp(16),dp(15),dp(16),dp(15)); row.setBackground(cardBg(CARD,18));
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
    lp.setMargins(0,0,0,dp(10)); row.setLayoutParams(lp);
    TextView ic=tv(glyph,20,true); ic.setTextColor(0xFFFFFFFF); ic.setGravity(Gravity.CENTER);
    GradientDrawable g=new GradientDrawable(); g.setColor(color); g.setCornerRadius(dp(14));
    ic.setBackground(g); ic.setLayoutParams(new LinearLayout.LayoutParams(dp(44),dp(44)));
    ic.setPadding(0,dp(8),0,0); row.addView(ic);
    TextView t=tv(label,16,false); t.setPadding(dp(14),0,0,0);
    t.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1)); row.addView(t);
    TextView arrow=tv("›",26,true); arrow.setTextColor(MUT); row.addView(arrow);
    row.setOnClickListener(v->{bubble(row); openUrl(url);});
    return row;
  }
  LinearLayout stat(String n,String l){LinearLayout c=new LinearLayout(this);
    c.setOrientation(LinearLayout.VERTICAL); c.setBackground(cardBg(CARD,16));
    c.setPadding(dp(14),dp(12),dp(14),dp(12));
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
    lp.setMargins(0,0,dp(8),0); c.setLayoutParams(lp);
    c.addView(tv(n,24,true)); TextView t=mut(l); t.setTextSize(12); c.addView(t); return c;}
  void shareApk(){
    try{
      File src=new File(getApplicationInfo().sourceDir);
      File dir=new File(getCacheDir(),"requests"); dir.mkdirs();
      File dst=new File(dir,"Hexagon-Glass-Icon-Pack.apk");
      InputStream in=new FileInputStream(src); OutputStream out=new FileOutputStream(dst);
      byte[] buf=new byte[65536]; int k; while((k=in.read(buf))>0)out.write(buf,0,k);
      in.close(); out.close();
      Uri uri=Uri.parse("content://"+getPackageName()+".fileprovider/"+dst.getName());
      Intent i=new Intent(Intent.ACTION_SEND);
      i.setType("application/vnd.android.package-archive");
      i.putExtra(Intent.EXTRA_STREAM,uri);
      i.putExtra(Intent.EXTRA_TEXT,"Hexagon Glass Icon Pack made by Arafat");
      i.putExtra(Intent.EXTRA_SUBJECT,"Hexagon Glass Icon Pack made by Arafat");
      i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
      startActivity(Intent.createChooser(i,t("share")));
    }catch(Exception e){toast("Share failed: "+e.getMessage());}
  }
  // ---- Icons
  void showIcons(){cur="icons"; title.setText(t("icons")); content.removeAllViews();
    LinearLayout cover=new LinearLayout(this); cover.setOrientation(LinearLayout.VERTICAL);
    cover.setPadding(dp(18),dp(18),dp(18),dp(18));
    GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
      new int[]{ACC2,dark?0xFF1E1E28:0xFFE8E8F4});
    g.setCornerRadius(dp(24)); cover.setBackground(g);
    LinearLayout preview=new LinearLayout(this); preview.setGravity(Gravity.CENTER);
    int avail2=(int)(getResources().getDisplayMetrics().widthPixels/getResources().getDisplayMetrics().density)-68;
    int pv=Math.max(dp(40),Math.min(dp(58),(dp(avail2)-dp(40))/5));
    for(int i=0;i<5&&i<icons.size();i++){
      ImageView iv=iconView(icons.get((i*17)%icons.size()),58);
      iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
      LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(pv,pv);
      lp.setMargins(dp(3),0,dp(3),0); iv.setLayoutParams(lp); preview.addView(iv);}
    cover.addView(preview);
    TextView h=tv(t("hexagon"),22,true); h.setTextColor(0xFFFFFFFF);
    h.setPadding(0,dp(14),0,0); cover.addView(h);
    TextView sub=tv(icons.size()+" "+t("iconcount")+"  •  "+t("tapcover"),14,false);
    sub.setTextColor(0xFFD8D8E8); cover.addView(sub);
    cover.setOnClickListener(v->{bubble(cover); go("iconsAll");});
    content.addView(cover); stagger(content);
  }
  void showIconsAll(){cur="iconsAll"; setSubpage(false); title.setText(t("hexagon")+" • "+icons.size());
    content.removeAllViews();
    GridLayout g=new GridLayout(this); g.setColumnCount(4);
    for(String n:icons){
      LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
      c.setGravity(Gravity.CENTER); c.setPadding(dp(4),dp(9),dp(4),dp(9));
      GridLayout.LayoutParams lp=new GridLayout.LayoutParams(); lp.width=0;
      lp.columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f); c.setLayoutParams(lp);
      c.addView(iconView(n,64));
      TextView t=mut(friendlyName(n)); t.setTextSize(11); t.setGravity(Gravity.CENTER);
      t.setMaxLines(1); t.setEllipsize(android.text.TextUtils.TruncateAt.END);
      t.setPadding(0,dp(5),0,0); c.addView(t);
      c.setOnClickListener(v->bubble(c));
      g.addView(c);}
    content.addView(g); stagger(g);
  }
  // ---- Apply
  String[][] launchers={
    {"Nova Launcher","com.teslacoilsw.launcher","N","#4A6CF7","nova"},
    {"Niagara Launcher","bitpit.launcher","◐","#222222","niagara"},
    {"Pixel Launcher","com.google.android.apps.nexuslauncher","G","#4285F4","pixel"},
    {"OnePlus Launcher","net.oneplus.launcher","1+","#EB0028","oneplus"},
    {"Samsung One UI Home","com.sec.android.app.launcher","SAMSUNG","#1428A0","samsung"},
    {"Vivo Launcher","com.bbk.launcher2","vivo","#415FFF","vivo"},
    {"OPPO Launcher","com.oppo.launcher","oppo","#1A7F4B","oppo"},
    {"Realme Launcher","com.realme.launcher","realme","#FFC915","realme"},
    {"Infinix XOS Launcher","com.transsion.hilauncher","Infinix","#00A651","infinix"},
    {"Lawnchair","app.lawnchair","⌂","#2E7D32","lawnchair"},
    {"Smart Launcher","ginlemon.flowerfree","S","#7B1FA2","smart"},
    {"Microsoft Launcher","com.microsoft.launcher","M","#00A4EF","microsoft"},
    {"Action Launcher","com.actionlauncher.playstore","A","#F57C00","action"},
    {"Lucid Launcher","com.powerpoint45.launcher","L","#455A64","lucid"},
    {"Moto Launcher","com.motorola.launcher3","M","#5C92FA","moto"},
    {"LG Home","com.lge.launcher3","LG","#A50034","lg"},
    {"LineageOS Trebuchet","org.lineageos.trebuchet","◠","#167C80","lineage"},
    {"GO Launcher","com.gau.go.launcherex","GO","#8BC34A","go"},
    {"ADW Launcher","org.adw.launcher","ADW","#607D8B","adw"},
    {"Hyperion Launcher","projekt.launcher","H","#673AB7","hyperion"},
    {"AIO Launcher","ru.execbit.aiolauncher","AIO","#009688","aio"},
    {"Other / Unknown Launcher","","?","#607D8B","unknown"}};
  void showApply(){cur="apply"; title.setText(t("apply")); content.removeAllViews();
    content.addView(tv(t("launchers"),18,true));
    TextView hint=mut(t("installed")); hint.setPadding(0,dp(4),0,dp(10)); content.addView(hint);
    GridLayout g=new GridLayout(this); g.setColumnCount(3);
    PackageManager pm=getPackageManager();
    String defaultHome="";
    try{Intent hi=new Intent(Intent.ACTION_MAIN); hi.addCategory(Intent.CATEGORY_HOME);
      ResolveInfo hr=pm.resolveActivity(hi,PackageManager.MATCH_DEFAULT_ONLY);
      if(hr!=null)defaultHome=hr.activityInfo.packageName;}catch(Exception e){}
    for(String[] L:launchers){
      boolean installed; Drawable ic=null;
      try{ic=pm.getApplicationIcon(L[1]); installed=true;}catch(Exception e){installed=false;}
      LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
      c.setGravity(Gravity.CENTER); c.setPadding(dp(6),dp(14),dp(6),dp(14));
      c.setBackground(cardBg(installed?ACC2:CARD,18));
      GridLayout.LayoutParams lp=new GridLayout.LayoutParams(); lp.width=0;
      lp.columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);
      lp.setMargins(dp(5),dp(5),dp(5),dp(5)); c.setLayoutParams(lp);
      int logoId=L.length>4?getResources().getIdentifier("logo_"+L[4],"drawable",getPackageName()):0;
      if(logoId!=0){
        ImageView iv=new ImageView(this);
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(56),dp(56)));
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iv.setImageResource(logoId);
        if(!installed)iv.setAlpha(.45f);
        c.addView(iv);
      }else if(installed&&ic!=null){
        ImageView iv=new ImageView(this);
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(56),dp(56)));
        iv.setImageDrawable(ic); c.addView(iv);
      }else{
        TextView badge=tv(L[2],L[2].length()>4?11:20,true);
        badge.setTextColor(0xFFFFFFFF); badge.setGravity(Gravity.CENTER);
        GradientDrawable bg=new GradientDrawable(); bg.setShape(GradientDrawable.OVAL);
        bg.setColor(Color.parseColor(L[3])); badge.setBackground(bg);
        badge.setLayoutParams(new LinearLayout.LayoutParams(dp(56),dp(56)));
        badge.setPadding(0,dp(16),0,0);
        if(!installed)badge.setAlpha(.4f);
        c.addView(badge);
      }
      TextView name=tv(L[0],12,installed); name.setGravity(Gravity.CENTER);
      name.setTextColor(installed?0xFFFFFFFF:0xFF888899); name.setPadding(0,dp(8),0,0);
      name.setMaxLines(2); c.addView(name);
      boolean isDefault=installed&&L[1].equals(defaultHome)&&L[1].equals(pref.getString("appliedPkg",""));
      TextView st=mut(L[1].isEmpty()?"Tap to open Home settings":
        installed?"● "+(isDefault?t("applied"):t("installed")):t("notinstalled")); st.setTextSize(10);
      st.setTextColor(installed?0xFFDDE6FF:0xFF777788); st.setGravity(Gravity.CENTER);
      c.addView(st);
      final String pkg=L[1]; final boolean inst=installed;
      c.setOnClickListener(v->{bubble(c);
        if(pkg.isEmpty()){try{startActivity(new Intent("android.settings.HOME_SETTINGS"));}
          catch(Exception e){try{startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));}
            catch(Exception e2){toast("Settings");}}}
        else if(inst)applyTo(pkg); else toast(t("notinstalled"));});
      g.addView(c);}
    content.addView(g); stagger(g);
  }
  void applyTo(String pkg){
    pref.edit().putString("appliedPkg",pkg).apply();
    try{
      if(pkg.equals("com.teslacoilsw.launcher")){
        Intent i=new Intent("com.teslacoilsw.launcher.APPLY_ICON_THEME");
        i.setPackage(pkg);
        i.putExtra("com.teslacoilsw.launcher.extra.ICON_THEME_PACKAGE",getPackageName());
        startActivity(i); return;}
      if(pkg.equals("app.lawnchair")){
        Intent i=new Intent("app.lawnchair.icons.THEMED_ICON"); i.setPackage(pkg);
        i.putExtra("packageName",getPackageName()); startActivity(i); return;}
      if(pkg.equals("com.gau.go.launcherex")){
        Intent i=new Intent("com.gau.go.launcherex.MyThemes.mythemeaction");
        i.putExtra("type",1); i.putExtra("pkgname",getPackageName());
        startActivity(i); return;}
      if(pkg.equals("com.bbk.launcher2")){
        // Original v6 OpenPackActivity intent: Settings icon style apply page
        try{Intent i=new Intent("com.bbk.launcher2.action.ICON_SETTINGS_ACTIVITY");
          i.setPackage("com.bbk.launcher2");
          i.putExtra("studio_pack",getPackageName());
          i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
          startActivity(i); return;}catch(Exception e){}
        // Vivo / OriginOS fallbacks
        String[][] comps={
          {"com.bbk.theme","com.bbk.theme.activity.LocalThemeActivity"},
          {"com.bbk.theme","com.bbk.theme.activity.ThemeMainActivity"},
          {"com.bbk.theme","com.bbk.theme.activity.MainActivity"},
          {"com.vivo.theme","com.vivo.theme.activity.MainActivity"}};
        for(String[] cp:comps){try{Intent i=new Intent();
          i.setClassName(cp[0],cp[1]); i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
          i.putExtra("packageName",getPackageName());
          startActivity(i); return;}catch(Exception e){}}
        try{Intent i=new Intent("com.bbk.theme.action.APPLY_THEME");
          i.putExtra("pkgname",getPackageName()); startActivity(i); return;}catch(Exception e){}
        try{startActivity(new Intent("android.settings.HOME_SETTINGS"));
          toast("Icon style → Hexagon Glass Icon Pack"); return;}catch(Exception e){}
      }
      // OEM / others: open launcher home, fallback to app settings
      Intent home=new Intent(Intent.ACTION_MAIN); home.addCategory(Intent.CATEGORY_HOME);
      home.setPackage(pkg); home.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
      try{startActivity(home);
        toast("Launcher settings → Icon Pack → Hexagon Glass Icon Pack");
        return;}catch(Exception e){}
      Intent s=new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.parse("package:"+pkg)); startActivity(s);
    }catch(Exception e){
      try{startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.parse("package:"+pkg)));}catch(Exception e2){toast(pkg);}
    }
  }
  // ---- Request
  Set<String> selected=new HashSet<>(); Map<String,ResolveInfo> selInfo=new HashMap<>();
  void showRequest(){cur="request"; title.setText(t("request")); content.removeAllViews();
    selected.clear(); selInfo.clear(); updateFab();
    final int[] mode={2};
    FrameLayout tgWrap=new FrameLayout(this); tgWrap.setBackground(cardBg(CARD,28));
    tgWrap.setPadding(dp(5),dp(10),dp(5),dp(10)); tgWrap.setClipChildren(false); tgWrap.setClipToPadding(false);
    tgWrap.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(68)));
    final View reqPill=new View(this); GradientDrawable rpg=new GradientDrawable();
    if(styleIdx==1){rpg.setColor(0x00000000); rpg.setStroke(dp(2),0xAAFFFFFF);}
    else rpg.setColor(ACC2);
    rpg.setCornerRadius(dp(24)); reqPill.setBackground(rpg);
    reqPill.setLayerType(View.LAYER_TYPE_HARDWARE,null);
    reqPill.setLayoutParams(new FrameLayout.LayoutParams(dp(10),dp(48)));
    tgWrap.addView(reqPill);
    LinearLayout tg=new LinearLayout(this);
    String[] labels={t("all"),t("supported"),t("unsupported")};
    final TextView[] tbs=new TextView[3];
    LinearLayout list=new LinearLayout(this); list.setOrientation(LinearLayout.VERTICAL);
    tg.setClipChildren(false); tg.setClipToPadding(false);
    tg.setLayoutParams(new FrameLayout.LayoutParams(-1,dp(48)));
    for(int i=0;i<3;i++){final int idx=i; tbs[i]=tv(labels[i],13,true); tbs[i].setGravity(Gravity.CENTER);
      tbs[i].setSingleLine(true); tbs[i].setPadding(0,0,0,0);
      LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(48),1);
      tbs[i].setLayoutParams(lp); tbs[i].setClickable(false);
      tg.addView(tbs[i]);}
    tgWrap.addView(tg);
    // Drag/slide select exactly like bottom pill: grab, drag, release snaps.
    // Tap (no drag) still selects the tapped segment with the same slide.
    tgWrap.setOnTouchListener(new View.OnTouchListener(){
      float downX,lastX,grabOff,vel; boolean dragging; long lastT;
      public boolean onTouch(View v,MotionEvent e){
        int inner=tgWrap.getWidth()-dp(10); if(inner<=0)return false;
        final float seg=inner/3f; int act=e.getActionMasked();
        float x=e.getX()-dp(5); // inside padding, label coordinates
        if(act==MotionEvent.ACTION_DOWN){
          downX=lastX=x; vel=0; dragging=false; lastT=e.getEventTime();
          grabOff=x-(reqPill.getTranslationX()+seg/2f);
          Object old=reqPill.getTag();
          if(old instanceof android.animation.ValueAnimator)
            ((android.animation.ValueAnimator)old).cancel();
          if(anim)reqPill.animate().scaleX(1.10f).scaleY(1.16f).setDuration(170)
            .setInterpolator(new android.view.animation.PathInterpolator(0.22f,1f,0.36f,1f)).start();
          return true;}
        if(act==MotionEvent.ACTION_MOVE){
          if(!dragging&&Math.abs(x-downX)>dp(6)){dragging=true;
            if(tgWrap.getParent()!=null)tgWrap.getParent().requestDisallowInterceptTouchEvent(true);
            reqPill.animate().cancel();}
          if(dragging){
            long dt=Math.max(1,e.getEventTime()-lastT);
            float inst=Math.abs(x-lastX)/dt; // px per ms
            vel=vel*0.65f+inst*0.35f; lastX=x; lastT=e.getEventTime();
            float centre=Math.max(seg/2f,Math.min(seg*2.5f,x-grabOff));
            reqPill.setTranslationX(centre-seg/2f);
            float stretch=Math.min(0.20f,vel*0.10f);
            reqPill.setScaleX(1.12f+stretch);
            reqPill.setScaleY(1.16f+Math.min(0.05f,vel*0.02f));
            paintReqLabels(tbs,seg,centre,styleIdx==1?ACC:0xFFFFFFFF);
            return true;}
          return true;}
        if(act==MotionEvent.ACTION_UP||act==MotionEvent.ACTION_CANCEL){
          if(tgWrap.getParent()!=null)tgWrap.getParent().requestDisallowInterceptTouchEvent(false);
          int idx;
          if(act==MotionEvent.ACTION_CANCEL)idx=mode[0];
          else if(dragging){
            float centre=reqPill.getTranslationX()+seg/2f;
            // light fling bias, like bottom snap: fast release carries one segment
            if(vel>1.4f)centre+=(x>downX?seg*0.35f:-seg*0.35f);
            idx=Math.round(centre/seg-0.5f);}
          else idx=(int)(x/seg);
          idx=Math.max(0,Math.min(2,idx)); dragging=false;
          boolean changed=idx!=mode[0]; mode[0]=idx;
          moveReqPill(tgWrap,reqPill,tbs,idx,true);
          final int sel=idx;
          if(changed)list.postDelayed(()->{if(mode[0]==sel)fillRequest(list,sel);},anim?400:0);
          return true;}
        return false;}});
    tg.addOnLayoutChangeListener((v,l,t2,r,b,ol,ot,or,ob)->{if(r-l!=or-ol)moveReqPill(tgWrap,reqPill,tbs,mode[0],false);});
    content.addView(tgWrap);
    tgWrap.post(()->moveReqPill(tgWrap,reqPill,tbs,mode[0],false));
    TextView hint=mut(t("selecthint")); hint.setPadding(0,dp(12),0,dp(12)); content.addView(hint);
    content.addView(list); paintToggle(tbs,2); fillRequest(list,2);
  }
  void moveReqPill(FrameLayout wrap,View pill,TextView[] tbs,int idx,boolean animate){
    int inner=wrap.getWidth()-dp(10);
    if(inner<=0)return; final float seg=inner/3f;
    // wrap already has dp(5) padding: margins must be 0 or pill sits 5dp right of labels
    FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(Math.round(seg),dp(48));
    lp.leftMargin=0; lp.topMargin=0;
    pill.setLayoutParams(lp);
    Object old=pill.getTag();
    if(old instanceof android.animation.ValueAnimator)
      ((android.animation.ValueAnimator)old).cancel();
    pill.animate().cancel();
    final int selC=styleIdx==1?ACC:0xFFFFFFFF;
    if(animate&&anim){
      final float from=pill.getTranslationX(), to=idx*seg, travel=Math.abs(to-from);
      final float startSX=pill.getScaleX(), startSY=pill.getScaleY();
      android.animation.ValueAnimator va=android.animation.ValueAnimator.ofFloat(from,to);
      pill.setTag(va);
      // same fluent motion as bottom toggle; shorter hops settle sooner
      va.setDuration((int)Math.max(340,Math.min(560,340+travel/Math.max(1f,seg)*110)));
      va.setInterpolator(new android.view.animation.PathInterpolator(0.22f,1f,0.36f,1f));
      va.addUpdateListener(a->{float v=(Float)a.getAnimatedValue(); pill.setTranslationX(v);
        float f=a.getAnimatedFraction();
        // wide smooth shoulders (25% each end) so stretch never pops
        float wave=f<0.25f?f/0.25f:f>0.75f?Math.max(0f,(1f-f)/0.25f):1f;
        wave=wave*wave*wave*(wave*(wave*6f-15f)+10f); // smootherstep
        float wide=Math.min(0.36f,0.22f+travel/Math.max(1f,seg)*0.14f);
        float tSX=1f+wide,tSY=1.18f;
        if(f<0.5f){pill.setScaleX(startSX+(tSX-startSX)*wave);pill.setScaleY(startSY+(tSY-startSY)*wave);}
        else{pill.setScaleX(1f+(tSX-1f)*wave);pill.setScaleY(1f+(tSY-1f)*wave);}
        paintReqLabels(tbs,seg,v+seg/2f,selC);});
      va.addListener(new android.animation.AnimatorListenerAdapter(){
        public void onAnimationEnd(android.animation.Animator a){
          if(pill.getTag()!=va)return; // cancelled for drag: leave pill where finger holds it
          pill.setScaleX(1f);pill.setScaleY(1f);pill.setTranslationX(to);
          paintReqLabels(tbs,seg,to+seg/2f,selC);}});
      va.start();
    }else{pill.setScaleX(1f);pill.setScaleY(1f);pill.setTranslationX(idx*seg);
      paintReqLabels(tbs,seg,idx*seg+seg/2f,selC);}}
  void paintReqLabels(TextView[] tbs,float seg,float centre,int selC){
    for(int i=0;i<3;i++){float prox=Math.max(0f,1f-Math.abs(centre-seg*(i+0.5f))/seg);
      float e=prox*prox*(3f-2f*prox);
      tbs[i].setTextColor(blendC(MUT,selC,e));}}
  void paintToggle(TextView[] b,int sel){for(int i=0;i<b.length;i++){
    b[i].setBackgroundColor(0x00000000);
    b[i].setTextColor(i==sel?(styleIdx==1?ACC:0xFFFFFFFF):MUT);}}
  class Check extends View{boolean on=false; float sc=1f,prog=1f,rot=0f; void popCheck(){if(!anim){prog=1f;invalidate();return;} android.animation.ValueAnimator va=android.animation.ValueAnimator.ofFloat(0f,1f); va.setDuration(460); va.setInterpolator(new android.view.animation.DecelerateInterpolator(1.4f)); va.addUpdateListener(a->{float f=(Float)a.getAnimatedValue(); prog=f; sc=0.7f+0.3f*f+(float)Math.sin(f*Math.PI)*0.18f; rot=(1f-f)*-24f; invalidate();}); va.start();}
    Check(Context c){super(c);}
    protected void onDraw(Canvas cv){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
      float w=getWidth(); cv.save(); cv.rotate(rot,w/2,w/2); cv.scale(sc,sc,w/2,w/2);
      if(on){p.setColor(ACC2); cv.drawRoundRect(0,0,w,w,dp(8),dp(8),p);
        p.setColor(0xFFFFFFFF); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(3));
        p.setStrokeCap(Paint.Cap.ROUND); Path path=new Path();
        path.moveTo(w*.24f,w*.52f); path.lineTo(w*.43f,w*.7f); path.lineTo(w*.78f,w*.3f);
        android.graphics.PathMeasure pm=new android.graphics.PathMeasure(path,false);
        Path seg=new Path(); pm.getSegment(0,pm.getLength()*prog,seg,true);
        cv.drawPath(seg,p);
      }else{p.setColor(MUT); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(2));
        cv.drawRoundRect(dp(2),dp(2),w-dp(2),w-dp(2),dp(8),dp(8),p);} cv.restore();}}
  void fillRequest(LinearLayout list,int mode){list.removeAllViews();
    PackageManager pm=getPackageManager();
    ensureApps(); List<ResolveInfo> apps=cachedApps;
    Set<String> seen=new HashSet<>(); int shown=0;
    for(ResolveInfo ri:apps){String pkg=ri.activityInfo.packageName;
      if(!seen.add(pkg))continue;
      boolean sup=supported.contains(pkg);
      if(mode==1&&!sup)continue; if(mode==2&&sup)continue;
      shown++;
      LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
      row.setPadding(dp(12),dp(11),dp(12),dp(11)); row.setBackground(cardBg(CARD,16));
      LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
      lp.setMargins(0,0,0,dp(8)); row.setLayoutParams(lp);
      ImageView iv=new ImageView(this);
      iv.setLayoutParams(new LinearLayout.LayoutParams(dp(48),dp(48)));
      try{iv.setImageDrawable(ri.loadIcon(pm));}catch(Exception e){}
      row.addView(iv);
      LinearLayout tx=new LinearLayout(this); tx.setOrientation(LinearLayout.VERTICAL);
      tx.setPadding(dp(12),0,0,0); tx.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
      tx.addView(tv(appLabels.containsKey(pkg)?appLabels.get(pkg):pkg,16,false));
      TextView p=mut(pkg); p.setTextSize(11); tx.addView(p); row.addView(tx);
      if(sup){TextView badge=tv("✓",19,true); badge.setTextColor(0xFF7BD88A); row.addView(badge);
        row.setOnClickListener(v->{bubble(row); toast(t("already"));});
      }else{
        Check chk=new Check(this); chk.on=selected.contains(pkg);
        chk.setLayoutParams(new LinearLayout.LayoutParams(dp(28),dp(28))); row.addView(chk);
        final ResolveInfo fr=ri;
        row.setOnClickListener(v->{bubble(row);
          if(selected.contains(pkg)){selected.remove(pkg); selInfo.remove(pkg); chk.on=false;}
          else{selected.add(pkg); selInfo.put(pkg,fr); chk.on=true;}
          chk.popCheck(); updateFab();});
      }
      list.addView(row);}
    if(shown==0)list.addView(mut(t("nothing")));
    stagger(list);
  }
  void updateFab(){
    fabHolder.removeAllViews();
    if(selected.isEmpty())return;
    Button fab=primaryBtn("✉  "+t("reqsel")+" ("+selected.size()+")"); fab.setTextSize(15);
    fab.setElevation(dp(10)); fab.setPadding(dp(22),dp(12),dp(22),dp(12));
    FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
    lp.bottomMargin=dp(120); fab.setLayoutParams(lp);
    fab.setOnClickListener(v->{bubble(fab); makeRequests();});
    fabHolder.addView(fab); pop(fab);
  }
  void makeRequests(){
    try{
      PackageManager pm=getPackageManager();
      File dir=new File(getCacheDir(),"requests"); dir.mkdirs();
      File zip=new File(dir,"icon-requests-"+System.currentTimeMillis()+".zip");
      ZipOutputStream z=new ZipOutputStream(new FileOutputStream(zip));
      StringBuilder all=new StringBuilder();
      for(String pkg:selected){ResolveInfo ri=selInfo.get(pkg); if(ri==null)continue;
        String label=ri.loadLabel(pm).toString(), act=ri.activityInfo.name;
        String info="App Name: "+label+"\nPackage Name: "+pkg+"\nActivity: "+act+
          "\nComponent: ComponentInfo{"+pkg+"/"+act+"}\n";
        all.append(info).append("\n");
        String safe=pkg.replaceAll("[^A-Za-z0-9._-]","_");
        z.putNextEntry(new ZipEntry(safe+"/info.txt"));
        z.write(info.getBytes("UTF-8")); z.closeEntry();
        Drawable d=ri.loadIcon(pm);
        Bitmap bmp=Bitmap.createBitmap(512,512,Bitmap.Config.ARGB_8888);
        Canvas cv=new Canvas(bmp); d.setBounds(0,0,512,512); d.draw(cv);
        z.putNextEntry(new ZipEntry(safe+"/icon.png"));
        bmp.compress(Bitmap.CompressFormat.PNG,100,z); z.closeEntry();}
      z.putNextEntry(new ZipEntry("all-requests.txt"));
      z.write(all.toString().getBytes("UTF-8")); z.closeEntry(); z.close();
      Uri uri=Uri.parse("content://"+getPackageName()+".fileprovider/"+zip.getName());
      Intent i=new Intent(Intent.ACTION_SEND); i.setType("application/zip");
      i.putExtra(Intent.EXTRA_STREAM,uri);
      i.putExtra(Intent.EXTRA_SUBJECT,"Icon Requests ("+selected.size()+")");
      i.putExtra(Intent.EXTRA_TEXT,all.toString());
      i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
      startActivity(Intent.createChooser(i,t("request")));
    }catch(Exception e){toast("Request failed: "+e.getMessage());}
  }
  // ---- Settings / About / Help
  class Toggle extends View{boolean on; Runnable cb; float pos;
    Toggle(Context c,boolean v){super(c);on=v;pos=v?1f:0f;
      setLayoutParams(new LinearLayout.LayoutParams(dp(56),dp(32)));
      setOnClickListener(x->{on=!on;
        {android.animation.ValueAnimator va=android.animation.ValueAnimator.ofFloat(pos,on?1f:0f);
          va.setDuration(300); va.setInterpolator(new android.view.animation.OvershootInterpolator(1.6f));
          va.addUpdateListener(a->{pos=(Float)a.getAnimatedValue(); invalidate();}); va.start();}
        if(cb!=null)cb.run();});}
    protected void onDraw(Canvas cv){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
      float w=getWidth(),h=getHeight();
      int off=styleIdx==1?(dark?0x663A3A4A:0x66CCCCDD):(dark?0xFF3A3A4A:0xFFCCCCDD);
      int col=Color.rgb((int)(Color.red(off)+(Color.red(ACC2)-Color.red(off))*pos),
        (int)(Color.green(off)+(Color.green(ACC2)-Color.green(off))*pos),
        (int)(Color.blue(off)+(Color.blue(ACC2)-Color.blue(off))*pos));
      if(styleIdx==1)col=Color.argb(170,Color.red(col),Color.green(col),Color.blue(col));
      p.setColor(col); cv.drawRoundRect(0,0,w,h,h/2,h/2,p);
      // No outline stroke around the toggle track.
      p.setStyle(Paint.Style.FILL);
      p.setColor(styleIdx==1?0xE6FFFFFF:0xFFFFFFFF); p.setShadowLayer(dp(2),0,dp(1),0x55000000);
      float cx=h/2+(w-h)*pos;
      cv.drawCircle(cx,h/2,h/2-dp(3),p);}}
  LinearLayout settingRow(String label,View right){
    LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
    row.setPadding(dp(16),dp(14),dp(16),dp(14)); row.setBackground(cardBg(CARD,16));
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
    lp.setMargins(0,0,0,dp(10)); row.setLayoutParams(lp);
    TextView t=tv(label,16,false); t.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
    row.addView(t); row.addView(right); return row;}
  Button chooserBtn(String value,String[] options,java.util.function.IntConsumer pick){
    Button b=btn(value+"  ›"); b.setTextSize(14);
    b.setOnClickListener(v->{
      LinearLayout box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
      box.setBackground(popupBg());
      box.setPadding(dp(4),dp(4),dp(4),dp(4));
      int maxLen=0; for(String o:options)maxLen=Math.max(maxLen,o.length());
      int widthPx=dp(Math.max(164,Math.min(216,36+maxLen*7)));
      final PopupWindow pw=new PopupWindow(box,widthPx,-2,true); pw.setElevation(dp(10));
      for(int i=0;i<options.length;i++){final int idx=i;
        boolean sel=options[i].equals(value);
        TextView o=tv((sel?"✓  ":"     ")+options[i],14,sel);
        if(sel)o.setTextColor(ACC);
        o.setSingleLine(true);
        o.setPadding(dp(12),dp(9),dp(12),dp(9));
        o.setBackground(rippleBg());
        o.setOnClickListener(x->{pw.dismiss(); pick.accept(idx);});
        box.addView(o);}
      showPopup(pw,v,box,widthPx);
    });
    return b;}
  void recreateKeep(String screen){
    try{handler.removeCallbacksAndMessages(null); applyTheme(); build();
      if(screen.equals("settings"))showSettings();
      else if(screen.equals("about"))showAbout();
      else if(screen.equals("help"))showHelp();
    }catch(Exception e){toast(""+e.getMessage());}}
  class ColorWheel extends View{float hue=210f,sat=0.6f; Runnable cb;
    ColorWheel(Context c){super(c);
      setLayoutParams(new LinearLayout.LayoutParams(dp(210),dp(210)));}
    protected void onDraw(Canvas cv){float w=getWidth(),h=getHeight(),r=Math.min(w,h)/2-dp(6);
      float cx=w/2,cy=h/2; Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
      int[] cols=new int[13];
      for(int i=0;i<12;i++)cols[i]=Color.HSVToColor(new float[]{i*30f,1f,1f});
      cols[12]=cols[0];
      SweepGradient sg=new SweepGradient(cx,cy,cols,null);
      RadialGradient rg=new RadialGradient(cx,cy,r,0xFFFFFFFF,0x00FFFFFF,Shader.TileMode.CLAMP);
      ComposeShader cs=new ComposeShader(sg,rg,PorterDuff.Mode.SRC_OVER);
      p.setShader(cs); cv.drawCircle(cx,cy,r,p); p.setShader(null);
      double a=Math.toRadians(hue);
      float mx=cx+(float)(Math.cos(a)*r*sat),my=cy+(float)(Math.sin(a)*r*sat);
      p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(3)); p.setColor(0xFFFFFFFF);
      cv.drawCircle(mx,my,dp(11),p);
      p.setColor(0xFF333333); p.setStrokeWidth(dp(2));
      cv.drawCircle(mx,my,dp(13),p);}
    public boolean onTouchEvent(MotionEvent e){
      float cx=getWidth()/2f,cy=getHeight()/2f;
      float dx=e.getX()-cx,dy=e.getY()-cy;
      float r=Math.min(getWidth(),getHeight())/2-dp(6);
      double dist=Math.sqrt(dx*dx+dy*dy);
      hue=(float)((Math.toDegrees(Math.atan2(dy,dx))+360)%360);
      sat=(float)Math.min(1.0,dist/r);
      invalidate(); if(cb!=null)cb.run(); return true;}}
  class BrightSlider extends View{float value=1f,hue=210f,sat=.6f; Runnable cb;
    BrightSlider(Context c){super(c);
      setLayoutParams(new LinearLayout.LayoutParams(dp(228),dp(34)));}
    protected void onDraw(Canvas cv){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
      float w=getWidth(),h=getHeight(),y=h/2;
      int mid=Color.HSVToColor(new float[]{hue,sat,1f});
      LinearGradient lg=new LinearGradient(dp(14),0,w-dp(14),0,
        new int[]{0xFF000000,mid,0xFFFFFFFF},new float[]{0f,.72f,1f},Shader.TileMode.CLAMP);
      p.setShader(lg); cv.drawRoundRect(dp(14),y-dp(7),w-dp(14),y+dp(7),dp(7),dp(7),p);
      p.setShader(null); p.setColor(0xFFFFFFFF); p.setShadowLayer(dp(3),0,dp(1),0x66000000);
      float cx=dp(14)+(w-dp(28))*value;
      cv.drawCircle(cx,y,dp(13),p);
      p.setShadowLayer(0,0,0,0); p.setColor(Color.HSVToColor(new float[]{hue,sat,value}));
      cv.drawCircle(cx,y,dp(9),p);}
    public boolean onTouchEvent(MotionEvent e){
      float w=getWidth();
      value=Math.max(0f,Math.min(1f,(e.getX()-dp(14))/(w-dp(28))));
      invalidate(); if(cb!=null)cb.run(); return true;}}
  void showCustomColor(){
    LinearLayout box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
    box.setGravity(Gravity.CENTER_HORIZONTAL); box.setPadding(dp(18),dp(14),dp(18),dp(10));
    GradientDrawable pbg=popupBg(); pbg.setCornerRadius(dp(22)); box.setBackground(pbg);
    TextView h=tv(t("customcolor"),16,true); box.addView(h);
    final ColorWheel wheel=new ColorWheel(this);
    float[] hsv=new float[3]; Color.colorToHSV(customColor,hsv);
    wheel.hue=hsv[0]; wheel.sat=hsv[1];
    box.addView(wheel);
    TextView bl=mut(t("brightness")); bl.setPadding(0,dp(10),0,dp(6)); box.addView(bl);
    final BrightSlider seek=new BrightSlider(this);
    seek.value=hsv[2]; seek.hue=hsv[0]; seek.sat=hsv[1];
    box.addView(seek);
    final View preview=new View(this);
    preview.setLayoutParams(new LinearLayout.LayoutParams(dp(72),dp(36)));
    box.addView(preview);
    Runnable upd=()->{seek.hue=wheel.hue; seek.sat=wheel.sat; seek.invalidate(); int c=Color.HSVToColor(new float[]{wheel.hue,wheel.sat,seek.value});
      GradientDrawable g=new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(12));
      g.setStroke(dp(1),MUT); preview.setBackground(g); preview.setTag(c);};
    wheel.cb=upd; seek.cb=upd;
    upd.run();
    final AlertDialog dlg=new AlertDialog.Builder(this).setView(box).create();
    LinearLayout btnRow=new LinearLayout(this); btnRow.setPadding(0,dp(16),0,dp(4));
    Button cancel=btn("Cancel"); Button ok=btn("OK");
    for(Button bb:new Button[]{cancel,ok}){GradientDrawable tg2=new GradientDrawable();
      tg2.setColor(0x00000000); tg2.setCornerRadius(dp(26));
      tg2.setStroke(dp(1),dark?0x88FFFFFF:0x66000000); bb.setBackground(tg2); bb.setTextColor(TXT);}
    LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,-2,1);
    bp.setMargins(0,0,dp(10),0); cancel.setLayoutParams(bp);
    ok.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
    cancel.setOnClickListener(v->{bubble(v); dlg.dismiss();});
    ok.setOnClickListener(v->{bubble(v); Object tag=preview.getTag(); if(tag==null)return;
      customColor=(Integer)tag; themeIdx=-1;
      pref.edit().putInt("customColor",customColor).putInt("theme",-1).apply();
      dlg.dismiss(); recreateKeep("settings");});
    btnRow.addView(cancel); btnRow.addView(ok); box.addView(btnRow);
    dlg.show();
    if(dlg.getWindow()!=null)dlg.getWindow().setBackgroundDrawable(new ColorDrawable(0x00000000));
    if(anim){box.setAlpha(0f);box.setScaleX(.94f);box.setScaleY(.94f);
      box.setTranslationY(dp(10));
      box.animate().alpha(1).scaleX(1).scaleY(1).translationY(0).setDuration(280)
       .setInterpolator(new android.view.animation.PathInterpolator(0.22f,1f,0.36f,1f)).start();}
  }
  void showSettings(){cur="settings"; title.setText(t("settings")); setSubpage(true); content.removeAllViews();
    // 1. Language first
    String[] langCodes={"system","en","bn","hi","es","ar","fr"};
    String[] langNames={t("system"),"English","বাংলা","हिन्दी","Español","العربية","Français"};
    int li=Arrays.asList(langCodes).indexOf(lang); if(li<0)li=0;
    content.addView(settingRow(t("language"),chooserBtn(langNames[li],langNames,i->{
      lang=langCodes[i]; pref.edit().putString("lang",lang).apply(); recreateKeep("settings");})));
    // 2. Theme (default System)
    String[] modes={t("system"),t("dark"),t("light")};
    int[] modeVals={2,0,1};
    int mi=modeIdx==2?0:(modeIdx==0?1:2);
    content.addView(settingRow(t("theme"),chooserBtn(modes[mi],modes,i->{
      modeIdx=modeVals[i]; pref.edit().putInt("mode",modeIdx).apply(); recreateKeep("settings");})));
    // UI Style: Material UI / Transparency Liquid Glass
    String[] styles={t("material"),t("glass")};
    content.addView(settingRow(t("uistyle"),chooserBtn(styles[styleIdx],styles,i->{
      styleIdx=i; pref.edit().putInt("style",styleIdx).apply(); recreateKeep("settings");})));
    // 3. Accent color + custom
    LinearLayout colorRow=new LinearLayout(this); colorRow.setOrientation(LinearLayout.VERTICAL);
    colorRow.setPadding(dp(16),dp(14),dp(16),dp(14)); colorRow.setBackground(cardBg(CARD,16));
    LinearLayout.LayoutParams clp=new LinearLayout.LayoutParams(-1,-2);
    clp.setMargins(0,0,0,dp(10)); colorRow.setLayoutParams(clp);
    colorRow.addView(tv(t("color"),16,false));
    LinearLayout swatches=new LinearLayout(this); swatches.setPadding(0,dp(12),0,0);
    for(int i=0;i<THEMES.length;i++){final int idx=i;
      View sw=new View(this);
      GradientDrawable g=new GradientDrawable(); g.setShape(GradientDrawable.OVAL);
      g.setColor(THEMES[i][0]);
      if(i==themeIdx)g.setStroke(dp(3),TXT);
      sw.setBackground(g);
      LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(34),dp(34));
      lp.setMargins(0,0,dp(8),0); sw.setLayoutParams(lp);
      sw.setOnClickListener(v->{bubble(sw); themeIdx=idx;
        pref.edit().putInt("theme",idx).apply(); recreateKeep("settings");});
      swatches.addView(sw);}
    colorRow.addView(swatches);
    Button custom=btn("✎  "+t("customcolor")+"  ›");
    LinearLayout.LayoutParams cup=new LinearLayout.LayoutParams(-1,-2);
    cup.setMargins(0,dp(14),0,0); custom.setLayoutParams(cup);
    custom.setTextColor(TXT);
    if(themeIdx<0){GradientDrawable cg=new GradientDrawable();
      cg.setColor(styleIdx==1?0x33000000:CARD2); cg.setCornerRadius(dp(26));
      cg.setStroke(dp(2),customColor); custom.setBackground(cg);}
    custom.setOnClickListener(v->{bubble(v); showCustomColor();});
    colorRow.addView(custom);
    content.addView(colorRow);
    // 4. Animations below
    Toggle tg=new Toggle(this,anim);
    tg.cb=()->{anim=tg.on; pref.edit().putBoolean("anim",anim).apply();};
    content.addView(settingRow(t("animations"),tg));
    content.addView(settingRow(t("version"),mut("1.0")));
    Button about=btn(t("about")); about.setOnClickListener(v->go("about"));
    content.addView(about);
    TextView legal=mut("\n"+t("legal")+"\n© 2026 Salman Al Arafat. All rights reserved.\n"+
      "App names and logos belong to their respective owners. Personal use only.");
    content.addView(legal);
    stagger(content);
  }
  void showAbout(){cur="about"; title.setText(t("about")); setSubpage(true); content.removeAllViews();
    LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
    c.setGravity(Gravity.CENTER_HORIZONTAL); c.setPadding(0,dp(10),0,dp(6));
    c.addView(iconView("ic_pack_launcher",112));
    TextView n=tv("Hexagon Glass Icon Pack",20,true);
    n.setGravity(Gravity.CENTER); n.setPadding(0,dp(12),0,0); c.addView(n);
    TextView d=mut("by Salman Al Arafat");
    d.setGravity(Gravity.CENTER); c.addView(d); content.addView(c);
    content.addView(linkRowIcon("ic_com_facebook_katana",t("followfb"),"https://facebook.com/"));
    content.addView(linkRowIcon("ic_com_instagram_android",t("followig"),"https://instagram.com/"));
    content.addView(linkRowIcon("ic_github_logo","GitHub — Salman-Al-Arafat",
      "https://github.com/Salman-Al-Arafat"));
    content.addView(mut("\n© 2026 Salman Al Arafat. All rights reserved.\n"+
      "Hexagon Glass Icon Pack is made by Salman Al Arafat.\n"+
      "All app names, logos and trademarks belong to their respective owners.\n"+
      "This icon pack is made for personal use."));
    stagger(content);
  }
  void showHelp(){cur="help"; title.setText(t("help")); setSubpage(true); content.removeAllViews();
    String[][] qa={
      {"How to apply the icon pack?",
       "Open Apply, tap your installed launcher, then choose Hexagon Glass Icon Pack in the launcher's icon pack settings."},
      {"An icon is missing. What should I do?",
       "Open Request, select the unsupported apps and tap the floating request button. A file with the app name, package name and icon will be created to share."},
      {"Icons did not change after applying?",
       "Re-apply the pack from your launcher settings, or restart the launcher. Some launchers cache old icons."},
      {"Phone and Contacts icons",
       "Phone and Contacts have separate icons in this pack. If they look merged, re-apply the pack once."},
      {"Wallpaper on Home",
       "Allow photo permission so the Home hero can show your phone wallpaper behind the icons."}};
    for(String[] q:qa){
      LinearLayout card=new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL);
      card.setPadding(dp(16),dp(14),dp(16),dp(14)); card.setBackground(cardBg(CARD,16));
      LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
      lp.setMargins(0,0,0,dp(10)); card.setLayoutParams(lp);
      card.addView(tv(q[0],16,true));
      TextView a=mut(q[1]); a.setPadding(0,dp(6),0,0); card.addView(a);
      content.addView(card);}
    stagger(content);
  }
}
