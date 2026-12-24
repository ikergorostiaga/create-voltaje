package com.voltaje.client;

import java.util.List;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.NativeImage;
import com.voltaje.client.juegos.Juego;
import com.voltaje.client.juegos.Juegos;
import com.voltaje.client.juegos.Lienzo;
import com.voltaje.client.juegos.Mandos;
import com.voltaje.recreativa.PartidaPayload;
import com.voltaje.recreativa.RecreativaBlockEntity;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

/** Jugar a la máquina recreativa: el menú con los juegos y sus récords, y la partida. Lo que se ve lo ven también los de fuera. */
public class RecreativaScreen extends Screen {

    private static final int W = Lienzo.ANCHO, H = Lienzo.ALTO, LADO = 92;
    /** Milisegundos de cada paso del juego. */
    private static final long PASO = 25;
    private static final int CIAN = 0xFF4FD8E8, NARANJA = 0xFFF2A33C, GRIS = 0xFF9AA4AE;

    private final BlockPos pos;
    private final Lienzo lienzo = new Lienzo();
    private final Mandos mandos = new Mandos();
    private DynamicTexture textura;
    private ResourceLocation tex;
    /** El juego puesto; si es null, está en el menú. En el menú se ve jugar sola a la muestra. */
    private Juego juego, muestra;
    private int elegido = 0;
    private boolean pausa = false, apuntado = false, nuevoRecord = false;
    private long ultimo = Util.getMillis(), foto = 0;
    private int mejorAntes = 0;

    public RecreativaScreen(BlockPos pos) {
        super(Component.literal("Máquina recreativa"));
        this.pos = pos;
    }

    /** Lo que llega del servidor: abrir la pantalla, o lo que está viendo otro jugador. */
    public static void recibir(PartidaPayload msg) {
        Minecraft mc = Minecraft.getInstance();
        if (msg.que() == PartidaPayload.ABRIR)
            mc.setScreen(new RecreativaScreen(msg.pos()));
        else if (msg.que() == PartidaPayload.FOTO && mc.level != null && mc.level.getBlockEntity(msg.pos()) instanceof RecreativaBlockEntity r) {
            r.foto = msg.foto();
            r.edadFoto = 0;
        }
    }

    private RecreativaBlockEntity maquina() {
        return minecraft.level != null && minecraft.level.getBlockEntity(pos) instanceof RecreativaBlockEntity r ? r : null;
    }

    @Override
    protected void init() {
        if (textura == null) {
            textura = new DynamicTexture(W, H, false);
            tex = minecraft.getTextureManager().register("voltaje_recreativa_pantalla", textura);
            elegir(elegido);
        }
    }

    private void elegir(int cual) {
        elegido = Math.floorMod(cual, Juegos.values().length);
        muestra = Juegos.values()[elegido].nuevo();
        muestra.muestra = true;
    }

    private void empezar() {
        juego = Juegos.values()[elegido].nuevo();
        juego.altavoz = this::pitar;
        apuntado = nuevoRecord = pausa = false;
        mandos.soltarTodo();
        RecreativaBlockEntity r = maquina();
        List<RecreativaBlockEntity.Marca> l = r == null ? List.of() : r.records(elegido);
        mejorAntes = l.isEmpty() ? 0 : l.get(0).puntos();
        pitar(1, 1);
        pitar(1.5f, 1);
    }

