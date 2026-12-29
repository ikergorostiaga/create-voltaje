package com.voltaje.defensa.guerra;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.nucleo.Dificultad;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

/** La guerra de bases de todo el servidor: los equipos, los retos, las guerras en marcha y lo que llevaban encima los que han caído. */
public class Guerras extends SavedData {

    private static final SavedData.Factory<Guerras> FABRICA = new SavedData.Factory<>(Guerras::new, Guerras::cargar, null);
    /** Segundos para contestar a un reto. */
    private static final int CONTESTAR = 180;
    /** Más cerca no vale: las dos bases se pisarían. */
    static final int MINIMO = 32;

    final Map<GlobalPos, Equipo> equipos = new LinkedHashMap<>();
    final List<Guerra> guerras = new ArrayList<>();
    /** Lo que llevaban los que han caído en una guerra, hasta que reaparezcan. */
    private final Map<UUID, CompoundTag> guardados = new HashMap<>();

    public static Guerras get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FABRICA, "voltaje_defensa_guerras");
    }

    // ------------------------------------------------------------------ equipos

    @Nullable
    public Equipo equipo(@Nullable GlobalPos p) {
        return p == null ? null : equipos.get(p);
    }

    /** El de ese núcleo; si no estaba apuntado, lo apunta. */
    Equipo apuntar(GlobalPos p) {
        Equipo e = equipos.get(p);
        if (e == null) {
            e = new Equipo(p);
            e.color = libre(e, equipos.size());
            equipos.put(p, e);
            setDirty();
        }
        return e;
    }

    /** El primer color desde ese que no lleve ya otro equipo de su mundo. */
    ColorEquipo libre(Equipo para, int desde) {
        for (int i = 0; i < ColorEquipo.values().length; i++) {
            ColorEquipo c = ColorEquipo.de(desde + i);
            if (equipos.values().stream().noneMatch(e -> e != para && e.color == c && e.sitio.dimension().equals(para.sitio.dimension())))
                return c;
        }
        return ColorEquipo.de(desde);
    }

    /** El equipo de ese jugador, o null. Cada uno está solo en uno. */
    @Nullable
    public Equipo de(@Nullable UUID quien) {
        if (quien != null)
            for (Equipo e : equipos.values())
                if (e.miembros.containsKey(quien))
                    return e;
        return null;
    }

    void unir(Equipo e, Player p) {
        for (Equipo x : equipos.values())
            x.miembros.remove(p.getUUID());
        e.miembros.put(p.getUUID(), p.getGameProfile().getName());
        setDirty();
    }

    /** Han quitado el núcleo: si estaba en guerra, la pierde. */
    void quitar(MinecraftServer server, GlobalPos p) {
        Guerra g = de(p);
        if (g != null)
            g.caido(server, p);
        equipos.remove(p);
        setDirty();
    }

    // ------------------------------------------------------------------ guerras

    /** La guerra en la que está ese núcleo, o null. */
    @Nullable
    public Guerra de(@Nullable GlobalPos p) {
        for (Guerra g : guerras)
            if (g.lado(p) >= 0)
                return g;
        return null;
    }

    /** Si ese jugador está ahora mismo en plena batalla. */
    @Nullable
    Guerra batalla(@Nullable UUID quien) {
        if (guerras.isEmpty())
            return null;
        Equipo e = de(quien);
        Guerra g = e == null ? null : de(e.sitio);
        return g != null && g.fase == Guerra.BATALLA ? g : null;
    }

    /** Si los dos están en la misma batalla, cada uno en un bando. */
    public static boolean rivales(@Nullable Level level, @Nullable UUID a, @Nullable UUID b) {
        if (!(level instanceof ServerLevel server) || a == null || b == null)
            return false;
        Guerras gs = get(server.getServer());
        Guerra g = gs.batalla(a);
        return g != null && g == gs.batalla(b) && gs.de(a) != gs.de(b);
    }

    /** Si están en el mismo equipo. */
    public static boolean companeros(@Nullable Level level, @Nullable UUID a, @Nullable UUID b) {
        if (!(level instanceof ServerLevel server) || a == null || b == null)
            return false;
        Equipo e = get(server.getServer()).de(a);
        return e != null && e.es(b);
    }

    /** Los otros núcleos de este mundo, del más cercano al más lejano. */
    List<Equipo> rivales(GlobalPos p) {
        return equipos.values().stream().filter(e -> !e.maquina && !e.sitio.equals(p) && e.sitio.dimension() == p.dimension())
                .sorted(java.util.Comparator.comparingDouble(e -> e.sitio.pos().distSqr(p.pos()))).limit(20).toList();
    }

    /** Devuelve por qué no puede, o null si el reto ya está mandado. */
    @Nullable
    String retar(MinecraftServer server, GlobalPos yo, GlobalPos otro) {
        Equipo a = equipos.get(yo), b = equipos.get(otro);
        if (a == null || b == null || b.maquina || yo.equals(otro) || yo.dimension() != otro.dimension())
            return "Ese núcleo ya no está";
        if (de(yo) != null || de(otro) != null)
            return "Ya hay una guerra en marcha";
        if (yo.pos().distSqr(otro.pos()) < MINIMO * MINIMO)
            return "Está demasiado cerca: tiene que haber " + MINIMO + " bloques entre los dos";
        if (yo.equals(b.retador))
            return "Ya le has retado: falta que conteste";
        // si el otro ya te había retado, es que los dos queréis
        if (otro.equals(a.retador))
            return aceptar(server, yo);
        b.retador = yo;
        b.caduca = CONTESTAR;
        decir(server, b, Component.literal("¡" + a.nombre() + " os reta a una guerra! Contestad en vuestro núcleo antes de 3 minutos.").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        decir(server, a, Component.literal("Reto enviado a " + b.nombre()).withStyle(ChatFormatting.YELLOW));
        return null;
    }

    @Nullable
    String aceptar(MinecraftServer server, GlobalPos yo) {
        Equipo a = equipos.get(yo), b = a == null ? null : equipos.get(a.retador);
        if (a == null || b == null)
            return "Nadie te ha retado";
        if (de(yo) != null || de(b.sitio) != null)
            return "Ya hay una guerra en marcha";
        a.retador = b.retador = null;
        guerras.add(new Guerra(b.sitio, yo));
        setDirty();
        guerras.get(guerras.size() - 1).empezar(server);
        return null;
    }

    void rechazar(MinecraftServer server, GlobalPos yo) {
        Equipo a = equipos.get(yo), b = a == null ? null : equipos.get(a.retador);
        if (a == null)
            return;
        a.retador = null;
        if (b != null)
            decir(server, b, Component.literal(a.nombre() + " no quiere guerra").withStyle(ChatFormatting.GRAY));
    }

    /** Despliega un fuerte enemigo cerca y empieza la guerra contra él. Devuelve por qué no puede, o null. */
    @Nullable
    String contraMaquina(ServerLevel level, BlockPos pos, Dificultad dificultad, boolean sola) {
        GlobalPos yo = GlobalPos.of(level.dimension(), pos);
        if (de(yo) != null)
            return "Ya hay una guerra en marcha";
        if (level.getDifficulty() == Difficulty.PEACEFUL)
            return "En dificultad pacífica no hay guerras contra la Máquina";
        Fuerte f = Fuerte.buscar(level, pos, this);
        if (f == null)
            return "No hay sitio para el fuerte enemigo: hace falta terreno llano y despejado a unos 60 bloques";
        Guerra g = new Guerra(yo, f.nucleo(level));
        g.fuerte = f;
        g.dificultad = dificultad;
        g.sola = sola;
        guerras.add(g);
        Equipo e = apuntar(g.bandos[1]);
        e.maquina = true;
        e.abierto = false;
        e.color = apuntar(yo).color == ColorEquipo.ROJO ? ColorEquipo.MORADO : ColorEquipo.ROJO;
        g.empezar(level.getServer());
        setDirty();
        return null;
    }

    static void decir(MinecraftServer server, @Nullable Equipo e, Component c) {
        if (e != null)
            for (UUID id : e.miembros.keySet()) {
                ServerPlayer p = server.getPlayerList().getPlayer(id);
                if (p != null)
                    p.sendSystemMessage(c);
            }
    }

    // ------------------------------------------------------------------ cada tick

    void tick(MinecraftServer server) {
        int t = server.getTickCount();
        if (!guardados.isEmpty() && t % 5 == 0)
            for (UUID id : List.copyOf(guardados.keySet())) {
                ServerPlayer p = server.getPlayerList().getPlayer(id);
                if (p != null && p.isAlive() && !p.isSpectator())
                    devolver(p);
            }
        if (t % 20 == 0)
            for (Equipo e : equipos.values())
                if (e.retador != null && --e.caduca <= 0) {
                    decir(server, equipos.get(e.retador), Component.literal(e.nombre() + " no ha contestado al reto").withStyle(ChatFormatting.GRAY));
                    e.retador = null;
                }
        if (guerras.isEmpty())
            return;
        for (Guerra g : List.copyOf(guerras))
            if (g.tick(server)) {
                guerras.remove(g);
                if (g.fuerte != null)
                    equipos.remove(g.bandos[1]);
            }
        setDirty();
    }

    // ------------------------------------------------------------------ los que caen

    /** Al morir en la guerra no se pierde nada: se guarda y se devuelve al reaparecer. */
    void caido(ServerPlayer p) {
        CompoundTag t = new CompoundTag();
        t.put("Objetos", p.getInventory().save(new ListTag()));
        t.putInt("Nivel", p.experienceLevel);
        t.putFloat("Progreso", p.experienceProgress);
        t.putInt("Total", p.totalExperience);
        guardados.put(p.getUUID(), t);
        p.getInventory().clearContent();
        p.experienceLevel = 0;
        p.experienceProgress = 0;
        p.totalExperience = 0;
        setDirty();
    }

    private void devolver(ServerPlayer p) {
        CompoundTag t = guardados.remove(p.getUUID());
        if (t == null)
            return;
        // si ya había cogido algo, no se pierde
        List<ItemStack> nuevo = new ArrayList<>();
        for (int i = 0; i < p.getInventory().getContainerSize(); i++)
            if (!p.getInventory().getItem(i).isEmpty())
                nuevo.add(p.getInventory().getItem(i).copy());
        p.getInventory().load(t.getList("Objetos", Tag.TAG_COMPOUND));
        nuevo.forEach(p.getInventory()::placeItemBackInInventory);
        p.experienceProgress = t.getFloat("Progreso");
        p.totalExperience = t.getInt("Total");
        p.setExperienceLevels(t.getInt("Nivel"));
        p.inventoryMenu.broadcastChanges();
        setDirty();
    }

    // ------------------------------------------------------------------ guardar

    private static Guerras cargar(CompoundTag tag, HolderLookup.Provider registries) {
        Guerras g = new Guerras();
        ListTag l = tag.getList("Equipos", Tag.TAG_COMPOUND);
        for (int i = 0; i < l.size(); i++) {
            Equipo e = Equipo.cargar(l.getCompound(i));
            g.equipos.put(e.sitio, e);
        }
        l = tag.getList("Guerras", Tag.TAG_COMPOUND);
        for (int i = 0; i < l.size(); i++)
            g.guerras.add(Guerra.cargar(l.getCompound(i)));
        CompoundTag c = tag.getCompound("Guardados");
        for (String k : c.getAllKeys())
            g.guardados.put(UUID.fromString(k), c.getCompound(k));
        return g;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag l = new ListTag();
        equipos.values().forEach(e -> l.add(e.guardar()));
        tag.put("Equipos", l);
        ListTag m = new ListTag();
        guerras.forEach(g -> m.add(g.guardar()));
        tag.put("Guerras", m);
        CompoundTag c = new CompoundTag();
        guardados.forEach((id, t) -> c.put(id.toString(), t));
        tag.put("Guardados", c);
        return tag;
    }
}
