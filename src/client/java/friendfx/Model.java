package friendfx;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import org.joml.Matrix3x2f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// a small 3D renderer: every side of a box is drawn as a slanted picture
final class Model {
    record Mat(float a, float b, float c, float tx, float d, float e, float f, float ty, float g, float h, float i, float tz) {
        static Mat move(float x, float y, float z) {
            return new Mat(1, 0, 0, x, 0, 1, 0, y, 0, 0, 1, z);
        }

        static Mat size(float x, float y, float z) {
            return new Mat(x, 0, 0, 0, 0, y, 0, 0, 0, 0, z, 0);
        }

        static Mat rotX(float r) {
            float c = Fx.cos(r), s = Fx.sin(r);
            return new Mat(1, 0, 0, 0, 0, c, -s, 0, 0, s, c, 0);
        }

        static Mat rotY(float r) {
            float c = Fx.cos(r), s = Fx.sin(r);
            return new Mat(c, 0, s, 0, 0, 1, 0, 0, -s, 0, c, 0);
        }

        static Mat rotZ(float r) {
            float c = Fx.cos(r), s = Fx.sin(r);
            return new Mat(c, -s, 0, 0, s, c, 0, 0, 0, 0, 1, 0);
        }

        Mat then(Mat o) {
            return new Mat(
                    a * o.a + b * o.d + c * o.g, a * o.b + b * o.e + c * o.h, a * o.c + b * o.f + c * o.i, a * o.tx + b * o.ty + c * o.tz + tx,
                    d * o.a + e * o.d + f * o.g, d * o.b + e * o.e + f * o.h, d * o.c + e * o.f + f * o.i, d * o.tx + e * o.ty + f * o.tz + ty,
                    g * o.a + h * o.d + i * o.g, g * o.b + h * o.e + i * o.h, g * o.c + h * o.f + i * o.i, g * o.tx + h * o.ty + i * o.tz + tz);
        }

        float x(float px, float py, float pz) {
            return a * px + b * py + c * pz + tx;
        }

        float y(float px, float py, float pz) {
            return d * px + e * py + f * pz + ty;
        }

        float z(float px, float py, float pz) {
            return g * px + h * py + i * pz + tz;
        }
    }

    static final class Pose {
        float yaw, roll, lean, headPitch, headYaw, armR, armL, raiseR, raiseL, legR, legL, crouch;
        float wide = 1, tall = 1;
        int tint = 0xFFFFFF;
    }

    private record Face(float depth, Matrix3x2f at, Identifier texture, int u, int v, int w, int h, int tw, int th, int color) {}

    private static final Identifier STEVE = Identifier.fromNamespaceAndPath("minecraft", "textures/entity/player/wide/steve.png");
    private final List<Face> faces = new ArrayList<>();

    void draw(GuiGraphics g) {
        faces.sort(Comparator.comparingDouble(Face::depth));
        for (Face f : faces) {
            g.pose().pushMatrix();
            g.pose().mul(f.at());
            g.blit(RenderPipelines.GUI_TEXTURED, f.texture(), 0, 0, f.u(), f.v(), f.w(), f.h(), f.tw(), f.th(), f.color());
            g.pose().popMatrix();
        }
        faces.clear();
    }

    private void face(Mat m, float ox, float oy, float oz, float ux, float uy, float uz, float vx, float vy, float vz,
                      Identifier texture, int u, int v, int w, int h, int tw, int th, float light, int tint) {
        float x = m.x(ox, oy, oz), y = m.y(ox, oy, oz);
        float ax = m.x(ox + ux, oy + uy, oz + uz) - x, ay = m.y(ox + ux, oy + uy, oz + uz) - y;
        float bx = m.x(ox + vx, oy + vy, oz + vz) - x, by = m.y(ox + vx, oy + vy, oz + vz) - y;
        if (ax * by - ay * bx <= 0.5f) return; // facing away
        float depth = m.z(ox + (ux + vx) / 2, oy + (uy + vy) / 2, oz + (uz + vz) / 2);
        int color = 0xFF000000 | shade(tint >> 16, light) << 16 | shade(tint >> 8, light) << 8 | shade(tint, light);
        faces.add(new Face(depth, new Matrix3x2f(ax / w, ay / w, bx / h, by / h, x, y), texture, u, v, w, h, tw, th, color));
    }

    private static int shade(int channel, float light) {
        return (int) ((channel & 255) * light);
    }

    // a box that shows the same whole picture on every side
    void box(Mat m, float x, float y, float z, float w, float h, float d, Identifier t, int tw, int th, int tint) {
        face(m, x, y, z + d, w, 0, 0, 0, h, 0, t, 0, 0, tw, th, tw, th, 1f, tint);
        face(m, x + w, y, z, -w, 0, 0, 0, h, 0, t, 0, 0, tw, th, tw, th, 0.6f, tint);
        face(m, x, y, z, 0, 0, d, 0, h, 0, t, 0, 0, tw, th, tw, th, 0.75f, tint);
        face(m, x + w, y, z + d, 0, 0, -d, 0, h, 0, t, 0, 0, tw, th, tw, th, 0.75f, tint);
        face(m, x, y, z, w, 0, 0, 0, 0, d, t, 0, 0, tw, th, tw, th, 1f, tint);
        face(m, x, y + h, z + d, w, 0, 0, 0, 0, -d, t, 0, 0, tw, th, tw, th, 0.5f, tint);
    }

