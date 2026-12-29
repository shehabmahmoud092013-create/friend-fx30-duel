package friendfx;

import friendfx.Model.Mat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;

import static friendfx.Fx.*;

// the big cinematic scenes with real player models
final class Scenes {
    private static final Identifier BRICK = id("textures/brick.png");
    private static final Identifier MAGMA = id("textures/magma.png");
    private static final Identifier DIRT = id("textures/dirt.png");
    private static final float PI = 3.14159f;

    private static Friend me() {
        return Pay.player(Minecraft.getInstance().player.getName().getString());
    }

    private static float span(long t, long from, long to) { // smooth 0 to 1
        float p = clamp((t - from) / (float) (to - from));
        return p * p * (3 - 2 * p);
    }

    private static float jab(long t, long at) { // out and back again
        return Math.max(0, 1 - Math.abs(t - at) / 200f);
    }

    // ---- money avalanche ----
    static void avalanche(GuiGraphics g, Effect e, long t) {
        int w = g.guiWidth(), h = g.guiHeight();
        float s = h / 70f, ground = h * 0.96f, x = w / 2f;
        float gone = clamp((t - 7200) / 900f), fade = clamp((e.end - t) / 400f);
        cue(e, 0, t >= 700, "stop");
        cue(e, 1, t >= 1500, "cash");
        cue(e, 2, t >= 4800, "boom");
        cue(e, 3, t >= 5400, "jackpot");
        float quake = 8 * (jab(t, 4900) + jab(t, 5050)) + (t > 2000 && t < 4800 ? 1.5f : 0);
        float qx = sin(t / 13.0) * quake;
        g.fill(0, 0, w, h, argb(0.6f * fade * clamp(t / 500f), 0x071A0C));
        image(g, "rays", 256, x, h * 0.2f, w * 1.3f, w * 1.3f, t / 2500f, argb(0.35f * fade, 0xFFE070));

        Model back = new Model(), front = new Model();
        for (int i = 0; i < 170; i++) { // 3D bundles of cash, bottom rows land first
            float fall = clamp((t - 1300 - i * 20) / 550f);
            if (fall <= 0) continue;
            int column = i * 7 % 17, row = i / 17;
            float px = (column + 0.5f) * w / 17f + sin(i * 12.9) * 9 + qx;
            float land = h - 6 - row * h * 0.082f + sin(i * 78.2) * 5;
            float py = -40 + (land + 40) * fall * fall + gone * gone * h * 1.3f;
            float spin = (1 - fall) * 6;
            Mat m = Mat.move(px, py, 0).then(Mat.rotX(-0.4f + spin)).then(Mat.rotY(sin(i * 3.7) * 0.8f))
                    .then(Mat.rotZ(sin(i * 5.3) * 0.3f + spin * 0.6f));
            (i % 2 == 0 ? back : front).box(m, -17, -6, -10, 34, 12, 20, BRICK, 32, 16, 0xFFFFFF);
        }
        back.draw(g);

        Model.Pose p = new Model.Pose();
        float look = span(t, 750, 1100), shield = span(t, 1500, 2200), flat = span(t, 4800, 4950);
        p.yaw = sin(t / 500.0) * 0.3f;
        p.headPitch = 0.6f * look - 0.8f * shield + jab(t, 700) * -0.5f;
        p.headYaw = sin(t / 260.0) * 0.6f * look * (1 - shield);
        p.armR = p.armL = 2.6f * shield;
        p.raiseR = p.raiseL = 0.35f * shield;
        p.crouch = 5 * span(t, 2600, 4600);
        p.legR = 0.5f * span(t, 2600, 4600);
        p.legL = -p.legR;
        p.tall = 1 - 0.65f * flat;
        p.wide = 1 + 0.6f * flat;
        if (t > 7700) { // springs back up and celebrates
            float up = back((t - 7700) / 500f);
            p.tall = 0.35f + 0.65f * up;
            p.wide = 1.6f - 0.6f * up;
            p.crouch = 0;
            p.legR = p.legL = 0;
            p.headPitch = 0.3f;
            p.armR = 3.0f;
            p.armL = 3.0f;
            p.raiseR = p.raiseL = -0.45f + sin(t / 60.0) * 0.3f;
        }
        float shiver = t > 2000 && t < 4800 ? sin(t / 17.0) * 2 : 0;
        Friend me = me();
        Model model = new Model();
        model.player(me.info(), x + shiver + qx, ground, s, p);
        model.draw(g);
        front.draw(g);

        for (int i = 0; i < 70; i++) { // coins and bags on top
            float drop = (t - 500 - i * 60) / 800f;
            if (i == 0) drop = (t - 200) / 500f;
            if (drop < 0 || drop > 1.6f) continue;
            float px = i == 0 ? x : (i * 0.618f % 1f) * w;
            float py = -20 + (i == 0 ? ground - 32 * s : h) * drop * drop + (i == 0 && drop > 1 ? (drop - 1) * 200 : 0);
            sprite(g, i % 9 == 4 ? "moneybag" : "coin", px + qx, py, i % 9 == 4 ? 36 : 18, drop * 5 + i, fade);
        }
        float slam = clamp((t - 4400) / 450f); // the giant stack
        if (slam > 0) {
            Model big = new Model();
            float top = -h * 0.4f + (ground - 32 * s * 0.35f - h * 0.1f + h * 0.4f) * slam * slam + gone * gone * h;
            Mat m = Mat.move(x + qx, top, 0).then(Mat.rotX(-0.35f)).then(Mat.rotY(0.35f));
            big.box(m, -w * 0.18f, -h * 0.11f, -w * 0.08f, w * 0.36f, h * 0.22f, w * 0.16f, BRICK, 32, 16, 0xFFFFFF);
            big.draw(g);
        }
        explosion(g, x, ground - 20, t - 4850, false);
        if (t > 5600 && t < 7600) { // a hand pokes out of the pile and waves
            Model hand = new Model();
            float rise = back((t - 5600) / 500f) * (1 - gone);
            hand.arm(me.info(), x + w * 0.3f, h * 0.86f - rise * h * 0.04f, s * 1.3f, sin(t / 130.0) * 0.35f);
            hand.draw(g);
        }
        if (t >= 5200) {
            float a = fade * clamp((t - 5200) / 300f);
            g.fill(0, (int) (h * 0.08f), w, (int) (h * 0.6f), argb(0.65f * a * (1 - span(t, 7700, 8100)), 0x000000));
            bigPay(g, e, "CRUSHED BY MONEY", x + qx, h * 0.22f, t - 5200, a);
        }
    }

