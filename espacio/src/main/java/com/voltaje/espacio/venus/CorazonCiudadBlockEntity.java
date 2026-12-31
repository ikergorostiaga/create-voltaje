package com.voltaje.espacio.venus;

import java.util.List;

import com.voltaje.espacio.AparatoBlockEntity;
import com.voltaje.espacio.oxigeno.Oxigeno;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * El corazón de una ciudad flotante: mantiene alrededor una burbuja enorme de aire fresco y respirable, también al aire libre. El de las
 * ciudades va solo; el que fabrica uno gasta según lo grande que sea la burbuja.
 */
public class CorazonCiudadBlockEntity extends AparatoBlockEntity {

    public static final int CAPACIDAD = 2_000_000, TOPE = 64, POCO = 12;

    private int radio = 32;
    private boolean propio = false;

    public CorazonCiudadBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, CAPACIDAD, 20_000);
    }

    public int radio() {
        return radio;
    }

    public boolean propio() {
        return propio;
    }

    /** Lo que gasta por tick con ese radio: de 60 a 1.700 FE. */
    public int gasto() {
        return propio ? 0 : 20 + radio * radio * 2 / 5;
    }

    @Override
    public void tick() {
        super.tick();
        // los dos lados: el juego del jugador también tiene que saber si ahí se respira
        if (level != null && marcha)
            Oxigeno.ZONAS.apuntar(level, worldPosition, radio, 1);
    }

    @Override
    protected boolean trabajar(ServerLevel server) {
        if (propio && fe() < capacidad())
            energia.setEnergy(capacidad());
        return propio || gastar(gasto());
    }

    @Override
    public void ajustar(Player p, int campo, int valor) {
        if (campo != 0 || propio)
            return;
        radio = Math.clamp(valor, POCO, TOPE);
        setChanged();
        sendData();
    }

    @Override
    public boolean darle(Player p, InteractionHand mano, ItemStack stack) {
        return false;
    }

    @Override
    public void alRomper() {
        if (level != null)
            Oxigeno.ZONAS.quitar(level, worldPosition);
    }

    @Override
    public String nombre() {
        return "Corazón de la ciudad";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    Burbuja de aire de " + radio + " bloques" + (propio ? "" : ": " + gasto() + " FE/t")).withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Radio", radio);
        tag.putBoolean("Propio", propio);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Radio"))
            radio = Math.clamp(tag.getInt("Radio"), POCO, TOPE);
        propio = tag.getBoolean("Propio");
    }
}
