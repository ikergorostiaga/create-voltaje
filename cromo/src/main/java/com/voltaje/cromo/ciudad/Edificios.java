package com.voltaje.cromo.ciudad;

import static com.voltaje.cromo.ciudad.Plano.BAJO;
import static com.voltaje.cromo.ciudad.Plano.CALLE;
import static com.voltaje.cromo.ciudad.Plano.MANZANA;
import static com.voltaje.cromo.ciudad.Plano.PISO;
import static com.voltaje.cromo.ciudad.Plano.SOLAR;
import static com.voltaje.cromo.ciudad.Plano.SUELO;

import com.voltaje.cromo.ciudad.Plano.Barrio;
import com.voltaje.cromo.ciudad.Plano.Manzana;
import com.voltaje.cromo.ciudad.Plano.Solar;
import com.voltaje.cromo.ciudad.bloque.AnuncioBlock;
import com.voltaje.cromo.ciudad.bloque.AsfaltoBlock;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/** Quien construye la ciudad: la calle, los rascacielos, las plazas y todo lo que tiene cada manzana. */
final class Edificios {

    static final BlockState AIRE = Blocks.AIR.defaultBlockState();
    private static final int S = SUELO;

    private Edificios() {
    }

    static BlockState luz(int color) {
        CiudadBlocks.Neon[] n = CiudadBlocks.Neon.values();
        return CiudadBlocks.LUZ.get(n[Math.floorMod(color, n.length)]).getDefaultState();
    }

    static BlockState asfalto(int dibujo) {
        return CiudadBlocks.ASFALTO.getDefaultState().setValue(AsfaltoBlock.DIBUJO, dibujo);
    }

    static BlockState losa(Block b, boolean arriba) {
        return b.defaultBlockState().setValue(SlabBlock.TYPE, arriba ? SlabType.TOP : SlabType.BOTTOM);
    }

    /** Un número al azar para un bloque, de 0 a 1. */
    static float suerte(long s, int x, int y, int z) {
        return (Plano.mezcla(s, x, y, z) >>> 40) / (float) (1 << 24);
    }

    /** Un anuncio en una pared: el bloque va en el centro de abajo y el dibujo sale hacia los lados y hacia arriba. */
    static void anuncio(Pintor p, int x, int y, int z, Direction mira, int cual, int ancho, int alto, boolean holograma) {
        CompoundTag t = new CompoundTag();
        t.putString("id", "voltaje_cromo:anuncio");
        t.putInt("Cual", cual);
        t.putInt("Ancho", ancho);
        t.putInt("Alto", alto);
        t.putBoolean("Holo", holograma);
        p.b(x, y, z, CiudadBlocks.ANUNCIO.getDefaultState().setValue(HorizontalDirectionalBlock.FACING, mira).setValue(AnuncioBlock.SUELO, holograma), t);
    }

    // ====================================================================== una manzana

    static void construir(Pintor p, Plano plano, ChunkPos chunk) {
        Manzana m = plano.manzana(Math.floorDiv(chunk.x, 3), Math.floorDiv(chunk.z, 3));
        int x = m.x(), z = m.z(), a = m.sx(), b = m.sz();
        // lo de abajo
        p.caja(x, 0, z, x + MANZANA - 1, 0, z + MANZANA - 1, Blocks.BEDROCK.defaultBlockState());
        p.caja(x, 1, z, x + MANZANA - 1, S - 8, z + MANZANA - 1, Blocks.DEEPSLATE.defaultBlockState());
        p.caja(x, S - 7, z, x + MANZANA - 1, S - 1, z + MANZANA - 1, Blocks.STONE.defaultBlockState());
        calle(p, plano, m, x, z);
        p.caja(a, S, b, a + SOLAR - 1, S, b + SOLAR - 1, CiudadBlocks.ACERA.getDefaultState());
        solar(p, plano, m, a, b);
        // los rótulos y los toldos de las fachadas del sur y del este salen a la calle de la manzana siguiente
        if (Math.floorMod(chunk.x, 3) == 0) {
            Manzana o = plano.manzana(m.i() - 1, m.j());
            solar(p, plano, o, o.sx(), o.sz());
        }
        if (Math.floorMod(chunk.z, 3) == 0) {
            Manzana n = plano.manzana(m.i(), m.j() - 1);
            solar(p, plano, n, n.sx(), n.sz());
        }
        if (plano.pasarela(m.i(), m.j()))
            pasarela(p, m, x, b);
    }

    private static void solar(Pintor p, Plano plano, Manzana m, int a, int b) {
        switch (m.solar()) {
            case TORRE -> torre(p, plano, m, a, b);
            case SEDE -> sede(p, m, a, b);
            case PAR -> {
                bloque(p, m, a, b, a + 15, b + 33, m.alto(), 0);
                bloque(p, m, a + 18, b, a + 33, b + 33, Math.max(15, m.alto() - 10 - m.azar(3, 5) * PISO), 1);
                callejon(p, m, a + 16, b);
            }
            case CUATRO -> {
                for (int n = 0; n < 4; n++) {
                    int xa = a + n % 2 * 18, za = b + n / 2 * 18;
                    bloque(p, m, xa, za, xa + 15, za + 15, Math.max(10, (m.alto() / 2 / PISO + m.azar(10 + n, 6) - 2) * PISO), n);
                }
                callejon(p, m, a + 16, b);
            }
            case PLAZA -> plaza(p, m, a, b);
            case MERCADO -> mercado(p, m, a, b);
            case APARCAMIENTO -> aparcamiento(p, m, a, b);
        }
    }

