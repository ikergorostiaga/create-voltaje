package com.voltaje.vehiculo;

import com.voltaje.VoltajeConfig;
import com.voltaje.VoltajeItems;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;

/**
 * Lancha eléctrica: una barca con motor. Con energía va casi el doble de rápido que una barca normal; sin energía se
 * rema como una barca. Agachado + clic derecho con una batería portátil (o cualquier cosa con energía) la carga.
 * Al romperla, la lancha guarda la energía que le quedaba.
 */
public class LanchaEntity extends Boat {

    public static final int CAPACIDAD = 200_000;
    private static final EntityDataAccessor<Integer> ENERGIA = SynchedEntityData.defineId(LanchaEntity.class, EntityDataSerializers.INT);

    private boolean adelante = false;
    private int avisoTimer = 0;
    /** Dónde estaba en el tick anterior (en el servidor la mueve el paquete del jugador, no su propio tick). */
    private double ultX = Double.NaN, ultZ = Double.NaN;

    public LanchaEntity(EntityType<? extends Boat> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ENERGIA, 0);
    }

    public int getEnergia() {
        return entityData.get(ENERGIA);
    }

    public void setEnergia(int e) {
        entityData.set(ENERGIA, Mth.clamp(e, 0, CAPACIDAD));
    }

    @Override
    public Item getDropItem() {
        return VoltajeItems.LANCHA_ELECTRICA.get();
    }

    @Override
    public void setInput(boolean izquierda, boolean derecha, boolean arriba, boolean abajo) {
        super.setInput(izquierda, derecha, arriba, abajo);
        adelante = arriba;
    }

    private boolean enAgua() {
        return level().getFluidState(blockPosition()).is(FluidTags.WATER)
                || level().getFluidState(blockPosition().below()).is(FluidTags.WATER);
    }

    @Override
    public void tick() {
        super.tick();
        boolean agua = enAgua();
        // El motor empuja (el que conduce mueve la lancha en su juego)
        if (isControlledByLocalInstance() && adelante && getEnergia() > 0 && agua) {
            float yaw = getYRot() * Mth.DEG_TO_RAD;
            setDeltaMovement(getDeltaMovement().add(-Mth.sin(yaw) * 0.035, 0, Mth.cos(yaw) * 0.035));
        }
        if (level() instanceof ServerLevel sl && getControllingPassenger() instanceof Player p && agua) {
            double dx = Double.isNaN(ultX) ? 0 : getX() - ultX, dz = Double.isNaN(ultZ) ? 0 : getZ() - ultZ;
            ultX = getX();
            ultZ = getZ();
            boolean moviendo = dx * dx + dz * dz > 0.01;
            if (moviendo && getEnergia() > 0) {
                setEnergia(getEnergia() - VoltajeConfig.get(VoltajeConfig.LANCHA_FE));
                if (tickCount % 3 == 0) {
                    float yaw = getYRot() * Mth.DEG_TO_RAD;
                    sl.sendParticles(ParticleTypes.BUBBLE, getX() + Mth.sin(yaw) * 1.3, getY() + 0.1, getZ() - Mth.cos(yaw) * 1.3,
                            3, 0.15, 0.05, 0.15, 0.05);
                }
                if (tickCount % 20 == 0)
                    level().playSound(null, blockPosition(), SoundEvents.MINECART_RIDING, SoundSource.NEUTRAL, 0.15f, 1.8f);
            }
            if (moviendo && getEnergia() <= 0 && --avisoTimer <= 0) {
                avisoTimer = 100;
                p.displayClientMessage(Component.literal("La lancha no tiene energía: rema como una barca").withStyle(ChatFormatting.RED), true);
            }
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack s = player.getItemInHand(hand);
        if (player.isSecondaryUseActive() && s.getItem() instanceof ObjetoConEnergia && !(s.getItem() instanceof LanchaItem)) {
            if (!level().isClientSide) {
                int hay = ObjetoConEnergia.energia(s);
                int mover = Math.min(hay, CAPACIDAD - getEnergia());
                if (mover > 0) {
                    ObjetoConEnergia.setEnergia(s, hay - mover);
                    setEnergia(getEnergia() + mover);
                    level().playSound(null, blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.NEUTRAL, 0.4f, 1.8f);
                }
                player.displayClientMessage(Component.literal("Lancha: " + getEnergia() + " / " + CAPACIDAD + " FE").withStyle(ChatFormatting.AQUA), true);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        InteractionResult r = super.interact(player, hand);
        if (r.consumesAction() && !level().isClientSide)
            player.displayClientMessage(Component.literal("Lancha eléctrica: " + getEnergia() + " / " + CAPACIDAD + " FE")
                    .withStyle(getEnergia() > 0 ? ChatFormatting.AQUA : ChatFormatting.RED), true);
        return r;
    }

    @Override
    public void destroy(Item item) {
        kill();
        if (!level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS))
            return;
        ItemStack s = new ItemStack(VoltajeItems.LANCHA_ELECTRICA.get());
        ObjetoConEnergia.setEnergia(s, getEnergia());
        if (hasCustomName())
            s.set(DataComponents.CUSTOM_NAME, getCustomName());
        spawnAtLocation(s);
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, net.minecraft.world.level.block.state.BlockState state, net.minecraft.core.BlockPos pos) {
        // la barca normal se rompe en tablas al caer; la lancha no
        if (fallDistance > 2.5f)
            fallDistance = 0;
        super.checkFallDamage(y, onGround, state, pos);
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(VoltajeItems.LANCHA_ELECTRICA.get());
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Energia", getEnergia());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setEnergia(tag.getInt("Energia"));
    }
}
