package com.voltaje.feria.carrera;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.voltaje.feria.FeriaBlocks;
import com.voltaje.feria.FeriaRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

/** La pista puesta sola: recorre el circuito cambiando el suelo natural por asfalto, con pianos en las curvas y la línea de meta. Nunca toca lo que construye alguien. */
final class Asfaltado {

    private static final int POR_TICK = 6, GASTO = 30;

    private record Sitio(BlockPos p, int que, double lejos) {
    }

    private final List<Sitio> sitios;
    private final boolean gratis;
    private int va = 0, espera = 0;

    Asfaltado(Trazada t, int ancho, boolean gratis) {
        this.gratis = gratis;
        double medio = ancho / 2.0;
        Map<Long, Integer> donde = new HashMap<>();
        List<Sitio> l = new ArrayList<>();
        for (double s = 0; s < t.largo(); s += 0.5) {
            boolean curva = Math.abs(t.curva(s)) > 0.03 || Math.abs(t.curva(s - 5)) > 0.03 || Math.abs(t.curva(s + 5)) > 0.03;
            for (double d = -medio; d <= medio + 0.01; d += 0.5) {
                Vec3 p = t.en(s, d);
                BlockPos b = new BlockPos(Mth.floor(p.x), Mth.floor(p.y + 0.3) - 1, Mth.floor(p.z));
                double lejos = Math.abs(d);
                boolean meta = Math.min(s, t.largo() - s) < 1;
                Sitio x = new Sitio(b, meta ? 2 : curva && lejos > medio - 0.9 ? 1 : 0, meta ? -1 : lejos);
                Integer ya = donde.get(BlockPos.asLong(b.getX(), 0, b.getZ()));
                if (ya == null) {
                    donde.put(BlockPos.asLong(b.getX(), 0, b.getZ()), l.size());
                    l.add(x);
                } else if (lejos < l.get(ya).lejos || meta)
                    l.set(ya, x);
            }
        }
        sitios = l;
    }

    int hecho() {
        return sitios.isEmpty() ? 100 : va * 100 / sitios.size();
    }

    boolean acabada() {
        return va >= sitios.size();
    }

    /** Los bloques de cada clase que hacen falta: asfalto, pianos y meta. */
    static int[] cuenta(Trazada t, int ancho) {
        int[] n = new int[3];
        for (Sitio s : new Asfaltado(t, ancho, true).sitios)
            n[s.que]++;
        return n;
    }

    private static Block bloque(int que) {
        return que == 1 ? FeriaBlocks.PIANO.get() : que == 2 ? FeriaBlocks.LINEA_META.get() : FeriaBlocks.ASFALTO.get();
    }

    void trabajar(ServerLevel l, MetaBlockEntity meta) {
        if (espera > 0) {
            espera--;
            return;
        }
        for (int i = 0; i < POR_TICK && !acabada(); i++) {
            Sitio s = sitios.get(va);
            if (!l.isLoaded(s.p)) {
                espera = 20;
                meta.falta("Esa parte está demasiado lejos: acércate");
                return;
            }
            BlockState hay = l.getBlockState(s.p);
            Block quiere = bloque(s.que);
            if (!hay.is(quiere) && (hay.canBeReplaced() || hay.is(FeriaRegistro.ASFALTABLE) || hay.is(FeriaRegistro.ASFALTO))) {
                if (!gratis && !coger(l, meta.getBlockPos(), quiere.asItem())) {
                    espera = 20;
                    meta.falta("Falta en los cofres: " + quiere.getName().getString());
                    return;
                }
                if (!meta.pagar(GASTO)) {
                    espera = 20;
                    meta.falta("Sin energía");
                    return;
                }
                meta.falta("");
                l.setBlock(s.p, quiere.defaultBlockState(), Block.UPDATE_CLIENTS);
                if (i == 0)
                    l.playSound(null, s.p, SoundEvents.DEEPSLATE_PLACE, SoundSource.BLOCKS, 0.5f, 0.8f);
            }
            for (int y = 1; y <= 3; y++) {
                BlockState a = l.getBlockState(s.p.above(y));
                if (!a.isAir() && a.getFluidState().isEmpty() && (a.canBeReplaced() || a.is(FeriaRegistro.ASFALTABLE) || a.is(net.minecraft.tags.BlockTags.FLOWERS)))
                    l.setBlock(s.p.above(y), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
            va++;
        }
    }

    /** Saca uno de algún cofre pegado a la torre. */
    private static boolean coger(ServerLevel l, BlockPos p, Item que) {
        for (Direction d : Direction.values()) {
            IItemHandler h = l.getCapability(Capabilities.ItemHandler.BLOCK, p.relative(d), d.getOpposite());
            if (h == null)
                continue;
            for (int i = 0; i < h.getSlots(); i++)
                if (h.getStackInSlot(i).is(que) && !h.extractItem(i, 1, false).isEmpty())
                    return true;
        }
        return false;
    }
}
