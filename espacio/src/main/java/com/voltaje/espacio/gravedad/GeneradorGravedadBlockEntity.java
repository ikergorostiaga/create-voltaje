package com.voltaje.espacio.gravedad;

import java.util.Arrays;
import java.util.List;

import com.voltaje.espacio.AparatoDeSala;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.Zonas;
import com.voltaje.espacio.mundo.Astro;
import com.voltaje.espacio.oxigeno.Sala;
import com.voltaje.sonido.VoltajeSonidos;

import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Generador de gravedad: pone la gravedad que se elija, en la Luna o en la Tierra. En una habitación cerrada llena todo el hueco
 * (y las de al lado que no tengan el suyo); al aire libre, o si se prefiere, hace una esfera.
 */
public class GeneradorGravedadBlockEntity extends AparatoDeSala {

    /** Lo que se puede elegir. */
    public enum Modo {
        NORMAL("Normal", 1, 0x5FD25D), LUNAR("Lunar", Astro.LUNA.gravedad, 0x66E6EA), CERO("Cero", 0, 0xC792EA), PESADA("Pesada", 2.4, 0xFF7A3C);

        public final String nombre;
        public final double valor;
        public final int color;

        Modo(String nombre, double valor, int color) {
            this.nombre = nombre;
            this.valor = valor;
            this.color = color;
        }
    }

    public static final int MIN = 4, MAX = 24;
    private Modo modo = Modo.NORMAL;
    private int radio = 10;
    /** Si llena la habitación cuando está cerrada, o siempre hace la esfera. */
    private boolean porHabitacion = true;
    /** Solo en el juego de cada jugador: unos cuantos bloques al azar de los suyos, para dibujar las motas. */
    private long[] muestra = {};

    public GeneradorGravedadBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 200_000, 2_000, Sala.Clase.GRAVEDAD);
    }

    public Modo modo() {
        return modo;
    }

    public int radio() {
        return radio;
    }

    public boolean porHabitacion() {
        return porHabitacion;
    }

    /** Cuanto más grande la habitación o la esfera, más gasta. */
    public int gasto() {
        return enSala() ? 10 + celdas().size() / 20 : 10 + radio * radio / 4;
    }

    @Override
    public boolean enSala() {
        return porHabitacion && cerrada();
    }

    @Override
    protected Zonas zonas() {
        return Gravedad.ZONAS;
    }

    @Override
    protected double valor() {
        return modo.valor;
    }

    @Override
    public boolean puede() {
        return porHabitacion && !parada() && fe() > 0;
    }

    /** Uno solo basta para toda la base. */
    @Override
    public int cupo() {
        return Sala.MAX;
    }

    @Override
    protected void alCambiarSala() {
        if (level != null && !level.isClientSide)
            return;
        LongSet c = celdas();
        int n = Math.min(160, c.size());
        muestra = new long[n];
        // una de cada tantas, empezando siempre por el mismo sitio: así no saltan cada vez que cambia algo
        int cada = Math.max(1, c.size() / Math.max(1, n)), i = 0, k = 0;
        for (LongIterator it = c.iterator(); it.hasNext() && k < n; i++) {
            long v = it.nextLong();
            if (i % cada == 0)
                muestra[k++] = v;
        }
        if (k < n)
            muestra = Arrays.copyOf(muestra, k);
    }

    public long[] muestra() {
        return muestra;
    }

    @Override
    protected boolean trabajar(ServerLevel server) {
        if (!gastar(gasto()))
            return false;
        VoltajeSonidos.cada(server, worldPosition, EspacioRegistro.SON_GRAVEDAD, 80, 0.35f, modo == Modo.PESADA ? 0.75f : modo == Modo.CERO ? 1.3f : 1);
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        // también en el juego de cada jugador: allí hace falta para los objetos que caen
        if (level != null && marcha && !enSala())
            Gravedad.ZONAS.apuntar(level, worldPosition, radio + 0.5, modo.valor);
    }

    @Override
    public void ajustar(Player p, int campo, int valor) {
        if (campo == 0)
            modo = Modo.values()[Mth.clamp(valor, 0, Modo.values().length - 1)];
        else if (campo == 1)
            radio = Mth.clamp(valor, MIN, MAX);
        else {
            porHabitacion = valor != 0;
            Sala.olvidar(level);
        }
        level.playSound(null, worldPosition, EspacioRegistro.SON_GRAVEDAD.get(), SoundSource.BLOCKS, 0.4f, 1.5f);
        setChanged();
        sendData();
    }

    @Override
    public boolean darle(Player p, InteractionHand mano, ItemStack stack) {
        return false;
    }

    @Override
    public String nombre() {
        return "Generador de gravedad";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    Gravedad: " + modo.nombre + (enSala() ? "   Habitación de " + volumen() + " bloques" : "   Radio: " + radio)).withStyle(ChatFormatting.LIGHT_PURPLE));
        t.add(Component.literal("    Gasta " + gasto() + " FE/t").withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Modo", modo.ordinal());
        tag.putInt("Radio", radio);
        tag.putBoolean("Esfera", !porHabitacion);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Modo"))
            modo = Modo.values()[Mth.clamp(tag.getInt("Modo"), 0, Modo.values().length - 1)];
        if (tag.contains("Radio"))
            radio = Mth.clamp(tag.getInt("Radio"), MIN, MAX);
        porHabitacion = !tag.getBoolean("Esfera");
    }
}
