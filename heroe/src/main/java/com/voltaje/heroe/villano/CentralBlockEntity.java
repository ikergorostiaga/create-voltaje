package com.voltaje.heroe.villano;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.heroe.AparatoBlockEntity;
import com.voltaje.heroe.HeroeRegistro;
import com.voltaje.heroe.Logros;
import com.voltaje.heroe.red.Red;
import com.voltaje.heroe.traje.Puesto;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/** La Central de emergencias: recibe los avisos de la ciudad. Solo pasan cosas si está encendida, y siempre lejos de ella. */
public class CentralBlockEntity extends AparatoBlockEntity {

    public static final int ENCENDER = 0, RITMO = 1, RETAR = 2, FE = 15, CERCA = 160, FAMA_RETO = 40;
    public static final String[] RITMOS = { "Tranquilo", "Normal", "Ciudad en crisis" };
    private static final int[] ESPERAS = { 12_000, 6_000, 2_400 };

    public boolean encendida = false;
    public int ritmo = 1;
    @Nullable
    public Emergencia activa;
    public int espera = 1_200, queda = 0, resueltas = 0, turno = 0;
    public Vec3 sitio = Vec3.ZERO;
    private final Set<UUID> quienes = new HashSet<>();
    /** La fama que ha dado esta central a cada uno. */
    public final Map<String, Integer> famosos = new LinkedHashMap<>();
    private final Set<UUID> ayudan = new HashSet<>();

