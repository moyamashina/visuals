package com.example.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;

public class VisualsMod implements ClientModInitializer {
    // Включай/выключай модули тут
    public static boolean JUMP_CIRCLES = true;
    public static boolean CHINA_HAT    = true;
    public static boolean TRAIL        = true;
    public static boolean HIT_EFFECTS  = true;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(JumpCircles::tick);
        ClientTickEvents.END_CLIENT_TICK.register(Trail::tick);

        WorldRenderEvents.AFTER_TRANSLUCENT.register(ctx -> {
            if (JUMP_CIRCLES) JumpCircles.render(ctx);
            if (CHINA_HAT) ChinaHat.render(ctx);
        });

        AttackEntityCallback.EVENT.register(HitEffects::onAttack);
    }

    /** Плавный радужный цвет. offset — сдвиг по оттенку (0..1). */
    public static int rainbow(float offset, int alpha) {
        float hue = ((System.currentTimeMillis() % 4000L) / 4000f + offset) % 1f;
        int rgb = java.awt.Color.HSBtoRGB(hue, 0.65f, 1f) & 0xFFFFFF;
        return (alpha << 24) | rgb;
    }
}
