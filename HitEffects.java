package com.example.visuals;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class HitEffects {
    public static ActionResult onAttack(PlayerEntity player, World world, Hand hand,
                                        Entity target, @Nullable EntityHitResult hit) {
        if (!VisualsMod.HIT_EFFECTS || !world.isClient) return ActionResult.PASS;

        double cx = target.getX();
        double cy = target.getY() + target.getHeight() / 2.0;
        double cz = target.getZ();
        var rnd = world.random;

        for (int i = 0; i < 18; i++) {
            double vx = (rnd.nextDouble() - 0.5) * 0.5;
            double vy = (rnd.nextDouble() - 0.2) * 0.4;
            double vz = (rnd.nextDouble() - 0.5) * 0.5;
            int color = VisualsMod.rainbow(rnd.nextFloat(), 255) & 0xFFFFFF;

            world.addParticle(new DustParticleEffect(color, 1.4f), cx, cy, cz, vx, vy, vz);
            if (i % 3 == 0) world.addParticle(ParticleTypes.END_ROD, cx, cy, cz, vx * 0.6, vy * 0.6, vz * 0.6);
            if (i % 6 == 0) world.addParticle(ParticleTypes.CRIT, cx, cy, cz, vx, vy + 0.2, vz);
        }
        return ActionResult.PASS;
    }
}