    // a box laid out like a Minecraft skin; "grow" makes the outer layer
    private void skinBox(Mat m, float x, float y, float z, int w, int h, int d, float grow, Identifier t, int u, int v, int tint) {
        float x0 = x - grow, y0 = y - grow, z0 = z - grow;
        float W = w + grow * 2, H = h + grow * 2, D = d + grow * 2;
        face(m, x0, y0, z0 + D, W, 0, 0, 0, H, 0, t, u + d, v + d, w, h, 64, 64, 1f, tint);
        face(m, x0 + W, y0, z0, -W, 0, 0, 0, H, 0, t, u + d + w + d, v + d, w, h, 64, 64, 0.65f, tint);
        face(m, x0, y0, z0, 0, 0, D, 0, H, 0, t, u, v + d, d, h, 64, 64, 0.8f, tint);
        face(m, x0 + W, y0, z0 + D, 0, 0, -D, 0, H, 0, t, u + d + w, v + d, d, h, 64, 64, 0.8f, tint);
        face(m, x0, y0, z0, W, 0, 0, 0, 0, D, t, u + d, v, w, d, 64, 64, 1f, tint);
        face(m, x0, y0 + H, z0 + D, W, 0, 0, 0, 0, -D, t, u + d + w, v, w, d, 64, 64, 0.55f, tint);
    }

    private static Identifier skin(PlayerInfo info) {
        if (info == null) return STEVE;
        PlayerSkin skin = info.getSkin();
        return skin.body().texturePath();
    }

    // a whole player with their feet at (x, feet); scale = screen pixels per skin pixel
    void player(PlayerInfo info, float x, float feet, float scale, Pose p) {
        Identifier t = skin(info);
        int arm = info != null && info.getSkin().model() == PlayerModelType.SLIM ? 3 : 4;
        Mat root = Mat.move(x, feet, 0).then(Mat.size(scale * p.wide, scale * p.tall, scale)).then(Mat.rotX(-0.18f))
                .then(Mat.move(0, -16, 0)).then(Mat.rotZ(p.roll)).then(Mat.rotY(p.yaw)).then(Mat.move(0, 16, 0));
        Mat hips = root.then(Mat.move(0, -12 + p.crouch, 0));
        Mat body = hips.then(Mat.rotX(p.lean));
        skinBox(body, -4, -12, -2, 8, 12, 4, 0, t, 16, 16, p.tint);
        skinBox(body, -4, -12, -2, 8, 12, 4, 0.25f, t, 16, 32, p.tint);
        Mat head = body.then(Mat.move(0, -12, 0)).then(Mat.rotY(p.headYaw)).then(Mat.rotX(p.headPitch));
        skinBox(head, -4, -8, -4, 8, 8, 8, 0, t, 0, 0, p.tint);
        skinBox(head, -4, -8, -4, 8, 8, 8, 0.5f, t, 32, 0, p.tint);
        Mat right = body.then(Mat.move(-4 - arm / 2f, -10, 0)).then(Mat.rotZ(p.raiseR)).then(Mat.rotX(p.armR));
        skinBox(right, -arm / 2f, -2, -2, arm, 12, 4, 0, t, 40, 16, p.tint);
        skinBox(right, -arm / 2f, -2, -2, arm, 12, 4, 0.25f, t, 40, 32, p.tint);
        Mat left = body.then(Mat.move(4 + arm / 2f, -10, 0)).then(Mat.rotZ(-p.raiseL)).then(Mat.rotX(p.armL));
        skinBox(left, -arm / 2f, -2, -2, arm, 12, 4, 0, t, 32, 48, p.tint);
        skinBox(left, -arm / 2f, -2, -2, arm, 12, 4, 0.25f, t, 48, 48, p.tint);
        Mat legR = hips.then(Mat.move(-2, 0, 0)).then(Mat.rotX(p.legR));
        skinBox(legR, -2, 0, -2, 4, 12, 4, 0, t, 0, 16, p.tint);
        skinBox(legR, -2, 0, -2, 4, 12, 4, 0.25f, t, 0, 32, p.tint);
        Mat legL = hips.then(Mat.move(2, 0, 0)).then(Mat.rotX(p.legL));
        skinBox(legL, -2, 0, -2, 4, 12, 4, 0, t, 16, 48, p.tint);
        skinBox(legL, -2, 0, -2, 4, 12, 4, 0.25f, t, 0, 48, p.tint);
    }

    // just one arm sticking up, hand on top
    void arm(PlayerInfo info, float x, float y, float scale, float angle) {
        Mat m = Mat.move(x, y, 0).then(Mat.size(scale, scale, scale)).then(Mat.rotX(-0.18f)).then(Mat.rotZ(3.14159f + angle));
        skinBox(m, -2, 0, -2, 4, 12, 4, 0, skin(info), 40, 16, 0xFFFFFF);
        skinBox(m, -2, 0, -2, 4, 12, 4, 0.25f, skin(info), 40, 32, 0xFFFFFF);
    }
}
