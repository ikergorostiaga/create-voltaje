package com.voltaje.enjambre.colmena;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.voltaje.enjambre.EnjambreBlocks;
import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;
import com.voltaje.enjambre.VoltajeEnjambre;
import com.voltaje.enjambre.ser.Ataques;
import com.voltaje.enjambre.ser.Cuerpo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.loot.LootTable;

/** La colmena rival: otro enjambre que cayó en otro sitio. Se busca desde el nido, aparece al acercarse y dentro espera su reina. */
public final class Colmena {

    public static final int SIN_HACER = 0, VIVA = 1, MUERTA = 2, NUESTRA = 3;
    /** Lo ancha que es, desde el corazón. */
    public static final int RADIO = 17;
    private static final ResourceKey<LootTable> BOTIN = ResourceKey.create(Registries.LOOT_TABLE, VoltajeEnjambre.rl("colmena"));
    private static final int CERCA = 260, LEJOS = 400;

    private Colmena() {
    }

    /** Las de un mundo, y cómo está cada una. */
    public static final class Datos extends SavedData {

        private static final class Una {
            BlockPos sitio;
            int como, nivel;
            /** De quién es, si la han conquistado. */
            @Nullable
            java.util.UUID dueno;

            Una(BlockPos q, int como, int nivel) {
                this.sitio = q;
                this.como = como;
                this.nivel = nivel;
            }

            boolean acabada() {
                return como == MUERTA || como == NUESTRA;
            }
        }

        private final List<Una> todas = new ArrayList<>();

