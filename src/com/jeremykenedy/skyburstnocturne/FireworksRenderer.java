package com.jeremykenedy.skyburstnocturne;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.os.SystemClock;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Random;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

final class FireworksRenderer implements GLSurfaceView.Renderer {
    private final FireworksOptions options;
    private final FireworksLook look;
    private final FireworksSimulation simulation;
    private final FloatBuffer points = buffer((FireworksSimulation.CAPACITY * 3 + 20) * 8);
    private final FloatBuffer haze = buffer(FireworksSimulation.SMOKE_CAPACITY * 8);
    private final FloatBuffer quad = buffer(8);
    private final float[] pointRange = new float[2];
    private int sky, spark, smoke;
    private int width, height;
    private float aspect;
    private long previous;

    FireworksRenderer(FireworksOptions options, FireworksLook look) {
        this.options = options;
        this.look = look;
        simulation = new FireworksSimulation(options, look, new Random());
        quad.put(new float[] {-1, -1, 1, -1, -1, 1, 1, 1}).position(0);
    }

    private static FloatBuffer buffer(int count) {
        return ByteBuffer.allocateDirect(count * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
    }

    @Override public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        sky = program(SKY_VERTEX, SKY_FRAGMENT);
        spark = program(PARTICLE_VERTEX, SPARK_FRAGMENT);
        smoke = program(PARTICLE_VERTEX, SMOKE_FRAGMENT);
        GLES20.glGetFloatv(GLES20.GL_ALIASED_POINT_SIZE_RANGE, pointRange, 0);
        GLES20.glDisable(GLES20.GL_DEPTH_TEST);
        previous = 0;
    }

    @Override public void onSurfaceChanged(GL10 gl, int width, int height) {
        this.width = width;
        this.height = height;
        aspect = (float) width / height;
        GLES20.glViewport(0, 0, width, height);
    }

    @Override public void onDrawFrame(GL10 gl) {
        if (width <= 0 || height <= 0) return;
        long now = SystemClock.uptimeMillis();
        simulation.step(previous == 0 ? 1f / look.fps : Math.min(.1f, (now - previous) / 1000f));
        previous = now;
        GLES20.glDisable(GLES20.GL_BLEND);
        drawSky();
        smokeBuffer();
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        drawParticles(smoke, haze);
        sparkBuffer();
        GLES20.glBlendFunc(GLES20.GL_ONE, GLES20.GL_ONE);
        drawParticles(spark, points);
        GLES20.glDisable(GLES20.GL_BLEND);
    }

    private void drawSky() {
        GLES20.glUseProgram(sky);
        uniform(sky, "time", simulation.time);
        uniform(sky, "aspect", aspect);
        uniform(sky, "backdrop", look.backdrop);
        uniform(sky, "reflections", look.reflections);
        uniform(sky, "density", options.stars / 160f);
        uniform(sky, "brightness", options.brightness);
        GLES20.glUniform4fv(GLES20.glGetUniformLocation(sky, "lights"), 8, simulation.lights, 0);
        GLES20.glUniform3fv(GLES20.glGetUniformLocation(sky, "colors"), 8, simulation.lightColors, 0);
        int position = GLES20.glGetAttribLocation(sky, "position");
        quad.position(0);
        GLES20.glEnableVertexAttribArray(position);
        GLES20.glVertexAttribPointer(position, 2, GLES20.GL_FLOAT, false, 0, quad);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
        GLES20.glDisableVertexAttribArray(position);
    }

