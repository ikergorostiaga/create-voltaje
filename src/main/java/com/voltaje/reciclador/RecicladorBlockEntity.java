package com.voltaje.reciclador;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.VoltajeItems;
import com.voltaje.granja.MaquinaGranja;
import com.voltaje.item.MejoraItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Reciclador: se come cualquier objeto y a veces suelta chatarra. 9 de chatarra hacen una caja de chatarra
 * que, al abrirla, da un material al azar. Para deshacerse de la basura (tierra, piedra, flechas...).
 */
public class RecicladorBlockEntity extends MaquinaGranja {

    private int progreso = 0;

    public RecicladorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 20_000, 1, 9);
    }

    @Override
    protected String nombre() {
        return "Reciclador";
    }

    @Override
    public boolean aceptaMejora(MejoraItem.Tipo tipo) {
        return tipo != MejoraItem.Tipo.AREA;
    }

    @Override
    protected boolean valeParaEntrada(ItemStack stack) {
        return !stack.is(VoltajeItems.CHATARRA.get()) && !stack.is(VoltajeItems.CAJA_CHATARRA.get());
    }

    @Override
    protected void trabajar(ServerLevel level) {
        ItemStack entrada = items.getStackInSlot(0);
        int fe = VoltajeConfig.get(VoltajeConfig.RECICLADOR_FE_PER_TICK);
        if (entrada.isEmpty() || !hayHueco() || !gastar(fe)) {
            trabajando = false;
            if (entrada.isEmpty())
                progreso = 0;
            return;
        }
        trabajando = true;
        if (++progreso < VoltajeConfig.get(VoltajeConfig.RECICLADOR_TICKS))
            return;
        progreso = 0;
        items.extractItem(0, 1, false);
        if (level.random.nextInt(100) < VoltajeConfig.get(VoltajeConfig.RECICLADOR_PROBABILIDAD))
            guardar(new ItemStack(VoltajeItems.CHATARRA.get()));
    }

    @Override
    public int getProgresoGui() {
        return progreso;
    }

    @Override
    public int getProgresoMaxGui() {
        return VoltajeConfig.get(VoltajeConfig.RECICLADOR_TICKS);
    }

    @Override
    protected void info(List<Component> tooltip) {
        tooltip.add(Component.literal("    " + VoltajeConfig.get(VoltajeConfig.RECICLADOR_PROBABILIDAD)
                + "% de sacar chatarra por objeto").withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Progreso", progreso);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        progreso = tag.getInt("Progreso");
    }
}
