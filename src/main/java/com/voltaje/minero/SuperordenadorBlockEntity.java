package com.voltaje.minero;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;
import com.voltaje.sonido.VoltajeSonidos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Superordenador minero: gasta muchísima energía (4.000 FE/t) y cada 2.000.000 FE saca una esmeralda.
 * Sirve para darle uso a la energía que sobra. Las esmeraldas salen a los cofres pegados.
 */
public class SuperordenadorBlockEntity extends MaquinaGranja {

    private long progreso = 0;

    public SuperordenadorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 2_000_000, 0, 1);
    }

    private long coste() {
        return Math.max(1, VoltajeConfig.get(VoltajeConfig.SUPER_FE_ESMERALDA));
    }

    @Override
    protected void trabajar(ServerLevel level) {
        trabajando = false;
        ItemStack hay = items.getStackInSlot(0);
        if (hay.getCount() >= 64)
            return;
        int fe = VoltajeConfig.get(VoltajeConfig.SUPER_FE_POR_TICK);
        if (!gastar(fe))
            return;
        trabajando = true;
        VoltajeSonidos.cada(level, worldPosition, VoltajeSonidos.SUPERORDENADOR, 60, 0.5f, 1f);
        progreso += fe;
        if (progreso >= coste()) {
            progreso -= coste();
            guardar(new ItemStack(Items.EMERALD));
        }
    }

    @Override
    public int getProgresoGui() {
        return (int) (progreso * 1000 / coste());
    }

    @Override
    public int getProgresoMaxGui() {
        return 1000;
    }

    @Override
    protected String nombre() {
        return "Superordenador minero";
    }

    @Override
    protected void info(List<Component> tooltip) {
        tooltip.add(Component.literal("    Gasta " + VoltajeConfig.get(VoltajeConfig.SUPER_FE_POR_TICK) + " FE/t · próxima esmeralda: "
                + getProgresoGui() / 10 + " %").withStyle(ChatFormatting.GREEN));
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo == com.voltaje.item.MejoraItem.Tipo.VELOCIDAD;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putLong("Progreso", progreso);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        progreso = tag.getLong("Progreso");
    }
}
