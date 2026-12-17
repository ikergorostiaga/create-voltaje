package com.voltaje.torreta;

import java.util.Comparator;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeConfig;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class TorretaBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    public static final int CAPACIDAD = 50_000;

    private final MotorEnergyStorage energy = new MotorEnergyStorage(CAPACIDAD, 5_000);
    private int objetivo = -1;
    private long ultimoDisparo = -100;
    private int espera = 0;
    private int syncTimer = 0;

    /** Solo en el cliente: hacia dónde mira la cabeza (en radianes), ahora y en el tick anterior. */
    public float giro, giroAntes, inclinacion, inclinacionAntes;

    public TorretaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    /** Punto de giro de la cabeza. */
    public Vec3 pivote() {
        return Vec3.atLowerCornerOf(worldPosition).add(0.5, 0.75, 0.5);
    }

    @Nullable
    public Entity getObjetivo() {
        return level == null || objetivo < 0 ? null : level.getEntity(objetivo);
    }

    public long getUltimoDisparo() {
        return ultimoDisparo;
    }

    private boolean valido(Entity e) {
        int radio = VoltajeConfig.get(VoltajeConfig.TORRETA_RADIO);
        return e instanceof LivingEntity le && le.isAlive() && !le.isInvulnerable() && e instanceof Enemy
                && e.distanceToSqr(pivote()) <= (double) radio * radio && seVe(e);
    }

    private boolean seVe(Entity e) {
        Vec3 desde = pivote(), hasta = e.getBoundingBox().getCenter();
        Vec3 dir = hasta.subtract(desde).normalize();
        desde = desde.add(dir.scale(0.6));
        HitResult hit = level.clip(new ClipContext(desde, hasta, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e));
        return hit.getType() == HitResult.Type.MISS;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            apuntarCliente();
            return;
        }
        ServerLevel server = (ServerLevel) level;
        if (espera > 0)
            espera--;
        if (++syncTimer >= 10) {
            syncTimer = 0;
            sendData();
        }
        if (level.hasNeighborSignal(worldPosition)) {
            cambiarObjetivo(-1);
            return;
        }
        Entity actual = getObjetivo();
        if (actual == null || !valido(actual)) {
            actual = null;
            if (level.getGameTime() % 5 == 0) {
                int radio = VoltajeConfig.get(VoltajeConfig.TORRETA_RADIO);
                Vec3 p = pivote();
                actual = level.getEntitiesOfClass(Mob.class, new AABB(worldPosition).inflate(radio), this::valido).stream()
                        .min(Comparator.comparingDouble(e -> e.distanceToSqr(p))).orElse(null);
            }
            cambiarObjetivo(actual == null ? -1 : actual.getId());
        }
        if (actual == null || espera > 0)
            return;
        int fe = VoltajeConfig.get(VoltajeConfig.TORRETA_FE_DISPARO);
        if (energy.getEnergyStored() < fe)
            return;
        energy.consume(fe);
        espera = VoltajeConfig.get(VoltajeConfig.TORRETA_CADENCIA);
        ultimoDisparo = level.getGameTime();
        LivingEntity le = (LivingEntity) actual;
        le.hurt(level.damageSources().generic(), (float) VoltajeConfig.get(VoltajeConfig.TORRETA_DANO));
        Vec3 c = actual.getBoundingBox().getCenter();
        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y, c.z, 8, 0.2, 0.2, 0.2, 0.15);
        level.playSound(null, worldPosition, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.35f, 1.9f);
        setChanged();
        sendData();
    }

    private void cambiarObjetivo(int id) {
        if (id != objetivo) {
            objetivo = id;
            sendData();
        }
    }

    /** La cabeza gira poco a poco hacia el objetivo; sin objetivo da vueltas despacio, vigilando. */
    private void apuntarCliente() {
        giroAntes = giro;
        inclinacionAntes = inclinacion;
        Entity e = getObjetivo();
        float giroQuiere, inclQuiere;
        if (e != null) {
            Vec3 d = e.getBoundingBox().getCenter().subtract(pivote());
            double h = Math.sqrt(d.x * d.x + d.z * d.z);
            giroQuiere = (float) Math.atan2(-d.x, -d.z);
            inclQuiere = (float) Math.atan2(d.y, h);
        } else {
            giroQuiere = giro + 0.03f;
            inclQuiere = 0;
        }
        float dif = giroQuiere - giro;
        while (dif > Math.PI) dif -= (float) (2 * Math.PI);
        while (dif < -Math.PI) dif += (float) (2 * Math.PI);
        giro += Math.max(-0.35f, Math.min(0.35f, dif));
        inclinacion += Math.max(-0.2f, Math.min(0.2f, inclQuiere - inclinacion));
        if (giro > Math.PI) { giro -= (float) (2 * Math.PI); giroAntes -= (float) (2 * Math.PI); }
        if (giro < -Math.PI) { giro += (float) (2 * Math.PI); giroAntes += (float) (2 * Math.PI); }
    }

    public Component resumen() {
        String estado = level != null && level.hasNeighborSignal(worldPosition) ? "apagada por redstone"
                : objetivo >= 0 ? "disparando" : "vigilando";
        return Component.literal("Torreta láser: " + estado + ", " + energy.getEnergyStored() + " / " + CAPACIDAD + " FE")
                .withStyle(ChatFormatting.RED);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Torreta láser").withStyle(ChatFormatting.WHITE));
        if (level != null && level.hasNeighborSignal(worldPosition))
            tooltip.add(Component.literal("    Apagada por redstone").withStyle(ChatFormatting.RED));
        else
            tooltip.add(Component.literal(objetivo >= 0 ? "    Disparando" : "    Vigilando")
                    .withStyle(objetivo >= 0 ? ChatFormatting.RED : ChatFormatting.GREEN));
        tooltip.add(Component.literal("    Alcance: " + VoltajeConfig.get(VoltajeConfig.TORRETA_RADIO) + " bloques  ·  "
                + VoltajeConfig.get(VoltajeConfig.TORRETA_FE_DISPARO) + " FE por disparo").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + CAPACIDAD + " FE").withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energia", energy.getEnergyStored());
        if (clientPacket) {
            tag.putInt("Objetivo", objetivo);
            tag.putLong("Disparo", ultimoDisparo);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energia"));
        if (clientPacket) {
            objetivo = tag.getInt("Objetivo");
            ultimoDisparo = tag.getLong("Disparo");
        }
    }
}
