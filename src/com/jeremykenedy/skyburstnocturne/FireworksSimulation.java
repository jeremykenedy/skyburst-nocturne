package com.jeremykenedy.skyburstnocturne;

import java.util.Random;

/** Fixed capacity simulation. Distances and velocities are independent of screen resolution. */
final class FireworksSimulation {
    static final int CAPACITY = 4096, SMOKE_CAPACITY = 96;
    final Particle[] particles = new Particle[CAPACITY];
    final Smoke[] smoke = new Smoke[SMOKE_CAPACITY];
    final Shell[] shells = new Shell[12];
    final float[] lights = new float[32], lightColors = new float[24];
    final FireworksOptions options;
    final FireworksLook look;
    private final Random random;
    private int particleCursor, smokeCursor, lightCursor;
    float time, nextLaunch = .15f;
    int launches, explosions, crackles;
    private int salvo;

    static final class Particle {
        float x, y, z, vx, vy, vz, age, life, size, drag, r, g, b, twinkle;
        boolean crackle;
    }

    static final class Smoke {
        float x, y, z, age, life, size, spin, r, g, b;
    }

    static final class Shell {
        float x, y, z, vx, vy, fuse, age;
        int type;
        float r, g, b;
    }

    FireworksSimulation(FireworksOptions options, FireworksLook look, Random random) {
        this.options = options;
        this.look = look;
        this.random = random;
        for (int i = 0; i < particles.length; i++) particles[i] = new Particle();
        for (int i = 0; i < smoke.length; i++) smoke[i] = new Smoke();
        for (int i = 0; i < shells.length; i++) shells[i] = new Shell();
    }

    void step(float elapsed) {
        if ((Float.isNaN(elapsed) || Float.isInfinite(elapsed)) || elapsed <= 0) return;
        float remaining = Math.min(.1f, elapsed) * options.speed;
        while (remaining > .0001f) {
            float dt = Math.min(remaining, 1f / 60f);
            update(dt);
            remaining -= dt;
        }
    }

    private void update(float dt) {
        time += dt;
        float wind = look.wind;
        if (Math.abs(wind - .014f) < .0001f) wind *= (float) Math.sin(time * .21f);
        for (int i = 0; i < 8; i++) lights[i * 4 + 3] *= (float) Math.exp(-dt * .9f);
        for (Particle p : particles) {
            if (p.life <= 0) continue;
            p.age += dt;
            if (p.age >= p.life) {
                p.life = 0;
                if (p.crackle) crackle(p);
                continue;
            }
            float drag = (float) Math.exp(-p.drag * dt);
            p.vx = p.vx * drag + wind * dt;
            p.vy = p.vy * drag - look.gravity * dt;
            p.vz *= drag;
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.z += p.vz * dt;
        }
        for (Smoke p : smoke) {
            if (p.life <= 0) continue;
            p.age += dt;
            if (p.age >= p.life) { p.life = 0; continue; }
            p.x += wind * dt * 1.6f;
            p.y += .013f * dt;
            p.size += dt * .022f;
        }
        for (Shell s : shells) {
            if (s.fuse <= 0) continue;
            s.age += dt;
            s.x += s.vx * dt;
            s.vy -= .48f * dt;
            s.y += s.vy * dt;
            if (s.age >= s.fuse) {
                s.fuse = 0;
                explode(s);
            } else {
                Particle ember = particle(s.x, s.y, s.z, -s.vx * .1f + jitter(.016f), -.09f, jitter(.02f));
                ember.life = .35f + random.nextFloat() * .4f;
                ember.size = .65f;
                ember.r = 1;
                ember.g = .57f;
                ember.b = .14f;
                ember.drag = 1.2f;
            }
        }
        if (time >= nextLaunch) {
            launch();
            if (look.show == 2 || (look.show == 1 && random.nextFloat() < .2f)) {
                if (salvo < 2) {
                    nextLaunch = time + .18f + random.nextFloat() * .13f;
                    salvo++;
                    return;
                }
            }
            salvo = 0;
            nextLaunch = time + (look.show == 0 ? 1.8f : .48f + random.nextFloat() * .65f) / options.rate;
        }
    }

    private float jitter(float scale) { return (random.nextFloat() * 2 - 1) * scale; }

    private void launch() {
        for (Shell s : shells) if (s.fuse <= 0) {
            s.x = jitter(1.1f);
            s.y = -.68f;
            s.z = jitter(.8f);
            s.vx = jitter(.09f);
            s.vy = 1.12f + random.nextFloat() * .16f;
            s.fuse = 1.1f + random.nextFloat() * .45f;
            s.age = 0;
            s.type = look.shell < 0 ? random.nextInt(6) : look.shell;
            float hue = random.nextFloat();
            if (options.palette == 1) hue *= .14f;
            else if (options.palette == 2) hue = .29f + hue * .55f;
            else hue = hue < .33f ? .12f : hue < .66f ? .53f : .76f;
            color(s, hue);
            launches++;
            return;
        }
    }