    private void sparkBuffer() {
        points.clear();
        for (FireworksSimulation.Particle p : simulation.particles) {
            if (p.life <= 0) continue;
            float fraction = p.age / p.life;
            float fade = (float) Math.pow(1 - fraction, .65f) * options.brightness;
            float flicker = .8f + .2f * (float) Math.sin(p.twinkle + p.age * 27);
            float warmth = Math.max(0, fraction - .55f) * 1.1f;
            float r = p.r + (1 - p.r) * warmth;
            float g = p.g + (.4f - p.g) * warmth;
            float b = p.b * (1 - warmth);
            float hot = Math.max(0, 1 - p.age * 3) * .7f;
            r += (1 - r) * hot; g += (1 - g) * hot; b += (1 - b) * hot;
            int count = 3;
            float duration = Math.min(p.age, look.trail);
            for (int i = 0; i < count; i++) {
                float head = duration * i / count;
                float tail = duration * (i + 1) / count;
                float strength = fade * flicker * (1 - .72f * i / count);
                streak(p, head, tail, (1.2f + p.size * .8f) * look.bloom,
                        r * strength, g * strength, b * strength, i == 0);
            }
        }
        for (FireworksSimulation.Shell s : simulation.shells) if (s.fuse > 0) {
            put(points, s.x, s.y, s.z, 8 * look.bloom, 1, .83f, .46f, 1);
        }
        for (int i = 0; i < 8; i++) {
            float flash = simulation.lights[i * 4 + 3];
            if (flash > .9f) {
                put(points, simulation.lights[i * 4], simulation.lights[i * 4 + 1], simulation.lights[i * 4 + 2],
                        64 * look.bloom, flash * .18f, flash * .16f, flash * .13f, 1);
            }
        }
        points.flip();
    }

    private void streak(FireworksSimulation.Particle p, float head, float tail, float thickness,
            float r, float g, float b, boolean core) {
        if (points.remaining() < 8) return;
        float hz = p.z - p.vz * head, tz = p.z - p.vz * tail;
        float hd = 3.5f / (3.5f + hz), td = 3.5f / (3.5f + tz);
        float hx = (p.x - p.vx * head) * hd / aspect;
        float hy = (p.y - p.vy * head - .5f * look.gravity * head * head) * hd;
        float tx = (p.x - p.vx * tail) * td / aspect;
        float ty = (p.y - p.vy * tail - .5f * look.gravity * tail * tail) * td;
        float dx = (hx - tx) * width * .5f, dy = (hy - ty) * height * .5f;
        float radius = thickness * height / 720f;
        float size = Math.min(pointRange[1], (float) Math.sqrt(dx * dx + dy * dy) + radius * 6);
        float angle = (float) Math.atan2(-dy, dx);
        points.put((hx + tx) * .5f).put((hy + ty) * .5f).put(angle).put(Math.max(1, size));
        points.put(r).put(g).put(b).put((core ? 1 : -1) * Math.min(.9f, radius / Math.max(1, size)));
    }

    private void smokeBuffer() {
        haze.clear();
        if (look.smoke > 0) for (FireworksSimulation.Smoke p : simulation.smoke) {
            if (p.life <= 0) continue;
            float light = (float) Math.exp(-p.age * .9f);
            float alpha = Math.min(1, p.age * 3) * (1 - p.age / p.life) * look.smoke * .28f;
            float r = .035f + p.r * light * .18f;
            float g = .04f + p.g * light * .18f;
            float b = .065f + p.b * light * .18f;
            for (int i = 0; i < 8; i++) {
                float dx = p.x - simulation.lights[i * 4], dy = p.y - simulation.lights[i * 4 + 1];
                float intensity = simulation.lights[i * 4 + 3] * .035f / (.08f + dx * dx + dy * dy);
                r += simulation.lightColors[i * 3] * intensity;
                g += simulation.lightColors[i * 3 + 1] * intensity;
                b += simulation.lightColors[i * 3 + 2] * intensity;
            }
            put(haze, p.x, p.y, p.z, p.size * 720f, r, g, b, alpha);
        }
        haze.flip();
    }