    // ---- nuke ----
    static void nuke(GuiGraphics g, Effect e, long t) {
        int w = g.guiWidth(), h = g.guiHeight();
        float s = h / 85f, ground = h * 0.9f, x = w * 0.56f, fade = clamp((e.end - t) / 700f);
        long after = t - 2600;
        cue(e, 0, true, "siren");
        cue(e, 1, t >= 2600, "boom");
        cue(e, 2, t >= 3200, "thunder");
        cue(e, 3, t >= 4200, "cash");
        Model.Pose p = new Model.Pose();
        Model model = new Model();
        if (after < 0) {
            float f = t / 2600f;
            float red = Config.flashes ? Math.max(0, sin(t / 90.0)) : 0.5f;
            g.fill(0, 0, w, h, argb(0.3f, 0x100004));
            g.fill(0, 0, w, h, argb(0.22f * red, 0xFF0000));
            for (int i = -24; i < w; i += 24) {
                int shift = (int) (t / 20 % 24);
                g.fill(i + shift, 0, i + shift + 12, 9, 0xFFFFCC00);
                g.fill(i + 24 - shift, h - 9, i + 36 - shift, h, 0xFFFFCC00);
            }
            text(g, "\u26a0 INCOMING PAYMENT \u26a0", w / 2f, h * 0.1f, 2, 0xFFFF4040);
            int count = Math.max(1, 3 - (int) (t / 870));
            text(g, String.valueOf(count), w * 0.82f, h * 0.3f, 6 * back(t % 870 / 250f), 0xFFFFFFFF);
            float by = -50 + (ground + 30) * f * f;
            for (int i = 1; i < 14; i++) puff(g, x + sin(i + t / 70.0) * 3, by - 20 - i * 11, 10 + i * 2.5f, 0x999999, 0.6f - i * 0.04f);
            glow(g, x, by + h * 0.1f, 50, argb(0.9f, 0xFF8020));
            sprite(g, "nuke", x, by, h * 0.22f, PI, 1);
            p.yaw = 1.2f;
            p.headPitch = 0.8f - 0.7f * f;
            p.armR = 2.4f - 0.8f * f;
            p.lean = 0.2f * f;
            model.player(me().info(), w * 0.2f, ground, s, p);
            model.draw(g);
            return;
        }
        float rise = 1 - (float) Math.pow(1 - clamp(after / 2600f), 3);
        float quake = 10 * clamp(1 - after / 2800f);
        float qx = sin(t / 11.0) * quake, qy = cos(t / 14.0) * quake;
        float cx = x + qx, gy = ground + qy;
        g.fill(0, 0, w, h, argb(0.6f * fade, 0x2A0C00));
        glow(g, cx, gy, w * 1.5f, argb(0.75f * fade, 0xFF6A10));
        image(g, "rays", 256, cx, gy, w * 2f, w * 2f, after / 4000f, argb(0.4f * fade * (1 - rise * 0.6f), 0xFFC060));
        for (int i = 0; i < 3; i++) { // ground shockwaves
            float q = clamp((after - i * 260) / 1300f);
            image(g, "ring", 256, cx, gy, q * w * 2.2f, q * h * 0.4f, 0, argb((1 - q) * fade, 0xFFE0A0));
        }
        float sky = clamp(after / 900f);
        image(g, "ring", 256, cx, gy - h * 0.3f, sky * w * 2.4f, sky * w * 2.4f, 0, argb((1 - sky) * 0.8f, 0xFFFFFF));
        float capY = gy - h * 0.62f * rise, capR = h * 0.28f * rise + 12;
        image(g, "ring", 256, cx, gy - h * 0.25f * rise, capR * 2.6f, capR * 0.6f, 0, argb(0.7f * fade * rise, 0xFFF0D0));
        for (int i = 0; i < 30; i++) { // stem
            float q = i / 29f;
            puff(g, cx + sin(i * 2.1 + t / 180.0) * 7, gy - (gy - capY) * q, capR * (0.6f - 0.25f * q) + 12,
                    i % 3 == 0 ? 0xF76707 : i % 3 == 1 ? 0xC2410C : 0x6E2710, fade);
        }
        for (int i = 0; i < 16; i++) { // dust rolling along the ground
            float side = (i - 7.5f) / 7.5f;
            puff(g, cx + side * w * 0.45f * rise, gy + 4 - Math.abs(sin(i + t / 300.0)) * 10, 34 * rise + 8, 0x7A4A30, 0.9f * fade);
        }
        for (int layer = 0; layer < 4; layer++) { // cap: smoke outside, fire inside
            int color = layer == 0 ? 0x4A1C0C : layer == 1 ? 0xB33A06 : layer == 2 ? 0xF7700E : 0xFFD43B;
            for (int i = 0; i < 18; i++) {
                double a = i * Math.PI / 9 + t / 800.0 * (layer + 1);
                float spread = capR * (1.05f - layer * 0.26f);
                puff(g, cx + cos(a) * spread, capY + sin(a) * spread * 0.42f - layer * 6, capR * (0.82f - layer * 0.14f), color, fade);
            }
        }
        glow(g, cx, capY, capR * 2.2f, argb(0.8f * fade * (1 - rise * 0.5f), 0xFFF3BF));
        float secs = after / 1000f;
        Model debris = new Model();
        for (int i = 0; i < 34; i++) { // chunks of ground thrown everywhere
            float px = cx + cos(i * 2.39996) * (60 + i % 7 * 40) * secs;
            float py = gy - (170 + i % 5 * 60) * secs + 190 * secs * secs;
            if (py > h + 20) continue;
            float size = 6 + i % 4 * 3;
            Mat m = Mat.move(px, py, 0).then(Mat.rotX(secs * 4 + i)).then(Mat.rotY(secs * 3 + i * 2));
            debris.box(m, -size / 2, -size / 2, -size / 2, size, size, size, DIRT, 16, 16, 0xFFFFFF);
        }
        debris.draw(g);
        float blown = clamp(after / 1100f); // you get blown off your feet
        float up = span(t, 7000, 7700);
        p.yaw = 1.2f;
        p.roll = -(blown * 4 * PI + 1.5708f * blown) * (1 - up);
        if (up > 0) p.roll = -1.5708f * (1 - up);
        p.armR = p.armL = after < 1100 ? 1.5f + sin(t / 60.0) * 1.5f : 0;
        p.legR = after < 1100 ? sin(t / 80.0) : 0;
        p.legL = -p.legR;
        p.tint = 0x6A5A52;
        if (t > 8200) {
            p.armR = 2.8f;
            p.raiseR = -0.4f + sin(t / 90.0) * 0.25f;
        }
        float py = ground - sin(blown * PI) * h * 0.4f + 12 * s * blown * (1 - up);
        model.player(me().info(), w * 0.24f - w * 0.06f * blown, py, s, p);
        model.draw(g);
        for (int i = 0; i < 90; i++) { // ash and embers
            float fall = (t * (0.00012f + i % 4 * 0.00003f) + i * 0.618f) % 1f;
            int ax = (int) ((i * 0.7549f % 1f) * w + sin(t / 400.0 + i) * 12), ay = (int) (fall * h);
            g.fill(ax, ay, ax + 2, ay + 2, argb(fade * clamp(after / 1500f), i % 3 == 0 ? 0xFF8020 : 0xB0A8A0));
        }
        float cracks = clamp(after / 150f) * clamp(1 - (after - 2500) / 800f);
        for (int i = 0; i < 9; i++) { // your screen cracks
            float px = w * 0.83f, qy2 = h * 0.24f;
            for (int k = 0; k < 16; k++) {
                float dx = cos(i * 0.7 + sin(k * 3 + i) * 0.7) * 7, dy = sin(i * 0.7 + sin(k * 5 + i) * 0.7) * 7;
                for (int j = 0; j < 8; j++) { // a solid line, not dots
                    int lx = (int) (px + dx * j / 8), ly = (int) (qy2 + dy * j / 8);
                    g.fill(lx, ly, lx + (k < 7 ? 2 : 1), ly + 1, argb(cracks * (1 - k / 20f), 0xFFFFFF));
                }
                px += dx;
                qy2 += dy;
            }
        }
        explosion(g, cx, gy, after, false);
        if (Config.flashes && after < 800) g.fill(0, 0, w, h, argb(0.95f * (1 - after / 800f), 0xFFFFFF));
        if (after >= 1500) {
            g.fill(0, (int) (h * 0.07f), w, (int) (h * 0.56f), argb(0.45f * fade * span(t, 4100, 4500), 0x000000));
        }
        if (after >= 1500) bigPay(g, e, "NUCLEAR PAYMENT", w / 2f, h * 0.2f, after - 1500, fade);
    }

