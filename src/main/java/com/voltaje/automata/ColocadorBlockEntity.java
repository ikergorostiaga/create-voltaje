package com.voltaje.automata;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Colocador de bloques: pone delante el primer bloque que tenga en sus huecos, cuando el sitio está libre (aire,
 * hierba, agua...). También planta semillas si delante hay tierra de cultivo. Huecos 0-8: los bloques.
 */
public class ColocadorBlockEntity extends MaquinaGranja {

    private int timer = 0;

    public ColocadorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 50_000, 9, 0);
    }

    @Override
    protected boolean valeParaHueco(int slot, ItemStack stack) {
        return stack.getItem() instanceof BlockItem;
    }

    @Override
    protected void trabajar(ServerLevel level) {
        trabajando = false;
        if (++timer < VoltajeConfig.get(VoltajeConfig.COLOCADOR_TICKS))
            return;
        timer = 0;
        Direction f = getBlockState().getValue(MaquinaOrientadaBlock.FACING);
        BlockPos p = worldPosition.relative(f);
        if (!level.getBlockState(p).canBeReplaced())
            return;
        for (int i = 0; i < entradas; i++) {
            ItemStack s = items.getStackInSlot(i);
            if (!(s.getItem() instanceof BlockItem bi))
                continue;
            if (!tieneEnergia(VoltajeConfig.get(VoltajeConfig.COLOCADOR_FE)))
                return;
            ItemStack copia = s.copyWithCount(1);
            if (bi.place(new DirectionalPlaceContext(level, p, f, copia, f.getOpposite())).consumesAction()) {
                gastar(VoltajeConfig.get(VoltajeConfig.COLOCADOR_FE));
                items.extractItem(i, 1, false);
                trabajando = true;
                setChanged();
                return;
            }
        }
    }

    @Override
    protected String nombre() {
        return "Colocador de bloques";
    }

    @Override
    protected void info(List<Component> tooltip) {
        boolean alguno = false;
        for (int i = 0; i < entradas; i++)
            if (!items.getStackInSlot(i).isEmpty())
                alguno = true;
        if (!alguno)
            tooltip.add(Component.literal("    Mete bloques en su pantalla").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo != com.voltaje.item.MejoraItem.Tipo.AREA;
    }
}
