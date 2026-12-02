package com.example.rainbowmod.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/** Зелёная цифра/скобка «кода», которая медленно поднимается и гаснет. */
public class CodeParticle extends TextureSheetParticle {
    private final SpriteSet sprites;

    protected CodeParticle(ClientLevel level, double x, double y, double z,
                           double xd, double yd, double zd, SpriteSet sprites) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.lifetime = 18 + this.random.nextInt(14);
        this.quadSize = 0.05f + this.random.nextFloat() * 0.03f;
        this.gravity = 0.0f;
        this.hasPhysics = false;
        this.rCol = 0.25f;
        this.gCol = 1.0f;
        this.bCol = 0.4f;
        this.pickSprite(sprites);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public int getLightColor(float partialTick) {
        return 15728880;
    }

    @Override
    public void tick() {
        super.tick();
        this.alpha = 1.0f - ((float) this.age / (float) this.lifetime);
        if (this.age % 4 == 0) {
            this.pickSprite(sprites);
        }
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z, double dx, double dy, double dz) {
            return new CodeParticle(level, x, y, z, dx, dy, dz, sprites);
        }
    }
}
