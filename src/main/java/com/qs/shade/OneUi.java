package com.qs.shade;
import android.app.Notification;
import android.graphics.*;
import android.content.ComponentName;
import android.media.session.MediaSessionManager;
import android.os.SystemClock;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;
import android.view.*;
import android.widget.*;
import java.util.ArrayList;
import java.util.List;
// Estilo One UI: panel sencillo, panel desplegado y reproductor
class OneUi {
  final ShadeService s; final FrameLayout quick, full; final float wide, fit;
  final List<TextView> clocks = new ArrayList<>(); final List<View> sliders = new ArrayList<>(), heads = new ArrayList<>(); FrameLayout grid; ScrollView scroll; boolean editing, ios, notes, corner; FrameLayout big; int count; Wave seek; TextView time; final Runnable tick = this::progress;
  TextView title, artist; ImageView art; FrameLayout play; View playIcon; MediaController player;

  static final String BASE = "wifi:1:1,bt:1:1,media:2:3,loc:2:1,cast:2:1,plane:1:1,torch:1:1,vol:1:2,bri:1:2,record:1:1,dnd:1:1,spot:2:1,sound:1:1,dark:1:1,data:2:1,batt:2:1";
  static final String IOS = "wifi:1:1,data:1:1,spot:1:1,bt:1:1,media:4:1,plane:1:1,cast:1:1,bri:1:2,vol:1:2,rotate:1:1,sound:1:1,dnd:2:1,shot:2:1,batt:1:1,record:1:1,torch:1:1,dark:1:1,alarm:1:1,song:1:1,assist:1:1,lock:1:1";
  int n(String key, int def) { return s.sp().getInt(s.b() + "_" + key, def); }
  OneUi(ShadeService s) {
    this.s = s; ios = s.sp().getInt("style", 0) == 2; wide = s.W / s.d; fit = n("scale", 100) / 100f;
    quick = new FrameLayout(s); full = new FrameLayout(s);
    s.page.addView(quick, -1, -1); s.page.addView(full, -1, -1); s.pages = 1;
    s.toast = s.text("", 12); s.toast.setVisibility(View.GONE); s.page.addView(s.toast);
    status(); header(quick, false); header(full, true);
    float half = (wide - 44) / 2, right = 28 + half, slot = half / 2;
    // panel sencillo
    String[] row = s.sp().getString((s.b() + "_quick"), "wifi,bt,sound,rotate,plane,torch").split(",");
    float each = (wide - 32) / row.length, size = Math.min(48, each - 6);
    for (int i = 0; i < row.length; i++) tile(quick, row[i], 1, 16 + i * each + (each - size) / 2, 90, size, size);
    count = s.tiles.size();
    float len = (wide - 24) * n("len1", 100) / 100f;
    pill(quick, false, false, (wide - len) / 2, 154, len, n("thick1", 46));

    scroll = new ScrollView(s); grid = new FrameLayout(s); scroll.addView(grid); scroll.setVerticalScrollBarEnabled(false);
    place(full, scroll, 0, 104, wide, s.H / s.d - 108);
    full.setPivotX(s.W / 2f); full.setPivotY(0);
    layout();
    scroll.setFillViewport(true); scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
    scroll.setOutlineProvider(new ViewOutlineProvider() { public void getOutline(View v, Outline o) { o.setRoundRect(s.dp(12), 0, v.getWidth() - s.dp(12), v.getHeight(), s.dp(33)); } });
    scroll.setClipToOutline(true);
    grid.setOnLongClickListener(v -> { if (!editing) edit(true); return true; });
    if (ios) quick.removeAllViews();
    s.noteBox.setBackground(null);
    place(s.page, s.noteBox, 0, 0, wide, s.H / s.d - 230);
    font(s.page);
  }
  // fuente propia del panel, si existe assets/oneui.ttf u oneui.otf
  void font(View v) {}
  void oldFont(View v) {
    Typeface f = null;
    for (String name : new String[]{"oneui.ttf", "oneui.otf"}) try { f = Typeface.createFromAsset(s.getAssets(), name); break; } catch (Exception ignored) {}
    if (f != null) apply(v, f);
  }
  void apply(View v, Typeface f) {
    if (v instanceof TextView) ((TextView) v).setTypeface(f);
    if (v instanceof ViewGroup) for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) apply(((ViewGroup) v).getChildAt(i), f);
  }
  List<String> items() { return new ArrayList<>(java.util.Arrays.asList(s.sp().getString((ios ? "i_grid" : "o_layout"), ios ? IOS : BASE).split(","))); }
  void save(List<String> list) { s.sp().edit().putString((ios ? "i_grid" : "o_layout"), android.text.TextUtils.join(",", list)).apply(); layout(); font(grid); s.refresh(); }
  void layout() {
    grid.removeAllViews(); while (s.tiles.size() > count) s.tiles.remove(count);
    float col = (wide - 24) / 4f; boolean[][] used = new boolean[200][4]; int bottom = 0;
    List<String> list = items();
    for (int i = 0; i < list.size(); i++) {
      String[] it = list.get(i).split(":"); if (it.length < 3) continue;
      String id = it[0]; int w = Integer.parseInt(it[1]), h = Integer.parseInt(it[2]), r = 0, c = 0;
      while (!free(used, r, c, w, h)) if (++c == 4) { c = 0; r++; }
      for (int y = r; y < r + h; y++) for (int x = c; x < c + w; x++) used[y][x] = true;
      bottom = Math.max(bottom, r + h);
      float x = 12 + c * col + 4, y = r * 76 + 8, bw = w * col - 8, bh = h * 76 - 12;
      if (id.equals("media")) media(x, y, bw, bh);
      else if (id.equals("vol") || id.equals("bri")) pill(grid, bh > bw, id.equals("vol"), x, y, bw, bh);
      else if (s.spec(id) != null) { if (w == 1 && h == 1) tile(grid, id, 1, x + (bw - 64) / 2, y, 64, 64); else tile(grid, id, w > 1 ? 2 : 1, x, y, bw, bh); }
      if (editing) handles(list, i, id, w, h, x, y, bw, bh, col);
    }
    if (editing) {
      float y = bottom * 76 + 16;
      button(grid, "✓ Listo", null, 16, y, 120, 44);
      button(grid, "Restablecer", "reset", 148, y, 130, 44);
      List<String> off = new ArrayList<>();
      for (String[] t : ShadeService.T) off.add(t[0]);
      off.add("media"); off.add("vol"); off.add("bri");
      for (String item : list) off.remove(item.split(":")[0]);
      for (int i = 0; i < off.size(); i++) {
        String id = off.get(i); String[] spec = s.spec(id);
        String name = spec != null ? spec[1] : id.equals("media") ? "Reproductor" : id.equals("vol") ? "Volumen" : "Brillo";
        TextView t = s.text("+ " + name, 12); t.setGravity(17); t.setBackground(s.bg(0x40FFFFFF, 20));
        t.setOnClickListener(v -> { List<String> l = items(); l.add(id + (id.equals("media") ? ":2:2" : id.equals("vol") || id.equals("bri") ? ":1:2" : ":1:1")); save(l); });
        place(grid, t, 16 + (i % 2) * (wide - 24) / 2, y + 56 + (i / 2) * 48, (wide - 40) / 2, 40);
      }
    }
  }
  boolean free(boolean[][] used, int r, int c, int w, int h) {
    if (c + w > 4) return false;
    for (int y = r; y < r + h; y++) for (int x = c; x < c + w; x++) if (used[y][x]) return false;
    return true;
  }
  // modo edición: mantener para mover, − para quitar y tirador para cambiar ancho y alto
  void handles(List<String> list, int index, String id, int w, int h, float x, float y, float bw, float bh, float col) {
    View cover = new View(s); android.graphics.drawable.GradientDrawable edge = s.bg(0, 28); edge.setStroke(s.dp(1.5f), 0xCCFFFFFF); cover.setBackground(edge);
    cover.setOnLongClickListener(v -> v.startDragAndDrop(null, new View.DragShadowBuilder(v), index, 0));
    cover.setOnDragListener((v, e) -> {
      if (e.getAction() == DragEvent.ACTION_DRAG_ENTERED) v.animate().scaleX(.85f).scaleY(.85f);
      if (e.getAction() == DragEvent.ACTION_DRAG_EXITED) v.animate().scaleX(1).scaleY(1);
      if (e.getAction() == DragEvent.ACTION_DROP) { String moved = list.remove((int) (Integer) e.getLocalState()); list.add(index, moved); v.post(() -> save(list)); }
      return true;
    });
    place(grid, cover, x, y, bw, bh);
    TextView minus = s.text("−", 16); minus.setTextColor(0xFFD32F2F); minus.setGravity(17); minus.setIncludeFontPadding(false); minus.setBackground(s.bg(-1, 12));
    minus.setOnClickListener(v -> { list.remove(index); save(list); });
    place(grid, minus, x - 4, y - 6, 24, 24);
    TextView grip = s.text("◢", 14); grip.setGravity(17);
    final float[] from = new float[2];
    grip.setOnTouchListener((v, e) -> {
      v.getParent().requestDisallowInterceptTouchEvent(true);
      if (e.getAction() == 0) { from[0] = e.getRawX(); from[1] = e.getRawY(); }
      if (e.getAction() == 2) { cover.setPivotX(0); cover.setPivotY(0); cover.setScaleX(Math.max(.5f, 1 + (e.getRawX() - from[0]) / cover.getWidth())); cover.setScaleY(Math.max(.5f, 1 + (e.getRawY() - from[1]) / cover.getHeight())); }
      if (e.getAction() == 1) {
        boolean big = id.equals("media"), bar = id.equals("vol") || id.equals("bri");
        int nw = Math.max(big ? 2 : 1, Math.min(big ? 4 : bar ? 4 : 2, w + Math.round((e.getRawX() - from[0]) / s.d / col)));
        int nh = Math.max(big ? 2 : 1, Math.min(big || bar ? 4 : 2, h + Math.round((e.getRawY() - from[1]) / s.d / 76)));
        list.set(index, id + ":" + nw + ":" + nh); v.post(() -> save(list));
      }
      return true;
    });
    place(grid, grip, x + bw - 22, y + bh - 22, 28, 28);
  }
  void edit(boolean on) {
    editing = on; s.editor = on ? scroll : null; s.noteBox.setVisibility(on ? View.INVISIBLE : View.VISIBLE);
    layout(); font(grid); s.refresh();
  }
  void place(FrameLayout to, View v, float x, float y, float w, float h) {
    FrameLayout.LayoutParams l = new FrameLayout.LayoutParams(s.dp(w), h < 0 ? -2 : s.dp(h));
    l.leftMargin = s.dp(x); l.topMargin = s.dp(y); to.addView(v, l);
  }
  void tile(FrameLayout to, String id, int span, float x, float y, float w, float h) {
    s.forced = span; ShadeService.Tile t = s.new Tile(s.spec(id)); s.forced = 0;
    t.row = 10 * s.tiles.size(); s.tiles.add(t); place(to, t, x, y, w, h);
  }
  void button(FrameLayout to, String label, String action, float x, float y, float w, float h) {
    TextView t = s.text(label, 13); t.setGravity(17); t.setBackground(s.bg(0x40FFFFFF, 24)); t.setOnClickListener(v -> {
      if (action == null) v.post(() -> edit(false));
      else if (action.equals("reset")) { s.sp().edit().remove((ios ? "i_grid" : "o_layout")).apply(); v.post(() -> { layout(); font(grid); s.refresh(); }); }
      else s.open(action);
    });
    place(to, t, x, y, w, h);
  }
  void header(FrameLayout to, boolean expanded) {
    if (ios) {
      if (!expanded) return;
      glassButton(to, null, 16, v -> edit(!editing));
      glassButton(to, ShadeService.UI[1], wide - 104, v -> s.openApp());
      glassButton(to, ShadeService.UI[2], wide - 56, v -> { s.go(0); s.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_POWER_DIALOG); });
      return;
    }
    float y = 44;
    TextView c = s.text("", 20); c.setSingleLine(); clocks.add(c); place(to, c, 20, y + 4, wide - 156, -1);
    float x = wide - 46;
    icon(to, 1, x, y, v -> s.openApp());
    if (expanded) {
      icon(to, 2, x - 40, y, v -> { s.go(0); s.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_POWER_DIALOG); });
      icon(to, 0, x - 80, y, v -> edit(!editing));
    }
  }
  // operador a la izquierda; datos, cobertura y batería a la derecha
  void glassButton(FrameLayout to, String[] icon, float x, View.OnClickListener c) {
    FrameLayout f = new FrameLayout(s); f.setBackground(s.bg(0x38FFFFFF, 20)); f.setOnClickListener(c);
    if (icon == null) { TextView t = s.text("+", 22); t.setGravity(17); t.setIncludeFontPadding(false); f.addView(t, -1, -1); }
    else f.addView(s.iconView(icon, -1), new FrameLayout.LayoutParams(s.dp(20), s.dp(20), 17));
    place(to, f, x, 12, 40, 40);
  }
  void status() {
    View v = new View(s) {
      final Paint q = new Paint(1);
      protected void onDraw(Canvas c) {
        android.telephony.TelephonyManager tm = (android.telephony.TelephonyManager) s.getSystemService(ShadeService.TELEPHONY_SERVICE);
        float W = getWidth(), d = s.d; q.setColor(-1); q.setTextSize(13 * d); q.setTextAlign(Paint.Align.LEFT);
        if (ios) {
          int bars = 0; try { if (android.os.Build.VERSION.SDK_INT >= 28) bars = tm.getSignalStrength().getLevel(); } catch (Exception ignored) {}
          for (int i = 0; i < 4; i++) { q.setAlpha(i < bars ? 255 : 80); c.drawRoundRect((20 + i * 5) * d, (14 - i * 3) * d, (23 + i * 5) * d, 18 * d, d, d, q); }
          q.setAlpha(255); String net = tm.getNetworkOperatorName() + (Settings.Global.getInt(s.getContentResolver(), "mobile_data", 0) == 1 ? "  ↑↓" : "");
          c.drawText(net, 46 * d, 18 * d, q);
          if (((android.net.wifi.WifiManager) s.getApplicationContext().getSystemService(ShadeService.WIFI_SERVICE)).isWifiEnabled()) {
            float wx = 56 * d + q.measureText(net);
            q.setStyle(Paint.Style.STROKE); q.setStrokeWidth(2 * d); q.setStrokeCap(Paint.Cap.ROUND);
            c.drawArc(wx - 9 * d, 7 * d, wx + 9 * d, 25 * d, 228, 84, false, q); c.drawArc(wx - 5 * d, 11 * d, wx + 5 * d, 21 * d, 228, 84, false, q);
            q.setStyle(Paint.Style.FILL); c.drawCircle(wx, 16.5f * d, 1.6f * d, q);
          }
          int pct = ((android.os.BatteryManager) s.getSystemService(ShadeService.BATTERY_SERVICE)).getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY);
          q.setAlpha(90); c.drawRoundRect(W - 50 * d, 5 * d, W - 22 * d, 19 * d, 4 * d, 4 * d, q);
          q.setAlpha(255); c.drawRoundRect(W - 50 * d, 5 * d, W - (50 - 28 * pct / 100f) * d, 19 * d, 4 * d, 4 * d, q); c.drawRoundRect(W - 21 * d, 9 * d, W - 19 * d, 15 * d, d, d, q);
          q.setTextAlign(Paint.Align.RIGHT); c.drawText(pct + "%", W - 55 * d, 17 * d, q); return;
        }
        c.drawText(tm.getNetworkOperatorName(), 20 * d, 17 * d, q);
        int level = 0;
        try { if (android.os.Build.VERSION.SDK_INT >= 28) level = tm.getSignalStrength().getLevel(); } catch (Exception ignored) {}
        for (int i = 0; i < 4; i++) { q.setAlpha(i < level ? 255 : 90); c.drawRoundRect(W - (84 - i * 5) * d, (15 - i * 3) * d, W - (81 - i * 5) * d, 18 * d, 2 * d, 2 * d, q); }
        q.setAlpha(255);
        if (Settings.Global.getInt(s.getContentResolver(), "mobile_data", 0) == 1) c.drawText("↑↓", W - 104 * d, 17 * d, q);
        c.drawRoundRect(W - 56 * d, 5 * d, W - 20 * d, 20 * d, 8 * d, 8 * d, q);
        q.setColor(0xFF12303A); q.setTextSize(11 * d); q.setFakeBoldText(true); q.setTextAlign(Paint.Align.CENTER);
        android.os.BatteryManager bm = (android.os.BatteryManager) s.getSystemService(ShadeService.BATTERY_SERVICE);
        c.drawText("" + bm.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY), W - 38 * d, 16.5f * d, q); q.setFakeBoldText(false);
      }
    };
    heads.add(v); place(s.page, v, 0, ios ? 64 : 10, wide, 24);
  }
  void icon(FrameLayout to, int which, float x, float y, View.OnClickListener c) {
    FrameLayout f = new FrameLayout(s); f.setOnClickListener(c);
    f.addView(s.iconView(ShadeService.UI[which], -1), new FrameLayout.LayoutParams(s.dp(22), s.dp(22), 17)); place(to, f, x, y, 36, 36);
  }
  void pill(FrameLayout to, boolean vertical, boolean volume, float x, float y, float w, float h) {
    View v = new View(s) {
      final Paint q = new Paint(1); float held = -1;
      protected void onDraw(Canvas c) {
        float W = getWidth(), H = getHeight(), r = ios ? s.dp(n("slr", 24)) : Math.min(W, H) / 2, f = held >= 0 ? held : level(volume);
        Path clip = new Path(); clip.addRoundRect(0, 0, W, H, r, r, Path.Direction.CW); c.clipPath(clip);
        c.drawColor(0x40FFFFFF); q.setColor(0xF2FFFFFF);
        if (f > 0) { if (vertical) c.drawRoundRect(0, H * (1 - f), W, Math.max(H, H * (1 - f) + 2 * r), r, r, q); else c.drawRoundRect(Math.min(0, W * f - 2 * r), 0, W * f, H, r, r, q); }
        float size = s.dp(18), ix = vertical ? W / 2 - size / 2 : s.dp(14), iy = vertical ? H - size - s.dp(14) : H / 2 - size / 2;
        if (ios) { Paint rim = new Paint(1); rim.setStyle(Paint.Style.STROKE); rim.setStrokeWidth(s.dp(1.5f)); rim.setColor(0x80FFFFFF); c.drawRoundRect(1, 1, W - 1, H - 1, r, r, rim); }
        c.save(); c.translate(ix, iy); c.scale(size / 24, size / 24);
        Paint line = new Paint(1); line.setColor(!ios ? 0xFF37505C : volume ? 0xFF0A84FF : 0xFFFFB800); line.setStyle(Paint.Style.STROKE); line.setStrokeWidth(2.2f); line.setStrokeCap(Paint.Cap.ROUND); line.setStrokeJoin(Paint.Join.ROUND);
        c.drawPath(androidx.core.graphics.PathParser.createPathFromPathData(volume ? "M3 9v6h4l5 5V4L7 9zM16 9c1.500 1.500 1.500 4.500 0 6M19 6c3 3 3 9 0 12"
            : "M12 8a4 4 0 1 0 0 8 4 4 0 1 0 0-8zM12 2v2M12 20v2M2 12h2M20 12h2M5 5l1.500 1.500M17.500 17.500L19 19M5 19l1.500-1.500M17.500 6.500L19 5"), line);
        c.restore();
      }
      public boolean onTouchEvent(MotionEvent e) {
        getParent().requestDisallowInterceptTouchEvent(true);
        float f = Math.max(0, Math.min(1, vertical ? 1 - e.getY() / getHeight() : e.getX() / getWidth()));
        held = e.getAction() == 1 || e.getAction() == 3 ? -1 : f;
        if (volume) {
          setVolume(f);
        } else {
          if (e.getAction() == 0 && !s.can()) return false;
          if (Settings.System.canWrite(s)) Settings.System.putInt(s.getContentResolver(), "screen_brightness", Math.max(1, Math.round(f * 255)));
        }
        for (View o : sliders) o.invalidate();
        return true;
      }
    };
    sliders.add(v); place(to, v, x, y, w, h);
  }
  void setVolume(float f) {
    try {
      MediaController.PlaybackInfo info = player == null ? null : player.getPlaybackInfo();
      if (info != null && info.getPlaybackType() == MediaController.PlaybackInfo.PLAYBACK_TYPE_REMOTE) player.setVolumeTo(Math.round(f * info.getMaxVolume()), 0);
      else {
        AudioManager am = (AudioManager) s.getSystemService(ShadeService.AUDIO_SERVICE);
        am.setStreamVolume(AudioManager.STREAM_MUSIC, Math.round(f * am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)), 0);
      }
    } catch (Exception ignored) {}
  }
  float level(boolean volume) {
    if (!volume) return Settings.System.getInt(s.getContentResolver(), "screen_brightness", 128) / 255f;
    AudioManager am = (AudioManager) s.getSystemService(ShadeService.AUDIO_SERVICE);
    return am.getStreamVolume(AudioManager.STREAM_MUSIC) / (float) am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
  }
  void media(float x, float y, float w, float h) {
    FrameLayout card = new FrameLayout(s); card.setBackground(s.bg(0x40FFFFFF, n("radius", 32))); card.setClipToOutline(true);
    art = new ImageView(s); art.setScaleType(ImageView.ScaleType.CENTER_CROP); art.setColorFilter(0x80000000, PorterDuff.Mode.SRC_ATOP); card.addView(art, -1, -1);
    title = s.text("", 14); artist = s.text("", 11); time = s.text("", 10);
    for (TextView t : new TextView[]{title, artist, time}) { t.setSingleLine(); t.setEllipsize(android.text.TextUtils.TruncateAt.END); }
    place(card, title, 14, 14, w - 28, -1); place(card, artist, 14, 36, w - 28, -1);
    seek = new Wave(s, -1);
    place(card, seek, 0, h - 94, w, 24); if (h < 180) { seek.setScaleY(0); time.setScaleY(0); } place(card, time, 16, h - 70, w - 32, -1);
    float step = Math.min(56, (w - 16) / 3);
    for (int i = 0; i < 3; i++) {
      int which = i; FrameLayout b = new FrameLayout(s); View glyph = glyph(i == 0 ? "M7 6v12M18 6l-8 6 8 6z" : i == 1 ? "M8 5l11 7-11 7z" : "M17 6v12M6 6l8 6-8 6z");
      if (i == 1) { play = b; playIcon = glyph; }
      b.addView(glyph, new FrameLayout.LayoutParams(s.dp(24), s.dp(24), 17));
      b.setOnClickListener(v -> {
        if (player == null) return;
        if (which == 0) player.getTransportControls().skipToPrevious();
        else if (which == 2) player.getTransportControls().skipToNext();
        else if (playing()) player.getTransportControls().pause(); else player.getTransportControls().play();
        v.animate().scaleX(.8f).scaleY(.8f).setDuration(80).withEndAction(() -> v.animate().scaleX(1).scaleY(1));
        v.postDelayed(this::refresh, 350);
      });
      place(card, b, w / 2 + (i - 1.5f) * step, h - 48, step, 40);
    }
    card.setOnClickListener(v -> { if (ios) { expand(); return; } if (player != null && player.getSessionActivity() != null) try { s.go(0); player.getSessionActivity().send(); } catch (Exception ignored) {} });
    place(grid, card, x, y, w, h);
  }
  void expand() {
    if (player == null) return;
    big = new FrameLayout(s); big.setBackgroundColor(0xB0000000); full.addView(big, -1, -1);
    FrameLayout panel = new FrameLayout(s); panel.setBackground(s.bg(0x40FFFFFF, 40)); ((android.graphics.drawable.GradientDrawable) panel.getBackground()).setStroke(s.dp(1), 0x66FFFFFF);
    float w = wide - 48; ImageView cover = new ImageView(s); cover.setImageDrawable(art.getDrawable()); cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
    cover.setBackground(s.bg(0x30FFFFFF, 24)); cover.setClipToOutline(true); place(panel, cover, 24, 24, w - 48, w - 48);
    TextView name = s.text(title.getText() + "\n" + artist.getText(), 15); name.setMaxLines(2); place(panel, name, 24, w - 12, w - 48, -1);
    Wave bar = new Wave(s, -1); bar.live = player; place(panel, bar, 18, w + 40, w - 36, 30);
    String[] paths = {"M7 6v12M18 6l-8 6 8 6z", "M7 5h3v14H7zM14 5h3v14h-3z", "M17 6v12M6 6l8 6-8 6z"};
    for (int i = 0; i < 3; i++) {
      int which = i; FrameLayout b = new FrameLayout(s); b.addView(glyph(paths[i]), new FrameLayout.LayoutParams(s.dp(30), s.dp(30), 17));
      b.setOnClickListener(v -> { if (which == 0) player.getTransportControls().skipToPrevious(); else if (which == 2) player.getTransportControls().skipToNext(); else if (playing()) player.getTransportControls().pause(); else player.getTransportControls().play(); bar.postInvalidateDelayed(300); });
      place(panel, b, w / 2 - 108 + i * 72, w + 78, 72, 48);
    }
    pill(panel, false, true, 24, w + 136, w - 48, 36);
    place(big, panel, 24, 60, w, w + 196);
    big.setOnClickListener(v -> {
      FrameLayout closing = big; panel.animate().scaleX(.45f).scaleY(.45f).setDuration(260).setInterpolator(new android.view.animation.AccelerateInterpolator());
      closing.animate().alpha(0).setDuration(260).withEndAction(() -> full.removeView(closing));
    });
    panel.setOnClickListener(v -> {});
    big.setAlpha(0); big.animate().alpha(1).setDuration(220);
    panel.setScaleX(.45f); panel.setScaleY(.45f); panel.setPivotX(s.dp(w)); panel.setPivotY(0);
    panel.animate().scaleX(1).scaleY(1).setDuration(380).setInterpolator(new android.view.animation.OvershootInterpolator(1.2f));
    font(big);
  }
  void notesMode(boolean on) { notes = on; if (on) s.refresh(); }
  View glyph(String data) {
    Path path = androidx.core.graphics.PathParser.createPathFromPathData(data);
    return new View(s) {
      protected void onDraw(Canvas c) {
        Paint q = new Paint(1); q.setColor(-1); q.setStyle(Paint.Style.FILL_AND_STROKE); q.setStrokeWidth(2); q.setStrokeCap(Paint.Cap.ROUND); q.setStrokeJoin(Paint.Join.ROUND);
        c.scale(getWidth() / 24f, getHeight() / 24f); c.drawPath(path, q);
      }
    };
  }
  boolean playing() { return player != null && player.getPlaybackState() != null && player.getPlaybackState().getState() == PlaybackState.STATE_PLAYING; }
  long duration() { MediaMetadata m = player == null ? null : player.getMetadata(); return m == null ? 0 : m.getLong(MediaMetadata.METADATA_KEY_DURATION); }
  String clock(long ms) { return String.format("%d:%02d", ms / 60000, ms / 1000 % 60); }
  void progress() {
    grid.removeCallbacks(tick);
    PlaybackState st = player == null ? null : player.getPlaybackState(); long total = duration();
    if (seek == null) return;
    seek.setVisibility(total > 0 ? View.VISIBLE : View.INVISIBLE);
    if (st == null || total <= 0) { time.setText(""); return; }
    long at = st.getPosition() + (playing() ? (long) ((SystemClock.elapsedRealtime() - st.getLastPositionUpdateTime()) * st.getPlaybackSpeed()) : 0);
    at = Math.max(0, Math.min(total, at));
    seek.invalidate();
    time.setText(clock(at) + "  /  " + clock(total));
    if (s.p > 0) grid.postDelayed(tick, 500);
  }
  void refresh() {
    long now = System.currentTimeMillis();
    android.text.SpannableString head = new android.text.SpannableString(android.text.format.DateFormat.format("H:mm", now) + "  " + android.text.format.DateFormat.format("EEE, d MMM", now));
    head.setSpan(new android.text.style.RelativeSizeSpan(.65f), head.toString().indexOf("  "), head.length(), 0);
    for (TextView c : clocks) c.setText(head);
    for (View v : sliders) v.invalidate();
    for (View v : heads) v.invalidate();
    if (title == null) return;
    seek.live = null; player = null; title.setText("Sin reproducción"); artist.setText(""); art.setImageDrawable(null);
    try {
      List<MediaController> open = ((MediaSessionManager) s.getSystemService(ShadeService.MEDIA_SESSION_SERVICE)).getActiveSessions(new ComponentName(s, Notifs.class));
      if (!open.isEmpty()) {
        player = open.get(0); MediaMetadata m = player.getMetadata();
        if (m != null) {
          title.setText(m.getText(MediaMetadata.METADATA_KEY_TITLE)); artist.setText(m.getText(MediaMetadata.METADATA_KEY_ARTIST));
          Bitmap cover = m.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
          if (cover == null) cover = m.getBitmap(MediaMetadata.METADATA_KEY_ART);
          if (cover != null) art.setImageBitmap(cover);
        }
      }
    } catch (Exception ignored) {}
    seek.live = player; seek.invalidate();
    if (play != null) { play.removeAllViews(); playIcon = glyph(playing() ? "M8 6h2v12H8zM15 6h2v12h-2z" : "M8 5l11 7-11 7z"); play.addView(playIcon, new FrameLayout.LayoutParams(s.dp(24), s.dp(24), 17)); }
    progress();
  }
  void set(float value) {
    if (ios) value = Math.min(1, value);
    s.p = value; float a = Math.min(1, value), e = Math.max(0, value - 1);
    if (value == 0) s.allNotes = false;
    s.page.setVisibility(value == 0 ? View.INVISIBLE : View.VISIBLE); s.page.setAlpha(a); s.blur.setAlpha(a);
    int kind = n("anim", 0);
    quick.setAlpha(Math.max(0, 1 - 2 * e)); quick.setVisibility(e >= .5f ? View.INVISIBLE : View.VISIBLE);
    quick.setTranslationY(-s.dp(30) * (1 - a));
    full.setVisibility(e == 0 ? View.INVISIBLE : View.VISIBLE); full.setScaleX(fit); full.setScaleY(fit);
    full.setTranslationX(kind == 2 ? (1 - e) * s.W : 0); full.setAlpha(Math.min(1, e * 2));
    // cada control sale en cascada desde la posición del panel plegado
    for (int i = 0; i < grid.getChildCount(); i++) {
      View v = grid.getChildAt(i);
      float k = kind == 2 ? 1 : Math.max(0, Math.min(1, e * 1.6f - i * .035f)); k = 1 - (1 - k) * (1 - k);
      int top = ((FrameLayout.LayoutParams) v.getLayoutParams()).topMargin;
      v.setAlpha(k); v.setTranslationY(kind == 0 ? -(1 - k) * (top * .35f + s.dp(12)) : 0);
      float scale = kind == 1 ? .6f + .4f * k : kind == 0 ? .9f + .1f * k : 1; v.setScaleX(scale); v.setScaleY(scale);
    }
    for (View v : heads) v.setAlpha(a);
    if (ios) {
      // entrada desde la esquina superior derecha; las notificaciones van en su propia vista
      if (value == 0 && big != null) full.removeView(big);
      full.setVisibility(value == 0 || notes ? View.INVISIBLE : View.VISIBLE); full.setAlpha(a); full.setTranslationX(0);
      for (int i = 0; i < grid.getChildCount(); i++) {
        View v = grid.getChildAt(i); float k = Math.max(0, Math.min(1, a * 1.5f - i * .025f));
        v.setAlpha(k); v.setScaleX(.6f + .4f * k); v.setScaleY(.6f + .4f * k);
        v.setTranslationX((1 - k) * s.dp(60)); v.setTranslationY(-(1 - k) * s.dp(70));
      }
      s.noteBox.setVisibility(notes ? View.VISIBLE : View.INVISIBLE);
      s.noteBox.getLayoutParams().height = s.H - s.dp(70); s.noteBox.setTranslationY(s.dp(48)); s.noteBox.setTranslationX((1 - a) * -s.W); s.noteBox.setAlpha(a);
      s.noteBox.requestLayout(); s.root.setVisibility(value == 0 && !s.dragging ? View.GONE : View.VISIBLE); return;
    }
    s.noteBox.setTranslationY(s.dp(214 + 60 * (1 - a)) + e * s.H); s.noteBox.setAlpha(a);
    s.root.setVisibility(value == 0 && !s.dragging ? View.GONE : View.VISIBLE);
  }
}
