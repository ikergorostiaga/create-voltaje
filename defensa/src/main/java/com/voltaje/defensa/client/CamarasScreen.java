package com.voltaje.defensa.client;

import java.util.List;

import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.camara.CamaraBlockEntity;
import com.voltaje.defensa.camara.MonitorBlockEntity;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/**
 * La pantalla del monitor: se ve el mundo desde la cámara elegida. Arrastrando se gira, con la rueda se acerca y con las
 * flechas (o A y D) se pasa a otra. Solo cambia lo que ve este jugador: su personaje sigue donde estaba.
 */
public class CamarasScreen extends Screen {

    private static final int ANCHO_LISTA = 118, ALTO_FILA = 13;

    private final BlockPos monitor;
    private List<CamaraBlockEntity> lista = List.of();
    @Nullable
    private BlockPos elegida;
    /** Un ojo que solo existe en este juego: está donde la lente. */
    @Nullable
    private Display.ItemDisplay ojo;
    private CameraType vistaAntes = CameraType.FIRST_PERSON;
    private float zoom = 1, yaw, pitch;
    private int cambio = 0;
    private boolean nocturna = false;
    @Nullable
    private MobEffectInstance efectoAntes;
    private Button bNoche;

    private CamarasScreen(MonitorBlockEntity m) {
        super(Component.translatable(m.getBlockState().getBlock().getDescriptionId()));
        monitor = m.getBlockPos();
    }

