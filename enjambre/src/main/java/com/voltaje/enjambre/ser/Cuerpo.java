package com.voltaje.enjambre.ser;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.red.Red;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;

/** Lo que es un jugador: humano, o un enjambre de nanites con su masa, sus materias y lo que ha aprendido. */
public class Cuerpo {

    public static final int SIN_ELEGIR = 0, HUMANO = 1, ALIEN = 2;
    /** Los ticks que tarda en formarse. */
    public static final int FORMAR = 70;
    /** La masa con la que se empieza, y con la que se vuelve después de morir. */
    public static final float AL_NACER = 60, AL_VOLVER = 40;
    /** La masa que se va por cada punto de daño. */
    public static final float POR_GOLPE = 3;
    public static final int[] COLORES = { 0x3CE8FF, 0x4CFF8E, 0xB45CFF, 0xFF4C5E, 0xFFA02C, 0xFFE84C, 0xFF6CD8, 0xF2F6FF };
    /** Los tonos del metal de las piezas. */
    public static final int[] TONOS = { 0xFFFFFF, 0xC8B08A, 0x8EA6D8, 0xE8E8F0 };
    /** Lo que dura el golpe de martillo, y el tick en el que pega. */
    public static final int GOLPE = 26, PEGA = 13;

    public int ser = SIN_ELEGIR;
    public float masa = AL_NACER;
    public final int[] materias = new int[Materia.TODAS.length], niveles = new int[Habilidad.TODAS.length];
    /** Las materias que ya conoce, un bit cada una. */
    public int vistas = 0;
    public int color = COLORES[0], tono = 0;
    /** El modo de devorar, el ataque del botón derecho y si tiene puesta la vista. */
    public int modo = 0, ataque = 0;
    public boolean vista = false;
    /** Por dónde va al formarse: los ticks que lleva. */
    public int forma = FORMAR;
    /** Dónde va a caer su cápsula, mientras cae. */
    @Nullable
    public BlockPos llega;
    public int perdido = 0;
    // lo que está haciendo
    public boolean absorbe = false;
    @Nullable
    public BlockPos blanco;
    public int cara = 0, avance = 0, total = 1;
    /** Lleva algo en la mano y se lo está comiendo; o saca energía de una máquina. */
    public boolean comiendo = false, enchufado = false;
    /** El golpe de martillo: los ticks que lleva. */
    public int golpe = 0;
    public final int[] enfria = new int[Ataque.TODOS.length];
    /** Lo que tiene cogido con el tentáculo, o el sitio al que se ha agarrado. */
    public int presa = -1, presaTicks = 0;
    @Nullable
    public Vec3 agarre;
    /** Los pinchos que están por salir, y a cuántos han dado. */
    int pinchados = 0;
    final List<Ataques.Brote> brotes = new ArrayList<>();
    /** Lo que va a decir el enjambre: a los cuántos ticks y qué. */
    public final List<Frase> frases = new ArrayList<>();
    boolean cambiado = false, puesto = false;
    /** Ya se le ha preguntado qué quiere ser. */
    public boolean preguntado = false;
    float contada = -1;
    int avisada = 0;
    /** La masa que guarda el segundo núcleo, y los ticks que le quedan de ser solo un núcleo. */
    public float reserva = 0;
    public int nucleo = 0;
    /** La materia que le cubre (o -1), la de antes, y los ticks que hace que se la puso. */
    public int piel = -1, pielAntes = -1, muda = 999;
    /** Está hecho un charco. */
    public boolean liquido = false;
    /** La criatura de la que tiene la forma (o nada), las que ya sabe copiar y los ticks que hace del cambio. */
    public String criatura = "";
    public final List<String> criaturas = new ArrayList<>();
    public int cambia = 999, enfriaForma = 0;
    /** La criatura a la que está copiando. */
    public int copiado = -1;
    /** La última figura para la que se midió, para saber cuándo hay que volver a medirle. */
    private String medida = "";
    /** Dónde está su nido (y en qué mundo), y el nivel que tiene, mirado de vez en cuando. */
    @Nullable
    public GlobalPos hogar;
    public int nido = 0;
    /** Lo que ha llamado la atención, de 0 a 100: al llegar arriba vienen los cazadores. Y los ticks de tregua que quedan. */
    public float atencion = 0;
    public int tregua = 0;
    /** Le han dado un calambre: los ticks que le quedan sin poder atacar ni absorber. */
    public int calambre = 0;
    /** Dónde está la colmena rival que ha encontrado, y si ya ha vencido a una reina. */
    @Nullable
    public BlockPos colmena;
    public boolean reina = false;
    /** Está hecho un titán. */
    public boolean titan = false;
    // lo del dibujo, que solo cambia en el juego de cada uno
    public float gigante = 0, giganteAntes = 0;
    public float charco = 0, charcoAntes = 0;
    public float brazo = 0, brazoAntes = 0, tira = 0, tiraAntes = 0, pulso = 0, pulsoAntes = 0, ve = AL_NACER, veAntes = AL_NACER;
    public int ataca = 0;
    public final Andar andar = new Andar();