    /** La calle del oeste y la del norte: acera, calzada, acera; con farolas, rejillas que echan vapor y pasos de cebra. */
    private static void calle(Pintor p, Plano plano, Manzana m, int x, int z) {
        BlockState acera = CiudadBlocks.ACERA.getDefaultState(), liso = asfalto(0);
        p.caja(x, S, z, x + MANZANA - 1, S, z + CALLE - 1, liso);
        p.caja(x, S, z, x + CALLE - 1, S, z + MANZANA - 1, liso);
        // las rayas, sin entrar en el cruce
        p.caja(x + CALLE + 1, S, z + 7, x + MANZANA - 2, S, z + 7, asfalto(1));
        p.caja(x + 7, S, z + CALLE + 1, x + 7, S, z + MANZANA - 2, asfalto(2));
        p.caja(x + CALLE, S, z + 3, x + CALLE, S, z + 10, asfalto(3));
        p.caja(x + MANZANA - 1, S, z + 3, x + MANZANA - 1, S, z + 10, asfalto(3));
        p.caja(x + 3, S, z + CALLE, x + 10, S, z + CALLE, asfalto(4));
        p.caja(x + 3, S, z + MANZANA - 1, x + 10, S, z + MANZANA - 1, asfalto(4));
        for (int k : new int[] { 0, 11 }) {
            p.caja(x + CALLE, S, z + k, x + MANZANA - 1, S, z + k + 2, acera);
            p.caja(x + k, S, z + CALLE, x + k + 2, S, z + MANZANA - 1, acera);
            for (int q : new int[] { 0, 11 })
                p.caja(x + k, S, z + q, x + k + 2, S, z + q + 2, acera);
        }
        int color = m.barrio() == Barrio.CENTRO ? 7 : m.barrio() == Barrio.DESGUACE ? 5 : m.barrio() == Barrio.COLMENAS ? 3 : 1;
        for (int k = 0; k < 3; k++) {
            int u = CALLE + 4 + k * 13;
            farola(p, x + u, z + 2, Direction.SOUTH, color);
            farola(p, x + u - 6, z + 11, Direction.NORTH, color);
            farola(p, x + 2, z + u, Direction.EAST, color);
            farola(p, x + 11, z + u - 6, Direction.WEST, color);
        }
        for (int k = 0; k < 2; k++) {
            if (m.azar(40 + k) < 0.7f)
                p.b(x + CALLE + 3 + m.azar(42 + k, 28), S, z + 4 + m.azar(44 + k, 6), CiudadBlocks.REJILLA.getDefaultState());
            if (m.azar(50 + k) < 0.7f)
                p.b(x + 4 + m.azar(52 + k, 6), S, z + CALLE + 3 + m.azar(54 + k, 28), CiudadBlocks.REJILLA.getDefaultState());
        }
        // cosas por la acera, pegadas a las fachadas
        if (m.azar(60) < 0.55f)
            p.b(x + CALLE + 17 + (m.azar(61) < 0.5f ? 5 : -5), S + 1, z + 13, CiudadBlocks.CAJERO.getDefaultState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
        for (int k = 0; k < 2; k++)
            if (m.azar(62 + k) < 0.6f)
                p.b(x + 13, S + 1, z + CALLE + 5 + k * 17 + m.azar(64 + k, 7), CiudadBlocks.BEBIDAS.getDefaultState().setValue(HorizontalDirectionalBlock.FACING, Direction.WEST));
    }

    private static void farola(Pintor p, int x, int z, Direction hacia, int color) {
        BlockState poste = Blocks.POLISHED_BLACKSTONE_WALL.defaultBlockState(), brazo = losa(Blocks.POLISHED_BLACKSTONE_SLAB, true);
        p.caja(x, S + 1, z, x, S + 6, z, poste);
        p.b(x, S + 7, z, brazo);
        p.b(x + hacia.getStepX(), S + 7, z + hacia.getStepZ(), brazo);
        p.b(x + hacia.getStepX() * 2, S + 7, z + hacia.getStepZ() * 2, luz(color));
    }

    /** El callejón de dos bloques entre dos edificios: basura, tuberías y una bombilla que casi no alumbra. */
    private static void callejon(Pintor p, Manzana m, int x, int z) {
        BlockState suelo = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        p.caja(x, S, z, x + 1, S, z + SOLAR - 1, suelo);
        if (m.solar() == Solar.CUATRO)
            p.caja(m.sx(), S, z + 16, m.sx() + SOLAR - 1, S, z + 17, suelo);
        for (int k = 3; k < SOLAR - 2; k += 4) {
            float r = m.azar(80 + k);
            int l = x + (r < 0.5f ? 0 : 1);
            if (k >= 14 && k <= 19)
                continue;
            if (r * 10 % 1 < 0.35f)
                p.b(l, S + 1, z + k, Blocks.BARREL.defaultBlockState());
            else if (r * 10 % 1 < 0.6f)
                p.b(l, S + 1, z + k, Blocks.CAULDRON.defaultBlockState());
            else if (r * 10 % 1 < 0.75f)
                p.b(l, S + 1, z + k, Blocks.COBWEB.defaultBlockState());
        }
        for (int k = 6; k < SOLAR; k += 11)
            p.caja(x, S + 9, z + k, x + 1, S + 9, z + k, luz(m.color() + k));
    }

    // ====================================================================== los rascacielos

    /** Una torre que ocupa todo el solar: vestíbulo que lo cruza, cuatro locales y pisos hasta la azotea. */
    private static void torre(Pintor p, Plano plano, Manzana m, int a, int b) {
        int x1 = a + SOLAR - 1, z1 = b + SOLAR - 1;
        BlockState muro = muro(m);
        bajo(p, m, a, b, x1, z1, muro);
        // el vestíbulo, de norte a sur
        vestibulo(p, m, a + 13, b, a + 20, z1, muro);
        for (int n = 0; n < 4; n++)
            Tiendas.poner(p, m, n, n < 2 ? p.marco(a + (n == 0 ? 1 : 21), b, false) : p.marco(a + (n == 2 ? 12 : 32), z1, true));
        cuerpo(p, m, a, b, x1, z1, S + BAJO, m.alto(), m.estilo());
        int base = S + BAJO, techo = base + m.alto();
        raya(p, m, a, b, x1, z1);
        if (plano.pasarela(m.i(), m.j()))
            p.caja(a, S + BAJO + 21, b + 16, a + 1, S + BAJO + 23, b + 17, AIRE);
        if (plano.pasarela(m.i() + 1, m.j()))
            p.caja(x1 - 1, S + BAJO + 21, b + 16, x1, S + BAJO + 23, b + 17, AIRE);
        // el elevador: el vestíbulo, el piso de la pasarela, uno con gente y la azotea
        int ex = a + 16, ez = b + 17;
        p.b(ex, S, ez, CiudadBlocks.ELEVADOR.getDefaultState());
        int amueblado = base + (m.alto() / PISO / 2 + 1) * PISO, medio = base + 20;
        if (m.estilo() == 4) {
            // el megaedificio: la terraza del hueco y el primer piso que tiene encima
            medio = base + Mth.floor(m.alto() * 0.45f / PISO) * PISO;
            amueblado = Math.min(techo - 10, medio + 20) + PISO;
        }
        for (int y : m.alto() >= 40 || m.estilo() == 4 ? new int[] { medio, amueblado } : new int[] { amueblado }) {
            if (y >= techo - 2)
                continue;
            p.caja(ex - 1, y + 1, ez - 1, ex + 1, y + 3, ez + 1, AIRE);
            p.b(ex, y, ez, CiudadBlocks.ELEVADOR.getDefaultState());
        }
        if (amueblado < techo - 4 && amueblado != medio)
            piso(p, m, a + 6, b + 6, x1 - 6, z1 - 6, amueblado);
        p.caja(ex, techo + 1, ez, ex, techo + 3, ez, AIRE);
        p.b(ex, techo, ez, CiudadBlocks.ELEVADOR.getDefaultState());
    }

    private static BlockState muro(Manzana m) {
        return switch (m.barrio()) {
            case CENTRO, NEON -> CiudadBlocks.PANEL.getDefaultState();
            case COLMENAS -> CiudadBlocks.HORMIGON.getDefaultState();
            case DESGUACE -> CiudadBlocks.CHAPA.getDefaultState();
        };
    }

    /** La planta baja: las paredes, el suelo y el techo. */
    private static void bajo(Pintor p, Manzana m, int x0, int z0, int x1, int z1, BlockState muro) {
        p.caja(x0, S, z0, x1, S, z1, Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        p.muros(x0, S + 1, z0, x1, S + BAJO - 1, z1, muro);
        p.caja(x0, S + BAJO, z0, x1, S + BAJO, z1, muro);
        p.caja(x0 + 1, S + 1, z0 + 11, x0 + 11, S + BAJO - 1, z1 - 11, Blocks.STONE.defaultBlockState());
        if (x1 - x0 > 20)
            p.caja(x1 - 11, S + 1, z0 + 11, x1 - 1, S + BAJO - 1, z1 - 11, Blocks.STONE.defaultBlockState());
    }

    /** Una raya de luz da la vuelta al edificio por encima de los escaparates. */
    private static void raya(Pintor p, Manzana m, int x0, int z0, int x1, int z1) {
        p.muros(x0, S + BAJO, z0, x1, S + BAJO, z1, luz(m.color()));
    }

    private static void vestibulo(Pintor p, Manzana m, int x0, int z0, int x1, int z1, BlockState muro) {
        p.caja(x0, S + 1, z0 + 1, x0, S + BAJO - 1, z1 - 1, muro);
        p.caja(x1, S + 1, z0 + 1, x1, S + BAJO - 1, z1 - 1, muro);
        p.caja(x0 + 1, S + 1, z0, x1 - 1, S + BAJO - 1, z1, AIRE);
        boolean pobre = m.barrio() == Barrio.DESGUACE || m.barrio() == Barrio.COLMENAS;
        p.caja(x0 + 1, S, z0, x1 - 1, S, z1, (pobre ? Blocks.DEEPSLATE_TILES : Blocks.POLISHED_BLACKSTONE).defaultBlockState());
        for (int z = z0 + 2; z < z1; z += 5) {
            p.caja(x0 + 3, S + BAJO, z, x1 - 3, S + BAJO, z + 1, luz(pobre ? 7 : m.color()));
            if (!pobre) {
                p.b(x0 + 1, S + 1, z, Blocks.QUARTZ_PILLAR.defaultBlockState());
                p.b(x1 - 1, S + 1, z, Blocks.QUARTZ_PILLAR.defaultBlockState());
                p.b(x0 + 1, S + 2, z, Blocks.POTTED_WARPED_FUNGUS.defaultBlockState());
                p.b(x1 - 1, S + 2, z, Blocks.POTTED_CRIMSON_FUNGUS.defaultBlockState());
            }
        }
        for (int z : new int[] { z0, z1 }) {
            BlockState vidrio = Blocks.BLACK_STAINED_GLASS.defaultBlockState();
            p.caja(x0 + 1, S + 4, z, x1 - 1, S + BAJO - 1, z, vidrio);
            p.caja(x0 + 1, S + 1, z, x0 + 1, S + 3, z, luz(m.color()));
            p.caja(x1 - 1, S + 1, z, x1 - 1, S + 3, z, luz(m.color()));
        }
    }

    /** Lo que sube desde la planta baja: las plantas y la fachada de cada estilo. */
    private static void cuerpo(Pintor p, Manzana m, int x0, int z0, int x1, int z1, int base, int alto, int estilo) {
        int techo = base + alto;
        switch (estilo) {
            case 1 -> {
                // escalonada: se va metiendo hacia dentro, y acaba en una aguja
                int c1 = base + Mth.floor(alto * 0.5f / PISO) * PISO, c2 = base + Mth.floor(alto * 0.8f / PISO) * PISO;
                prisma(p, m, x0, z0, x1, z1, base, c1, 1);
                terraza(p, m, x0, z0, x1, z1, c1);
                prisma(p, m, x0 + 4, z0 + 4, x1 - 4, z1 - 4, c1, c2, 1);
                terraza(p, m, x0 + 4, z0 + 4, x1 - 4, z1 - 4, c2);
                prisma(p, m, x0 + 8, z0 + 8, x1 - 8, z1 - 8, c2, techo, 1);
                azotea(p, m, x0 + 8, z0 + 8, x1 - 8, z1 - 8, techo, false);
                aguja(p, m, x0 + 12, z0 + 12, techo);
                return;
            }
            case 2 -> {
                cilindro(p, m, x0, z0, base, techo);
                azotea(p, m, x0 + 6, z0 + 6, x1 - 6, z1 - 6, techo, true);
                return;
            }
            case 4 -> {
                // un megaedificio con un hueco enorme en medio, por donde pasan los coches
                int h0 = base + Mth.floor(alto * 0.45f / PISO) * PISO, h1 = Math.min(techo - 10, h0 + 20);
                prisma(p, m, x0, z0, x1, z1, base, h0, 3);
                terraza(p, m, x0, z0, x1, z1, h0);
                for (int k = 0; k < 4; k++) {
                    int xa = k % 2 == 0 ? x0 : x1 - 6, za = k / 2 == 0 ? z0 : z1 - 6;
                    p.caja(xa, h0, za, xa + 6, h1, za + 6, muro(m));
                    p.muros(xa, h0 + 3, za, xa + 6, h0 + 3, za + 6, luz(m.color()));
                    p.muros(xa, h1 - 3, za, xa + 6, h1 - 3, za + 6, luz(m.color() + 1));
                }
                anuncio(p, x0 + 17, h0 + 1, z0 + 12, Direction.NORTH, 12 + m.azar(70, 4), 9, 12, true);
                prisma(p, m, x0, z0, x1, z1, h1, techo, 3);
                p.caja(x0, h1, z0, x1, h1, z1, muro(m));
                p.caja(x0 + 8, h1, z0 + 8, x1 - 8, h1, z1 - 8, luz(m.color()));
                azotea(p, m, x0, z0, x1, z1, techo, true);
                return;
            }
            case 6 -> {
                // torcida: cada dos pisos se corre un bloque
                int[] dx = { 0, 1, 2, 3, 4, 4, 4, 4, 4, 3, 2, 1, 0, 0, 0, 0 }, dz = { 0, 0, 0, 0, 0, 1, 2, 3, 4, 4, 4, 4, 4, 3, 2, 1 };
                int k = 0, xa = x0, za = z0;
                for (int y = base; y < techo; y += PISO * 2, k++) {
                    xa = x0 + dx[k % 16];
                    za = z0 + dz[k % 16];
                    int hasta = Math.min(techo, y + PISO * 2);
                    if (y == base)
                        p.caja(x0, y, z0, x1, y, z1, muro(m));
                    prisma(p, m, xa, za, xa + 29, za + 29, y, hasta, 0);
                    p.muros(xa, y, za, xa + 29, y, za + 29, luz(m.color() + (k % 2)));
                }
                azotea(p, m, xa, za, xa + 29, za + 29, techo, true);
                return;
            }
            default -> prisma(p, m, x0, z0, x1, z1, base, techo, estilo);
        }
        azotea(p, m, x0, z0, x1, z1, techo, x1 - x0 > 20);
    }

    /** Un tramo recto: el forjado de cada piso y las cuatro fachadas. */
    private static void prisma(Pintor p, Manzana m, int x0, int z0, int x1, int z1, int y0, int y1, int estilo) {
        if (!p.toca(x0 - 1, z0 - 1, x1 + 1, z1 + 1))
            return;
        BlockState suelo = Blocks.SMOOTH_STONE.defaultBlockState();
        for (int y = y0; y < y1; y += PISO) {
            p.caja(x0 + 1, y, z0 + 1, x1 - 1, y, z1 - 1, suelo);
            p.caja(x0 + 1, y + 1, z0 + 1, x1 - 1, Math.min(y1 - 1, y + PISO - 1), z1 - 1, AIRE);
        }
        int w = x1 - x0, d = z1 - z0;
        for (int y = y0; y < y1; y++) {
            for (int u = 0; u <= w; u++) {
                p.b(x0 + u, y, z0, fachada(m, estilo, u, w, y - y0, y1 - y0, 0));
                p.b(x0 + u, y, z1, fachada(m, estilo, u, w, y - y0, y1 - y0, 1));
            }
            for (int u = 1; u < d; u++) {
                p.b(x0, y, z0 + u, fachada(m, estilo, u, d, y - y0, y1 - y0, 2));
                p.b(x1, y, z0 + u, fachada(m, estilo, u, d, y - y0, y1 - y0, 3));
            }
        }
        if (estilo == 5)
            balcones(p, m, x0, z0, x1, z1, y0, y1);
        carteles(p, m, x0, z0, x1, z1, y0, y1);
    }

    /** Qué bloque toca en cada punto de la fachada. u: a lo ancho; h: a lo alto desde donde empieza el tramo. */
    private static BlockState fachada(Manzana m, int estilo, int u, int w, int h, int alto, int cara) {
        boolean esquina = u == 0 || u == w;
        int f = Math.min(u, w - u), n = h % PISO;
        BlockState muro = muro(m), hormigon = CiudadBlocks.HORMIGON.getDefaultState(), oficina = CiudadBlocks.VENTANA_OFICINA.getDefaultState(), vivienda = CiudadBlocks.VENTANA_VIVIENDA.getDefaultState();
        switch (estilo) {
            case 0 -> {
                // muro cortina: cristal de arriba abajo, con las esquinas de luz
                if (esquina)
                    return luz(m.color());
                return n == 0 ? muro : f % 6 == 0 && f > 0 ? muro : oficina;
            }
            case 1 -> {
                if (esquina)
                    return muro;
                // nervios de luz verticales
                if (f == 5 || f == 11)
                    return luz(m.color());
                return n == 0 ? muro : f % 3 == 0 ? hormigon : oficina;
            }
            case 3 -> {
                // costillas de hormigón, y una franja de luz cada seis pisos
                if (h % 30 == 28)
                    return luz(m.color());
                return f % 4 < 2 ? muro : n == 0 ? hormigon : n == 4 ? muro : m.barrio() == Barrio.COLMENAS ? vivienda : oficina;
            }
            case 5 -> {
                if (esquina)
                    return hormigon;
                return n == 0 || n == 4 ? hormigon : f % 4 == 1 || f % 4 == 2 ? vivienda : suerte(m.semilla(), u, h, cara) < 0.06f ? muro : hormigon;
            }
            case 7 -> {
                // las naves del Desguace: chapa con parches y pocas ventanas
                if (esquina)
                    return Blocks.POLISHED_BLACKSTONE.defaultBlockState();
                if (n == 2 && f % 5 > 1)
                    return CiudadBlocks.VENTANA_NAVE.getDefaultState();
                float r = suerte(m.semilla(), u, h, cara);
                return r < 0.12f ? Blocks.EXPOSED_CUT_COPPER.defaultBlockState() : r < 0.2f ? hormigon : CiudadBlocks.CHAPA.getDefaultState();
            }
            default -> {
                return n == 0 ? muro : oficina;
            }
        }
    }

    /** Los balcones de las colmenas, con el aire acondicionado y la ropa tendida. */
    private static void balcones(Pintor p, Manzana m, int x0, int z0, int x1, int z1, int y0, int y1) {
        BlockState barra = Blocks.IRON_BARS.defaultBlockState(), losa = losa(Blocks.SMOOTH_STONE_SLAB, false);
        for (int y = y0 + PISO; y < y1 - 1; y += PISO)
            for (int u = x0 + 4; u + 3 < x1; u += 8)
                for (int lado = 0; lado < 2; lado++) {
                    int z = lado == 0 ? z0 - 1 : z1 + 1;
                    float r = suerte(m.semilla(), u, y, lado);
                    if (r < 0.55f) {
                        p.caja(u, y, z, u + 2, y, z, losa);
                        p.caja(u, y + 1, z, u + 2, y + 1, z, barra.setValue(IronBarsBlock.EAST, true).setValue(IronBarsBlock.WEST, true));
                        if (r < 0.2f)
                            p.b(u + 1, y + 2, z, new Block[] { Blocks.RED_CARPET, Blocks.CYAN_CARPET, Blocks.YELLOW_CARPET, Blocks.WHITE_CARPET }[(int) (r * 20)].defaultBlockState());
                    } else if (r < 0.75f)
                        p.b(u + 3, y + 1, z, Blocks.IRON_TRAPDOOR.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, lado == 0 ? Direction.NORTH : Direction.SOUTH)
                                .setValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN, true));
                }
    }

