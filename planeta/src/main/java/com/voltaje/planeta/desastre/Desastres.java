package com.voltaje.planeta.desastre;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.planeta.VoltajePlaneta;
import com.voltaje.planeta.estacion.EstacionBlockEntity;
import com.voltaje.planeta.red.Aviso;
import com.voltaje.planeta.red.Red;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Los desastres de un mundo: los que se acercan, los que hay ahora y cuándo toca el próximo. Los naturales solo ocurren cerca de una Estación
 * de alertas en marcha, así que nadie se los encuentra sin haberlos pedido, y desde ella se apagan.
 */
@EventBusSubscriber(modid = VoltajePlaneta.MOD_ID)
public class Desastres extends SavedData {

    /** Cada cuánto, en ticks: de a, y según el ritmo (pocos, normal y muchos). */
    private static final int[][] CADA = { { 72_000, 132_000 }, { 32_000, 64_000 }, { 9_000, 18_000 } };
    /** Hasta dónde cubre una estación. */
    public static final int CUBRE = 220;
    /** Sin un sismógrafo, un terremoto se nota con este margen. */
    public static final int SIN_SISMOGRAFO = 300;

    private static final Map<ResourceKey<Level>, Set<BlockPos>> ESTACIONES = new HashMap<>();
    private static final Set<UUID> CON_AVISO = new HashSet<>();

    private boolean naturales = true;
    private int ritmo = 1, falta = -1, siguiente = 1;
    public final List<Desastre> todos = new ArrayList<>();

    public static Desastres de(ServerLevel l) {
        return l.getDataStorage().computeIfAbsent(new Factory<>(Desastres::new, Desastres::leer), "voltaje_desastres");
    }

    // ------------------------------------------------------------------ las estaciones

    /** Una estación en marcha se apunta aquí en cada tick, y se borra al pararse. */
    public static void estacion(Level l, BlockPos p, boolean si) {
        Set<BlockPos> s = ESTACIONES.computeIfAbsent(l.dimension(), k -> new HashSet<>());
        if (si)
            s.add(p.immutable());
        else
            s.remove(p);
    }

    /** Si esa estación sabe ya de ese desastre. */
    public static boolean sabe(EstacionBlockEntity e, Desastre d) {
        double lejos = Math.min(d.sitio.distanceToSqr(e.getBlockPos().getCenter()), d.meta.distanceToSqr(e.getBlockPos().getCenter()));
        if (lejos > (CUBRE + 120) * (CUBRE + 120))
            return false;
        return d.tipo != Tipo.TERREMOTO || d.empezado() || d.espera <= SIN_SISMOGRAFO || e.sismografo();
    }

    @Nullable
    private static EstacionBlockEntity estacion(ServerLevel l, BlockPos p) {
        return l.isLoaded(p) && l.getBlockEntity(p) instanceof EstacionBlockEntity e && e.enMarcha() ? e : null;
    }

    // ------------------------------------------------------------------ ajustes

    public boolean naturales() {
        return naturales;
    }

    public void naturales(boolean si) {
        naturales = si;
        setDirty();
    }

    public int ritmo() {
        return ritmo;
    }

    public void ritmo(int r) {
        ritmo = Mth.clamp(r, 0, 2);
        falta = -1;
        setDirty();
    }

    public Desastre poner(Desastre d) {
        d.id = siguiente++;
        todos.add(d);
        setDirty();
        return d;
    }

    /** Para todo lo que hay. */
    public void parar(ServerLevel l) {
        todos.forEach(d -> d.quitar(l));
        todos.clear();
        setDirty();
    }

    // ------------------------------------------------------------------ el reloj

