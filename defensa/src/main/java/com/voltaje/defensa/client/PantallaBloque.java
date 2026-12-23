package com.voltaje.defensa.client;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.mando.MandoPayload;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;

/** Lo común a las pantallas sin inventario (núcleo, radar y centro de mando): fondo, tamaño y mandar órdenes. */
abstract class PantallaBloque<T extends BlockEntity> extends Screen {

    protected final BlockPos pos;
    protected final int ancho, alto;
    protected int x0, y0;
    private final Class<T> clase;
    private final ResourceLocation textura;

    protected PantallaBloque(T be, Class<T> clase, String nombre, int ancho, int alto) {
        super(Component.translatable(be.getBlockState().getBlock().getDescriptionId()));
        this.pos = be.getBlockPos();
        this.clase = clase;
        this.ancho = ancho;
        this.alto = alto;
        this.textura = ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "textures/gui/" + nombre + ".png");
    }

    /** El bloque, con lo último que ha mandado el servidor; null si ya no está. */
    @Nullable
    protected T be() {
        return minecraft != null && minecraft.level != null && clase.isInstance(minecraft.level.getBlockEntity(pos))
                ? clase.cast(minecraft.level.getBlockEntity(pos)) : null;
    }

    @Override
    protected void init() {
        x0 = (width - ancho) / 2;
        y0 = (height - alto) / 2;
    }

    @Override
    public void tick() {
        super.tick();
        if (be() == null || minecraft.player == null || minecraft.player.distanceToSqr(pos.getCenter()) > 64)
            onClose();
    }

    protected void orden(BlockPos torreta, int accion) {
        PacketDistributor.sendToServer(new MandoPayload(pos, torreta, accion));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        g.blit(textura, x0, y0, 0, 0, ancho, alto);
    }

    /** Un tiempo en ticks, como "3 min 20 s". */
    protected static String tiempo(int ticks) {
        int s = Math.max(0, ticks / 20);
        return s >= 60 ? s / 60 + " min " + s % 60 + " s" : s + " s";
    }

    protected boolean dentro(double mx, double my, int x, int y, int w, int h) {
        return mx >= x0 + x && mx < x0 + x + w && my >= y0 + y && my < y0 + y + h;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
