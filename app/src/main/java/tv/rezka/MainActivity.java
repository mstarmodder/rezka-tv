package tv.rezka;

import android.app.Activity;
import android.content.Context;
import android.graphics.*;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.*;
import android.widget.FrameLayout;
import org.mozilla.geckoview.*;

public class MainActivity extends Activity {
    static final String HOME = "https://rezka.ag/";
    static final String[] ALLOWED = {"rezka.ag", "hdrezka.ag"};

    static GeckoRuntime runtime;
    GeckoSession session;
    GeckoView view;
    Cursor cursor;
    boolean canGoBack, fullScreen, longBack;
    String lastUrl = HOME;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        view = new GeckoView(this);
        cursor = new Cursor(this);
        FrameLayout root = new FrameLayout(this);
        root.addView(view);
        root.addView(cursor);
        setContentView(root);
        if (runtime == null) runtime = createRuntime();
        openSession();
        // Add more extensions with more ensureBuiltIn calls
        runtime.getWebExtensionController()
            .ensureBuiltIn("resource://android/assets/ublock/", "uBlock0@raymondhill.net")
            .accept(ext -> session.loadUri(HOME), e -> {
                Log.e("RezkaTV", "uBlock failed", e);
                android.widget.Toast.makeText(this, "uBlock failed to load", 1).show();
            });
    }

    // low memory Gecko preferences
    GeckoRuntime createRuntime() {
        java.io.File f = new java.io.File(getFilesDir(), "gecko.yaml");
        try (java.io.FileWriter w = new java.io.FileWriter(f)) {
            w.write("prefs:\n"
                + "  dom.ipc.processCount: 1\n"
                + "  dom.ipc.processPrelaunch.enabled: false\n"
                + "  browser.sessionhistory.max_total_viewers: 0\n");
        } catch (java.io.IOException e) {
            Log.w("RezkaTV", "config not written", e);
        }
        return GeckoRuntime.create(getApplicationContext(), new GeckoRuntimeSettings.Builder()
            .configFilePath(f.getAbsolutePath()).build());
    }

    void openSession() {
        session = new GeckoSession(new GeckoSessionSettings.Builder()
            .userAgentMode(GeckoSessionSettings.USER_AGENT_MODE_DESKTOP)
            .viewportMode(GeckoSessionSettings.VIEWPORT_MODE_DESKTOP)
            .build());
        session.setNavigationDelegate(new GeckoSession.NavigationDelegate() {
            @Override public GeckoResult<AllowOrDeny> onLoadRequest(GeckoSession s, LoadRequest r) {
                if (!allowed(r.uri)) return GeckoResult.fromValue(AllowOrDeny.DENY);
                if (r.target == TARGET_WINDOW_NEW) { // open in the same window
                    s.loadUri(r.uri);
                    return GeckoResult.fromValue(AllowOrDeny.DENY);
                }
                lastUrl = r.uri;
                return GeckoResult.fromValue(AllowOrDeny.ALLOW);
            }
            @Override public void onCanGoBack(GeckoSession s, boolean v) { canGoBack = v; }
        });
        session.setContentDelegate(new GeckoSession.ContentDelegate() {
            @Override public void onFullScreen(GeckoSession s, boolean v) { fullScreen = v; }
            @Override public void onKill(GeckoSession s) { restart(); }   // low memory
            @Override public void onCrash(GeckoSession s) { restart(); }
        });
        session.open(runtime);
        view.setSession(session);
    }

    void restart() {
        view.releaseSession();
        session.close();
        openSession();
        session.loadUri(lastUrl);
    }

    static boolean allowed(String url) {
        if (url.startsWith("about:")) return true;
        String h = Uri.parse(url).getHost();
        if (h == null) return false;
        for (String a : ALLOWED) if (h.equals(a) || h.endsWith("." + a)) return true;
        return false;
    }

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        int k = e.getKeyCode();
        boolean down = e.getAction() == KeyEvent.ACTION_DOWN;
        if (k == KeyEvent.KEYCODE_BACK) {
            if (down) {
                if (e.getRepeatCount() == 0) longBack = false;
                else if (!longBack) { longBack = true; session.loadUri(HOME); }
            } else if (!longBack) {
                if (fullScreen) session.exitFullScreen();
                else if (canGoBack) session.goBack();
                else finish();
            }
            return true;
        }
        float step = 20 + Math.min(e.getRepeatCount(), 12) * 5;
        switch (k) {
            case KeyEvent.KEYCODE_DPAD_LEFT: if (down) move(-step, 0); return true;
            case KeyEvent.KEYCODE_DPAD_RIGHT: if (down) move(step, 0); return true;
            case KeyEvent.KEYCODE_DPAD_UP: if (down) move(0, -step); return true;
            case KeyEvent.KEYCODE_DPAD_DOWN: if (down) move(0, step); return true;
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
                if (down && e.getRepeatCount() == 0) click();
                return true;
        }
        return super.dispatchKeyEvent(e);
    }

    void move(float dx, float dy) {
        float w = view.getWidth(), h = view.getHeight();
        float ny = cursor.y + dy;
        cursor.x = Math.max(0, Math.min(w - 1, cursor.x + dx));
        cursor.y = Math.max(0, Math.min(h - 1, ny));
        if (ny < 0 || ny > h - 1) // push against an edge to scroll
            session.getPanZoomController().scrollBy(ScreenLength.zero(), ScreenLength.fromPixels(dy * 3));
        cursor.wake();
    }

    void click() {
        cursor.wake();
        long t = SystemClock.uptimeMillis();
        for (int action : new int[]{MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP}) {
            MotionEvent m = MotionEvent.obtain(t, t + (action == MotionEvent.ACTION_UP ? 60 : 0),
                action, cursor.x, cursor.y, 0);
            m.setSource(InputDevice.SOURCE_TOUCHSCREEN);
            view.dispatchTouchEvent(m);
            m.recycle();
        }
    }

    static class Cursor extends View {
        float x = 400, y = 300;
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Runnable hide = () -> setVisibility(INVISIBLE);
        Cursor(Context c) { super(c); wake(); }
        void wake() {
            setVisibility(VISIBLE);
            removeCallbacks(hide);
            postDelayed(hide, 5000);
            invalidate();
        }
        @Override protected void onDraw(Canvas c) {
            p.setColor(Color.BLACK); c.drawCircle(x, y, 14, p);
            p.setColor(Color.WHITE); c.drawCircle(x, y, 10, p);
        }
    }
}
