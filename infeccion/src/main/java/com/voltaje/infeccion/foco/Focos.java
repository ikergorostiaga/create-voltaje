package com.voltaje.infeccion.foco;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.infeccion.InfeccionBlocks;
import com.voltaje.infeccion.VoltajeInfeccion;
import com.voltaje.infeccion.red.Red;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Todos los focos de la infección de un mundo. */
@EventBusSubscriber(modid = VoltajeInfeccion.MOD_ID)
public final class Focos extends SavedData {

    /** Si la infección crece sola, y hasta dónde llega como mucho cada foco. */
    public static GameRules.Key<GameRules.BooleanValue> CRECE;
    public static GameRules.Key<GameRules.IntegerValue> RADIO;

    private final List<Foco> focos = new ArrayList<>();
    private int siguiente = 1;

    /** Hay que registrarlas al arrancar, y desde el hilo principal. */
    public static void reglas() {
        CRECE = GameRules.register("voltajeInfeccionCrece", GameRules.Category.UPDATES, GameRules.BooleanValue.create(true));
        RADIO = GameRules.register("voltajeInfeccionRadio", GameRules.Category.UPDATES, GameRules.IntegerValue.create(42));
    }

    public static Focos de(ServerLevel l) {
        return l.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Focos::new, Focos::leer), "voltaje_infeccion");
    }

    public List<Foco> todos() {
        return focos;
    }

    /** El foco más cercano a menos de tantos bloques (en horizontal), sin contar los que ya se están curando. */
    @Nullable
    public Foco cerca(BlockPos p, double radio) {
        Foco mejor = null;
        double d = radio * radio;
        for (Foco f : focos) {
            double x = f.centro.getX() - p.getX(), z = f.centro.getZ() - p.getZ(), q = x * x + z * z;
            if (!f.muere() && q < d) {
                d = q;
                mejor = f;
            }
        }
        return mejor;
    }

    /** El foco al que pertenece este corazón. */
    @Nullable
    public Foco en(BlockPos p) {
        for (Foco f : focos)
            if (f.centro.equals(p))
                return f;
        return null;
    }

    /** Empieza un foco nuevo, con su corazón. */
    public Foco empezar(ServerLevel l, BlockPos p) {
        Foco ya = en(p);
        if (ya != null)
            return ya;
        Foco f = new Foco(siguiente++, p);
        focos.add(f);
        if (!l.getBlockState(p).is(InfeccionBlocks.CORAZON.get()))
            l.setBlockAndUpdate(p, InfeccionBlocks.CORAZON.getDefaultState());
        setDirty();
        return f;
    }

    /** Cura lo que haya en un radio. Dice cuántos bloques. */
    public int limpiar(ServerLevel l, BlockPos c, double radio, int tope) {
        int n = 0, r = (int) Math.ceil(radio);
        for (Foco f : focos) {
            double lejos = 50 + radio;
            if (f.centro.distSqr(c) > lejos * lejos)
                continue;
            for (BlockPos p : BlockPos.betweenClosed(c.offset(-r, -r, -r), c.offset(r, r, r))) {
                if (n >= tope)
                    break;
                if (p.distSqr(c) <= radio * radio && f.curar(l, p.immutable()))
                    n++;
            }
        }
        if (n > 0)
            setDirty();
        return n;
    }

    /** Para las pruebas: fuera todos los focos, sin esperar a la onda. */
    public void olvidar() {
        focos.clear();
        setDirty();
    }

    @SubscribeEvent
    public static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel l))
            return;
        Focos t = de(l);
        boolean cambia = false;
        for (int i = t.focos.size() - 1; i >= 0; i--) {
            Foco f = t.focos.get(i);
            cambia |= f.tick(l);
            if (f.acabado()) {
                t.focos.remove(i);
                cambia = true;
            }
        }
        if (cambia)
            t.setDirty();
        if (l.getGameTime() % 10 == 0)
            for (ServerPlayer p : l.players())
                contar(l, t, p);
    }

    /** Le cuenta a cada jugador el foco que tiene encima: para la niebla y las esporas. */
    private static void contar(ServerLevel l, Focos t, ServerPlayer p) {
        Foco cual = null;
        double d = 90 * 90;
        for (Foco f : t.focos) {
            double q = f.centro.distSqr(p.blockPosition());
            if (q < d) {
                d = q;
                cual = f;
            }
        }
        boolean tenia = p.getPersistentData().getBoolean("VoltajeInfeccionCerca");
        if (cual != null)
            PacketDistributor.sendToPlayer(p, new Red.Cerca(cual.centro, cual.muere() ? 0 : cual.etapa(), cual.radio(l), cual.muere() ? cual.onda() : -1));
        else if (tenia)
            PacketDistributor.sendToPlayer(p, new Red.Cerca(BlockPos.ZERO, 0, 0, -1));
        if (tenia != (cual != null))
            p.getPersistentData().putBoolean("VoltajeInfeccionCerca", cual != null);
    }

    // ------------------------------------------------------------------ guardar

    @Override
    public CompoundTag save(CompoundTag t, HolderLookup.Provider registros) {
        ListTag l = new ListTag();
        focos.forEach(f -> l.add(f.guardar()));
        t.put("Focos", l);
        t.putInt("Siguiente", siguiente);
        return t;
    }

    private static Focos leer(CompoundTag t, HolderLookup.Provider registros) {
        Focos f = new Focos();
        f.siguiente = Math.max(1, t.getInt("Siguiente"));
        for (Tag x : t.getList("Focos", Tag.TAG_COMPOUND))
            f.focos.add(Foco.leer((CompoundTag) x, registros.lookupOrThrow(Registries.BLOCK)));
        return f;
    }
}
