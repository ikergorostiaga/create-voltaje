package com.voltaje.excavadora;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Excavadora eléctrica: excava sola, capa a capa, un cuadrado de 9x9 por debajo de ella
 * hasta llegar al fondo del mundo. Lo que saca lo guarda (o lo mete en el cofre o tubo pegado).
 * No toca los líquidos, la roca madre ni los bloques con inventario (cofres, hornos...).
 */
public class ExcavadoraBlockEntity extends MaquinaGranja {

    private static final ItemStack PICO = new ItemStack(Items.DIAMOND_PICKAXE);

    private int capaY = Integer.MIN_VALUE;
    private int indice = 0;
    private boolean terminada = false;
    private int timer = 0;

    public ExcavadoraBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 100_000, 0, 9);
    }

    @Override
    protected String nombre() {
        return "Excavadora eléctrica";
    }

    @Override
    protected int radioBase() {
        return VoltajeConfig.get(VoltajeConfig.EXCAVADORA_RADIO);
    }

    @Override
    protected void trabajar(ServerLevel level) {
        if (terminada) {
            trabajando = false;
            return;
        }
        int fe = VoltajeConfig.get(VoltajeConfig.EXCAVADORA_FE_POR_BLOQUE);
        if (!tieneEnergia(fe) || !hayHueco()) {
            trabajando = false;
            return;
        }
        trabajando = true;
        if (++timer < VoltajeConfig.get(VoltajeConfig.EXCAVADORA_TICKS_POR_BLOQUE))
            return;
        timer = 0;
        if (capaY == Integer.MIN_VALUE)
            capaY = worldPosition.getY() - 1;
        int r = radio(), lado = 2 * r + 1;
        // Busca el siguiente bloque que se pueda excavar (se salta el aire y lo que no se puede romper)
        for (int intentos = 0; intentos < 128; intentos++) {
            if (capaY < level.getMinBuildHeight()) {
                terminada = true;
                trabajando = false;
                setChanged();
                return;
            }
            BlockPos p = new BlockPos(worldPosition.getX() + indice % lado - r, capaY, worldPosition.getZ() + indice / lado - r);
            if (++indice >= lado * lado) {
                indice = 0;
                capaY--;
            }
            BlockState st = level.getBlockState(p);
            if (!sePuede(level, p, st))
                continue;
            List<ItemStack> drops = Block.getDrops(st, level, p, null, null, PICO);
            level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            level.levelEvent(2001, p, Block.getId(st));
            guardar(drops);
            gastar(fe);
            setChanged();
            return;
        }
    }

    private static boolean sePuede(ServerLevel level, BlockPos p, BlockState st) {
        if (st.isAir() || st.getBlock() instanceof LiquidBlock)
            return false;
        if (st.getDestroySpeed(level, p) < 0)
            return false;
        return level.getBlockEntity(p) == null;
    }

    @Override
    protected void info(List<Component> tooltip) {
        if (terminada)
            tooltip.add(Component.literal("    Ha llegado al fondo del mundo").withStyle(ChatFormatting.GOLD));
        else if (capaY != Integer.MIN_VALUE)
            tooltip.add(Component.literal("    Excavando en Y = " + capaY).withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("CapaY", capaY);
        tag.putInt("Indice", indice);
        tag.putBoolean("Terminada", terminada);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        capaY = tag.contains("CapaY") ? tag.getInt("CapaY") : Integer.MIN_VALUE;
        indice = tag.getInt("Indice");
        terminada = tag.getBoolean("Terminada");
    }
}