    private static void color(Shell s, float hue) {
        float h = hue * 6;
        float x = 1 - Math.abs(h % 2 - 1);
        int part = (int) h % 6;
        s.r = part == 0 || part == 5 ? 1 : part == 1 || part == 4 ? x : .07f;
        s.g = part == 1 || part == 2 ? 1 : part == 0 || part == 3 ? x : .07f;
        s.b = part == 3 || part == 4 ? 1 : part == 2 || part == 5 ? x : .07f;
    }

    private void explode(Shell s) {
        explosions++;
        int count = look.sparks;
        if (s.type == 4) count = count * 3 / 4;
        float speed = (.34f + random.nextFloat() * .16f) * options.size;
        float tilt = jitter(.7f);
        for (int i = 0; i < count; i++) {
            float a = (float) (Math.PI * 2 * i / count) + jitter(.07f);
            float vertical = random.nextFloat() * 2 - 1;
            float ring = (float) Math.sqrt(1 - vertical * vertical);
            float vx = (float) Math.cos(a) * ring;
            float vy = vertical;
            float vz = (float) Math.sin(a) * ring;
            float radial = .75f + random.nextFloat() * .25f;
            if (s.type == 0) radial = .35f + random.nextFloat() * .65f;
            if (s.type == 2) radial = .65f + random.nextFloat() * .4f;
            if (s.type == 3) {
                a = (float) (Math.PI * 2 * (i % 9) / 9) + jitter(.035f);
                vx = (float) Math.cos(a) * .6f;
                vz = (float) Math.sin(a) * .55f;
                vy = .22f + random.nextFloat() * .8f;
            }
            if (s.type == 4) {
                vx = (float) Math.cos(a);
                vy = (float) Math.sin(a) * (float) Math.cos(tilt);
                vz = (float) Math.sin(a) * (float) Math.sin(tilt);
                radial = .95f + jitter(.025f);
            }
            Particle p = particle(s.x, s.y, s.z, vx * speed * radial, vy * speed * radial, vz * speed * radial);
            p.life = (s.type == 2 ? 4.4f : s.type == 1 ? 3.2f : 2.3f) * (.8f + random.nextFloat() * .4f);
            p.drag = s.type == 2 ? .24f : .55f;
            p.size = .5f + random.nextFloat() * .9f;
            p.crackle = s.type == 5 && i % 3 == 0;
            if (s.type == 2 || s.type == 3) {
                p.r = 1;
                p.g = .58f + random.nextFloat() * .25f;
                p.b = .14f;
            } else {
                p.r = s.r;
                p.g = s.g;
                p.b = s.b;
            }
        }
        int light = lightCursor++ % 8;
        lights[light * 4] = s.x;
        lights[light * 4 + 1] = s.y;
        lights[light * 4 + 2] = s.z;
        lights[light * 4 + 3] = options.brightness * 1.3f;
        lightColors[light * 3] = s.r;
        lightColors[light * 3 + 1] = s.g;
        lightColors[light * 3 + 2] = s.b;
        if (look.smoke > 0) for (int i = 0; i < 9; i++) {
            Smoke p = smoke[smokeCursor++ % SMOKE_CAPACITY];
            p.x = s.x + jitter(.12f);
            p.y = s.y + jitter(.10f);
            p.z = s.z + jitter(.12f);
            p.age = 0;
            p.life = 5 + random.nextFloat() * 4;
            p.size = .07f + random.nextFloat() * .09f;
            p.spin = random.nextFloat() * 6.28f;
            p.r = s.r;
            p.g = s.g;
            p.b = s.b;
        }
    }

    private Particle particle(float x, float y, float z, float vx, float vy, float vz) {
        Particle p = particles[particleCursor++ % CAPACITY];
        p.x = x; p.y = y; p.z = z;
        p.vx = vx; p.vy = vy; p.vz = vz;
        p.age = 0; p.life = 1; p.size = 1; p.drag = .5f;
        p.twinkle = random.nextFloat() * 15;
        p.crackle = false;
        return p;
    }

    private void crackle(Particle parent) {
        crackles++;
        float x = parent.x, y = parent.y, z = parent.z;
        for (int i = 0; i < 4; i++) {
            Particle p = particle(x, y, z, jitter(.08f), jitter(.08f), jitter(.08f));
            p.life = .3f + random.nextFloat() * .3f;
            p.size = .65f;
            p.r = 1; p.g = .75f; p.b = .3f;
            p.drag = .8f;
        }
    }
}
