package com.voltaje.cromo.client;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.cuerpo.Calidad;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.Hueco;
import com.voltaje.cromo.cuerpo.Implante;
import com.voltaje.cromo.item.ImplanteItem;
import com.voltaje.cromo.red.OrdenPayload;
import com.voltaje.cromo.sillon.SillonBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/** Tu cuerpo con sus huecos. Con la tecla se miran y se apagan los implantes; tumbado en el sillón, además, se ponen y se quitan. */
public class PantallaCuerpo extends Screen {

    private static final ResourceLocation FONDO = VoltajeCromo.rl("textures/gui/cuerpo.png");
    private static final int W = 300, H = 214, PX = 172, PW = 118, CX = 84, PIES = 167;
    private static final int CIAN = 0xFF38E8FF, ROSA = 0xFFFF3CBE, CLARO = 0xFFDCEBF5, GRIS = 0xFF7F93A6;
    private static final float ESCALA = 71;
    /** A la izquierda de la pantalla, el lado derecho del cuerpo. */
    private static final Hueco[] IZQUIERDA = { Hueco.OJO_DERECHO, Hueco.CEREBRO, Hueco.PULMONES, Hueco.ESTOMAGO, Hueco.PIEL_DENTRO, Hueco.BRAZOS, Hueco.PIERNAS },
            DERECHA = { Hueco.OJO_IZQUIERDO, Hueco.NERVIOS, Hueco.CORAZON, Hueco.SANGRE, Hueco.PIEL_FUERA, Hueco.ANTEBRAZO, Hueco.COLUMNA };
    /** Los huecos de cada lado: cuántos, dónde empieza el primero, lo que hay de uno a otro y lo que miden. */
    private static final int FILAS = 7, ARRIBA = 24, PASO = 21, LADO = 20;

    /** El sillón en el que está tumbado; null si solo está mirando. */
    @Nullable
    private final BlockPos sillon;
    private int x0, y0;
    private Hueco elegido = null;
    /** La casilla del inventario del implante que se va a poner; -1 si ninguno. */
    private int casilla = -1;
    private float giro = 0;
    private boolean arrastra = false, cierraSola = false;
    private int ticks = 0;
    private Button instalar, quitar, interruptor;

    public PantallaCuerpo(@Nullable BlockPos sillon) {
        super(Component.literal("Tu cuerpo"));
        this.sillon = sillon;
    }

    // ------------------------------------------------------------------ los botones

    private static final class Boton extends Button {
        private final int color;

        Boton(int x, int y, int w, int h, String texto, int color, OnPress que) {
            super(x, y, w, h, Component.literal(texto), que, DEFAULT_NARRATION);
            this.color = color;
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float pt) {
            int c = active ? color : 0xFF3A4654, x = getX(), y = getY(), w = getWidth(), h = getHeight();
            boolean encima = active && isHoveredOrFocused();
            g.fill(x, y, x + w, y + h, encima ? c & 0x55FFFFFF : c & 0x22FFFFFF);
            g.fill(x, y, x + w, y + 1, c);
            g.fill(x, y + h - 1, x + w, y + h, c);
            g.fill(x, y, x + 1, y + h, c);
            g.fill(x + w - 1, y, x + w, y + h, c);
            // la esquina cortada
            g.fill(x + w - 4, y + h - 4, x + w, y + h, c);
            var f = net.minecraft.client.Minecraft.getInstance().font;
            g.drawString(f, getMessage(), x + (w - f.width(getMessage())) / 2, y + (h - 8) / 2, active ? encima ? 0xFFFFFFFF : CLARO : 0xFF6A7886, false);
        }
    }

    @Override
    protected void init() {
        x0 = (width - W) / 2;
        y0 = (height - H) / 2;
        interruptor = addRenderableWidget(new Boton(x0 + PX + PW - 48, y0 + 189, 48, 16, "", CIAN, b -> CromoTeclas.orden(OrdenPayload.INTERRUPTOR, elegido.ordinal(), 0)));
        instalar = addRenderableWidget(new Boton(x0 + PX, y0 + 170, PW, 16, "Instalar", ROSA, b -> CromoTeclas.orden(OrdenPayload.INSTALAR, elegido.ordinal(), casilla)));
        quitar = addRenderableWidget(new Boton(x0 + PX, y0 + 189, 66, 16, "Quitar", 0xFFFF6A4A, b -> CromoTeclas.orden(OrdenPayload.QUITAR, elegido.ordinal(), 0)));
        poner();
    }

