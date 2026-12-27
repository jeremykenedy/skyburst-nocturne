package com.jeremykenedy.skyburstnocturne;

import java.util.Map;
import java.util.Random;

final class FireworksLook {
    final int shell, sparks, backdrop, show, width, fps;
    final float smoke, trail, wind, gravity, reflections, bloom;

    FireworksLook(Map<String, String> settings, Random random) {
        int[] selected = new int[FireworksSettings.EXTRA.length];
        boolean all = "true".equals(settings.get("randomize_all"));
        for (int i = 0; i < selected.length; i++) {
            String[] row = FireworksSettings.EXTRA[i];
            String[] choices = FireworksSettings.values(row);
            String saved = settings.get(row[0]);
            String value = saved == null ? row[2] : saved;
            if (all || "random".equals(value)) value = choices[random.nextInt(choices.length)];
            int match = -1;
            for (int j = 0; j < choices.length; j++) if (choices[j].equals(value)) match = j;
            if (match < 0) for (int j = 0; j < choices.length; j++) if (choices[j].equals(row[2])) match = j;
            selected[i] = match;
        }
        shell = selected[0] - 1;
        sparks = new int[] {160, 300, 480}[selected[1]];
        smoke = new float[] {0, .4f, .8f, 1.3f}[selected[2]];
        trail = new float[] {.12f, .3f, .55f}[selected[3]];
        wind = new float[] {0, .014f, -.04f, .04f}[selected[4]];
        gravity = new float[] {.075f, .12f, .19f}[selected[5]];
        backdrop = selected[6];
        reflections = new float[] {0, 1, 1.65f}[selected[7]];
        bloom = new float[] {.65f, 1, 1.5f}[selected[8]];
        show = selected[9];
        width = new int[] {960, 1280, 1920}[selected[10]];
        fps = new int[] {24, 30, 60}[selected[11]];
    }
}
