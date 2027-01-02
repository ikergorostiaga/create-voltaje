package com.voltaje.enjambre.base;

import com.voltaje.enjambre.EnjambreRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** El tentáculo: cae sobre lo que se acerca y lo manda por los aires, con todos los que tenga al lado. */
public class TentaculoBlockEntity extends DefensaBlockEntity {

    public TentaculoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public int alcance() {
        return 6 + nivel;
    }

    @Override
    public int dura() {
        return 26;
    }

    @Override
    protected int daEn() {
        return 14;
    }

    @Override
    protected int espera() {
        return 8;
    }

    @Override
    public float masaPorGolpe() {
        return 1;
    }

    @Override
    public float dano() {
        return 8 + 4 * nivel;
    }

    @Override
    protected Vec3 boca() {
        return worldPosition.getBottomCenter().add(0, 2.6, 0);
    }

    @Override
    protected void golpear(ServerLevel l, LivingEntity v) {
        Vec3 de = worldPosition.getCenter();
        for (LivingEntity x : l.getEntitiesOfClass(LivingEntity.class, v.getBoundingBox().inflate(1.6, 1, 1.6), this::vale)) {
            Vec3 d = x.position().subtract(de).multiply(1, 0, 1).normalize();
            x.invulnerableTime = 0;
            x.hurt(l.damageSources().stalagmite(), x == v ? dano() : dano() * 0.5f);
            x.setDeltaMovement(d.x * 0.7, 0.55, d.z * 0.7);
            x.hurtMarked = true;
        }
        l.playSound(null, v.blockPosition(), EnjambreRegistro.SON_PINCHO.get(), SoundSource.BLOCKS, 1, 0.7f);
    }

    @Override
    public AABB caja() {
        return super.caja().minmax(new AABB(worldPosition).inflate(alcance() + 1, 4, alcance() + 1));
    }
}