    public record Frase(int cuando, Component que) {
    }

    @Nullable
    public static Cuerpo si(@Nullable Entity e) {
        return e != null && e.hasData(EnjambreRegistro.CUERPO.get()) ? e.getData(EnjambreRegistro.CUERPO.get()) : null;
    }

    public static Cuerpo de(Player p) {
        return p.getData(EnjambreRegistro.CUERPO.get());
    }

    /** El cuerpo de ese jugador si es un enjambre. */
    @Nullable
    public static Cuerpo alien(@Nullable Entity e) {
        Cuerpo c = si(e);
        return c != null && c.ser == ALIEN ? c : null;
    }

    public boolean formado() {
        return forma >= FORMAR;
    }

    public float formado(float pt) {
        return Mth.clamp((forma + (forma < FORMAR ? pt : 0)) / FORMAR, 0, 1);
    }

    // ------------------------------------------------------------------ la masa

    private static final float[] TOPES = { 100, 150, 210, 290, 390, 500 };

    public float max() {
        return TOPES[nivel(Habilidad.DENSIDAD)] + 5 * Integer.bitCount(vistas);
    }

    public void ganar(float n) {
        masa = Mth.clamp(masa + n, 0, max());
    }

    /** Gasta masa si la hay. */
    public boolean gastar(float n) {
        if (masa < n)
            return false;
        masa -= n;
        return true;
    }

    /** Se encoge al perderla y crece al ganarla. Nunca tanto como para no caber por una puerta. */
    public float talla() {
        if (nucleo > 0 || !criatura.isEmpty())
            return 1;
        if (titan)
            return Titan.TALLA;
        return Mth.clamp(0.5f + 0.5f * Math.min(1, masa / 100) + 0.08f * Mth.clamp((masa - 100) / 400, 0, 1), 0.5f, 1.08f);
    }

    private static final float[] RESERVAS = { 0, 60, 120, 200 };

    public float maxReserva() {
        return RESERVAS[nivel(Habilidad.NUCLEO)];
    }

    // ------------------------------------------------------------------ las formas

    @Nullable
    public Materia piel() {
        return piel < 0 || piel >= Materia.TODAS.length ? null : Materia.TODAS[piel];
    }

    public boolean lleva(Materia m) {
        return piel == m.ordinal();
    }

    @Nullable
    public Forma forma(net.minecraft.world.level.Level l) {
        return criatura.isEmpty() || nucleo > 0 || liquido ? null : Forma.de(criatura, l);
    }

    /** Tiene el cuerpo de siempre: ni charco, ni núcleo, ni criatura. */
    public boolean entero() {
        return formado() && nucleo <= 0 && !liquido && criatura.isEmpty() && !titan;
    }

    /** Lo que ocupa ahora, o nada si es lo de siempre. */
    @Nullable
    public EntityDimensions ocupa(Entity e) {
        if (ser != ALIEN)
            return null;
        if (nucleo > 0)
            return EntityDimensions.scalable(0.4f, 0.4f).withEyeHeight(0.3f);
        if (liquido)
            return EntityDimensions.scalable(0.7f, 0.34f).withEyeHeight(0.27f);
        Forma f = forma(e.level());
        return f == null ? null : f.medida;
    }

