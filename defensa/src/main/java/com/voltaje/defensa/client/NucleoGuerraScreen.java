package com.voltaje.defensa.client;

import java.util.List;

import com.voltaje.defensa.guerra.ColorEquipo;
import com.voltaje.defensa.guerra.Guerra;
import com.voltaje.defensa.guerra.NucleoGuerraBlockEntity;
import com.voltaje.defensa.guerra.NucleoGuerraBlockEntity.Rival;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** La pantalla del núcleo de guerra: a la izquierda tu equipo; a la derecha, a quién retar o cómo va la batalla. */
public class NucleoGuerraScreen extends PantallaBloque<NucleoGuerraBlockEntity> {

    private static final int W = 236, H = 204, FILAS = 4, DX = 116, DW = 108;
    private static final int CLARO = 0xFFE0E8F0, TEXTO = 0xFFB8C8D8, GRIS = 0xFF8090A0;

    private final Button[] retar = new Button[FILAS];
    private Button unir, color, abierto, nivel, maquina, aceptar, rechazar, rendirse;
    private int primera = 0;
    /** Rendirse pide confirmarlo: ticks que quedan para el segundo clic. */
    private int seguro = 0;

    private NucleoGuerraScreen(NucleoGuerraBlockEntity be) {
        super(be, NucleoGuerraBlockEntity.class, "nucleo_guerra", W, H);
    }

    public static void abrir(NucleoGuerraBlockEntity be) {
        Minecraft.getInstance().setScreen(new NucleoGuerraScreen(be));
    }

    private Button boton(String texto, int x, int y, int w, int h, Button.OnPress que) {
        return addRenderableWidget(Button.builder(Component.literal(texto), que).bounds(x0 + x, y0 + y, w, h).build());
    }

    @Override
    protected void init() {
        super.init();
        unir = boton("Unirme", 8, 178, 48, 18, b -> orden(pos, NucleoGuerraBlockEntity.UNIR));
        abierto = boton("Abierto", 59, 178, 49, 18, b -> orden(pos, NucleoGuerraBlockEntity.ABIERTO));
        color = boton("", 90, 23, 14, 14, b -> orden(pos, NucleoGuerraBlockEntity.COLOR));
        for (int i = 0; i < FILAS; i++) {
            int fila = i;
            retar[i] = boton("Retar", DX + DW - 38, 36 + i * 23, 36, 14, b -> {
                NucleoGuerraBlockEntity n = be();
                if (n != null && primera + fila < n.getRivales().size())
                    orden(n.getRivales().get(primera + fila).pos(), NucleoGuerraBlockEntity.RETAR);
            });
        }
        nivel = boton("", DX, 148, 53, 18, b -> orden(pos, NucleoGuerraBlockEntity.NIVEL));
        maquina = boton("¡Luchar!", DX + 55, 148, 53, 18, b -> orden(pos, NucleoGuerraBlockEntity.MAQUINA));
        aceptar = boton("Aceptar", 112, 178, 57, 18, b -> orden(pos, NucleoGuerraBlockEntity.ACEPTAR));
        rechazar = boton("Rechazar", 171, 178, 57, 18, b -> orden(pos, NucleoGuerraBlockEntity.RECHAZAR));
        rendirse = boton("Rendirse", 112, 178, 116, 18, b -> {
            if (seguro > 0)
                orden(pos, NucleoGuerraBlockEntity.RENDIRSE);
            seguro = seguro > 0 ? 0 : 60;
        });
        poner();
    }

    @Override
    public void tick() {
        super.tick();
        if (seguro > 0)
            seguro--;
        poner();
    }

