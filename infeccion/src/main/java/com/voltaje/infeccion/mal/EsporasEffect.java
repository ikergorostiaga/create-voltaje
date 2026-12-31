package com.voltaje.infeccion.mal;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** Dentro de una nube de esporas: la enfermedad sube deprisa. */
public class EsporasEffect extends MobEffect {

    public EsporasEffect() {
        super(MobEffectCategory.HARMFUL, 0x7BB82A);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int dura, int nivel) {
        return dura % 10 == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity e, int nivel) {
        if (!e.level().isClientSide)
            Enfermedad.esporas(e, 1.4f * (nivel + 1));
        return true;
    }
}