    // ---- you, during the black hole payment ----
    static void dragged(GuiGraphics g, long t, float x, float y) {
        int w = g.guiWidth(), h = g.guiHeight();
        float pull = clamp((t - 2000) / 2900f), k = pull * pull;
        if (pull >= 1) return;
        Model.Pose p = new Model.Pose();
        p.yaw = 1.1f + k * 6;
        p.roll = k * 11;
        p.tall = 1 + k * 1.6f;
        p.wide = 1 - k * 0.6f;
        p.armR = p.armL = pull > 0 ? 1.6f + sin(t / 55.0) * 1.3f : 0;
        p.legR = pull > 0 ? sin(t / 70.0) * 0.9f : 0;
        p.legL = -p.legR;
        p.headPitch = 0.4f;
        float fx = w * 0.16f, fy = h * 0.95f;
        Model model = new Model();
        model.player(me().info(), fx + (x - fx) * k, fy + (y + 10 - fy) * k, h / 85f * (1 - k * 0.85f), p);
        model.draw(g);
    }

    static void celebrate(GuiGraphics g, long after, float fade) {
        if (after < 700 || fade < 0.5f) return;
        int w = g.guiWidth(), h = g.guiHeight();
        float land = clamp((after - 700) / 700f);
        float hop = land < 1 ? 0 : Math.abs(sin(after / 160.0)) * h * 0.06f;
        for (int side = -1; side <= 1; side += 2) {
            Model.Pose p = new Model.Pose();
            p.yaw = -side * 0.5f;
            p.armR = p.armL = 3.0f;
            p.raiseR = p.raiseL = -0.45f + sin(after / 90.0) * 0.3f;
            p.roll = (1 - land) * side * 6;
            Model model = new Model();
            model.player(me().info(), w / 2f + side * w * 0.36f, -40 + (h * 0.95f + 40) * land * land - hop, h / 90f, p);
            model.draw(g);
        }
    }

