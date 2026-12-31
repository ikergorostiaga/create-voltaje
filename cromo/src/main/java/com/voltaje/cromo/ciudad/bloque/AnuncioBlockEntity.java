package com.voltaje.cromo.ciudad.bloque;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Qué anuncio enseña, y de qué tamaño, en bloques. */
public class AnuncioBlockEntity extends BlockEntity {

    /** De pie (0 a 5), tumbados (6 a 11), hologramas (12 a 15), los rótulos de los locales (16 a 25), y taxi, mercado y aparcamiento. */
    public static final String[] NOMBRES = { "Volta-Cola", "Cromo & Cía", "Taxi Aéreo 24 h", "Perfume Ion", "Neón: la película", "Nanobots Yogur", "Banco Kilovatio", "Fideos Don Ohmio", "Argos Seguridad", "Moto Neón", "Hotel Cápsula",
            "Dínamo Sport", "La carpa", "La bailarina", "El corazón", "La Tierra", "Fideos", "Armería", "Electrónica", "Club Neón", "Clínica", "Tienda 24 h", "Concesionario", "Bar Óxido", "Empeños", "Recreativos", "Taxi", "Mercado", "Aparcamiento" };
    /** El ancho entre el alto de cada dibujo. */
    private static final float[] FORMAS = { 0.6667f, 2, 0.7f, 4 };

    private int cual = 0, ancho = 4, alto = 6;

    public AnuncioBlockEntity(BlockEntityType<?> tipo, BlockPos pos, BlockState st) {
        super(tipo, pos, st);
    }

    public int cual() {
        return cual;
    }

    public int ancho() {
        return ancho;
    }

    public int alto() {
        return alto;
    }

    public String nombre() {
        return NOMBRES[cual];
    }

    public boolean holograma() {
        return getBlockState().getValue(AnuncioBlock.SUELO);
    }

    private static float forma(int n) {
        return FORMAS[n < 6 ? 0 : n < 12 ? 1 : n < 16 ? 2 : 3];
    }

    void siguiente() {
        cual = (cual + 1) % NOMBRES.length;
        ajustar(ancho);
    }

    void crecer() {
        ajustar(ancho >= 16 ? 2 : ancho + 2);
    }

    private void ajustar(int a) {
        ancho = a;
        alto = Mth.clamp(Math.round(a / forma(cual)), 1, 24);
        setChanged();
        if (level != null)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(CompoundTag t, HolderLookup.Provider reg) {
        super.saveAdditional(t, reg);
        t.putInt("Cual", cual);
        t.putInt("Ancho", ancho);
        t.putInt("Alto", alto);
    }

    @Override
    protected void loadAdditional(CompoundTag t, HolderLookup.Provider reg) {
        super.loadAdditional(t, reg);
        cual = Mth.clamp(t.getInt("Cual"), 0, NOMBRES.length - 1);
        ancho = t.contains("Ancho") ? Mth.clamp(t.getInt("Ancho"), 1, 24) : 4;
        alto = t.contains("Alto") ? Mth.clamp(t.getInt("Alto"), 1, 32) : 6;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider reg) {
        return saveWithoutMetadata(reg);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
