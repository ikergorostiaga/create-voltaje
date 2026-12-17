package com.voltaje.inalambrico;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Cargador inalámbrico: carga las cosas eléctricas que llevan encima los jugadores cercanos. */
public class CargadorInalambricoBlockEntity extends MaquinaGranja {

    private static final int CADA = 10;
    private int timer = 0;
    private int jugadores = 0;

    public CargadorInalambricoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 500_000, 0, 0);
    }

    @Override
    protected void trabajar(ServerLevel level) {
        if (++timer < CADA)
            return;
        timer = 0;
        int r = VoltajeConfig.get(VoltajeConfig.INALAMBRICO_RADIO) + extraArea();
        int porObjeto = VoltajeConfig.get(VoltajeConfig.INALAMBRICO_FE_PER_TICK) * CADA;
        boolean cargo = false;
        jugadores = 0;
        for (Player p : level.getEntitiesOfClass(Player.class, new AABB(worldPosition).inflate(r))) {
            if (p.isSpectator())
                continue;
            jugadores++;
            for (int i = 0; i < p.getInventory().getContainerSize() && energy.getEnergyStored() > 0; i++) {
                ItemStack stack = p.getInventory().getItem(i);
                if (stack.isEmpty())
                    continue;
                IEnergyStorage obj = stack.getCapability(Capabilities.EnergyStorage.ITEM);
                if (obj == null || !obj.canReceive())
                    continue;
                int dado = obj.receiveEnergy(Math.min(porObjeto, energy.getEnergyStored()), false);
                if (dado > 0) {
                    energy.consume(dado);
                    cargo = true;
                }
            }
            if (cargo && level.random.nextInt(3) == 0)
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1, p.getZ(), 4, 0.3, 0.5, 0.3, 0.05);
        }
        trabajando = cargo;
        if (cargo)
            setChanged();
    }

    @Override
    protected String nombre() {
        return "Cargador inalámbrico";
    }

    @Override
    protected void info(List<Component> tooltip) {
        tooltip.add(Component.literal("    Jugadores cerca: " + jugadores + " (hasta " + (VoltajeConfig.get(VoltajeConfig.INALAMBRICO_RADIO) + extraArea())
                + " bloques)").withStyle(ChatFormatting.GRAY));
        if (jugadores > 0 && !trabajando)
            tooltip.add(Component.literal("    Lo que llevan ya está cargado (o no es eléctrico)").withStyle(ChatFormatting.DARK_GRAY));
    }

    // El número de jugadores se calcula en el servidor: hay que mandarlo al cliente para que lo vean las gafas
    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (clientPacket)
            tag.putInt("Jugadores", jugadores);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (clientPacket)
            jugadores = tag.getInt("Jugadores");
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo != com.voltaje.item.MejoraItem.Tipo.EFICIENCIA;
    }
}
