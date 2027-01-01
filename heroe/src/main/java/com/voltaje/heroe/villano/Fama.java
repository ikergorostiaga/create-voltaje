package com.voltaje.heroe.villano;

import com.voltaje.heroe.HeroeBlocks;
import com.voltaje.heroe.HeroeItems;
import com.voltaje.heroe.HeroeRegistro;
import com.voltaje.heroe.Logros;
import com.voltaje.heroe.VoltajeHeroe;
import com.voltaje.heroe.red.Red;
import com.voltaje.heroe.traje.Modulo;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Lo famoso que es cada uno. Sube con cada emergencia resuelta, y a cada nivel le hacen un regalo. */
public enum Fama {
    DESCONOCIDO(0, "Desconocido"), VECINO(25, "Vecino ejemplar"), HEROE(60, "Héroe local"), LEYENDA(140, "Leyenda"), SUPER(300, "Superhéroe");

    public static final Fama[] TODAS = values();
    public final int desde;
    public final String nombre;

    Fama(int desde, String nombre) {
        this.desde = desde;
        this.nombre = nombre;
    }

    public static Fama de(int puntos) {
        Fama r = DESCONOCIDO;
        for (Fama f : TODAS)
            if (puntos >= f.desde)
                r = f;
        return r;
    }

    private static CompoundTag datos(Player p) {
        return p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound(VoltajeHeroe.MOD_ID);
    }

    public static int puntos(Player p) {
        return datos(p).getInt("Fama");
    }

    public static void sumar(ServerPlayer p, int n) {
        CompoundTag todo = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG), c = todo.getCompound(VoltajeHeroe.MOD_ID);
        int antes = c.getInt("Fama"), ahora = Math.max(0, antes + n), mejor = Math.max(c.getInt("Mejor"), antes);
        c.putInt("Fama", ahora);
        c.putInt("Mejor", Math.max(mejor, ahora));
        todo.put(VoltajeHeroe.MOD_ID, c);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, todo);
        for (Fama f : TODAS)
            if (mejor < f.desde && ahora >= f.desde)
                subir(p, f);
    }

    private static void subir(ServerPlayer p, Fama f) {
        Red.decir(p, "¡La gente habla de ti! Ahora eres: " + f.nombre, 0xFFE27A);
        p.playNotifySound(HeroeRegistro.SON_FAMA.get(), SoundSource.PLAYERS, 1, 1);
        Logros.dar(p, "fama_" + f.name().toLowerCase(java.util.Locale.ROOT));
        switch (f) {
            case VECINO -> {
                dar(p, new ItemStack(Items.EMERALD, 12));
                dar(p, new ItemStack(HeroeItems.PLACA.get(), 4));
            }
            case HEROE -> dar(p, HeroeBlocks.ESTATUA.asStack());
            case LEYENDA -> {
                dar(p, new ItemStack(HeroeItems.MODULOS.get(Modulo.TURBO).get()));
                dar(p, new ItemStack(Items.EMERALD_BLOCK, 4));
            }
            case SUPER -> {
                dar(p, new ItemStack(HeroeItems.NUCLEO_INESTABLE.get(), 4));
                dar(p, new ItemStack(Items.DIAMOND_BLOCK, 3));
            }
            default -> {
            }
        }
    }

    private static void dar(ServerPlayer p, ItemStack s) {
        if (!p.getInventory().add(s))
            p.drop(s, false);
    }
}
