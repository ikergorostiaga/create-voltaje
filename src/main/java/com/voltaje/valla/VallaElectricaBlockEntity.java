package com.voltaje.valla;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeConfig;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class VallaElectricaBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    public static final int CAPACITY = 5_000;

    private final MotorEnergyStorage energy = new MotorEnergyStorage(CAPACITY, 2_000);
    private int timer = 0;
    private int syncTimer = 0;
    private int descargas = 0;

    public VallaElectricaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    /** Reparte la energía con los postes vecinos, para que toda la valla tenga la misma. */
    private void repartir() {
        for (Direction d : Direction.values()) {
            BlockEntity be = level.getBlockEntity(worldPosition.relative(d));
            if (!(be instanceof VallaElectricaBlockEntity otra))
                continue;
            int mia = energy.getEnergyStored();
            int suya = otra.energy.getEnergyStored();
            if (mia - suya < 2)
                continue;
            int pasa = (mia - suya) / 2;
            energy.consume(pasa);
            otra.energy.setEnergy(suya + pasa);
            otra.setChanged();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server))
            return;
        repartir();

        int coste = VoltajeConfig.get(VoltajeConfig.VALLA_FE_PER_DESCARGA);
        boolean activa = energy.getEnergyStored() >= Math.max(1, coste);

        if (activa && ++timer >= 10) {
            timer = 0;
            AABB zona = new AABB(worldPosition).inflate(0.45, 0.3, 0.45).expandTowards(0, 0.5, 0);
            boolean jugadores = VoltajeConfig.get(VoltajeConfig.VALLA_DANA_JUGADORES);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, zona,
                    e -> e.isAlive() && (e instanceof Enemy || (jugadores && e instanceof Player p && !p.isCreative() && !p.isSpectator())))) {
                if (energy.getEnergyStored() < coste)
                    break;
                energy.consume(coste);
                descargas++;
                e.hurt(server.damageSources().lightningBolt(), (float) VoltajeConfig.get(VoltajeConfig.VALLA_DAMAGE));
                Vec3 empuje = e.position().subtract(Vec3.atCenterOf(worldPosition)).multiply(1, 0, 1);
                if (empuje.lengthSqr() > 1.0E-4)
                    e.knockback(0.6, -empuje.x, -empuje.z);
                server.sendParticles(ParticleTypes.ELECTRIC_SPARK, e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(),
                        12, 0.25, 0.4, 0.25, 0.2);
                server.playSound(null, worldPosition, SoundEvents.BEE_STING, SoundSource.BLOCKS, 0.6f, 1.8f);
            }
        }

        // Chispas de vez en cuando para que se vea que está encendida
        if (activa && server.random.nextInt(60) == 0)
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, worldPosition.getX() + 0.5, worldPosition.getY() + 0.7,
                    worldPosition.getZ() + 0.5, 2, 0.3, 0.3, 0.3, 0.05);

        BlockState state = getBlockState();
        if (state.getValue(VallaElectricaBlock.ACTIVA) != activa)
            level.setBlockAndUpdate(worldPosition, state.setValue(VallaElectricaBlock.ACTIVA, activa));
        setChanged();
        if (++syncTimer >= 20) {
            syncTimer = 0;
            sendData();
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Valla eléctrica").withStyle(ChatFormatting.WHITE));
        if (getBlockState().getValue(VallaElectricaBlock.ACTIVA))
            tooltip.add(Component.literal("    Encendida").withStyle(ChatFormatting.AQUA));
        else
            tooltip.add(Component.literal("    Sin energía").withStyle(ChatFormatting.RED));
        tooltip.add(Component.literal("    Descargas dadas: " + descargas).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + CAPACITY + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("Energy", energy.getEnergyStored());
        compound.putInt("Descargas", descargas);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        energy.setEnergy(compound.getInt("Energy"));
        descargas = compound.getInt("Descargas");
    }
}