    @SubscribeEvent
    public static void cadaTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel l))
            return;
        Desastres d = de(l);
        if (l.dimension() == Level.OVERWORLD && d.naturales && l.getGameTime() % 20 == 0)
            d.naturaleza(l);
        if (!d.todos.isEmpty()) {
            for (Iterator<Desastre> i = List.copyOf(d.todos).iterator(); i.hasNext();) {
                Desastre x = i.next();
                if (x.tick(l))
                    d.todos.remove(x);
            }
            d.setDirty();
        }
        if (l.getGameTime() % 10 == 0)
            d.avisar(l);
    }

    @SubscribeEvent
    public static void alCerrar(ServerStoppedEvent event) {
        ESTACIONES.clear();
        CON_AVISO.clear();
        Proteccion.olvidar();
    }

    /** El tiempo solo corre si hay una estación en marcha con alguien cerca. */
    private void naturaleza(ServerLevel l) {
        if (!todos.isEmpty())
            return;
        List<BlockPos> valen = new ArrayList<>();
        for (BlockPos p : ESTACIONES.getOrDefault(l.dimension(), Set.of()))
            if (estacion(l, p) != null && l.hasNearbyAlivePlayer(p.getX(), p.getY(), p.getZ(), 160))
                valen.add(p);
        if (valen.isEmpty())
            return;
        RandomSource r = l.getRandom();
        if (falta < 0)
            falta = Mth.nextInt(r, CADA[ritmo][0], CADA[ritmo][1]);
        falta -= 20;
        setDirty();
        if (falta > 0)
            return;
        falta = -1;
        Vec3 meta = valen.get(r.nextInt(valen.size())).getCenter();
        int s = r.nextInt(100), f = s < 30 ? 1 : s < 60 ? 2 : s < 82 ? 3 : s < 94 ? 4 : 5;
        int cual = r.nextInt(10);
        Desastre d = crear(l, cual < 5 ? Tipo.TORNADO : cual < 8 ? Tipo.TERREMOTO : Tipo.TSUNAMI, f, meta, 70, 0);
        if (d == null)
            // aquí no llega el mar
            d = crear(l, r.nextBoolean() ? Tipo.TORNADO : Tipo.TERREMOTO, f, meta, 70, 0);
        if (d != null)
            poner(d);
    }

    /**
     * Prepara un desastre que va a por ese sitio, sin ponerlo todavía. fallo: a cuántos bloques puede pasar de él. espera: con cuánto margen (0,
     * lo normal). Devuelve null si ahí no puede haberlo: un tsunami lejos del mar.
     */
    @Nullable
    public static Desastre crear(ServerLevel l, Tipo tipo, int fuerza, Vec3 meta, double fallo, int espera) {
        RandomSource r = l.getRandom();
        double a = r.nextDouble() * Math.PI * 2, lejos = fallo * Math.sqrt(r.nextDouble());
        Vec3 donde = meta.add(Math.cos(a) * lejos, 0, Math.sin(a) * lejos);
        int e = espera > 0 ? espera : tipo.aviso;
        switch (tipo) {
            case TORNADO -> {
                double rumbo = r.nextDouble() * Math.PI * 2;
                Vec3 de = donde.subtract(Math.cos(rumbo) * Tornado.CAMINO, 0, Math.sin(rumbo) * Tornado.CAMINO);
                return new Tornado(fuerza, e, suelo(l, de), meta, rumbo);
            }
            case TERREMOTO -> {
                return new Terremoto(fuerza, e, suelo(l, donde), meta, r.nextDouble() * Math.PI * 2);
            }
            default -> {
                return Costa.buscar(l, fuerza, e, meta);
            }
        }
    }

    /** Ese sitio, a la altura del suelo si está cargado. */
    public static Vec3 suelo(ServerLevel l, Vec3 v) {
        BlockPos p = BlockPos.containing(v);
        return l.isLoaded(p) ? new Vec3(v.x, l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getX(), p.getZ()), v.z) : v;
    }

    // ------------------------------------------------------------------ dar la voz

    private void avisar(ServerLevel l) {
        Set<BlockPos> aqui = ESTACIONES.getOrDefault(l.dimension(), Set.of());
        List<EstacionBlockEntity> estaciones = new ArrayList<>();
        for (BlockPos p : List.copyOf(aqui)) {
            EstacionBlockEntity e = estacion(l, p);
            if (e == null)
                aqui.remove(p);
            else
                estaciones.add(e);
        }
        for (EstacionBlockEntity e : estaciones)
            for (Desastre d : todos)
                if (sabe(e, d) && d.avisadas.add(e.getBlockPos()))
                    e.alarmar(l, d);
        for (ServerPlayer p : l.players()) {
            List<Aviso> suyos = new ArrayList<>();
            for (Desastre d : todos)
                for (EstacionBlockEntity e : estaciones)
                    if (suyos.size() < 16 && p.distanceToSqr(e.getBlockPos().getCenter()) < CUBRE * CUBRE && sabe(e, d)) {
                        suyos.add(d.aviso());
                        break;
                    }
            if (!suyos.isEmpty() || CON_AVISO.contains(p.getUUID()))
                PacketDistributor.sendToPlayer(p, new Red.Avisos(suyos));
            if (suyos.isEmpty())
                CON_AVISO.remove(p.getUUID());
            else
                CON_AVISO.add(p.getUUID());
        }
    }

    // ------------------------------------------------------------------ guardar

    private static Desastres leer(CompoundTag t, HolderLookup.Provider r) {
        Desastres d = new Desastres();
        d.naturales = !t.contains("Naturales") || t.getBoolean("Naturales");
        d.ritmo = t.contains("Ritmo") ? t.getInt("Ritmo") : 1;
        d.falta = t.contains("Falta") ? t.getInt("Falta") : -1;
        for (Tag x : t.getList("Vienen", Tag.TAG_COMPOUND)) {
            Desastre v = Desastre.leer((CompoundTag) x);
            v.id = d.siguiente++;
            d.todos.add(v);
        }
        return d;
    }

    /** Los que ya han empezado se acaban si se cierra el mundo: solo se guardan los que se acercan. */
    @Override
    public CompoundTag save(CompoundTag t, HolderLookup.Provider r) {
        t.putBoolean("Naturales", naturales);
        t.putInt("Ritmo", ritmo);
        t.putInt("Falta", falta);
        ListTag l = new ListTag();
        for (Desastre d : todos)
            if (!d.empezado())
                l.add(d.guardar());
        t.put("Vienen", l);
        return t;
    }
}
