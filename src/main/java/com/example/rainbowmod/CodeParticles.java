package com.example.rainbowmod;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Создаёт частицы-«код» рядом с предметом в руке (только на клиенте). */
public final class CodeParticles {
    private CodeParticles() {}

    public static void emit(Level level, Entity entity, boolean selected) {
        if (!level.isClientSide() || !selected || !(entity instanceof Player player)) return;
        RandomSource r = level.random;
        if (r.nextInt(2) != 0) return;

        Vec3 look = player.getLookAngle();
        Vec3 right = new Vec3(-look.z, 0, look.x).normalize();
        Vec3 base = player.getEyePosition().add(look.scale(0.7)).add(right.scale(0.35)).add(0, -0.45, 0);

        double x = base.x + (r.nextDouble() - 0.5) * 0.7;
        double y = base.y + (r.nextDouble() - 0.5) * 0.7;
        double z = base.z + (r.nextDouble() - 0.5) * 0.7;
        level.addParticle(RainbowMod.CODE_PARTICLE.get(), x, y, z,
                (r.nextDouble() - 0.5) * 0.01, 0.03 + r.nextDouble() * 0.02, (r.nextDouble() - 0.5) * 0.01);
    }
}