    private LocalPlayer yo() {
        return minecraft.player;
    }

    private Cuerpo cuerpo() {
        return Cuerpo.de(yo());
    }

    @Nullable
    private SillonBlockEntity sillon() {
        return sillon != null && minecraft.level.getBlockEntity(sillon) instanceof SillonBlockEntity s ? s : null;
    }

    @Override
    public void tick() {
        ticks++;
        if (yo() == null || !yo().isAlive() || sillon != null && !yo().isPassenger()) {
            cierraSola = true;
            onClose();
            return;
        }
        if (elegido == null)
            for (Hueco h : Hueco.values())
                if (elegido == null && (sillon != null ? !candidatos(h).isEmpty() : cuerpo().en(h) != null))
                    elegir(h);
        poner();
    }

    /** Qué botones tocan ahora. */
    private void poner() {
        Cuerpo.Puesto p = elegido == null ? null : cuerpo().en(elegido);
        SillonBlockEntity s = sillon();
        boolean hayEnergia = s != null && s.fe() >= SillonBlockEntity.FE_OPERACION;
        instalar.visible = sillon != null;
        quitar.visible = sillon != null && p != null;
        quitar.active = hayEnergia;
        instalar.active = hayEnergia && elegido != null && casilla >= 0 && candidatos(elegido).contains(casilla);
        instalar.setMessage(Component.literal(s != null && !hayEnergia ? "Falta energía" : p != null ? "Cambiar" : "Instalar"));
        interruptor.visible = p != null && p.implante.interruptor;
        if (p != null)
            interruptor.setMessage(Component.literal(p.encendido ? "Apagar" : "Encender"));
    }

    /** Las casillas del inventario con implantes que valen para ese hueco. */
    private List<Integer> candidatos(Hueco h) {
        List<Integer> l = new ArrayList<>();
        var inv = yo().getInventory();
        for (int i = 0; i < inv.getContainerSize() && l.size() < 12; i++)
            if (inv.getItem(i).getItem() instanceof ImplanteItem x && cuerpo().cabe(h, x.implante))
                l.add(i);
        return l;
    }

    private void elegir(Hueco h) {
        elegido = h;
        List<Integer> l = sillon == null ? List.of() : candidatos(h);
        casilla = l.isEmpty() ? -1 : l.get(0);
        poner();
    }

    @Override
    public void onClose() {
        // al cerrarla tumbado, se levanta
        if (sillon != null && !cierraSola)
            CromoTeclas.orden(OrdenPayload.LEVANTARSE, 0, 0);
        super.onClose();
    }

    // ------------------------------------------------------------------ el ratón

    @Nullable
    private Hueco huecoEn(double mx, double my) {
        for (int i = 0; i < FILAS; i++) {
            int y = y0 + ARRIBA + i * PASO;
            if (my >= y && my < y + LADO) {
                if (mx >= x0 + 10 && mx < x0 + 10 + LADO)
                    return IZQUIERDA[i];
                if (mx >= x0 + 138 && mx < x0 + 138 + LADO)
                    return DERECHA[i];
            }
        }
        return null;
    }

    private int casillaEn(double mx, double my) {
        if (sillon == null || elegido == null)
            return -1;
        List<Integer> l = candidatos(elegido);
        int i = (int) Math.floor((mx - x0 - PX) / 19.5), j = (int) Math.floor((my - y0 - 130) / 19);
        int n = j * 6 + i;
        return i >= 0 && i < 6 && j >= 0 && j < 2 && n < l.size() ? l.get(n) : -1;
    }

