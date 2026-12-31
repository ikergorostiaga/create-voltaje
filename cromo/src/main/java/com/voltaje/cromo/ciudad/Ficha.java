package com.voltaje.cromo.ciudad;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.red.FichaPayload;

import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;

/** Lo que la ciudad sabe de cada jugador: si lo busca la policía, cómo se lleva con cada banda y en qué anda metido. */
public class Ficha {

    public static final int MAXIMO = 5;
    /** Lo que hace falta para cada rango, y cómo se llama. */
    public static final int[] RANGOS = { 0, 10, 25, 45, 70, 100 };
    public static final String[] NOMBRES = { "Desconocido", "Conocido", "Colega", "De los nuestros", "Mano derecha", "Leyenda" };

    /** De 0 a 5 estrellas, y los ticks que lleva sin que lo vea nadie. */
    public int buscado = 0, calma = 0;
    /** Con los Neones y con los Oxidados. Se puede deber fama. */
    public final int[] fama = new int[2];
    /** El rango más alto que ya le han pagado, con cada banda. */
    public final int[] cobrado = new int[2];
    /** Los encargos que ha acabado en total. */
    public int hechos = 0;
    @Nullable
    public Encargo encargo;
    /** De dónde lo recogió el taxi: es donde lo deja al volver. */
    @Nullable
    public GlobalPos casa;
    /** En qué tanda de ofertas ha cogido qué. */
    public long tanda = -1;
    public int cogidas = 0;
    /** La tanda de ahora: solo la rellena el servidor al mandarla, para que el teléfono enseñe lo mismo que él. */
    public Encargo[] ofertas = new Encargo[0];
    /** En qué barrio está ahora (no se guarda). */
    public int barrio = -1;

    public static Ficha de(Player p) {
        return p.getData(CromoRegistro.FICHA);
    }

    public int rango(int banda) {
        int r = 0;
        while (r + 1 < RANGOS.length && fama[banda] >= RANGOS[r + 1])
            r++;
        return r;
    }

    /** Manda la ficha entera a su dueño. */
    public void avisar(ServerPlayer p) {
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p, new FichaPayload(escribir(true)));
    }

    public CompoundTag escribir(boolean red) {
        CompoundTag t = new CompoundTag();
        t.putInt("Buscado", buscado);
        t.putInt("Calma", calma);
        t.putIntArray("Fama", fama.clone());
        t.putIntArray("Cobrado", cobrado.clone());
        t.putInt("Hechos", hechos);
        t.putLong("Tanda", tanda);
        t.putInt("Cogidas", cogidas);
        if (encargo != null)
            t.put("Encargo", encargo.escribir());
        if (casa != null)
            GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, casa).result().ifPresent(x -> t.put("Casa", x));
        if (red) {
            net.minecraft.nbt.ListTag l = new net.minecraft.nbt.ListTag();
            for (Encargo e : ofertas)
                l.add(e.escribir());
            t.put("Ofertas", l);
            t.putInt("Barrio", barrio);
        }
        return t;
    }

    public static Ficha leer(CompoundTag t) {
        Ficha f = new Ficha();
        f.buscado = Math.clamp(t.getInt("Buscado"), 0, MAXIMO);
        f.calma = t.getInt("Calma");
        int[] a = t.getIntArray("Fama"), b = t.getIntArray("Cobrado");
        for (int i = 0; i < 2; i++) {
            f.fama[i] = i < a.length ? a[i] : 0;
            f.cobrado[i] = i < b.length ? b[i] : 0;
        }
        f.hechos = t.getInt("Hechos");
        f.tanda = t.getLong("Tanda");
        f.cogidas = t.getInt("Cogidas");
        if (t.contains("Encargo"))
            f.encargo = Encargo.leer(t.getCompound("Encargo"));
        if (t.contains("Casa"))
            f.casa = GlobalPos.CODEC.parse(NbtOps.INSTANCE, t.get("Casa")).result().orElse(null);
        net.minecraft.nbt.ListTag l = t.getList("Ofertas", net.minecraft.nbt.Tag.TAG_COMPOUND);
        f.ofertas = new Encargo[l.size()];
        for (int i = 0; i < l.size(); i++)
            f.ofertas[i] = Encargo.leer(l.getCompound(i));
        return f;
    }

    public static final IAttachmentSerializer<CompoundTag, Ficha> GUARDAR = new IAttachmentSerializer<>() {
        @Override
        public Ficha read(IAttachmentHolder de, CompoundTag t, HolderLookup.Provider reg) {
            return leer(t);
        }

        @Override
        public CompoundTag write(Ficha f, HolderLookup.Provider reg) {
            return f.escribir(false);
        }
    };
}
