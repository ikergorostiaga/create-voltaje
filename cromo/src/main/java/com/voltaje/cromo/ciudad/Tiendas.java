package com.voltaje.cromo.ciudad;

import com.voltaje.cromo.ciudad.Plano.Barrio;
import com.voltaje.cromo.ciudad.Plano.Local;
import com.voltaje.cromo.ciudad.Plano.Manzana;
import com.voltaje.cromo.ciudad.bloque.AnuncioBlock;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;

/** Los locales a pie de calle, de 12 de ancho por 11 de fondo. Se dibujan todos mirando al norte (v = 0 es el escaparate) y el marco los gira. */
final class Tiendas {

    private Tiendas() {
    }

    private static BlockState de(String id) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id)).defaultBlockState();
    }

    private static <T extends Comparable<T>> BlockState con(BlockState st, Property<T> p, T v) {
        return st.hasProperty(p) ? st.setValue(p, v) : st;
    }

    private static BlockState mira(Block b, Direction d) {
        return con(con(b.defaultBlockState(), HorizontalDirectionalBlock.FACING, d), BlockStateProperties.FACING, d);
    }

    private static BlockState escalon(Block b, Direction d) {
        return b.defaultBlockState().setValue(StairBlock.FACING, d);
    }

    private static CompoundTag quien(int oficio) {
        CompoundTag t = new CompoundTag();
        t.putString("id", "voltaje_cromo:ciudadano");
        t.putInt("Oficio", oficio);
        t.putBoolean("PersistenceRequired", true);
        return t;
    }

    private static CompoundTag pandillero(int banda, int clase) {
        CompoundTag t = new CompoundTag();
        t.putString("id", "voltaje_cromo:pandillero");
        t.putInt("Banda", banda);
        t.putInt("Clase", clase);
        t.putBoolean("PersistenceRequired", true);
        return t;
    }

    private static CompoundTag cofre(String que) {
        CompoundTag t = new CompoundTag();
        t.putString("id", "minecraft:barrel");
        t.putString("LootTable", "voltaje_cromo:chests/" + que);
        return t;
    }

    static void poner(Pintor p, Manzana m, int n, Pintor.Marco f) {
        Local que = m.local(n);
        BlockState muro = switch (que) {
            case FIDEOS -> Blocks.DARK_OAK_PLANKS.defaultBlockState();
            case BAR_NEON -> Blocks.PURPLE_CONCRETE.defaultBlockState();
            case RECREATIVOS -> Blocks.BLUE_CONCRETE.defaultBlockState();
            case CLINICA, TIENDA -> Blocks.WHITE_CONCRETE.defaultBlockState();
            case CONCESIONARIO -> Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState();
            case BAR_OXIDO, EMPENOS -> CiudadBlocks.CHAPA.getDefaultState();
            default -> CiudadBlocks.PANEL.getDefaultState();
        }, zocalo = switch (que) {
            case FIDEOS -> Blocks.CRIMSON_PLANKS.defaultBlockState();
            case BAR_NEON -> Blocks.PURPUR_BLOCK.defaultBlockState();
            case RECREATIVOS -> Blocks.BLACK_CONCRETE.defaultBlockState();
            case CLINICA -> Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState();
            case TIENDA -> Blocks.LIME_CONCRETE.defaultBlockState();
            case BAR_OXIDO -> Blocks.CUT_COPPER.defaultBlockState();
            case EMPENOS -> Blocks.SPRUCE_PLANKS.defaultBlockState();
            default -> Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        }, poste = switch (que) {
            case FIDEOS -> Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState();
            case BAR_OXIDO, EMPENOS -> Blocks.EXPOSED_CUT_COPPER.defaultBlockState();
            case CLINICA, TIENDA -> Blocks.QUARTZ_PILLAR.defaultBlockState();
            default -> Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        }, suelo = switch (que) {
            case FIDEOS, BAR_OXIDO, EMPENOS -> Blocks.DARK_OAK_PLANKS.defaultBlockState();
            case BAR_NEON, RECREATIVOS -> Blocks.BLACK_GLAZED_TERRACOTTA.defaultBlockState();
            case CLINICA, TIENDA, CONCESIONARIO -> Blocks.SMOOTH_QUARTZ.defaultBlockState();
            default -> Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        };
        int color = switch (que) {
            case FIDEOS -> 6;
            case ARMERIA -> 5;
            case ELECTRONICA, CLINICA -> 0;
            case BAR_NEON -> 1;
            case TIENDA -> 4;
            case CONCESIONARIO -> 7;
            case BAR_OXIDO -> 5;
            case EMPENOS -> 3;
            case RECREATIVOS -> 2;
        };
        // la caja del local: paredes, suelo, y el techo con dos tiras de luz
        f.caja(0, 1, 0, 11, 6, 10, muro);
        f.caja(1, 1, 1, 10, 6, 9, Edificios.AIRE);
        f.caja(0, 0, 0, 11, 0, 10, suelo);
        f.caja(1, 6, 1, 10, 6, 9, muro);
        for (int u : new int[] { 3, 8 })
            f.caja(u, 6, 3, u, 6, 7, Edificios.luz(que == Local.BAR_NEON || que == Local.RECREATIVOS ? color + (u == 3 ? 0 : 1) : 7));
        // el zócalo, los postes y una tira de neón arriba, a los dos lados
        for (int u : new int[] { 0, 11 }) {
            f.caja(u, 1, 1, u, 1, 9, zocalo);
            f.caja(u, 5, 1, u, 5, 9, Edificios.luz(color));
            for (int v = 1; v <= 9; v += 4)
                f.caja(u, 1, v, u, 5, v, poste);
        }
        f.caja(1, 1, 10, 10, 1, 10, zocalo);
        // y un anuncio en cada pared
        if (que != Local.EMPENOS)
            cartel(f, 1, 6, Direction.EAST, 6 + m.azar(110 + n, 6));
        cartel(f, 10, 3, Direction.WEST, 6 + m.azar(120 + n, 6));
        // el escaparate y la puerta
        BlockState vidrio = (que == Local.BAR_NEON || que == Local.RECREATIVOS ? Blocks.PURPLE_STAINED_GLASS : Blocks.GLASS).defaultBlockState();
        f.caja(1, 2, 0, 3, 4, 0, vidrio);
        f.caja(8, 2, 0, 10, 4, 0, vidrio);
        f.caja(5, 1, 0, 6, 3, 0, Edificios.AIRE);
        f.caja(4, 1, 0, 4, 4, 0, Edificios.luz(color));
        f.caja(7, 1, 0, 7, 4, 0, Edificios.luz(color));
        f.caja(5, 4, 0, 6, 4, 0, Edificios.luz(color));
        // el rótulo, encima
        CompoundTag t = new CompoundTag();
        t.putString("id", "voltaje_cromo:anuncio");
        t.putInt("Cual", 16 + que.ordinal());
        t.putInt("Ancho", 8);
        t.putInt("Alto", 2);
        f.b(6, 5, -1, CiudadBlocks.ANUNCIO.getDefaultState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH).setValue(AnuncioBlock.SUELO, false), t);
        switch (que) {
            case FIDEOS -> fideos(m, f);
            case ARMERIA -> armeria(m, f);
            case ELECTRONICA -> electronica(m, f);
            case BAR_NEON -> bar(m, f, true);
            case CLINICA -> clinica(m, f);
            case TIENDA -> tienda(m, f);
            case CONCESIONARIO -> concesionario(m, f);
            case BAR_OXIDO -> bar(m, f, false);
            case EMPENOS -> empenos(m, f);
            case RECREATIVOS -> recreativos(m, f);
        }
    }

    private static void cartel(Pintor.Marco f, int u, int v, Direction mira, int cual) {
        CompoundTag t = new CompoundTag();
        t.putString("id", "voltaje_cromo:anuncio");
        t.putInt("Cual", cual);
        t.putInt("Ancho", 4);
        t.putInt("Alto", 2);
        f.b(u, 3, v, CiudadBlocks.ANUNCIO.getDefaultState().setValue(HorizontalDirectionalBlock.FACING, mira).setValue(AnuncioBlock.SUELO, false), t);
    }

    /** Un mostrador de lado a lado, con hueco para pasar por la derecha. De un bloque de alto, para que se vea a quien atiende. */
    private static void mostrador(Pintor.Marco f, int v, Block de) {
        f.caja(1, 1, v, 8, 1, v, de.defaultBlockState());
    }

    private static void fideos(Manzana m, Pintor.Marco f) {
        mostrador(f, 5, Blocks.CRIMSON_PLANKS);
        for (int u = 2; u <= 8; u += 2)
            f.b(u, 1, 4, escalon(Blocks.DARK_OAK_STAIRS, Direction.NORTH));
        for (int u = 1; u <= 4; u++)
            f.b(u, 1, 9, con(mira(u % 2 == 0 ? Blocks.SMOKER : Blocks.FURNACE, Direction.NORTH), BlockStateProperties.LIT, true));
        f.b(5, 1, 9, Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON, 3));
        f.b(7, 1, 9, Blocks.BARREL.defaultBlockState(), cofre("fideos"));
        f.b(8, 1, 9, Blocks.BARREL.defaultBlockState());
        f.b(8, 2, 9, Blocks.BARREL.defaultBlockState());
        for (int u = 2; u <= 8; u += 3)
            f.b(u, 5, 5, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        f.b(5, 2, 5, Blocks.CAKE.defaultBlockState());
        for (int v = 1; v <= 3; v += 2) {
            f.b(10, 1, v, escalon(Blocks.DARK_OAK_STAIRS, Direction.EAST));
            f.b(1, 1, v, escalon(Blocks.DARK_OAK_STAIRS, Direction.WEST));
        }
        f.gente(4.5, 1, 7.5, 0, quien(CiudadanoEntity.FIDEOS));
        f.gente(2, 1, 2.5, 180, quien(CiudadanoEntity.PASEANTE));
    }

    private static void armeria(Manzana m, Pintor.Marco f) {
        mostrador(f, 5, Blocks.IRON_BLOCK);
        for (int u = 1; u <= 10; u++) {
            f.b(u, 2, 9, con(Blocks.IRON_BARS.defaultBlockState(), BlockStateProperties.EAST, true));
            f.b(u, 1, 9, u % 3 == 0 ? Blocks.SMITHING_TABLE : u % 3 == 1 ? Blocks.TARGET : Blocks.BARREL);
        }
        f.caja(1, 4, 9, 10, 4, 9, Edificios.luz(5));
        f.b(1, 1, 1, mira(Blocks.ANVIL, Direction.NORTH));
        f.b(10, 1, 1, Blocks.GRINDSTONE.defaultBlockState());
        f.b(1, 1, 3, Blocks.TNT);
        f.b(3, 2, 5, Blocks.LANTERN);
        f.gente(4.5, 1, 7, 0, quien(CiudadanoEntity.ARMERIA));
    }

    private static void electronica(Manzana m, Pintor.Marco f) {
        mostrador(f, 5, Blocks.CYAN_CONCRETE);
        BlockState tele = con(de("voltaje:tele"), HorizontalDirectionalBlock.FACING, Direction.NORTH);
        for (int u = 1; u <= 10; u++)
            for (int y = 1; y <= 3; y++)
                f.b(u, y, 9, (u + y) % 3 == 0 ? tele : (u + y) % 3 == 1 ? de("voltaje:bloque_acero").isAir() ? Blocks.IRON_BLOCK.defaultBlockState() : de("voltaje:bloque_acero") : Blocks.BOOKSHELF.defaultBlockState());
        f.b(1, 1, 2, con(de("voltaje:equipo_sonido"), HorizontalDirectionalBlock.FACING, Direction.EAST));
        f.b(1, 1, 3, Blocks.REDSTONE_LAMP);
        f.b(10, 1, 2, Blocks.JUKEBOX);
        f.b(10, 1, 3, Blocks.NOTE_BLOCK);
        f.b(3, 2, 5, Blocks.COMPARATOR);
        f.b(6, 2, 5, Blocks.REPEATER);
        f.gente(4.5, 1, 7, 0, quien(CiudadanoEntity.ELECTRONICA));
    }

    /** El bar de una banda. Detrás de la barra está quien reparte los encargos. */
    private static void bar(Manzana m, Pintor.Marco f, boolean neon) {
        Block tabla = neon ? Blocks.PURPUR_BLOCK : Blocks.CUT_COPPER, losa = neon ? Blocks.PURPUR_SLAB : Blocks.CUT_COPPER_SLAB;
        int c = neon ? 1 : 5;
        // la barra, en ele
        f.caja(4, 1, 5, 10, 1, 5, tabla.defaultBlockState());
        for (int u = 5; u <= 10; u += 2)
            f.b(u, 1, 4, Blocks.IRON_TRAPDOOR);
        for (int u = 4; u <= 10; u++) {
            f.b(u, 1, 9, Blocks.BARREL);
            f.b(u, 2, 9, u % 2 == 0 ? Blocks.BREWING_STAND : Blocks.POTTED_WARPED_ROOTS);
            f.b(u, 3, 9, Edificios.losa(losa, true));
        }
        f.caja(4, 4, 9, 10, 4, 9, Edificios.luz(c));
        f.caja(4, 5, 9, 10, 5, 9, Edificios.luz(c + 1));
        // los reservados de la izquierda
        for (int v = 2; v <= 8; v += 3) {
            f.b(1, 1, v, escalon(neon ? Blocks.PURPUR_STAIRS : Blocks.CUT_COPPER_STAIRS, Direction.WEST));
            f.b(2, 1, v + 1, Blocks.POLISHED_BLACKSTONE_WALL);
            f.b(2, 2, v + 1, Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);
        }
        f.b(10, 1, 1, neon ? con(de("voltaje:maquina_recreativa"), HorizontalDirectionalBlock.FACING, Direction.WEST) : Blocks.JUKEBOX.defaultBlockState());
        if (!neon) {
            f.b(1, 5, 4, Blocks.CHAIN);
            f.b(10, 5, 7, Blocks.CHAIN);
            f.b(9, 1, 1, Blocks.ANVIL);
        }
        f.b(7, 2, 5, Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.LIT, true));
        f.gente(7, 1, 7, 0, quien(neon ? CiudadanoEntity.JEFE_NEON : CiudadanoEntity.JEFE_OXIDO));
        f.gente(2.2, 1, 6.2, 60, pandillero(neon ? 0 : 1, 0));
        f.gente(3, 1, 3, 200, pandillero(neon ? 0 : 1, 1));
    }

    private static void clinica(Manzana m, Pintor.Marco f) {
        BlockState sillon = con(de("voltaje_cromo:sillon_operaciones"), HorizontalDirectionalBlock.FACING, Direction.NORTH);
        CompoundTag t = new CompoundTag();
        t.putString("id", "voltaje_cromo:sillon_operaciones");
        t.putInt("Energia", 150_000);
        for (Property<?> p : sillon.getProperties())
            if (p.getName().equals("parte")) {
                f.b(8, 1, 6, parte(sillon, p, "pies"), t);
                f.b(8, 1, 7, parte(sillon, p, "cabecera"));
            }
        mostrador(f, 3, Blocks.SMOOTH_QUARTZ);
        f.caja(5, 1, 3, 8, 1, 3, Edificios.AIRE);
        for (int u = 1; u <= 4; u++)
            f.b(u, 1, 9, u == 2 ? Blocks.BREWING_STAND : Blocks.BARREL);
        f.b(5, 1, 9, Blocks.BARREL.defaultBlockState(), cofre("clinica"));
        f.caja(1, 3, 9, 10, 3, 9, Edificios.luz(0));
        f.b(10, 1, 9, Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON, 3));
        f.caja(10, 1, 5, 10, 3, 5, Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState());
        CompoundTag c = new CompoundTag();
        c.putString("id", "voltaje_cromo:cirujano");
        c.putBoolean("PersistenceRequired", true);
        f.gente(3, 1, 6, 0, c);
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static BlockState parte(BlockState st, Property p, String valor) {
        return (BlockState) p.getValue(valor).map(v -> st.setValue(p, (Comparable) v)).orElse(st);
    }

    private static void tienda(Manzana m, Pintor.Marco f) {
        mostrador(f, 7, Blocks.LIME_CONCRETE);
        for (int u : new int[] { 2, 9 })
            for (int v = 2; v <= 5; v++) {
                f.b(u, 1, v, Blocks.BARREL);
                f.b(u, 2, v, new Block[] { Blocks.MELON, Blocks.PUMPKIN, Blocks.DRIED_KELP_BLOCK, Blocks.HONEYCOMB_BLOCK }[(v + u) % 4]);
            }
        f.b(1, 1, 1, CiudadBlocks.BEBIDAS.getDefaultState().setValue(HorizontalDirectionalBlock.FACING, Direction.EAST));
        f.b(10, 1, 1, CiudadBlocks.CAJERO.getDefaultState().setValue(HorizontalDirectionalBlock.FACING, Direction.WEST));
        for (int u = 1; u <= 8; u++)
            f.b(u, 1, 9, con(de("voltaje:nevera"), HorizontalDirectionalBlock.FACING, Direction.NORTH).isAir() || u % 2 == 0 ? Blocks.BARREL.defaultBlockState() : Blocks.BLUE_ICE.defaultBlockState());
        f.gente(4.5, 1, 8, 0, quien(CiudadanoEntity.TIENDA));
        f.gente(5, 1, 3.5, 90, quien(CiudadanoEntity.PASEANTE));
    }

    /** El concesionario: un coche en el escaparate y el catálogo en la pared. */
    private static void concesionario(Manzana m, Pintor.Marco f) {
        f.caja(1, 0, 1, 6, 0, 6, Edificios.asfalto(0));
        for (int u = 1; u <= 6; u += 5)
            for (int v = 1; v <= 6; v += 5)
                f.b(u, 0, v, Edificios.luz(0));
        f.caja(8, 1, 6, 10, 1, 6, Blocks.SMOOTH_QUARTZ.defaultBlockState());
        f.b(9, 2, 6, Blocks.DAYLIGHT_DETECTOR);
        CompoundTag c = new CompoundTag();
        c.putString("id", "voltaje_cromo:aerocoche");
        c.putInt("Modelo", m.azar(100, 3));
        c.putInt("Color", new int[] { 14, 3, 0, 2, 4, 5 }[m.azar(101, 6)]);
        c.putBoolean("Expuesto", true);
        f.gente(3.5, 1.1, 3.5, 0, c);
        f.caja(1, 4, 9, 10, 4, 9, Edificios.luz(0));
        f.gente(9, 1, 7.6, 0, quien(CiudadanoEntity.CONCESIONARIO));
    }

    private static void empenos(Manzana m, Pintor.Marco f) {
        mostrador(f, 5, Blocks.OAK_PLANKS);
        f.caja(1, 3, 5, 8, 4, 5, con(con(Blocks.IRON_BARS.defaultBlockState(), BlockStateProperties.EAST, true), BlockStateProperties.WEST, true));
        f.caja(4, 3, 5, 5, 4, 5, Edificios.AIRE);
        Block[] trastos = { Blocks.NOTE_BLOCK, Blocks.CHISELED_BOOKSHELF, Blocks.BELL, Blocks.DECORATED_POT, Blocks.GOLD_BLOCK, Blocks.JUKEBOX, Blocks.LODESTONE, Blocks.COPPER_BULB, Blocks.LOOM, Blocks.CARTOGRAPHY_TABLE };
        for (int u = 1; u <= 10; u++)
            f.b(u, 1, 9, trastos[u - 1]);
        for (int v = 1; v <= 4; v++) {
            f.b(1, 1, v, Blocks.BARREL);
            f.b(1, 2, v, trastos[(v * 3 + m.azar(102, 5)) % 10]);
        }
        f.gente(4.5, 1, 7, 0, quien(CiudadanoEntity.EMPENOS));
    }

    private static void recreativos(Manzana m, Pintor.Marco f) {
        BlockState maquina = de("voltaje:maquina_recreativa");
        for (int v = 2; v <= 8; v += 2) {
            f.b(1, 1, v, con(maquina, HorizontalDirectionalBlock.FACING, Direction.EAST));
            f.b(10, 1, v, con(maquina, HorizontalDirectionalBlock.FACING, Direction.WEST));
        }
        for (int u = 3; u <= 8; u += 2)
            f.b(u, 1, 9, con(maquina, HorizontalDirectionalBlock.FACING, Direction.NORTH));
        for (int v = 1; v <= 9; v += 4)
            for (int u : new int[] { 0, 11 })
                f.b(u, 5, v, Edificios.luz(v == 5 ? 0 : 1));
        f.b(5, 1, 5, CiudadBlocks.BEBIDAS.getDefaultState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
        f.gente(3, 1, 4, 90, quien(CiudadanoEntity.PASEANTE));
        f.gente(8, 1, 6, -90, quien(CiudadanoEntity.PASEANTE));
        if (m.barrio() == Barrio.NEON)
            f.gente(6, 1, 3, 0, pandillero(0, 2));
    }
}
