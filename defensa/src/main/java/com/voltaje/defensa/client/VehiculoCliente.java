package com.voltaje.defensa.client;

import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.mar.BarcoGuerraEntity;
import com.voltaje.defensa.mar.BocinaPayload;
import com.voltaje.defensa.ovni.PlatilloEntity;
import com.voltaje.defensa.vehiculo.GatilloPayload;
import com.voltaje.defensa.vehiculo.HelicopteroEntity;
import com.voltaje.defensa.vehiculo.SubmarinoEntity;
import com.voltaje.defensa.vehiculo.TanqueEntity;
import com.voltaje.defensa.vehiculo.VehiculoBlindado;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.network.PacketDistributor;

/** Dentro de un vehículo: los clics disparan, y en la pantalla sale el blindaje, la batería y la munición. */
@EventBusSubscriber(modid = VoltajeDefensa.MOD_ID, value = Dist.CLIENT)
public class VehiculoCliente {

    /** Hay que soltar el botón con el que se ha subido antes de poder disparar. */
    private static boolean listo = false;
    /** Un clic muy corto puede empezar y acabar entre tick y tick: se apunta aquí para que también cuente. */
    private static boolean clicIzq = false, clicDer = false;
    private static boolean bocina = false;

    private static VehiculoBlindado vehiculo() {
        Player p = Minecraft.getInstance().player;
        return p != null && p.getVehicle() instanceof VehiculoBlindado v ? v : null;
    }

    /** El vehículo, si al jugador le toca manejar sus armas. Los pasajeros del helicóptero usan las suyas. */
    private static VehiculoBlindado mio() {
        VehiculoBlindado v = vehiculo();
        return v != null && v.lleva(Minecraft.getInstance().player) ? v : null;
    }

