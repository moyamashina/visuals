package com.example.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;

public class Trail {
    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (!VisualsMod.TRAIL || p == null || mc.world == null) return;

        Vec3d v = p.getVelocity();
        if (v.horizontalLengthSquared() < 0.0004 && Math.abs(v.y) < 0.05) return;

        int color = VisualsMod.rainbow(0f, 255) & 0xFFFFFF;
        var rnd = mc.world.random;

        for (int i = 0; i < 3; i++) {
            double ox = (rnd.nextDouble() - 0.5) * 0.4;
            double oy = rnd.nextDouble() * p.getHeight();
            double oz = (rnd.nextDouble() - 0.5) * 0.4;
            mc.world.addParticle(new DustParticleEffect(color, 1.1f),
                    p.getX() + ox, p.getY() + oy, p.getZ() + oz, 0, 0, 0);
        }
        if (rnd.nextInt(4) == 0) {
            mc.world.addParticle(ParticleTypes.END_ROD,
                    p.getX(), p.getY() + 0.1, p.getZ(), 0, 0.01, 0);
        }
    }
}
