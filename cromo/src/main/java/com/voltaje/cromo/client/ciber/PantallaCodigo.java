package com.voltaje.cromo.client.ciber;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.ciber.Brecha;
import com.voltaje.cromo.ciber.OrdenCiberPayload;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

/** Romper el código de un nodo: se eligen pares de la tabla, una vez de la fila y otra de la columna, hasta formar las secuencias. */
public class PantallaCodigo extends Screen {

    private static final int CASILLA = 22, CIAN = 0xFF38E8FF, AMBAR = 0xFFFFC24A, VERDE = 0xFF5CFFA0, ROJO = 0xFFFF2A4A, BLANCO = 0xFFE8F6FF, GRIS = 0xFF5F7486;

    private static final boolean PISTA = System.getenv("VOLTAJE_PISTA") != null;

    private final Brecha b;
    private final List<Integer> elegidas = new ArrayList<>();
    private int x0, y0, w, h, ticks = 0, tiempo, fin = -1, encima = -1;
    private boolean empezado = false, mandado = false;

    public PantallaCodigo(BlockPos nodo, long codigo, int dificultad) {
        super(Component.literal("Romper el código"));
        b = new Brecha(codigo, dificultad);
        tiempo = b.segundos * 20;
    }

    @Override
    protected void init() {
        w = b.lado * CASILLA + 176;
        h = b.lado * CASILLA + 66;
        x0 = (width - w) / 2;
        y0 = (height - h) / 2;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int tablaX() {
        return x0 + 12;
    }

    private int tablaY() {
        return y0 + 50;
    }

    private int casilla(double mx, double my) {
        int cx = Mth.floor((mx - tablaX()) / CASILLA), cy = Mth.floor((my - tablaY()) / CASILLA);
        return cx < 0 || cy < 0 || cx >= b.lado || cy >= b.lado ? -1 : cy * b.lado + cx;
    }

    @Override
    public void tick() {
        ticks++;
        // solo en las pruebas con un cliente de verdad: dónde hay que hacer clic
        if (PISTA && ticks % 4 == 0 && fin < 0 && siguiente() != null)
            com.mojang.logging.LogUtils.getLogger().info("PISTA {} {}", siguiente()[0], siguiente()[1]);
        if (fin >= 0) {
            if (++fin > 22)
                onClose();
            return;
        }
        // el reloj no corre hasta que se toca la primera
        if (empezado && --tiempo <= 0)
            acabar();
        if (empezado && tiempo > 0 && tiempo <= 100 && tiempo % 20 == 0)
            CiberCliente.sonar(CromoRegistro.SON_CODIGO_TECLA, 0.6f);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int boton) {
        int c = casilla(mx, my);
        if (fin >= 0 || boton != 0 || !b.vale(elegidas, c))
            return super.mouseClicked(mx, my, boton);
        int antes = Integer.bitCount(b.hechas(elegidas));
        elegidas.add(c);
        empezado = true;
        int m = b.hechas(elegidas);
        CiberCliente.sonar(CromoRegistro.SON_CODIGO_TECLA, Integer.bitCount(m) > antes ? 1.7f : 1 + elegidas.size() * 0.05f);
        if (elegidas.size() == b.hueco || b.todas(m) || !queda())
            acabar();
        return true;
    }

    /** Si todavía se puede tocar alguna. */
    private boolean queda() {
        for (int i = 0; i < b.tabla.length; i++)
            if (b.vale(elegidas, i))
                return true;
        return false;
    }

    private void acabar() {
        if (fin < 0)
            fin = 0;
        mandar();
    }

    private void mandar() {
        if (mandado)
            return;
        mandado = true;
        PacketDistributor.sendToServer(new OrdenCiberPayload(OrdenCiberPayload.RESOLVER, 0, OrdenCiberPayload.PORTATIL, "", List.copyOf(elegidas)));
    }

    /** Si se cierra antes de tocar nada, no pasa nada; a medias, cuenta lo que haya. */
    @Override
    public void onClose() {
        if (empezado)
            mandar();
        super.onClose();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        // el mundo se sigue viendo detrás: pueden venir a por ti
        g.fill(0, 0, width, height, 0x70000008);
        int borde = fin >= 0 ? b.hechas(elegidas) == 0 ? ROJO : VERDE : CIAN;
        g.fill(x0 - 2, y0 - 2, x0 + w + 2, y0 + h + 2, borde & 0x50FFFFFF);
        g.fill(x0 - 1, y0 - 1, x0 + w + 1, y0 + h + 1, borde);
        g.fillGradient(x0, y0, x0 + w, y0 + h, 0xF6060C16, 0xF6100A1E);
        int l = ticks * 2 % h;
        g.fill(x0, y0 + l, x0 + w, y0 + l + 1, 0x18FFFFFF);
        for (int i = 0; i < w; i += 8)
            g.fill(x0 + i, y0 + h - 3, x0 + i + 4, y0 + h - 2, 0x3038E8FF);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        int tx = tablaX(), ty = tablaY(), n = elegidas.size(), c = casilla(mx, my);
        encima = fin < 0 && b.vale(elegidas, c) ? c : -1;
        g.drawString(font, "ROMPER EL CÓDIGO", x0 + 12, y0 + 8, CIAN, false);
        // el reloj
        float k = tiempo / (b.segundos * 20f);
        int color = k < 0.25f ? ROJO : k < 0.5f ? AMBAR : CIAN;
        String s = String.format(java.util.Locale.ROOT, "%.1f s", tiempo / 20f);
        g.drawString(font, s, x0 + w - 12 - font.width(s), y0 + 8, color, false);
        g.fill(x0 + 12, y0 + 20, x0 + w - 12, y0 + 23, 0x30FFFFFF);
        g.fill(x0 + 12, y0 + 20, x0 + 12 + Math.round((w - 24) * k), y0 + 23, color);
        // la fila o la columna que toca
        boolean fila = n % 2 == 0;
        int linea = n == 0 ? 0 : fila ? elegidas.get(n - 1) / b.lado : elegidas.get(n - 1) % b.lado;
        g.fill(tx - 2, ty - 2, tx + b.lado * CASILLA + 2, ty + b.lado * CASILLA + 2, 0x40102030);
        if (fin < 0 && n < b.hueco) {
            if (fila)
                g.fill(tx - 2, ty + linea * CASILLA, tx + b.lado * CASILLA + 2, ty + (linea + 1) * CASILLA, 0x4038E8FF);
            else
                g.fill(tx + linea * CASILLA, ty - 2, tx + (linea + 1) * CASILLA, ty + b.lado * CASILLA + 2, 0x4038E8FF);
            // y la que vendría después, si se toca la de debajo del ratón
            if (encima >= 0 && n + 1 < b.hueco) {
                if (fila)
                    g.fill(tx + encima % b.lado * CASILLA, ty - 2, tx + (encima % b.lado + 1) * CASILLA, ty + b.lado * CASILLA + 2, 0x28FFC24A);
                else
                    g.fill(tx - 2, ty + encima / b.lado * CASILLA, tx + b.lado * CASILLA + 2, ty + (encima / b.lado + 1) * CASILLA, 0x28FFC24A);
            }
        }
        for (int i = 0; i < b.tabla.length; i++) {
            int x = tx + i % b.lado * CASILLA, y = ty + i / b.lado * CASILLA;
            boolean usada = elegidas.contains(i), vale = fin < 0 && b.vale(elegidas, i);
            if (i == encima) {
                g.fill(x + 1, y + 1, x + CASILLA - 1, y + CASILLA - 1, 0x6038E8FF);
                g.renderOutline(x + 1, y + 1, CASILLA - 2, CASILLA - 2, 0xFFFFFFFF);
            } else if (vale)
                g.renderOutline(x + 1, y + 1, CASILLA - 2, CASILLA - 2, 0x6038E8FF);
            boolean pide = encima >= 0 && b.tabla[encima] == b.tabla[i];
            g.drawCenteredString(font, usada ? "[ ]" : Brecha.CODIGOS[b.tabla[i]], x + CASILLA / 2, y + 7, usada ? 0xFF2C3E50 : vale ? BLANCO : pide ? AMBAR : 0xFF7FA6B8);
        }
        // lo que se lleva metido
        int dx = tx + b.lado * CASILLA + 14;
        g.drawString(font, "Memoria", x0 + 12, y0 + 32, GRIS, false);
        for (int i = 0; i < b.hueco; i++) {
            int x = x0 + 60 + i * 21, y = y0 + 28;
            g.fill(x, y, x + 19, y + 16, i < n ? 0x5038E8FF : 0x28FFFFFF);
            g.renderOutline(x, y, 19, 16, i < n ? CIAN : i == n && encima >= 0 ? AMBAR : 0x40FFFFFF);
            if (i < n || i == n && encima >= 0)
                g.drawCenteredString(font, Brecha.CODIGOS[b.tabla[i < n ? elegidas.get(i) : encima]], x + 10, y + 4, i < n ? BLANCO : AMBAR);
        }
        // las secuencias
        g.drawString(font, "Secuencias", dx, ty, GRIS, false);
        int hechas = b.hechas(elegidas);
        for (int q = 0; q < b.secuencias.length; q++) {
            int[] sec = b.secuencias[q];
            int y = ty + 13 + q * 20, van = van(sec);
            boolean si = (hechas >> q & 1) == 1, no = !si && (fin >= 0 || b.hueco - n < sec.length - van);
            g.fill(dx - 3, y - 3, x0 + w - 12, y + 13, si ? 0x405CFFA0 : no ? 0x30FF2A4A : 0x20FFFFFF);
            for (int i = 0; i < sec.length; i++)
                g.drawString(font, Brecha.CODIGOS[sec[i]], dx + 2 + i * 18, y + 1, si ? VERDE : no ? 0xFF8A4450 : i < van ? CIAN : BLANCO, false);
            String e = si ? "DENTRO" : no ? "PERDIDA" : "";
            g.drawString(font, e, x0 + w - 16 - font.width(e), y + 1, si ? VERDE : 0xFF8A4450, false);
        }
        int y = ty + 13 + b.secuencias.length * 20 + 4;
        if (fin >= 0) {
            String r = hechas == 0 ? "RECHAZADO" : b.todas(hechas) ? "CÓDIGO PERFECTO" : "DENTRO";
            if (fin % 6 < 4)
                g.drawString(font, r, dx, y, hechas == 0 ? ROJO : VERDE, false);
        } else
            for (var l : font.split(Component.literal(n == 0 ? "Empieza por la fila de arriba. Luego toca su columna, luego la fila..." : fila ? "Ahora, de la fila marcada" : "Ahora, de la columna marcada"), x0 + w - 12 - dx)) {
                g.drawString(font, l, dx, y, 0xFF9FC4D4, false);
                y += 10;
            }
    }

    /** Cuántos pares de esa secuencia están ya al final de lo metido. */
    private int van(int[] sec) {
        for (int k = Math.min(sec.length, elegidas.size()); k > 0; k--) {
            boolean bien = true;
            for (int i = 0; i < k && bien; i++)
                bien = b.tabla[elegidas.get(elegidas.size() - k + i)] == sec[i];
            if (bien)
                return k;
        }
        return 0;
    }

    /** Para las pruebas con un cliente de verdad: dónde cae en la pantalla el siguiente paso de la solución. */
    public int[] siguiente() {
        if (elegidas.size() >= b.solucion.length)
            return null;
        int c = b.solucion[elegidas.size()];
        return new int[] { tablaX() + c % b.lado * CASILLA + CASILLA / 2, tablaY() + c / b.lado * CASILLA + CASILLA / 2 };
    }
}
