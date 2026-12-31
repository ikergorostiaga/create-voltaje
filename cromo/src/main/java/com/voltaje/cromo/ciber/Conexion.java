package com.voltaje.cromo.ciber;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cromo.CromoRegistro;

import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;

/**
 * Lo que la red sabe de cada jugador: los datos que tiene guardados, el nivel de sus programas y, mientras está conectado, todo lo que ha dejado
 * fuera con su cuerpo (el inventario, la vida y el sitio). Se guarda con él, así que si el juego se cierra a medias no se pierde nada.
 */
public class Conexion {

    public static final int MEMORIA = 100;

    /** Los datos del banco: con ellos se pagan las mejoras. */
    public int datos = 0;
    public final int[] niveles = new int[Programa.values().length];
    /** El servidor más difícil al que se puede entrar (de 0 a 3) y cuántos ha abierto. */
    public int desbloqueado = 0, abiertos = 0;

    // lo que se queda fuera
    public boolean dentro = false;
    public ListTag inventario = new ListTag();
    public int casilla = 0, comida = 20;
    public float vida = 20, saturacion = 5;
    /** El sillón desde el que se ha conectado (nada, si ha sido con la cubierta). */
    @Nullable
    public GlobalPos sillon;
    public ResourceKey<Level> mundo = Level.OVERWORLD;
    public double x, y, z;
    public float yaw, pitch;

    // lo que solo importa mientras se juega: no se guarda
    /** Los ticks que faltan para entrar, a qué servidor y con quién. */
    public int entrando = 0, pedido = 0;
    @Nullable
    public UUID conQuien, cuerpo;
    @Nullable
    public Sesion sesion;
    public float memoria = MEMORIA;
    /** La última sala pisada, los ticks que lleva en la salida y los que faltan para que un láser le vuelva a dar. */
    public int sala = 0, saliendo = 0, quemado = 0;
    /** Si hay que sacarlo en el próximo tick, con todo o sin nada, y lo que se le dice. */
    public int fuera = 0;
    @Nullable
    public String motivo;
    /** El golpe que ha recibido su cuerpo, que le duele al volver. */
    public float golpe = 0;

    /** En mitad de un golpe o de un paso no se puede cambiar de mundo: se apunta y se hace enseguida. */
    public void sacar(boolean bien, @Nullable String motivo) {
        if (fuera != 0)
            return;
        fuera = bien ? 1 : -1;
        this.motivo = motivo;
    }

    public static Conexion de(Player p) {
        return p.getData(CromoRegistro.CONEXION);
    }

    public CompoundTag escribir() {
        CompoundTag t = new CompoundTag();
        t.putInt("Datos", datos);
        t.putIntArray("Niveles", niveles.clone());
        t.putInt("Desbloqueado", desbloqueado);
        t.putInt("Abiertos", abiertos);
        if (dentro) {
            t.putBoolean("Dentro", true);
            t.put("Inventario", inventario.copy());
            t.putInt("Casilla", casilla);
            t.putInt("Comida", comida);
            t.putFloat("Vida", vida);
            t.putFloat("Saturacion", saturacion);
            t.putString("Mundo", mundo.location().toString());
            t.putDouble("X", x);
            t.putDouble("Y", y);
            t.putDouble("Z", z);
            t.putFloat("Yaw", yaw);
            t.putFloat("Pitch", pitch);
            if (sillon != null)
                GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, sillon).result().ifPresent(v -> t.put("Sillon", v));
        }
        return t;
    }

    public void leer(CompoundTag t) {
        datos = t.getInt("Datos");
        int[] n = t.getIntArray("Niveles");
        for (int i = 0; i < niveles.length; i++)
            niveles[i] = i < n.length ? Math.clamp(n[i], 0, Programa.NIVELES - 1) : 0;
        desbloqueado = Math.clamp(t.getInt("Desbloqueado"), 0, Fortaleza.NIVELES - 1);
        abiertos = t.getInt("Abiertos");
        dentro = t.getBoolean("Dentro");
        if (!dentro)
            return;
        inventario = t.getList("Inventario", Tag.TAG_COMPOUND);
        casilla = t.getInt("Casilla");
        comida = t.getInt("Comida");
        vida = t.getFloat("Vida");
        saturacion = t.getFloat("Saturacion");
        ResourceLocation m = ResourceLocation.tryParse(t.getString("Mundo"));
        mundo = m == null ? Level.OVERWORLD : ResourceKey.create(Registries.DIMENSION, m);
        x = t.getDouble("X");
        y = t.getDouble("Y");
        z = t.getDouble("Z");
        yaw = t.getFloat("Yaw");
        pitch = t.getFloat("Pitch");
        sillon = t.contains("Sillon") ? GlobalPos.CODEC.parse(NbtOps.INSTANCE, t.get("Sillon")).result().orElse(null) : null;
    }

    public static final IAttachmentSerializer<CompoundTag, Conexion> GUARDAR = new IAttachmentSerializer<>() {
        @Override
        public Conexion read(IAttachmentHolder holder, CompoundTag tag, HolderLookup.Provider registros) {
            Conexion c = new Conexion();
            c.leer(tag);
            return c;
        }

        @Override
        public CompoundTag write(Conexion c, HolderLookup.Provider registros) {
            return c.escribir();
        }
    };
}