    /** Si ha cambiado de figura, se le vuelve a medir. */
    public void medir(Player p) {
        String f = ser != ALIEN ? "" : nucleo > 0 ? "nucleo" : liquido ? "charco" : criatura;
        if (f.equals(medida))
            return;
        medida = f;
        p.refreshDimensions();
    }

    // ------------------------------------------------------------------ lo que sabe

    public int nivel(Habilidad h) {
        return niveles[h.ordinal()];
    }

    public boolean sabe(Habilidad h) {
        return nivel(h) > 0;
    }

    public int tiene(Materia m) {
        return materias[m.ordinal()];
    }

    public boolean conoce(Materia m) {
        return (vistas & m.bit()) != 0;
    }

    /** ¿Ya se puede aprender? (aunque no llegue para pagarlo) */
    public boolean abierta(Habilidad h) {
        Habilidad p = h.padre();
        // cómo se hace un titán solo lo sabe una reina
        if (h == Habilidad.TITAN && !reina)
            return false;
        return p == null || nivel(p) >= h.nivelPadre;
    }

    public boolean alcanza(Habilidad h) {
        if (nivel(h) >= h.niveles())
            return false;
        for (Habilidad.Coste c : h.coste(nivel(h)))
            if (tiene(c.materia()) < c.cuanto())
                return false;
        return true;
    }

    /** ¿Hay algo que se pueda aprender ya mismo? */
    public boolean puedeEvolucionar() {
        for (Habilidad h : Habilidad.TODAS)
            if (abierta(h) && alcanza(h))
                return true;
        return false;
    }

    // ------------------------------------------------------------------ mandarlo y guardarlo

    public void avisar() {
        cambiado = true;
    }

    /** El enjambre dice algo dentro de un rato. */
    public void decir(int dentroDe, String que) {
        frases.add(new Frase(dentroDe, Component.literal(que)));
    }

    public static void decir(Player p, String que) {
        Red.decir(p, Component.literal(que));
    }

    public static void decir(Player p, Component que) {
        Red.decir(p, que);
    }

    public CompoundTag guardar(boolean todo) {
        CompoundTag t = new CompoundTag();
        t.putInt("Ser", ser);
        t.putFloat("Masa", masa);
        t.putInt("Vistas", vistas);
        t.putInt("Color", color);
        t.putInt("Tono", tono);
        t.putInt("Modo", modo);
        t.putInt("Ataque", ataque);
        t.putBoolean("Vista", vista);
        t.putInt("Forma", forma);
        CompoundTag m = new CompoundTag(), n = new CompoundTag();
        for (Materia x : Materia.TODAS)
            if (tiene(x) > 0)
                m.putInt(x.id, tiene(x));
        for (Habilidad x : Habilidad.TODAS)
            if (sabe(x))
                n.putInt(x.id, nivel(x));
        t.put("Materias", m);
        t.put("Niveles", n);
        if (llega != null)
            t.putLong("Llega", llega.asLong());
        t.putFloat("Reserva", reserva);
        t.putInt("Nucleo", nucleo);
        t.putInt("Piel", piel);
        t.putBoolean("Liquido", liquido);
        t.putString("Criatura", criatura);
        ListTag k = new ListTag();
        for (String x : criaturas)
            k.add(StringTag.valueOf(x));
        t.put("Criaturas", k);
        if (hogar != null) {
            t.putLong("Hogar", hogar.pos().asLong());
            t.putString("HogarMundo", hogar.dimension().location().toString());
        }
        t.putInt("Nido", nido);
        t.putFloat("Atencion", atencion);
        t.putInt("Tregua", tregua);
        if (colmena != null)
            t.putLong("Colmena", colmena.asLong());
        t.putBoolean("Reina", reina);
        t.putBoolean("Titan", titan);
        if (!todo)
            return t;
        // lo que está haciendo ahora mismo, que no se guarda en el disco
        t.putByte("Si", (byte) ((absorbe ? 1 : 0) | (comiendo ? 2 : 0) | (enchufado ? 4 : 0)));
        if (blanco != null) {
            t.putLong("Blanco", blanco.asLong());
            t.putInt("Cara", cara);
            t.putInt("Avance", avance);
            t.putInt("Total", total);
        }
        t.putIntArray("Enfria", enfria);
        t.putInt("EnfriaForma", enfriaForma);
        t.putInt("Golpe", golpe);
        t.putInt("Calambre", calambre);
        t.putInt("Presa", presa);
        t.putInt("Copiado", copiado);
        if (agarre != null) {
            t.putDouble("X", agarre.x);
            t.putDouble("Y", agarre.y);
            t.putDouble("Z", agarre.z);
        }
        return t;
    }

