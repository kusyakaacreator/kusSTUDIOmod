package com.example.rainbowmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public final class RayTargets {
    private RayTargets() {}

    public static LivingEntity find(ServerPlayer player, double range) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().scale(range));
        AABB search = player.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1.0);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player.serverLevel(), player, eye, end, search,
                e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator() && e != player);
        return hit != null && hit.getEntity() instanceof LivingEntity target ? target : null;
    }
}