    private void put(FloatBuffer data, float x, float y, float z, float size,
            float r, float g, float b, float alpha) {
        if (data.remaining() < 8) return;
        float depth = 3.5f / (3.5f + z);
        data.put(x * depth / aspect).put(y * depth).put(0);
        data.put(Math.min(pointRange[1], Math.max(1, size * depth * height / 720f)));
        data.put(r).put(g).put(b).put(alpha);
    }

    private void drawParticles(int program, FloatBuffer data) {
        if (!data.hasRemaining()) return;
        GLES20.glUseProgram(program);
        uniform(program, "time", simulation.time);
        int position = GLES20.glGetAttribLocation(program, "position");
        int color = GLES20.glGetAttribLocation(program, "color");
        GLES20.glEnableVertexAttribArray(position);
        GLES20.glEnableVertexAttribArray(color);
        data.position(0);
        GLES20.glVertexAttribPointer(position, 4, GLES20.GL_FLOAT, false, 32, data);
        data.position(4);
        GLES20.glVertexAttribPointer(color, 4, GLES20.GL_FLOAT, false, 32, data);
        GLES20.glDrawArrays(GLES20.GL_POINTS, 0, data.limit() / 8);
        GLES20.glDisableVertexAttribArray(position);
        GLES20.glDisableVertexAttribArray(color);
        data.position(0);
    }

    private static void uniform(int program, String name, float value) {
        GLES20.glUniform1f(GLES20.glGetUniformLocation(program, name), value);
    }

    private static int shader(int type, String source) {
        int id = GLES20.glCreateShader(type);
        GLES20.glShaderSource(id, source);
        GLES20.glCompileShader(id);
        int[] status = new int[1];
        GLES20.glGetShaderiv(id, GLES20.GL_COMPILE_STATUS, status, 0);
        if (status[0] == 0) throw new IllegalStateException("Fireworks shader: " + GLES20.glGetShaderInfoLog(id));
        return id;
    }

