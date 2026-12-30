package com.voltaje.client;

import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import com.mojang.blaze3d.platform.InputConstants;
import com.voltaje.Voltaje;
import com.voltaje.campana.Campana;
import com.voltaje.campana.CampanaPayload;
import com.voltaje.campana.Capitulo;
import com.voltaje.campana.Mision;
import com.voltaje.campana.Progreso;
import com.voltaje.campana.Tarea;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Lo que sabe el juego de la campaña: los capítulos, el progreso, la tecla, el aviso de misión completada y la misión fijada. */
@EventBusSubscriber(modid = Voltaje.MOD_ID, value = Dist.CLIENT)
public final class CampanaCliente {

    public static final KeyMapping TECLA = new KeyMapping("key.voltaje.campana", InputConstants.KEY_J, "key.categories.voltaje");
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "campana");

    static List<Capitulo> capitulos = List.of();
    static Set<String> existen = Set.of();
    static Progreso progreso = new Progreso();
    /** Abre la receta de un objeto. Lo pone el plugin de JEI, si está. */
    public static Consumer<ItemStack> receta = null;

    private CampanaCliente() {
    }

    public static void capitulos(byte[] datos) {
        capitulos = Campana.desapretar(datos);
        existen = Campana.ids(capitulos);
    }

    public static void estado(CompoundTag t) {
        progreso = Progreso.leer(t);
        Minecraft mc = Minecraft.getInstance();
        for (Tag n : t.getList("Nuevas", Tag.TAG_STRING)) {
            Mision m = mision(n.getAsString());
            if (m != null)
                mc.getToasts().addToast(new Aviso(m));
        }
    }

    static Mision mision(String id) {
        for (Capitulo c : capitulos)
            for (Mision m : c.misiones())
                if (m.id().equals(id))
                    return m;
        return null;
    }

    static boolean abierta(Mision m) {
        return progreso.abierta(m, existen);
    }

    static void pulsar(CampanaPayload.Que que, String mision, int tarea) {
        PacketDistributor.sendToServer(new CampanaPayload.Pulsa(que.ordinal(), mision, tarea));
    }

    public static void abrir() {
        Minecraft.getInstance().setScreen(new CampanaScreen());
    }

    @SubscribeEvent
    public static void alTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        while (TECLA.consumeClick())
            if (mc.player != null && mc.screen == null) {
                mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1));
                abrir();
            }
    }

    @SubscribeEvent
    public static void alSalir(ClientPlayerNetworkEvent.LoggingOut event) {
        capitulos = List.of();
        existen = Set.of();
        progreso = new Progreso();
    }

    /** Corta un texto para que quepa. */
    public static String corta(Font f, String s, int ancho) {
        return f.width(s) <= ancho ? s : f.plainSubstrByWidth(s, ancho - f.width("...")) + "...";
    }

    /** Marco de acero con el fondo oscuro, como las pantallas de las máquinas. */
    public static void marco(GuiGraphics g, int x, int y, int w, int h, int fondo) {
        g.fill(x, y, x + w, y + h, 0xFF14181E);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF8C98A6);
        g.fill(x + 2, y + 2, x + w - 1, y + h - 1, 0xFF3A424C);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0xFF5A6470);
        g.fill(x + 3, y + 3, x + w - 3, y + h - 3, fondo);
    }

    // ------------------------------------------------------------------ la misión fijada, a la izquierda de la pantalla

    public static void dibujar(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (progreso.fijada().isEmpty() || mc.options.hideGui || mc.player == null || mc.getDebugOverlay().showDebugScreen()
                || mc.screen instanceof CampanaScreen)
            return;
        Mision m = mision(progreso.fijada());
        if (m == null || progreso.hecha(m))
            return;
        Font f = mc.font;
        int w = 128, h = 17, faltan = 0;
        for (int i = 0; i < m.tareas().size(); i++)
            if (progreso.lleva(m, i) < m.tareas().get(i).cantidad() && faltan < 4)
                faltan++;
        h += faltan * 11 + 3;
        int x = 4, y = g.guiHeight() / 4;
        g.fill(x, y, x + w, y + h, 0xA00B0F14);
        g.fill(x, y, x + 2, y + h, 0xFFF2A33C);
        g.pose().pushPose();
        g.pose().translate(x + 4, y + 2, 0);
        g.pose().scale(0.75f, 0.75f, 1);
        g.renderItem(m.icono(), 0, 0);
        g.pose().popPose();
        g.drawString(f, corta(f, m.titulo(), w - 24), x + 20, y + 5, 0xFFFFD25A, false);
        int yy = y + 17, puestas = 0;
        for (int i = 0; i < m.tareas().size() && puestas < faltan; i++) {
            Tarea t = m.tareas().get(i);
            int lleva = progreso.lleva(m, i);
            if (lleva >= t.cantidad())
                continue;
            String n = t.cantidad() > 1 ? lleva + "/" + t.cantidad() : "";
            g.drawString(f, corta(f, t.nombre(), w - 12 - f.width(n)), x + 6, yy, 0xFFD5DCE4, false);
            g.drawString(f, n, x + w - 3 - f.width(n), yy, 0xFF4FD8E8, false);
            yy += 11;
            puestas++;
        }
    }

    // ------------------------------------------------------------------ el aviso de misión completada

    private record Aviso(Mision mision) implements Toast {

        @Override
        public Visibility render(GuiGraphics g, ToastComponent c, long t) {
            Font f = c.getMinecraft().font;
            marco(g, 0, 0, width(), height(), 0xFF141A22);
            // un destello que pasa una vez
            int b = (int) (t / 4) - 30;
            if (b > 3 && b < width() - 12)
                g.fill(Mth.clamp(b, 3, width() - 3), 3, Mth.clamp(b + 9, 3, width() - 3), height() - 3, 0x30FFFFFF);
            g.fill(3, 3, 27, height() - 3, 0xFF0B0F14);
            g.fill(27, 3, 28, height() - 3, 0xFFF2A33C);
            g.renderItem(mision.icono(), 7, 8);
            g.drawString(f, "¡Misión completada!", 33, 7, 0xFFFFD25A, false);
            g.drawString(f, corta(f, mision.titulo(), width() - 39), 33, 18, 0xFFFFFFFF, false);
            return t >= 5000 * c.getNotificationDisplayTimeMultiplier() ? Visibility.HIDE : Visibility.SHOW;
        }
    }
}