    /** Los anuncios de las fachadas. En el Distrito Neón hay muchos más. */
    private static void carteles(Pintor p, Manzana m, int x0, int z0, int x1, int z1, int y0, int y1) {
        int w = x1 - x0;
        if (y1 - y0 < 14 || w < 12)
            return;
        float hay = switch (m.barrio()) {
            case NEON -> 0.95f;
            case CENTRO -> 0.6f;
            case COLMENAS -> 0.5f;
            case DESGUACE -> 0.35f;
        };
        for (int cara = 0; cara < 4; cara++) {
            Direction d = new Direction[] { Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST }[cara];
            boolean ns = cara < 2;
            for (int k = 0; k < 2; k++) {
                float r = suerte(m.semilla(), cara, k, x0 + y0);
                if (r > hay * (k == 0 ? 1 : 0.6f))
                    continue;
                boolean de_pie = r * 40 % 1 < 0.55f;
                int ancho = de_pie ? w > 20 ? 8 : 6 : w > 20 ? 14 : 10, alto = de_pie ? w > 20 ? 12 : 9 : w > 20 ? 7 : 5;
                int y = y0 + 2 + k * Math.max(14, (y1 - y0) / 3) + (int) (r * 70 % 6);
                if (y + alto >= y1)
                    continue;
                int largo = ns ? w : z1 - z0, u = largo / 2 + (int) ((r * 90 % 1 - 0.5f) * Math.max(0, largo - ancho - 2));
                int cual = de_pie ? (int) (r * 1000) % 6 : 6 + (int) (r * 1000) % 6;
                anuncio(p, ns ? x0 + u : cara == 2 ? x0 - 1 : x1 + 1, y, ns ? cara == 0 ? z0 - 1 : z1 + 1 : z0 + u, d, cual, ancho, alto, false);
            }
        }
    }

