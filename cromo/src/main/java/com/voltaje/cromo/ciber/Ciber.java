package com.voltaje.cromo.ciber;

import com.voltaje.cromo.VoltajeCromo;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;

/** El mundo digital. */
public final class Ciber {

    public static final ResourceKey<Level> MUNDO = ResourceKey.create(Registries.DIMENSION, VoltajeCromo.rl("ciberespacio"));
    public static final String[] SERVIDORES = { "Quiosco de barrio", "Banco Kilovatio", "Argos Seguridad", "La Bóveda Negra" };

    private Ciber() {
    }

    public static boolean es(Level level) {
        return level.dimension() == MUNDO;
    }

    public static ServerLevel mundo(MinecraftServer s) {
        return s.getLevel(MUNDO);
    }

    /** Cuántas conexiones se han hecho ya: cada una estrena una celda. */
    public static final class Celdas extends SavedData {

        private int siguiente = 0;

        public static Celdas de(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Celdas::new, Celdas::leer), "voltaje_celdas_red");
        }

        private static Celdas leer(CompoundTag t, HolderLookup.Provider r) {
            Celdas c = new Celdas();
            c.siguiente = t.getInt("Siguiente");
            return c;
        }

        /** Para las pruebas: la que tocaría ahora. */
        public int proxima() {
            return (siguiente + 1) % 28_000;
        }

        public int nueva() {
            setDirty();
            // antes del borde del mundo se vuelve a empezar
            siguiente = (siguiente + 1) % 28_000;
            return siguiente;
        }

        @Override
        public CompoundTag save(CompoundTag t, HolderLookup.Provider r) {
            t.putInt("Siguiente", siguiente);
            return t;
        }
    }
}
