package com.jeremykenedy.skyburstnocturne;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public final class FireworksSimulationTest {
    private static int checks;
    private static void check(boolean value, String message) {
        checks++;
        if (!value) throw new AssertionError(message);
    }

    private static FireworksSimulation create(String pattern) {
        Map<String, String> values = new HashMap<>();
        values.put("shell", pattern);
        return new FireworksSimulation(FireworksOptions.resolve("balanced", "natural", "festival", "natural",
                "aurora", "dusk", false, new Random(1)), new FireworksLook(values, new Random(4)), new Random(7));
    }

    private static void run(FireworksSimulation simulation, float duration) {
        for (int i = 0; i < (int) (duration * 60); i++) simulation.step(1f / 60f);
    }

    public static void main(String[] args) {
        for (String[] row : FireworksSettings.EXTRA) {
            check(SettingsValues.isSupported(row[0], row[2]), "Default is usable for " + row[0]);
            check(SettingsValues.isSupported(row[0], "random"), "Random available for " + row[0]);
            check(!SettingsValues.isSupported(row[0], "unsupported"), "Bad value rejected for " + row[0]);
        }
        FireworksLook defaults = new FireworksLook(new HashMap<String, String>(), new Random(1));
        check(defaults.fps == 30 && defaults.width == 1920 && defaults.sparks == 300, "Quality defaults");
        Map<String, String> values = new HashMap<>();
        for (String[] row : FireworksSettings.EXTRA) values.put(row[0], "broken");
        FireworksLook invalid = new FireworksLook(values, new Random(1));
        check(invalid.fps == defaults.fps && invalid.width == defaults.width && invalid.shell == defaults.shell,
                "Invalid saved data falls back safely");
        values.put("smoke", "off"); values.put("reflections", "off"); values.put("wind", "left");
        FireworksLook customized = new FireworksLook(values, new Random(1));
        check(customized.smoke == 0 && customized.reflections == 0 && customized.wind < 0, "Independent controls");
        for (String pattern : new String[] {"peony", "chrysanthemum", "willow", "palm", "ring", "crackle"}) {
            FireworksSimulation simulation = create(pattern);
            run(simulation, 40);
            check(simulation.explosions > 12 && simulation.launches >= simulation.explosions,
                    pattern + " keeps launching beyond the first display");
            boolean depth = false, embers = false, smoke = false, finite = true;
            for (FireworksSimulation.Particle p : simulation.particles) {
                finite &= !Float.isNaN(p.x) && !Float.isInfinite(p.y);
                if (p.life > 0) {
                    depth |= Math.abs(p.z) > .1f;
                    embers |= p.age > 1;
                }
            }
            for (FireworksSimulation.Smoke p : simulation.smoke) if (p.life > 0) smoke = true;
            check(finite, "Finite simulation for " + pattern);
            check(depth && embers && smoke, pattern + " has depth, persistent embers and smoke");
            if ("crackle".equals(pattern)) check(simulation.crackles > 20, "Crackle releases secondary sparks");
            simulation.nextLaunch = Float.MAX_VALUE;
            for (FireworksSimulation.Shell s : simulation.shells) s.fuse = 0;
            run(simulation, 16);
            boolean active = false;
            for (FireworksSimulation.Particle p : simulation.particles) active |= p.life > 0;
            for (FireworksSimulation.Smoke p : simulation.smoke) active |= p.life > 0;
            check(!active, "Finished particles and smoke are reclaimed");
        }
        FireworksSimulation a = create("willow"), b = create("willow");
        a.step(Float.NaN); a.step(Float.POSITIVE_INFINITY); a.step(-1);
        check(a.time == 0, "Invalid time cannot corrupt the scene");
        for (int i = 0; i < 240; i++) a.step(1f / 30f);
        for (int i = 0; i < 480; i++) b.step(1f / 60f);
        check(a.explosions == b.explosions && Math.abs(a.time - b.time) < .0001f,
                "Fixed physics steps preserve timing across frame rates");
        a.step(500);
        check(a.time < 8.2f, "Pause or scheduling delays cannot jump minutes ahead");
        System.out.println("Fireworks physics and settings checks passed: " + checks);
    }
}
