package com.voltaje.vehiculo;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeConfig;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Poste de carga: carga los coches, los patinetes y otros vehículos eléctricos que estén a 3 bloques o menos. La energía le llega por cables. */
public class PosteCargaBlockEntity extends SmartBlockEntity implements TieneEnergia, IHaveGoggleInformation {

    private final MotorEnergyStorage energy = new MotorEnergyStorage(400_000, 40_000);
    private int timer = 0, cargando = 0, dado = 0;

    public PosteCargaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server) || ++timer % 10 != 0)
            return;
        int porVehiculo = VoltajeConfig.get(VoltajeConfig.POSTE_CARGA) * 10;
        AABB zona = new AABB(worldPosition).inflate(3);
        int n = 0, total = 0;
        for (Entity e : level.getEntitiesOfClass(Entity.class, zona, x -> x instanceof VehiculoConMaletero || x instanceof PatineteEntity || otro(x) != null)) {
            int puede = Math.min(porVehiculo, energy.getEnergyStored());
            if (puede <= 0)
                break;
            int entra = 0;
            if (e instanceof VehiculoConMaletero c)
                entra = c.cargar(puede);
            else if (e instanceof PatineteEntity p) {
                int antes = p.getEnergia();
                p.setEnergia(antes + puede);
                entra = p.getEnergia() - antes;
            } else
                entra = otro(e).receiveEnergy(puede, false);
            if (entra > 0) {
                energy.consume(entra);
                total += entra;
                n++;
                if (timer % 40 == 0)
                    server.sendParticles(ParticleTypes.ELECTRIC_SPARK, e.getX(), e.getY() + 0.8, e.getZ(), 3, 0.3, 0.2, 0.3, 0.05);
            }
        }
        cargando = n;
        dado = total / 10;
        BloqueConBE.activa(level, worldPosition, n > 0);
        setChanged();
        if (timer % 20 == 0)
            sendData();
    }

    /** Los vehículos de otros mods, como el rover lunar, que dejan cargar su batería. */
    @Nullable
    private static IEnergyStorage otro(Entity e) {
        IEnergyStorage bateria = e.getCapability(Capabilities.EnergyStorage.ENTITY, null);
        return bateria != null && bateria.canReceive() ? bateria : null;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Poste de carga").withStyle(ChatFormatting.WHITE));
        if (cargando > 0)
            tooltip.add(Component.literal("    Cargando " + cargando + (cargando == 1 ? " vehículo" : " vehículos") + ": " + dado + " FE/t")
                    .withStyle(ChatFormatting.GREEN));
        else
            tooltip.add(Component.literal("    Acerca un vehículo eléctrico (3 bloques)").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energia", energy.getEnergyStored());
        tag.putInt("Cargando", cargando);
        tag.putInt("Dado", dado);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energia"));
        cargando = tag.getInt("Cargando");
        dado = tag.getInt("Dado");
    }
}
