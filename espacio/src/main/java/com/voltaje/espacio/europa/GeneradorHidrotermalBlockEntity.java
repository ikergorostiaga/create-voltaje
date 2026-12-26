package com.voltaje.espacio.europa;

import java.util.List;

import com.voltaje.espacio.AparatoBlockEntity;
import com.voltaje.espacio.EspacioBlocks;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.sonido.VoltajeSonidos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Generador hidrotermal: una turbina encima de una fumarola. Da luz para siempre sin gastar nada, pero hay que ir a ponerlo al fondo del mar. */
public class GeneradorHidrotermalBlockEntity extends AparatoBlockEntity {

    /** Lo que da por tick rodeado de agua: el agua fría de fuera es la que le hace trabajar. En seco, la cuarta parte. */
    public static final int FE = 800, SECO = 200, SALIDA = 8_000;

    public GeneradorHidrotermalBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 800_000, 0);
    }

    public boolean enFumarola() {
        return level != null && level.getBlockState(worldPosition.below()).is(EspacioBlocks.FUMAROLA.get());
    }

    public boolean conAgua() {
        if (level != null)
            for (Direction d : Direction.Plane.HORIZONTAL)
                if (level.getFluidState(worldPosition.relative(d)).is(FluidTags.WATER))
                    return true;
        return false;
    }

    /** Lo que da ahora mismo. */
    public int da() {
        return !enFumarola() ? 0 : conAgua() ? FE : SECO;
    }

    @Override
    protected boolean trabajar(ServerLevel server) {
        for (Direction d : Direction.values()) {
            if (fe() <= 0)
                break;
            IEnergyStorage otro = server.getCapability(Capabilities.EnergyStorage.BLOCK, worldPosition.relative(d), d.getOpposite());
            if (otro != null && otro.canReceive())
                energia.consume(otro.receiveEnergy(Math.min(SALIDA, fe()), false));
        }
        int da = da();
        if (da == 0 || fe() + da > capacidad())
            return false;
        energia.setEnergy(fe() + da);
        setChanged();
        VoltajeSonidos.cada(server, worldPosition, EspacioRegistro.SON_HELIO, 60, 0.4f, 0.6f);
        return true;
    }

    @Override
    public boolean darle(Player p, InteractionHand mano, ItemStack stack) {
        return false;
    }

    @Override
    public void alRomper() {
    }

    @Override
    public String nombre() {
        return "Generador hidrotermal";
    }

    @Override
    protected void info(List<Component> t) {
        if (!enFumarola())
            t.add(Component.literal("    Tiene que ir encima de una fumarola").withStyle(ChatFormatting.GOLD));
        else
            t.add(Component.literal("    Genera " + da() + " FE/t" + (conAgua() ? "" : " (con agua al lado, " + FE + ")")).withStyle(ChatFormatting.GREEN));
    }
}
