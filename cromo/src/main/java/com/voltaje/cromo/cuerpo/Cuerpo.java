package com.voltaje.cromo.cuerpo;

import java.util.EnumMap;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cromo.CromoRegistro;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * El cuerpo de alguien por dentro: qué lleva en cada hueco, lo que le queda de batería y lo que está usando ahora. Va pegado a la entidad (también
 * vale para un monstruo) y no se pierde al morir.
 */
public class Cuerpo {

    /** Un implante ya metido. */
    public static final class Puesto {
        public final Implante implante;
        public final Calidad calidad;
        public boolean encendido = true;
        /** Los ticks que le faltan para poder usarse otra vez. */
        public int recarga = 0;

        public Puesto(Implante implante, Calidad calidad) {
            this.implante = implante;
            this.calidad = calidad;
        }

        public float valor(int n) {
            return implante.valor(n, calidad);
        }
    }

    public static final int PARED_NO = 0, PARED_IZQUIERDA = 1, PARED_DERECHA = 2, PARED_FRENTE = 3;

    private final EnumMap<Hueco, Puesto> puestos = new EnumMap<>(Hueco.class);
    private int energia = 0;
    /** Los ticks que le quedan de invisible. */
    public int camuflaje = 0;
    /** Por qué lado está corriendo por la pared. */
    public int pared = PARED_NO;
    /** Lo que ha cambiado y aún no saben los clientes: todo, o solo la batería. */
    boolean cambiado = false;
    int energiaContada = -1;
    /** Si en el último segundo ha necesitado los pulmones, y dónde estaba. */
    boolean sinAire = false;
    @Nullable
    Vec3 antes;

    /** El cuerpo de esa entidad, si ya lleva algo; null si no. */
    @Nullable
    public static Cuerpo si(@Nullable Entity e) {
        return e != null && e.hasData(CromoRegistro.CUERPO.get()) ? e.getData(CromoRegistro.CUERPO.get()) : null;
    }

    /** El cuerpo de esa entidad; se lo crea vacío si no lo tenía. */
    public static Cuerpo de(LivingEntity e) {
        return e.getData(CromoRegistro.CUERPO.get());
    }

    /** El implante de esa entidad si lo tiene, lo tiene encendido y le queda batería para él. */
    @Nullable
    public static Puesto activo(@Nullable Entity e, Implante i) {
        Cuerpo c = si(e);
        return c == null ? null : c.activo(i);
    }

    // ------------------------------------------------------------------ los implantes

    public Map<Hueco, Puesto> puestos() {
        return puestos;
    }

    public boolean vacio() {
        return puestos.isEmpty();
    }

    @Nullable
    public Puesto en(Hueco h) {
        return puestos.get(h);
    }

    /** El hueco donde lleva ese implante. */
    @Nullable
    public Hueco donde(Implante i) {
        for (var p : puestos.entrySet())
            if (p.getValue().implante == i)
                return p.getKey();
        return null;
    }

    @Nullable
    public Puesto puesto(Implante i) {
        Hueco h = donde(i);
        return h == null ? null : puestos.get(h);
    }

    @Nullable
    public Puesto activo(Implante i) {
        Puesto p = puesto(i);
        return p != null && p.encendido && energia >= i.gasto(p.calidad) ? p : null;
    }

    /** Si ahí se puede meter: es su parte del cuerpo y no lo lleva ya en el otro hueco. */
    public boolean cabe(Hueco h, Implante i) {
        Hueco ya = donde(i);
        return h.tipo == i.tipo && (ya == null || ya == h);
    }

    /** Mete un implante (o deja el hueco vacío con null) y devuelve el que había. */
    @Nullable
    public Puesto poner(Hueco h, @Nullable Puesto nuevo) {
        Puesto antes = nuevo == null ? puestos.remove(h) : puestos.put(h, nuevo);
        energia = Math.min(energia, capacidad());
        if (nuevo == null && antes != null && antes.implante == Implante.CAMUFLAJE)
            camuflaje = 0;
        cambiado = true;
        return antes;
    }

    // ------------------------------------------------------------------ la batería

