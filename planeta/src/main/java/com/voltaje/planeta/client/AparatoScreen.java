package com.voltaje.planeta.client;

import com.voltaje.planeta.AparatoBlockEntity;
import com.voltaje.planeta.desastre.Desastres;
import com.voltaje.planeta.desastre.Tipo;
import com.voltaje.planeta.estacion.EstacionBlockEntity;
import com.voltaje.planeta.estacion.GeneradorDesastresBlockEntity;
import com.voltaje.planeta.estacion.SismografoBlockEntity;
import com.voltaje.planeta.red.Aviso;
import com.voltaje.planeta.red.Red;
import com.voltaje.planeta.refugio.EstabilizadorBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

/** La pantalla de las máquinas de Planeta: el radar de la estación, el papel del sismógrafo, la zona del estabilizador y los mandos del generador. */
public class AparatoScreen extends PantallaPlaneta {

    private static final int ROJO_FUERTE = 0xFFFF4A3A;

    private final BlockPos pos;
    private int ticks = 0;

    private AparatoScreen(BlockPos pos, Component titulo) {
        super(titulo);
        this.pos = pos;
    }

    public static void abrir(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getBlockEntity(pos) instanceof AparatoBlockEntity a)
            mc.setScreen(new AparatoScreen(pos, Component.literal(a.nombre())));
    }

    private AparatoBlockEntity aparato() {
        return minecraft.level != null && minecraft.level.getBlockEntity(pos) instanceof AparatoBlockEntity a ? a : null;
    }

    @Override
    public void tick() {
        ticks++;
        if (aparato() == null || minecraft.player.distanceToSqr(pos.getCenter()) > 80)
            onClose();
    }

    @Override
    protected int alto() {
        return switch (aparato()) {
            case EstacionBlockEntity e -> 212;
            case SismografoBlockEntity s -> 128;
            case EstabilizadorBlockEntity e -> 126;
            case GeneradorDesastresBlockEntity e -> 190;
            case null, default -> 120;
        };
    }

    @Override
    protected String estado() {
        AparatoBlockEntity a = aparato();
        if (a instanceof EstacionBlockEntity e && e.enMarcha())
            return e.alerta() ? "¡ALERTA!" : "Vigilando";
        if (a instanceof GeneradorDesastresBlockEntity g)
            return g.enMarcha() ? "Listo" : "Cargando";
        return a == null ? "" : a.enMarcha() ? "En marcha" : "Sin energía";
    }

    @Override
    protected int colorEstado() {
        AparatoBlockEntity a = aparato();
        return a instanceof EstacionBlockEntity e && e.enMarcha() && e.alerta() ? ROJO_FUERTE : a != null && a.enMarcha() ? VERDE : NARANJA;
    }

    @Override
    protected void dibujar(GuiGraphics g, int x, int y) {
        AparatoBlockEntity a = aparato();
        if (a == null)
            return;
        barra(g, x + 8, y + 22, W - 16, "Energía", num(a.fe()) + " FE", a.fe() / (float) a.capacidad(), 0xFFE8503A);
        switch (a) {
            case EstacionBlockEntity e -> estacion(g, x, y, e);
            case SismografoBlockEntity s -> sismografo(g, x, y, s);
            case EstabilizadorBlockEntity e -> estabilizador(g, x, y, e);
            case GeneradorDesastresBlockEntity d -> generador(g, x, y, d);
            default -> {
            }
        }
    }

    // ------------------------------------------------------------------ la estación

    private void estacion(GuiGraphics g, int x, int y, EstacionBlockEntity e) {
        radar(g, x + 8 + 46, y + 44 + 46, 46, e);
        int tx = x + 108, ty = y + 44;
        var avisos = e.enMarcha() ? DesastresCliente.avisos() : java.util.List.<Aviso>of();
        if (avisos.isEmpty()) {
            g.drawString(font, "Todo tranquilo", tx, ty, VERDE, false);
            ty += 14;
        }
        for (Aviso a : avisos.stream().limit(3).toList()) {
            int falta = DesastresCliente.falta(a);
            g.drawString(font, a.tipo().nombre + (a.tipo() == Tipo.TSUNAMI ? "" : " " + a.tipo().fuerza(a.fuerza()).replace("magnitud ", "M")), tx, ty, 0xFF000000 | a.tipo().color, false);
            g.drawString(font, falta > 0 ? "En " + DesastresCliente.reloj(falta) : "¡Ahora!", tx, ty + 10, falta > 0 ? 0xFFFFFFFF : ROJO_FUERTE, false);
            ty += 23;
        }
        g.drawString(font, e.sismografo() ? "Con sismógrafo" : "Sin sismógrafo:", tx, y + 118, e.sismografo() ? VERDE : NARANJA, false);
        g.drawString(font, e.sismografo() ? "ve los terremotos" : "avisa 15 s antes", tx, y + 128, 0xFF6C7884, false);
        if (boton(g, x + 8, y + 146, W - 16, "Desastres naturales: " + (e.naturales() ? "sí" : "no"), e.naturales(), e.naturales() ? AMBAR : GRIS))
            mandar(0, e.naturales() ? 0 : 1);
        String[] ritmos = { "Pocos", "Normal", "Muchos" };
        int w = (W - 16 - 8) / 3;
        for (int i = 0; i < 3; i++)
            if (boton(g, x + 8 + i * (w + 4), y + 166, w, ritmos[i], e.ritmo() == i && e.naturales(), AMBAR))
                mandar(1, i);
        if (boton(g, x + 8, y + 188, 118, "Sirenas: " + (e.sirenas() ? "sí" : "no"), e.sirenas(), AMBAR))
            mandar(2, e.sirenas() ? 0 : 1);
        if (boton(g, x + 130, y + 188, W - 138, "Probar", false, AMBAR))
            mandar(3, 0);
    }

    /** El radar: la raya que gira, los círculos, y cada desastre con el camino que lleva. */
    private void radar(GuiGraphics g, int cx, int cy, int r, EstacionBlockEntity e) {
        for (int i = -r; i <= r; i++) {
            int a = (int) Math.sqrt(r * r - i * i);
            g.fill(cx - a, cy + i, cx + a, cy + i + 1, 0xFF06140C);
        }
        for (int k = 1; k <= 3; k++)
            for (int i = 0; i < 40 * k; i++) {
                double a = i * Math.PI * 2 / (40 * k);
                int px = cx + (int) Math.round(Math.cos(a) * r * k / 3.0), py = cy + (int) Math.round(Math.sin(a) * r * k / 3.0);
                g.fill(px, py, px + 1, py + 1, k == 3 ? 0xFF3FA060 : 0xFF1C5030);
            }
        g.fill(cx - r, cy, cx + r, cy + 1, 0xFF123A22);
        g.fill(cx, cy - r, cx + 1, cy + r, 0xFF123A22);
        g.drawString(font, "N", cx - 2, cy - r + 2, 0xFF3FA060, false);
        if (!e.enMarcha())
            return;
        float gira = (ticks + minecraft.getTimer().getGameTimeDeltaPartialTick(false)) * 0.07f;
        for (int k = 0; k < 14; k++) {
            double a = gira - k * 0.05;
            int v = 200 - k * 14;
            for (int i = 2; i < r; i += 1)
                g.fill(cx + (int) (Math.cos(a) * i), cy + (int) (Math.sin(a) * i), cx + (int) (Math.cos(a) * i) + 1, cy + (int) (Math.sin(a) * i) + 1, v / 2 << 24 | 0x50FF80);
        }
        double escala = r / (double) (Desastres.CUBRE + 30);
        for (Aviso a : DesastresCliente.avisos()) {
            double dx = (a.x() - pos.getX()) * escala, dz = (a.z() - pos.getZ()) * escala, d = Math.sqrt(dx * dx + dz * dz);
            if (d > r - 3) {
                dx *= (r - 3) / d;
                dz *= (r - 3) / d;
            }
            int px = cx + (int) dx, py = cy + (int) dz, c = a.tipo().color;
            if (a.tipo() != Tipo.TERREMOTO)
                for (int i = 4; i < 26; i += 3) {
                    int qx = px + (int) (Mth.cos(a.rumbo()) * i), qy = py + (int) (Mth.sin(a.rumbo()) * i);
                    if (Mth.square(qx - cx) + Mth.square(qy - cy) < r * r)
                        g.fill(qx, qy, qx + 1, qy + 1, 0xFF000000 | c);
                }
            int z = 1 + ticks / 5 % 3;
            g.fill(px - z - 1, py - z - 1, px + z + 2, py + z + 2, 0x60000000 | c);
            g.fill(px - 1, py - 1, px + 2, py + 2, 0xFFFFFFFF);
        }
    }

    // ------------------------------------------------------------------ el sismógrafo

    private void sismografo(GuiGraphics g, int x, int y, SismografoBlockEntity s) {
        int ax = x + 8, ay = y + 44, w = W - 16, h = 56, medio = ay + h / 2;
        g.fill(ax, ay, ax + w, ay + h, 0xFFF0E8D2);
        for (int i = 0; i < w; i += 12)
            g.fill(ax + i, ay, ax + i + 1, ay + h, 0xFFD8CCAA);
        for (int i = 4; i < h; i += 12)
            g.fill(ax, ay + i, ax + w, ay + i + 1, 0xFFD8CCAA);
        int antes = medio;
        for (int i = 0; i < w; i++) {
            float k = i / (float) (w - 1) * (s.trazo.length - 1);
            int n = (int) k;
            float v = Mth.lerp(k - n, s.trazo[n], s.trazo[Math.min(n + 1, s.trazo.length - 1)]);
            int q = medio + Math.round(v * (h / 2f - 3));
            g.fill(ax + i, Math.min(antes, q), ax + i + 1, Math.max(antes, q) + 1, 0xFFB01C14);
            antes = q;
        }
        float t = s.temblor();
        g.drawString(font, !s.enMarcha() ? "Sin energía" : t < 2 ? "El suelo está quieto" : t < 25 ? "Se nota un temblor lejano" : t < 60 ? "¡Tiembla el suelo!" : "¡Tiembla muchísimo!", x + 8, y + 106,
                t < 2 ? GRIS : t < 25 ? AMBAR : ROJO_FUERTE, false);
        String c = "Comparador: " + s.nivelVisto();
        g.drawString(font, c, x + W - 8 - font.width(c), y + 106, GRIS, false);
        g.drawString(font, "Gasta " + SismografoBlockEntity.GASTO + " FE/t", x + 8, y + 116, 0xFF6C7884, false);
    }

    // ------------------------------------------------------------------ el estabilizador

    private void estabilizador(GuiGraphics g, int x, int y, EstabilizadorBlockEntity e) {
        g.drawString(font, "Radio de la zona", x + 8, y + 44, GRIS, false);
        if (boton(g, x + 8, y + 55, 16, "-", false, AMBAR))
            mandar(0, e.radio() - (hasShiftDown() ? 8 : 1));
        g.fill(x + 26, y + 55, x + W - 26, y + 71, OSCURO);
        int lleno = (W - 56) * (e.radio() - EstabilizadorBlockEntity.MINIMO) / (EstabilizadorBlockEntity.MAXIMO - EstabilizadorBlockEntity.MINIMO);
        g.fill(x + 27, y + 56, x + 29 + lleno, y + 70, 0xFF2C6E88);
        String s = e.radio() + " bloques";
        g.drawString(font, s, x + W / 2 - font.width(s) / 2, y + 59, 0xFFFFFFFF, false);
        if (tocado() && mx >= x + 27 && mx < x + W - 27 && my >= y + 55 && my < y + 71)
            mandar(0, EstabilizadorBlockEntity.MINIMO + (mx - x - 27) * (EstabilizadorBlockEntity.MAXIMO - EstabilizadorBlockEntity.MINIMO) / (W - 56));
        if (boton(g, x + W - 24, y + 55, 16, "+", false, AMBAR))
            mandar(0, e.radio() + (hasShiftDown() ? 8 : 1));
        if (boton(g, x + 8, y + 76, W - 16, "Zona: " + (e.visible() ? "se ve" : "no se ve"), e.visible(), AMBAR))
            mandar(1, e.visible() ? 0 : 1);
        g.drawString(font, "Gasta " + num(EstabilizadorBlockEntity.gasto(e.radio(), false)) + " FE/t", x + 8, y + 100, GRIS, false);
        g.drawString(font, "Con un desastre encima, " + num(EstabilizadorBlockEntity.gasto(e.radio(), true)) + " FE/t", x + 8, y + 111, e.aguanta() ? ROJO_FUERTE : GRIS, false);
    }

    // ------------------------------------------------------------------ el generador

    private void generador(GuiGraphics g, int x, int y, GeneradorDesastresBlockEntity d) {
        int w = (W - 16 - 8) / 3;
        for (Tipo t : Tipo.values()) {
            int bx = x + 8 + t.ordinal() * (w + 4);
            boolean puesto = d.tipo() == t, sobre = mx >= bx && mx < bx + w && my >= y + 44 && my < y + 78;
            g.fill(bx, y + 44, bx + w, y + 78, puesto ? 0xFF000000 | t.color : sobre ? ACERO : SOMBRA);
            g.fill(bx + 1, y + 45, bx + w - 1, y + 77, puesto ? 0xFF2A3A48 : 0xFF222C38);
            g.blit(DesastresCliente.icono(t), bx + w / 2 - 8, y + 47, 0, 0, 16, 16, 16, 16);
            g.drawString(font, t.nombre, bx + (w - font.width(t.nombre)) / 2, y + 66, puesto ? 0xFF000000 | t.color : 0xFFFFFFFF, false);
            if (sobre && tocado())
                mandar(0, t.ordinal());
        }
        g.drawString(font, "Fuerza: " + d.tipo().fuerza(d.fuerzaPuesta()), x + 8, y + 84, GRIS, false);
        int v = (W - 16 - 16) / 5;
        for (int i = 1; i <= 5; i++)
            if (boton(g, x + 8 + (i - 1) * (v + 4), y + 95, v, String.valueOf(i), d.fuerzaPuesta() == i, 0xFF000000 | d.tipo().color))
                mandar(1, i);
        g.drawString(font, "Dónde: delante de la máquina", x + 8, y + 117, GRIS, false);
        int q = (W - 16 - 12) / 4;
        for (int i = 0; i < 4; i++)
            if (boton(g, x + 8 + i * (q + 4), y + 128, q, i == 0 ? "Aquí" : GeneradorDesastresBlockEntity.LEJOS[i] + " m", d.lejos() == i, AMBAR))
                mandar(2, i);
        int cuesta = GeneradorDesastresBlockEntity.cuesta(d.fuerzaPuesta());
        String dice = d.dice().isEmpty() ? "Cuesta " + num(cuesta) + " FE" : d.dice();
        g.drawString(font, dice, x + W / 2 - font.width(dice) / 2, y + 150, d.dice().isEmpty() ? d.enMarcha() ? VERDE : NARANJA : 0xFFFFFFFF, false);
        if (boton(g, x + 8, y + 164, W - 16, "¡LANZAR!", d.enMarcha(), ROJO_FUERTE) && d.enMarcha())
            mandar(3, 0);
    }

    private void mandar(int campo, int valor) {
        pulsar();
        PacketDistributor.sendToServer(new Red.Ajuste(pos, campo, valor));
    }
}
