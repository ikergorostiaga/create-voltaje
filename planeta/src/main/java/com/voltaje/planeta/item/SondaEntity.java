package com.voltaje.planeta.item;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.planeta.LogrosPlaneta;
import com.voltaje.planeta.PlanetaItems;
import com.voltaje.planeta.PlanetaRegistro;
import com.voltaje.planeta.desastre.TornadoEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** La sonda de tornados: un bidón lleno de sensores. Cuando el tornado se la traga, los suelta dentro y manda los datos a su dueño. */
public class SondaEntity extends Entity {

    /** Lo que tiene que estar dentro para que le dé tiempo a medir. */
    private static final int MIDE = 70;
    private static final EntityDataAccessor<Boolean> DENTRO = SynchedEntityData.defineId(SondaEntity.class, EntityDataSerializers.BOOLEAN);

    @Nullable
    private UUID amo;
    private int midiendo = 0, fuerza = 1;
    public float giro = 0, giroAntes = 0;

    public SondaEntity(EntityType<? extends SondaEntity> t, Level l) {
        super(t, l);
    }

    public void de(@Nullable Player p) {
        amo = p == null ? null : p.getUUID();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(DENTRO, false);
    }

    public boolean volando() {
        return entityData.get(DENTRO);
    }

    /** Los ticks que lleva midiendo. */
    public int midiendo() {
        return midiendo;
    }

    /** El tornado la tiene: cada tick que pasa dentro es un tick de medidas. */
    public void dentro(TornadoEntity t) {
        if (t.mini())
            return;
        entityData.set(DENTRO, true);
        fuerza = Math.max(fuerza, t.fuerza());
        if (++midiendo >= MIDE && level() instanceof ServerLevel l)
            soltar(l);
    }

    private void soltar(ServerLevel l) {
        l.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, PlanetaItems.DATOS.asStack()), getX(), getY() + 0.5, getZ(), 60, 0.6, 0.6, 0.6, 0.35);
        l.sendParticles(ParticleTypes.FIREWORK, getX(), getY() + 0.5, getZ(), 40, 0.4, 0.4, 0.4, 0.25);
        ItemStack s = PlanetaItems.DATOS.asStack(1 + fuerza);
        if (amo != null && l.getPlayerByUUID(amo) instanceof ServerPlayer p) {
            p.displayClientMessage(Component.literal("¡La sonda está dentro! Datos de un tornado EF" + fuerza).withStyle(ChatFormatting.AQUA), true);
            p.playNotifySound(PlanetaRegistro.SON_ALERTA.get(), SoundSource.PLAYERS, 0.8f, 1.6f);
            LogrosPlaneta.dar(p, "sonda");
            if (!p.getInventory().add(s))
                p.drop(s, false);
        } else
            spawnAtLocation(s);
        discard();
    }

    @Override
    protected double getDefaultGravity() {
        return 0.04;
    }

    @Override
    public void tick() {
        super.tick();
        applyGravity();
        move(MoverType.SELF, getDeltaMovement());
        setDeltaMovement(getDeltaMovement().multiply(onGround() ? 0.6 : 0.98, 0.98, onGround() ? 0.6 : 0.98));
        giroAntes = giro;
        if (volando() && !onGround())
            giro += 17;
        else if (level().isClientSide)
            giro = giroAntes = 0;
        if (!level().isClientSide && onGround() && volando() && tickCount % 40 == 0)
            // se ha caído antes de acabar: hay que volver a intentarlo
            entityData.set(DENTRO, false);
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean hurt(DamageSource s, float n) {
        if (level().isClientSide || isRemoved() || !(s.getEntity() instanceof Player p))
            return false;
        if (!p.getInventory().add(PlanetaItems.SONDA.asStack()))
            spawnAtLocation(PlanetaItems.SONDA.asStack());
        discard();
        return true;
    }

    @Override
    public ItemStack getPickResult() {
        return PlanetaItems.SONDA.asStack();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag t) {
        if (amo != null)
            t.putUUID("Amo", amo);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag t) {
        amo = t.hasUUID("Amo") ? t.getUUID("Amo") : null;
    }
}
