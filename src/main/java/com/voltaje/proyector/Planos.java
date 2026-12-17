package com.voltaje.proyector;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.voltaje.VoltajeBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Los planos que enseña el proyector. Las posiciones son "a la derecha, arriba, hacia delante" contando desde el
 * bloque que hay justo delante del proyector.
 */
public final class Planos {

    public record Pieza(BlockPos pos, Supplier<? extends Block> bloque, boolean miraAlProyector) {
    }

    public record Plano(String nombre, List<Pieza> piezas) {
    }

    private static List<Plano> planos;

    private Planos() {
    }

    public static List<Plano> todos() {
        if (planos == null)
            planos = crear();
        return planos;
    }

    /** Dónde va cada pieza en el mundo, y con qué estado. */
    public static BlockPos donde(BlockPos proyector, Direction frente, BlockPos local) {
        Direction derecha = frente.getClockWise();
        return proyector.relative(frente, 1 + local.getZ()).relative(derecha, local.getX()).above(local.getY());
    }

    public static BlockState estado(Pieza p, Direction frente) {
        BlockState st = p.bloque().get().defaultBlockState();
        if (p.miraAlProyector() && st.hasProperty(BlockStateProperties.HORIZONTAL_FACING))
            st = st.setValue(BlockStateProperties.HORIZONTAL_FACING, frente.getOpposite());
        return st;
    }

    private static class B {
        final List<Pieza> l = new ArrayList<>();

        B p(int x, int y, int z, Supplier<? extends Block> b) {
            l.add(new Pieza(new BlockPos(x, y, z), b, false));
            return this;
        }

        B c(int x, int y, int z, Supplier<? extends Block> b) {
            l.add(new Pieza(new BlockPos(x, y, z), b, true));
            return this;
        }

        /** Cubo hueco de 3x3x3 con el controlador en el centro de la cara de delante. */
        B cubo(Supplier<? extends Block> pared, Supplier<? extends Block> ctrl, Supplier<? extends Block> centro) {
            for (int x = -1; x <= 1; x++)
                for (int y = 0; y <= 2; y++)
                    for (int z = 0; z <= 2; z++) {
                        if (x == 0 && y == 1 && z == 1) {
                            if (centro != null)
                                p(x, y, z, centro);
                        } else if (x == 0 && y == 1 && z == 0)
                            c(x, y, z, ctrl);
                        else
                            p(x, y, z, pared);
                    }
            return this;
        }
    }

    private static List<Plano> crear() {
        List<Plano> t = new ArrayList<>();
        t.add(new Plano("Reactor de fusión", new B().cubo(VoltajeBlocks.REACTOR_CARCASA, VoltajeBlocks.REACTOR_CONTROLADOR, null).l));
        B bat = new B().cubo(VoltajeBlocks.BATERIA_GIGANTE_CARCASA, VoltajeBlocks.BATERIA_GIGANTE, VoltajeBlocks.CELDA_BATERIA);
        bat.l.removeIf(pz -> pz.pos().equals(new BlockPos(-1, 1, 1)) || pz.pos().equals(new BlockPos(1, 1, 1)));
        bat.p(-1, 1, 1, VoltajeBlocks.BATERIA_GIGANTE_PUERTO).p(1, 1, 1, VoltajeBlocks.BATERIA_GIGANTE_PUERTO);
        t.add(new Plano("Batería gigante (la más pequeña)", bat.l));
        t.add(new Plano("Fundición industrial", new B().cubo(VoltajeBlocks.CARCASA_FUNDICION, VoltajeBlocks.FUNDICION, null).l));
        B presa = new B();
        for (int x = -1; x <= 1; x++)
            for (int y = 0; y <= 2; y++)
                if (x == 0 && y == 1)
                    presa.c(x, y, 0, VoltajeBlocks.PRESA);
                else if (y == 0)
                    presa.p(x, y, 0, VoltajeBlocks.COMPUERTA_PRESA);
                else
                    presa.p(x, y, 0, VoltajeBlocks.MURO_PRESA);
        t.add(new Plano("Presa hidroeléctrica (el agua va detrás)", presa.l));
        B acel = new B();
        for (int x = -2; x <= 2; x++)
            for (int z = 0; z <= 4; z++)
                if (x == -2 || x == 2 || z == 0 || z == 4)
                    acel.p(x, 0, z, x == 0 && z == 0 ? VoltajeBlocks.INYECTOR : VoltajeBlocks.IMAN_ACELERADOR);
        t.add(new Plano("Acelerador de partículas (el más pequeño)", acel.l));
        t.add(new Plano("Bobina Tesla gigante", new B().p(0, 0, 1, VoltajeBlocks.TESLA_GIGANTE).p(0, 1, 1, VoltajeBlocks.ESPIRA_TESLA)
                .p(0, 2, 1, VoltajeBlocks.ESPIRA_TESLA).p(0, 3, 1, VoltajeBlocks.ESPIRA_TESLA).p(0, 4, 1, VoltajeBlocks.TOROIDE_TESLA).l));
        B cup = new B().p(0, 0, 1, VoltajeBlocks.CUPULA);
        for (int x = -1; x <= 1; x++)
            for (int z = 0; z <= 2; z++)
                if (x != 0 || z != 1)
                    cup.p(x, 0, z, VoltajeBlocks.AMPLIFICADOR_CUPULA);
        t.add(new Plano("Cúpula de fuerza", cup.l));
        t.add(new Plano("Torre de destilación", new B().p(0, 0, 1, VoltajeBlocks.DESTILACION).p(0, 1, 1, VoltajeBlocks.SECCION_DESTILACION)
                .p(0, 2, 1, VoltajeBlocks.SECCION_DESTILACION).p(0, 3, 1, VoltajeBlocks.SECCION_DESTILACION).l));
        B aero = new B();
        for (int y = 0; y < 8; y++)
            aero.p(0, y, 1, VoltajeBlocks.MASTIL_AERO);
        aero.c(0, 8, 1, VoltajeBlocks.GONDOLA);
        t.add(new Plano("Aerogenerador gigante", aero.l));
        B sol = new B();
        for (int y = 0; y < 4; y++)
            sol.p(0, y, 2, VoltajeBlocks.CELOSIA);
        sol.p(0, 4, 2, VoltajeBlocks.RECEPTOR_SOLAR).p(-2, 0, 0, VoltajeBlocks.HELIOSTATO).p(2, 0, 0, VoltajeBlocks.HELIOSTATO)
                .p(-2, 0, 4, VoltajeBlocks.HELIOSTATO).p(2, 0, 4, VoltajeBlocks.HELIOSTATO);
        t.add(new Plano("Torre solar", sol.l));
        return t;
    }
}