    // ---- rival duel ----
    private static void impact(GuiGraphics g, float x, float y, long t, long at) {
        long age = t - at;
        if (age < 0 || age > 350) return;
        float q = age / 350f;
        image(g, "ring", 256, x, y, q * 120, q * 120, 0, argb(1 - q, 0xFFFFFF));
        glow(g, x, y, 80 * (1 - q), argb(1, 0xFFF4B0));
        for (int i = 0; i < 14; i++) {
            float d = 8 + q * 60;
            int px = (int) (x + cos(i * 0.449) * d), py = (int) (y + sin(i * 0.449) * d);
            g.fill(px, py, px + 3, py + 3, argb(1 - q, i % 2 == 0 ? 0xFFE060 : 0xFF8030));
        }
    }

    private static void titan(GuiGraphics g, float x, float feet, float s, float arm) {
        Model model = new Model();
        Mat root = Mat.move(x, feet, 0).then(Mat.size(s, s, s)).then(Mat.rotX(-0.18f)).then(Mat.rotY(-0.7f));
        model.box(root, -8, -10, -3, 6, 10, 6, MAGMA, 16, 16, 0xFFFFFF);
        model.box(root, 2, -10, -3, 6, 10, 6, MAGMA, 16, 16, 0xFFFFFF);
        model.box(root, -10, -25, -5, 20, 15, 10, MAGMA, 16, 16, 0xFFFFFF);
        model.box(root, -4, -33, -3, 8, 8, 8, MAGMA, 16, 16, 0xFFFFFF);
        for (int side = -1; side <= 1; side += 2) {
            Mat m = root.then(Mat.move(side * 15, -22, 0)).then(Mat.rotX(arm));
            model.box(m, -3, -3, -3, 6, 20, 6, MAGMA, 16, 16, 0xB0B0B0);
        }
        model.draw(g);
        for (int eye = -2; eye <= 2; eye += 4) glow(g, root.x(eye, -29, 6), root.y(eye, -29, 6), 4 * s, argb(1, 0xFFE040));
    }

