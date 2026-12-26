package com.voltaje.espacio.europa;

import com.voltaje.espacio.oxigeno.Oxigeno;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

/** Una medusa de luz: va a su aire, dando impulsos. No ataca, pero tocarla sin traje pica. */
public class MedusaEntity extends Squid {

    public MedusaEntity(EntityType<? extends MedusaEntity> tipo, Level level) {
        super(tipo, level);
    }

    public static boolean puedeSalir(EntityType<? extends Mob> tipo, LevelAccessor level, MobSpawnType por, BlockPos pos, RandomSource r) {
        return level.getFluidState(pos).is(FluidTags.WATER) && level.getFluidState(pos.above()).is(FluidTags.WATER);
    }

    @Override
    protected ParticleOptions getInkParticle() {
        return ParticleTypes.GLOW;
    }

    @Override
    public void playerTouch(Player p) {
        super.playerTouch(p);
        if (!level().isClientSide && isAlive() && !Oxigeno.trajeEntero(p) && !(p.getVehicle() instanceof BatiscafoEntity) && p.hurt(damageSources().sting(this), 3))
            p.addEffect(new MobEffectInstance(MobEffects.POISON, 80), this);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance e) {
        return !e.is(MobEffects.POISON) && super.canBeAffected(e);
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return d > 96 * 96;
    }

    @Override
    protected void doPush(net.minecraft.world.entity.Entity e) {
        if (!(e instanceof LivingEntity))
            super.doPush(e);
    }

    @Override
    public float getLightLevelDependentMagicValue() {
        return 1;
    }
}