    public void leer(CompoundTag t) {
        ser = t.getInt("Ser");
        masa = t.getFloat("Masa");
        vistas = t.getInt("Vistas");
        color = t.getInt("Color");
        tono = Math.floorMod(t.getInt("Tono"), TONOS.length);
        modo = t.getInt("Modo");
        ataque = Math.floorMod(t.getInt("Ataque"), Ataque.TODOS.length);
        vista = t.getBoolean("Vista");
        forma = t.getInt("Forma");
        CompoundTag m = t.getCompound("Materias"), n = t.getCompound("Niveles");
        for (Materia x : Materia.TODAS)
            materias[x.ordinal()] = m.getInt(x.id);
        for (Habilidad x : Habilidad.TODAS)
            niveles[x.ordinal()] = Math.clamp(n.getInt(x.id), 0, x.niveles());
        llega = t.contains("Llega") ? BlockPos.of(t.getLong("Llega")) : null;
        reserva = t.getFloat("Reserva");
        nucleo = t.getInt("Nucleo");
        int cual = t.contains("Piel") ? t.getInt("Piel") : -1;
        if (cual != piel) {
            pielAntes = piel;
            piel = cual;
            muda = 0;
        }
        liquido = t.getBoolean("Liquido");
        if (!criatura.equals(t.getString("Criatura"))) {
            criatura = t.getString("Criatura");
            cambia = 0;
        }
        criaturas.clear();
        for (Tag x : t.getList("Criaturas", Tag.TAG_STRING))
            criaturas.add(x.getAsString());
        enfriaForma = t.getInt("EnfriaForma");
        copiado = t.contains("Copiado") ? t.getInt("Copiado") : -1;
        int si = t.getByte("Si");
        absorbe = (si & 1) != 0;
        comiendo = (si & 2) != 0;
        enchufado = (si & 4) != 0;
        blanco = t.contains("Blanco") ? BlockPos.of(t.getLong("Blanco")) : null;
        cara = t.getInt("Cara");
        avance = t.getInt("Avance");
        total = Math.max(1, t.getInt("Total"));
        int[] f = t.getIntArray("Enfria");
        for (int i = 0; i < enfria.length; i++)
            enfria[i] = i < f.length ? f[i] : 0;
        golpe = t.getInt("Golpe");
        calambre = t.getInt("Calambre");
        hogar = t.contains("Hogar") ? GlobalPos.of(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(t.getString("HogarMundo"))), BlockPos.of(t.getLong("Hogar"))) : null;
        nido = t.getInt("Nido");
        atencion = t.getFloat("Atencion");
        tregua = t.getInt("Tregua");
        colmena = t.contains("Colmena") ? BlockPos.of(t.getLong("Colmena")) : null;
        reina = t.getBoolean("Reina");
        titan = t.getBoolean("Titan");
        presa = t.contains("Presa") ? t.getInt("Presa") : -1;
        agarre = t.contains("X") ? new Vec3(t.getDouble("X"), t.getDouble("Y"), t.getDouble("Z")) : null;
    }

    /** Lo que se ve de él, a todos los que le ven. */
    void contar(ServerPlayer p) {
        cambiado = false;
        contada = masa;
        if (p.connection != null)
            Red.contar(p, this);
    }

    public static final IAttachmentSerializer<CompoundTag, Cuerpo> GUARDAR = new IAttachmentSerializer<>() {
        @Override
        public Cuerpo read(IAttachmentHolder dueno, CompoundTag t, HolderLookup.Provider r) {
            Cuerpo c = new Cuerpo();
            c.leer(t);
            return c;
        }

        @Override
        @Nullable
        public CompoundTag write(Cuerpo c, HolderLookup.Provider r) {
            return c.ser == SIN_ELEGIR && c.llega == null ? null : c.guardar(false);
        }
    };
}
