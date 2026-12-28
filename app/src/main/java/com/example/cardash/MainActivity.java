package com.example.cardash;

import android.Manifest;
import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextClock;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity implements LocationListener {
    private static final String SPOTIFY = "com.spotify.music";
    private static final String MAPS = "com.google.android.apps.maps";
    private static final String YOUTUBE = "com.google.android.youtube";
    private static final String NETFLIX = "com.netflix.mediaclient";
    static float speedKmh;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private FrameLayout root;
    private RoadView road;
    private TextView speedText, title, artist, play;
    private ImageView cover;
    private float u = 1;   // size unit: the layout is designed for 560 x 720
    private long lastFix;

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (System.currentTimeMillis() - lastFix > 4000) showSpeed(0);
            refreshMusic();
            handler.postDelayed(this, 1000);
        }
    };

    static boolean blockedWhileDriving(Context c, String pkg) {
        boolean video = pkg.equals(YOUTUBE) || pkg.equals(NETFLIX);
        if (video && speedKmh > 5) {
            Toast.makeText(c, "ปิดการเปิดวิดีโอขณะรถวิ่ง", Toast.LENGTH_LONG).show();
            return true;
        }
        return false;
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(21, 24, 29));
        setContentView(root);
        root.addOnLayoutChangeListener((v, l, t, r, bt, ol, ot, or, ob) -> {
            if (r - l != or - ol || bt - t != ob - ot) root.post(this::build);
        });
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION}, 1);
        }
    }

    @Override protected void onStart() {
        super.onStart();
        // onStart/onStop (not resume/pause) so it keeps updating while Maps has focus in split screen.
        startGps();
        handler.post(tick);
    }

    @Override protected void onStop() {
        super.onStop();
        handler.removeCallbacks(tick);
        // Keep GPS on so the video lock still knows the speed after YouTube or Netflix opens.
    }

    @Override protected void onDestroy() {
        ((LocationManager) getSystemService(LOCATION_SERVICE)).removeUpdates(this);
        super.onDestroy();
    }

    @Override public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        startGps();
    }

    private void startGps() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) return;
        LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
        if (lm.getAllProviders().contains(LocationManager.GPS_PROVIDER)) {
            lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 500, 0, this);
        }
    }

    @Override public void onLocationChanged(Location l) {
        lastFix = System.currentTimeMillis();
        float kmh = l.hasSpeed() ? l.getSpeed() * 3.6f : 0;
        showSpeed(kmh < 3 ? 0 : kmh);
    }
    @Override public void onProviderEnabled(String p) { }
    @Override public void onProviderDisabled(String p) { showSpeed(0); }

    private void showSpeed(float kmh) {
        speedKmh = kmh;
        if (speedText != null) speedText.setText(String.valueOf(Math.round(kmh)));
        if (road != null) road.setSpeed(kmh);
    }

    // ---------- layout ----------

    private void build() {
        u = Math.min(root.getWidth() / 560f, root.getHeight() / 720f);
        if (u <= 0) return;
        root.removeAllViews();

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(px(20), px(16), px(20), px(16));
        root.addView(col, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout top = row();
        TextClock clock = new TextClock(this);
        clock.setFormat24Hour("HH:mm");
        clock.setFormat12Hour("HH:mm");
        size(clock, 26);
        clock.setTextColor(Color.rgb(170, 178, 189));
        top.addView(clock, new LinearLayout.LayoutParams(0, -2, 1));
        TextView wifi = button("Wi-Fi", 20);
        wifi.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS)));
        top.addView(wifi, new LinearLayout.LayoutParams(px(120), px(52)));
        col.addView(top, new LinearLayout.LayoutParams(-1, -2));

        speedText = text(48, Color.WHITE);
        speedText.setText(String.valueOf(Math.round(speedKmh)));
        speedText.setIncludeFontPadding(false);
        LinearLayout speedRow = row();
        speedRow.setGravity(Gravity.CENTER);
        speedRow.addView(speedText, new LinearLayout.LayoutParams(-2, -2));
        TextView unit = text(18, Color.rgb(170, 178, 189));
        unit.setText("  กม./ชม.");
        speedRow.addView(unit, new LinearLayout.LayoutParams(-2, -2));
        col.addView(speedRow, new LinearLayout.LayoutParams(-1, -2));

        road = new RoadView(this);
        col.addView(road, new LinearLayout.LayoutParams(-1, 0, 1));
        road.setSpeed(speedKmh);

        TextView name = text(22, Color.WHITE);
        name.setText("ORA Good Cat");
        col.addView(name);

        LinearLayout card = row();
        card.setPadding(px(14), px(14), px(14), px(14));
        card.setBackground(box(Color.rgb(13, 15, 18)));
        cover = new ImageView(this);
        cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
        cover.setBackgroundColor(Color.rgb(43, 33, 86));
        card.addView(cover, new LinearLayout.LayoutParams(px(112), px(112)));

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(px(14), 0, 0, 0);
        title = text(22, Color.WHITE);
        artist = text(17, Color.rgb(170, 178, 189));
        title.setGravity(Gravity.START);
        artist.setGravity(Gravity.START);
        title.setSingleLine();
        artist.setSingleLine();
        info.addView(title);
        info.addView(artist);
        LinearLayout controls = row();
        TextView prev = button("⏮", 22);
        play = button("▶", 22);
        TextView next = button("⏭", 22);
        prev.setOnClickListener(v -> control(-1));
        play.setOnClickListener(v -> control(0));
        next.setOnClickListener(v -> control(1));
        for (TextView t : new TextView[]{prev, play, next}) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, px(52), 1);
            lp.setMargins(0, px(6), px(8), 0);
            controls.addView(t, lp);
        }
        info.addView(controls);
        card.addView(info, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(-1, -2);
        cardLp.setMargins(0, px(8), 0, px(10));
        col.addView(card, cardLp);

        LinearLayout dock = row();
        dockButton(dock, "นำทาง", MAPS);
        dockButton(dock, "Spotify", SPOTIFY);
        dockButton(dock, "YouTube", YOUTUBE);
        dockButton(dock, "Netflix", NETFLIX);
        dockButton(dock, "รวมแอป", null);
        col.addView(dock, new LinearLayout.LayoutParams(-1, -2));
        refreshMusic();
    }

    private void dockButton(LinearLayout dock, String label, String pkg) {
        TextView b = button(label, 17);
        b.setOnClickListener(v -> {
            if (pkg == null) startActivity(new Intent(this, AppsActivity.class));
            else open(pkg);
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, px(84), 1);
        lp.setMargins(px(3), 0, px(3), 0);
        dock.addView(b, lp);
    }

    private void open(String pkg) {
        if (blockedWhileDriving(this, pkg)) return;
        Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
        if (i == null) {
            Toast.makeText(this, "ยังไม่ได้ติดตั้งแอปนี้", Toast.LENGTH_SHORT).show();
            return;
        }
        // In split screen this asks Android to open the app on the other side.
        if (isInMultiWindowMode()) i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT);
        startActivity(i);
    }

    // ---------- music ----------

    private MediaController spotify() {
        try {
            MediaSessionManager m = (MediaSessionManager) getSystemService(MEDIA_SESSION_SERVICE);
            for (MediaController c : m.getActiveSessions(new ComponentName(this, MediaListener.class))) {
                if (SPOTIFY.equals(c.getPackageName())) return c;
            }
        } catch (SecurityException e) {
            return null;
        }
        return null;
    }

    private boolean hasNotificationAccess() {
        String s = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
        return s != null && s.contains(getPackageName() + "/");
    }

    private void control(int what) {
        if (!hasNotificationAccess()) {
            startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
            return;
        }
        MediaController c = spotify();
        if (c == null) { open(SPOTIFY); return; }
        MediaController.TransportControls t = c.getTransportControls();
        if (what < 0) t.skipToPrevious();
        else if (what > 0) t.skipToNext();
        else if (playing(c)) t.pause();
        else t.play();
    }

    private boolean playing(MediaController c) {
        PlaybackState s = c.getPlaybackState();
        return s != null && s.getState() == PlaybackState.STATE_PLAYING;
    }

    private void refreshMusic() {
        if (title == null) return;
        MediaController c = spotify();
        MediaMetadata m = c == null ? null : c.getMetadata();
        if (m == null) {
            title.setText("Spotify");
            artist.setText(hasNotificationAccess() ? "กด ▶ เพื่อเปิดเพลง" : "กด ▶ เพื่ออนุญาตการเข้าถึง");
            cover.setImageDrawable(null);
            play.setText("▶");
            return;
        }
        title.setText(m.getString(MediaMetadata.METADATA_KEY_TITLE));
        artist.setText(m.getString(MediaMetadata.METADATA_KEY_ARTIST));
        Bitmap art = m.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
        if (art == null) art = m.getBitmap(MediaMetadata.METADATA_KEY_ART);
        cover.setImageBitmap(art);
        play.setText(playing(c) ? "⏸" : "▶");
    }

    // ---------- helpers ----------

    private int px(float v) { return Math.round(v * u); }

    private void size(TextView t, float s) { t.setTextSize(TypedValue.COMPLEX_UNIT_PX, s * u); }

    private TextView text(float s, int color) {
        TextView t = new TextView(this);
        size(t, s);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setLayoutParams(new ViewGroup.LayoutParams(-1, -2));
        return t;
    }

    private TextView button(String label, float s) {
        TextView t = new TextView(this);
        size(t, s);
        t.setText(label);
        t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);
        t.setSingleLine();
        t.setBackground(box(Color.rgb(31, 36, 43)));
        t.setClickable(true);
        t.setFocusable(true);
        return t;
    }

    private GradientDrawable box(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(16 * u);
        return g;
    }

    private LinearLayout row() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }
}