    public CentralBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 200_000, 4_000);
    }

    @Override
    public String nombre() {
        return "Central de emergencias";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    " + (activa != null ? "¡" + activa.nombre + "! Quedan " + queda / 20 + " s" : encendida ? "Todo en calma" : "Apagada: no pasará nada")).withStyle(activa != null ? ChatFormatting.RED : ChatFormatting.GRAY));
    }

    @Override
    public void ajustar(Player p, int campo, int valor) {
        switch (campo) {
            case ENCENDER -> {
                encendida = !encendida;
                if (!encendida && activa != null)
                    limpiar();
                espera = Math.min(espera, 1_200);
            }
            case RITMO -> {
                ritmo = Math.floorMod(valor, RITMOS.length);
                espera = Math.min(espera, ESPERAS[ritmo]);
            }
            case RETAR -> {
                if (level instanceof ServerLevel l && activa == null && fe() > 1000) {
                    if (p instanceof ServerPlayer sp && Fama.puntos(sp) < FAMA_RETO && !p.isCreative())
                        p.displayClientMessage(Component.literal("El Doctor no pierde el tiempo con desconocidos: te hace falta fama " + FAMA_RETO + " (tienes " + Fama.puntos(sp) + ")").withStyle(ChatFormatting.YELLOW), true);
                    else
                        empezar(l, Emergencia.DOCTOR, null);
                }
            }
            default -> {
            }
        }
        setChanged();
        sendData();
    }

    @Override
    protected boolean trabajar(ServerLevel l) {
        if (!encendida && activa == null)
            return false;
        if (!gastar(FE)) {
            if (activa != null)
                limpiar();
            return false;
        }
        List<ServerPlayer> cerca = cerca(l, CERCA);
        if (activa == null) {
            if (!cerca.isEmpty() && --espera <= 0) {
                espera = ESPERAS[ritmo];
                Emergencia e = Emergencia.TODAS[turno++ % 3];
                empezar(l, e, null);
            }
            return true;
        }
        queda--;
        for (ServerPlayer p : cerca)
            if (p.position().distanceTo(sitio) < 90 && Puesto.listo(p) != null)
                ayudan.add(p.getUUID());
        vigilar(l);
        if (activa != null && ticks % 10 == 0)
            for (ServerPlayer p : cerca(l, 400))
                PacketDistributor.sendToPlayer(p, new Red.Marca(activa.ordinal(), sitio, queda / 20));
        return true;
    }

    private List<ServerPlayer> cerca(ServerLevel l, double r) {
        Vec3 c = worldPosition.getCenter();
        return l.players().stream().filter(p -> p.isAlive() && !p.isSpectator() && p.distanceToSqr(c) < r * r).toList();
    }

    // ------------------------------------------------------------------ una emergencia

    public void empezar(ServerLevel l, Emergencia e, @Nullable Vec3 donde) {
        double a = l.random.nextDouble() * Math.PI * 2, r = 55 + l.random.nextInt(25);
        BlockPos b = donde != null ? BlockPos.containing(donde) : worldPosition.offset((int) (Math.cos(a) * r), 0, (int) (Math.sin(a) * r));
        l.getChunkAt(b);
        BlockPos s = donde != null ? b : l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, b);
        quienes.clear();
        ayudan.clear();
        activa = e;
        queda = e.segundos * 20;
        sitio = s.getBottomCenter();
        switch (e) {
            case METEORITO -> {
                MeteoritoEntity m = HeroeRegistro.METEORITO.get().create(l);
                Vec3 v = new Vec3(l.random.nextGaussian() * 0.03, -0.1, l.random.nextGaussian() * 0.03);
                int t = 1_250;
                m.moveTo(sitio.x - v.x * t, sitio.y - v.y * t, sitio.z - v.z * t);
                m.setDeltaMovement(v);
                nacer(l, m);
            }
            case AVION -> {
                AvionEntity m = HeroeRegistro.AVION.get().create(l);
                m.moveTo(sitio.x, sitio.y + 95, sitio.z, l.random.nextFloat() * 360, 0);
                nacer(l, m);
            }
            case ATRACO -> {
                for (int i = 0; i < 3; i++)
                    nacer(l, villano(l, VillanoEntity.LADRON, s.offset(i * 2 - 2, 0, i % 2 * 2)));
            }
            case DOCTOR -> {
                VillanoEntity v = villano(l, VillanoEntity.DOCTOR, s.above(18));
                nacer(l, v);
                v.decir(l, "¡Ja, ja, ja! ¿Quién se atreve con el Doctor Cortocircuito?");
                l.playSound(null, sitio.x, sitio.y + 10, sitio.z, HeroeRegistro.SON_VILLANO.get(), SoundSource.HOSTILE, 5, 0.9f);
            }
        }
        l.playSound(null, worldPosition, HeroeRegistro.SON_ALARMA.get(), SoundSource.BLOCKS, 3, 1);
        int lejos = (int) Math.round(sitio.distanceTo(worldPosition.getCenter()));
        for (ServerPlayer p : cerca(l, 400)) {
            Red.decir(p, "¡Emergencia! " + e.nombre + " a " + lejos + " metros de la central", 0xFF6A4A);
            PacketDistributor.sendToPlayer(p, new Red.Marca(e.ordinal(), sitio, queda / 20));
        }
        sendData();
    }

    private static VillanoEntity villano(ServerLevel l, int tipo, BlockPos p) {
        VillanoEntity v = HeroeRegistro.VILLANO.get().create(l);
        v.preparar(tipo);
        v.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, l.random.nextFloat() * 360, 0);
        return v;
    }

    private void nacer(ServerLevel l, Entity e) {
        quienes.add(e.getUUID());
        l.addFreshEntity(e);
    }

    /** Las entidades de la emergencia que hay ahora: para las pruebas. */
    public List<Entity> quienes(ServerLevel l) {
        List<Entity> r = new ArrayList<>();
        for (UUID u : quienes)
            if (l.getEntity(u) != null)
                r.add(l.getEntity(u));
        return r;
    }

    /** Cómo va: si ya se ha resuelto, si se ha perdido, o si sigue. */
    private void vigilar(ServerLevel l) {
        List<Entity> e = quienes(l);
        Emergencia que = activa;
        switch (que) {
            case METEORITO, AVION -> {
                Entity x = e.isEmpty() ? null : e.get(0);
                if (x != null)
                    sitio = x.position();
                if (x instanceof MeteoritoEntity m)
                    ultimo = m;
                if (x instanceof AvionEntity a && a.estado() >= AvionEntity.SALVADO) {
                    acabar(l, a.estado() == AvionEntity.SALVADO);
                    return;
                }
                if (x == null && ultimo == null && !l.isPositionEntityTicking(BlockPos.containing(sitio)))
                    return; // aún no se ha cargado ese trozo de mundo
                if (x == null) {
                    acabar(l, ultimo != null && ultimo.fin() == 1);
                    return;
                }
            }
            default -> {
                e.removeIf(x -> !x.isAlive());
                if (!e.isEmpty())
                    sitio = e.get(0).position();
                else if (l.isLoaded(BlockPos.containing(sitio))) {
                    acabar(l, true);
                    return;
                }
            }
        }
        if (queda <= 0)
            acabar(l, false);
    }

    @Nullable
    private MeteoritoEntity ultimo;

    private void acabar(ServerLevel l, boolean bien) {
        Emergencia e = activa;
        if (bien)
            resueltas++;
        // los que han echado una mano, y si no hay ninguno, el que esté más cerca
        List<ServerPlayer> heroes = new ArrayList<>(l.players().stream().filter(p -> ayudan.contains(p.getUUID())).toList());
        for (ServerPlayer p : heroes) {
            Fama.sumar(p, bien ? e.fama : -3);
            famosos.put(p.getGameProfile().getName(), Fama.puntos(p));
            if (bien) {
                Red.decir(p, e.nombre + ": resuelto. Fama +" + e.fama, 0x8AFF9A);
                p.giveExperiencePoints(e.fama * 8);
                Logros.dar(p, "emergencia");
                if (e == Emergencia.ATRACO)
                    Logros.dar(p, "atraco");
            } else
                Red.decir(p, e.nombre + ": no has llegado a tiempo. Fama -3", 0xFF6A4A);
        }
        limpiar();
        l.playSound(null, worldPosition, bien ? HeroeRegistro.SON_FAMA.get() : HeroeRegistro.SON_AVISO.get(), SoundSource.BLOCKS, 1.5f, 1);
    }

    /** Se acabó: se va lo que quede. */
    private void limpiar() {
        if (level instanceof ServerLevel l) {
            for (Entity e : quienes(l))
                if (!(e instanceof AvionEntity a && a.estado() >= AvionEntity.SALVADO) && e.isAlive()) {
                    e.ejectPassengers();
                    e.discard();
                }
            for (ServerPlayer p : l.players())
                PacketDistributor.sendToPlayer(p, new Red.Marca(-1, Vec3.ZERO, 0));
        }
        quienes.clear();
        ayudan.clear();
        ultimo = null;
        activa = null;
        setChanged();
        sendData();
    }

    public void alRomper() {
        if (activa != null)
            limpiar();
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.write(t, r, cliente);
        t.putBoolean("Encendida", encendida);
        t.putInt("Ritmo", ritmo);
        t.putInt("Espera", espera);
        t.putInt("Resueltas", resueltas);
        t.putInt("Turno", turno);
        t.putInt("Activa", activa == null ? -1 : activa.ordinal());
        t.putInt("Queda", queda);
        t.putDouble("X", sitio.x);
        t.putDouble("Y", sitio.y);
        t.putDouble("Z", sitio.z);
        CompoundTag f = new CompoundTag();
        famosos.forEach(f::putInt);
        t.put("Famosos", f);
        ListTag q = new ListTag();
        quienes.forEach(u -> q.add(NbtUtils.createUUID(u)));
        t.put("Quienes", q);
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.read(t, r, cliente);
        encendida = t.getBoolean("Encendida");
        ritmo = Math.floorMod(t.getInt("Ritmo"), RITMOS.length);
        espera = t.contains("Espera") ? t.getInt("Espera") : 1_200;
        resueltas = t.getInt("Resueltas");
        turno = t.getInt("Turno");
        int a = t.contains("Activa") ? t.getInt("Activa") : -1;
        activa = a < 0 || a >= Emergencia.TODAS.length ? null : Emergencia.TODAS[a];
        queda = t.getInt("Queda");
        sitio = new Vec3(t.getDouble("X"), t.getDouble("Y"), t.getDouble("Z"));
        famosos.clear();
        CompoundTag f = t.getCompound("Famosos");
        f.getAllKeys().stream().sorted(java.util.Comparator.comparingInt(k -> -f.getInt(k))).forEach(k -> famosos.put(k, f.getInt(k)));
        quienes.clear();
        for (Tag u : t.getList("Quienes", Tag.TAG_INT_ARRAY))
            quienes.add(NbtUtils.loadUUID(u));
    }
}
