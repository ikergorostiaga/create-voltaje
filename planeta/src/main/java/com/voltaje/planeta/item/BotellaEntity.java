package com.voltaje.planeta.item;

import com.voltaje.planeta.LogrosPlaneta;
import com.voltaje.planeta.PlanetaItems;
import com.voltaje.planeta.desastre.TornadoEntity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class BotellaEntity extends ThrowableItemProjectile {

    public BotellaEntity(EntityType<? extends BotellaEntity> t, Level l) {
        super(t, l);
    }

    public BotellaEntity(EntityType<? extends BotellaEntity> t, LivingEntity quien, Level l) {
        super(t, quien, l);
    }

    @Override
    protected Item getDefaultItem() {
        return PlanetaItems.TORNADO.get();
    }

    @Override
    protected void onHit(HitResult h) {
        super.onHit(h);
        if (!(level() instanceof ServerLevel l))
            return;
        Vec3 d = getDeltaMovement(), p = h.getLocation();
        playSound(SoundEvents.GLASS_BREAK, 1, 0.8f);
        TornadoEntity.soltar(l, p.subtract(d.normalize().scale(0.3)), Math.atan2(d.z, d.x), getOwner());
        if (getOwner() instanceof ServerPlayer q)
            LogrosPlaneta.dar(q, "embotellado");
        discard();
    }
}
