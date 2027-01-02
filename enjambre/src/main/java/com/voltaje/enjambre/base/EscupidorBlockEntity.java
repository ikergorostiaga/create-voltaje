package com.voltaje.enjambre.base;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.nido.NidoBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** El escupidor: dispara bolas de nanites de lejos, también a lo que vuela, y deja pegajoso a quien le dan. */
public class EscupidorBlockEntity extends DefensaBlockEntity {

    /** Lo que avanza la bola cada tick. */
    public static final float VEL = 1.5f;

    private record Bola(int quien, int llega) {
    }

    private final List<Bola> bolas = new ArrayList<>();

    public EscupidorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public int alcance() {
        return 14 + 4 * nivel;
    }

    @Override
    public int dura() {
        return 20;
    }

    @Override
    protected int daEn() {
        return 10;
    }

    @Override
    protected int espera() {
        return Math.max(4, 18 - 4 * nivel);
    }

    @Override
    public float masaPorGolpe() {
        return 1.5f;
    }

    @Override
    public float dano() {
        return 4 + 2 * nivel;
    }

    @Override
    public Vec3 boca() {
        return worldPosition.getBottomCenter().add(0, 1.55, 0);
    }

    @Override
    protected void golpear(ServerLevel l, LivingEntity v) {
        bolas.add(new Bola(v.getId(), ticks + Math.max(1, (int) (v.getBoundingBox().getCenter().distanceTo(boca()) / VEL))));
        l.playSound(null, worldPosition, EnjambreRegistro.SON_TENTACULO.get(), SoundSource.BLOCKS, 0.8f, 1.6f);
    }

    @Override
    protected boolean trabajar(ServerLevel l, NidoBlockEntity n) {
        for (int i = bolas.size() - 1; i >= 0; i--)
            if (bolas.get(i).llega <= ticks)
                llegar(l, bolas.remove(i));
        return super.trabajar(l, n);
    }

    private void llegar(ServerLevel l, Bola b) {
        if (!(l.getEntity(b.quien) instanceof LivingEntity v) || !v.isAlive())
            return;
        for (LivingEntity x : l.getEntitiesOfClass(LivingEntity.class, v.getBoundingBox().inflate(1.5), this::vale)) {
            x.invulnerableTime = 0;
            x.hurt(l.damageSources().magic(), x == v ? dano() : dano() * 0.5f);
            x.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
        }
        if (v.isFallFlying() || !v.onGround())
            v.setDeltaMovement(v.getDeltaMovement().multiply(0.4, 0.4, 0.4).add(0, -0.25, 0));
        l.playSound(null, v.blockPosition(), EnjambreRegistro.SON_LIQUIDO.get(), SoundSource.BLOCKS, 0.7f, 1.3f);
    }

    @Override
    public AABB caja() {
        return super.caja().minmax(new AABB(worldPosition).inflate(alcance()));
    }
}
