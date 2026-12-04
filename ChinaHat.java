package com.example.visuals;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.*;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class ChinaHat {
    private static final int SEGMENTS = 40;
    private static final float RADIUS = 0.55f;
    private static final float HEIGHT = 0.3f;

    public static void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        if (p == null || ctx.matrixStack() == null) return;
        if (mc.options.getPerspective().isFirstPerson()) return; // видно только в 3-м лице

        float delta = ctx.tickCounter().getTickDelta(false);
        Vec3d cam = ctx.camera().getPos();
        Matrix4f mat = ctx.matrixStack().peek().getPositionMatrix();

        double px = MathHelper.lerp(delta, p.prevX, p.getX()) - cam.x;
        double py = MathHelper.lerp(delta, p.prevY, p.getY()) - cam.y + p.getHeight() - 0.12;
        double pz = MathHelper.lerp(delta, p.prevZ, p.getZ()) - cam.z;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        // Конус
        BufferBuilder cone = Tessellator.getInstance()
                .begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
        cone.vertex(mat, (float) px, (float) (py + HEIGHT), (float) pz).color(0xCCFFFFFF);
        for (int i = 0; i <= SEGMENTS; i++) {
            double a = Math.PI * 2 * i / SEGMENTS;
            cone.vertex(mat,
                    (float) (px + Math.cos(a) * RADIUS),
                    (float) py,
                    (float) (pz + Math.sin(a) * RADIUS))
                .color(VisualsMod.rainbow(i / (float) SEGMENTS, 150));
        }
        BufferRenderer.drawWithGlobalProgram(cone.end());

        // Яркий ободок
        BufferBuilder rim = Tessellator.getInstance()
                .begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
        for (int i = 0; i <= SEGMENTS; i++) {
            double a = Math.PI * 2 * i / SEGMENTS;
            float cos = (float) Math.cos(a), sin = (float) Math.sin(a);
            int col = VisualsMod.rainbow(i / (float) SEGMENTS, 255);
            rim.vertex(mat, (float) (px + cos * RADIUS), (float) py, (float) (pz + sin * RADIUS)).color(col);
            rim.vertex(mat, (float) (px + cos * (RADIUS - 0.04f)), (float) (py + 0.01f), (float) (pz + sin * (RADIUS - 0.04f))).color(col);
        }
        BufferRenderer.drawWithGlobalProgram(rim.end());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
}
