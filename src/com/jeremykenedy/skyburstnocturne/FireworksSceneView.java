package com.jeremykenedy.skyburstnocturne;

import android.content.Context;
import android.content.SharedPreferences;
import android.opengl.GLSurfaceView;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceManager;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

final class FireworksSceneView extends GLSurfaceView {
    private final Handler frames = new Handler(Looper.getMainLooper());
    private final FireworksLook look;
    private boolean running;
    private final Runnable frame = new Runnable() {
        @Override public void run() {
            if (!running) return;
            requestRender();
            frames.postDelayed(this, 1000 / look.fps);
        }
    };

    FireworksSceneView(Context context) {
        super(context);
        SharedPreferences values = PreferenceManager.getDefaultSharedPreferences(context);
        Random random = new Random();
        FireworksOptions options = FireworksOptions.resolve(values.getString("density", "balanced"),
                values.getString("motion", "natural"), values.getString("rate", "steady"),
                values.getString("size", "natural"), values.getString("palette", "aurora"),
                values.getString("brightness", "dusk"), values.getBoolean("randomize_all", false), random);
        Map<String, String> settings = new HashMap<>();
        for (String[] row : FireworksSettings.EXTRA) settings.put(row[0], values.getString(row[0], row[2]));
        settings.put("randomize_all", Boolean.toString(values.getBoolean("randomize_all", false)));
        look = new FireworksLook(settings, random);
        setEGLContextClientVersion(2);
        setEGLConfigChooser(8, 8, 8, 0, 0, 0);
        setPreserveEGLContextOnPause(true);
        setRenderer(new FireworksRenderer(options, look));
        setRenderMode(RENDERMODE_WHEN_DIRTY);
    }

    void start() {
        if (running) return;
        running = true;
        onResume();
        frames.post(frame);
    }

    void stop() {
        if (!running) return;
        running = false;
        frames.removeCallbacks(frame);
        onPause();
    }

    @Override protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        if (width > 0 && height > 0) {
            int renderWidth = Math.min(width, look.width);
            getHolder().setFixedSize(renderWidth, Math.round((float) renderWidth * height / width));
        }
    }

    @Override protected void onDetachedFromWindow() {
        stop();
        super.onDetachedFromWindow();
    }
}
