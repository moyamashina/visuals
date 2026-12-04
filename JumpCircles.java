package com.example.visuals;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.*;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public class JumpCircles {
    private record Circle(Vec3d pos, long start) {}

    private static final List<Circle> CIRCLES = new ArrayList<>();
    private static final long DURATION = 1200;
    private static final float MAX_RADIUS = 1.6f;
    private static final int SEGMENTS = 48;
    private static boolean wasOnGround = true;

    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null) { CIRCLES.clear(); return; }

        if (wasOnGround && !p.isOnGround() && p.getVelocity().y > 0) {
            CIRCLES.add(new Circle(p.getPos(), System.currentTimeMillis()));
        }
        wasOnGround = p.isOnGround();
        long now = System.currentTimeMillis();
        CIRCLES.removeIf(c -> now - c.start > DURATION);
    }

    public static void render(WorldRenderContext ctx) {
        if (CIRCLES.isEmpty() || ctx.matrixStack() == null) return;

        Vec3d cam = ctx.camera().getPos();
        Matrix4f mat = ctx.matrixStack().peek().getPositionMatrix();
        long now = System.currentTimeMillis();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        for (Circle c : CIRCLES) {
            float t = (now - c.start) / (float) DURATION;      // 0..1
            float ease = 1f - (1f - t) * (1f - t);              // easeOutQuad
            float radius = 0.2f + ease * MAX_RADIUS;
            float width = 0.18f + 0.1f * t;
            int alpha = (int) (200 * (1f - t));

            BufferBuilder buf = Tessellator.getInstance()
                    .begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);

            float x = (float) (c.pos.x - cam.x);
            float y = (float) (c.pos.y - cam.y) + 0.02f;
            float z = (float) (c.pos.z - cam.z);

            for (int i = 0; i <= SEGMENTS; i++) {
                double a = Math.PI * 2 * i / SEGMENTS;
                float cos = (float) Math.cos(a), sin = (float) Math.sin(a);
                int col = VisualsMod.rainbow(i / (float) SEGMENTS, alpha);
                int colInner = (col & 0x00FFFFFF) | ((alpha / 5) << 24);

                buf.vertex(mat, x + cos * radius, y, z + sin * radius).color(col);
                buf.vertex(mat, x + cos * (radius - width), y, z + sin * (radius - width)).color(colInner);
            }
            BufferRenderer.drawWithGlobalProgram(buf.end());
        }

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
}
