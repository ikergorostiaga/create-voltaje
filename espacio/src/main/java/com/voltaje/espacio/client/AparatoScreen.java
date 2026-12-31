package com.voltaje.espacio.client;

import com.voltaje.espacio.AparatoBlockEntity;
import com.voltaje.espacio.EspacioItems;
import com.voltaje.espacio.europa.GeneradorHidrotermalBlockEntity;
import com.voltaje.espacio.gravedad.GeneradorGravedadBlockEntity;
import com.voltaje.espacio.helio.GeneradorHelioBlockEntity;
import com.voltaje.espacio.huerto.HuertoBlockEntity;
import com.voltaje.espacio.marte.TerraformadorBlockEntity;
import com.voltaje.espacio.oxigeno.GeneradorOxigenoBlockEntity;
import com.voltaje.espacio.portal.PortalEstelarBlockEntity;
import com.voltaje.espacio.red.Red;
import com.voltaje.espacio.venus.CabrestanteBlockEntity;
import com.voltaje.espacio.venus.CondensadorBlockEntity;
import com.voltaje.espacio.venus.CorazonCiudadBlockEntity;
import com.voltaje.espacio.venus.GondolaEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** La pantalla de las máquinas del espacio: su batería, lo que gastan o hacen, y los botones de cada una. */
public class AparatoScreen extends PantallaEspacial {

    private final BlockPos pos;

    private AparatoScreen(BlockPos pos, Component titulo) {
        super(titulo);
        this.pos = pos;
    }

