package com.voltaje.enjambre.client;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import org.joml.Quaternionf;

import com.mojang.blaze3d.platform.Lighting;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Forma;
import com.voltaje.enjambre.ser.Formas;
import com.voltaje.enjambre.ser.Habilidad;
import com.voltaje.enjambre.ser.Ordenes;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Las criaturas que ya sabe copiar: a la izquierda todas, a la derecha la elegida, lo que sabe hacer y el botón de convertirse. */
public class CriaturasScreen extends PantallaEnjambre {

    private static final int COLUMNAS = 6, FILAS = 4, PASO = 45;

    private static String elegida = "";
    private int ticks = 0, pagina = 0;

    public CriaturasScreen() {
        super(Component.translatable("criaturas.voltaje_enjambre.titulo"));
    }

    @Override
    protected int ancho() {
        return 408;
    }

    @Override
    protected int alto() {
        return 226;
    }

    @Override
    protected String estado() {
        Cuerpo c = Cuerpo.alien(minecraft.player);
        return c == null ? "" : Component.translatable("criaturas.voltaje_enjambre.sabes", c.criaturas.size()).getString();
    }

    @Override
    protected int colorEstado() {
        Cuerpo c = Cuerpo.alien(minecraft.player);
        return 0xFF000000 | (c == null ? 0xFFFFFF : c.color);
    }

    @Override
    public void tick() {
        ticks++;
        if (Cuerpo.alien(minecraft.player) == null)
            onClose();
    }

    /** La criatura en pequeño, con los pies en (x, y) y dentro de ese hueco. De nanites o tal cual es. */
    static void pintar(GuiGraphics g, Player p, Forma f, int x, int y, float ancho, float alto, float gira, boolean nanites) {
        LivingEntity e = Disfraz.muestra(f, p.level());
        if (e == null)
            return;
        var m = f.tipo.getDimensions();
        float talla = Math.min(ancho / Math.max(0.3f, m.width() * 1.15f), alto / Math.max(0.3f, m.height()));
        Cuerpo c = Cuerpo.de(p);
        e.tickCount = p.tickCount;
        e.yBodyRot = e.yBodyRotO = e.yHeadRot = e.yHeadRotO = 180 + gira;
        e.setYRot(180 + gira);
        e.yRotO = 180 + gira;
        if (e instanceof net.minecraft.world.entity.ambient.Bat b) {
            b.setResting(false);
            b.flyAnimationState.startIfStopped(0);
        }
        g.pose().pushPose();
        g.pose().translate(x, y, 60);
        g.pose().scale(talla, talla, -talla);
        g.pose().mulPose(new Quaternionf().rotateZ(Mth.PI).rotateX(-0.12f));
        Lighting.setupForEntityInInventory();
        var d = Minecraft.getInstance().getEntityRenderDispatcher();
        d.setRenderShadow(false);
        if (nanites)
            Disfraz.cuerpo(e, g.pose(), g.bufferSource(), LightTexture.FULL_BRIGHT, 1, c.color, c.piel());
        else
            d.render(e, 0, 0, 0, 0, 1, g.pose(), g.bufferSource(), LightTexture.FULL_BRIGHT);
        g.flush();
        d.setRenderShadow(true);
        g.pose().popPose();
        Lighting.setupFor3DItems();
    }

    @Nullable
    private Forma forma(String id) {
        return Forma.de(id, minecraft.level);
    }

    @Override
    protected void dibujar(GuiGraphics g, int x, int y) {
        Cuerpo c = Cuerpo.alien(minecraft.player);
        if (c == null)
            return;
        int luz = 0xFF000000 | c.color;
        if (pestana(g, x + 176, y + 2, Component.translatable("criaturas.voltaje_enjambre.evolucion").getString(), luz)) {
            pulsar();
            minecraft.setScreen(new EvolucionScreen());
            return;
        }
        if (elegida.isEmpty() || !c.criaturas.contains(elegida))
            elegida = !c.criatura.isEmpty() ? c.criatura : c.criaturas.isEmpty() ? "" : c.criaturas.get(0);
        if (c.criaturas.isEmpty()) {
            int yy = y + 86;
            for (FormattedCharSequence s : font.split(Component.translatable("criaturas.voltaje_enjambre.ninguna"), 300)) {
                g.drawCenteredString(font, s, x + ancho() / 2, yy, 0xFFB8C4CE);
                yy += 11;
            }
            return;
        }
        int por = COLUMNAS * FILAS, paginas = (c.criaturas.size() + por - 1) / por;
        pagina = Math.clamp(pagina, 0, paginas - 1);
        for (int i = 0; i < por; i++) {
            int n = pagina * por + i, px = x + 6 + i % COLUMNAS * PASO, py = y + 22 + i / COLUMNAS * PASO;
            if (n >= c.criaturas.size()) {
                g.fill(px, py, px + 42, py + 42, 0xFF161D25);
                continue;
            }
            String id = c.criaturas.get(n);
            Forma f = forma(id);
            boolean sobre = mx >= px && mx < px + 42 && my >= py && my < py + 42, es = id.equals(c.criatura), esta = id.equals(elegida);
            g.fill(px, py, px + 42, py + 42, es ? luz : esta ? 0xFFFFFFFF : sobre ? ACERO : 0xFF2A343E);
            g.fillGradient(px + 1, py + 1, px + 41, py + 41, 0xFF1C2834, 0xFF0C1218);
            if (f != null)
                pintar(g, minecraft.player, f, px + 21, py + 38, 30, 32, sobre ? ticks * 5 : 25, false);
            if (sobre) {
                setTooltipForNextRenderPass(f == null ? Component.literal(id) : f.nombre());
                if (tocado()) {
                    elegida = id;
                    pulsar();
                }
            }
        }
        if (paginas > 1) {
            if (boton(g, x + 98, y + 206, 40, "<", false, luz))
                pagina--;
            if (boton(g, x + 142, y + 206, 40, ">", false, luz))
                pagina++;
        }
        g.fill(x + 278, y + 20, x + 279, y + alto() - 4, 0xFF2A343E);
        Forma f = forma(elegida);
        if (f != null)
            ficha(g, c, f, x + 284, y + 21, luz);
    }