    /** Qué botones tocan ahora. */
    private void poner() {
        NucleoGuerraBlockEntity n = be();
        if (n == null || minecraft.player == null)
            return;
        boolean dentro = n.esMiembro(minecraft.player), paz = n.getFase() == Guerra.PAZ, reto = !n.getRetador().isEmpty();
        List<Rival> l = n.getRivales();
        primera = Mth.clamp(primera, 0, Math.max(0, l.size() - FILAS));
        unir.setMessage(Component.literal(dentro ? "Salir" : "Unirme"));
        unir.active = paz && (dentro || n.esAbierto() || n.getMiembros().isEmpty());
        abierto.setMessage(Component.literal(n.esAbierto() ? "Abierto" : "Cerrado"));
        abierto.active = color.active = dentro;
        for (int i = 0; i < FILAS; i++) {
            Rival r = paz && primera + i < l.size() ? l.get(primera + i) : null;
            retar[i].visible = r != null;
            retar[i].active = r != null && dentro && (r.estado() == Rival.LIBRE || r.estado() == Rival.TE_RETA);
            if (r != null)
                retar[i].setMessage(Component.literal(r.estado() == Rival.RETADO ? "..." : r.estado() == Rival.TE_RETA ? "¡Va!" : "Retar"));
        }
        nivel.visible = maquina.visible = paz;
        nivel.active = maquina.active = dentro;
        nivel.setMessage(Component.literal(n.getDificultad().nombre));
        aceptar.visible = rechazar.visible = paz && reto;
        aceptar.active = rechazar.active = dentro;
        rendirse.visible = n.getFase() == Guerra.PREPARA || n.getFase() == Guerra.BATALLA;
        rendirse.active = dentro;
        rendirse.setMessage(Component.literal(seguro > 0 ? "¿Seguro? Otra vez" : "Rendirse"));
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        NucleoGuerraBlockEntity n = be();
        if (n != null && dentro(mx, my, 112, 20, 116, 110)) {
            primera = Mth.clamp(primera - (int) Math.signum(dy), 0, Math.max(0, n.getRivales().size() - FILAS));
            poner();
            return true;
        }
        return super.mouseScrolled(mx, my, dx, dy);
    }

    private String corta(String s, int w) {
        return font.width(s) <= w ? s : font.plainSubstrByWidth(s, w - 6) + "...";
    }

    private void barra(GuiGraphics g, int x, int y, int w, float parte, int color) {
        int lleno = Math.round(w * Mth.clamp(parte, 0, 1));
        g.fill(x0 + x, y0 + y, x0 + x + lleno, y0 + y + 4, color);
        g.fill(x0 + x, y0 + y, x0 + x + lleno, y0 + y + 1, 0x60FFFFFF);
    }

