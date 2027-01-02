package com.qs.shade;
import android.accessibilityservice.AccessibilityService;
import android.animation.*;
import android.app.*;
import android.bluetooth.BluetoothAdapter;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.hardware.camera2.CameraManager;
import android.net.wifi.WifiManager;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;
import android.text.TextUtils;
import android.view.*;
import android.view.accessibility.AccessibilityEvent;
import android.view.animation.*;
import android.widget.*;
import androidx.core.graphics.PathParser;
import java.util.*;

public class ShadeService extends AccessibilityService {
  static int ON, OFF, INK, BG;
  ScrollView editor; View dots; float pg, downX; int pages = 1, cur; boolean paging;
  // id, título, icono (24x24), columna, fila, ancho, acción de ajustes
  static final String[][] T = {
   {"wifi","Wi-Fi","M1 9l2 2c4.97-4.97 13.03-4.97 18 0l2-2C16.93 2.93 7.08 2.93 1 9zm8 8l3 3 3-3c-1.65-1.66-4.34-1.66-6 0zm-4-4l2 2c2.76-2.76 7.24-2.76 10 0l2-2C15.14 9.14 8.87 9.14 5 13z","0","0","2","WIFI_SETTINGS"},
   {"bt","Bluetooth","M17.71 7.71L12 2h-1v7.59L6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 11 14.41V22h1l5.71-5.71-4.3-4.29 4.3-4.29zM13 5.83l1.88 1.88L13 9.59V5.83zm1.88 10.46L13 18.17v-3.76l1.88 1.88z","2","0","1","BLUETOOTH_SETTINGS"},
   {"torch","Linterna","M6 2h12v3H6zM6 7v1l2 3v11h8V11l2-3V7H6zm6 8.5c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5z","3","0","1","SETTINGS"},
   {"data","Datos móviles","M9 3L5 7h3v7h2V7h3L9 3zm7 14v-7h-2v7h-3l4 4 4-4h-3z","0","1","2","DATA_ROAMING_SETTINGS"},
   {"plane","Modo avión","M21 16v-2l-8-5V3.5c0-.83-.67-1.5-1.5-1.5S10 2.67 10 3.5V9l-8 5v2l8-2.5V19l-2 1.5V22l3.500-1 3.500 1v-1.500L13 19v-5.500l8 2.500z","2","1","1","AIRPLANE_MODE_SETTINGS"},
   {"rotate","Giro automático","M16.48 2.52c3.27 1.55 5.61 4.72 5.97 8.48h1.5C23.44 4.84 18.29 0 12 0l-.66.03 3.81 3.81 1.33-1.32zm-6.25-.77c-.59-.59-1.54-.59-2.12 0L1.75 8.11c-.59.59-.59 1.54 0 2.12l12.02 12.02c.59.59 1.54.59 2.12 0l6.36-6.36c.59-.59.59-1.54 0-2.12L10.23 1.75zm4.6 19.44L2.81 9.17l6.36-6.36 12.02 12.02-6.36 6.36zm-7.31.29C4.25 19.94 1.91 16.76 1.55 13H.05C.56 19.16 5.71 24 12 24l.66-.03-3.81-3.81-1.33 1.32z","3","1","1","DISPLAY_SETTINGS"},
   {"spot","Zona Wi-Fi","M12 10a2 2 0 1 0 0 4 2 2 0 1 0 0-4zM12 2C6.48 2 2 6.48 2 12c0 3.7 2 6.9 5 8.6l1-1.7C5.600 17.500 4 14.900 4 12c0-4.400 3.600-8 8-8s8 3.600 8 8c0 2.900-1.600 5.500-4 6.900l1 1.700c3-1.700 5-4.900 5-8.600 0-5.520-4.480-10-10-10zm0 4c-3.310 0-6 2.690-6 6 0 2.200 1.200 4.100 3 5.200l1-1.700c-1.200-.7-2-2-2-3.500 0-2.210 1.790-4 4-4s4 1.790 4 4c0 1.500-.8 2.800-2 3.500l1 1.700c1.800-1.100 3-3 3-5.200 0-3.310-2.690-6-6-6z","0","2","1","WIRELESS_SETTINGS"},
   {"loc","Ubicación","M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5a2.5 2.5 0 0 1 0-5 2.500 2.500 0 0 1 0 5z","1","2","1","LOCATION_SOURCE_SETTINGS"},
   {"cast","Enviar pantalla","M21 3H3c-1.1 0-2 .9-2 2v3h2V5h18v14h-7v2h7c1.100 0 2-.9 2-2V5c0-1.100-.9-2-2-2zM1 18v3h3c0-1.660-1.340-3-3-3zm0-4v2c2.760 0 5 2.240 5 5h2c0-3.870-3.130-7-7-7zm0-4v2c4.970 0 9 4.030 9 9h2c0-6.080-4.930-11-11-11z","2","2","1","CAST_SETTINGS"},
   {"wallet","Cartera","M20 4H4c-1.11 0-2 .89-2 2v12c0 1.11.89 2 2 2h16c1.11 0 2-.89 2-2V6c0-1.11-.89-2-2-2zm0 14H4v-6h16v6zm0-10H4V6h16v2z","3","2","1","NFC_SETTINGS"},
   {"dnd","No molestar","M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm5 11H7v-2h10v2z","0","3","1","SOUND_SETTINGS"},
   {"batt","Ahorro de batería","M16 4h-2V2h-4v2H8c-.6 0-1 .4-1 1v16c0 .6.4 1 1 1h8c.6 0 1-.4 1-1V5c0-.6-.4-1-1-1zm-1 10h-2v2h-2v-2H9v-2h2v-2h2v2h2v2z","1","3","1","BATTERY_SAVER_SETTINGS"},
   {"alarm","Alarma","M22 5.7l-4.6-3.9-1.3 1.5 4.6 3.9zM7.9 3.3L6.6 1.8 2 5.7l1.3 1.5zM12 4a9 9 0 1 0 0 18 9 9 0 1 0 0-18zm3.700 12.200L11 13.400V8h1.500v4.600l4 2.400z","2","3","1",""},
   {"dark","Modo oscuro","M12 2a10 10 0 1 0 0 20 10 10 0 1 0 0-20zm1 2.07c3.940.49 7 3.85 7 7.93s-3.060 7.440-7 7.930V4.070z","3","3","1","DISPLAY_SETTINGS"},
   {"sound","Sonido","M3 9v6h4l5 5V4L7 9H3zm13.5 3c0-1.8-1-3.3-2.500-4v8c1.500-.7 2.500-2.200 2.500-4z","0","0","1","SOUND_SETTINGS"},
   {"record","Grabar pantalla","M12 2a10 10 0 1 0 0 20 10 10 0 1 0 0-20zm0 2a8 8 0 1 1 0 16 8 8 0 1 1 0-16zm0 3a5 5 0 1 0 0 10 5 5 0 1 0 0-10z","0","0","1","SETTINGS"},
   {"assist","Asistente","M12 14c1.660 0 3-1.340 3-3V5c0-1.660-1.340-3-3-3S9 3.340 9 5v6c0 1.660 1.340 3 3 3zm5-3c0 2.800-2.200 5-5 5s-5-2.200-5-5H5c0 3.500 2.600 6.400 6 6.900V21h2v-3.100c3.400-.5 6-3.400 6-6.900z","0","0","1","SETTINGS"},
   {"lock","Bloquear","M18 8h-1V6c0-2.800-2.200-5-5-5S7 3.200 7 6v2H6c-1.100 0-2 .9-2 2v10c0 1.100.9 2 2 2h12c1.100 0 2-.9 2-2V10c0-1.100-.9-2-2-2zM9 6c0-1.700 1.300-3 3-3s3 1.300 3 3v2H9z","0","0","1","SETTINGS"},
   {"comfort","Confort visual","M12 4.500C7 4.500 2.700 7.600 1 12c1.700 4.400 6 7.500 11 7.500s9.300-3.100 11-7.500c-1.700-4.400-6-7.500-11-7.500zM12 17c-2.800 0-5-2.200-5-5s2.200-5 5-5 5 2.200 5 5-2.200 5-5 5z","0","0","1","NIGHT_DISPLAY_SETTINGS"},
   {"song","Buscar canción","M12 3v10.550c-.6-.34-1.270-.55-2-.55-2.200 0-4 1.800-4 4s1.800 4 4 4 4-1.800 4-4V7h4V3z","0","0","1","SETTINGS"},
   {"sim","SIM de datos","M18 2h-8L4 8v12c0 1.100.9 2 2 2h12c1.100 0 2-.9 2-2V4c0-1.100-.9-2-2-2zM8 12h8v7H8z","0","0","1","DATA_ROAMING_SETTINGS"},
   {"shot","Captura","M3 3h6v2H5v4H3zm12 0h6v6h-2V5h-4zM3 15h2v4h4v2H3zm16 0h2v6h-6v-2h4z","0","0","1","SETTINGS"},
   {"super","Superahorro","M7 2v11h3v9l7-12h-4l4-8z","0","0","1","BATTERY_SAVER_SETTINGS"},
   {"otg","OTG","M11 2l-3 4h2v9l-3-2v-2h1V7H4v4h1v3l5 3v2a2.500 2.500 0 1 0 2 0v-4l5-3V9h1V5h-4v4h1v2l-3 2V6h2z","0","0","1","SETTINGS"}};

  static final String[][] UI = {
   {"ui_edit","Botón editar","M3 4h8v6H3zm10 0h8v6h-8zM3 13h8v7H3zm10 6l6-6 2 2-6 6h-2z"},
   {"ui_gear","Botón ajustes","M11 2h2l.5 2.500 2 .8 2.100-1.400 1.400 1.400-1.400 2.100.8 2 2.600.6v2l-2.600.5-.8 2 1.400 2.100-1.400 1.400-2.100-1.400-2 .8-.5 2.600h-2l-.5-2.600-2-.8-2.100 1.400L5 16.600l1.400-2.100-.8-2L3 12v-2l2.600-.5.8-2L5 5.400 6.400 4l2.100 1.400 2-.8zM12 8a4 4 0 1 0 0 8 4 4 0 1 0 0-8z"},
   {"ui_power","Botón apagar","M11 3h2v9h-2zM7 5.500l1.400 1.500C7 8 6 9.900 6 12a6 6 0 0 0 12 0c0-2.100-1-4-2.400-5L17 5.500C19 7 20 9.400 20 12a8 8 0 0 1-16 0c0-2.600 1-5 3-6.500z"},
   {"snd_vib","Vibración","M8 4h8v16H8zM4 7h2v10H4zm14 0h2v10h-2zM1 10h1.500v4H1zm20.500 0H23v4h-1.500z"}};
  String sel; View strip, frame, signal; FrameLayout noteBox; ScrollView noteScroll; LinearLayout shelf, icons; TextView clearAll; boolean allNotes; String btName; android.bluetooth.BluetoothProfile[] profiles = new android.bluetooth.BluetoothProfile[3]; static int SLD, TXT; String bounce; View editBtn; ImageView blur; final Set<String> opened = new HashSet<>();
  int span(String id) { return ("," + sp().getString("wide", "wifi,data") + ",").contains("," + id + ",") ? 2 : 1; }
  void resize(String id, boolean wide) {
    List<String> w = new ArrayList<>(Arrays.asList(sp().getString("wide", "wifi,data").split(",")));
    w.remove(id); if (wide) w.add(id);
    sp().edit().putString("wide", TextUtils.join(",", w)).apply();
  }
  static int[] place(boolean[][] used, int w) {
    int r = 0, c = 0;
    while (used[r][c] || c + w > 4 || (w == 2 && used[r][c + 1])) if (++c == 4) { c = 0; r++; }
    for (int k = 0; k < w; k++) used[r][c + k] = true;
    return new int[]{r, c};
  }
  WindowManager wm; WindowManager.LayoutParams lp; FrameLayout root, page;
  View head, big, slider, bottom; TextView small, clock, toast; LinearLayout notes;
  final List<Tile> tiles = new ArrayList<>(); float p, downY, startP; boolean torch, dragging; static ShadeService me; VelocityTracker vel; ValueAnimator anim;
  float d; int W, H;
  int dp(float v) { return Math.round(v * d); }

