package com.voltaje.defensa.barrera;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Descarga: 2.000 FE, aturde 3 segundos a todos los enemigos a menos de 3 bloques y tarda 4 segundos en rearmarse. */
public class MinaElectricaBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    private static final int COSTE = 2_000, ESPERA = 80;

    private final MotorEnergyStorage energy = new MotorEnergyStorage(10_000, 1_000);
    private int espera = 0;

    public MinaElectricaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    private boolean armada() {
        return espera <= 0 && energy.getEnergyStored() >= COSTE;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (espera > 0)
            espera--;
        BloqueConBE.activa(level, worldPosition, armada());
        if (level.getGameTime() % 20 == 0)
            sendData();
    }

    void descargar() {
        if (!armada() || !(level instanceof ServerLevel server))
            return;
        energy.consume(COSTE);
        espera = ESPERA;
        Vec3 c = Vec3.atBottomCenterOf(worldPosition).add(0, 0.3, 0);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition).inflate(3),
                x -> x instanceof Enemy && x.isAlive())) {
            Danos.golpear(server, e, 5, null);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 6));
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 2));
            Vec3 p = e.getBoundingBox().getCenter();
            for (int i = 1; i <= 6; i++) {
                Vec3 q = c.lerp(p, i / 6.0);
                server.sendParticles(ParticleTypes.ELECTRIC_SPARK, q.x, q.y, q.z, 2, 0.05, 0.05, 0.05, 0.05);
            }
        }
        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y, c.z, 40, 1.2, 0.3, 1.2, 0.3);
        level.playSound(null, worldPosition, DefensaRegistro.SON_CALAMBRE.get(), SoundSource.BLOCKS, 1.2f, 0.7f);
        setChanged();
        sendData();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        boolean on = getBlockState().getValue(BloqueConBE.ACTIVA);
        tooltip.add(Component.literal("    Mina eléctrica").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal(on ? "    Armada" : "    Cargando").withStyle(on ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putInt("Espera", espera);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energy"));
        espera = tag.getInt("Espera");
    }
}