    /** El escudo del equipo, con su color. */
    private void escudo(GuiGraphics g, int x, int y, ColorEquipo c, int lado) {
        for (int i = 0; i < lado; i++) {
            int quita = Math.max(0, i - lado / 2) * lado / (lado + 2);
            g.fill(x0 + x + quita, y0 + y + i, x0 + x + lado - quita, y0 + y + i + 1, 0xFF000000 | c.color);
            if (i > 0 && i < lado - 2)
                g.fill(x0 + x + quita + 1, y0 + y + i, x0 + x + lado / 2, y0 + y + i + 1, 0x30FFFFFF);
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        NucleoGuerraBlockEntity n = be();
        if (n == null)
            return;
        g.drawString(font, title, x0 + 10, y0 + 7, CLARO, false);
        int fase = n.getFase();
        String f = Guerra.FASES[Math.floorMod(fase, 4)];
        g.drawString(font, f, x0 + W - 10 - font.width(f), y0 + 7, fase == Guerra.PAZ ? 0xFF6CFF8C : fase == Guerra.PREPARA ? 0xFFFFC040 : 0xFFFF6A4A, false);

        // tu equipo
        ColorEquipo c = n.getColor();
        g.fill(color.getX() + 3, color.getY() + 3, color.getX() + 11, color.getY() + 11, 0xFF000000 | c.color);
        escudo(g, 13, 25, c, 12);
        g.drawString(font, corta(n.getNombre(), 60), x0 + 28, y0 + 27, 0xFF000000 | c.color, false);
        List<String> m = n.getMiembros();
        if (m.isEmpty())
            g.drawWordWrap(font, Component.literal("Sin nadie: únete para usarlo"), x0 + 13, y0 + 44, 90, GRIS);
        for (int i = 0; i < Math.min(6, m.size()); i++) {
            g.fill(x0 + 13, y0 + 46 + i * 11, x0 + 16, y0 + 49 + i * 11, 0xFF6CFF8C);
            g.drawString(font, i == 5 && m.size() > 6 ? "y " + (m.size() - 5) + " más" : corta(m.get(i), 82), x0 + 20, y0 + 44 + i * 11, TEXTO, false);
        }
        int fe = n.getEnergyStorage().getEnergyStored();
        g.drawString(font, "Vida " + (int) Math.ceil(n.getVida()), x0 + 13, y0 + 125, TEXTO, false);
        barra(g, 13, 135, 90, n.parte(), n.parte() < 0.3f ? 0xFFE0412A : 0xFF3FC060);
        g.drawString(font, "Escudo " + (int) Math.ceil(n.getEscudo()), x0 + 13, y0 + 140, TEXTO, false);
        barra(g, 13, 150, 90, n.escudoParte(), 0xFF40B8E8);
        g.drawString(font, "Energía", x0 + 13, y0 + 155, TEXTO, false);
        barra(g, 13, 165, 90, fe / (float) NucleoGuerraBlockEntity.CAPACIDAD, 0xFFE0412A);

        if (fase == Guerra.PAZ)
            rivales(g, n);
        else
            batalla(g, n, pt);
        ayuda(g, n, mx, my, fe);
    }

    private void rivales(GuiGraphics g, NucleoGuerraBlockEntity n) {
        List<Rival> l = n.getRivales();
        g.drawString(font, "Otros núcleos", x0 + DX, y0 + 24, CLARO, false);
        if (l.isEmpty())
            g.drawWordWrap(font, Component.literal("No hay más en este mundo. Que otro jugador ponga el suyo a más de 32 bloques, o lucha contra la Máquina."), x0 + DX, y0 + 38, DW, GRIS);
        for (int i = 0; i < FILAS && primera + i < l.size(); i++) {
            Rival r = l.get(primera + i);
            int y = 35 + i * 23;
            escudo(g, DX, y + 1, ColorEquipo.de(r.color()), 8);
            g.drawString(font, corta(r.nombre(), 56), x0 + DX + 11, y0 + y, TEXTO, false);
            String d = r.estado() == Rival.OCUPADO ? "En guerra" : r.estado() == Rival.PEGADO ? "Muy cerca" : r.estado() == Rival.RETADO ? "Retado" : r.estado() == Rival.TE_RETA ? "¡Te reta!" : "a " + r.lejos() + " m";
            g.drawString(font, d, x0 + DX + 11, y0 + y + 10, r.estado() == Rival.TE_RETA ? 0xFFFFC040 : GRIS, false);
        }
        if (l.size() > FILAS) {
            int alto = 88 * FILAS / l.size(), y = 35 + (88 - alto) * primera / (l.size() - FILAS);
            g.fill(x0 + 225, y0 + y, x0 + 227, y0 + y + alto, 0xFF5A6A7A);
        }
        g.fill(x0 + 114, y0 + 131, x0 + 226, y0 + 132, 0xFF39434E);
        g.drawString(font, "Contra la Máquina", x0 + DX, y0 + 136, 0xFFFF8A6A, false);
        if (!n.getRetador().isEmpty()) {
            // el reto tapa los botones que no tocan: que se lea quién es
            String s = "¡Te reta " + n.getRetador() + "!";
            g.fill(x0 + 113, y0 + 116, x0 + 227, y0 + 130, 0xFF5A3A10);
            g.drawCenteredString(font, corta(s, 110), x0 + 170, y0 + 119, 0xFFFFD070);
        }
    }

    private void batalla(GuiGraphics g, NucleoGuerraBlockEntity n, float pt) {
        ColorEquipo c = n.getColor(), r = n.getColorRival();
        int fase = n.getFase(), s = Math.max(0, n.getQueda() + 19) / 20;
        String reloj = fase == Guerra.FIN ? "" : s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
        g.drawCenteredString(font, fase == Guerra.PREPARA ? "Empieza en" : fase == Guerra.FIN ? "Se acabó" : "Quedan", x0 + 170, y0 + 25, GRIS);
        g.pose().pushPose();
        g.pose().translate(x0 + 170, y0 + 36, 0);
        g.pose().scale(2, 2, 1);
        g.drawCenteredString(font, reloj, 0, 0, s <= 10 && fase == Guerra.PREPARA || s <= 60 && fase == Guerra.BATALLA ? 0xFFFF6A4A : 0xFFFFFFFF);
        g.pose().popPose();
        lado(g, 60, n.getNombre(), c, n.parte(), n.escudoParte());
        g.drawCenteredString(font, "contra", x0 + 170, y0 + 91, GRIS);
        lado(g, 105, n.getNombreRival(), r, n.getParteRival(), n.getEscudoRival());
        BlockPos p = n.getSitioRival();
        g.drawCenteredString(font, "Su núcleo: a " + (int) Math.round(Math.sqrt(p.distSqr(pos))) + " m", x0 + 170, y0 + 140, TEXTO);
        g.drawCenteredString(font, "x " + p.getX() + "  z " + p.getZ(), x0 + 170, y0 + 153, GRIS);
    }

    private void lado(GuiGraphics g, int y, String nombre, ColorEquipo c, float vida, float escudo) {
        escudo(g, DX, y, c, 9);
        g.drawString(font, corta(nombre, 66), x0 + DX + 13, y0 + y + 1, 0xFF000000 | c.color, false);
        String t = (int) Math.ceil(vida * 100) + "%";
        g.drawString(font, t, x0 + DX + DW - font.width(t), y0 + y + 1, CLARO, false);
        g.fill(x0 + DX, y0 + y + 13, x0 + DX + DW, y0 + y + 23, 0xFF0B0F14);
        g.fill(x0 + DX + 1, y0 + y + 14, x0 + DX + 1 + Math.round((DW - 2) * Mth.clamp(vida, 0, 1)), y0 + y + 20, 0xFF000000 | c.color);
        g.fill(x0 + DX + 1, y0 + y + 14, x0 + DX + 1 + Math.round((DW - 2) * Mth.clamp(vida, 0, 1)), y0 + y + 16, 0x50FFFFFF);
        g.fill(x0 + DX + 1, y0 + y + 21, x0 + DX + 1 + Math.round((DW - 2) * Mth.clamp(escudo, 0, 1)), y0 + y + 22, 0xFF7CD8FF);
    }

    private void ayuda(GuiGraphics g, NucleoGuerraBlockEntity n, int mx, int my, int fe) {
        String s = null;
        if (dentro(mx, my, 90, 23, 14, 14))
            s = "Color del equipo: " + n.getColor().nombre;
        else if (dentro(mx, my, 12, 155, 92, 15))
            s = fe + " / " + NucleoGuerraBlockEntity.CAPACIDAD + " FE. Recarga el escudo cuando nadie le da";
        else if (dentro(mx, my, 59, 178, 49, 18))
            s = n.esAbierto() ? "Puede unirse cualquiera" : "No se puede unir nadie más";
        else if (nivel.visible && dentro(mx, my, DX, 148, 53, 18))
            s = "Más nivel: más torretas, más enemigos y más premio";
        else if (maquina.visible && dentro(mx, my, DX + 55, 148, 53, 18))
            s = "Levanta un fuerte enemigo cerca. Al acabar, el terreno vuelve a quedar como estaba";
        if (s != null)
            g.renderTooltip(font, font.split(Component.literal(s), 190), mx, my);
    }
}