  protected void onServiceConnected() {
    try {
      start();
      watchBluetooth();
      NotificationManager nm = getSystemService(NotificationManager.class);
      nm.createNotificationChannel(new NotificationChannel("qs", "QuickShade activo", NotificationManager.IMPORTANCE_MIN));
      startForeground(1, new Notification.Builder(this, "qs").setSmallIcon(android.R.drawable.ic_menu_view).setContentTitle("QuickShade activo").build());
    ((CameraManager) getSystemService(CAMERA_SERVICE)).registerTorchCallback(new CameraManager.TorchCallback() {
      public void onTorchModeChanged(String id, boolean on) { if (id.equals("0")) { torch = on; refresh(); } }
    }, null);
      registerReceiver(new BroadcastReceiver() {
        public void onReceive(Context c, Intent i) {
          String r = i.getStringExtra("reason");
          if (Intent.ACTION_SCREEN_OFF.equals(i.getAction()) || "homekey".equals(r) || "recentapps".equals(r)) close();
        }
      }, new IntentFilter(Intent.ACTION_CLOSE_SYSTEM_DIALOGS) {{ addAction(Intent.ACTION_SCREEN_OFF); }});
    }
    catch (Exception e) { Toast.makeText(this, "QuickShade: " + e, Toast.LENGTH_LONG).show(); }
  }
  void start() {
    d = getResources().getDisplayMetrics().density;
    W = getResources().getDisplayMetrics().widthPixels; H = getResources().getDisplayMetrics().heightPixels;
    wm = (WindowManager) getSystemService(WINDOW_SERVICE);
    typeface = null; String font = new String[]{"pixel", "oneui", "ios"}[sp().getInt("style", 0)];
    for (String ext : new String[]{".ttf", ".otf"}) try { typeface = Typeface.createFromAsset(getAssets(), font + ext); break; } catch (Exception ignored) {}
    theme();
    oneColors();
    build();
    lp = new WindowManager.LayoutParams(-1, -1, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT);
    lp.gravity = Gravity.TOP;
    if (android.os.Build.VERSION.SDK_INT >= 30) lp.setFitInsetsTypes(0);
    if (android.os.Build.VERSION.SDK_INT >= 28) lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
    lp.flags &= ~WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
    WindowManager.LayoutParams sl = new WindowManager.LayoutParams(-1, strip(), WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT);
    sl.gravity = Gravity.TOP;
    strip = new View(this);
    strip.setOnTouchListener((v, e) -> { if (e.getAction() == 0) begin(e); else drag(e); return true; });
    wm.addView(strip, sl);
    root.setVisibility(View.GONE); wm.addView(root, lp);
    set(0);
    me = this;
  }
  SharedPreferences sp() { return getSharedPreferences("qs", 0); }
  static int[] palette(int m) {
    float h = m == 2 ? 260 : 177; boolean k = m == 1;
    return new int[]{Color.HSVToColor(new float[]{h, .28f, k ? .13f : .8f}), Color.HSVToColor(0xEE, new float[]{h, k ? .2f : .07f, k ? .27f : .94f}),
        Color.HSVToColor(new float[]{h, .73f, k ? .7f : .42f}), k ? 0xFFE6F2F0 : 0xFF17302E, Color.HSVToColor(0xEE, new float[]{h, k ? .2f : .07f, k ? .27f : .94f})};
  }
  void theme() {
    int m = sp().getInt("theme", 0); int[] def = palette(m); String k = "c" + m;
    BG = sp().getInt(k + "_bg", def[0]); SLD = sp().getInt(k + "_sld", def[1]); ON = sp().getInt(k + "_acc", def[2]);
    INK = sp().getInt(k + "_ink", def[3]); OFF = sp().getInt(k + "_tog", def[4]);
    TXT = m == 1 || (m == 2 && Color.luminance(BG | 0xFF000000) < .35f) ? 0xFFE6F2F0 : 0xFF17302E;
    BG = (BG & 0xFFFFFF) | (Color.alpha(BG) * sp().getInt("alpha", 96) / 100 * (sp().getBoolean("blur", true) && android.os.Build.VERSION.SDK_INT >= 30 ? 78 : 100) / 100 << 24);
  }
  String b() { return sp().getInt("style", 0) == 2 ? "i" : "o"; }
  boolean ios() { return one != null && one.ios; }
  void oneColors() {
    if (sp().getInt("style", 0) == 0) return;
    boolean glass = sp().getBoolean("blur", true) && android.os.Build.VERSION.SDK_INT >= 30, night = sp().getInt((b() + "_mode"), 0) == 1;
    String k = night ? b() + "d" : b();
    BG = (sp().getInt(k + "_bg", night ? 0xFF0E1418 : 0xFF205068) & 0xFFFFFF) | (sp().getInt((b() + "_alpha"), glass ? 55 : 95) * 255 / 100 << 24);
    OFF = sp().getInt(k + "_tog", night ? 0x2AFFFFFF : 0x40FFFFFF); ON = -1; SLD = OFF; INK = -1; TXT = -1;
  }
  void rebuild() { if (anim != null) anim.cancel(); wm.removeViewImmediate(root); wm.removeViewImmediate(strip); tiles.clear(); one = null; editor = null; p = 0; dragging = false; pg = cur = 0; start(); }
  void close() { if (editor != null) rebuild(); else if (p > 0) go(0); }
  List<String> order() {
    return new ArrayList<>(Arrays.asList(sp().getString("order", "wifi,bt,torch,data,plane,rotate,spot,loc,cast,wallet,dnd,batt,alarm,dark").split(",")));
  }
  void openApp() { go(0); startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); }
  void pickApp(FrameLayout host, java.util.function.Consumer<String> chosen) {
    ScrollView list = new ScrollView(this); list.setBackground(bg(0xF51C1C1E, 28)); list.setClickable(true);
    LinearLayout body = new LinearLayout(this); body.setOrientation(1); body.setPadding(dp(16), dp(40), dp(16), dp(40)); list.addView(body);
    TextView cancel = text("Cancelar", 15); cancel.setTextColor(-1); cancel.setPadding(0, 0, 0, dp(12)); cancel.setOnClickListener(v -> host.removeView(list)); body.addView(cancel);
    List<android.content.pm.ResolveInfo> apps = getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0);
    Collections.sort(apps, new android.content.pm.ResolveInfo.DisplayNameComparator(getPackageManager()));
    for (android.content.pm.ResolveInfo app : apps) {
      TextView t = text(app.loadLabel(getPackageManager()).toString(), 16); t.setTextColor(-1); t.setPadding(0, dp(12), 0, dp(12));
      t.setOnClickListener(v -> { host.removeView(list); chosen.accept("app_" + app.activityInfo.packageName); }); body.addView(t);
    }
    host.addView(list, -1, -1);
  }
  String[] spec(String id) {
    if (id.startsWith("app_")) {
      String name = id.substring(4);
      try { name = getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(name, 0)).toString(); } catch (Exception e) { return null; }
      return new String[]{id, name, "M4 4h16v16H4z", "0", "0", "1", ""};
    }
    for (String[] s : T) if (s[0].equals(id)) return s; return null; }
  // quita el color de fondo dominante y deja solo la forma del dibujo
  static Bitmap silhouette(Bitmap src) {
    int w = src.getWidth(), h = src.getHeight(); int[] px = new int[w * h]; src.getPixels(px, 0, w, 0, 0, w, h);
    android.util.SparseIntArray count = new android.util.SparseIntArray(); int solid = 0, main = 0, best = 0;
    for (int c : px) {
      if (Color.alpha(c) < 200) continue;
      solid++; int k = c & 0xF0F0F0, n = count.get(k) + 1; count.put(k, n); if (n > best) { best = n; main = c; }
    }
    if (best < solid * .35f) return src;
    int[] out = new int[px.length]; int kept = 0;
    for (int i = 0; i < px.length; i++) {
      int c = px[i], d = Math.abs(Color.red(c) - Color.red(main)) + Math.abs(Color.green(c) - Color.green(main)) + Math.abs(Color.blue(c) - Color.blue(main));
      int a = Math.min(255, d * 2) * Color.alpha(c) / 255; out[i] = a << 24; if (a > 128) kept++;
    }
    return kept < solid * .06f ? src : Bitmap.createBitmap(out, w, h, Bitmap.Config.ARGB_8888);
  }
  // iconos de línea redondeada del estilo One UI
  static String oneIcon(String id) {
    switch (id) {
      case "wifi": return "M3 9.5c5-4.5 13-4.5 18 0M6.5 13c3-2.800 8-2.800 11 0M10 16.500c1.200-1 2.800-1 4 0M12 19.500v.1";
      case "bt": return "M7 8l10 8-5 4V4l5 4-10 8";
      case "sound": return "M4 9.500h3l5-4v13l-5-4H4zM15.500 9c1.800 1.600 1.800 4.400 0 6M18 6.500c3.300 3 3.300 8 0 11";
      case "torch": return "M8 4h8v3l-2 3v10h-4V10L8 7zM12 13v1";
      case "plane": return "M12 3v18M3 14l9-5 9 5M9 21l3-2 3 2";
      case "loc": return "M12 21c-9-9-7-17 0-18 7 1 9 9 0 18zM12 9v.1";
      case "rotate": return "M5 9a8 8 0 0 1 14 0M19 4v5h-5M19 15a8 8 0 0 1-14 0M5 20v-5h5";
      case "dnd": return "M12 3a9 9 0 1 0 0 18 9 9 0 1 0 0-18zM8 12h8";
      case "dark": return "M20 14A8.500 8.500 0 0 1 10 4a8.500 8.500 0 1 0 10 10z";
      case "data": return "M8 19V5L4 9M16 5v14l4-4";
      case "record": return "M4 8V4h4M16 4h4v4M20 16v4h-4M8 20H4v-4M9 9h6v6H9z";
      case "ui_gear": return "M12 9a3 3 0 1 0 0 6 3 3 0 1 0 0-6zM12 3v3M12 18v3M3 12h3M18 12h3M5.600 5.600l2.100 2.100M16.300 16.300l2.100 2.100M5.600 18.400l2.100-2.100M16.300 7.700l2.100-2.100";
      case "ui_power": return "M12 4v8M7 7a8 8 0 1 0 10 0";
      case "ui_edit": return "M5 19l1-4L16 5l3 3L9 18zM14 7l3 3";
      default: return null;
    }
  }
  // glifos rellenos de iOS
  static String iosIcon(String id) {
    switch (id) {
      case "data": return "M3 16h3v4H3zM8 13h3v7H8zM13 9h3v11h-3zM18 5h3v15h-3z";
      case "spot": return "M12 10a2 2 0 1 0 0 4 2 2 0 1 0 0-4zM12 6a6 6 0 0 0-4 10.500l1-1.200a4.500 4.500 0 1 1 6 0l1 1.200A6 6 0 0 0 12 6zM12 2a10 10 0 0 0-7 17l1-1.100a8.500 8.500 0 1 1 12 0l1 1.100A10 10 0 0 0 12 2z";
      case "batt": return "M3 8h16v8H3zM20 10h2v4h-2z";
      case "dnd": return "M13 2a10 10 0 1 0 9 13A9 9 0 0 1 13 2z";
      case "sound": return "M12 2c-4 0-6 3-6 7v5l-2 3h16l-2-3V9c0-4-2-7-6-7zM9.500 19h5L12 22z";
      case "rotate": return "M8 11V9a4 4 0 0 1 8 0v2h1v7H7v-7zm2 0h4V9a2 2 0 0 0-4 0zM12 1a11 11 0 0 1 11 11h-2A9 9 0 0 0 12 3zM12 23A11 11 0 0 1 1 12h2a9 9 0 0 0 9 9z";
      default: return null;
    }
  }
  View iconView(String[] s, int color) {
    Path path = PathParser.createPathFromPathData(s[2]); Bitmap raw = BitmapFactory.decodeFile(getFilesDir() + (sp().getInt("style", 0) >= 1 ? "/ic" + sp().getInt("style", 0) + "_" : "/ic_") + s[0]);
    boolean tint = sp().getBoolean("tint", true); Bitmap bm = raw != null && tint ? silhouette(raw) : raw;
    View v = new View(this) {
      protected void onDraw(Canvas c) {
        Paint q = new Paint(3); q.setColor((int) getTag());
        q.setStyle(Paint.Style.FILL_AND_STROKE); q.setStrokeWidth(.7f); q.setStrokeJoin(Paint.Join.ROUND); q.setStrokeCap(Paint.Cap.ROUND);
        q.setColorFilter(bm != null && tint ? new PorterDuffColorFilter((int) getTag(), PorterDuff.Mode.SRC_IN) : null);
        if (s[0].startsWith("app_")) {
          try { android.graphics.drawable.Drawable app = getPackageManager().getApplicationIcon(s[0].substring(4)); app.setBounds(0, 0, getWidth(), getHeight()); app.draw(c); } catch (Exception ignored) {}
          return;
        }
        int look = sp().getInt("style", 0);
        String solid = look == 2 ? iosIcon(s[0]) : null;
        String line = look == 1 || (look == 2 && solid == null && !"wifi,plane,torch,alarm,loc".contains(s[0])) ? oneIcon(s[0]) : null;
        if (bm == null && solid != null) { c.scale(getWidth() / 24f, getHeight() / 24f); c.drawPath(PathParser.createPathFromPathData(solid), q); return; }
        if (bm == null && line != null) {
          q.setStyle(Paint.Style.STROKE); q.setStrokeWidth(2.3f);
          c.scale(getWidth() / 24f, getHeight() / 24f); c.drawPath(PathParser.createPathFromPathData(line), q);
        } else if (bm != null) c.drawBitmap(bm, null, new Rect(0, 0, getWidth(), getHeight()), q);
        else { c.scale(getWidth() / 24f, getHeight() / 24f); c.drawPath(path, q); }
      }
    };
    v.setTag(color); return v;
  }
  int strip() {
    int id = getResources().getIdentifier("status_bar_height", "dimen", "android");
    return id > 0 ? getResources().getDimensionPixelSize(id) : dp(24);
  }
  // abre el panel sin gesto (botón de prueba)
  void show() {
    root.setVisibility(View.VISIBLE);
    refresh(); go(1);
  }

  GradientDrawable bg(int color, float r) { GradientDrawable g = new GradientDrawable(); g.setColor(color); g.setCornerRadius(dp(r)); return g; }
  TextView text(String s, float sp) { TextView t = new TextView(this); t.setText(s); t.setTextSize(sp); t.setTextColor(TXT); if (typeface != null) t.setTypeface(typeface); return t; }
  void put(View v, float x, float y, float w, float h) {
    FrameLayout.LayoutParams l = new FrameLayout.LayoutParams(w < 0 ? -1 : dp(w), h < 0 ? -2 : dp(h));
    l.leftMargin = dp(x); l.topMargin = dp(y); if (w < 0) l.rightMargin = dp(x); page.addView(v, l);
  }

  OneUi one; int forced; Typeface typeface;
  class Springy extends ScrollView {
    float lastY, pull; boolean touching;
    Springy() { super(ShadeService.this); setOverScrollMode(View.OVER_SCROLL_NEVER); }
    void back() { pull = 0; getChildAt(0).animate().translationY(0).setDuration(380).setInterpolator(new OvershootInterpolator(2)); }
    public boolean onInterceptTouchEvent(MotionEvent e) {
      if (e.getAction() == 0 && (canScrollVertically(1) || canScrollVertically(-1))) getParent().requestDisallowInterceptTouchEvent(true);
      return super.onInterceptTouchEvent(e);
    }
    public boolean dispatchTouchEvent(MotionEvent e) {
      if (e.getAction() == 0) { touching = true; lastY = e.getRawY(); }
      if (e.getAction() == 2) {
        float dy = e.getRawY() - lastY; lastY = e.getRawY();
        if ((dy > 0 && !canScrollVertically(-1)) || (dy < 0 && !canScrollVertically(1))) { pull += dy; getChildAt(0).setTranslationY(pull * .2f); }
        else if (pull != 0) back();
      }
      if (e.getAction() == 1 || e.getAction() == 3) { touching = false; if (pull != 0) back(); }
      return super.dispatchTouchEvent(e);
    }
    protected void onScrollChanged(int x, int y, int ox, int oy) {
      super.onScrollChanged(x, y, ox, oy);
      if (touching || Math.abs(y - oy) < dp(4) || (y > oy ? canScrollVertically(1) : canScrollVertically(-1))) return;
      getChildAt(0).animate().translationY(Math.max(-dp(26), Math.min(dp(26), oy - y))).setDuration(90).withEndAction(this::back);
    }
  }
  void makeNotes() {
    notes = new LinearLayout(this); notes.setOrientation(1);
    noteScroll = new Springy();
    noteScroll.addView(notes); noteScroll.setVerticalScrollBarEnabled(false);
    noteScroll.setOnScrollChangeListener((v, x, y, ox, oy) -> updateShelf());
    notes.addOnLayoutChangeListener((v, a1, a2, a3, a4, a5, a6, a7, a8) -> v.post(this::updateShelf));
    // iconos pendientes y "Borrar todo", justo debajo de la última tarjeta visible
    shelf = new LinearLayout(this); shelf.setOrientation(1); shelf.setGravity(Gravity.CENTER_HORIZONTAL);
    icons = new LinearLayout(this); icons.setGravity(Gravity.CENTER); icons.setLayoutTransition(new android.animation.LayoutTransition());
    shelf.addView(icons, -1, dp(34));
    clearAll = option("Borrar todo", v -> {
      for (int i = 0; i < notes.getChildCount(); i++) notes.getChildAt(i).animate().alpha(0).translationX(W / 3f).setStartDelay(i * 25L).setDuration(240);
      icons.animate().alpha(0).setDuration(240);
      v.postDelayed(() -> { icons.setAlpha(1); if (Notifs.me != null) Notifs.me.cancelAllNotifications(); if (p > 0) refresh(); }, 240 + notes.getChildCount() * 25L);
    }); shelf.addView(clearAll, -2, -2);
    noteScroll.setBackground(bg(0, 24)); noteScroll.setClipToOutline(true);
    FrameLayout.LayoutParams inset = new FrameLayout.LayoutParams(-1, -1); inset.setMargins(dp(12), dp(8), dp(12), dp(8));
    noteBox = new FrameLayout(this); noteBox.addView(noteScroll, inset); noteBox.addView(shelf, -1, -2);
    noteBox.setBackground(bg(OFF & 0x77FFFFFF, 24));
  }
  void build() {
    root = new FrameLayout(this) {
      public boolean onInterceptTouchEvent(MotionEvent e) {
        if (editor != null) return false;
        if (e.getAction() == 0) begin(e);
        return p == 0 || (ios() && p == 1 && e.getAction() == 2 && Math.abs(e.getRawX() - downX) > dp(40) && Math.abs(e.getRawX() - downX) > Math.abs(e.getRawY() - downY)) || (e.getAction() == 2 && (Math.abs(e.getRawY() - downY) > dp(12) || (p == 2 && pages > 1 && Math.abs(e.getRawX() - downX) > dp(20))));
      }
      public boolean onTouchEvent(MotionEvent e) { return editor != null || drag(e); }
      public boolean dispatchTouchEvent(MotionEvent e) {
        boolean r = super.dispatchTouchEvent(e);
        if (e.getAction() == 1 || e.getAction() == 3) {
          dragging = false;
          // nunca dejar el panel a medio abrir
          post(() -> { if (editor == null && !paging && (anim == null || !anim.isRunning())) go(Math.round(p)); });
        }
        return r;
      }
      public boolean dispatchKeyEvent(KeyEvent e) { if (e.getKeyCode() == 4 && e.getAction() == 1) { close(); return true; } return super.dispatchKeyEvent(e); }
    };
    page = new FrameLayout(this);
    page.setBackgroundColor(BG);
    blur = new ImageView(this); blur.setScaleType(ImageView.ScaleType.FIT_START); root.addView(blur, -1, -1);
    root.addView(page, -1, -1);
    if (sp().getInt("style", 0) >= 1) { makeNotes(); one = sp().getInt("style", 0) == 2 ? new Ios(this) : new OneUi(this); return; }
    float cell = (W / d - 32 - 27) / 4f;

    clock = text("", 42); put(clock, 16, 6, -1, -1);
    small = text("", 13); put(small, 16, 8, 160, -1);
    big = new View(this) {
      protected void onDraw(Canvas c) {
        Intent i = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int n = i == null ? 0 : i.getIntExtra("level", 0);
        Paint q = new Paint(1); q.setColor(TXT);
        c.drawRoundRect(0, 0, dp(32), dp(18), dp(6), dp(6), q); c.drawRoundRect(dp(33), dp(5), dp(36), dp(13), dp(2), dp(2), q);
        q.setColor(BG | 0xFF000000); q.setTextSize(dp(12)); q.setFakeBoldText(true); q.setTextAlign(Paint.Align.CENTER); c.drawText("" + n, dp(16), dp(13.5f), q);
      }
    };
    put(big, W / d - 54, 8, 38, 18);
    signal = new View(this) {
      protected void onDraw(Canvas c) {
        int level = 0;
        try { if (android.os.Build.VERSION.SDK_INT >= 28) level = ((android.telephony.TelephonyManager) getContext().getSystemService(TELEPHONY_SERVICE)).getSignalStrength().getLevel(); }
        catch (Exception ignored) {}
        Paint q = new Paint(1); q.setColor(TXT);
        for (int i = 0; i < 4; i++) { q.setAlpha(i < level ? 255 : 70); c.drawRoundRect(dp(i * 5), dp(14 - i * 4), dp(i * 5 + 3), dp(18), dp(1.5f), dp(1.5f), q); }
      }
    };
    put(signal, W / d - 80, 8, 20, 18);
    float len = (W / d - 32) * sp().getInt("len", 100) / 100f;
    frame = new View(this); frame.setBackground(bg(BG | 0xFF000000, 30)); frame.setAlpha(0); put(frame, (W / d - len) / 2 - 14, 142, len + 28, sp().getInt("thick", 40) + 28);
    slider = new Bright(); put(slider, (W / d - len) / 2, 156, len, sp().getInt("thick", 40));
    boolean[][] used = new boolean[400][4]; int last = 0;
    for (String id : order()) {
      String[] s = spec(id); if (s == null) continue;
      int w = span(id); int[] at = place(used, w); int r = at[0], c = at[1];
      Tile t = new Tile(s); t.col = c; t.row = r % 4; t.pn = r / 4; last = Math.max(last, t.pn);
      put(t, 16, 0, cell * w + 9 * (w - 1), cell * .95f); tiles.add(t);
    }
    pages = last + 1;
    // indicador de página: la píldora se transforma en punto
    dots = new View(this) {
      protected void onDraw(Canvas c) {
        Paint q = new Paint(1); q.setColor(TXT); float total = dp(16) + dp(8) * pages + dp(6) * (pages - 1), x = (getWidth() - total) / 2f;
        for (int i = 0; pages > 1 && i < pages; i++) {
          float f = Math.max(0, 1 - Math.abs(i - pg)), w = dp(8) + dp(16) * f;
          q.setAlpha((int) (100 + 155 * f)); c.drawRoundRect(x, dp(4), x + w, dp(12), dp(4), dp(4), q); x += w + dp(6);
        }
      }
    };
    put(dots, 0, 560, -1, 16);
    makeNotes();
    put(noteBox, 0, 0, -1, H / d - (32 + 2 * (cell * .95f + 8) + 8) - 16);
    LinearLayout bt = new LinearLayout(this); bt.setGravity(Gravity.CENTER_VERTICAL);
    toast = text("", 13); toast.setPadding(dp(16), 0, 0, 0); toast.setGravity(16); toast.setBackground(bg(OFF, 20)); toast.setAlpha(0);
    bt.addView(toast, new LinearLayout.LayoutParams(0, dp(36), 1));
        bt.addView(round(1, OFF, TXT, v -> openApp()));
    bt.addView(round(2, ON, -1, v -> { go(0); performGlobalAction(GLOBAL_ACTION_POWER_DIALOG); }));
    bottom = bt; put(bottom, 16, H / d - 48, -1, 40);
    editBtn = round(0, 0, TXT, v -> edit()); put(editBtn, W / d - 56, 548, 40, 40);
  }

  View round(int i, int color, int ink, View.OnClickListener c) {
    FrameLayout f = new FrameLayout(this); f.setBackground(bg(color, 20)); f.setOnClickListener(c);
    f.addView(iconView(UI[i], ink), new FrameLayout.LayoutParams(dp(20), dp(20), 17));
    LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(dp(40), dp(40)); l.leftMargin = dp(8); f.setLayoutParams(l); return f;
  }

  void begin(MotionEvent e) {
    if (anim != null) anim.cancel();
    dragging = true; paging = false; downX = e.getRawX(); downY = e.getRawY(); startP = p; vel = VelocityTracker.obtain(); vel.addMovement(e);
    if (p == 0 && ios()) { one.corner = e.getRawX() < W / 2f; one.notesMode(false); }
    if (p == 0) { snapshot(); root.setVisibility(View.VISIBLE); refresh(); }
  }
  void snapshot() {
    if (android.os.Build.VERSION.SDK_INT < 30 || !sp().getBoolean("blur", true)) { blur.setImageDrawable(null); return; }
    try {
      takeScreenshot(Display.DEFAULT_DISPLAY, getMainExecutor(), new TakeScreenshotCallback() {
        public void onSuccess(ScreenshotResult r) {
          try {
            Bitmap hard = Bitmap.wrapHardwareBuffer(r.getHardwareBuffer(), r.getColorSpace());
            Bitmap small = Bitmap.createScaledBitmap(hard.copy(Bitmap.Config.ARGB_8888, false), hard.getWidth() / 6, hard.getHeight() / 6, true);
            r.getHardwareBuffer().close();
            android.renderscript.RenderScript rs = android.renderscript.RenderScript.create(ShadeService.this);
            android.renderscript.Allocation in = android.renderscript.Allocation.createFromBitmap(rs, small), out = android.renderscript.Allocation.createTyped(rs, in.getType());
            android.renderscript.ScriptIntrinsicBlur b = android.renderscript.ScriptIntrinsicBlur.create(rs, android.renderscript.Element.U8_4(rs));
            b.setRadius(18); b.setInput(in); b.forEach(out); out.copyTo(small); rs.destroy();
            blur.setImageBitmap(small);
          } catch (Exception ignored) {}
        }
        public void onFailure(int code) {}
      });
    } catch (Exception ignored) {}
  }
  boolean drag(MotionEvent e) {
    vel.addMovement(e);
    float dx = e.getRawX() - downX;
    if (startP == 2 && pages > 1 && Math.abs(dx) > dp(20) && Math.abs(dx) > Math.abs(e.getRawY() - downY)) paging = true;
    if (paging) {
      if (e.getAction() == 2) { pg = Math.max(0, Math.min(pages - 1, cur - dx / W)); set(p); }
      if (e.getAction() == 1 || e.getAction() == 3) {
        dragging = false; cur = Math.max(0, Math.min(pages - 1, cur + (dx < -W / 5 ? 1 : dx > W / 5 ? -1 : 0)));
        ValueAnimator a = ValueAnimator.ofFloat(pg, cur); a.addUpdateListener(v -> { pg = (float) v.getAnimatedValue(); set(p); }); a.start();
      }
      return true;
    }
    if (one != null && startP == 1 && e.getRawY() - downY > dp(30)) { if (anim == null || !anim.isRunning()) go(2); dragging = false; return true; }
    if (e.getAction() == 2) { float over = startP + (e.getRawY() - downY) / dp(220) - (ios() ? 1 : 2); root.setPivotY(0); root.setScaleY(1 + Math.max(0, Math.min(1.5f, over)) * .035f); }
    if (e.getAction() == 2) set(Math.max(0, Math.min(2, startP + (e.getRawY() - downY) / dp(220))));
    if ((e.getAction() == 1) && ios() && Math.abs(dx) > dp(60) && Math.abs(dx) > Math.abs(e.getRawY() - downY)) {
      dragging = false; one.notesMode(dx > 0); if (p < 1) go(1); else set(1); return true;
    }
    if (e.getAction() == 1 || e.getAction() == 3) {
      dragging = false; if (root.getScaleY() != 1) root.animate().scaleY(1).setDuration(420).setInterpolator(new OvershootInterpolator(4));
      else if (e.getRawY() > downY && !ios()) { root.setPivotY(0); root.animate().scaleY(1.022f).setDuration(170).withEndAction(() -> root.animate().scaleY(1).setDuration(300).setInterpolator(new OvershootInterpolator(4))); }
      vel.computeCurrentVelocity(1000); float v = vel.getYVelocity();
      go(startP == 0 && v > dp(900) ? 2 : v > dp(500) ? (int) Math.min(2, Math.floor(p) + 1) : v < -dp(500) ? (int) Math.max(0, Math.ceil(p) - 1) : Math.round(p));
    }
    return true;
  }
  void go(int target) {
    if (ios()) target = Math.min(1, target);
    if (anim != null) anim.cancel();
    anim = ValueAnimator.ofFloat(p, target); anim.setDuration(one == null ? 32000 / sp().getInt("speed", 100) : 50000 / sp().getInt((b() + "_speed"), 100)); anim.setInterpolator(new DecelerateInterpolator(1.8f));
    anim.addUpdateListener(a -> set((float) a.getAnimatedValue())); anim.start();
  }

  // p: 0 cerrado, 1 ajustes rápidos, 2 expandido
  void set(float value) {
    if (one != null) { one.set(value); return; }
    if (value == 0) { pg = 0; cur = 0; allNotes = false; }
    p = value; float a = Math.min(1, p), e = Math.max(0, p - 1), k = sp().getInt("scale", 100) / 100f;
    int kind = sp().getInt("anim", 0);
    page.setPivotX(W / 2f); page.setPivotY(0);
    page.setAlpha(kind == 1 || kind == 3 ? 1 : a); page.getBackground().setAlpha(kind == 3 ? (int) (255 * a) : 255); page.setVisibility(p == 0 ? View.INVISIBLE : View.VISIBLE);
    page.setTranslationY(kind == 1 ? (a - 1) * H : 0);
    page.setScaleX(k); page.setScaleY(k);
    clock.setPivotX(0); clock.setPivotY(0); clock.setScaleX(.31f + .69f * e); clock.setScaleY(.31f + .69f * e); clock.setTranslationY(dp(24) * e);
    small.setTranslationX(dp(48) * (1 - e)); small.setTranslationY(dp(92) * e); big.setTranslationY(dp(91) * e); signal.setTranslationY(dp(91) * e);
    editBtn.setAlpha(e); editBtn.setVisibility(e == 0 ? View.INVISIBLE : View.VISIBLE); blur.setAlpha(a);
    slider.setTranslationY(-dp(90) * (1 - e)); slider.setAlpha(e); bottom.setAlpha(e);
    for (View v : new View[]{slider, bottom}) v.setVisibility(e == 0 ? View.INVISIBLE : View.VISIBLE);
    float cell = (W / d - 59) / 4f, top = 32 + 200 * e - (kind >= 2 ? 0 : 80 * (1 - a)), pitch = cell * .95f + 8;
    float edge = kind == 3 ? 32 + (2 * pitch + 8) * a : 9999;
    float squash = kind == 2 ? .4f + .6f * a : 1, late = Math.max(0, (a - .45f) / .55f);
    for (Tile t : tiles) {
      t.setTranslationX(dp(t.col * (cell + 9)) + (t.pn - pg) * W);
      t.setTranslationY(dp((top + t.row * pitch) * squash));
      // cortina: cada botón nace al 60 % de altura y crece al descubrirse
      int full = dp(cell * .95f); float shown = e > 0 ? 9999 : edge - (32 + t.row * pitch);
      float grow = kind == 3 && t.row < 2 && e == 0 ? Math.min(1, a / ((pitch + cell * .95f) / (2 * pitch + 8))) : 1;
      int high = Math.round(full * (.6f + .4f * grow));
      if (t.getLayoutParams().height != high) { t.getLayoutParams().height = high; t.requestLayout(); }
      t.setClipBounds(kind == 3 && t.row < 2 && shown < cell * .95f ? new Rect(0, 0, W, Math.max(0, Math.round(shown * d))) : null);
      if (t.row < 2) { t.setPivotY(0); t.setScaleY(squash); }
      if (t.row > 1) { t.setAlpha(e); t.setScaleX(.8f + .2f * e); t.setScaleY(.8f + .2f * e); t.setVisibility(e == 0 ? View.INVISIBLE : View.VISIBLE); }
    }
    dots.setAlpha(e); dots.invalidate();
    boolean curtain = kind == 3 && e == 0;
    float intro = curtain ? Math.min(1, a / .3f) : 1; intro = intro * intro * (3 - 2 * intro);
    for (View v : new View[]{clock, small, big, signal}) v.setAlpha(intro);
    for (Tile t : tiles) if (t.row < 2) t.setAlpha(intro);
    noteBox.setTranslationY(dp(curtain ? edge : top + 2 * pitch + 8 + 110 * (1 - late)) + e * H); noteBox.setAlpha(curtain ? intro : late);
    noteBox.getBackground().setAlpha(curtain ? (int) (255 * (.6f + .4f * a)) : 255); notes.setAlpha(curtain ? .6f + .4f * a : 1);
    root.setVisibility(p == 0 && !dragging ? View.GONE : View.VISIBLE);
  }

  void refresh() {
    Calendar c = Calendar.getInstance();
    if (one != null) one.refresh();
    else { clock.setText(android.text.format.DateFormat.format("H:mm", c));
    small.setText(android.text.format.DateFormat.format("EEE, d MMM", c)); big.invalidate(); signal.invalidate(); }
    for (Tile t : tiles) t.paint(false);
    notes.removeAllViews();
    Map<String, Integer> before = new HashMap<>();
    for (int i = 0; i < notes.getChildCount(); i++) { View v = notes.getChildAt(i); if (v.getTag() != null) before.put((String) ((Object[]) v.getTag())[0], v.getTop()); }
    notes.removeAllViews(); icons.removeAllViews();
    StatusBarNotification[] list = null;
    try { if (Notifs.me != null) list = Notifs.me.getActiveNotifications(); } catch (Exception ignored) {}
    List<List<StatusBarNotification>> groups = new ArrayList<>();
    if (list != null) {
      Arrays.sort(list, (x, y) -> Long.compare(y.getPostTime(), x.getPostTime()));
      for (StatusBarNotification n : list) {
        if (n.getPackageName().equals(getPackageName()) || (n.getNotification().flags & Notification.FLAG_GROUP_SUMMARY) != 0) continue;
        List<StatusBarNotification> last = groups.isEmpty() ? null : groups.get(groups.size() - 1);
        if (last != null && media(n) == null && media(last.get(0)) == null && last.get(0).getPackageName().equals(n.getPackageName())) last.add(n);
        else { List<StatusBarNotification> g = new ArrayList<>(); g.add(n); groups.add(g); }
      }
    }
    for (List<StatusBarNotification> g : groups) {
      String gk = "g:" + g.get(0).getPackageName(); boolean all = opened.contains(gk);
      for (int i = 0; i < (all ? g.size() : 1); i++) try {
        StatusBarNotification n = g.get(i);
        CharSequence title = n.getNotification().extras.getCharSequence(Notification.EXTRA_TITLE);
        if (title == null) title = n.getPackageName();
        List<String> keys = new ArrayList<>();
        if (all) keys.add(n.getKey()); else for (StatusBarNotification m : g) if (m.isClearable()) keys.add(m.getKey());
        String chip = i > 0 || g.size() == 1 ? null : all ? "Mostrar menos" : "+" + (g.size() - 1) + " más";
        addNote(n, title, n.getNotification().extras.getCharSequence(Notification.EXTRA_TEXT), keys, chip, gk);
        View card = notes.getChildAt(notes.getChildCount() - 2);
        ImageView ic = new ImageView(this); ic.setPadding(dp(6), dp(6), dp(6), dp(6)); ic.setColorFilter(TXT);
        try { ic.setImageDrawable(n.getNotification().getSmallIcon().loadDrawable(this)); } catch (Exception ignored) {}
        ic.setVisibility(View.GONE); icons.addView(ic, dp(34), dp(34));
        card.setTag(new Object[]{n.getKey(), ic});
        Integer old = before.get(n.getKey());
        if (old != null) card.post(() -> { card.setTranslationY(old - card.getTop()); card.animate().translationY(0).setDuration(280); });
      } catch (Exception x) { android.util.Log.e("QuickShade", "aviso", x); }
    }
    boolean none = notes.getChildCount() == 0;
    shelf.setVisibility(none ? View.GONE : View.VISIBLE);
    notes.setGravity(Gravity.CENTER_HORIZONTAL); notes.setPadding(0, dp(6), 0, dp(70));
    if (none) {
      TextView t = text(list == null ? "Sin conexión con las notificaciones.\nToca aquí y desactiva y activa el acceso" : "No hay notificaciones", 14);
      t.setGravity(17); t.setPadding(dp(16), dp(140), dp(16), dp(20));
      if (list == null) {
        t.setOnClickListener(v -> open("ACTION_NOTIFICATION_LISTENER_SETTINGS"));
        android.service.notification.NotificationListenerService.requestRebind(new ComponentName(this, Notifs.class));
      }
      notes.addView(t);
    }
  }

  void updateShelf() {
    int view = noteScroll.getHeight(); List<View> cards = new ArrayList<>();
    for (int i = 0; i < notes.getChildCount(); i++) if (notes.getChildAt(i).getTag() != null) cards.add(notes.getChildAt(i));
    if (view == 0 || cards.isEmpty()) return;
    int last = cards.get(cards.size() - 1).getBottom(), fourth = cards.size() > 4 ? cards.get(3).getBottom() : last;
    int pad = cards.size() > 4 ? Math.max(dp(100), view - fourth) : dp(90);
    if (notes.getPaddingBottom() != pad) notes.setPadding(0, dp(6), 0, pad);
    int y = noteScroll.getScrollY(), limit = y + Math.min(view - dp(90), fourth);
    for (int i = 0; i < cards.size(); i++) {
      View c = cards.get(i);
      float f = i < 4 ? 1 : Math.max(0, Math.min(1, (limit - c.getTop()) / (float) dp(60)));
      if (i >= 4) { c.setAlpha(f); c.setScaleX(.9f + .1f * f); c.setScaleY(.9f + .1f * f); }
      c.setVisibility(f == 0 ? View.INVISIBLE : View.VISIBLE);
      View ic = (View) ((Object[]) c.getTag())[1];
      int want = f < .5f ? View.VISIBLE : View.GONE;
      if (ic.getVisibility() != want) ic.setVisibility(want);
    }
    shelf.setTranslationY(dp(8) + (cards.size() > 4 ? Math.min(limit, last) : last) - y + dp(4));
  }

  class Arrow extends View {
    float k; final Paint q = new Paint(1);
    Arrow(int color, float k) { super(ShadeService.this); this.k = k; q.setColor(color); q.setStyle(Paint.Style.STROKE); q.setStrokeWidth(dp(1.7f)); q.setStrokeCap(Paint.Cap.ROUND); q.setStrokeJoin(Paint.Join.ROUND); }
    protected void onDraw(Canvas c) {
      float x = getWidth() / 2f, y = getHeight() / 2f, w = dp(4), h = dp(2) * k;
      Path path = new Path(); path.moveTo(x - w, y - h); path.lineTo(x, y + h); path.lineTo(x + w, y - h); c.drawPath(path, q);
    }
  }
  static int mix(int a, int b, float f) {
    return Color.rgb((int) (Color.red(a) + (Color.red(b) - Color.red(a)) * f), (int) (Color.green(a) + (Color.green(b) - Color.green(a)) * f), (int) (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * f));
  }
  android.media.session.MediaSession.Token media(StatusBarNotification n) {
    return n.getNotification().extras.getParcelable(Notification.EXTRA_MEDIA_SESSION);
  }
  // desvanece las tarjetas y después las descarta
  void dismiss(View card, List<String> keys, float direction) {
    card.animate().alpha(0).translationX(direction * card.getWidth()).setDuration(240)
        .withEndAction(() -> { if (Notifs.me != null) for (String k : keys) Notifs.me.cancelNotification(k); });
  }
  View mediaNote(StatusBarNotification n) {
    android.media.session.MediaController mc = new android.media.session.MediaController(this, media(n));
    FrameLayout card = new FrameLayout(this); card.setBackground(bg(mix(ON == -1 ? BG : ON, 0xFF000000, .45f), 28)); card.setClipToOutline(true);
    android.graphics.drawable.Icon cover = n.getNotification().getLargeIcon();
    if (cover != null) { ImageView art = new ImageView(this); art.setImageIcon(cover); art.setScaleType(ImageView.ScaleType.CENTER_CROP); art.setColorFilter(0x99000000, PorterDuff.Mode.SRC_ATOP); card.addView(art, -1, -1); }
    LinearLayout box = new LinearLayout(this); box.setOrientation(1); box.setPadding(dp(16), dp(12), dp(16), dp(8)); card.addView(box, -1, -1);
    CharSequence[] lines = {n.getNotification().extras.getCharSequence(Notification.EXTRA_TITLE), n.getNotification().extras.getCharSequence(Notification.EXTRA_TEXT)};
    for (int i = 0; i < 2; i++) { TextView t = text(lines[i] == null ? "" : lines[i].toString(), 15 - i * 2); t.setTextColor(-1); t.setSingleLine(); t.setEllipsize(TextUtils.TruncateAt.END); box.addView(t); }
    Wave bar = new Wave(this, -1); bar.live = mc; box.addView(bar, -1, dp(30));
    LinearLayout row = new LinearLayout(this); row.setGravity(Gravity.CENTER); box.addView(row, -1, dp(48));
    android.media.session.PlaybackState state = mc.getPlaybackState();
    boolean playing = state != null && state.getState() == android.media.session.PlaybackState.STATE_PLAYING;
    String[] paths = {"M6 6h2v12H6zM20 6v12l-10-6z", playing ? "M7 5h4v14H7zM13 5h4v14h-4z" : "M8 5l11 7-11 7z", "M16 6h2v12h-2zM4 6l10 6-10 6z"};
    for (int i = 0; i < 3; i++) {
      int which = i; FrameLayout button = new FrameLayout(this);
      button.addView(iconView(new String[]{"media" + i, "", paths[i]}, -1), new FrameLayout.LayoutParams(dp(24), dp(24), 17));
      button.setOnClickListener(v -> {
        if (which == 0) mc.getTransportControls().skipToPrevious();
        else if (which == 2) mc.getTransportControls().skipToNext();
        else if (playing) mc.getTransportControls().pause(); else mc.getTransportControls().play();
        v.postDelayed(() -> { if (p > 0) refresh(); }, 400);
      });
      row.addView(button, dp(72), dp(48));
    }
    card.setOnClickListener(v -> { try { go(0); n.getNotification().contentIntent.send(); } catch (Exception ignored) {} });
    return card;
  }
  void addNote(StatusBarNotification n, CharSequence title, CharSequence body, List<String> keys, String chip, String gk) {
    boolean darkPanel = TXT != 0xFF17302E;
    int face = darkPanel ? mix(ON, -1, .7f) : mix(ON, 0xFF000000, .68f), ink = darkPanel ? 0xFF1C1A1E : 0xFFF4F1F6;
    if (one != null) {
      boolean night = sp().getInt((b() + "_mode"), 0) == 1;
      face = night ? mix(BG, 0xFFFFFFFF, .12f) : mix(BG, 0xFFFFFFFF, .82f); ink = night ? 0xFFF4F6F8 : 0xFF14242C;
    }
    // 6: la multimedia usa su propia tarjeta
    if (media(n) != null) {
      LinearLayout.LayoutParams ml = new LinearLayout.LayoutParams(-1, dp(168)); ml.setMargins(0, dp(3), 0, dp(3));
      notes.addView(mediaNote(n), ml); View gap = new View(this); gap.setVisibility(View.GONE); notes.addView(gap); return;
    }
    CharSequence big = n.getNotification().extras.getCharSequence(Notification.EXTRA_BIG_TEXT);
    if (big != null) body = big;
    LinearLayout t = new LinearLayout(this); t.setPadding(dp(14), dp(14), dp(10), dp(14)); t.setBackground(bg(face, 24));
    ImageView icon = new ImageView(this);
    try { icon.setImageDrawable(getPackageManager().getApplicationIcon(n.getPackageName())); } catch (Exception ignored) {}
    t.addView(icon, dp(36), dp(36));
    LinearLayout words = new LinearLayout(this); words.setOrientation(1); words.setPadding(dp(14), 0, dp(6), 0);
    String app = n.getPackageName();
    try { app = getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(app, 0)).toString(); } catch (Exception ignored) {}
    TextView from = text(app, 12), head = text(title.toString(), 14), msg = text(body == null ? "" : body.toString(), 14);
    for (TextView x : new TextView[]{from, head, msg}) { x.setTextColor(ink); x.setEllipsize(TextUtils.TruncateAt.END); words.addView(x); }
    head.setTypeface(typeface, Typeface.BOLD);
    String key = n.getKey(); boolean open = opened.contains(key);
    boolean longText = body != null && (body.length() > 70 || body.toString().contains("\n")) || title.length() > 34;
    from.setMaxLines(1); head.setMaxLines(open ? 4 : 1); msg.setMaxLines(open ? 30 : 2);
    Object picture = n.getNotification().extras.get(Notification.EXTRA_PICTURE);
    if (picture instanceof Bitmap) {
      ImageView shot = new ImageView(this); shot.setImageBitmap((Bitmap) picture); shot.setScaleType(ImageView.ScaleType.CENTER_CROP);
      shot.setBackground(bg(0, 16)); shot.setClipToOutline(true);
      LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(-1, dp(130)); sl.topMargin = dp(8); words.addView(shot, sl);
    }
    // 12: descargas y otros progresos
    int max = n.getNotification().extras.getInt(Notification.EXTRA_PROGRESS_MAX, 0);
    boolean waiting = n.getNotification().extras.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE);
    if (max > 0 || waiting) {
      Wave bar = new Wave(this, ink); bar.moving = true;
      bar.frac = waiting ? 1 : n.getNotification().extras.getInt(Notification.EXTRA_PROGRESS) / (float) max;
      words.addView(bar, -1, dp(22));
    }
    if (chip != null) {
      TextView more = text(chip, 12); more.setTextColor(ink); more.setTypeface(typeface, Typeface.BOLD); more.setPadding(0, dp(6), dp(12), dp(2));
      more.setOnClickListener(v -> { if (!opened.remove(gk)) opened.add(gk); refresh(); });
      words.addView(more, -2, -2);
    }
    t.addView(words, new LinearLayout.LayoutParams(0, -2, 1));
    android.graphics.drawable.Icon large = n.getNotification().getLargeIcon();
    if (large != null && !(picture instanceof Bitmap)) {
      ImageView thumb = new ImageView(this); thumb.setImageIcon(large); thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
      thumb.setBackground(bg(0, 12)); thumb.setClipToOutline(true); t.addView(thumb, dp(48), dp(48));
    }
    if (longText) {
      Arrow arrow = new Arrow(ink, open ? -1 : 1);
      arrow.setBackground(bg(ink & 0x22FFFFFF, 12));
      arrow.setOnClickListener(v -> {
        boolean now = !opened.remove(key); if (now) opened.add(key);
        android.transition.TransitionManager.beginDelayedTransition(notes, new android.transition.AutoTransition().setDuration(260));
        head.setMaxLines(now ? 4 : 1); msg.setMaxLines(now ? 30 : 2);
        ValueAnimator m = ValueAnimator.ofFloat(arrow.k, now ? -1 : 1); m.setDuration(260);
        m.addUpdateListener(u -> { arrow.k = (float) u.getAnimatedValue(); arrow.invalidate(); }); m.start();
      });
      t.addView(arrow, dp(30), dp(24));
    }
    t.setOnClickListener(v -> {
      go(0);
      try { n.getNotification().contentIntent.send(); }
      catch (Exception e) { try { startActivity(getPackageManager().getLaunchIntentForPackage(n.getPackageName()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (Exception ignored) {} }
      if ((n.getNotification().flags & Notification.FLAG_AUTO_CANCEL) != 0 && Notifs.me != null) Notifs.me.cancelNotification(n.getKey());
    });
    LinearLayout opts = new LinearLayout(this); opts.setGravity(Gravity.END); opts.setVisibility(View.GONE);
    opts.addView(option("Ajustes de la app", v -> {
      go(0); startActivity(new Intent("android.settings.APP_NOTIFICATION_SETTINGS").putExtra("android.provider.extra.APP_PACKAGE", n.getPackageName()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }));
    opts.addView(option("Descartar", v -> dismiss(t, keys, 1)));
    t.setOnLongClickListener(v -> { opts.setVisibility(opts.getVisibility() == View.GONE ? View.VISIBLE : View.GONE); return true; });
    final float[] start = new float[2]; final boolean[] swipe = {false};
    t.setOnTouchListener((v, e) -> {
      float dx = e.getRawX() - start[0];
      if (e.getAction() == 0) { start[0] = e.getRawX(); start[1] = e.getRawY(); swipe[0] = false; return false; }
      if (e.getAction() == 2 && !swipe[0] && Math.abs(dx) > dp(10) && Math.abs(dx) > Math.abs(e.getRawY() - start[1])) {
        swipe[0] = true; v.cancelLongPress(); v.setPressed(false); v.getParent().requestDisallowInterceptTouchEvent(true);
      }
      if (!swipe[0]) return false;
      v.setTranslationX(dx); v.setAlpha(1 - Math.min(1, Math.abs(dx) / v.getWidth()));
      if (e.getAction() == 1 && Math.abs(dx) > v.getWidth() / 3 && n.isClearable()) dismiss(v, keys, Math.signum(dx));
      else if (e.getAction() == 1 || e.getAction() == 3) v.animate().translationX(0).alpha(1);
      return true;
    });
    LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(-1, -2); l.setMargins(0, dp(3), 0, dp(3)); notes.addView(t, l); notes.addView(opts);
  }
  TextView option(String s, View.OnClickListener c) {
    TextView t = text(s, 13); t.setPadding(dp(14), dp(8), dp(14), dp(8)); t.setBackground(bg(OFF, 16)); t.setOnClickListener(c); return t;
  }

  void edit() {
    sel = null; editor = new ScrollView(this); editor.setBackgroundColor(BG | 0xFF000000); root.addView(editor, -1, -1); fill(order());
  }
  String category(String id) {
    if (Arrays.asList("wifi", "bt", "data", "plane", "spot", "cast", "sim", "otg").contains(id)) return "Conectividad";
    if (Arrays.asList("rotate", "dark", "record", "comfort", "shot").contains(id)) return "Pantalla";
    if (Arrays.asList("loc", "lock").contains(id)) return "Privacidad";
    return "Utilidades";
  }
  void fill(List<String> on) {
    if (editor == null) return;
    sp().edit().putString("order", TextUtils.join(",", on)).apply();
    LinearLayout l = new LinearLayout(this); l.setOrientation(1); l.setPadding(dp(16), dp(36), dp(16), dp(60));
    LinearLayout top = new LinearLayout(this); top.setGravity(16);
    TextView back = text("←", 24); back.setOnClickListener(v -> v.post(() -> { rebuild(); show(); go(2); }));
    top.addView(back, new LinearLayout.LayoutParams(0, -2, 1));
    TextView del = option("Quitar", v -> { if (sel != null) { bounce = null; on.remove(sel); sel = null; fill(on); } });
    del.setTextColor(-1); del.setBackground(bg(ON, 20)); del.setAlpha(sel == null ? .5f : 1); top.addView(del); l.addView(top);
    l.addView(text("Editar recuadros", 26));
    l.addView(option("＋ Añadir una app", v -> pickApp(root, id -> { if (!on.contains(id)) on.add(id); fill(on); })));
    l.addView(text("Selecciona los recuadros para reordenarlos y cambiar su tamaño", 13));

    FrameLayout box = new FrameLayout(this); GradientDrawable border = bg(0, 28); border.setStroke(dp(2), ON); box.setBackground(border);
    int cell = (W - dp(32) - dp(24) - dp(24)) / 4, step = cell + dp(8);
    boolean[][] used = new boolean[400][4];
    for (String id : on) {
      String[] s = spec(id); if (s == null) continue;
      int w = span(id); int[] at = place(used, w); boolean chosen = id.equals(sel);
      LinearLayout chip = new LinearLayout(this); chip.setGravity(17);
      GradientDrawable back2 = bg(OFF, 40); if (chosen) back2.setStroke(dp(2), ON); chip.setBackground(back2);
      chip.addView(iconView(s, INK), dp(24), dp(24));
      if (w == 2) { TextView name = text(s[1], 12); name.setSingleLine(); name.setPadding(dp(10), 0, 0, 0); chip.addView(name); }
      FrameLayout.LayoutParams fp = new FrameLayout.LayoutParams(cell * w + dp(8) * (w - 1), cell);
      fp.leftMargin = dp(12) + at[1] * step; fp.topMargin = dp(12) + at[0] * step; box.addView(chip, fp);
      if (id.equals(bounce)) {
        bounce = null; chip.setPivotX(0); chip.setScaleX(w == 2 ? .5f : 1.6f); chip.setScaleY(.8f);
        chip.animate().scaleX(1).scaleY(1).setDuration(420).setInterpolator(new OvershootInterpolator(3));
      }
      chip.setOnClickListener(v -> v.animate().scaleX(1.1f).scaleY(1.1f).setDuration(90).withEndAction(() -> { sel = chosen ? null : id; fill(on); }));
      chip.setOnLongClickListener(v -> { v.setScaleX(1.15f); v.setScaleY(1.15f); return v.startDragAndDrop(null, new View.DragShadowBuilder(v), id, 0); });
      chip.setOnDragListener((v, e) -> {
        if (e.getAction() == DragEvent.ACTION_DRAG_ENTERED) v.animate().scaleX(.82f).scaleY(1.08f).setDuration(130);
        if (e.getAction() == DragEvent.ACTION_DRAG_EXITED || e.getAction() == DragEvent.ACTION_DRAG_ENDED) v.animate().scaleX(1).scaleY(1).setDuration(260).setInterpolator(new OvershootInterpolator(4));
        if (e.getAction() == DragEvent.ACTION_DROP) {
          bounce = (String) e.getLocalState();
          String from = (String) e.getLocalState(); int to = on.indexOf(id); on.remove(from); on.add(to, from); v.post(() -> fill(on));
        }
        return true;
      });
      if (chosen) {
        // tirador: arrastrar o tocar para pasar de 1:1 a 2:1 y viceversa
        View grip = new View(this); grip.setBackground(bg(ON, 8));
        FrameLayout handle = new FrameLayout(this); handle.addView(grip, new FrameLayout.LayoutParams(dp(9), dp(24), 17));
        FrameLayout.LayoutParams hp = new FrameLayout.LayoutParams(dp(32), dp(48));
        hp.leftMargin = fp.leftMargin + fp.width - dp(16); hp.topMargin = fp.topMargin + cell / 2 - dp(24); box.addView(handle, hp);
        final float[] x = new float[1];
        handle.setOnTouchListener((v, e) -> {
          v.getParent().requestDisallowInterceptTouchEvent(true);
          if (e.getAction() == 0) x[0] = e.getRawX();
          if (e.getAction() == 1) {
            float dx = e.getRawX() - x[0];
            bounce = id; resize(id, dx > dp(16) || (dx >= -dp(16) && w == 1)); v.post(() -> fill(on));
          }
          return true;
        });
      }
    }
    box.setPadding(0, 0, 0, dp(12));
    LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2); bp.topMargin = dp(16); l.addView(box, bp);

    for (String cat : new String[]{"Conectividad", "Utilidades", "Pantalla", "Privacidad"}) {
      LinearLayout card = new LinearLayout(this); card.setOrientation(1); card.setPadding(dp(12), dp(14), dp(12), dp(8)); card.setBackground(bg(OFF & 0x99FFFFFF, 24));
      card.addView(text(cat, 15));
      GridLayout g = new GridLayout(this); g.setColumnCount(4); card.addView(g);
      for (String[] s : T) {
        String id = s[0]; if (!category(id).equals(cat)) continue;
        boolean active = on.contains(id);
        LinearLayout item = new LinearLayout(this); item.setOrientation(1); item.setGravity(1);
        FrameLayout circle = new FrameLayout(this); View face = new View(this); face.setBackground(bg(OFF, 40));
        circle.addView(face, new FrameLayout.LayoutParams(dp(60), dp(60), 17));
        circle.addView(iconView(s, INK), new FrameLayout.LayoutParams(dp(24), dp(24), 17));
        if (!active) {
          TextView plus = text("+", 14); plus.setGravity(17); plus.setTextColor(-1); plus.setBackground(bg(ON, 12));
          circle.addView(plus, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.END | Gravity.TOP));
        }
        item.addView(circle, dp(68), dp(68));
        TextView name = text(s[1], 11); name.setGravity(17); name.setMaxLines(2); item.addView(name);
        item.setAlpha(active ? .4f : 1);
        item.setOnClickListener(v -> { if (!on.contains(id)) v.animate().scaleX(.7f).scaleY(1.2f).setDuration(120).withEndAction(() -> { bounce = id; on.add(id); fill(on); }); });
        GridLayout.LayoutParams gp = new GridLayout.LayoutParams(); gp.width = (W - dp(56)) / 4; gp.height = dp(108); g.addView(item, gp);
      }
      LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2); cp.topMargin = dp(10); l.addView(card, cp);
    }
    TextView reset = option("Restablecer", v -> { sp().edit().remove("order").remove("wide").apply(); sel = null; fill(order()); });
    reset.setTextColor(-1); reset.setBackground(bg(ON, 20));
    LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-2, -2); rp.gravity = 1; rp.topMargin = dp(16); l.addView(reset, rp);
    editor.removeAllViews(); editor.addView(l);
  }

  boolean can() {
    if (Settings.System.canWrite(this)) return true;
    open("action.MANAGE_WRITE_SETTINGS"); return false;
  }
  void open(String action) {
    go(0);
    Intent i = action.isEmpty() ? new Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS) : new Intent("android.settings." + action);
    try { startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (Exception e) { startActivity(new Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); }
  }
  String connected(String id) {
    try {
      if (id.equals("wifi")) {
        String n = ((WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE)).getConnectionInfo().getSSID();
        return n == null || n.contains("unknown ssid") ? null : n.replace("\"", "");
      }
      if (id.equals("bt")) {
        for (android.bluetooth.BluetoothProfile pr : profiles)
          if (pr != null && !pr.getConnectedDevices().isEmpty()) return pr.getConnectedDevices().get(0).getName();
        return btName;
      }
    } catch (Exception ignored) {}
    return null;
  }
  void watchBluetooth() {
    BluetoothAdapter a = BluetoothAdapter.getDefaultAdapter(); if (a == null) return;
    android.bluetooth.BluetoothProfile.ServiceListener l = new android.bluetooth.BluetoothProfile.ServiceListener() {
      public void onServiceConnected(int type, android.bluetooth.BluetoothProfile pr) { profiles[type] = pr; }
      public void onServiceDisconnected(int type) { profiles[type] = null; }
    };
    a.getProfileProxy(this, l, 1); a.getProfileProxy(this, l, 2);
    IntentFilter f = new IntentFilter(android.bluetooth.BluetoothDevice.ACTION_ACL_CONNECTED);
    f.addAction(android.bluetooth.BluetoothDevice.ACTION_ACL_DISCONNECTED);
    registerReceiver(new BroadcastReceiver() {
      public void onReceive(Context c, Intent i) {
        android.bluetooth.BluetoothDevice dev = i.getParcelableExtra(android.bluetooth.BluetoothDevice.EXTRA_DEVICE);
        btName = android.bluetooth.BluetoothDevice.ACTION_ACL_CONNECTED.equals(i.getAction()) && dev != null ? dev.getName() : null;
        if (p > 0) refresh();
      }
    }, f);
  }
  boolean isOn(String id) {
    try { return state(id); } catch (Exception e) { return false; }
  }
  boolean state(String id) {
    switch (id) {
      case "wifi": return ((WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE)).isWifiEnabled();
      case "bt": BluetoothAdapter b = BluetoothAdapter.getDefaultAdapter(); return b != null && b.isEnabled();
      case "torch": return torch;
      case "rotate": return Settings.System.getInt(getContentResolver(), "accelerometer_rotation", 0) == 1;
      case "plane": return Settings.Global.getInt(getContentResolver(), "airplane_mode_on", 0) == 1;
      case "data": return Settings.Global.getInt(getContentResolver(), "mobile_data", 0) == 1;
      case "loc": return ((android.location.LocationManager) getSystemService(LOCATION_SERVICE)).isProviderEnabled("gps");
      case "sound": return ((AudioManager) getSystemService(AUDIO_SERVICE)).getRingerMode() != 2;
      case "spot":
        try { Object w = getApplicationContext().getSystemService(WIFI_SERVICE); return (Boolean) w.getClass().getMethod("isWifiApEnabled").invoke(w); }
        catch (Exception x) { return false; }
      case "batt": case "super": return ((android.os.PowerManager) getSystemService(POWER_SERVICE)).isPowerSaveMode();
      case "comfort": return Settings.Secure.getInt(getContentResolver(), "night_display_activated", 0) == 1;
      case "dark": return (getResources().getConfiguration().uiMode & 48) == 32;
      case "dnd": return ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).getCurrentInterruptionFilter() > 1;
      default: return false;
    }
  }
  void animateIcon(View v, String id) {
    ObjectAnimator o;
    switch (id) {
      case "alarm": case "sound": case "dnd": o = ObjectAnimator.ofFloat(v, "rotation", 0, -25, 22, -15, 8, 0); break;
      case "plane": o = ObjectAnimator.ofFloat(v, "translationY", 0, -dp(10), dp(4), 0); break;
      case "data": case "loc": case "shot": o = ObjectAnimator.ofFloat(v, "translationY", 0, -dp(7), 0, -dp(3), 0); break;
      case "dark": case "comfort": o = ObjectAnimator.ofFloat(v, "rotation", 0, 360); break;
      case "rotate": return;
      case "bt": case "wallet": case "lock": case "sim": o = ObjectAnimator.ofFloat(v, "rotationY", 0, 360); break;
      default: o = ObjectAnimator.ofPropertyValuesHolder(v, PropertyValuesHolder.ofFloat("scaleX", 1, .6f, 1.2f, 1), PropertyValuesHolder.ofFloat("scaleY", 1, .6f, 1.2f, 1));
    }
    o.setDuration(450); o.start();
  }

  void launch(String id) {
    go(0);
    String own = sp().getString("act_" + id, "").trim();
    List<Intent> tries = new ArrayList<>();
    if (own.contains("/")) tries.add(new Intent().setComponent(ComponentName.unflattenFromString(own)));
    if (id.equals("record")) tries.add(new Intent().setClassName("com.coloros.screenrecorder", "com.coloros.screenrecorder.MainActivity"));
    if (id.equals("otg")) tries.add(new Intent().setClassName("com.mediatek.engineermode", "com.mediatek.engineermode.usb.UsbOtgSwitch"));
    String error = "no encontrada";
    for (Intent i : tries) {
      if (i == null) continue;
      try { startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); return; } catch (Exception e) { error = e.getClass().getSimpleName(); }
    }
    Toast.makeText(this, "No se pudo abrir la actividad: " + error, 1).show();
  }

  void toggle(Tile t) {
    if (t.id.startsWith("app_")) { go(0); Intent run = getPackageManager().getLaunchIntentForPackage(t.id.substring(4)); if (run != null) startActivity(run.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); return; }
    boolean on = isOn(t.id);
    try {
      switch (t.id) {
        case "wifi": ((WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE)).setWifiEnabled(!on); break;
        case "bt": if (on) BluetoothAdapter.getDefaultAdapter().disable(); else BluetoothAdapter.getDefaultAdapter().enable(); break;
        case "torch": ((CameraManager) getSystemService(CAMERA_SERVICE)).setTorchMode("0", !on); break;
        case "rotate": if (can()) Settings.System.putInt(getContentResolver(), "accelerometer_rotation", on ? 0 : 1); break;
        case "dnd": ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).setInterruptionFilter(on ? 1 : 2); break;
        case "sound": AudioManager am = (AudioManager) getSystemService(AUDIO_SERVICE); am.setRingerMode(am.getRingerMode() == 2 ? 1 : 2); break;
        case "lock": go(0); performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN); return;
        case "shot": go(0); root.postDelayed(() -> performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT), 600); return;
        case "assist": go(0); startActivity(new Intent(Intent.ACTION_VOICE_COMMAND).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); return;
        case "song": go(0); startActivity(new Intent("com.google.android.googlequicksearchbox.MUSIC_SEARCH").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); return;
        case "record": case "otg": launch(t.id); return;
        default: open(t.action); return;
      }
    } catch (Exception e) { open(t.action); return; }
    toast.setText(t.title); toast.animate().cancel(); toast.setAlpha(1); toast.animate().alpha(0).setStartDelay(2500);
    root.postDelayed(() -> t.paint(true), 150);
    root.postDelayed(() -> t.paint(true), 1500);
  }

  class Tile extends LinearLayout {
    final String id, title, action; final int span; int col, row, pn; Boolean was;
    View icon; final TextView label; final GradientDrawable back = bg(OFF, 40), chip = bg(OFF, 18);
    Tile(String[] s) {
      super(ShadeService.this);
      id = s[0]; title = s[1]; span = forced > 0 ? forced : span(id); action = s[6];
      setBackground(back); setGravity(span == 2 ? Gravity.CENTER_VERTICAL : Gravity.CENTER);
      icon = iconView(s, INK);
      FrameLayout holder = new FrameLayout(ShadeService.this);
      holder.addView(icon, new FrameLayout.LayoutParams(dp(sp().getInt(sp().getInt("style", 0) >= 1 ? (b() + "_size") : "size", 24)), dp(sp().getInt(sp().getInt("style", 0) >= 1 ? (b() + "_size") : "size", 24)), 17));
      if (span == 2) holder.setBackground(chip);
      LayoutParams h = new LayoutParams(dp(span == 2 ? 52 : 40), dp(span == 2 ? 52 : 40)); h.leftMargin = span == 2 ? dp(10) : 0;
      addView(holder, h);
      label = text(title, 13);
      if (span == 2) {
        label.setSingleLine(); label.setEllipsize(TextUtils.TruncateAt.MARQUEE); label.setMarqueeRepeatLimit(-1); label.setSelected(true);
        label.setPadding(dp(8), 0, dp(10), 0); addView(label, new LayoutParams(0, -2, 1));
      }
      setOnClickListener(v -> {
        animateIcon(icon, id);
        for (Tile o : tiles) {
          boolean mine = o == this, near = o.row == row && o.pn == pn && (o.col + o.span == col || col + span == o.col);
          if (!mine && !near) continue;
          o.setPivotX(mine ? o.getWidth() / 2f : o.col < col ? 0 : o.getWidth());
          o.animate().scaleX(mine ? 1.1f : .9f).setDuration(110).withEndAction(() -> o.animate().scaleX(1).setDuration(180));
        }
        toggle(this);
      });
      setOnLongClickListener(v -> { open(action); return true; });
    }
    public boolean onTouchEvent(MotionEvent e) {
      float s = e.getAction() == 0 ? (ios() ? .84f : .93f) : 1;
      animate().setInterpolator(new OvershootInterpolator(ios() ? 4 : 1));
      if (row < 2 || p == 2 || ios()) animate().scaleX(s).scaleY(s).setDuration(120);
      return super.onTouchEvent(e);
    }
    void paint(boolean animate) {
      boolean on = isOn(id);
      if (span == 2) label.setText(on && connected(id) != null ? connected(id) : title + (on ? "  ·  Activado" : "  ·  Desactivado"));
      if (id.equals("sound")) {
        int mode = ((AudioManager) getSystemService(AUDIO_SERVICE)).getRingerMode();
        String[] look = mode == 2 ? spec("sound") : UI[3];
        ViewGroup box = (ViewGroup) icon.getParent(); ViewGroup.LayoutParams size = icon.getLayoutParams();
        box.removeView(icon); icon = iconView(look, INK); box.addView(icon, size);
      } else if (animate && was != null && was == on) return;
      was = on;
      if (ios()) {
        int own = id.equals("data") || id.equals("spot") ? 0xFF30D158 : id.equals("plane") ? 0xFFFF9F0A : id.equals("rotate") || id.equals("sound") ? 0xFFFF453A : id.equals("dnd") ? 0xFF5E5CE6 : id.equals("dark") ? 0xFF1C1C1E : 0xFF0A84FF;
        int face2 = sp().getInt("i_on", -1), mark = sp().getInt("i_acc", own);
        if (span == 1 && on) back.setColor(face2); else { back.setOrientation(GradientDrawable.Orientation.TL_BR); back.setColors(new int[]{0x55FFFFFF, 0x18FFFFFF, 0x30FFFFFF}); }
        back.setCornerRadius(dp(40)); back.setStroke(dp(1), 0x66FFFFFF);
        chip.setCornerRadius(dp(40)); chip.setColor(on ? face2 : 0x38FFFFFF);
        icon.setTag(on ? mark : -1); icon.invalidate(); return;
      }
      if (one != null) {
        back.setColor(span == 1 && on ? -1 : 0x40FFFFFF); back.setCornerRadius(dp(40)); chip.setCornerRadius(dp(40));
        chip.setColor(on ? -1 : 0x40FFFFFF); icon.setTag(on ? sp().getInt((b() + "_acc"), 0xFF1B6FB0) : -1); icon.invalidate(); return;
      }
      int fill = on ? ON : OFF;
      // Los botones activos pasan de círculo a cuadrado redondeado
      if (span == 1) {
        back.setColor(fill);
        ValueAnimator m = ValueAnimator.ofFloat(on ? 40 : 22, on ? 22 : 40); m.setDuration(animate ? 260 : 0);
        m.addUpdateListener(a -> back.setCornerRadius(dp((float) a.getAnimatedValue()))); m.start();
      } else { chip.setColor(on ? ON : 0x66FFFFFF); back.setCornerRadius(dp(sp().getInt("radius", 28))); }
      icon.setTag(on ? -1 : INK); icon.invalidate();
      if (id.equals("rotate") && animate) icon.setRotation(icon.getRotation() - 360);
      if (id.equals("rotate")) icon.animate().rotation(on ? 0 : -45).setDuration(animate ? 450 : 0);
    }
  }

  class Bright extends View {
    final Paint q = new Paint(1); boolean onButton;
    Bright() { super(ShadeService.this); }
    boolean auto() { return Settings.System.getInt(getContentResolver(), "screen_brightness_mode", 0) == 1; }
    protected void onDraw(Canvas c) {
      float x = getWidth() * Settings.System.getInt(getContentResolver(), "screen_brightness", 128) / 255f, h = getHeight(), g = dp(5), cx = getWidth() - dp(22);
      q.setColor(SLD); c.drawRoundRect(x + g, 0, getWidth(), h, dp(10), dp(10), q);
      q.setColor(ON); c.drawRoundRect(0, 0, Math.max(0, x - g), h, dp(10), dp(10), q);
      c.drawRoundRect(x - dp(3), 0, x + dp(3), h, dp(3), dp(3), q);
      int ink = x > cx ? -1 : INK;
      q.setColor(ink); q.setStrokeWidth(dp(2)); q.setStrokeCap(Paint.Cap.ROUND);
      q.setStyle(auto() ? Paint.Style.FILL : Paint.Style.STROKE); c.drawCircle(cx, h / 2, dp(5), q);
      for (int i = 0; i < 8; i++) {
        float sx = (float) Math.cos(i * Math.PI / 4), sy = (float) Math.sin(i * Math.PI / 4);
        c.drawLine(cx + sx * dp(8), h / 2 + sy * dp(8), cx + sx * dp(11), h / 2 + sy * dp(11), q);
      }
      q.setStyle(Paint.Style.FILL);
    }
    void focus(boolean on) {
      for (int i = 0; i < page.getChildCount(); i++) { View v = page.getChildAt(i); if (v != this && v != frame && v != bottom) v.animate().alpha(on ? 0 : 1).setDuration(150); }
      frame.animate().alpha(on ? 1 : 0).setDuration(150); bottom.animate().alpha(on ? 0 : 1).setDuration(150);
      page.getBackground().setAlpha(on ? 0 : 255); blur.animate().alpha(on ? 0 : 1).setDuration(150);
    }
    public boolean onTouchEvent(MotionEvent e) {
      getParent().requestDisallowInterceptTouchEvent(true);
      if (e.getAction() == 1 || e.getAction() == 3) focus(false);
      if (e.getAction() == 0) {

        if (!can()) return false;
        focus(true);
        onButton = e.getX() > getWidth() - dp(42);
        if (onButton) Settings.System.putInt(getContentResolver(), "screen_brightness_mode", auto() ? 0 : 1);
      }
      if (!onButton) Settings.System.putInt(getContentResolver(), "screen_brightness", (int) Math.max(1, Math.min(255, e.getX() * 255 / getWidth())));
      invalidate(); return true;
    }
  }

  public void onAccessibilityEvent(AccessibilityEvent e) {
    if (root == null || p > 0 || System.currentTimeMillis() - Notifs.lastPost < 7000 || !sp().getBoolean("replace2", false) || !"com.android.systemui".contentEquals(String.valueOf(e.getPackageName()))) return;
    String c = (e.getClassName() + " " + e.getText()).toLowerCase();
    if (c.contains("notificationshade") || c.contains("panel de notificaciones") || c.contains("ajustes rápidos")) {
      sendBroadcast(new Intent(Intent.ACTION_CLOSE_SYSTEM_DIALOGS)); root.postDelayed(this::show, 150);
    }
  }
  public void onInterrupt() {}
  public void onDestroy() { me = null; if (root != null && root.isAttachedToWindow()) { wm.removeView(root); wm.removeView(strip); } super.onDestroy(); }
}