    private static int program(String vertex, String fragment) {
        int v = shader(GLES20.GL_VERTEX_SHADER, vertex), f = shader(GLES20.GL_FRAGMENT_SHADER, fragment);
        int program = GLES20.glCreateProgram();
        GLES20.glAttachShader(program, v);
        GLES20.glAttachShader(program, f);
        GLES20.glLinkProgram(program);
        GLES20.glDeleteShader(v);
        GLES20.glDeleteShader(f);
        int[] status = new int[1];
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, status, 0);
        if (status[0] == 0) throw new IllegalStateException("Fireworks program: " + GLES20.glGetProgramInfoLog(program));
        return program;
    }

    private static final String SKY_VERTEX =
            "attribute vec2 position; varying vec2 uv; void main(){uv=position;gl_Position=vec4(position,0.,1.);}";
    private static final String PARTICLE_VERTEX =
            "attribute vec4 position,color;varying vec4 tint;varying float angle;void main(){gl_Position=vec4(position.xy,0.,1.);"
            + "gl_PointSize=position.w;tint=color;angle=position.z;}";
    private static final String SPARK_FRAGMENT =
            "precision mediump float;varying vec4 tint;varying float angle;void main(){vec2 uv=gl_PointCoord*2.-1.;"
            + "if(abs(tint.a)>.95){float r=dot(uv,uv);gl_FragColor=vec4(tint.rgb*(exp(-r*5.)*.55+exp(-r*44.)*1.8),1.);return;}"
            + "vec2 p=vec2(dot(uv,vec2(cos(angle),sin(angle))),dot(uv,vec2(-sin(angle),cos(angle))));"
            + "float w=max(.008,abs(tint.a));float across=p.y/w;float end=max(.0,1.-3.*w);"
            + "float along=1.-smoothstep(end,end+2.*w,abs(p.x));"
            + "float streak=exp(-across*across*1.7)*along;float glow=exp(-across*across*.16)*along*.16;"
            + "float core=exp(-((p.x-end)/w)*((p.x-end)/w)*3.-across*across*3.)*step(0.,tint.a);"
            + "vec3 light=tint.rgb*(streak*1.8+glow)+mix(tint.rgb,vec3(1.),.68)*core*max(tint.r,max(tint.g,tint.b))*.85;"
            + "gl_FragColor=vec4(light,1.);}";
    private static final String NOISE =
            "float hash(vec2 p){return fract(sin(dot(p,vec2(127.1,311.7)))*43758.5453);}"
            + "float noise(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.-2.*f);return mix(mix(hash(i),hash(i+vec2(1.,0.)),f.x),"
            + "mix(hash(i+vec2(0.,1.)),hash(i+1.),f.x),f.y);}"
            + "float fbm(vec2 p){return noise(p)*.55+noise(p*2.03)*.28+noise(p*4.1)*.12+noise(p*8.2)*.05;}";
    private static final String SMOKE_FRAGMENT =
            "precision highp float;varying vec4 tint;uniform float time;" + NOISE
            + "void main(){vec2 p=gl_PointCoord*2.-1.;float r=dot(p,p);float n=fbm(p*3.+vec2(time*.08,time*.05));"
            + "float alpha=(1.-smoothstep(.05,1.,r))*(0.15+n*.85)*tint.a;"
            + "gl_FragColor=vec4(tint.rgb*(.65+.6*n),alpha);}";
    private static final String SKY_FRAGMENT =
            "precision highp float;varying vec2 uv;uniform float time,aspect,backdrop,reflections,density,brightness;"
            + "uniform vec4 lights[8];uniform vec3 colors[8];" + NOISE
            + "void main(){vec2 p=vec2(uv.x*aspect,uv.y);"
            + "vec3 col=mix(vec3(.009,.016,.033),vec3(.025,.048,.083),pow(max(0.,1.-uv.y)*.5,2.));"
            + "vec2 star=(p+vec2(sin(time*.008)*.012,cos(time*.006)*.009))*vec2(90.,65.);vec2 cell=floor(star);float h=hash(cell);"
            + "float st=exp(-dot(fract(star)-.5,fract(star)-.5)*85.);"
            + "if(h>1.-density*.008)col+=vec3(.65,.76,1.)*st*(.6+.3*sin(time*.4+h*80.));"
            + "float drift=sin(time*.018)*.004;float ridge=-.66+fbm(vec2((p.x+drift)*2.,12.))* .14;"
            + "float horizon=backdrop>1.5?-.74:-.68;float land=(1.-smoothstep(ridge-.002,ridge+.002,p.y));"
            + "if(backdrop>.5)col=mix(col,vec3(.013,.022,.035),land);"
            + "if(backdrop>.5&&p.y<horizon){float d=horizon-p.y;"
            + "float ripple=sin(p.x*165.+sin(d*55.+time*.8)*3.+time)*sin(d*205.-time*1.4);"
            + "col=vec3(.009,.022,.039)+vec3(.008,.016,.025)*(.5+.5*ripple);"
            + "for(int i=0;i<8;i++){vec4 l=lights[i];float x=l.x*3.5/(3.5+l.z);"
            + "float spread=.025+d*.12;float wav=sin(d*180.-time*2.3)*.018+sin(d*79.+time)*.025;"
            + "float a=exp(-abs(p.x-x+wav)/spread)*(.28+.72*pow(.5+.5*ripple,3.));"
            + "col+=colors[i]*l.w*a*.58*reflections*(1.-d*.5);}}"
            + "else{for(int i=0;i<8;i++){vec4 l=lights[i];vec2 q=p-l.xy*3.5/(3.5+l.z);"
            + "col+=colors[i]*l.w*.025*exp(-dot(q,q)*2.);}}"
            + "float vignette=1.-.18*dot(uv,uv);col*=vignette*brightness;"
            + "col+=(hash(gl_FragCoord.xy+fract(time))-.5)/255.;gl_FragColor=vec4(max(vec3(0.),col),1.);}";
}