    private static void cilindro(Pintor p, Manzana m, int x0, int z0, int base, int techo) {
        double cx = x0 + 16.5, cz = z0 + 16.5;
        BlockState suelo = Blocks.SMOOTH_STONE.defaultBlockState(), muro = muro(m), oficina = CiudadBlocks.VENTANA_OFICINA.getDefaultState(), luz = luz(m.color()), luz2 = luz(m.color() + 1);
        for (int x = x0; x < x0 + SOLAR; x++)
            for (int z = z0; z < z0 + SOLAR; z++) {
                if (!p.toca(x, z, x, z))
                    continue;
                double r = Math.sqrt((x - cx) * (x - cx) + (z - cz) * (z - cz));
                if (r > 16.6)
                    continue;
                boolean borde = r > 15.55;
                for (int y = base; y <= techo; y++) {
                    int n = (y - base) % PISO;
                    p.b(x, y, z, y == techo ? muro : borde ? (y - base) % 25 == 22 ? luz : (y - base) % 25 == 24 ? luz2 : n == 0 ? muro : oficina : n == 0 ? suelo : AIRE);
                }
            }
        for (int k = 0; k < 2; k++)
            if (m.azar(72 + k) < 0.8f)
                anuncio(p, x0 + 16, base + 8 + k * 24, k == 0 ? z0 - 1 : z0 + 34, k == 0 ? Direction.NORTH : Direction.SOUTH, m.azar(74 + k, 6), 8, 12, false);
    }

