package com.voltaje.espacio.gravedad;

import java.util.List;

import com.voltaje.espacio.AparatoBlockEntity;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.sonido.VoltajeSonidos;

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

/** Generador de gravedad: en una esfera a su alrededor pone la gravedad que se elija, en la Luna o en la Tierra. */
public class GeneradorGravedadBlockEntity extends AparatoBlockEntity {

    /** Lo que se puede elegir. */
    public enum Modo {
        NORMAL("Normal", 1, 0x5FD25D), LUNAR("Lunar", Gravedad.LUNA, 0x66E6EA), CERO("Cero", 0, 0xC792EA), PESADA("Pesada", 2.4, 0xFF7A3C);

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

    public GeneradorGravedadBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 200_000, 2_000);
    }

    public Modo modo() {
        return modo;
    }

    public int radio() {
        return radio;
    }

    /** Cuanto más grande la esfera, más gasta. */
    public int gasto() {
        return 10 + radio * radio / 4;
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
        if (level != null && marcha)
            Gravedad.ZONAS.apuntar(level, worldPosition, radio + 0.5, modo.valor);
    }

    @Override
    public void ajustar(Player p, int campo, int valor) {
        if (campo == 0)
            modo = Modo.values()[Mth.clamp(valor, 0, Modo.values().length - 1)];
        else
            radio = Mth.clamp(valor, MIN, MAX);
        level.playSound(null, worldPosition, EspacioRegistro.SON_GRAVEDAD.get(), SoundSource.BLOCKS, 0.4f, 1.5f);
        setChanged();
        sendData();
    }

    @Override
    public boolean darle(Player p, InteractionHand mano, ItemStack stack) {
        return false;
    }

    @Override
    public void alRomper() {
        Gravedad.ZONAS.quitar(level, worldPosition);
    }

    @Override
    public String nombre() {
        return "Generador de gravedad";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    Gravedad: " + modo.nombre + "   Radio: " + radio).withStyle(ChatFormatting.LIGHT_PURPLE));
        t.add(Component.literal("    Gasta " + gasto() + " FE/t").withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Modo", modo.ordinal());
        tag.putInt("Radio", radio);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Modo"))
            modo = Modo.values()[Mth.clamp(tag.getInt("Modo"), 0, Modo.values().length - 1)];
        if (tag.contains("Radio"))
            radio = Mth.clamp(tag.getInt("Radio"), MIN, MAX);
    }
}
