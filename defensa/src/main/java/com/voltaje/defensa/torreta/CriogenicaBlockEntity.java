package com.voltaje.defensa.torreta;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Torreta criogénica: casi no hace daño, pero deja a los enemigos muy lentos. Va repartiendo el frío entre todos. */
public class CriogenicaBlockEntity extends TorretaBase {

    public CriogenicaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 60_000, 0);
    }

    @Override
    protected String nombre() {
        return "Torreta criogénica";
    }

    @Override
    protected int radioBase() {
        return 16;
    }

    @Override
    protected int cadencia() {
        return 10;
    }

    @Override
    protected int fePorDisparo() {
        return 150;
    }

    @Override
    protected float danoBase() {
        return 1;
    }

    /** Primero los que todavía no están helados. */
    @Override
    protected double preferencia(LivingEntity e) {
        return super.preferencia(e) + (e.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) ? 100_000 : 0);
    }

    @Override
    protected boolean cambiaDeObjetivo() {
        return true;
    }

    @Override
    protected void disparar(ServerLevel level, LivingEntity e) {
        Danos.golpear(level, e, dano(), getDueno());
        e.clearFire();
        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 3));
        if (e.canFreeze())
            e.setTicksFrozen(Math.min(e.getTicksRequiredToFreeze() + 80, e.getTicksFrozen() + 90));
        Vec3 c = e.getBoundingBox().getCenter();
        level.sendParticles(ParticleTypes.SNOWFLAKE, c.x, c.y, c.z, 10, 0.3, 0.5, 0.3, 0.03);
        level.playSound(null, worldPosition, DefensaRegistro.SON_HIELO.get(), SoundSource.BLOCKS, 0.5f, 0.95f + level.random.nextFloat() * 0.1f);
    }
}
