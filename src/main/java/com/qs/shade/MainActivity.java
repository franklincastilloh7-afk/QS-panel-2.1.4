package com.qs.shade;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.core.graphics.PathParser;
import java.util.function.IntConsumer;
public class MainActivity extends Activity {
  LinearLayout card, l; TextView status; String picking, screen = "";
  final java.util.Map<String, Integer> places = new java.util.HashMap<>(); int restoreY; boolean dark; int BG, CARD, ROW, INK, SUB, ACC, ON_ACC, SOFT, TITLE;
  static final String I_ACC = "M12 2a2 2 0 1 0 0 4 2 2 0 1 0 0-4zM3 7h18v2h-6v13h-2v-6h-2v6H9V9H3z";
  static final String I_SUN = "M12 7a5 5 0 1 0 0 10 5 5 0 1 0 0-10zM11 1h2v4h-2zM11 19h2v4h-2zM1 11h4v2H1zM19 11h4v2h-4z";
  static final String I_BELL = "M12 2c-4 0-6 3-6 7v6l-2 3h16l-2-3V9c0-4-2-7-6-7zm-2 17h4l-2 3z";
  static final String I_DND = "M12 2a10 10 0 1 0 0 20 10 10 0 1 0 0-20zM7 11h10v2H7z";
  static final String I_BATT = "M9 2h6v2h2v18H7V4h2z";
  static final String I_WIFI = "M1 9l2 2c5-5 13-5 18 0l2-2C17 3 7 3 1 9zm8 8l3 3 3-3c-2-2-4-2-6 0zm-4-4l2 2c3-3 7-3 10 0l2-2C15 9 9 9 5 13z";
  static final String I_PAL = "M12 3C7 3 3 7 3 12s4 9 9 9h2v-5h7v-4c0-5-4-9-9-9zM7 11h3v3H7zm4-5h3v3h-3zm5 3h3v3h-3z";
  static final String I_TUNE = "M3 6h11v2H3zM16 4h2v6h-2zM18 6h3v2h-3zM3 16h4v2H3zM9 14h2v6H9zM11 16h10v2H11z";
  static final String I_GRID = "M4 4h7v7H4zM13 4h7v7h-7zM4 13h7v7H4zM13 13h7v7h-7z";
  static final String I_STAR = "M10 3l2 6 6 2-6 2-2 6-2-6-6-2 6-2zM18 13l1 3 3 1-3 1-1 3-1-3-3-1 3-1z";
  static final String I_INFO = "M11 10h2v8h-2zM11 6h2v2h-2z";
  int dp(float v) { return (int) (v * getResources().getDisplayMetrics().density); }
  GradientDrawable bg(int c, float r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
  SharedPreferences sp() { return getSharedPreferences("qs", 0); }
  void apply() { if (ShadeService.me != null) ShadeService.me.rebuild(); }
  void put(String k, int v) { sp().edit().putInt(k, v).apply(); apply(); }

  protected void onCreate(Bundle b) {
    int t = sp().getInt("apptheme", 2);
    dark = t == 1 || (t == 2 && (getResources().getConfiguration().uiMode & 48) == 32);
    setTheme(dark ? android.R.style.Theme_DeviceDefault_NoActionBar : android.R.style.Theme_DeviceDefault_Light_NoActionBar);
    super.onCreate(b);
    BG = dark ? 0xFF0F1715 : 0xFFF4F9F7; CARD = dark ? 0xFF17221F : 0xFFE0EFEB; ROW = dark ? 0xFF1F2D29 : 0xFFF1F7F5;
    INK = dark ? 0xFFE3EFEC : 0xFF17201E; SUB = dark ? 0xFFA9BDB8 : 0xFF4A5754; ACC = dark ? 0xFF6DD3C4 : 0xFF1D5C55;
    ON_ACC = dark ? 0xFF06302B : 0xFFFFFFFF; SOFT = dark ? 0xFF2B423D : 0xFFC4E5DE; TITLE = dark ? 0xFF8FE0D3 : 0xFF0F4F4A;
    getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG);
    getWindow().getDecorView().setSystemUiVisibility(dark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
    restoreY = b == null ? 0 : b.getInt("y");
    show(b == null ? "" : b.getString("screen", ""));
  }
  protected void onSaveInstanceState(Bundle b) { super.onSaveInstanceState(b); b.putString("screen", screen); if (l != null) b.putInt("y", ((ScrollView) l.getParent()).getScrollY()); }
  public void onBackPressed() { if (screen.isEmpty()) finish(); else show(""); }

  TextView text(String s, float size, int color) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); return t; }
  View icon(String data, int color) {
    Path path = PathParser.createPathFromPathData(data);
    return new View(this) {
      protected void onDraw(Canvas c) {
        Paint q = new Paint(1); q.setColor(color); c.scale(getWidth() / 24f, getHeight() / 24f); c.drawPath(path, q);
      }
    };
  }
  LinearLayout.LayoutParams lp(int w, int h, int left, int top) {
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h); p.leftMargin = dp(left); p.topMargin = dp(top); return p;
  }

  void show(String name) {
    ScrollView old = l == null ? null : (ScrollView) l.getParent();
    if (old != null) places.put(screen, old.getScrollY());
    boolean changed = old != null && !name.equals(screen);
    // al volver o redibujar se recupera la posición; un menú nuevo empieza arriba
    int y = old == null ? restoreY : !changed || name.isEmpty() ? places.getOrDefault(name, 0) : 0;
    screen = name; status = null;
    l = new LinearLayout(this); l.setOrientation(1); l.setPadding(dp(16), dp(16), dp(16), dp(32));
    ScrollView sv = new Bounce(); sv.setBackgroundColor(BG); sv.addView(l); setContentView(sv); sv.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
      public boolean onPreDraw() { sv.getViewTreeObserver().removeOnPreDrawListener(this); sv.scrollTo(0, y); return true; }
    });
    if (changed) { l.setAlpha(0); l.setTranslationX(dp(name.isEmpty() ? -22 : 22)); l.animate().alpha(1).translationX(0).setDuration(220); }
    l.addView(text("QuickShade", 20, INK));
    if (!name.isEmpty()) {
      TextView h = text("←   " + name, 28, INK); h.setPadding(0, dp(20), 0, dp(14)); h.setOnClickListener(v -> show("")); l.addView(h);
    }
    String section = sp().getInt("style", 0) >= 1 && (name.equals("Apariencia") || name.equals("Tamaños") || name.equals("Animaciones")) ? "One " + name : name;
    switch (section) {
      case "One Apariencia":
        boolean apple = sp().getInt("style", 0) == 2;
        section("Apariencia de " + (apple ? "iOS" : "One UI"));
        card.addView(segment((base() + "_mode"), 0, v -> { put((base() + "_mode"), v); show(screen); }, "Claro", "Oscuro"), lp(-1, dp(44), 0, 10));
        boolean night = sp().getInt((base() + "_mode"), 0) == 1; String mode = night ? base() + "d" : base();
        tint("Color del fondo", mode + "_bg", night ? 0xFF0E1418 : 0xFF205068);
        if (apple) { tint("Fondo de controles activos", "i_on", -1); tint("Icono activo", "i_acc", 0xFF0A84FF); }
        else { tint("Fondo de los controles", mode + "_tog", night ? 0x2AFFFFFF : 0x40FFFFFF); tint("Icono activo", base() + "_acc", 0xFF1B6FB0); }
        button("↺ Restaurar colores", v -> {
          SharedPreferences.Editor ed = sp().edit().remove(mode + "_bg").remove(mode + "_tog").remove(base() + "_acc");
          if (apple) ed.remove("i_on"); ed.apply(); apply(); show(screen);
        });
        slider("Opacidad del panel (%)", (base() + "_alpha"), 55, 20, 100);
        if (apple) slider("Radio de sliders (dp)", "i_slr", 24, 6, 32); else slider("Radio del reproductor (dp)", (base() + "_radius"), 32, 8, 40);
        if (sp().getInt("style", 0) == 1) {
        section("Botones del panel plegado (máximo 6)");
        java.util.List<String> quick = new java.util.ArrayList<>(java.util.Arrays.asList(sp().getString((base() + "_quick"), "wifi,bt,sound,rotate,plane,torch").split(",")));
        for (String[] t : ShadeService.T) button((quick.contains(t[0]) ? "✓ " : "") + t[1], v -> {
          if (!quick.remove(t[0]) && quick.size() < 6) quick.add(t[0]);
          if (!quick.isEmpty()) sp().edit().putString((base() + "_quick"), android.text.TextUtils.join(",", quick)).apply();
          apply(); show(screen);
        });
        }
        break;
      case "One Tamaños":
        section("Tamaños de One UI");
        slider("Escala del desplegado (%)", (base() + "_scale"), 100, 80, 100); if (sp().getInt("style", 0) == 1) { slider("Ancho del brillo plegado (%)", (base() + "_len1"), 100, 60, 100);
        slider("Grosor del brillo plegado (dp)", (base() + "_thick1"), 46, 32, 64); }
        slider("Tamaño de los iconos (dp)", (base() + "_size"), 24, 18, 34);
        break;
      case "One Animaciones":
        section("Animación del desplegado");
        card.addView(segment((base() + "_anim"), 0, v -> { put((base() + "_anim"), v); show(screen); }, "Cascada", "Zoom", "Lateral"), lp(-1, dp(46), 0, 12));
        slider("Velocidad (%)", (base() + "_speed"), 100, 50, 200);
        break;
      case "": home(); break;
      case "Apariencia":
        section("Tema");
        LinearLayout line = new LinearLayout(this); line.setGravity(16);
        line.addView(segment("theme", 0, v -> { put("theme", v); show(screen); }, "☼ Claro", "Oscuro", "Personalizado"), new LinearLayout.LayoutParams(0, dp(48), 1));
        line.addView(restore(v -> {
          SharedPreferences.Editor ed = sp().edit();
          for (String k : new String[]{"bg", "sld", "acc", "ink", "tog"}) ed.remove("c" + sp().getInt("theme", 0) + "_" + k);
          ed.apply(); apply(); show(screen);
        }), lp(dp(48), dp(48), 8, 0));
        card.addView(line, lp(-1, -2, 0, 12));
        section("Colores de «" + new String[]{"Claro", "Oscuro", "Personalizado"}[sp().getInt("theme", 0)] + "»");
        color("Fondo del panel", "bg", 0); color("Fondo de los sliders", "sld", 1); color("Relleno / acento", "acc", 2); color("Iconos", "ink", 3); color("Fondo de toggle", "tog", 4);
        section("Forma y efectos");
        slider("Opacidad del panel (%)", "alpha", 96, 30, 100); slider("Radio de las esquinas (dp)", "radius", 28, 8, 40);
        LinearLayout br = row(null, "Desenfoque de fondo", "Android 11 o superior"); br.addView(toggle("blur", true));
        break;
      case "Tamaños":
        section("Tamaños");
        slider("Escala del panel (%)", "scale", 100, 80, 100); slider("Largo del slider (%)", "len", 100, 50, 100);
        slider("Grosor del slider (dp)", "thick", 40, 28, 64); slider("Tamaño de los iconos (dp)", "size", 24, 18, 34);
        break;
      case "Iconos": icons(); break;
      case "Animaciones":
        section("Animación de apertura");
        card.addView(segment("anim", 0, v -> { put("anim", v); show(screen); }, "Estándar", "Deslizar desde el borde", "De píldora a tamaño", "Experimental"), lp(-1, dp(62), 0, 12));
        slider("Velocidad (%)", "speed", 100, 50, 200);
        break;
      default:
        section("QuickShade"); card.addView(text("Versión 4.2\nPanel de ajustes rápidos", 14, INK), lp(-1, -2, 0, 8));
    }
  }

  // pulsación muy leve
  void press(View v) {
    v.setOnTouchListener((x, e) -> {
      boolean down = e.getAction() == 0 || e.getAction() == 2;
      x.animate().scaleX(down ? .975f : 1).scaleY(down ? .975f : 1).setDuration(down ? 70 : 160);
      return false;
    });
  }
  // rebote suave al llegar al principio o al final
  class Bounce extends ScrollView {
    float lastY, pull; boolean touching, held;
    Bounce() { super(MainActivity.this); setOverScrollMode(View.OVER_SCROLL_NEVER); }
    public void requestDisallowInterceptTouchEvent(boolean d) { held = d; super.requestDisallowInterceptTouchEvent(d); }
    void back() { pull = 0; getChildAt(0).animate().translationY(0).setDuration(320).setInterpolator(new android.view.animation.OvershootInterpolator(1.4f)); }
    public boolean dispatchTouchEvent(MotionEvent e) {
      int a = e.getAction();
      if (a == 0) { touching = true; held = false; lastY = e.getRawY(); }
      if (a == 2 && !held) {
        float dy = e.getRawY() - lastY; lastY = e.getRawY();
        if ((dy > 0 && !canScrollVertically(-1)) || (dy < 0 && !canScrollVertically(1))) {
          pull += dy; getChildAt(0).animate().cancel(); getChildAt(0).setTranslationY(pull * .22f);
        } else if (pull != 0) back();
      }
      if (a == 1 || a == 3) { touching = false; if (pull != 0) back(); }
      return super.dispatchTouchEvent(e);
    }
    protected void onScrollChanged(int x, int y, int ox, int oy) {
      super.onScrollChanged(x, y, ox, oy);
      int speed = y - oy;
      if (touching || Math.abs(speed) < dp(4) || (speed > 0 ? canScrollVertically(1) : canScrollVertically(-1))) return;
      getChildAt(0).animate().translationY(Math.max(-dp(28), Math.min(dp(28), -speed))).setDuration(90).setInterpolator(new android.view.animation.DecelerateInterpolator()).withEndAction(this::back);
    }
  }

  void button(String label, View.OnClickListener c) {
    TextView t = text(label, 15, INK); t.setPadding(dp(16), dp(12), dp(16), dp(12)); t.setBackground(bg(ROW, 12)); t.setOnClickListener(c); press(t); card.addView(t, lp(-1, -2, 0, 3));
  }
  String base() { return sp().getInt("style", 0) == 2 ? "i" : "o"; }
  void home() {
    section("Estado y permisos");
    status = text("", 15, INK); status.setPadding(dp(20), dp(10), dp(20), dp(10)); status.setBackground(bg(SOFT, 24));
    card.addView(status, lp(-2, -2, 0, 10)); onWindowFocusChanged(true);
    link(I_ACC, "Accesibilidad", "android.settings.ACCESSIBILITY_SETTINGS");
    link(I_SUN, "Brillo y giro", "android.settings.action.MANAGE_WRITE_SETTINGS");
    link(I_BELL, "Notificaciones", "android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS");
    link(I_DND, "No molestar", "android.settings.NOTIFICATION_POLICY_ACCESS_SETTINGS");
    link(I_BATT, "Batería sin restricciones", "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS");
    nav(I_WIFI, "Nombre del Wi-Fi (permiso)", v -> requestPermissions(new String[]{"android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION"}, 2));
    LinearLayout r = row(null, "Reemplazar panel del sistema", "(experimental: puede abrirse con las emergentes)");
    r.addView(toggle("replace2", false));
    TextView test = text("Probar panel", 15, TITLE); test.setGravity(17); test.setBackground(bg(SOFT, 28));
    test.setOnClickListener(v -> { if (ShadeService.me != null) ShadeService.me.show(); }); press(test); card.addView(test, lp(-1, dp(54), 0, 10));
    section("Personalización");
    row(I_GRID, "Estilo del panel", "One UI usa sus propios colores");
    card.addView(segment("style", 0, v -> { sp().edit().putInt("style", v).apply(); show(screen); l.postDelayed(this::apply, 250); }, "Pixel", "One UI", "iOS"), lp(-1, dp(44), 0, 6));
    LinearLayout th = row(I_SUN, "Tema de la app", null);
    th.setOrientation(1); th.setGravity(3);
    th.addView(segment("apptheme", 2, v -> { sp().edit().putInt("apptheme", v).apply(); recreate(); }, "Claro", "Oscuro", "Sistema"), lp(-1, dp(44), 0, 8));
    nav(I_PAL, "Apariencia", v -> show("Apariencia"));
    nav(I_TUNE, "Tamaños", v -> show("Tamaños"));
    nav(I_GRID, "Iconos", v -> show("Iconos"));
    if (sp().getInt("style", 0) != 2) nav(I_STAR, "Animaciones", v -> show("Animaciones"));
    section("Información");
    nav(I_INFO, "Acerca de", v -> show("Acerca de"));
  }

  void section(String title) {
    card = new LinearLayout(this); card.setOrientation(1); card.setPadding(dp(12), dp(14), dp(12), dp(14)); card.setBackground(bg(CARD, 28));
    TextView t = text(title, 20, TITLE); t.setPadding(dp(6), 0, 0, 0); card.addView(t);
    l.addView(card, lp(-1, -2, 0, 12));
  }
  LinearLayout row(String data, String title, String sub) {
    LinearLayout r = new LinearLayout(this); r.setGravity(16); r.setPadding(dp(14), dp(12), dp(14), dp(12)); r.setBackground(bg(ROW, 12));
    if (data != null) r.addView(icon(data, SUB), lp(dp(22), dp(22), 0, 0));
    LinearLayout words = new LinearLayout(this); words.setOrientation(1); words.addView(text(title, 15, INK));
    if (sub != null) words.addView(text(sub, 12, SUB));
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.leftMargin = data == null ? 0 : dp(14);
    if (title.equals("Tema de la app")) {
      LinearLayout head = new LinearLayout(this); head.setGravity(16); r.removeAllViews();
      head.addView(icon(data, SUB), dp(22), dp(22)); head.addView(words, p); r.addView(head, new LinearLayout.LayoutParams(-1, -2));
    } else r.addView(words, p);
    card.addView(r, lp(-1, -2, 0, 3)); return r;
  }
  void nav(String data, String title, View.OnClickListener c) {
    LinearLayout r = row(data, title, null); r.addView(text("›", 24, SUB)); r.setOnClickListener(c); press(r);
  }
  void link(String data, String title, String action) { nav(data, title, v -> startActivity(new Intent(action))); }
  Switch toggle(String key, boolean def) {
    Switch s = new Switch(this); s.setChecked(sp().getBoolean(key, def));
    int[][] states = {{android.R.attr.state_checked}, {}};
    s.setTrackTintList(new android.content.res.ColorStateList(states, new int[]{ACC, SUB}));
    s.setThumbTintList(new android.content.res.ColorStateList(states, new int[]{ON_ACC, ROW}));
    s.setOnCheckedChangeListener((v, on) -> { sp().edit().putBoolean(key, on).apply(); if (key.equals("tint") || key.equals("blur")) apply(); });
    return s;
  }
  LinearLayout segment(String key, int def, IntConsumer pick, String... names) {
    LinearLayout box = new LinearLayout(this); GradientDrawable border = bg(0, 40); border.setStroke(dp(1), SUB); box.setBackground(border);
    int sel = sp().getInt(key, def);
    for (int i = 0; i < names.length; i++) {
      int n = i; TextView t = text((i == sel ? "✓ " : "") + names[i], 13, i == sel ? ON_ACC : INK); t.setGravity(17);
      if (i == sel) {
        GradientDrawable g = bg(ACC, 0); float a = i == 0 ? dp(40) : 0, z = i == names.length - 1 ? dp(40) : 0;
        g.setCornerRadii(new float[]{a, a, z, z, z, z, a, a}); t.setBackground(g);
      }
      t.setOnClickListener(v -> pick.accept(n)); press(t); box.addView(t, new LinearLayout.LayoutParams(0, -1, 1));
    }
    return box;
  }
  TextView restore(View.OnClickListener c) {
    TextView t = text("↺", 22, INK); t.setGravity(17); GradientDrawable g = bg(0, 40); g.setStroke(dp(1), SUB); t.setBackground(g); t.setOnClickListener(c); press(t); return t;
  }

  // slider nuevo: pista activa redondeada, tirador vertical y pista inactiva suave
  class Slider extends View {
    final int max; int value; IntConsumer live, done;
    Slider(int max, int value) { super(MainActivity.this); this.max = max; this.value = value; }
    protected void onDraw(Canvas c) {
      Paint q = new Paint(1); float h = getHeight() / 2f, pad = dp(6), x = pad + (getWidth() - 2 * pad) * value / max, t = dp(8), gap = dp(8);
      q.setColor(SOFT); if (x + gap < getWidth()) c.drawRoundRect(x + gap, h - t, getWidth(), h + t, t, t, q);
      q.setColor(ACC); if (x - gap > 0) c.drawRoundRect(0, h - t, x - gap, h + t, t, t, q);
      c.drawRoundRect(x - dp(3), h - dp(18), x + dp(3), h + dp(18), dp(3), dp(3), q);
    }
    public boolean onTouchEvent(MotionEvent e) {
      getParent().requestDisallowInterceptTouchEvent(true);
      float pad = dp(6);
      if (e.getAction() != 3) {
        value = Math.round(Math.max(0, Math.min(1, (e.getX() - pad) / (getWidth() - 2 * pad))) * max);
        invalidate(); if (live != null) live.accept(value);
      }
      if (e.getAction() == 1 && done != null) done.accept(value);
      return true;
    }
  }
  void slider(String title, String key, int def, int min, int max) {
    int now = Math.max(min, Math.min(max, sp().getInt(key, def)));
    TextView t = text(title + ": " + now, 15, INK); card.addView(t, lp(-1, -2, 6, 14));
    Slider s = new Slider(max - min, now - min);
    s.live = v -> t.setText(title + ": " + (v + min));
    s.done = v -> put(key, v + min);
    card.addView(s, lp(-1, dp(40), 0, 2));
  }

  void color(String title, String suffix, int index) {
    int m = sp().getInt("theme", 0); String key = "c" + m + "_" + suffix;
    int now = sp().getInt(key, ShadeService.palette(m)[index]);
    LinearLayout r = new LinearLayout(this); r.setGravity(16); r.setPadding(dp(6), dp(10), dp(6), dp(4));
    LinearLayout words = new LinearLayout(this); words.setOrientation(1); words.addView(text(title, 17, INK)); words.addView(text("Toca para elegir un color", 13, SUB));
    r.addView(words, new LinearLayout.LayoutParams(0, -2, 1));
    View dot = new View(this); GradientDrawable g = bg(now, 20); g.setStroke(dp(1), SUB); dot.setBackground(g); r.addView(dot, dp(36), dp(36));
    r.setOnClickListener(v -> pick(key, now)); press(r); card.addView(r);
  }
  void pick(String key, int start) {
    float[] hsv = new float[3]; Color.colorToHSV(start, hsv);
    LinearLayout box = new LinearLayout(this); box.setOrientation(1); box.setPadding(dp(20), dp(8), dp(20), 0);
    View sample = new View(this); box.addView(sample, new LinearLayout.LayoutParams(-1, dp(56))); sample.setBackground(bg(start, 14));
    EditText hex = new EditText(this); hex.setSingleLine(); hex.setText(String.format("#%08X", start));
    String[] names = {"Matiz", "Saturación", "Brillo", "Opacidad"};
    int[] max = {360, 100, 100, 255}, val = {Math.round(hsv[0]), Math.round(hsv[1] * 100), Math.round(hsv[2] * 100), Color.alpha(start)};
    Slider[] bars = new Slider[4];
    for (int i = 0; i < 4; i++) {
      box.addView(text(names[i], 14, INK)); bars[i] = new Slider(max[i], val[i]); box.addView(bars[i], new LinearLayout.LayoutParams(-1, dp(40)));
      bars[i].live = v -> {
        int c = Color.HSVToColor(bars[3].value, new float[]{bars[0].value, bars[1].value / 100f, bars[2].value / 100f});
        hex.setText(String.format("#%08X", c)); sample.setBackground(bg(c, 14));
      };
    }
    box.addView(hex);
    ScrollView sv = new ScrollView(this); sv.addView(box);
    new AlertDialog.Builder(this).setTitle("Elegir color").setView(sv).setNegativeButton("Cancelar", null).setPositiveButton("Aceptar", (d, w) -> {
      try { put(key, Color.parseColor(hex.getText().toString().trim())); show(screen); }
      catch (Exception e) { Toast.makeText(this, "Código de color no válido", 0).show(); }
    }).show();
  }

  void tint(String title, String key, int def) {
    LinearLayout r = new LinearLayout(this); r.setGravity(16); r.setPadding(dp(6), dp(12), dp(6), dp(6));
    r.addView(text(title, 16, INK), new LinearLayout.LayoutParams(0, -2, 1));
    View dot = new View(this); GradientDrawable g = bg(sp().getInt(key, def), 16); g.setStroke(dp(1), SUB); dot.setBackground(g); r.addView(dot, dp(30), dp(30));
    r.setOnClickListener(v -> pick(key, sp().getInt(key, def))); press(r); card.addView(r);
  }
  String pre() { return sp().getInt("style", 0) >= 1 ? "ic" + sp().getInt("style", 0) + "_" : "ic_"; }
  void icons() {
    TextView hint = text("Toca para cambiar, ↺ para restablecer", 16, ACC); hint.setPadding(dp(16), 0, 0, dp(12)); l.addView(hint);
    card = l;
    LinearLayout t = row(null, "Teñir iconos personalizados", null); t.addView(toggle("tint", true)); t.setBackground(bg(ROW, 28));
    for (String[] s : ShadeService.T) picker(s);
    for (String[] s : ShadeService.UI) picker(s);
  }
  void picker(String[] s) {
    LinearLayout r = row(null, "", null); r.removeAllViews();
    FrameLayout circle = new FrameLayout(this); circle.setBackground(bg(ACC, 24));
    java.io.File file = getFileStreamPath(pre() + s[0]);
    View picture;
    if (file.exists()) { ImageView im = new ImageView(this); im.setImageBitmap(BitmapFactory.decodeFile(file.getPath())); picture = im; }
    else picture = icon(s[2], ON_ACC);
    circle.addView(picture, new FrameLayout.LayoutParams(dp(22), dp(22), 17)); r.addView(circle, dp(40), dp(40));
    TextView name = text(s[1], 16, INK); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.leftMargin = dp(16); r.addView(name, p);
    TextView undo = restore(v -> { deleteFile(pre() + s[0]); apply(); show(screen); }); undo.setAlpha(file.exists() ? 1 : .4f);
    r.addView(undo, dp(40), dp(40)); press(r);
    r.setOnClickListener(v -> {
      picking = s[0];
      try { startActivityForResult(new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI), 1); }
      catch (Exception e) { Toast.makeText(this, "No encontré una galería", 1).show(); }
    });
  }
  Bitmap decode(android.net.Uri u, BitmapFactory.Options o) throws java.io.IOException {
    try (java.io.InputStream in = getContentResolver().openInputStream(u)) { return BitmapFactory.decodeStream(in, null, o); }
  }
  protected void onActivityResult(int req, int res, Intent data) {
    if (res != RESULT_OK || data == null) return;
    try {
      BitmapFactory.Options o = new BitmapFactory.Options(); o.inJustDecodeBounds = true; decode(data.getData(), o);
      o.inSampleSize = Math.max(1, Math.max(o.outWidth, o.outHeight) / 192); o.inJustDecodeBounds = false;
      try (java.io.OutputStream out = openFileOutput(pre() + picking, 0)) { decode(data.getData(), o).compress(Bitmap.CompressFormat.PNG, 100, out); }
    } catch (Exception e) { Toast.makeText(this, "No pude leer la imagen", 1).show(); }
    apply(); show(screen);
  }
  public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (status != null) status.setText("●  Servicio: " + (ShadeService.me != null ? "ACTIVO" : "INACTIVO")); }
}
