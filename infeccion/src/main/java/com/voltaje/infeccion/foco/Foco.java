package com.voltaje.infeccion.foco;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.infeccion.InfeccionBlocks;
import com.voltaje.infeccion.VoltajeInfeccion;
import com.voltaje.infeccion.bicho.Aparecer;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Un foco de la infección: un corazón y todo lo que ha ido cambiando a su alrededor. Se acuerda de cómo era cada bloque, y al curarlo una
 * onda que sale del corazón lo deja todo como estaba.
 */
public final class Foco {

    public static final int ETAPAS = 5;
    /** Bloques infectados para pasar a la etapa siguiente, y hasta dónde llega en cada una. */
    private static final int[] BLOQUES = { 160, 520, 1300, 2450, Integer.MAX_VALUE }, RADIO = { 10, 16, 24, 32, 42 };

    public final int id;
    public final BlockPos centro;
    private int etapa = 1;
    private boolean muere = false;
    /** Hasta dónde ha llegado la onda que lo cura. */
    private float onda = 0;
    /** El corazón ya ha soltado a su jefe, y hasta que no caiga no se cura. */
    public boolean defiende = false;
    /** Ha nacido en un laboratorio: también se come sus paredes, y así sale a la superficie. */
    public boolean laboratorio = false;

    /** Cómo era cada bloque cambiado: su sitio y su número en la paleta. */
    private final Long2IntOpenHashMap antes = new Long2IntOpenHashMap();
    private final List<BlockState> paleta = new ArrayList<>();
    private final Object2IntOpenHashMap<BlockState> numeros = new Object2IntOpenHashMap<>();
    /** Los bloques desde los que sigue creciendo. */
    private final LongArrayList frente = new LongArrayList();
    /** Lo que falta por curar, de lejos a cerca. */
    @Nullable
    private long[] cola;
    private int quedan = 0;
    private int reloj = 0;
    private float turno = 0;

    Foco(int id, BlockPos centro) {
        this.id = id;
        this.centro = centro.immutable();
        numeros.defaultReturnValue(-1);
        antes.defaultReturnValue(-1);
    }

    public int etapa() {
        return etapa;
    }

    public boolean muere() {
        return muere;
    }

    public int bloques() {
        return antes.size();
    }

    public int radio(ServerLevel l) {
        return Math.min(RADIO[etapa - 1], l.getGameRules().getInt(Focos.RADIO));
    }

    /** Lo que le falta para la etapa siguiente, de 0 a 1. */
    public float avance() {
        int desde = etapa == 1 ? 0 : BLOQUES[etapa - 2];
        return etapa == ETAPAS ? 1 : Mth.clamp((antes.size() - desde) / (float) (BLOQUES[etapa - 1] - desde), 0, 1);
    }

    public boolean tiene(BlockPos p) {
        return antes.containsKey(p.asLong());
    }

    // ------------------------------------------------------------------ crecer

    private void apuntar(BlockPos p, BlockState era) {
        long k = p.asLong();
        if (antes.containsKey(k))
            return;
        int n = numeros.getInt(era);
        if (n < 0) {
            n = paleta.size();
            paleta.add(era);
            numeros.put(era, n);
        }
        antes.put(k, n);
    }