    private void pitar(float tono, float volumen) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BIT.value(), tono, volumen * 0.45f));
    }

    @Override
    public void tick() {
        RecreativaBlockEntity r = maquina();
        if (r == null || !r.encendida() || minecraft.player == null || !minecraft.player.isAlive()
                || minecraft.player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5) > 64)
            onClose();
    }

    private void avanzar() {
        long ahora = Util.getMillis();
        // si el juego se ha quedado parado un rato, no recupera todo de golpe
        if (ahora - ultimo > 250)
            ultimo = ahora - PASO;
        for (; ahora - ultimo >= PASO; ultimo += PASO) {
            if (juego == null) {
                muestra.sola(mandos);
                muestra.avanzar(mandos);
                mandos.gastar();
                if (muestra.fin && muestra.acabado > 60 || muestra.reloj > 2400)
                    elegir(elegido);
            } else if (!pausa) {
                juego.avanzar(mandos);
                mandos.gastar();
                if (juego.fin && !apuntado) {
                    apuntado = true;
                    nuevoRecord = juego.puntos > mejorAntes;
                    PacketDistributor.sendToServer(new PartidaPayload(pos, PartidaPayload.FIN, elegido, juego.puntos, PartidaPayload.NADA));
                    if (nuevoRecord && mejorAntes > 0)
                        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1, 0.5f));
                }
            }
        }
        (juego == null ? muestra : juego).pintar(lienzo);
        rotulos();
        subir(textura, lienzo);
        if (ahora - foto >= 200) {
            foto = ahora;
            byte[] f = lienzo.apretar();
            PacketDistributor.sendToServer(new PartidaPayload(pos, PartidaPayload.FOTO, elegido, 0, f));
            // y en el mueble, detrás de la pantalla
            RecreativaBlockEntity r = maquina();
            if (r != null) {
                r.foto = f;
                r.edadFoto = 0;
            }
        }
    }

    private void rotulos() {
        boolean parpadea = Util.getMillis() / 400 % 2 == 0;
        if (juego == null) {
            lienzo.rotulo(Juegos.values()[elegido].nombre, 26, Lienzo.AMARILLO);
            if (parpadea)
                lienzo.rotulo("ESPACIO: JUGAR", 40, Lienzo.BLANCO);
        } else if (juego.fin && juego.acabado > 20) {
            lienzo.caja(12, 24, 72, 34, Lienzo.NEGRO);
            lienzo.marco(12, 24, 72, 34, nuevoRecord ? Lienzo.AMARILLO : Lienzo.GRIS);
            lienzo.rotulo(nuevoRecord ? "NUEVO RECORD!" : "SE ACABO", 28, nuevoRecord && parpadea ? Lienzo.BLANCO : nuevoRecord ? Lienzo.AMARILLO : Lienzo.ROJO);
            lienzo.rotulo(juego.puntos + " PUNTOS", 37, Lienzo.CIAN);
            if (parpadea)
                lienzo.rotulo("ESPACIO: OTRA", 48, Lienzo.BLANCO);
        } else if (pausa) {
            lienzo.caja(28, 34, 40, 13, Lienzo.NEGRO);
            lienzo.marco(28, 34, 40, 13, Lienzo.CIAN);
            lienzo.rotulo("PAUSA", 38, Lienzo.BLANCO);
        }
    }

    /** Pasa lo pintado a una textura. */
    static void subir(DynamicTexture t, Lienzo l) {
        NativeImage im = t.getPixels();
        if (im == null)
            return;
        for (int i = 0; i < l.p.length; i++) {
            int c = Lienzo.COLORES[l.p[i]];
            // NativeImage guarda los colores al revés: alfa, azul, verde, rojo
            im.setPixelRGBA(i % W, i / W, 0xFF000000 | (c & 255) << 16 | c & 0xFF00 | c >> 16);
        }
        t.upload();
    }

    // ------------------------------------------------------------------ dibujar

    private int escala() {
        return Mth.clamp(Math.min((height - 62) / H, (width - LADO - 40) / W), 1, 6);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        renderTransparentBackground(g);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        avanzar();
        super.render(g, mx, my, pt);
        int k = escala(), w = W * k, h = H * k, total = w + LADO + 30, x = (width - total) / 2, y = (height - h - 46) / 2 + 16;
        // el mueble: acero por fuera, negro por dentro y dos tiras de luz
        g.fill(x - 3, y - 19, x + total + 3, y + h + 33, 0xFF14181E);
        g.fill(x - 2, y - 18, x + total + 2, y + h + 32, 0xFF8C98A6);
        g.fill(x, y - 16, x + total + 2, y + h + 32, 0xFF3A424C);
        g.fill(x, y - 16, x + total, y + h + 30, 0xFF1A2029);
        g.fill(x + 3, y - 14, x + total - 3, y - 2, 0xFF2A1040);
        g.fill(x + 3, y - 3, x + total - 3, y - 2, 0xFFFF7AC0);
        String titulo = "VOLTAJE ARCADE";
        int tx = x + total / 2 - font.width(titulo) / 2;
        g.drawString(font, titulo, tx + 1, y - 11, 0xFF7A1E9A, false);
        g.drawString(font, titulo, tx, y - 12, Util.getMillis() / 700 % 6 == 0 ? 0xFFFFFFFF : 0xFFFFD25A, false);

        // la pantalla, con el cristal algo abombado: rayas finas y las esquinas más oscuras
        int px = x + 10, py = y + 5;
        g.fill(px - 5, py - 5, px + w + 5, py + h + 5, 0xFF07090D);
        g.fill(px - 2, py - 2, px + w + 2, py + h + 2, 0xFF242C38);
        g.blit(tex, px, py, w, h, 0, 0, W, H, W, H);
        if (k > 1)
            for (int j = 0; j < H; j++)
                g.fill(px, py + j * k + k - 1, px + w, py + j * k + k, 0x26000000);
        g.fillGradient(px, py, px + w, py + h / 5, 0x18FFFFFF, 0x00FFFFFF);
        for (int i = 0; i < 2 * k; i++) {
            int a = 2 * k - i;
            for (int[] e : new int[][] { { px, py + i }, { px, py + h - 1 - i } }) {
                g.fill(e[0], e[1], e[0] + a, e[1] + 1, 0xFF07090D);
                g.fill(e[0] + w - a, e[1], e[0] + w, e[1] + 1, 0xFF07090D);
            }
        }
        lista(g, px + w + 13, py - 4, h + 8);
        panel(g, x, y + h + 14, total);
    }

    /** A la derecha: los juegos (en el menú) y los récords del elegido. */
    private void lista(GuiGraphics g, int x, int y, int h) {
        g.fill(x, y, x + LADO - 6, y + h, 0xFF0B0F14);
        g.fill(x, y, x + LADO - 6, y + 1, CIAN);
        int f = y + 5;
        for (Juegos j : Juegos.values()) {
            boolean este = j.ordinal() == elegido;
            if (este)
                g.fill(x + 2, f - 2, x + LADO - 8, f + 9, juego == null ? 0xFF1D4A56 : 0xFF1A2029);
            g.drawString(font, j.nombre, x + 9, f, este ? 0xFFFFFFFF : juego == null ? GRIS : 0xFF55606B, false);
            if (este)
                g.fill(x + 4, f + 1, x + 6, f + 6, NARANJA);
            f += 11;
        }
        f += 4;
        g.fill(x + 4, f - 3, x + LADO - 10, f - 2, 0xFF2A333E);
        g.drawString(font, "Récords", x + 6, f, CIAN, false);
        f += 12;
        RecreativaBlockEntity r = maquina();
        List<RecreativaBlockEntity.Marca> l = r == null ? List.of() : r.records(elegido);
        if (l.isEmpty())
            pequeno(g, "Nadie ha jugado todavía", x + 6, f, GRIS);
        for (int i = 0; i < l.size() && f < y + h - 6; i++, f += 8) {
            int c = i == 0 ? 0xFFFFD25A : i == 1 ? 0xFFD5DCE4 : i == 2 ? 0xFFE0965A : GRIS;
            pequeno(g, (i + 1) + ". " + l.get(i).nombre(), x + 6, f, c);
            String p = Integer.toString(l.get(i).puntos());
            pequeno(g, p, x + LADO - 11 - font.width(p) * 2 / 3, f, c);
        }
    }

    /** Abajo: la palanca y los botones, que se mueven al tocarlos, y las teclas. */
    private void panel(GuiGraphics g, int x, int y, int total) {
        g.fill(x + 3, y, x + total - 3, y + 14, 0xFF252D38);
        g.fill(x + 3, y, x + total - 3, y + 1, 0xFF4A5563);
        boolean en = juego != null && !pausa;
        int px = x + 16 + (en ? (mandos.der ? 2 : 0) - (mandos.izq ? 2 : 0) : 0), py = y + 5 + (en ? (mandos.abajo ? 1 : 0) - (mandos.arriba ? 1 : 0) : 0);
        g.fill(x + 11, y + 8, x + 22, y + 12, 0xFF0B0F14);
        g.fill(x + 16, py, x + 17, y + 10, 0xFF9AA4AE);
        g.fill(px - 2, py - 3, px + 4, py + 2, 0xFFE8352E);
        g.fill(px - 1, py - 2, px + 1, py - 1, 0xFFFFB0A8);
        boton(g, x + 30, y + 4, 0xFFFFD25A, en && mandos.a);
        boton(g, x + 41, y + 4, 0xFF46E0F0, en && mandos.b);
        Juegos j = Juegos.values()[elegido];
        pequeno(g, juego == null ? j.deQueVa : j.teclas, x + 56, y + 2, 0xFFFFFFFF);
        pequeno(g, juego == null ? "Flechas: elegir · Espacio: jugar · Esc: dejarlo" : "P: pausa · Esc: volver al menú", x + 56, y + 8, GRIS);
    }

    private static void boton(GuiGraphics g, int x, int y, int color, boolean dentro) {
        g.fill(x - 1, y + 1, x + 8, y + 8, 0xFF0B0F14);
        int d = dentro ? 1 : 0;
        g.fill(x, y + d, x + 7, y + 6 + d, color);
        g.fill(x + 1, y + 1 + d, x + 4, y + 2 + d, 0xA0FFFFFF);
    }

    private void pequeno(GuiGraphics g, String s, int x, int y, int color) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(2 / 3f, 2 / 3f, 1);
        g.drawString(font, s, 0, 0, color, false);
        g.pose().popPose();
    }

    // ------------------------------------------------------------------ teclas

    private boolean tecla(int k, boolean si) {
        var o = minecraft.options;
        if (k == GLFW.GLFW_KEY_LEFT || k == o.keyLeft.getKey().getValue())
            mandos.izq(si);
        else if (k == GLFW.GLFW_KEY_RIGHT || k == o.keyRight.getKey().getValue())
            mandos.der(si);
        else if (k == GLFW.GLFW_KEY_UP || k == o.keyUp.getKey().getValue())
            mandos.arriba(si);
        else if (k == GLFW.GLFW_KEY_DOWN || k == o.keyDown.getKey().getValue())
            mandos.abajo(si);
        else if (k == GLFW.GLFW_KEY_SPACE)
            mandos.a(si);
        else if (k == GLFW.GLFW_KEY_ENTER || k == GLFW.GLFW_KEY_KP_ENTER)
            mandos.b(si);
        else
            return false;
        return true;
    }

    @Override
    public boolean keyPressed(int k, int scan, int mods) {
        if (k == GLFW.GLFW_KEY_ESCAPE && juego != null) {
            juego = null;
            mandos.soltarTodo();
            elegir(elegido);
            pitar(0.7f, 1);
            return true;
        }
        boolean jugar = k == GLFW.GLFW_KEY_SPACE || k == GLFW.GLFW_KEY_ENTER || k == GLFW.GLFW_KEY_KP_ENTER;
        if (juego == null) {
            var o = minecraft.options;
            if (jugar)
                empezar();
            else if (k == GLFW.GLFW_KEY_UP || k == GLFW.GLFW_KEY_LEFT || k == o.keyUp.getKey().getValue()) {
                elegir(elegido - 1);
                pitar(1.2f, 0.7f);
            } else if (k == GLFW.GLFW_KEY_DOWN || k == GLFW.GLFW_KEY_RIGHT || k == o.keyDown.getKey().getValue()) {
                elegir(elegido + 1);
                pitar(1.2f, 0.7f);
            } else
                return super.keyPressed(k, scan, mods);
            return true;
        }
        if (juego.fin) {
            if (jugar && juego.acabado > 30)
                empezar();
            return jugar || super.keyPressed(k, scan, mods);
        }
        if (k == GLFW.GLFW_KEY_P) {
            pausa = !pausa;
            mandos.soltarTodo();
            return true;
        }
        return tecla(k, true) || super.keyPressed(k, scan, mods);
    }

    @Override
    public boolean keyReleased(int k, int scan, int mods) {
        return juego != null && tecla(k, false) || super.keyReleased(k, scan, mods);
    }

    /** Con el ratón también se puede elegir juego. */
    @Override
    public boolean mouseClicked(double mx, double my, int boton) {
        if (juego != null)
            return super.mouseClicked(mx, my, boton);
        int k = escala(), w = W * k, h = H * k, total = w + LADO + 30, x = (width - total) / 2, y = (height - h - 46) / 2 + 16;
        int f = Mth.floor((my - (y + 5 - 4 + 3)) / 11);
        if (mx >= x + 10 + w + 13 && mx < x + total - 3 && f >= 0 && f < Juegos.values().length) {
            if (f == elegido)
                empezar();
            else {
                elegir(f);
                pitar(1.2f, 0.7f);
            }
            return true;
        }
        if (mx >= x + 10 && mx < x + 10 + w && my >= y + 5 && my < y + 5 + h) {
            empezar();
            return true;
        }
        return super.mouseClicked(mx, my, boton);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void removed() {
        super.removed();
        PacketDistributor.sendToServer(new PartidaPayload(pos, PartidaPayload.SALIR, 0, 0, PartidaPayload.NADA));
        if (tex != null) {
            minecraft.getTextureManager().release(tex);
            tex = null;
            textura = null;
        }
    }
}