    private static void terraza(Pintor p, Manzana m, int x0, int z0, int x1, int z1, int y) {
        p.caja(x0, y, z0, x1, y, z1, CiudadBlocks.HORMIGON.getDefaultState());
        p.muros(x0, y, z0, x1, y, z1, luz(m.color()));
        p.muros(x0, y + 1, z0, x1, y + 1, z1, losa(Blocks.POLISHED_BLACKSTONE_SLAB, false));
        for (int k = 3; k < x1 - x0; k += 7) {
            p.b(x0 + k, y + 1, z0 + 2, Blocks.AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
            p.b(x0 + k, y + 1, z1 - 2, Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
        }
    }

    /** Arriba del todo: el pretil, la sala de máquinas, las antenas y, si cabe, un sitio para aterrizar. */
    private static void azotea(Pintor p, Manzana m, int x0, int z0, int x1, int z1, int y, boolean pista) {
        if (!p.toca(x0 - 1, z0 - 1, x1 + 1, z1 + 1))
            return;
        p.caja(x0, y, z0, x1, y, z1, CiudadBlocks.HORMIGON.getDefaultState());
        p.muros(x0, y, z0, x1, y, z1, luz(m.color()));
        p.muros(x0, y + 1, z0, x1, y + 1, z1, muro(m));
        int w = x1 - x0;
        if (pista) {
            // la pista, con una hache
            int px = x0 + 4, pz = z0 + 4;
            BlockState blanco = Blocks.WHITE_CONCRETE.defaultBlockState(), gris = asfalto(0);
            p.caja(px, y, pz, px + 8, y, pz + 8, gris);
            for (int k = 2; k <= 6; k++) {
                p.b(px + 2, y, pz + k, blanco);
                p.b(px + 6, y, pz + k, blanco);
            }
            p.caja(px + 3, y, pz + 4, px + 5, y, pz + 4, blanco);
            for (int k = 0; k <= 8; k += 4)
                for (int q = 0; q <= 8; q += 4)
                    if (k != 4 || q != 4)
                        p.b(px + k, y, pz + q, luz(3));
            if (m.azar(87) < 0.4f)
                coche(p, m, px + 4.5, y + 1.1, pz + 4.5, 180, 230);
        }
        if (w > 12) {
            int cx = x1 - 7, cz = z1 - 7;
            p.caja(cx, y + 1, cz, cx + 4, y + 3, cz + 4, muro(m));
            p.muros(cx, y + 3, cz, cx + 4, y + 3, cz + 4, luz(m.color() + 2));
            p.caja(cx - 4, y + 1, cz + 1, cx - 2, y + 1, cz + 3, Blocks.IRON_BLOCK.defaultBlockState());
            p.b(cx - 3, y + 2, cz + 2, Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE.defaultBlockState());
        }
        int n = m.azar(75, 3) + 1;
        for (int k = 0; k < n; k++) {
            int ax = x0 + 2 + (int) (m.azar(76 + k) * (w - 4)), az = z1 - 2 - k, h = 5 + m.azar(79 + k, 9);
            p.caja(ax, y + 1, az, ax, y + h, az, Blocks.LIGHTNING_ROD.defaultBlockState());
            p.b(ax, y + h + 1, az, luz(6));
        }
        if (m.barrio() == Barrio.NEON && w > 12 && m.azar(85) < 0.45f)
            anuncio(p, x0 + w / 2, y + 1, z0 + (z1 - z0) / 2 + 4, Direction.NORTH, 12 + m.azar(86, 4), 10, 14, true);
    }

    private static void aguja(Pintor p, Manzana m, int x, int z, int y) {
        BlockState muro = muro(m);
        p.caja(x, y, z, x + 9, y + 4, z + 9, muro);
        p.muros(x, y + 4, z, x + 9, y + 4, z + 9, luz(m.color()));
        p.caja(x + 2, y + 5, z + 2, x + 7, y + 9, z + 7, muro);
        p.muros(x + 2, y + 9, z + 2, x + 7, y + 9, z + 7, luz(m.color() + 1));
        p.caja(x + 4, y + 10, z + 4, x + 5, y + 18, z + 5, Blocks.IRON_BLOCK.defaultBlockState());
        p.b(x + 4, y + 19, z + 4, luz(6));
        // el elevador sale por un lado, no dentro de la aguja
        p.caja(x + 4, y + 1, z + 4, x + 5, y + 3, z + 9, AIRE);
    }

    /** Un edificio de 16 de ancho: un local por cada lado que da a la calle, y una escalera que no lleva a ningún sitio interesante. */
    private static void bloque(Pintor p, Manzana m, int x0, int z0, int x1, int z1, int alto, int n) {
        if (!p.toca(x0 - 1, z0 - 1, x1 + 1, z1 + 1))
            return;
        BlockState muro = muro(m);
        boolean largo = z1 - z0 > 20;
        bajo(p, m, x0, z0, x1, z1, muro);
        p.caja(x0 + 1, S + 1, z0 + 1, x1 - 1, S + BAJO - 1, z1 - 1, Blocks.STONE.defaultBlockState());
        boolean este = x0 > m.sx();
        if (largo) {
            Tiendas.poner(p, m, este ? 1 : 0, p.marco(x0 + 2, z0, false));
            Tiendas.poner(p, m, este ? 3 : 2, p.marco(x0 + 13, z1, true));
        } else if (n < 2)
            Tiendas.poner(p, m, n, p.marco(x0 + 2, z0, false));
        else
            Tiendas.poner(p, m, n, p.marco(x0 + 13, z1, true));
        // el portal, por el callejón
        int px = este ? x0 : x1, dx = este ? 1 : -1, pz = largo ? z0 + 17 : n < 2 ? z0 + 13 : z0 + 2;
        for (int k = 0; k < 3; k++)
            p.caja(px + dx * k, S + 1, pz, px + dx * k, S + 3, pz, AIRE);
        p.b(px + dx * 2, S, pz, CiudadBlocks.ELEVADOR.getDefaultState());
        p.b(px, S + 4, pz, luz(m.color()));
        int estilo = m.barrio() == Barrio.DESGUACE ? 7 : m.estilo() == 5 || m.barrio() == Barrio.COLMENAS ? 5 : m.azar(90 + n) < 0.5f ? 3 : 0;
        prisma(p, m, x0, z0, x1, z1, S + BAJO, S + BAJO + alto, estilo);
        raya(p, m, x0, z0, x1, z1);
        int techo = S + BAJO + alto;
        azotea(p, m, x0, z0, x1, z1, techo, false);
        p.b(px + dx * 2, techo, pz, CiudadBlocks.ELEVADOR.getDefaultState());
        p.caja(px + dx * 2, techo + 1, pz, px + dx * 2, techo + 3, pz, AIRE);
    }

    /** Un piso con gente viviendo o trabajando: camas o mesas, y algo que llevarse. */
    private static void piso(Pintor p, Manzana m, int x0, int z0, int x1, int z1, int y) {
        BlockState pared = Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState();
        boolean casa = m.barrio() == Barrio.COLMENAS || m.barrio() == Barrio.NEON;
        p.muros(x0, y + 1, z0, x1, y + 4, z1, pared);
        for (int k = 0; k < 4; k++) {
            int xa = k % 2 == 0 ? x0 + 1 : x1 - 7, za = k / 2 == 0 ? z0 + 1 : z1 - 7;
            p.b(xa + 3, y + 5, za + 3, luz(7));
            p.caja(xa, y, za, xa + 6, y, za + 6, (casa ? Blocks.SPRUCE_PLANKS : Blocks.GRAY_WOOL).defaultBlockState());
            CompoundTag t = new CompoundTag();
            t.putString("id", "minecraft:barrel");
            t.putString("LootTable", "voltaje_cromo:chests/piso");
            if (m.azar(95 + k) < 0.6f)
                p.b(k % 2 == 0 ? xa : xa + 6, y + 1, za + 3, Blocks.BARREL.defaultBlockState(), t);
            if (casa) {
                p.caja(xa + 2, y + 1, za, xa + 4, y + 1, za, Blocks.PURPLE_WOOL.defaultBlockState());
                p.b(xa + 3, y + 1, za + 3, Blocks.LANTERN.defaultBlockState());
                p.b(xa + 5, y + 1, za, Blocks.POTTED_BAMBOO.defaultBlockState());
            } else
                for (int q = 1; q < 6; q += 4) {
                    p.caja(xa + q, y + 1, za + 2, xa + q + 1, y + 1, za + 2, losa(Blocks.SMOOTH_QUARTZ_SLAB, true));
                    p.b(xa + q, y + 2, za + 2, Blocks.DAYLIGHT_DETECTOR.defaultBlockState());
                }
        }
        int cx = (x0 + x1) / 2, cz = (z0 + z1) / 2;
        for (int z : new int[] { z0, z1 })
            p.caja(cx, y + 1, z, cx + 1, y + 3, z, AIRE);
        for (int x : new int[] { x0, x1 })
            p.caja(x, y + 1, cz, x, y + 3, cz + 1, AIRE);
    }

    private static void pasarela(Pintor p, Manzana m, int x, int b) {
        int y = S + BAJO + 20;
        BlockState vidrio = Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState();
        p.caja(x, y, b + 15, x + CALLE - 1, y, b + 18, CiudadBlocks.PANEL.getDefaultState());
        p.caja(x, y + 4, b + 15, x + CALLE - 1, y + 4, b + 18, CiudadBlocks.PANEL.getDefaultState());
        for (int z : new int[] { b + 15, b + 18 }) {
            p.caja(x, y + 1, z, x + CALLE - 1, y + 3, z, vidrio);
            p.caja(x, y, z, x + CALLE - 1, y, z, luz(m.color()));
        }
        for (int k = 2; k < CALLE; k += 5)
            p.b(x + k, y + 4, b + 16, luz(7));
    }

    // ====================================================================== las que no son rascacielos

    /** La sede de una empresa: por fuera, la más elegante; por dentro, guardias y una caja fuerte. */
    private static void sede(Pintor p, Manzana m, int a, int b) {
        int x1 = a + SOLAR - 1, z1 = b + SOLAR - 1;
        BlockState marmol = Blocks.SMOOTH_QUARTZ.defaultBlockState(), negro = Blocks.POLISHED_BLACKSTONE.defaultBlockState(), vidrio = Blocks.TINTED_GLASS.defaultBlockState();
        p.caja(a, S, b, x1, S, z1, negro);
        p.muros(a, S + 1, b, x1, S + BAJO - 1, z1, marmol);
        p.caja(a + 1, S + 1, b + 1, x1 - 1, S + BAJO - 1, z1 - 1, AIRE);
        p.caja(a, S + BAJO, b, x1, S + BAJO, z1, marmol);
        for (int k = 3; k < SOLAR - 3; k++)
            if (k % 5 != 0) {
                p.caja(a + k, S + 1, b, a + k, S + 5, b, vidrio);
                p.caja(a, S + 1, b + k, a, S + 5, b + k, vidrio);
                p.caja(x1, S + 1, b + k, x1, S + 5, b + k, vidrio);
            }
        // la entrada, por el norte, con su alfombra
        p.caja(a + 15, S + 1, b, a + 18, S + 4, b, AIRE);
        p.caja(a + 14, S + 1, b, a + 14, S + 5, b, luz(m.color()));
        p.caja(a + 19, S + 1, b, a + 19, S + 5, b, luz(m.color()));
        p.caja(a + 15, S, b, a + 18, S, b + 12, Blocks.RED_CONCRETE.defaultBlockState());
        for (int k = 4; k < 24; k += 6)
            for (int x : new int[] { a + 8, a + 25 }) {
                p.caja(x, S + 1, b + k, x, S + BAJO - 1, b + k, Blocks.QUARTZ_PILLAR.defaultBlockState());
                p.b(x, S + 1, b + k, luz(m.color()));
                p.caja(x - 2, S + BAJO, b + k, x + 2, S + BAJO, b + k, luz(7));
            }
        // el mostrador y, detrás, la pared con la puerta a la cámara
        p.caja(a + 13, S + 1, b + 14, a + 20, S + 1, b + 14, marmol);
        anuncio(p, a + 17, S + 2, b + 23, Direction.NORTH, 11, 8, 4, false);
        p.caja(a + 1, S + 1, b + 24, x1 - 1, S + BAJO - 1, b + 24, negro);
        p.caja(a + 5, S + 1, b + 24, a + 6, S + 3, b + 24, AIRE);
        p.caja(a + 27, S + 1, b + 24, a + 28, S + 3, b + 24, AIRE);
        // la cámara: una jaula alrededor de la caja
        p.muros(a + 11, S + 1, b + 27, a + 23, S + BAJO - 1, b + 32, Blocks.IRON_BLOCK.defaultBlockState());
        p.caja(a + 16, S + 1, b + 27, a + 18, S + 3, b + 27, AIRE);
        p.caja(a + 12, S + BAJO, b + 28, a + 22, S + BAJO, b + 31, luz(6));
        p.b(a + 17, S + 1, b + 30, CiudadBlocks.CAJA.getDefaultState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
        for (int k : new int[] { 12, 13, 21, 22 })
            p.b(a + k, S + 1, b + 31, Blocks.GOLD_BLOCK.defaultBlockState());
        // los guardias
        for (int k = 0; k < 4; k++) {
            CompoundTag t = new CompoundTag();
            t.putString("id", "voltaje_cromo:agente");
            t.putInt("Clase", 1);
            t.putBoolean("PersistenceRequired", true);
            p.gente(a + (k == 0 ? 12.5 : k == 1 ? 21.5 : k == 2 ? 13.5 : 20.5), S + 1, b + (k < 2 ? 4.5 : 25.5), 180, t);
        }
        CompoundTag t = new CompoundTag();
        t.putString("id", "voltaje_cromo:ciudadano");
        t.putInt("Oficio", CiudadanoEntity.RECEPCION);
        t.putBoolean("PersistenceRequired", true);
        p.gente(a + 17, S + 1, b + 16.5, 180, t);
        cuerpo(p, m, a, b, x1, z1, S + BAJO, m.alto(), m.barrio() == Barrio.DESGUACE ? 7 : m.azar(96) < 0.5f ? 1 : 0);
        raya(p, m, a, b, x1, z1);
        int techo = S + BAJO + m.alto();
        p.b(a + 16, S, b + 19, CiudadBlocks.ELEVADOR.getDefaultState());
        p.b(a + 16, techo, b + 19, CiudadBlocks.ELEVADOR.getDefaultState());
        p.caja(a + 16, techo + 1, b + 19, a + 16, techo + 3, b + 19, AIRE);
    }

    /** Una plaza: agua, cerezos y un holograma enorme en medio. La del centro del mapa es la parada del taxi. */
    private static void plaza(Pintor p, Manzana m, int a, int b) {
        boolean parada = m.i() == 0 && m.j() == 0;
        BlockState piedra = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        for (int x = a; x < a + SOLAR; x++)
            for (int z = b; z < b + SOLAR; z++)
                if ((x - a + z - b) % 6 == 0)
                    p.b(x, S, z, piedra);
        double cx = a + 16.5, cz = b + 16.5;
        for (int x = a + 6; x < a + 28; x++)
            for (int z = b + 6; z < b + 28; z++) {
                double r = Math.sqrt((x - cx) * (x - cx) + (z - cz) * (z - cz));
                if (r < 7.6) {
                    p.b(x, S, z, r > 6.5 ? luz(m.color()) : r > 3 ? Blocks.WATER.defaultBlockState() : piedra);
                    if (r <= 6.5 && r > 3)
                        p.b(x, S - 1, z, luz(m.color() + ((x + z) % 3 == 0 ? 1 : 0)));
                }
            }
        p.caja(a + 15, S + 1, b + 15, a + 18, S + 1, b + 18, CiudadBlocks.PANEL.getDefaultState());
        anuncio(p, a + 17, S + 2, b + 17, Direction.NORTH, parada ? 12 : 12 + m.azar(70, 4), 12, 17, true);
        for (int k = 0; k < 4; k++) {
            int x = k % 2 == 0 ? a + 5 : a + 28, z = k / 2 == 0 ? b + 5 : b + 28;
            if (parada && k == 1)
                continue;
            cerezo(p, x, z);
            p.b(x + 3, S + 1, z, Blocks.QUARTZ_STAIRS.defaultBlockState());
            p.b(x - 3, S + 1, z, Blocks.QUARTZ_STAIRS.defaultBlockState());
        }
        p.b(a + 1, S + 1, b + 12, CiudadBlocks.CAJERO.getDefaultState().setValue(HorizontalDirectionalBlock.FACING, Direction.EAST));
        p.b(a + 1, S + 1, b + 14, CiudadBlocks.BEBIDAS.getDefaultState().setValue(HorizontalDirectionalBlock.FACING, Direction.EAST));
        p.b(a + 1, S + 1, b + 15, CiudadBlocks.BEBIDAS.getDefaultState().setValue(HorizontalDirectionalBlock.FACING, Direction.EAST));
        if (parada) {
            // la parada: nueve por nueve, con las luces de aterrizar
            int x = a + 23, z = b + 1;
            p.caja(x, S, z, x + 9, S, z + 9, asfalto(0));
            for (int k = 0; k <= 9; k += 3) {
                p.b(x + k, S, z, luz(3));
                p.b(x + k, S, z + 9, luz(3));
                p.b(x, S, z + k, luz(3));
                p.b(x + 9, S, z + k, luz(3));
            }
            anuncio(p, x + 5, S + 1, z + 11, Direction.NORTH, 26, 6, 2, true);
        }
    }

    private static void cerezo(Pintor p, int x, int z) {
        p.b(x, S, z, Blocks.PODZOL.defaultBlockState());
        p.caja(x, S + 1, z, x, S + 5, z, Blocks.CHERRY_LOG.defaultBlockState());
        BlockState hoja = Blocks.CHERRY_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        for (int dx = -3; dx <= 3; dx++)
            for (int dz = -3; dz <= 3; dz++)
                for (int dy = 4; dy <= 7; dy++)
                    if (dx * dx + dz * dz + (dy - 5) * (dy - 5) * 2 <= 10 && (dx != 0 || dz != 0 || dy > 5))
                        p.b(x + dx, S + dy, z + dz, hoja);
        p.b(x + 1, S + 1, z, luz(1));
        p.b(x - 1, S + 1, z, luz(1));
    }

    /** Un mercado al aire libre: ocho puestos con toldo, farolillos y gente vendiendo. */
    private static void mercado(Pintor p, Manzana m, int a, int b) {
        p.caja(a, S, b, a + SOLAR - 1, S, b + SOLAR - 1, Blocks.COBBLED_DEEPSLATE.defaultBlockState());
        p.caja(a + 14, S, b, a + 19, S, b + SOLAR - 1, Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        Block[] tela = { Blocks.RED_WOOL, Blocks.CYAN_WOOL, Blocks.PURPLE_WOOL, Blocks.ORANGE_WOOL, Blocks.PINK_WOOL, Blocks.LIME_WOOL, Blocks.BLUE_WOOL, Blocks.YELLOW_WOOL };
        int[] vende = { CiudadanoEntity.FIDEOS, CiudadanoEntity.ELECTRONICA, CiudadanoEntity.FIDEOS, CiudadanoEntity.EMPENOS, CiudadanoEntity.TIENDA, CiudadanoEntity.ARMERIA, CiudadanoEntity.FIDEOS, CiudadanoEntity.TIENDA };
        for (int k = 0; k < 8; k++) {
            boolean oeste = k % 2 == 0;
            int z = b + 2 + k / 2 * 8, x = oeste ? a + 5 : a + 20, x1 = x + 8;
            BlockState t = tela[Math.floorMod(k + m.azar(97, 8), 8)].defaultBlockState(), blanco = Blocks.WHITE_WOOL.defaultBlockState(), palo = Blocks.DARK_OAK_FENCE.defaultBlockState();
            for (int xx : new int[] { x, x1 })
                for (int zz : new int[] { z, z + 5 })
                    p.caja(xx, S + 1, zz, xx, S + 3, zz, palo);
            for (int xx = x; xx <= x1; xx++)
                p.caja(xx, S + 4, z - (xx == x || xx == x1 ? 0 : 1), xx, S + 4, z + 5, (xx - x) % 2 == 0 ? t : blanco);
            int mos = oeste ? x1 - 1 : x + 1, dentro = oeste ? x1 - 4 : x + 4;
            p.caja(mos, S + 1, z, mos, S + 1, z + 4, Blocks.BARREL.defaultBlockState());
            p.caja(mos, S + 2, z, mos, S + 2, z + 4, losa(Blocks.DARK_OAK_SLAB, false));
            p.b(mos, S + 2, z + 2, new Block[] { Blocks.CAKE, Blocks.LANTERN, Blocks.POTTED_CACTUS, Blocks.CANDLE }[k % 4].defaultBlockState());
            p.b(x + 4, S + 3, z + 2, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
            p.caja(oeste ? x : x1, S + 1, z + 1, oeste ? x : x1, S + 1, z + 4, (k % 3 == 0 ? Blocks.SMOKER : k % 3 == 1 ? Blocks.CRAFTING_TABLE : Blocks.BOOKSHELF).defaultBlockState());
            CompoundTag g = new CompoundTag();
            g.putString("id", "voltaje_cromo:ciudadano");
            g.putInt("Oficio", vende[Math.floorMod(k + m.azar(98, 8), 8)]);
            g.putBoolean("PersistenceRequired", true);
            p.gente(dentro + 0.5, S + 1, z + 2.5, oeste ? -90 : 90, g);
        }
        // los farolillos, de lado a lado del pasillo
        for (int k = 1; k < SOLAR; k += 4) {
            p.caja(a + 13, S + 7, b + k, a + 20, S + 7, b + k, Blocks.CHAIN.defaultBlockState().setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, Direction.Axis.X));
            for (int q = 14; q <= 19; q += 2)
                p.b(a + q, S + 6, b + k, luz(q / 2 + k));
        }
        for (int k = 1; k < SOLAR; k += 4)
            for (int x : new int[] { a + 12, a + 21 })
                p.caja(x, S + 5, b + k, x, S + 7, b + k, Blocks.DARK_OAK_FENCE.defaultBlockState());
        anuncio(p, a + 17, S + 8, b, Direction.NORTH, 27, 8, 2, true);
        anuncio(p, a + 17, S + 8, b + SOLAR - 1, Direction.SOUTH, 27, 8, 2, true);
    }

    /** Un aparcamiento de cuatro plantas, abierto por los lados. Los coches los pone el tráfico. */
    /** Un aerocoche aparcado, que es de alguien. */
    static void coche(Pintor p, Manzana m, double x, double y, double z, float giro, int n) {
        CompoundTag t = new CompoundTag();
        t.putString("id", "voltaje_cromo:aerocoche");
        t.putInt("Modelo", m.azar(n, 3));
        t.putInt("Color", m.azar(n + 20, 16));
        t.putBoolean("Ajeno", true);
        p.gente(x, y, z, giro, t);
    }

    private static void aparcamiento(Pintor p, Manzana m, int a, int b) {
        int x1 = a + SOLAR - 1, z1 = b + SOLAR - 1;
        BlockState suelo = CiudadBlocks.HORMIGON.getDefaultState();
        for (int n = 0; n <= 4; n++) {
            int y = S + n * 6;
            p.caja(a, y, b, x1, y, z1, n == 0 ? asfalto(0) : suelo);
            for (int k = 5; k < SOLAR - 4; k += 6)
                for (int z : new int[] { b + 3, z1 - 10 })
                    p.caja(a + k, y, z, a + k, y, z + 7, Blocks.WHITE_CONCRETE.defaultBlockState());
            if (n > 0) {
                p.muros(a, y, b, x1, y, z1, luz(n == 4 ? m.color() : 7));
                p.muros(a, y + 1, b, x1, y + 1, z1, losa(Blocks.POLISHED_BLACKSTONE_SLAB, false));
            }
            if (n < 4)
                for (int x = a + 3; x < x1; x += 9)
                    for (int z = b + 3; z < z1; z += 9)
                        p.caja(x, y + 1, z, x, y + 5, z, CiudadBlocks.PANEL.getDefaultState());
            // el hueco del medio, por donde suben y bajan
            if (n > 0)
                p.caja(a + 13, y, b + 13, a + 20, y + 1, b + 20, AIRE);
            p.b(a + 1, y, b + 1, CiudadBlocks.ELEVADOR.getDefaultState());
        }
        // los coches de los vecinos, en sus plazas
        for (int k = 0; k < 11; k++) {
            int planta = m.azar(110 + k, 5), hueco = m.azar(130 + k, 4);
            boolean norte = m.azar(150 + k) < 0.5f;
            if (m.azar(170 + k) < 0.8f)
                coche(p, m, a + 8.5 + (hueco < 2 ? hueco * 6 : hueco * 6 + 1), S + planta * 6 + 1.1, norte ? b + 7.5 : z1 - 6, norte ? 180 : 0, 190 + k);
        }
        p.caja(a + 13, S, b + 13, a + 20, S, b + 20, luz(3));
        p.caja(a + 14, S, b + 14, a + 19, S, b + 19, asfalto(0));
        for (Direction d : new Direction[] { Direction.NORTH, Direction.SOUTH })
            anuncio(p, a + 17, S + 25, d == Direction.NORTH ? b : z1, d, 28, 10, 3, false);
    }
}
