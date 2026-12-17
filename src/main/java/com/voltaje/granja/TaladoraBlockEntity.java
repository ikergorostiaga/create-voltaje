package com.voltaje.granja;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.voltaje.VoltajeConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Taladora automática: planta los brotes de sus huecos en una rejilla alrededor (cada 3 bloques)
 * y, cuando crece un árbol, lo tala entero (troncos y hojas) y guarda la madera, los brotes y las manzanas.
 * Trabaja a la misma altura que ella: ponla en el suelo, entre los árboles.
 */
public class TaladoraBlockEntity extends MaquinaGranja {

    private int timer = 0;

    public TaladoraBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 30_000, 3, 9);
    }

    @Override
    protected String nombre() {
        return "Taladora automática";
    }

    @Override
    protected boolean valeParaEntrada(ItemStack stack) {
        return stack.is(ItemTags.SAPLINGS);
    }

    @Override
    protected void trabajar(ServerLevel level) {
        if (++timer < 10)
            return;
        timer = 0;
        int fe = VoltajeConfig.get(VoltajeConfig.TALADORA_FE_POR_BLOQUE);
        if (!tieneEnergia(fe * 4) || !hayHueco()) {
            trabajando = false;
            return;
        }
        trabajando = true;
        int r = radio();

        // 1) ¿Hay algún tronco a la altura de la máquina? Se tala el árbol entero.
        for (int dx = -r; dx <= r; dx++)
            for (int dz = -r; dz <= r; dz++) {
                BlockPos p = worldPosition.offset(dx, 0, dz);
                if (level.getBlockState(p).is(BlockTags.LOGS)) {
                    talar(level, p, fe);
                    return;
                }
            }

        // 2) Planta brotes en los huecos libres de la rejilla
        for (int dx = -r; dx <= r; dx++)
            for (int dz = -r; dz <= r; dz++) {
                if (dx % 3 != 0 || dz % 3 != 0 || (dx == 0 && dz == 0))
                    continue;
                BlockPos p = worldPosition.offset(dx, 0, dz);
                if (!level.isEmptyBlock(p))
                    continue;
                ItemStack brote = buscarEntrada(s -> s.getItem() instanceof BlockItem);
                if (brote.isEmpty())
                    return;
                BlockState planta = ((BlockItem) brote.getItem()).getBlock().defaultBlockState();
                if (!planta.canSurvive(level, p))
                    continue;
                level.setBlock(p, planta, Block.UPDATE_ALL);
                brote.shrink(1);
                items.setStackInSlot(slotDe(brote), brote);
                gastar(fe);
                level.playSound(null, p, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 0.7f, 1.0f);
                return;
            }
    }

    private int slotDe(ItemStack stack) {
        for (int i = 0; i < entradas; i++)
            if (items.getStackInSlot(i) == stack)
                return i;
        return 0;
    }

    /** Tala el árbol que empieza en {@code base}: primero junta los troncos y luego las hojas que los rodean. */
    private void talar(ServerLevel level, BlockPos base, int fe) {
        int max = VoltajeConfig.get(VoltajeConfig.TALADORA_MAX_BLOQUES);
        int r = radio() + 4;
        Set<BlockPos> troncos = new HashSet<>();
        ArrayDeque<BlockPos> cola = new ArrayDeque<>();
        troncos.add(base);
        cola.add(base);
        while (!cola.isEmpty() && troncos.size() < max) {
            BlockPos c = cola.poll();
            for (int dx = -1; dx <= 1; dx++)
                for (int dy = 0; dy <= 1; dy++)
                    for (int dz = -1; dz <= 1; dz++) {
                        BlockPos n = c.offset(dx, dy, dz);
                        if (troncos.contains(n) || Math.abs(n.getX() - worldPosition.getX()) > r
                                || Math.abs(n.getZ() - worldPosition.getZ()) > r)
                            continue;
                        if (level.getBlockState(n).is(BlockTags.LOGS)) {
                            troncos.add(n);
                            cola.add(n);
                        }
                    }
        }
        // Hojas naturales pegadas a los troncos (hasta 3 bloques)
        Set<BlockPos> hojas = new HashSet<>();
        ArrayDeque<BlockPos> frente = new ArrayDeque<>(troncos);
        for (int paso = 0; paso < 3 && hojas.size() < max * 2; paso++) {
            ArrayDeque<BlockPos> siguiente = new ArrayDeque<>();
            for (BlockPos c : frente)
                for (Direction d : Direction.values()) {
                    BlockPos n = c.relative(d);
                    if (hojas.contains(n) || troncos.contains(n))
                        continue;
                    BlockState st = level.getBlockState(n);
                    if (st.is(BlockTags.LEAVES) && !(st.hasProperty(LeavesBlock.PERSISTENT) && st.getValue(LeavesBlock.PERSISTENT))) {
                        hojas.add(n);
                        siguiente.add(n);
                    }
                }
            frente = siguiente;
        }

        List<ItemStack> drops = new ArrayList<>();
        int rotos = 0;
        for (Set<BlockPos> grupo : List.of(hojas, troncos))
            for (BlockPos p : grupo) {
                if (!gastar(fe))
                    break;
                BlockState st = level.getBlockState(p);
                drops.addAll(Block.getDrops(st, level, p, null));
                level.removeBlock(p, false);
                if (rotos++ % 6 == 0)
                    level.levelEvent(2001, p, Block.getId(st));
            }
        guardar(drops);
    }
}