    private void clic() {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.4f, 0.2f));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int boton) {
        Hueco h = huecoEn(mx, my);
        if (h != null) {
            elegir(h);
            clic();
            return true;
        }
        int c = casillaEn(mx, my);
        if (c >= 0) {
            casilla = c;
            clic();
            poner();
            return true;
        }
        if (mx >= x0 + 34 && mx < x0 + 134 && my >= y0 + 22 && my < y0 + 172)
            arrastra = true;
        return super.mouseClicked(mx, my, boton);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int boton) {
        arrastra = false;
        return super.mouseReleased(mx, my, boton);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int boton, double dx, double dy) {
        if (arrastra)
            giro += (float) dx * 1.6f;
        return arrastra || super.mouseDragged(mx, my, boton, dx, dy);
    }

    @Override
    public boolean keyPressed(int tecla, int codigo, int mods) {
        if (CromoTeclas.PANEL.matches(tecla, codigo) || minecraft.options.keyInventory.matches(tecla, codigo)) {
            onClose();
            return true;
        }
        return super.keyPressed(tecla, codigo, mods);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ------------------------------------------------------------------ el dibujo

    /** Sin emborronar el mundo: detrás se ve el sillón. */
    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        g.fill(0, 0, width, height, 0x50000810);
        g.blit(FONDO, x0, y0, 0, 0, W, H, 512, 256);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        if (yo() == null)
            return;
        Cuerpo c = cuerpo();
        g.drawString(font, sillon != null ? "SILLÓN DE OPERACIONES" : "TU CUERPO", x0 + 10, y0 + 7, CIAN, false);
        String cuantos = c.puestos().size() + "/" + Hueco.values().length;
        g.drawString(font, cuantos, x0 + W - 10 - font.width(cuantos), y0 + 7, ROSA, false);
        humanidad(g, c);
        cables(g, c);
        muneca(g, pt);
        for (int i = 0; i < FILAS; i++) {
            hueco(g, c, IZQUIERDA[i], x0 + 10, y0 + ARRIBA + i * PASO, mx, my);
            hueco(g, c, DERECHA[i], x0 + 138, y0 + ARRIBA + i * PASO, mx, my);
        }
        baterias(g, c);
        ficha(g, c, mx, my);
        Hueco h = huecoEn(mx, my);
        int cual = casillaEn(mx, my);
        if (cual >= 0)
            g.renderTooltip(font, yo().getInventory().getItem(cual), mx, my);
        else if (h != null)
            g.renderTooltip(font, Component.literal(h.nombre), mx, my);
        else if (mx >= x0 + PX && mx < x0 + PX + 84 && my >= y0 + 4 && my < y0 + 19)
            g.renderComponentTooltip(font, List.of(Component.literal("Humanidad"), Component.literal("Cada implante te quita un poco; los buenos, menos").withStyle(ChatFormatting.GRAY),
                    Component.literal("Menos de 50 %: ves cosas que no están").withStyle(ChatFormatting.YELLOW), Component.literal("Menos de 25 %: se te escapan los brazos").withStyle(ChatFormatting.GOLD),
                    Component.literal("Menos de 8 %: pierdes el control").withStyle(ChatFormatting.RED), Component.literal("Un Inhibidor neural lo calma 20 minutos").withStyle(ChatFormatting.AQUA)), mx, my);
    }

    /** El punto del cuerpo de cada hueco, en la pantalla. */
    private static int[] sitio(Hueco h) {
        return switch (h) {
            case OJO_DERECHO -> new int[] { CX - 8, PIES - 107 };
            case OJO_IZQUIERDO -> new int[] { CX + 8, PIES - 107 };
            case PULMONES -> new int[] { CX - 10, PIES - 88 };
            case CORAZON -> new int[] { CX + 2, PIES - 84 };
            case ESTOMAGO -> new int[] { CX - 3, PIES - 65 };
            case SANGRE -> new int[] { CX + 26, PIES - 72 };
            case PIEL_DENTRO -> new int[] { CX - 14, PIES - 55 };
            case PIEL_FUERA -> new int[] { CX + 14, PIES - 50 };
            case COLUMNA -> new int[] { CX + 5, PIES - 45 };
            case PIERNAS -> new int[] { CX - 9, PIES - 26 };
            case CEREBRO -> new int[] { CX - 5, PIES - 116 };
            case NERVIOS -> new int[] { CX + 6, PIES - 115 };
            case BRAZOS -> new int[] { CX - 26, PIES - 58 };
            case ANTEBRAZO -> new int[] { CX + 26, PIES - 60 };
        };
    }

    /** De cada hueco sale un cable a su sitio del cuerpo. */
    private void cables(GuiGraphics g, Cuerpo c) {
        for (int i = 0; i < 2 * FILAS; i++) {
            boolean izq = i < FILAS;
            Hueco h = izq ? IZQUIERDA[i] : DERECHA[i - FILAS];
            Cuerpo.Puesto p = c.en(h);
            int color = p != null ? 0xFF000000 | p.calidad.color : h == elegido ? 0xFF5A7088 : 0xFF2A3644;
            int[] s = sitio(h);
            int xa = x0 + (izq ? 30 : 137), y = y0 + ARRIBA + i % FILAS * PASO + LADO / 2, xb = x0 + s[0], yb = y0 + s[1];
            int codo = izq ? Math.min(xb, xa + 5 + i % FILAS % 3 * 3) : Math.max(xb, xa - 5 - i % FILAS % 3 * 3);
            g.fill(Math.min(xa, codo), y, Math.max(xa, codo) + 1, y + 1, color);
            g.fill(codo, Math.min(y, yb), codo + 1, Math.max(y, yb) + 1, color);
            g.fill(Math.min(codo, xb), yb, Math.max(codo, xb) + 1, yb + 1, color);
        }
    }

    private void muneca(GuiGraphics g, float pt) {
        LocalPlayer p = yo();
        float t = ticks + pt, quiere = elegido == Hueco.COLUMNA ? 160 : 0, sola = 16 * Mth.sin(t * 0.035f);
        float angulo = 180 + quiere + sola + giro;
        g.enableScissor(x0 + 33, y0 + 21, x0 + 135, y0 + 173);
        float a = p.yBodyRot, b = p.getYRot(), c = p.getXRot(), d = p.yHeadRotO, e = p.yHeadRot, f = p.yBodyRotO, h = p.yRotO, i = p.xRotO;
        p.yBodyRot = p.yBodyRotO = angulo;
        p.setYRot(angulo);
        p.yRotO = angulo;
        p.setXRot(0);
        p.xRotO = 0;
        p.yHeadRot = p.yHeadRotO = angulo;
        PacienteCliente.enPantalla = true;
        try {
            Quaternionf inclina = new Quaternionf().rotateX(-6 * Mth.DEG_TO_RAD);
            InventoryScreen.renderEntityInInventory(g, x0 + CX, y0 + PIES - 0.9f * ESCALA, ESCALA / p.getScale(), new Vector3f(0, p.getBbHeight() / 2, 0),
                    new Quaternionf().rotateZ(Mth.PI).mul(inclina), inclina, p);
        } finally {
            PacienteCliente.enPantalla = false;
            p.yBodyRot = a;
            p.setYRot(b);
            p.setXRot(c);
            p.yHeadRotO = d;
            p.yHeadRot = e;
            p.yBodyRotO = f;
            p.yRotO = h;
            p.xRotO = i;
        }
        g.disableScissor();
        // el escáner que sube y baja
        int y = y0 + 97 + Math.round(72 * Mth.sin(t * 0.045f));
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        g.fill(x0 + 36, y, x0 + 132, y + 1, 0x7038E8FF);
        g.fill(x0 + 36, y + 1, x0 + 132, y + 3, 0x2038E8FF);
        // los puntos donde van los cables, por delante del cuerpo
        for (Hueco x : Hueco.values()) {
            Cuerpo.Puesto q = cuerpo().en(x);
            if (q == null && x != elegido)
                continue;
            int[] s = sitio(x);
            int color = q != null ? q.calidad.color : 0x5A7088;
            g.fill(x0 + s[0] - 2, y0 + s[1] - 2, x0 + s[0] + 3, y0 + s[1] + 3, 0x50000000 | color);
            g.fill(x0 + s[0] - 1, y0 + s[1] - 1, x0 + s[0] + 2, y0 + s[1] + 2, 0xFF000000 | color);
        }
        g.pose().popPose();
    }

    private void hueco(GuiGraphics g, Cuerpo c, Hueco h, int x, int y, int mx, int my) {
        Cuerpo.Puesto p = c.en(h);
        boolean sel = h == elegido, encima = mx >= x && mx < x + LADO && my >= y && my < y + LADO;
        int color = p != null ? 0xFF000000 | p.calidad.color : sel ? 0xFF5A7088 : 0xFF2A3644;
        g.fill(x, y, x + LADO, y + LADO, color);
        g.fill(x + 1, y + 1, x + LADO - 1, y + LADO - 1, encima ? 0xFF1C2836 : 0xFF0C121C);
        if (sel) {
            int k = ticks / 6 % 2;
            for (int i = 0; i < 4; i++) {
                int ex = i % 2 == 0 ? x - 2 - k : x + LADO - 2 + k, ey = i < 2 ? y - 2 - k : y + LADO - 2 + k;
                g.fill(ex, i < 2 ? ey : ey + 3, ex + 4, (i < 2 ? ey : ey + 3) + 1, ROSA);
                g.fill(i % 2 == 0 ? ex : ex + 3, ey, (i % 2 == 0 ? ex : ex + 3) + 1, ey + 4, ROSA);
            }
        }
        if (p != null) {
            g.renderItem(ImplanteItem.con(p), x + 2, y + 2);
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            if (p.recarga > 0) {
                // tapado según lo que le falta
                float total = Math.max(1, p.implante.recarga(p.calidad) * 20);
                g.fill(x + 1, y + 1 + Math.round(18 * (1 - Math.min(1, p.recarga / total))), x + LADO - 1, y + LADO - 1, 0xA0101828);
            }
            g.fill(x + LADO - 5, y + LADO - 5, x + LADO - 2, y + LADO - 2, c.frito > 0 ? 0xFFFF3CBE : !p.encendido ? 0xFF5A6470 : c.energia() < p.implante.gasto(p.calidad) ? 0xFFFF4A3A : 0xFF4AFF9A);
            g.pose().popPose();
        } else
            g.drawCenteredString(font, "+", x + LADO / 2, y + LADO / 2 - 4, sel ? CLARO : 0xFF3A4A5C);
    }

    private static final int[] ANIMO = { 0xFF4AFF9A, 0xFFFFC84A, 0xFFFF7A3A, 0xFFFF2A4A };

    /** Arriba, lo que le queda de persona. Con un inhibidor puesto se ve en azul. */
    private void humanidad(GuiGraphics g, Cuerpo c) {
        int h = c.humanidad(), real = h >= 50 ? 0 : h >= 25 ? 1 : h >= 8 ? 2 : 3, color = c.inhibidor > 0 ? 0xFF5AA0FF : ANIMO[real], x = x0 + PX, w = 84;
        g.fill(x, y0 + 14, x + w, y0 + 17, 0xFF1A2430);
        g.fill(x, y0 + 14, x + Math.round(w * Mth.clamp(h / 100f, 0, 1)), y0 + 17, color);
        // las rayas donde cambia de estado
        for (int q : new int[] { 8, 25, 50 })
            g.fill(x + w * q / 100, y0 + 13, x + w * q / 100 + 1, y0 + 18, 0xFF0A0F16);
        String s = Math.max(0, h) + " %";
        pequeno(g, c.inhibidor > 0 ? "Inhibidor " + (c.inhibidor + 1199) / 1200 + " min" : real == 0 ? "Humanidad" : Cuerpo.ESTADOS[real], x, y0 + 6, color);
        pequeno(g, s, x + w - Math.round(font.width(s) * 0.75f), y0 + 6, CLARO);
    }

    private void barra(GuiGraphics g, int x, int y, int w, float parte, int color) {
        g.fill(x, y, x + w, y + 5, 0xFF1A2430);
        int lleno = Math.round(w * Mth.clamp(parte, 0, 1));
        g.fill(x, y, x + lleno, y + 5, color);
        g.fill(x, y, x + lleno, y + 1, 0x60FFFFFF);
        for (int i = 8; i < w; i += 8)
            g.fill(x + i, y, x + i + 1, y + 5, 0xFF0A0F16);
    }

    private void baterias(GuiGraphics g, Cuerpo c) {
        int cap = c.capacidad();
        pequeno(g, "Batería", x0 + 11, y0 + 177, GRIS);
        String s = cap == 0 ? "sin implantes" : Implante.miles(c.energia()) + " / " + Implante.miles(cap) + " FE";
        pequeno(g, s, x0 + 158 - Math.round(font.width(s) * 0.75f), y0 + 177, CLARO);
        barra(g, x0 + 11, y0 + 184, 147, cap == 0 ? 0 : c.energia() / (float) cap, c.energia() < cap / 5 ? 0xFFFF4A5A : CIAN);
        SillonBlockEntity e = sillon();
        if (e != null) {
            pequeno(g, "Energía del sillón", x0 + 11, y0 + 193, GRIS);
            s = Implante.miles(e.fe()) + " FE";
            pequeno(g, s, x0 + 158 - Math.round(font.width(s) * 0.75f), y0 + 193, CLARO);
            barra(g, x0 + 11, y0 + 200, 147, e.fe() / (float) SillonBlockEntity.CAPACIDAD, ROSA);
        } else
            pequeno(g, "Recarga: sillón o inyector", x0 + 11, y0 + 194, GRIS);
    }

    private void pequeno(GuiGraphics g, String s, int x, int y, int color) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(0.75f, 0.75f, 1);
        g.drawString(font, s, 0, 0, color, false);
        g.pose().popPose();
    }

    /** Texto pequeño que salta de línea. Devuelve dónde acaba. */
    private int parrafo(GuiGraphics g, String s, int x, int y, int w, int color) {
        for (FormattedCharSequence l : font.split(Component.literal(s), Math.round(w / 0.75f))) {
            g.pose().pushPose();
            g.pose().translate(x, y, 0);
            g.pose().scale(0.75f, 0.75f, 1);
            g.drawString(font, l, 0, 0, color, false);
            g.pose().popPose();
            y += 8;
        }
        return y;
    }

    /** A la derecha: lo que hay en el hueco elegido y lo que se le puede poner. */
    private void ficha(GuiGraphics g, Cuerpo c, int mx, int my) {
        int x = x0 + PX, y = y0 + 24;
        if (elegido == null) {
            parrafo(g, sillon != null ? "No llevas implantes en el inventario. Elige un hueco de tu cuerpo para verlo." : "Elige un hueco.", x, y, PW, GRIS);
            return;
        }
        // si hay una pieza elegida, se enseña esa; si no, la que lleva puesta
        ItemStack nueva = casilla >= 0 ? yo().getInventory().getItem(casilla) : ItemStack.EMPTY;
        Cuerpo.Puesto p = c.en(elegido);
        boolean esNueva = nueva.getItem() instanceof ImplanteItem && sillon != null;
        Implante i = esNueva ? ((ImplanteItem) nueva.getItem()).implante : p == null ? null : p.implante;
        Calidad q = esNueva ? ImplanteItem.calidad(nueva) : p == null ? Calidad.COMUN : p.calidad;
        pequeno(g, elegido.nombre + (esNueva ? ": pieza nueva" : ""), x, y, GRIS);
        y += 9;
        if (i == null) {
            g.drawString(font, "Vacío", x, y, 0xFF5A7088, false);
            parrafo(g, sillon != null ? "No llevas ninguna pieza para este hueco." : "Se rellena en un sillón de operaciones.", x, y + 13, PW, GRIS);
        } else {
            String nombre = Component.translatable(i.item().getDescriptionId()).getString();
            g.drawString(font, font.plainSubstrByWidth(nombre, PW), x, y, 0xFF000000 | q.color, false);
            y += 11;
            pequeno(g, q.nombre, x, y, 0xFF000000 | q.color);
            String coste = "-" + i.coste(q) + " humanidad";
            pequeno(g, coste, x + PW - Math.round(font.width(coste) * 0.75f), y, 0xFFB08AD8);
            y = parrafo(g, i.resumen, x, y + 9, PW, CLARO) + 1;
            for (String d : i.datos(q)) {
                g.fill(x, y + 2, x + 2, y + 4, CIAN);
                y = parrafo(g, d, x + 5, y, PW - 5, 0xFF8FD8E8);
            }
            String uso = i.uso();
            if (uso != null && sillon == null)
                parrafo(g, teclas(uso), x, y + 3, PW, 0xFFFFC86A);
        }
        if (sillon == null)
            return;
        pequeno(g, "En tu inventario", x, y0 + 121, GRIS);
        List<Integer> l = candidatos(elegido);
        for (int n = 0; n < 12; n++) {
            int sx = x + n % 6 * 39 / 2, sy = y0 + 130 + n / 6 * 19;
            boolean hay = n < l.size(), sel = hay && l.get(n) == casilla;
            ItemStack s = hay ? yo().getInventory().getItem(l.get(n)) : ItemStack.EMPTY;
            g.fill(sx, sy, sx + 18, sy + 18, sel ? ROSA : hay ? 0xFF000000 | ImplanteItem.calidad(s).color & 0x7F7F7F : 0xFF1C2632);
            g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF0C121C);
            if (hay)
                g.renderItem(s, sx + 1, sy + 1);
        }
    }

    /** Cambia %z, %v y las demás por las teclas que tenga puestas. */
    public static String teclas(String s) {
        return s.replace("%z", CromoTeclas.ZOOM.getTranslatedKeyMessage().getString()).replace("%v", CromoTeclas.CAMUFLAJE.getTranslatedKeyMessage().getString())
                .replace("%g", CromoTeclas.MISILES.getTranslatedKeyMessage().getString()).replace("%x", CromoTeclas.LENTO.getTranslatedKeyMessage().getString())
                .replace("%n", CromoTeclas.FURIA.getTranslatedKeyMessage().getString()).replace("%h", CromoTeclas.HACKEO.getTranslatedKeyMessage().getString());
    }
}