        static Datos de(ServerLevel l) {
            return l.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Datos::new, Datos::leer), "voltaje_enjambre_colmenas");
        }

        private static Datos leer(CompoundTag t, HolderLookup.Provider r) {
            Datos d = new Datos();
            for (Tag x : t.getList("Todas", Tag.TAG_COMPOUND)) {
                CompoundTag k = (CompoundTag) x;
                Una u = new Una(BlockPos.of(k.getLong("Sitio")), k.getInt("Como"), Math.max(1, k.getInt("Nivel")));
                u.dueno = k.hasUUID("Dueno") ? k.getUUID("Dueno") : null;
                d.todas.add(u);
            }
            return d;
        }

        @Override
        public CompoundTag save(CompoundTag t, HolderLookup.Provider r) {
            ListTag k = new ListTag();
            for (Una u : todas) {
                CompoundTag x = new CompoundTag();
                x.putLong("Sitio", u.sitio.asLong());
                x.putInt("Como", u.como);
                x.putInt("Nivel", u.nivel);
                if (u.dueno != null)
                    x.putUUID("Dueno", u.dueno);
                k.add(x);
            }
            t.put("Todas", k);
            return t;
        }

        /** La de ese sitio, aunque no coincida la altura. */
        @Nullable
        private Una en(BlockPos q, int lejos) {
            for (Una u : todas)
                if (Math.abs(u.sitio.getX() - q.getX()) <= lejos && Math.abs(u.sitio.getZ() - q.getZ()) <= lejos)
                    return u;
            return null;
        }
    }

    // ------------------------------------------------------------------ encontrarla

    private static boolean tierra(ServerLevel l, int x, int z) {
        var b = l.getUncachedNoiseBiome(x >> 2, l.getSeaLevel() >> 2, z >> 2);
        return !b.is(BiomeTags.IS_OCEAN) && !b.is(BiomeTags.IS_RIVER) && !b.is(BiomeTags.IS_BEACH);
    }

    /** Desde el nido grande se nota dónde está. */
    public static void buscar(ServerPlayer p, Cuerpo c) {
        ServerLevel l = p.serverLevel();
        if (l.dimensionType().hasCeiling() || !l.dimensionType().hasSkyLight()) {
            Cuerpo.decir(p, "Aquí no hay ninguna otra colmena");
            return;
        }
        Datos d = Datos.de(l);
        Datos.Una ya = c.colmena == null ? null : d.en(c.colmena, 2);
        if (ya != null && !ya.acabada()) {
            Cuerpo.decir(p, "Sigue ahí. La marca de arriba de la pantalla nos lleva hasta ella");
            return;
        }
        // alguna que ya esté encontrada, o una nueva
        for (Datos.Una u : d.todas)
            if (!u.acabada() && Math.hypot(u.sitio.getX() - p.getX(), u.sitio.getZ() - p.getZ()) < LEJOS + 200)
                ya = u;
        if (ya == null || ya.acabada()) {
            RandomSource r = p.getRandom();
            BlockPos q = p.blockPosition();
            for (int i = 0; i < 24; i++) {
                double a = r.nextDouble() * Math.PI * 2, lejos = CERCA + r.nextDouble() * (LEJOS - CERCA);
                q = BlockPos.containing(p.getX() + Math.cos(a) * lejos, l.getSeaLevel(), p.getZ() + Math.sin(a) * lejos);
                if (tierra(l, q.getX(), q.getZ()) && tierra(l, q.getX() + 14, q.getZ()) && tierra(l, q.getX() - 14, q.getZ()) && tierra(l, q.getX(), q.getZ() + 14) && tierra(l, q.getX(), q.getZ() - 14))
                    break;
            }
            // cada una que cae hace más fuerte a la siguiente
            ya = new Datos.Una(q, SIN_HACER, 1 + (int) d.todas.stream().filter(Datos.Una::acabada).count());
            d.todas.add(ya);
            d.setDirty();
        }
        c.colmena = ya.sitio;
        c.avisar();
        Cuerpo.decir(p, "La notamos. Otra colmena, con otra reina. Sigue la marca, y ve bien lleno de masa");
        Ataques.sonar(p, EnjambreRegistro.SON_REINA.get(), 0.5f, 0.7f);
        Logros.dar(p, "buscar");
    }

    /** Una colmena en un sitio concreto, sin buscarla (para probar y para los mapas). */
    public static BlockPos plantar(ServerLevel l, BlockPos en) {
        BlockPos q = hacer(l, en, l.getRandom());
        Datos d = Datos.de(l);
        d.todas.add(new Datos.Una(q, VIVA, 1));
        d.setDirty();
        return q;
    }

    /** Una que se hará cuando alguien se acerque, como las que se encuentran desde el nido. */
    public static void apuntar(ServerLevel l, BlockPos en) {
        Datos d = Datos.de(l);
        d.todas.add(new Datos.Una(en, SIN_HACER, 1));
        d.setDirty();
    }

    public static boolean viva(ServerLevel l, BlockPos q) {
        Datos.Una u = Datos.de(l).en(q, 3);
        return u != null && u.como == VIVA;
    }

    public static void tick(ServerPlayer p, @Nullable Cuerpo c) {
        if (p.tickCount % 20 != 7)
            return;
        ServerLevel l = p.serverLevel();
        Datos d = Datos.de(l);
        for (Datos.Una u : d.todas) {
            double lejos = Math.hypot(u.sitio.getX() - p.getX(), u.sitio.getZ() - p.getZ());
            if (u.como == SIN_HACER && lejos < 100 && cargado(l, u.sitio)) {
                BlockPos q = hacer(l, u.sitio, l.getRandom());
                u.sitio = q;
                u.como = VIVA;
                d.setDirty();
                if (c != null && c.colmena != null && c.colmena.getX() == q.getX() && c.colmena.getZ() == q.getZ()) {
                    c.colmena = q;
                    c.avisar();
                }
            }
            if (u.como == VIVA && lejos < 40 && c != null)
                Logros.dar(p, "colmena");
        }
        if (c != null && c.colmena != null) {
            Datos.Una u = d.en(c.colmena, 2);
            if (u != null && u.acabada()) {
                c.colmena = null;
                c.avisar();
            }
        }
    }

    /** Sigue en guerra con nosotros, esté hecha ya o no. */
    public static boolean enemiga(ServerLevel l, BlockPos q) {
        Datos.Una u = Datos.de(l).en(q, 3);
        return u != null && !u.acabada();
    }

    /** Lo fuerte que es la de ese sitio: la primera 1, y cada una que se encuentra después, más. */
    public static int nivel(ServerLevel l, BlockPos q) {
        Datos.Una u = Datos.de(l).en(q, 3);
        return u == null ? 1 : u.nivel;
    }

    /** Cuántas ha conquistado ese jugador. */
    public static int nuestras(ServerPlayer p) {
        int n = 0;
        for (ServerLevel l : p.server.getAllLevels())
            for (Datos.Una u : Datos.de(l).todas)
                if (u.como == NUESTRA && p.getUUID().equals(u.dueno))
                    n++;
        return n;
    }

    /** ¿Ha caído su reina y nadie se la ha quedado todavía? */
    public static boolean libre(ServerLevel l, BlockPos q) {
        Datos.Una u = Datos.de(l).en(q, 3);
        return u != null && u.como == MUERTA;
    }

    /** Se queda con una que ya no tiene reina. El cambio lo va haciendo el corazón, de dentro afuera. */
    public static boolean conquistar(ServerPlayer p, BlockPos q) {
        Datos d = Datos.de(p.serverLevel());
        Datos.Una u = d.en(q, 3);
        if (u == null || u.como != MUERTA)
            return false;
        u.como = NUESTRA;
        u.dueno = p.getUUID();
        d.setDirty();
        Logros.dar(p, "conquista");
        if (nuestras(p) >= 3)
            Logros.dar(p, "conquista3");
        return true;
    }

    /** Si eso es de la colmena, lo que pasa a ser cuando es nuestra. */
    @Nullable
    static BlockState nuestro(BlockState st) {
        return st.is(EnjambreBlocks.COSTRA.get()) ? EnjambreBlocks.MURO.getDefaultState() : st.is(EnjambreBlocks.VENA.get()) ? EnjambreBlocks.MEMBRANA.getDefaultState() : null;
    }

    private static boolean cargado(ServerLevel l, BlockPos q) {
        return l.hasChunksAt(q.getX() - RADIO - 2, q.getZ() - RADIO - 2, q.getX() + RADIO + 2, q.getZ() + RADIO + 2);
    }

    /** Su reina ha caído: lo que queda se apaga. */
    public static void muere(ServerLevel l, BlockPos q) {
        Datos d = Datos.de(l);
        Datos.Una u = d.en(q, 3);
        if (u != null) {
            u.como = MUERTA;
            d.setDirty();
        }
        if (l.getBlockEntity(q) instanceof CorazonBlockEntity be)
            be.apagar();
    }

    // ------------------------------------------------------------------ hacerla

    private static BlockPos suelo(ServerLevel l, int x, int z) {
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos(x, l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        // los árboles no cuentan
        while (q.getY() > l.getMinBuildHeight() + 2) {
            BlockState st = l.getBlockState(q.below());
            if (!st.isAir() && !st.is(BlockTags.LOGS) && !st.is(BlockTags.LEAVES) && !st.canBeReplaced())
                break;
            q.move(0, -1, 0);
        }
        return q.immutable();
    }

    private static void poner(ServerLevel l, BlockPos q, BlockState st) {
        if (l.getBlockState(q).getDestroySpeed(l, q) >= 0)
            l.setBlock(q, st, 2);
    }

    /** El suelo cubierto de costra, las torres alrededor, las costillas que se cierran por arriba y el corazón en medio. Dice dónde ha quedado. */
    public static BlockPos hacer(ServerLevel l, BlockPos en, RandomSource r) {
        BlockState costra = EnjambreBlocks.COSTRA.getDefaultState(), vena = EnjambreBlocks.VENA.getDefaultState(), aire = Blocks.AIR.defaultBlockState();
        BlockPos o = suelo(l, en.getX(), en.getZ());
        int piso = o.getY();
        // una hondonada redonda, llana por el medio
        for (int dx = -RADIO; dx <= RADIO; dx++)
            for (int dz = -RADIO; dz <= RADIO; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz) + 1.3 * Mth.sin(dx * 0.7f) * Mth.cos(dz * 0.6f);
                if (d > RADIO)
                    continue;
                int x = o.getX() + dx, z = o.getZ() + dz, y = suelo(l, x, z).getY(), quiere = d < 11 ? piso : Mth.floor(Mth.lerp((d - 11) / (RADIO - 11), piso, y));
                for (int k = Math.max(y, piso) + 14; k >= quiere; k--) {
                    BlockPos q = new BlockPos(x, k, z);
                    BlockState st = l.getBlockState(q);
                    if (!st.isAir() && (k < y || st.is(BlockTags.LOGS) || st.is(BlockTags.LEAVES) || st.canBeReplaced() || d < 11))
                        poner(l, q, aire);
                }
                for (int k = quiere - 1; k >= Math.min(y, quiere) - 3; k--) {
                    // las venas de luz van del centro hacia fuera
                    double a = Math.atan2(dz, dx) * 7 / (Math.PI * 2), linea = Math.abs(a - Math.round(a)) * d;
                    boolean arriba = k == quiere - 1;
                    if (arriba && d > RADIO - 3 && r.nextInt(3) == 0)
                        continue;
                    poner(l, new BlockPos(x, k, z), arriba && linea < 0.36 && d > 2.5 ? vena : costra);
                }
            }
        // las torres, dobladas hacia dentro
        int torres = 9;
        for (int i = 0; i < torres; i++) {
            double a = Math.PI * 2 * i / torres + r.nextDouble() * 0.25, d = 11.5 + r.nextDouble() * 2.5;
            int alto = 9 + r.nextInt(8);
            double x = o.getX() + 0.5 + Math.cos(a) * d, z = o.getZ() + 0.5 + Math.sin(a) * d;
            int base = suelo(l, Mth.floor(x), Mth.floor(z)).getY();
            for (int k = -2; k <= alto; k++) {
                double t = Math.max(0, (double) k / alto), gordo = 1.75 * (1 - t) + 0.25, mete = 3.6 * t * t;
                double cx = x - Math.cos(a) * mete, cz = z - Math.sin(a) * mete;
                for (int ex = -2; ex <= 2; ex++)
                    for (int ez = -2; ez <= 2; ez++)
                        if (ex * ex + ez * ez <= gordo * gordo + 0.2)
                            poner(l, BlockPos.containing(cx + ex, base + k, cz + ez), ex == 0 && ez == 0 && k % 3 == 1 && k > 1 || k == alto ? vena : costra);
            }
        }
        // las costillas: tres arcos que se cruzan por encima del corazón, altos para que la reina quepa de pie en su trono y pueda saltar
        for (int i = 0; i < 3; i++) {
            double a = Math.PI * i / 3 + 0.3;
            for (int k = 0; k <= 60; k++) {
                double b = Math.PI * k / 60, x = Math.cos(a) * Math.cos(b) * 8.4, z = Math.sin(a) * Math.cos(b) * 8.4, y = Math.sin(b) * 13.4 - 0.5;
                BlockPos q = BlockPos.containing(o.getX() + 0.5 + x, piso + y, o.getZ() + 0.5 + z);
                poner(l, q, k % 8 == 4 ? vena : costra);
                // gordas, para que no queden bloques sueltos en el aire
                poner(l, q.below(), costra);
                if (Math.cos(b) * Math.cos(b) < 0.72)
                    poner(l, k < 30 ? q.offset(Mth.sign(-Math.cos(a)), 0, 0) : q.offset(Mth.sign(Math.cos(a)), 0, 0), costra);
            }
        }
        // el pedestal y el corazón
        for (int k = 0; k < 2; k++)
            for (int ex = -2 + k; ex <= 2 - k; ex++)
                for (int ez = -2 + k; ez <= 2 - k; ez++)
                    if (Math.abs(ex) + Math.abs(ez) < 4 - k)
                        poner(l, o.offset(ex, k, ez), k == 0 && (ex == 0 || ez == 0) && Math.abs(ex + ez) == 2 ? vena : costra);
        BlockPos q = o.above(2);
        l.setBlock(q, EnjambreBlocks.CORAZON.getDefaultState(), 3);
        // lo que han ido robando
        int cofres = 0;
        for (int i = 0; i < 12 && cofres < 3; i++) {
            double a = r.nextDouble() * Math.PI * 2;
            BlockPos s = suelo(l, Mth.floor(o.getX() + 0.5 + Math.cos(a) * 7), Mth.floor(o.getZ() + 0.5 + Math.sin(a) * 7));
            if (Math.abs(s.getY() - piso) > 1 || !l.getBlockState(s).isAir())
                continue;
            l.setBlock(s, Blocks.BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING, net.minecraft.core.Direction.UP), 3);
            net.minecraft.world.RandomizableContainer.setBlockEntityLootTable(l, r, s, BOTIN);
            cofres++;
        }
        return q;
    }

    /** El jugador más cerca que se pueda atacar. */
    @Nullable
    static Player cerca(ServerLevel l, BlockPos q, double lejos) {
        return l.getNearestPlayer(q.getX() + 0.5, q.getY(), q.getZ() + 0.5, lejos, e -> e instanceof Player p && !p.isCreative() && !p.isSpectator() && p.isAlive());
    }
}