    public static void abrir(MonitorBlockEntity m) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null)
            return;
        if (!m.encendido()) {
            mc.player.displayClientMessage(Component.literal("El monitor no tiene energía"), true);
            return;
        }
        if (CamaraBlockEntity.cerca(mc.level, m.getBlockPos(), MonitorBlockEntity.RADIO).isEmpty()) {
            mc.player.displayClientMessage(Component.literal("No hay ninguna cámara a menos de " + MonitorBlockEntity.RADIO + " bloques"), true);
            return;
        }
        mc.setScreen(new CamarasScreen(m));
    }

    @Override
    protected void init() {
        repasar();
        if (ojo == null && minecraft.level != null) {
            vistaAntes = minecraft.options.getCameraType();
            minecraft.options.setCameraType(CameraType.FIRST_PERSON);
            ojo = new Display.ItemDisplay(EntityType.ITEM_DISPLAY, minecraft.level);
            nocturna = minecraft.level.getSkyDarken() >= 4;
            if (elegida == null && !lista.isEmpty())
                // si alguna ve a un enemigo, empieza por esa
                elegir(lista.stream().filter(CamaraBlockEntity::enAlarma).findFirst().orElse(lista.get(0)));
            ponerNoche(nocturna);
        }
        bNoche = addRenderableWidget(Button.builder(Component.empty(), b -> ponerNoche(!nocturna)).bounds(width - 122, height - 28, 112, 18).build());
        addRenderableWidget(Button.builder(Component.literal("<"), b -> pasar(-1)).bounds(width / 2 - 62, height - 28, 20, 18).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> pasar(1)).bounds(width / 2 + 42, height - 28, 20, 18).build());
    }

    private void repasar() {
        if (minecraft != null && minecraft.level != null)
            lista = CamaraBlockEntity.cerca(minecraft.level, monitor, MonitorBlockEntity.RADIO);
    }

    @Nullable
    private CamaraBlockEntity camara() {
        return elegida != null && minecraft != null && minecraft.level != null && minecraft.level.getBlockEntity(elegida) instanceof CamaraBlockEntity c ? c : null;
    }

    private void elegir(CamaraBlockEntity c) {
        elegida = c.getBlockPos();
        yaw = c.getYaw(1);
        pitch = c.getPitch(1);
        zoom = 1;
        cambio = 8;
        colocar(1);
        if (minecraft != null && ojo != null)
            minecraft.setCameraEntity(ojo);
    }

    private void pasar(int n) {
        repasar();
        if (lista.isEmpty())
            return;
        int i = 0;
        for (int k = 0; k < lista.size(); k++)
            if (lista.get(k).getBlockPos().equals(elegida))
                i = k;
        elegir(lista.get(Math.floorMod(i + n, lista.size())));
    }

    /** Pone el ojo en la lente, mirando a donde mira la cabeza. */
    private void colocar(float pt) {
        CamaraBlockEntity c = camara();
        if (c == null || ojo == null)
            return;
        float y = c.getYaw(pt), p = c.getPitch(pt);
        Vec3 v = c.eje().add(Vec3.directionFromRotation(p, y).scale(0.42));
        ojo.setPos(v.x, v.y, v.z);
        ojo.xo = ojo.xOld = v.x;
        ojo.yo = ojo.yOld = v.y;
        ojo.zo = ojo.zOld = v.z;
        ojo.setYRot(y);
        ojo.setXRot(p);
        ojo.yRotO = y;
        ojo.xRotO = p;
    }

    /** Lo mismo que hace una poción de visión nocturna, pero solo en esta pantalla. */
    private void ponerNoche(boolean si) {
        nocturna = si;
        if (minecraft == null || minecraft.player == null)
            return;
        if (si) {
            if (minecraft.player.hasEffect(MobEffects.NIGHT_VISION) && efectoAntes == null)
                efectoAntes = minecraft.player.getEffect(MobEffects.NIGHT_VISION);
            minecraft.player.forceAddEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1_000_000, 0, true, false, false), null);
        } else {
            minecraft.player.removeEffectNoUpdate(MobEffects.NIGHT_VISION);
            if (efectoAntes != null)
                minecraft.player.forceAddEffect(efectoAntes, null);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (cambio > 0)
            cambio--;
        if (minecraft == null || minecraft.level == null || minecraft.player == null)
            return;
        if (minecraft.level.getGameTime() % 10 == 0)
            repasar();
        if (!(minecraft.level.getBlockEntity(monitor) instanceof MonitorBlockEntity m) || !m.encendido() || minecraft.player.isDeadOrDying()
                || minecraft.player.hurtTime > 0 || minecraft.player.distanceToSqr(monitor.getCenter()) > 64) {
            onClose();
            return;
        }
        if (camara() == null) {
            if (lista.isEmpty())
                onClose();
            else
                elegir(lista.get(0));
        }
    }

    /** Al cerrar (o al morir, o al salir del mundo) se vuelve a ver desde el jugador. */
    @Override
    public void removed() {
        super.removed();
        if (minecraft == null)
            return;
        minecraft.options.setCameraType(vistaAntes);
        if (minecraft.player != null) {
            if (nocturna)
                ponerNoche(false);
            minecraft.setCameraEntity(minecraft.player);
        }
        ojo = null;
    }

    // ------------------------------------------------------------------ ratón y teclas

    @Override
    public boolean mouseDragged(double mx, double my, int boton, double dx, double dy) {
        if (super.mouseDragged(mx, my, boton, dx, dy))
            return true;
        CamaraBlockEntity c = camara();
        if (c == null)
            return false;
        float k = 0.35f / zoom;
        yaw = Mth.clamp(yaw - (float) dx * k, c.baseYaw() - c.maxGiro(), c.baseYaw() + c.maxGiro());
        pitch = Mth.clamp(pitch - (float) dy * k, -40, 80);
        c.aMano(yaw, pitch);
        return true;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int boton) {
        if (super.mouseClicked(mx, my, boton))
            return true;
        int i = (int) Math.floor((my - 30) / ALTO_FILA);
        if (mx >= 10 && mx < 10 + ANCHO_LISTA && i >= 0 && i < Math.min(lista.size(), filas())) {
            elegir(lista.get(i));
            return true;
        }
        CamaraBlockEntity c = camara();
        if (c != null) {
            yaw = c.getYaw(1);
            pitch = c.getPitch(1);
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        zoom = Mth.clamp(zoom * (sy > 0 ? 1.2f : 1 / 1.2f), 1, 6);
        return true;
    }

    @Override
    public boolean keyPressed(int tecla, int scan, int mods) {
        switch (tecla) {
            case GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_D -> pasar(1);
            case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_A -> pasar(-1);
            case GLFW.GLFW_KEY_N -> ponerNoche(!nocturna);
            default -> {
                if (minecraft != null && minecraft.options.keyInventory.matches(tecla, scan)) {
                    onClose();
                    return true;
                }
                return super.keyPressed(tecla, scan, mods);
            }
        }
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ------------------------------------------------------------------ dibujo

    private int filas() {
        return Math.max(1, (height - 80) / ALTO_FILA);
    }

    /** Nada de fondo borroso: detrás está la imagen de la cámara. */
    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        if (nocturna)
            g.fill(0, 0, width, height, 0x2830FF60);
        // líneas de televisor, y una franja que baja
        for (int y = 0; y < height; y += 3)
            g.fill(0, y, width, y + 1, 0x1C000000);
        int f = (int) (System.currentTimeMillis() / 18 % (height + 60)) - 30;
        g.fillGradient(0, f, width, f + 30, 0x00FFFFFF, 0x10FFFFFF);
        // los bordes, más oscuros
        g.fillGradient(0, 0, width, 34, 0xA0000000, 0x00000000);
        g.fillGradient(0, height - 40, width, height, 0x00000000, 0xA0000000);
        if (cambio > 0) {
            // al cambiar de cámara, nieve
            java.util.Random r = new java.util.Random();
            g.fill(0, 0, width, height, (int) (0xE0 * cambio / 8f) << 24 | 0x101418);
            for (int i = 0; i < 140 * cambio / 8 + 20; i++) {
                int x = r.nextInt(width), y = r.nextInt(height), c = 0x50 + r.nextInt(0xA0);
                g.fill(x, y, x + 6 + r.nextInt(40), y + 1, 0x90000000 | c << 16 | c << 8 | c);
            }
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        bNoche.setMessage(Component.literal(nocturna ? "Visión nocturna: SÍ" : "Visión nocturna: NO"));
        super.render(g, mx, my, pt);
        CamaraBlockEntity c = camara();
        boolean parpadea = System.currentTimeMillis() / 500 % 2 == 0;
        // las esquinas del visor
        int m = 6, l = 14, col = 0xC0E8F4FF;
        for (int i = 0; i < 4; i++) {
            int x = i % 2 == 0 ? m : width - m, y = i < 2 ? m : height - m, sx = i % 2 == 0 ? 1 : -1, sy = i < 2 ? 1 : -1;
            g.fill(Math.min(x, x + l * sx), Math.min(y, y + sy), Math.max(x, x + l * sx), Math.max(y, y + sy), col);
            g.fill(Math.min(x, x + sx), Math.min(y, y + l * sy), Math.max(x, x + sx), Math.max(y, y + l * sy), col);
        }
        int cx = width / 2, cy = height / 2;
        g.fill(cx - 9, cy, cx - 3, cy + 1, 0x90FFFFFF);
        g.fill(cx + 4, cy, cx + 10, cy + 1, 0x90FFFFFF);
        g.fill(cx, cy - 9, cx + 1, cy - 3, 0x90FFFFFF);
        g.fill(cx, cy + 4, cx + 1, cy + 10, 0x90FFFFFF);

        // la lista
        g.drawString(font, "Cámaras", 12, 17, 0xFF9FE8FF);
        for (int i = 0; i < Math.min(lista.size(), filas()); i++) {
            CamaraBlockEntity x = lista.get(i);
            int y = 30 + i * ALTO_FILA;
            boolean esta = x.getBlockPos().equals(elegida), encima = mx >= 10 && mx < 10 + ANCHO_LISTA && my >= y && my < y + ALTO_FILA - 1;
            g.fill(10, y, 10 + ANCHO_LISTA, y + ALTO_FILA - 1, esta ? 0xD0206878 : encima ? 0xB0304048 : 0x90101820);
            if (esta)
                g.fill(10, y, 12, y + ALTO_FILA - 1, 0xFF3FD8E8);
            g.drawString(font, font.plainSubstrByWidth(x.getNombre(), ANCHO_LISTA - 22), 16, y + 2, 0xFFE8F4FF, false);
            if (x.enAlarma())
                g.fill(ANCHO_LISTA - 1, y + 3, ANCHO_LISTA + 5, y + 9, parpadea ? 0xFFFF4030 : 0xFF702018);
        }
        if (c == null || minecraft == null || minecraft.level == null)
            return;
        // arriba a la derecha, REC y la hora del mundo
        long h = (minecraft.level.getDayTime() + 6000) % 24000;
        String hora = String.format("%02d:%02d", h / 1000, h % 1000 * 60 / 1000);
        int xr = width - 14 - font.width(hora);
        g.drawString(font, hora, xr, 14, 0xFFE8F4FF);
        g.drawString(font, "REC", xr - 28, 14, 0xFFFF5040);
        if (parpadea)
            g.fill(xr - 38, 14, xr - 32, 20, 0xFFFF3020);
        String n = c.getNombre();
        g.drawCenteredString(font, n, cx, 14, 0xFFFFFFFF);
        int cual = 1;
        for (int i = 0; i < lista.size(); i++)
            if (lista.get(i).getBlockPos().equals(elegida))
                cual = i + 1;
        g.drawCenteredString(font, cual + " de " + Math.max(1, lista.size()), cx, height - 23, 0xFFE8F4FF);
        g.drawCenteredString(font, zoom > 1.05f ? String.format("Zoom x%.1f", zoom) : "Arrastra para girar, rueda para acercar", cx, height - 40, 0xFFB8C8D8);
        if (c.enAlarma() && parpadea) {
            String s = "¡ENEMIGO A LA VISTA!";
            g.fill(cx - font.width(s) / 2 - 6, 28, cx + font.width(s) / 2 + 6, 41, 0xC0A01808);
            g.drawCenteredString(font, s, cx, 31, 0xFFFFFFFF);
        }
    }

    // ------------------------------------------------------------------ lo que cambia al dibujar el mundo

    @EventBusSubscriber(modid = VoltajeDefensa.MOD_ID, value = Dist.CLIENT)
    public static class Mundo {

        @SubscribeEvent
        public static void mano(RenderHandEvent event) {
            if (Minecraft.getInstance().screen instanceof CamarasScreen)
                event.setCanceled(true);
        }

        @SubscribeEvent
        public static void fov(ViewportEvent.ComputeFov event) {
            if (Minecraft.getInstance().screen instanceof CamarasScreen s && event.usedConfiguredFov())
                event.setFOV(70 / s.zoom);
        }

        @SubscribeEvent
        public static void cuadro(net.neoforged.neoforge.client.event.RenderFrameEvent.Pre event) {
            if (Minecraft.getInstance().screen instanceof CamarasScreen s)
                s.colocar(event.getPartialTick().getGameTimeDeltaPartialTick(true));
        }
    }
}