    static void duel(GuiGraphics g, Effect e, long t) {
        int w = g.guiWidth(), h = g.guiHeight();
        Friend rival = e.friends.get(0), me = me();
        float s = h / 85f, ground = h * 0.8f, cinema = clamp(t / 500f) * clamp((e.end - t) / 600f);
        cue(e, 0, true, "charge");
        cue(e, 1, t >= 2600, "punch");
        cue(e, 2, t >= 3100, "punch");
        cue(e, 3, t >= 3500, "punch");
        cue(e, 4, t >= 3900, "punch");
        cue(e, 5, t >= 4300, "boom");
        cue(e, 6, t >= 6300, "boom");
        cue(e, 7, t >= 8000, "boom");
        cue(e, 8, t >= 8850, "punch");
        cue(e, 9, t >= 9500, "charge");
        cue(e, 10, t >= 11600, "beam");
        cue(e, 11, t >= 12000, "boom");
        cue(e, 12, t >= 14200, "thunder");
        cue(e, 13, t >= 15600, "jackpot");

        g.fill(0, 0, w, h, argb(0.8f * cinema, 0x0B0718));
        glow(g, w * 0.1f, h * 0.35f, h * 1.4f, argb(0.45f * cinema, 0x2060FF));
        glow(g, w * 0.9f, h * 0.35f, h * 1.4f, argb(0.45f * cinema, 0xFF2818));
        g.fill(0, (int) ground, w, h, argb(cinema, 0x17111F));
        g.fill(0, (int) ground, w, (int) ground + 2, argb(cinema, 0x8060C0));
        for (int i = 0; i < 40; i++) {
            float up = (t * 0.00012f + i * 0.618f) % 1f;
            glow(g, (i * 0.7549f % 1f) * w, ground * (1 - up), 6, argb(cinema * (1 - up), i % 2 == 0 ? 0x80B0FF : 0xFF9060));
        }

        float mx = w * 0.25f, my = ground, rx = w * 0.75f, ry = ground;
        Model.Pose a = new Model.Pose(), b = new Model.Pose();
        a.yaw = 1.15f;
        b.yaw = -1.15f;
        if (t < 2200) { // walk in
            float walk = span(t, 0, 1400);
            mx = -30 + (w * 0.25f + 30) * walk;
            rx = w + 30 - (w * 0.25f + 30) * walk;
            float step = walk < 1 ? sin(t / 110.0) * 0.8f : 0;
            a.legR = b.legR = a.armL = b.armL = step;
            a.legL = b.legL = a.armR = b.armR = -step;
        } else if (t < 5000) { // dash in and trade hits
            float dash = span(t, 2200, 2600), away = span(t, 4350, 4900);
            mx = w * (0.25f + 0.19f * dash - 0.19f * away);
            rx = w * (0.75f - 0.19f * dash + 0.22f * away);
            a.lean = b.lean = -0.25f * dash * (1 - away);
            a.armR = 1.7f * (jab(t, 2600) + jab(t, 3100) + jab(t, 3900));
            b.armR = 1.7f * (jab(t, 2600) + jab(t, 3500));
            a.armL = b.armL = 1.0f * dash * (1 - away);
            a.legR = 1.8f * jab(t, 4300);
            b.headPitch = 0.8f * (jab(t, 3200) + jab(t, 4000));
            a.headPitch = 0.8f * jab(t, 3600);
            b.roll = away * 2 * PI;
            ry = ground - sin(away * PI) * h * 0.2f;
        } else if (t < 7400) { // the rival calls a titan
            mx = w * 0.22f;
            rx = w * 0.66f;
            b.yaw = -0.5f;
            b.armL = 3.0f * span(t, 5000, 5500);
            a.headPitch = 0.45f * span(t, 5800, 6500);
            a.lean = 0.15f;
        } else if (t < 9500) { // jump over the smash and counter
            float jump = clamp((t - 7700) / 900f);
            mx = w * 0.22f - sin(jump * PI) * w * 0.07f;
            my = ground - sin(jump * PI) * h * 0.4f;
            a.roll = jump * 2 * PI;
            rx = w * (0.66f - 0.32f * (span(t, 8500, 8850) - span(t, 9000, 9400)));
            b.armR = 1.7f * jab(t, 8850);
            a.legR = 1.7f * jab(t, 8900);
        } else if (t < 13200) { // charge and fire
            mx = w * 0.2f;
            a.yaw = 1.3f;
            a.armR = a.armL = 1.6f * span(t, 9500, 10000);
            a.lean = -0.15f;
            a.legR = 0.4f;
            a.legL = -0.4f;
            float blown = span(t, 12000, 12900);
            rx = w * (0.66f + 0.5f * blown);
            ry = ground - sin(blown * 1.57) * h * 0.3f;
            b.roll = blown * 5;
            b.armR = b.armL = t < 11600 ? 0.8f : 2.2f;
            if (blown > 0) b.tint = 0xFF9090;
        } else { // the rival strikes back, then both drop
            mx = w * 0.2f;
            rx = w * 0.72f;
            b.tint = 0xC09090;
            b.armR = 3.0f * span(t, 13300, 13900);
            b.lean = 0.12f;
            a.headPitch = 0.6f * span(t, 13500, 14000);
            float struck = span(t, 14200, 14700), drop = span(t, 15100, 15700);
            if (t >= 14200) a.tint = t < 14600 ? 0xB0E0FF : 0x8A8A8A;
            a.roll = -1.5708f * struck;
            my = ground + 12 * s * struck - sin(struck * PI) * h * 0.14f;
            mx -= w * 0.05f * struck;
            b.roll = 1.5708f * drop;
            ry = ground + 12 * s * drop;
        }
        float quake = 6 * (jab(t, 2650) + jab(t, 3150) + jab(t, 3550) + jab(t, 3950) + jab(t, 4350) + jab(t, 6350))
                + 12 * (jab(t, 8100) + jab(t, 12050) + jab(t, 14250)) + (t > 11600 && t < 12600 ? 5 : 0);
        float qx = sin(t / 12.0) * quake, qy = cos(t / 15.0) * quake * 0.6f;

        if (t >= 5200 && t < 12000) {
            float lunge = span(t, 7500, 8000) - span(t, 9000, 9500);
            float arm = 2.8f * span(t, 7300, 7800) * (1 - span(t, 7900, 8050)) + 0.9f * (span(t, 7900, 8050) - span(t, 8600, 9000));
            titan(g, w * 0.83f - w * 0.45f * lunge + qx, ground + (1 - span(t, 5200, 6300)) * h * 0.9f + qy, s * 1.55f, arm);
        }
        Model model = new Model();
        model.player(rival.info(), rx + qx, ry + qy, s, b);
        model.draw(g);
        model.player(me.info(), mx + qx, my + qy, s, a);
        model.draw(g);

        float chest = ground - 20 * s;
        for (long at : new long[]{2600, 3100, 3500, 3900, 4300}) impact(g, (mx + rx) / 2, chest, t, at);
        impact(g, (mx + rx) / 2, chest, t, 8850);
        explosion(g, w * 0.36f, ground, t - 8000, false);
        if (t >= 9800 && t < 12900) { // the cannon
            float ox = mx + 15 * s + qx, oy = ground - 20 * s + qy;
            float charge = span(t, 9800, 11600), life = 1 - clamp((t - 12500) / 400f);
            if (t < 11600) {
                inflow(g, ox, oy, 6 * s * charge, t);
                image(g, "rune", 256, ox, oy, 60 * s * charge * 0.4f, 60 * s * charge, t / 200f, argb(charge, 0xFFD060));
            } else {
                float length = (w - ox) * clamp((t - 11600) / 250f);
                float thick = 9 * s * life * (1 + 0.15f * sin(t / 25.0));
                g.fill((int) ox, (int) (oy - thick), (int) (ox + length), (int) (oy + thick), argb(0.55f * life, 0xFF8010));
                g.fill((int) ox, (int) (oy - thick * 0.65f), (int) (ox + length), (int) (oy + thick * 0.65f), argb(0.8f * life, 0xFFE060));
                g.fill((int) ox, (int) (oy - thick * 0.32f), (int) (ox + length), (int) (oy + thick * 0.32f), argb(life, 0xFFFFFF));
                for (int i = 0; i < 24; i++) {
                    float along = (i / 24f + t / 500f) % 1f;
                    glow(g, ox + along * length, oy + sin(i * 2.6 + t / 60.0) * thick, thick * 1.5f, argb(0.8f * life, 0xFFC040));
                }
            }
            glow(g, ox, oy, (16 + 30 * charge) * s * life, argb(0.9f, 0xFFD060));
            glow(g, ox, oy, (6 + 14 * charge) * s * life, argb(1, 0xFFFFFF));
        }
        if (t >= 12000 && t < 13800) { // the titan shatters
            float secs = (t - 12000) / 1000f;
            Model rocks = new Model();
            for (int i = 0; i < 30; i++) {
                float px = w * 0.83f + (cos(i * 2.39996) * 90 + 110) * secs * (1 + i % 3);
                float py = ground - 30 * s - (80 + i % 6 * 45) * secs + 160 * secs * secs + sin(i * 2.39996) * 25;
                float size = (3 + i % 4 * 2) * s;
                Mat m = Mat.move(px, py, 0).then(Mat.rotX(secs * 5 + i)).then(Mat.rotZ(secs * 4 + i));
                rocks.box(m, -size / 2, -size / 2, -size / 2, size, size, size, MAGMA, 16, 16, 0xFFFFFF);
            }
            rocks.draw(g);
        }
        explosion(g, w * 0.75f, ground - 24 * s, t - 12000, true);
        if (t >= 13400 && t < 14700) g.fill(0, 0, w, h, argb(0.45f * span(t, 13400, 14100), 0x000010));
        if (t >= 14200 && t < 14650) {
            for (int i = -2; i <= 2; i++) bolt(g, mx + i * 9, ground, i + (int) (t / 70), 1 - (t - 14200) / 450f);
            explosion(g, mx, ground, t - 14200, false);
            if (Config.flashes && t < 14400) g.fill(0, 0, w, h, argb(0.7f * (1 - (t - 14200) / 200f), 0xD8F0FF));
        }

        if (t > 900 && t < 2300) text(g, "VS", w / 2f, h * 0.36f, 6 * back((t - 900) / 300f), 0xFFFFD040);
        if (t < 5000) {
            text(g, me.name(), mx, ground + 5, 1.3f, argb(cinema, 0x80B0FF));
            text(g, rival.name(), rx, ground + 5, 1.3f, argb(cinema, 0xFF8070));
        }
        float titleY = h * 0.15f;
        if (t > 5600 && t < 7400) waveText(g, "MAGMA TITAN", w / 2f, titleY, 3, t, 1);
        if (t > 9900 && t < 11800) waveText(g, "SUPERNOVA CANNON", w / 2f, titleY, 3, t, 1);
        if (t > 13400 && t < 14300) text(g, "SKY SPEAR", w / 2f, titleY, 3 * back((t - 13400) / 300f), 0xFF80D8FF);
        if (t > 15600) {
            waveText(g, "DOUBLE K.O.", w / 2f, h * 0.28f, 4 * back((t - 15600) / 400f), t, cinema);
            text(g, "REMATCH?", w / 2f, h * 0.28f + 44, 1.8f, argb(cinema, 0xFFFFFF));
        }
        bars(g, cinema);
    }
}
