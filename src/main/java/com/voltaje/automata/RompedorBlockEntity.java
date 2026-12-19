package com.voltaje.automata;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Rompedor de bloques: rompe el bloque que tiene delante con la herramienta de su hueco (o con la mano si no hay),
 * y guarda lo que suelta. Respeta los encantamientos de la herramienta (fortuna, toque de seda) y la va gastando.
 * Hueco 0: la herramienta. 1-9: lo que suelta.
 */
public class RompedorBlockEntity extends MaquinaGranja {

    private int timer = 0;
    private int estado = 0;

    public RompedorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 50_000, 1, 9);
    }

    @Override
    protected int limiteHueco(int slot) {
        return slot == 0 ? 1 : 64;
    }

    /** La herramienta solo la pone el jugador. */
    @Override
    protected boolean exteriorPuedeMeter(int slot) {
        return false;
    }

    @Override
    protected void trabajar(ServerLevel level) {
        trabajando = false;
        if (++timer < VoltajeConfig.get(VoltajeConfig.ROMPEDOR_TICKS))
            return;
        timer = 0;
        Direction f = getBlockState().getValue(MaquinaOrientadaBlock.FACING);
        BlockPos p = worldPosition.relative(f);
        BlockState st = level.getBlockState(p);
        int nuevo;
        if (st.isAir() || st.getBlock() instanceof LiquidBlock || st.getDestroySpeed(level, p) < 0)
            nuevo = 0;
        else {
            ItemStack herramienta = items.getStackInSlot(0);
            if (st.requiresCorrectToolForDrops() && !herramienta.isCorrectToolForDrops(st))
                nuevo = 2;
            else if (!hayHueco())
                nuevo = 3;
            else if (!gastar(VoltajeConfig.get(VoltajeConfig.ROMPEDOR_FE)))
                nuevo = 4;
            else {
                nuevo = 1;
                BlockEntity be = level.getBlockEntity(p);
                List<ItemStack> drops = Block.getDrops(st, level, p, be, null, herramienta);
                level.destroyBlock(p, false);
                guardar(drops);
                if (herramienta.isDamageableItem())
                    herramienta.hurtAndBreak(1, level, null, it -> {
                    });
                trabajando = true;
                setChanged();
            }
        }
        if (nuevo != estado) {
            estado = nuevo;
            sendData();
        }
    }

    @Override
    protected String nombre() {
        return "Rompedor de bloques";
    }

    @Override
    protected void info(List<Component> tooltip) {
        switch (estado) {
            case 0 -> tooltip.add(Component.literal("    No hay nada delante").withStyle(ChatFormatting.GRAY));
            case 2 -> tooltip.add(Component.literal("    Necesita una herramienta mejor").withStyle(ChatFormatting.RED));
            case 3 -> tooltip.add(Component.literal("    Lleno: pon un cofre pegado").withStyle(ChatFormatting.RED));
            default -> {
            }
        }
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo != com.voltaje.item.MejoraItem.Tipo.AREA;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (clientPacket)
            tag.putInt("Estado", estado);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (clientPacket)
            estado = tag.getInt("Estado");
    }
}
