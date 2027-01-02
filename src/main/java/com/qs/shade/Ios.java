package com.qs.shade;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.view.animation.OvershootInterpolator;
import android.widget.*;
import java.util.List;
// Centro de control estilo iOS: cristal, módulos y edición propia
class Ios extends OneUi {
  boolean waved; FrameLayout sheet;
  Ios(ShadeService s) { super(s); }
  GradientDrawable glass(float radius) {
    GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0x55FFFFFF, 0x18FFFFFF, 0x30FFFFFF});
    g.setCornerRadius(s.dp(radius)); g.setStroke(s.dp(1), 0x66FFFFFF); return g;
  }
  @Override void layout() {
    grid.removeAllViews(); while (s.tiles.size() > count) s.tiles.remove(count);
    float col = (wide - 32) / 4f; boolean[][] used = new boolean[200][4]; int bottom = 0; List<String> list = items();
    for (int i = 0; i < list.size(); i++) {
      String[] it = list.get(i).split(":"); if (it.length < 3) continue;
      String id = it[0]; int w = Integer.parseInt(it[1]), h = Integer.parseInt(it[2]), r = 0, c = 0;
      while (!free(used, r, c, w, h)) if (++c == 4) { c = 0; r++; }
      for (int y = r; y < r + h; y++) for (int x = c; x < c + w; x++) used[y][x] = true;
      bottom = Math.max(bottom, r + h);
      float x = 16 + c * col + 7, y = r * col + 8, bw = w * col - 14, bh = h * col - 14;
      int before = grid.getChildCount();
      if (id.equals("conn")) connect(x, y, bw, bh);
      else if (id.equals("media")) { media(x, y, bw, bh); grid.getChildAt(before).setBackground(glass(34)); }
      else if (id.equals("vol") || id.equals("bri")) pill(grid, bh > bw, id.equals("vol"), x, y, bw, bh);
      else if (s.spec(id) != null) tile(grid, id, w > 1 ? 2 : 1, x, y, bw, bh);
      if (editing && grid.getChildCount() > before) controls(list, i, id, w, h, grid.getChildAt(before), x, y, bw, bh, col);
    }
    if (editing) {
      TextView add = s.text("⊕  Agregar un control", 14); add.setGravity(17); add.setTextSize(12); add.setOnClickListener(v -> v.post(this::catalog));
      place(grid, add, wide / 2 - 100, Math.max(bottom * col + 16, s.H / s.d - 160), 200, 36);
    }
    grid.setOnClickListener(v -> { if (editing) v.post(() -> edit(false)); });
  }
  // módulo de conectividad: cuatro botones redondos dentro de un cristal
  void connect(float x, float y, float w, float h) {
    FrameLayout card = new FrameLayout(s); card.setBackground(glass(34)); place(grid, card, x, y, w, h);
    String[] ids = {"plane", "spot", "wifi", "bt"}; float size = Math.min(w, h) / 2 - 14;
    for (int i = 0; i < 4; i++) tile(card, ids[i], 1, 10 + (i % 2) * (w - size - 20), 10 + (i / 2) * (h - size - 20), size, size);
  }
  void controls(List<String> list, int index, String id, int w, int h, View item, float x, float y, float bw, float bh, float col) {
    item.setScaleX(.96f); item.setScaleY(.96f);
    View cover = new View(s); place(grid, cover, x, y, bw, bh);
    cover.setOnLongClickListener(v -> { item.animate().scaleX(1.12f).scaleY(1.12f).setDuration(150); return v.startDragAndDrop(null, new View.DragShadowBuilder(item), index, 0); });
    cover.setOnDragListener((v, e) -> {
      if (e.getAction() == DragEvent.ACTION_DRAG_ENTERED) item.animate().scaleX(.82f).scaleY(.82f).setDuration(160);
      if (e.getAction() == DragEvent.ACTION_DRAG_EXITED || e.getAction() == DragEvent.ACTION_DRAG_ENDED) item.animate().scaleX(.96f).scaleY(.96f).setDuration(320).setInterpolator(new OvershootInterpolator(4));
      if (e.getAction() == DragEvent.ACTION_DROP) { String moved = list.remove((int) (Integer) e.getLocalState()); list.add(index, moved); v.post(() -> save(list)); }
      return true;
    });
    TextView minus = s.text("−", 17); minus.setTextColor(-1); minus.setGravity(17); minus.setIncludeFontPadding(false); minus.setBackground(glass(13));
    minus.setOnClickListener(v -> item.animate().scaleX(0).scaleY(0).alpha(0).setDuration(200).withEndAction(() -> { list.remove(index); save(list); }));
    place(grid, minus, x - 7, y - 7, 26, 26);
    // tirador curvo de la esquina inferior derecha
    View grip = new View(s) {
      protected void onDraw(Canvas c) {
        Paint q = new Paint(1); q.setColor(0x99FFFFFF); q.setStyle(Paint.Style.STROKE); q.setStrokeWidth(8 * s.d); q.setStrokeCap(Paint.Cap.ROUND);
        c.drawArc(-2 * s.d, -2 * s.d, getWidth() - 10 * s.d, getHeight() - 10 * s.d, 12, 66, false, q);
      }
    };
    final float[] from = new float[2];
    grip.setOnTouchListener((v, e) -> {
      v.getParent().requestDisallowInterceptTouchEvent(true);
      float dx = e.getRawX() - from[0], dy = e.getRawY() - from[1];
      if (e.getAction() == 0) { from[0] = e.getRawX(); from[1] = e.getRawY(); }
      if (e.getAction() == 2) {
        item.getLayoutParams().width = Math.max(s.dp(col - 14), s.dp(bw) + (int) dx); item.getLayoutParams().height = Math.max(s.dp(col - 14), s.dp(bh) + (int) dy); item.requestLayout();
        v.setTranslationX(dx); v.setTranslationY(dy);
      }
      if (e.getAction() == 1 || e.getAction() == 3) {
        boolean big = id.equals("media") || id.equals("conn"), bar = id.equals("vol") || id.equals("bri");
        int nw = Math.max(big ? 2 : 1, Math.min(big ? 4 : 2, w + Math.round(dx / s.d / col)));
        int nh = Math.max(id.equals("conn") ? 2 : 1, Math.min(big || bar ? 4 : 1, h + Math.round(dy / s.d / col)));
        item.animate().scaleX(1.06f).scaleY(1.06f).setDuration(110).withEndAction(() -> { list.set(index, id + ":" + nw + ":" + nh); save(list); });
      }
      return true;
    });
    place(grid, grip, x + bw - 35, y + bh - 35, 44, 44);
    for (View v : new View[]{minus, grip}) { v.setScaleX(0); v.setScaleY(0); v.animate().scaleX(1).scaleY(1).setStartDelay(index * 15L).setDuration(260).setInterpolator(new OvershootInterpolator(2)); }
  }
  // catálogo de controles por categoría
  void catalog() {
    sheet = new FrameLayout(s); sheet.setBackground(s.bg(0xF51C1C1E, 36)); sheet.setClickable(true);
    ScrollView scroller = new ScrollView(s) {
      float from;
      public boolean dispatchTouchEvent(MotionEvent e) {
        if (e.getAction() == 0) from = e.getRawY();
        if (e.getAction() == 1 && getScrollY() == 0 && e.getRawY() - from > s.dp(80)) { shut(); return true; }
        return super.dispatchTouchEvent(e);
      }
    };
    LinearLayout body = new LinearLayout(s); body.setOrientation(1); body.setPadding(s.dp(16), s.dp(16), s.dp(16), s.dp(40)); body.setMinimumHeight(s.H);
    scroller.addView(body); sheet.addView(scroller, -1, -1);
    TextView handle = s.text("▁▁", 16); handle.setGravity(17); body.addView(handle, -1, -2);
    TextView add = s.text("＋ Añadir una app", 15); add.setPadding(0, s.dp(12), 0, 0); body.addView(add);
    add.setOnClickListener(v -> s.pickApp(full, id -> { List<String> l = items(); l.add(id + ":1:1"); shut(); save(l); }));
    java.util.Map<String, List<String[]>> groups = new java.util.LinkedHashMap<>();
    List<String[]> modules = new java.util.ArrayList<>();
    modules.add(new String[]{"conn", "Conectividad"}); modules.add(new String[]{"media", "Multimedia"}); modules.add(new String[]{"bri", "Brillo"}); modules.add(new String[]{"vol", "Volumen"});
    groups.put("Módulos", modules);
    for (String[] t : ShadeService.T) groups.computeIfAbsent(s.category(t[0]), k -> new java.util.ArrayList<>()).add(t);
    for (java.util.Map.Entry<String, List<String[]>> g : groups.entrySet()) {
      TextView title = s.text(g.getKey(), 15); title.setPadding(0, s.dp(16), 0, s.dp(8)); body.addView(title);
      GridLayout cells = new GridLayout(s); cells.setColumnCount(4); body.addView(cells);
      for (String[] t : g.getValue()) {
        LinearLayout cell = new LinearLayout(s); cell.setOrientation(1); cell.setGravity(1);
        FrameLayout circle = new FrameLayout(s); circle.setBackground(glass(30));
        if (t.length > 2) circle.addView(s.iconView(t, -1), new FrameLayout.LayoutParams(s.dp(24), s.dp(24), 17));
        cell.addView(circle, s.dp(58), s.dp(58)); TextView name = s.text(t[1], 10); name.setGravity(17); name.setMaxLines(2); cell.addView(name);
        cell.setOnClickListener(v -> {
          List<String> l = items(); boolean there = false;
          for (String item : l) if (item.startsWith(t[0] + ":")) there = true;
          if (!there) l.add(t[0] + (t[0].equals("conn") || t[0].equals("media") ? ":2:2" : t[0].equals("bri") || t[0].equals("vol") ? ":1:2" : ":1:1"));
          shut(); save(l);
        });
        GridLayout.LayoutParams p = new GridLayout.LayoutParams(); p.width = (s.W - s.dp(48)) / 4; p.height = s.dp(94); cells.addView(cell, p);
      }
    }
    full.addView(sheet, -1, -1); sheet.setTranslationY(s.H); sheet.animate().translationY(s.dp(36)).setDuration(360).setInterpolator(new OvershootInterpolator(.7f));
    font(sheet);
  }
  void shut() { FrameLayout old = sheet; if (old != null) old.animate().translationY(s.H).setDuration(240).withEndAction(() -> full.removeView(old)); sheet = null; }
  @Override void media(float x, float y, float w, float h) {
    FrameLayout card = new FrameLayout(s); card.setClipToOutline(true); boolean row = h < 100;
    art = new ImageView(s); art.setScaleType(ImageView.ScaleType.CENTER_CROP); art.setBackground(s.bg(0x30FFFFFF, 10)); art.setClipToOutline(true);
    title = s.text("", 13); artist = s.text("", 11); time = s.text("", 10); seek = new Wave(s, -1);
    for (TextView t : new TextView[]{title, artist}) { t.setSingleLine(); t.setEllipsize(android.text.TextUtils.TruncateAt.END); }
    place(card, art, 12, row ? (h - 44) / 2 : 12, 44, 44);
    float tx = row ? 64 : 12, ty = row ? h / 2 - 18 : 62, tw = row ? w - 160 : w - 24;
    place(card, title, tx, ty, tw, -1); place(card, artist, tx, ty + 18, tw, -1);
    play = new FrameLayout(s); playIcon = glyph("M8 5l11 7-11 7z"); play.addView(playIcon, new FrameLayout.LayoutParams(s.dp(24), s.dp(24), 17));
    play.setOnClickListener(v -> { if (player == null) return; if (playing()) player.getTransportControls().pause(); else player.getTransportControls().play(); v.postDelayed(this::refresh, 350); });
    TextView skip = s.text("+10", 13); skip.setGravity(17);
    skip.setOnClickListener(v -> { if (player != null && player.getPlaybackState() != null) player.getTransportControls().seekTo(player.getPlaybackState().getPosition() + 10000); });
    place(card, play, row ? w - 94 : w / 2 - 48, row ? (h - 44) / 2 : h - 48, 44, 44);
    place(card, skip, row ? w - 48 : w / 2 + 4, row ? (h - 44) / 2 : h - 48, 44, 44);
    card.setOnClickListener(v -> expand());
    place(grid, card, x, y, w, h);
  }
  // vista ampliada: carátula, título, progreso, controles y volumen fino
  @Override void expand() {
    if (player == null) return;
    FrameLayout veil = new FrameLayout(s); veil.setBackgroundColor(0x99000000); big = veil; full.addView(veil, -1, -1);
    float w = wide - 56, in = w - 40;
    FrameLayout panel = new FrameLayout(s); panel.setBackground(glass(36)); panel.setClickable(true);
    ImageView cover = new ImageView(s); cover.setImageDrawable(art.getDrawable()); cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
    cover.setBackground(s.bg(0x30FFFFFF, 14)); cover.setClipToOutline(true); place(panel, cover, 20, 20, in, in);
    TextView name = s.text(title.getText().toString(), 16), who = s.text(artist.getText().toString(), 14); who.setAlpha(.65f);
    name.setSingleLine(); who.setSingleLine(); place(panel, name, 20, w, in, -1); place(panel, who, 20, w + 22, in, -1);
    TextView at = s.text("", 11), left = s.text("", 11); left.setGravity(Gravity.END);
    View line = bar(false, at, left); place(panel, line, 20, w + 48, in, 24);
    place(panel, at, 20, w + 70, 80, -1); place(panel, left, w - 100, w + 70, 80, -1);
    String[] paths = {"M11 6v12l-9-6zM21 6v12l-9-6z", playing() ? "M7 5h3v14H7zM14 5h3v14h-3z" : "M8 5l11 7-11 7z", "M3 6l9 6-9 6zM13 6l9 6-9 6z"};
    for (int i = 0; i < 3; i++) {
      int which = i; FrameLayout b = new FrameLayout(s); b.addView(glyph(paths[i]), new FrameLayout.LayoutParams(s.dp(34), s.dp(34), 17));
      b.setOnClickListener(v -> {
        if (which == 0) player.getTransportControls().skipToPrevious(); else if (which == 2) player.getTransportControls().skipToNext();
        else { boolean was = playing(); if (was) player.getTransportControls().pause(); else player.getTransportControls().play(); b.removeAllViews(); b.addView(glyph(was ? "M8 5l11 7-11 7z" : "M7 5h3v14H7zM14 5h3v14h-3z"), new FrameLayout.LayoutParams(s.dp(34), s.dp(34), 17)); }
      });
      place(panel, b, w / 2 - 120 + i * 80, w + 88, 80, 52);
    }
    place(panel, glyph("M4 9h3l4-4v14l-4-4H4z"), 18, w + 152, 16, 16); place(panel, glyph("M3 9h3l4-4v14l-4-4H3zM14 9c2 2 2 4 0 6M17 6c4 4 4 8 0 12"), w - 34, w + 152, 16, 16);
    place(panel, bar(true, null, null), 40, w + 148, w - 80, 24);
    place(veil, panel, 28, 56, w, w + 190);
    veil.setOnClickListener(v -> {
      panel.animate().scaleX(.4f).scaleY(.25f).translationY(-s.dp(60)).setDuration(280).setInterpolator(new android.view.animation.AccelerateInterpolator());
      veil.animate().alpha(0).setDuration(280).withEndAction(() -> full.removeView(veil));
    });
    veil.setAlpha(0); veil.animate().alpha(1).setDuration(220);
    panel.setPivotX(s.dp(w) / 2f); panel.setPivotY(0); panel.setScaleX(.5f); panel.setScaleY(.35f);
    panel.animate().scaleX(1).scaleY(1).setDuration(420).setInterpolator(new OvershootInterpolator(1.1f));
  }
  // barra fina de progreso o de volumen: engorda mientras se toca
  View bar(boolean volume, TextView at, TextView left) {
    return new View(s) {
      final Paint q = new Paint(1); float held = -1;
      protected void onDraw(Canvas c) {
        float f;
        if (volume) f = level(true);
        else {
          long all = duration(), now = 0; android.media.session.PlaybackState st = player == null ? null : player.getPlaybackState();
          if (st != null) now = st.getPosition() + (playing() ? android.os.SystemClock.elapsedRealtime() - st.getLastPositionUpdateTime() : 0);
          now = Math.max(0, Math.min(all, now)); f = all > 0 ? now / (float) all : 0;
          String a = clock(now), b = "-" + clock(all - now);
          if (!a.contentEquals(at.getText())) at.setText(a); if (!b.contentEquals(left.getText())) left.setText(b);
          if (playing() && isShown()) postInvalidateDelayed(500);
        }
        if (held >= 0) f = held;
        float W = getWidth(), mid = getHeight() / 2f, t = s.d * (held >= 0 ? 6 : 3);
        q.setColor(0x50FFFFFF); c.drawRoundRect(0, mid - t, W, mid + t, t, t, q);
        q.setColor(0xF0FFFFFF); if (f > 0) c.drawRoundRect(0, mid - t, Math.max(2 * t, W * f), mid + t, t, t, q);
      }
      public boolean onTouchEvent(MotionEvent e) {
        getParent().requestDisallowInterceptTouchEvent(true);
        held = Math.max(0, Math.min(1, e.getX() / getWidth()));
        if (volume) setVolume(held);
        if (e.getAction() == 1 || e.getAction() == 3) {
          if (!volume && player != null) player.getTransportControls().seekTo((long) (duration() * held));
          held = -1; if (!volume) postInvalidateDelayed(300);
        }
        invalidate(); return true;
      }
    };
  }
  @Override void set(float value) {
    value = Math.min(1, value); s.p = value; float a = value;
    if (value == 0) { notes = false; waved = false; s.allNotes = false; if (sheet != null) { full.removeView(sheet); sheet = null; } if (big != null) full.removeView(big); }
    s.page.setVisibility(value == 0 ? View.INVISIBLE : View.VISIBLE); s.page.setAlpha(Math.min(1, a * 1.6f)); s.blur.setAlpha(a);
    quick.setVisibility(View.GONE); full.setVisibility(value == 0 || notes ? View.INVISIBLE : View.VISIBLE); full.setAlpha(1); full.setScaleX(fit); full.setScaleY(fit);
    for (View v : heads) v.setAlpha(a);
    // entrada vertical: el rebote y la onda viajan juntos, fila a fila
    for (int i = 0; i < grid.getChildCount(); i++) {
      View v = grid.getChildAt(i); v.animate().cancel();
      int row = Math.round(((FrameLayout.LayoutParams) v.getLayoutParams()).topMargin / s.d / 82);
      float k = Math.max(0, Math.min(1, a * 1.8f - row * .1f)), m = k - 1, ease = 1 + 3.2f * m * m * m + 2.2f * m * m;
      v.setAlpha(Math.min(1, k * 1.5f)); v.setTranslationX(0); v.setTranslationY(-(1 - ease) * s.dp(130));
      float scale = (editing ? .96f : 1) * (.8f + .2f * ease); v.setScaleX(scale); v.setScaleY(scale);
    }
    s.noteBox.setVisibility(notes ? View.VISIBLE : View.INVISIBLE);
    s.noteBox.getLayoutParams().height = s.H - s.dp(70); s.noteBox.setTranslationY(s.dp(48) - (1 - a) * s.H * .3f); s.noteBox.setAlpha(a); s.noteBox.requestLayout();
    s.root.setVisibility(value == 0 && !s.dragging ? View.GONE : View.VISIBLE);
  }
  @Override void notesMode(boolean on) {
    if (on == notes) return;
    super.notesMode(on);
    if (on) { s.noteBox.setTranslationX(-s.W); s.noteBox.animate().translationX(0).setDuration(320).setInterpolator(new OvershootInterpolator(.8f)); }
    else { s.noteBox.setTranslationX(0); full.setTranslationX(s.W); full.animate().translationX(0).setDuration(320).setInterpolator(new OvershootInterpolator(.8f)); }
  }
}