    @SubscribeEvent
    public static void alHacerClic(InputEvent.InteractionKeyMappingTriggered event) {
        if (mio() != null && (event.isAttack() || event.isUseItem())) {
            clicIzq |= event.isAttack();
            clicDer |= event.isUseItem();
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void subirYBajar(ClientTickEvent.Pre event) {
        VehiculoBlindado v = vehiculo();
        if (v == null)
            return;
        Minecraft mc = Minecraft.getInstance();
        boolean manda = mc.screen == null && v.getControllingPassenger() == mc.player;
        if (manda && v instanceof BarcoGuerraEntity) {
            // el barco no sube ni baja: el salto es la bocina
            boolean salto = mc.options.keyJump.isDown();
            if (salto && !bocina)
                PacketDistributor.sendToServer(new BocinaPayload());
            bocina = salto;
            v.subir = 0;
            return;
        }
        v.subir = !manda ? 0 : (mc.options.keyJump.isDown() ? 1 : 0) - (Teclas.BAJAR.isDown() ? 1 : 0);
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (mio() == null) {
            listo = clicIzq = clicDer = false;
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        boolean izq = mc.screen == null && mc.options.keyAttack.isDown(), der = mc.screen == null && mc.options.keyUse.isDown();
        if (listo) {
            if (izq || clicIzq)
                PacketDistributor.sendToServer(new GatilloPayload(false));
            if (der || clicDer)
                PacketDistributor.sendToServer(new GatilloPayload(true));
        } else if (!izq && !der)
            listo = true;
        clicIzq = clicDer = false;
    }

    /** Dentro no se ve la mano: delante están los mandos. */
    @SubscribeEvent
    public static void mano(RenderHandEvent event) {
        if (mio() != null || vehiculo() instanceof SubmarinoEntity)
            event.setCanceled(true);
    }

    /** Desde fuera, la cámara se aleja lo que ocupa cada vehículo: si no, se queda metida en la cola. */
    @SubscribeEvent
    public static void lejos(CalculateDetachedCameraDistanceEvent event) {
        VehiculoBlindado v = vehiculo();
        if (v != null)
            event.setDistance(Math.max(event.getDistance(), v instanceof BarcoGuerraEntity ? 18 : v instanceof HelicopteroEntity ? 10 : v instanceof PlatilloEntity ? 9 : v instanceof SubmarinoEntity ? 8 : 6.5f));
    }

    /** El artillero del tanque va dentro y no se le ve; al que asoma por la escotilla no se le ven las piernas, ni aunque se gire. */
    @SubscribeEvent
    public static void jugador(RenderPlayerEvent.Pre event) {
        if (!(event.getEntity().getVehicle() instanceof TanqueEntity t))
            return;
        if (t.vaDentro(event.getEntity())) {
            event.setCanceled(true);
            return;
        }
        var m = event.getRenderer().getModel();
        m.leftLeg.visible = m.rightLeg.visible = m.leftPants.visible = m.rightPants.visible = false;
    }

    // ------------------------------------------------------------------ lo que sale en la pantalla

    @EventBusSubscriber(modid = VoltajeDefensa.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static class Capas {

        @SubscribeEvent
        public static void registrar(RegisterGuiLayersEvent event) {
            event.registerAbove(VanillaGuiLayers.HOTBAR, ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "vehiculo"), VehiculoCliente::dibujar);
        }
    }

    private static void dibujar(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        VehiculoBlindado v = vehiculo();
        if (v == null || mc.options.hideGui)
            return;
        String datos = datos(v);
        int alto = datos == null ? 74 : 86, w = 132, x = g.guiWidth() - w - 8, y = g.guiHeight() - alto - 8;
        g.fill(x - 1, y - 1, x + w + 1, y + alto + 1, 0xFF3FD8E8);
        g.fill(x, y, x + w, y + alto, 0xE00C141C);
        g.fill(x, y, x + w, y + 12, 0xFF1A2832);
        // el nombre entero del barco pisaría el puesto que lleva cada uno
        g.drawString(mc.font, v instanceof BarcoGuerraEntity && !v.hasCustomName() ? net.minecraft.network.chat.Component.translatable("gui.voltaje_defensa.barco") : v.getDisplayName(), x + 5, y + 2, 0xFFE8F4FF, false);
        if (v instanceof TanqueEntity t && mc.player != null) {
            String s = t.artillero() != mc.player ? "Conductor" : v.getPassengers().size() > 1 ? "Artillero" : "";
            g.drawString(mc.font, s, x + w - 5 - mc.font.width(s), y + 2, 0xFF9FE8FF, false);
        }
        if (v instanceof BarcoGuerraEntity && mc.player != null) {
            int i = v.getPassengers().indexOf(mc.player);
            String s = i == 0 ? "Capitán" : i == 1 ? "Artillero" : "Pasajero";
            g.drawString(mc.font, s, x + w - 5 - mc.font.width(s), y + 2, 0xFF9FE8FF, false);
        }
        if (datos != null) {
            g.drawString(mc.font, datos, x + 5, y + 15, 0xFF9FE8FF, false);
            y += 12;
        }
        int vida = 100 * v.getVida() / v.vidaMaxima(), bat = (int) (100L * v.getEnergia() / v.capacidad());
        barra(g, x + 5, y + 16, w - 10, "Blindaje", vida, vida > 50 ? 0xFF4FC060 : vida > 25 ? 0xFFE0B030 : 0xFFE04838);
        barra(g, x + 5, y + 34, w - 10, "Batería", bat, bat > 15 ? 0xFF2FB8D0 : 0xFFE04838);
        boolean tanque = v instanceof TanqueEntity;
        if (v instanceof PlatilloEntity p) {
            // no lleva munición: cuántos disparos le quedan a la batería, y si el rayo está encendido
            arma(g, x + 5, y + 53, new ItemStack(DefensaItems.NUCLEO_PLASMA.get()), v.getBalas(), "Izq.");
            g.renderItem(new ItemStack(DefensaItems.PLATILLO.get()), x + 68, y + 53);
            g.drawString(mc.font, "Rayo", x + 87, y + 53, p.conRayo() ? 0xFF6CFF9A : 0xFFFFFFFF, false);
            g.drawString(mc.font, "Der.", x + 87, y + 62, 0xFF7F98A4, false);
            return;
        }
        arma(g, x + 5, y + 53, new ItemStack(DefensaItems.BALAS.get()), v.getBalas(), tanque ? "Der." : "Izq.");
        arma(g, x + 68, y + 53, new ItemStack(v.municionPesada()), v.getPesada(), tanque ? "Izq." : "Der.");
    }

    /** La altura del helicóptero o la profundidad del submarino, y sus ecos del sónar. */
    private static String datos(VehiculoBlindado v) {
        if (v instanceof HelicopteroEntity h) {
            if (h.potencia < 0.85f)
                return h.averiado() ? "Averiado" : "Arrancando: " + Math.round(h.potencia * 100) + "%";
            int suelo = h.level().getHeight(Heightmap.Types.WORLD_SURFACE, h.getBlockX(), h.getBlockZ());
            return "Altura: " + Math.max(0, Math.round(h.getY() - suelo)) + " m";
        }
        if (v instanceof PlatilloEntity p)
            return !p.enElAire() ? "Salto para despegar" : "Altura: " + Math.max(0, Math.round(p.getY() - p.level().getHeight(Heightmap.Types.WORLD_SURFACE, p.getBlockX(), p.getBlockZ()))) + " m";
        if (v instanceof BarcoGuerraEntity b) {
            if (b.averiado())
                return "Averiado";
            if (!b.flota())
                return "Encallado en seco";
            // en nudos: un bloque por segundo es casi dos
            return "Velocidad: " + Math.round(Math.abs(b.estela.rapidez) * 20 * 1.944f) + " nudos";
        }
        if (v instanceof SubmarinoEntity s) {
            if (!s.isInWater())
                return "Fuera del agua";
            int techo = s.level().getHeight(Heightmap.Types.WORLD_SURFACE, s.getBlockX(), s.getBlockZ());
            return "Fondo: " + Math.max(0, Math.round(techo - s.getY() - 2)) + " m   Sónar: " + s.ecos();
        }
        return null;
    }

    private static void barra(GuiGraphics g, int x, int y, int w, String nombre, int tanto, int color) {
        var font = Minecraft.getInstance().font;
        g.drawString(font, nombre, x, y, 0xFFB8C8D0, false);
        String s = tanto + "%";
        g.drawString(font, s, x + w - font.width(s), y, 0xFFFFFFFF, false);
        g.fill(x, y + 10, x + w, y + 14, 0xFF26343E);
        g.fill(x, y + 10, x + w * tanto / 100, y + 14, color);
    }

    private static void arma(GuiGraphics g, int x, int y, ItemStack s, int n, String boton) {
        var font = Minecraft.getInstance().font;
        g.renderItem(s, x, y);
        g.drawString(font, String.valueOf(n), x + 19, y, n == 0 ? 0xFFFF6A5A : 0xFFFFFFFF, false);
        g.drawString(font, boton, x + 19, y + 9, 0xFF7F98A4, false);
    }
}