    private void ficha(GuiGraphics g, Cuerpo c, Forma f, int x, int y, int luz) {
        int w = 118;
        boolean es = f.id.equals(c.criatura), grande = Formas.grande(f) && c.nivel(Habilidad.COPIA) < 2, puede = !grande && (c.masa >= Formas.COSTE + 6 || minecraft.player.hasInfiniteMaterials());
        g.fill(x, y, x + w, y + 74, OSCURO);
        g.fillGradient(x + 1, y + 1, x + w - 1, y + 73, 0xFF16222C, 0xFF0A1016);
        for (int i = 0; i < 16; i++) {
            float t = ticks * (0.1f + 0.3f * Celulas.azar(i, 1)) + 200 * Celulas.azar(i, 2);
            Trazo.hexagono(g, x + 4 + 110 * Celulas.azar(i, 3), y + 71 - t % 68, 0.8f + 1.2f * Celulas.azar(i, 4), 0x60000000 | c.color);
        }
        pintar(g, minecraft.player, f, x + w / 2, y + 68, 70, 58, ticks * 1.5f, true);
        g.drawCenteredString(font, f.nombre(), x + w / 2, y + 78, 0xFFFFFFFF);
        int yy = y + 91;
        List<FormattedCharSequence> l = new ArrayList<>();
        for (int i = 0; i < Forma.DONES.length; i++)
            if (f.sabe(1 << i))
                l.addAll(font.split(Component.translatable("don.voltaje_enjambre." + Forma.DONES[i]), w - 8));
        if (f.prisa >= 0.3f)
            l.addAll(font.split(Component.translatable("don.voltaje_enjambre.corre"), w - 8));
        if (f.salto >= 0.2f)
            l.addAll(font.split(Component.translatable("don.voltaje_enjambre.salta"), w - 8));
        if (f.pega >= 5)
            l.addAll(font.split(Component.translatable("don.voltaje_enjambre.fuerte"), w - 8));
        for (int i = 0; i < Math.min(4, l.size()); i++) {
            Trazo.hexagono(g, x + 3, yy + 4, 2, luz);
            g.drawString(font, l.get(i), x + 8, yy, 0xFFB8C4CE, false);
            yy += 10;
        }
        yy = y + 133;
        g.drawString(font, f.boton.texto(), x, yy, 0xFFFFE08A, false);
        yy += 10;
        for (FormattedCharSequence s : font.split(Component.translatable("boton.voltaje_enjambre." + f.boton.name().toLowerCase(java.util.Locale.ROOT) + ".que"), w)) {
            if (yy > y + 172)
                break;
            g.drawString(font, s, x, yy, 0xFFB8C4CE, false);
            yy += 9;
        }
        Component t = Component.translatable(es ? "criaturas.voltaje_enjambre.volver" : grande ? "criaturas.voltaje_enjambre.grande" : "criaturas.voltaje_enjambre.ser");
        if (boton(g, x, y + 183, w, t.getString(), es || puede, es ? 0xFFFFE08A : luz) && (es || puede)) {
            pulsar();
            EnjambreCliente.orden(Ordenes.CRIATURA, es ? -1 : c.criaturas.indexOf(f.id));
            onClose();
        }
    }

    @Override
    public boolean keyPressed(int tecla, int scan, int mods) {
        if (EnjambreCliente.EVOLUCION.matches(tecla, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(tecla, scan, mods);
    }
}