    public int energia() {
        return energia;
    }

    public int capacidad() {
        if (vacio())
            return 0;
        Puesto col = puesto(Implante.COLUMNA_BATERIA);
        return col == null ? Implante.BATERIA : Math.round(col.valor(0));
    }

    public void ponerEnergia(int fe) {
        energia = Math.clamp(fe, 0, capacidad());
    }

    /** Gasta eso si lo tiene. */
    public boolean gastar(int fe) {
        if (energia < fe)
            return false;
        energia -= fe;
        return true;
    }

    /** Gasta lo que tenga, hasta eso. */
    public void consumir(int fe) {
        energia = Math.max(0, energia - fe);
    }

    public int cargar(int fe, boolean deMentira) {
        int cabe = Math.clamp(fe, 0, capacidad() - energia);
        if (!deMentira)
            energia += cabe;
        return cabe;
    }

    /** Para que los clientes se enteren de un cambio en el próximo tick. */
    public void avisar() {
        cambiado = true;
    }

    /** Lo que ven el poste de carga y los cargadores de otros mods. Solo entra: el cuerpo no es un enchufe. */
    public IEnergyStorage enchufe() {
        return new IEnergyStorage() {
            @Override
            public int receiveEnergy(int fe, boolean deMentira) {
                return cargar(fe, deMentira);
            }

            @Override
            public int extractEnergy(int fe, boolean deMentira) {
                return 0;
            }

            @Override
            public int getEnergyStored() {
                return energia;
            }

            @Override
            public int getMaxEnergyStored() {
                return capacidad();
            }

            @Override
            public boolean canExtract() {
                return false;
            }

            @Override
            public boolean canReceive() {
                return energia < capacidad();
            }
        };
    }

    // ------------------------------------------------------------------ guardarlo y mandarlo

    /** Pasa un tick: los relojes. En los dos lados. */
    void contar() {
        for (Puesto p : puestos.values())
            if (p.recarga > 0)
                p.recarga--;
        if (camuflaje > 0)
            camuflaje--;
    }

    public CompoundTag guardar() {
        CompoundTag t = new CompoundTag(), huecos = new CompoundTag();
        puestos.forEach((h, p) -> {
            CompoundTag x = new CompoundTag();
            x.putString("Implante", p.implante.id);
            x.putInt("Calidad", p.calidad.ordinal());
            x.putBoolean("Encendido", p.encendido);
            if (p.recarga > 0)
                x.putInt("Recarga", p.recarga);
            huecos.put(h.name(), x);
        });
        t.put("Huecos", huecos);
        t.putInt("Energia", energia);
        if (camuflaje > 0)
            t.putInt("Camuflaje", camuflaje);
        if (pared != PARED_NO)
            t.putInt("Pared", pared);
        return t;
    }

    public void leer(CompoundTag t) {
        puestos.clear();
        CompoundTag huecos = t.getCompound("Huecos");
        for (Hueco h : Hueco.values()) {
            if (!huecos.contains(h.name()))
                continue;
            CompoundTag x = huecos.getCompound(h.name());
            Implante i = Implante.de(x.getString("Implante"));
            if (i == null)
                continue;
            Puesto p = new Puesto(i, Calidad.de(x.getInt("Calidad")));
            p.encendido = x.getBoolean("Encendido");
            p.recarga = x.getInt("Recarga");
            puestos.put(h, p);
        }
        energia = t.getInt("Energia");
        camuflaje = t.getInt("Camuflaje");
        pared = t.getInt("Pared");
    }

    public static final IAttachmentSerializer<CompoundTag, Cuerpo> GUARDAR = new IAttachmentSerializer<>() {
        @Override
        public Cuerpo read(IAttachmentHolder dueno, CompoundTag tag, HolderLookup.Provider registros) {
            Cuerpo c = new Cuerpo();
            c.leer(tag);
            c.pared = PARED_NO;
            return c;
        }

        @Override
        @Nullable
        public CompoundTag write(Cuerpo c, HolderLookup.Provider registros) {
            return c.vacio() ? null : c.guardar();
        }
    };
}