    public static void abrir(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getBlockEntity(pos) instanceof PortalEstelarBlockEntity p)
            mc.setScreen(new PortalScreen(pos, p));
        else if (mc.level != null && mc.level.getBlockEntity(pos) instanceof AparatoBlockEntity a)
            mc.setScreen(new AparatoScreen(pos, Component.literal(a.nombre())));
    }

    private AparatoBlockEntity aparato() {
        return minecraft.level != null && minecraft.level.getBlockEntity(pos) instanceof AparatoBlockEntity a ? a : null;
    }

    @Override
    public void tick() {
        AparatoBlockEntity a = aparato();
        if (a == null || minecraft.player.distanceToSqr(pos.getCenter()) > 80)
            onClose();
    }

    @Override
    protected int alto() {
        return switch (aparato()) {
            case GeneradorOxigenoBlockEntity o -> 158;
            case HuertoBlockEntity h -> 150;
            case GeneradorGravedadBlockEntity g -> 152;
            case GeneradorHidrotermalBlockEntity h -> 104;
            case TerraformadorBlockEntity t -> 184;
            case CondensadorBlockEntity c -> 142;
            case CorazonCiudadBlockEntity c -> 112;
            case CabrestanteBlockEntity c -> 124;
            case null, default -> 132;
        };
    }

    @Override
    protected String estado() {
        AparatoBlockEntity a = aparato();
        return a == null ? "" : a.enMarcha() ? "En marcha" : a.parada() ? "Parado (redstone)" : "Parado";
    }

    @Override
    protected int colorEstado() {
        AparatoBlockEntity a = aparato();
        return a != null && a.enMarcha() ? VERDE : NARANJA;
    }

    @Override
    protected void dibujar(GuiGraphics g, int x, int y) {
        AparatoBlockEntity a = aparato();
        if (a == null)
            return;
        barra(g, x + 8, y + 24, W - 16, "Energía", num(a.fe()) + " FE", a.fe() / (float) a.capacidad(), 0xFFE8503A);
        switch (a) {
            case GeneradorOxigenoBlockEntity o -> oxigeno(g, x, y, o);
            case HuertoBlockEntity h -> huerto(g, x, y, h);
            case GeneradorGravedadBlockEntity v -> gravedad(g, x, y, v);
            case GeneradorHelioBlockEntity h -> helio(g, x, y, h);
            case GeneradorHidrotermalBlockEntity h -> hidrotermal(g, x, y, h);
            case TerraformadorBlockEntity t -> terraformador(g, x, y, t);
            case CondensadorBlockEntity c -> condensador(g, x, y, c);
            case CorazonCiudadBlockEntity c -> corazon(g, x, y, c);
            case CabrestanteBlockEntity c -> cabrestante(g, x, y, c);
            default -> {
            }
        }
    }

    private void oxigeno(GuiGraphics g, int x, int y, GeneradorOxigenoBlockEntity o) {
        barra(g, x + 8, y + 44, W - 16, "Agua", num(o.agua()) + " / " + num(GeneradorOxigenoBlockEntity.TANQUE) + " mB", o.agua() / (float) GeneradorOxigenoBlockEntity.TANQUE, 0xFF3C8CE8);
        ItemStack hielo = o.hielo();
        hueco(g, x + 8, y + 66, hielo);
        g.drawString(font, "Hielo en espera", x + 32, y + 66, GRIS, false);
        g.drawString(font, "Clic derecho con hielo o cubos", x + 32, y + 76, 0xFF6C7884, false);
        g.fill(x + 8, y + 91, x + W - 8, y + 92, 0xFF2C3846);
        String gasta = "Gasta " + o.gasto() + " FE/t";
        if (o.cerrada()) {
            int faltan = o.hacenFalta() - o.activos(), lleno = o.lleno();
            barra(g, x + 8, y + 97, W - 16, "Habitación", num(lleno) + " / " + num(o.volumen()) + " bloques", o.volumen() == 0 ? 0 : lleno / (float) o.volumen(),
                    faltan > 0 ? 0xFFFFB84A : 0xFF5FE08A);
            if (o.escape() > 0)
                g.drawString(font, "¡Se escapa el aire! Quedan " + o.escape() + " s", x + 8, y + 118, 0xFFFF5A4A, false);
            else {
                g.drawString(font, "Generadores: " + o.activos() + " de " + o.hacenFalta(), x + 8, y + 118, faltan > 0 ? 0xFFFFB84A : 0xFF6FE08A, false);
                g.drawString(font, gasta, x + W - 8 - font.width(gasta), y + 118, GRIS, false);
            }
        } else {
            radio(g, x + 8, y + 97, o.radio(), 1);
            g.drawString(font, gasta, x + 116, y + 101, GRIS, false);
            g.drawString(font, o.fuera() ? "Al aire libre: solo hace una burbuja" : o.fuga() == null ? "Sin cerrar, o demasiado grande" : "Se escapa por X " + o.fuga().getX() + "  Y " + o.fuga().getY() + "  Z " + o.fuga().getZ(),
                    x + 8, y + 118, o.fuera() ? GRIS : 0xFFFFB84A, false);
        }
        if (boton(g, x + 8, y + 134, W - 16, (o.cerrada() ? "Dónde acaba el aire: " : "Burbuja: ") + (o.visible() ? "se ve" : "no se ve"), false, CIAN))
            mandar(0, o.visible() ? 0 : 1);
    }

    private void gravedad(GuiGraphics g, int x, int y, GeneradorGravedadBlockEntity v) {
        g.drawString(font, "Gravedad", x + 8, y + 46, GRIS, false);
        var modos = GeneradorGravedadBlockEntity.Modo.values();
        int w = (W - 16 - 6) / 4;
        for (int i = 0; i < modos.length; i++)
            if (boton(g, x + 8 + i * (w + 2), y + 57, w, modos[i].nombre, v.modo() == modos[i], 0xFF000000 | modos[i].color))
                mandar(0, i);
        if (boton(g, x + 8, y + 78, W - 16, v.porHabitacion() ? "Llena la habitación si está cerrada" : "Siempre hace una esfera", false, CIAN))
            mandar(2, v.porHabitacion() ? 0 : 1);
        String gasta = "Gasta " + v.gasto() + " FE/t";
        if (v.enSala()) {
            g.drawString(font, "Habitación: " + num(v.volumen()) + " bloques", x + 8, y + 104, VERDE, false);
            g.drawString(font, gasta, x + W - 8 - font.width(gasta), y + 104, GRIS, false);
        } else {
            radio(g, x + 8, y + 100, v.radio(), 1);
            g.drawString(font, gasta, x + 116, y + 104, GRIS, false);
        }
        String t = switch (v.modo()) {
            case NORMAL -> "Como en la Tierra";
            case LUNAR -> "Saltos de seis bloques";
            case CERO -> "Flotas: salta y agáchate para moverte";
            case PESADA -> "Cuesta saltar, y las caídas duelen más";
        };
        g.drawString(font, t, x + 8, y + 128, 0xFF000000 | v.modo().color, false);
    }

    private void helio(GuiGraphics g, int x, int y, GeneradorHelioBlockEntity h) {
        barra(g, x + 8, y + 44, W - 16, "Cristal de ahora", h.queda() + "%", h.queda() / 100f, 0xFF5AE0E8);
        hueco(g, x + 8, y + 66, new ItemStack(EspacioItems.HELIO3.get(), h.cristales()));
        g.drawString(font, "Cristales de helio-3", x + 32, y + 66, GRIS, false);
        g.drawString(font, "Clic derecho con ellos, o una tolva", x + 32, y + 76, 0xFF6C7884, false);
        g.drawString(font, h.enMarcha() ? "Genera " + num(GeneradorHelioBlockEntity.FE) + " FE/t" : "Sin cristales, o la batería está llena", x + 8, y + 94, h.enMarcha() ? 0xFF6FE08A : 0xFFFFB84A, false);
        g.drawString(font, "Cada cristal: " + num(GeneradorHelioBlockEntity.FE * GeneradorHelioBlockEntity.DURA) + " FE", x + 8, y + 108, GRIS, false);
    }

    private void hidrotermal(GuiGraphics g, int x, int y, GeneradorHidrotermalBlockEntity h) {
        boolean sitio = h.enFumarola(), agua = h.conAgua();
        g.drawString(font, sitio ? "Encima de una fumarola" : "Tiene que ir encima de una fumarola", x + 8, y + 46, sitio ? VERDE : NARANJA, false);
        g.drawString(font, agua ? "Rodeado de agua fría" : "En seco da la cuarta parte: ponle agua al lado", x + 8, y + 60, agua ? VERDE : NARANJA, false);
        g.drawString(font, h.enMarcha() ? "Genera " + num(h.da()) + " FE/t" : sitio && !h.parada() ? "La batería está llena" : "No genera nada", x + 8, y + 80, h.enMarcha() ? 0xFFFFFFFF : GRIS, false);
    }

    private void terraformador(GuiGraphics g, int x, int y, TerraformadorBlockEntity t) {
        barra(g, x + 8, y + 42, W - 16, "Agua", num(t.agua()) + " mB", t.agua() / (float) TerraformadorBlockEntity.TANQUE, 0xFF3C8CE8);
        barra(g, x + 8, y + 60, W - 16, "Plantas trituradas", num(t.bio()), t.bio() / (float) TerraformadorBlockEntity.BIOMASA, 0xFF8AC24A);
        for (int i = 0; i < 3; i++)
            hueco(g, x + 8 + i * 20, y + 80, t.espera(i));
        g.drawString(font, "Hielo, hojas, semillas,", x + 72, y + 80, GRIS, false);
        g.drawString(font, "comida... a mano o con tolva", x + 72, y + 90, 0xFF6C7884, false);
        g.fill(x + 8, y + 103, x + W - 8, y + 104, 0xFF2C3846);
        barra(g, x + 8, y + 109, W - 16, "Zona verde", t.radio() + " de " + t.tope() + " bloques", t.hecho(), 0xFF5FD25D);
        boolean bien = t.crece() || t.acabado() && t.enMarcha();
        g.drawString(font, t.que(), x + 8, y + 128, bien ? VERDE : NARANJA, false);
        String gasta = num(TerraformadorBlockEntity.AIRE + (t.crece() ? TerraformadorBlockEntity.FE / 4 : 0)) + " FE/t";
        if (bien)
            g.drawString(font, gasta, x + W - 8 - font.width(gasta), y + 128, GRIS, false);
        if (boton(g, x + 8, y + 142, 16, "-", false, CIAN))
            mandar(0, t.tope() - 4);
        g.fill(x + 26, y + 142, x + 90, y + 158, OSCURO);
        String r = "Hasta " + t.tope();
        g.drawString(font, r, x + 58 - font.width(r) / 2, y + 146, 0xFFFFFFFF, false);
        if (boton(g, x + 92, y + 142, 16, "+", false, CIAN))
            mandar(0, t.tope() + 4);
        if (boton(g, x + 112, y + 142, 43, "Lagos", t.lagos(), 0xFF3C8CE8))
            mandar(1, t.lagos() ? 0 : 1);
        if (boton(g, x + 159, y + 142, 43, "Árboles", t.arboles(), VERDE))
            mandar(2, t.arboles() ? 0 : 1);
        g.drawString(font, "Dentro hay aire mientras tenga energía", x + 8, y + 166, GRIS, false);
    }

    private void huerto(GuiGraphics g, int x, int y, HuertoBlockEntity h) {
        ItemStack semilla = h.semilla();
        hueco(g, x + 8, y + 46, semilla);
        if (semilla.isEmpty()) {
            g.drawString(font, "Sin plantar", x + 34, y + 47, NARANJA, false);
            g.drawString(font, "Clic derecho con semillas", x + 34, y + 57, 0xFF6C7884, false);
        } else
            barra(g, x + 34, y + 46, W - 42, "Crece", h.madura() ? "Lista" : Math.round(h.crecido() * 100) + "%", h.crecido(), 0xFF5FD25D);
        g.drawString(font, "Cosecha", x + 8, y + 74, GRIS, false);
        for (int i = 0; i < HuertoBlockEntity.HUECOS; i++)
            hueco(g, x + 54 + i * 22, y + 68, h.cosecha(i));
        if (boton(g, x + 8, y + 93, W - 16, "Recoger la cosecha", false, VERDE))
            mandar(0, 0);
        boolean aire = h.enMarcha() && h.cerrada();
        g.drawString(font, aire ? "Da aire a " + h.celdas().size() + " bloques" : h.cerrada() ? "Con una planta da aire" : "Sin habitación cerrada no da aire", x + 8, y + 116, aire ? VERDE : GRIS, false);
        g.drawString(font, "Gasta " + HuertoBlockEntity.GASTO + " FE/t, y nada de agua", x + 8, y + 130, GRIS, false);
    }

    private void condensador(GuiGraphics g, int x, int y, CondensadorBlockEntity c) {
        barra(g, x + 8, y + 44, W - 16, "Agua", num(c.agua()) + " / " + num(CondensadorBlockEntity.TANQUE) + " mB", c.agua() / (float) CondensadorBlockEntity.TANQUE, 0xFF3C8CE8);
        for (int i = 0; i < CondensadorBlockEntity.HUECOS; i++)
            hueco(g, x + 8 + i * 20, y + 66, c.cosa(i));
        if (boton(g, x + 76, y + 66, W - 84, "Recoger", false, VERDE))
            mandar(0, 0);
        boolean bien = c.nubes() > 0 && c.alAire();
        int fila = y + 92;
        for (var linea : font.split(Component.literal(c.que()), W - 16)) {
            g.drawString(font, linea, x + 8, fila, bien ? VERDE : NARANJA, false);
            fila += 10;
        }
        g.drawString(font, "Gasta " + CondensadorBlockEntity.GASTO + " FE/t", x + 8, y + 124, GRIS, false);
    }

    private void corazon(GuiGraphics g, int x, int y, CorazonCiudadBlockEntity c) {
        g.drawString(font, "Burbuja de aire fresco", x + 8, y + 46, GRIS, false);
        if (c.propio()) {
            g.drawString(font, "Radio: " + c.radio() + " bloques", x + 8, y + 62, 0xFFFFFFFF, false);
            g.drawString(font, "El de la ciudad va solo", x + 8, y + 84, VERDE, false);
            return;
        }
        if (boton(g, x + 8, y + 58, 16, "-", false, CIAN))
            mandar(0, c.radio() - 4);
        g.fill(x + 26, y + 58, x + 90, y + 74, OSCURO);
        String s = "Radio: " + c.radio();
        g.drawString(font, s, x + 58 - font.width(s) / 2, y + 62, 0xFFFFFFFF, false);
        if (boton(g, x + 92, y + 58, 16, "+", false, CIAN))
            mandar(0, c.radio() + 4);
        g.drawString(font, "Gasta " + num(c.gasto()) + " FE/t", x + 8, y + 84, GRIS, false);
        g.drawString(font, "Dentro se respira y no hace calor", x + 8, y + 96, 0xFF6C7884, false);
    }

    private void cabrestante(GuiGraphics g, int x, int y, CabrestanteBlockEntity c) {
        GondolaEntity q = c.gondola();
        if (q == null) {
            g.drawString(font, "Sin góndola", x + 8, y + 46, NARANJA, false);
            g.drawString(font, "Ponlo en un borde: delante tiene", x + 8, y + 62, GRIS, false);
            g.drawString(font, "que haber una buena caída", x + 8, y + 72, GRIS, false);
            return;
        }
        double arriba = c.arriba(), abajo = Math.min(arriba, q.fondo()), falta = arriba - abajo < 1 ? 1 : (q.getY() - abajo) / (arriba - abajo);
        g.drawString(font, "Cable: " + c.distancia() + " bloques", x + 8, y + 46, GRIS, false);
        String s = q.viaje() == GondolaEntity.BAJA ? "Bajando" : q.viaje() == GondolaEntity.SUBE ? "Subiendo" : falta > 0.99 ? "Arriba" : falta < 0.01 ? "Abajo" : "Parada";
        g.drawString(font, s, x + W - 8 - font.width(s), y + 46, 0xFFFFFFFF, false);
        g.fill(x + 8, y + 62, x + W - 8, y + 66, 0xFF26343E);
        int aqui = x + 11 + (int) ((W - 22) * Math.clamp(falta, 0, 1));
        g.fill(aqui - 3, y + 59, aqui + 3, y + 69, 0xFFFFC83C);
        int w = (W - 16 - 8) / 3;
        if (boton(g, x + 8, y + 78, w, "Bajar", q.viaje() == GondolaEntity.BAJA, NARANJA))
            mandar(0, GondolaEntity.BAJA);
        if (boton(g, x + 12 + w, y + 78, w, "Parar", false, CIAN))
            mandar(0, GondolaEntity.PARADA);
        if (boton(g, x + 16 + w * 2, y + 78, w, "Subir", q.viaje() == GondolaEntity.SUBE, VERDE))
            mandar(0, GondolaEntity.SUBE);
        g.drawString(font, c.propia() ? "El de la ciudad va solo" : "Gasta " + CabrestanteBlockEntity.GASTO + " FE/t mientras se mueve", x + 8, y + 102, GRIS, false);
    }

    private void mandar(int campo, int valor) {
        pulsar();
        PacketDistributor.sendToServer(new Red.Ajuste(pos, campo, valor));
    }

    /** Los botones de menos y más con el radio en medio. */
    private void radio(GuiGraphics g, int x, int y, int radio, int campo) {
        if (boton(g, x, y, 16, "-", false, CIAN))
            mandar(campo, radio - 1);
        g.fill(x + 18, y, x + 82, y + 16, OSCURO);
        String s = "Radio: " + radio;
        g.drawString(font, s, x + 50 - font.width(s) / 2, y + 4, 0xFFFFFFFF, false);
        if (boton(g, x + 84, y, 16, "+", false, CIAN))
            mandar(campo, radio + 1);
    }
}