    /** Cambia un bloque, y a veces le crece algo encima. */
    private boolean infectar(ServerLevel l, BlockPos p) {
        BlockState era = l.getBlockState(p), va = Transformar.en(era, laboratorio);
        if (va == null || !Transformar.alAire(l, p) || Difusores.cubre(l, p))
            return false;
        apuntar(p, era);
        BlockPos arriba = p.above();
        BlockState sobre = l.getBlockState(arriba);
        // primero lo de encima: si no, la hierba se rompería al quedarse sin su tierra
        if (Transformar.hueco(sobre) && va.is(InfeccionBlocks.BIOMASA.get())) {
            boolean crece = l.random.nextInt(100) < 26;
            if (crece || !sobre.isAir()) {
                apuntar(arriba, sobre);
                quitarDoble(l, arriba, sobre);
                l.setBlock(arriba, crece ? Transformar.encima(l.random, etapa) : Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
        l.setBlock(p, va, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        frente.add(p.asLong());
        if (l.random.nextInt(5) == 0) {
            l.playSound(null, p, SoundEvents.SCULK_BLOCK_SPREAD, SoundSource.BLOCKS, 0.7f, 0.6f);
            l.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, p.getX() + 0.5, p.getY() + 1.2, p.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0);
        }
        return true;
    }

    /** Una planta de dos bloques: también la parte de arriba. */
    private void quitarDoble(ServerLevel l, BlockPos p, BlockState st) {
        BlockPos q = p.above();
        BlockState otra = l.getBlockState(q);
        if (st.getBlock() instanceof net.minecraft.world.level.block.DoublePlantBlock && otra.is(st.getBlock())) {
            apuntar(q, otra);
            l.setBlock(q, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    /** Intenta crecer un bloque desde uno que ya tenía. */
    private boolean crecer(ServerLevel l, RandomSource r) {
        int radio = radio(l);
        for (int intento = 0; intento < 14; intento++) {
            int cual = frente.isEmpty() ? -1 : r.nextInt(frente.size());
            BlockPos desde = cual < 0 ? centro : BlockPos.of(frente.getLong(cual));
            BlockPos p = desde.offset(r.nextInt(3) - 1, r.nextInt(cual < 0 ? 3 : 4) - (cual < 0 ? 2 : 1), r.nextInt(3) - 1);
            double borde = radio - 2.5 * Mth.sin((float) Mth.atan2(p.getZ() - centro.getZ(), p.getX() - centro.getX()) * 5 + id) - 2.5;
            if (p.equals(desde) || p.distSqr(centro) > borde * borde || !l.isLoaded(p))
                continue;
            if (infectar(l, p))
                return true;
            // el que ya no tiene nada libre alrededor deja de intentarlo
            if (cual >= 0 && frente.size() > 60 && r.nextInt(12) == 0 && encerrado(l, desde)) {
                frente.set(cual, frente.getLong(frente.size() - 1));
                frente.removeLong(frente.size() - 1);
            }
        }
        return false;
    }

    private boolean encerrado(ServerLevel l, BlockPos p) {
        for (BlockPos q : BlockPos.betweenClosed(p.offset(-1, -1, -1), p.offset(1, 2, 1)))
            if (Transformar.en(l.getBlockState(q), laboratorio) != null && Transformar.alAire(l, q))
                return false;
        return true;
    }

    /** Para las pruebas y para nacer: crece de golpe tantos bloques. */
    public int crecerDeGolpe(ServerLevel l, int cuantos) {
        int n = 0;
        for (int i = 0; i < cuantos * 6 && n < cuantos; i++) {
            if (crecer(l, l.random))
                n++;
            subir(l);
        }
        return n;
    }

    private void subir(ServerLevel l) {
        if (etapa < ETAPAS && antes.size() >= BLOQUES[etapa - 1]) {
            etapa++;
            l.playSound(null, centro, com.voltaje.infeccion.InfeccionRegistro.SON_LATIDO.get(), SoundSource.HOSTILE, 4, 0.6f);
            l.playSound(null, centro, SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 3, 0.6f);
        }
    }

    /** Cada tick, si el corazón está en un trozo que funciona. Dice si ha cambiado algo que guardar. */
    boolean tick(ServerLevel l) {
        if (muere)
            return curando(l);
        if (!l.isPositionEntityTicking(centro))
            return false;
        reloj++;
        boolean cambia = false;
        if (l.getGameRules().getBoolean(Focos.CRECE)) {
            // unos 105 bloques por minuto al principio y 285 al final: en un llano, unos trece minutos hasta la última etapa
            turno += (60 + 45 * etapa) / 1200f;
            while (turno >= 1) {
                turno--;
                cambia |= crecer(l, l.random);
            }
            subir(l);
        }
        if (reloj % 100 == 0)
            Aparecer.intentar(l, this);
        if (reloj % 20 == 0 && !l.getBlockState(centro).is(InfeccionBlocks.CORAZON.get())) {
            // le han quitado el corazón a golpes: vuelve a salir
            if (reloj % 200 == 0) {
                l.setBlockAndUpdate(centro, InfeccionBlocks.CORAZON.getDefaultState());
                l.playSound(null, centro, SoundEvents.SCULK_CATALYST_BLOOM, SoundSource.HOSTILE, 3, 0.5f);
            }
        }
        return cambia;
    }

    /** Un sitio de la superficie del foco donde pueda salir algo, o null. */
    @Nullable
    public BlockPos sitio(ServerLevel l) {
        for (int i = 0; i < 24 && !frente.isEmpty(); i++) {
            BlockPos p = BlockPos.of(frente.getLong(l.random.nextInt(frente.size()))).above();
            if (l.isLoaded(p) && l.getBlockState(p).getCollisionShape(l, p).isEmpty() && l.getBlockState(p.above()).getCollisionShape(l, p.above()).isEmpty()
                    && l.getBlockState(p.below()).isCollisionShapeFullBlock(l, p.below()))
                return p;
        }
        return null;
    }

    // ------------------------------------------------------------------ curar

    /** Cura un bloque suelto (el pulverizador, la granada y el difusor). Dice si estaba enfermo. */
    public boolean curar(ServerLevel l, BlockPos p) {
        int n = antes.remove(p.asLong());
        if (n < 0)
            return false;
        frente.rem(p.asLong());
        devolver(l, p, paleta.get(n));
        return true;
    }

    private static void devolver(ServerLevel l, BlockPos p, BlockState era) {
        BlockState hay = l.getBlockState(p);
        // donde no había más que aire o una planta, si alguien ha puesto algo, se queda
        if (hay.is(Transformar.INFECCION) && !hay.is(InfeccionBlocks.CORAZON.get()) || hay.isAir() && !era.isAir() && era.getCollisionShape(l, p).isEmpty())
            l.setBlock(p, era, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    /** Empieza la onda que lo cura todo. */
    public void morir(ServerLevel l) {
        if (muere)
            return;
        muere = true;
        defiende = false;
        onda = 0;
        cola = null;
        if (l.getBlockState(centro).is(InfeccionBlocks.CORAZON.get()))
            l.setBlockAndUpdate(centro, Blocks.AIR.defaultBlockState());
    }

    public float onda() {
        return onda;
    }

    private double lejos(long k) {
        return Math.sqrt(centro.distSqr(BlockPos.of(k)));
    }

    private boolean curando(ServerLevel l) {
        onda += 0.32f;
        if (cola == null) {
            // de lejos a cerca, y a la misma distancia lo de arriba antes: así se saca del final primero el suelo y luego su hierba
            cola = antes.keySet().toLongArray();
            it.unimi.dsi.fastutil.longs.LongArrays.quickSort(cola, (a, b) -> {
                int c = Integer.compare((int) (lejos(b) / 1.5), (int) (lejos(a) / 1.5));
                return c != 0 ? c : Integer.compare(BlockPos.getY(b), BlockPos.getY(a));
            });
            quedan = cola.length;
        }
        int hechos = 0;
        while (quedan > 0 && hechos < 400) {
            long k = cola[quedan - 1];
            if (lejos(k) > onda)
                break;
            quedan--;
            BlockPos p = BlockPos.of(k);
            if (!l.isLoaded(p))
                continue;
            int n = antes.remove(k);
            if (n >= 0) {
                devolver(l, p, paleta.get(n));
                hechos++;
                if (l.random.nextInt(7) == 0)
                    l.sendParticles(ParticleTypes.HAPPY_VILLAGER, p.getX() + 0.5, p.getY() + 1.1, p.getZ() + 0.5, 2, 0.4, 0.2, 0.4, 0);
            }
        }
        Aparecer.onda(l, this);
        // lo que estaba en trozos sin cargar se mira otra vez cada rato
        if (quedan == 0 && !antes.isEmpty() && onda > 60 && ++reloj % 40 == 0)
            cola = null;
        return true;
    }

    boolean acabado() {
        return muere && antes.isEmpty() && onda > 46;
    }

    // ------------------------------------------------------------------ guardar

    CompoundTag guardar() {
        CompoundTag t = new CompoundTag();
        t.putInt("Id", id);
        t.putLong("Centro", centro.asLong());
        t.putInt("Etapa", etapa);
        t.putBoolean("Muere", muere);
        t.putBoolean("Defiende", defiende);
        t.putBoolean("Laboratorio", laboratorio);
        t.putFloat("Onda", onda);
        ListTag pal = new ListTag();
        paleta.forEach(st -> pal.add(NbtUtils.writeBlockState(st)));
        t.put("Paleta", pal);
        long[] sitios = antes.keySet().toLongArray();
        int[] cual = new int[sitios.length];
        for (int i = 0; i < cual.length; i++)
            cual[i] = antes.get(sitios[i]);
        t.putLongArray("Sitios", sitios);
        t.putIntArray("Cual", cual);
        t.putLongArray("Frente", frente.toLongArray());
        return t;
    }

    static Foco leer(CompoundTag t, HolderGetter<Block> bloques) {
        Foco f = new Foco(t.getInt("Id"), BlockPos.of(t.getLong("Centro")));
        f.etapa = Mth.clamp(t.getInt("Etapa"), 1, ETAPAS);
        f.muere = t.getBoolean("Muere");
        f.defiende = t.getBoolean("Defiende");
        f.laboratorio = t.getBoolean("Laboratorio");
        f.onda = t.getFloat("Onda");
        for (Tag x : t.getList("Paleta", Tag.TAG_COMPOUND)) {
            BlockState st = NbtUtils.readBlockState(bloques, (CompoundTag) x);
            f.numeros.putIfAbsent(st, f.paleta.size());
            f.paleta.add(st);
        }
        long[] sitios = t.getLongArray("Sitios");
        int[] cual = t.getIntArray("Cual");
        if (sitios.length == cual.length)
            for (int i = 0; i < sitios.length; i++)
                if (cual[i] < f.paleta.size())
                    f.antes.put(sitios[i], cual[i]);
        for (long k : t.getLongArray("Frente"))
            f.frente.add(k);
        VoltajeInfeccion.LOG.debug("Foco {} en {}: etapa {}, {} bloques", f.id, f.centro, f.etapa, f.antes.size());
        return f;
    }
}
