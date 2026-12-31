package com.voltaje.feria.client;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.feria.FeriaItems;
import com.voltaje.feria.VoltajeFeria;
import com.voltaje.feria.montana.EstacionBlockEntity;
import com.voltaje.feria.montana.Ficha;
import com.voltaje.feria.montana.Modelo;
import com.voltaje.feria.montana.Motor;
import com.voltaje.feria.montana.Pieza;
import com.voltaje.feria.montana.Tramo;
import com.voltaje.feria.montana.Tren;
import com.voltaje.feria.montana.VagonEntity;
import com.voltaje.feria.montana.Via;
import com.voltaje.feria.red.Red;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * El constructor de montañas rusas: se ve la montaña desde fuera, con la siguiente pieza en transparente, y se va poniendo una detrás de otra.
 * Arrastrando se da la vuelta alrededor, y con la rueda se acerca. También se eligen los colores, el tren y las montañas ya hechas.
 */
public class ConstructorScreen extends PantallaFeria {

    private static final ResourceLocation ICONOS = VoltajeFeria.rl("textures/gui/piezas.png");
    private static final int IZQ = 112, DER = 106;
    private static final int VIA = 0, TREN = 1, MODELOS = 2;
    /** Las piezas, en el orden de los botones. */
    private static final Pieza[] PIEZAS = { Pieza.IZQUIERDA, Pieza.RECTA, Pieza.DERECHA, Pieza.SUAVE_IZQUIERDA, Pieza.SUBE, Pieza.SUAVE_DERECHA, Pieza.LOOPING, Pieza.BAJA, Pieza.SACACORCHOS };
    private static final String[] TECLAS = { "A", "W", "D", "Q", "R", "E", "Z", "F", "X" };

    private final BlockPos pos;
    private int pestana = VIA, ticks = 0;
    private Motor motor = Motor.NADA;
    private boolean excavar = false, seguro = false;
    /** La pieza o la montaña que se enseña en transparente. */
    private Pieza pieza = Pieza.RECTA;
    @Nullable
    private Modelo modelo;
    @Nullable
    private Via fantasma;
    private int desde = 1;
    private String pega, clave = "";
    private EditBox nombre;

    // la cámara: da vueltas alrededor de la punta de la vía
    @Nullable
    private Display.ItemDisplay ojo;
    private CameraType vistaAntes = CameraType.FIRST_PERSON;
    private float yaw, pitch = 24, lejos = 22, lejosYa = 22;
    @Nullable
    private Vec3 foco;
    private long ultimo = 0;
    // la vista previa: un paseo de mentira en el primer vagón
    @Nullable
    private Tren previa;
    private double previaAntes;
    private int quieto = 0;

    private ConstructorScreen(BlockPos pos) {
        super(Component.literal("Montaña rusa"));
        this.pos = pos;
    }

    public static void abrir(BlockPos pos) {
        Minecraft.getInstance().setScreen(new ConstructorScreen(pos));
    }

    @Nullable
    private EstacionBlockEntity estacion() {
        return minecraft != null && minecraft.level != null && minecraft.level.getBlockEntity(pos) instanceof EstacionBlockEntity e ? e : null;
    }

    @Override
    protected void init() {
        EstacionBlockEntity e = estacion();
        if (e == null)
            return;
        nombre = new EditBox(font, 8, 38, IZQ - 8, 14, Component.literal("Nombre"));
        nombre.setMaxLength(24);
        nombre.setValue(e.nombre());
        nombre.setResponder(n -> PacketDistributor.sendToServer(new Red.Nombre(pos, n)));
        nombre.visible = pestana == TREN;
        addRenderableWidget(nombre);
        if (ojo == null) {
            vistaAntes = minecraft.options.getCameraType();
            minecraft.options.setCameraType(CameraType.FIRST_PERSON);
            ojo = new Display.ItemDisplay(EntityType.ITEM_DISPLAY, minecraft.level);
            yaw = e.giro() + 40;
            foco = objetivo(e);
            colocar(1);
            minecraft.setCameraEntity(ojo);
        }
    }

    @Override
    public void removed() {
        super.removed();
        minecraft.options.setCameraType(vistaAntes);
        if (minecraft.player != null)
            minecraft.setCameraEntity(minecraft.player);
        ojo = null;
    }

    // ------------------------------------------------------------------ la cámara

    /** Lo que se mira: la punta de la vía mientras se construye, y la montaña entera en lo demás. */
    private Vec3 objetivo(EstacionBlockEntity e) {
        Via v = e.via();
        if (pestana == VIA && !v.cerrada)
            return v.fin.p().add(e.origen());
        Vec3 a = Vec3.ZERO, b = Vec3.ZERO;
        if (pestana == MODELOS && fantasma != null)
            v = fantasma;
        for (int i = 0; i < v.puntos(); i += 8) {
            Vec3 p = v.punto(i).p();
            a = new Vec3(Math.min(a.x, p.x), Math.min(a.y, p.y), Math.min(a.z, p.z));
            b = new Vec3(Math.max(b.x, p.x), Math.max(b.y, p.y), Math.max(b.z, p.z));
        }
        return a.add(b).scale(0.5).add(e.origen());
    }

    private void colocar(float pt) {
        EstacionBlockEntity e = estacion();
        if (e == null || ojo == null)
            return;
        long t = System.nanoTime();
        float dt = Mth.clamp((t - ultimo) / 1e9f, 0, 0.1f), k = 1 - (float) Math.exp(-dt * 7);
        ultimo = t;
        Vec3 v;
        float y = yaw, p = pitch;
        if (previa != null) {
            Via.Punto q = enPrevia(e, pt);
            v = q.en(0.36, VagonEntity.ASIENTO + VagonEntity.OJOS, -0.12).add(e.origen());
        } else {
            Vec3 o = objetivo(e);
            foco = foco == null ? o : foco.lerp(o, k);
            lejosYa += (lejos - lejosYa) * k;
            v = foco.subtract(Vec3.directionFromRotation(p, y).scale(lejosYa));
        }
        ojo.setPos(v.x, v.y, v.z);
        ojo.xo = ojo.xOld = v.x;
        ojo.yo = ojo.yOld = v.y;
        ojo.zo = ojo.zOld = v.z;
        ojo.setYRot(y);
        ojo.setXRot(p);
        ojo.yRotO = y;
        ojo.xRotO = p;
    }

    private Via.Punto enPrevia(EstacionBlockEntity e, float pt) {
        return e.via().en(Mth.lerp(pt, previaAntes, previa.s) - 1);
    }

    private static Quaternionf pose(Via.Punto p) {
        Quaternionf q = new Quaternionf();
        VagonEntity.mirar(p, q);
        return q;
    }

    /** En la vista previa la cámara va como el vagón. */
    boolean mirando(ViewportEvent.ComputeCameraAngles event, float pt) {
        EstacionBlockEntity e = estacion();
        if (previa != null && e != null)
            MontanaCliente.poner(event, pose(enPrevia(e, pt)), 0, 8);
        return true;
    }

    // ------------------------------------------------------------------ cada tick

    @Override
    public void tick() {
        super.tick();
        ticks++;
        EstacionBlockEntity e = estacion();
        if (e == null || minecraft.player == null || minecraft.player.isDeadOrDying() || minecraft.player.hurtTime > 0 || minecraft.player.distanceToSqr(pos.getCenter()) > 90) {
            onClose();
            return;
        }
        repasar(e);
        if (previa == null)
            return;
        previaAntes = previa.s;
        previa.tick(e.via(), true);
        quieto = Math.abs(previa.v) < 0.012 ? quieto + 1 : 0;
        if (previa.estado == Tren.EMBARCA || quieto > 60 || previa.s < Tren.PARADA - 0.5 || !e.cerrada() && previa.s >= e.via().largo() - 0.4)
            previa = null;
    }

    /** Si la montaña elegida es la que ya está montada. */
    private boolean yaEsta(EstacionBlockEntity e) {
        return modelo != null && e.tramos().equals(modelo.tramos());
    }

    /** Calcula otra vez lo transparente si ha cambiado algo, o cada medio segundo por si han cambiado los bloques de alrededor. */
    private void repasar(EstacionBlockEntity e) {
        String c = pestana + "/" + e.version() + "/" + pieza + motor + modelo + excavar;
        if (c.equals(clave) && ticks % 10 != 0)
            return;
        clave = c;
        fantasma = null;
        pega = null;
        if (pestana == MODELOS && modelo != null && !yaEsta(e)) {
            fantasma = new Via(e.giro(), modelo.tramos());
            desde = 1;
            pega = e.pega(fantasma, 1, excavar);
            if (pega == null && !infinito() && tengo() + puestos(e) < modelo.cuesta())
                pega = "Hacen falta " + modelo.cuesta() + " tramos de vía";
        } else if (pestana == VIA && !e.cerrada()) {
            Tramo t = new Tramo(pieza, motor);
            pega = e.pega(t, excavar);
            if (Via.cabe(e.via().fin, pieza)) {
                List<Tramo> l = new ArrayList<>(e.tramos());
                l.add(t);
                fantasma = new Via(e.giro(), l);
                desde = l.size();
            }
            if (pega == null && !infinito() && tengo() < pieza.cuesta)
                pega = "Te faltan tramos de vía (cuesta " + pieza.cuesta + ")";
        }
    }

    private static int puestos(EstacionBlockEntity e) {
        return e.tramos().stream().mapToInt(t -> t.pieza().cuesta).sum();
    }

    private boolean infinito() {
        return minecraft.player.hasInfiniteMaterials();
    }

    private int tengo() {
        return minecraft.player.getInventory().countItem(FeriaItems.TRAMO.get());
    }

    private void obra(int que, int valor) {
        PacketDistributor.sendToServer(new Red.Obra(pos, que, valor, excavar));
    }

    private void ajuste(int campo, int valor) {
        PacketDistributor.sendToServer(new Red.Ajuste(pos, campo, valor));
    }

    private void poner(Pieza p) {
        pieza = p;
        obra(EstacionBlockEntity.PONER, new Tramo(p, motor).numero());
    }

    // ------------------------------------------------------------------ lo que se dibuja en el mundo

    void mundo(RenderLevelStageEvent event) {
        EstacionBlockEntity e = estacion();
        if (e == null)
            return;
        Vec3 cam = event.getCamera().getPosition(), o = e.origen();
        PoseStack ms = event.getPoseStack();
        MultiBufferSource.BufferSource b = minecraft.renderBuffers().bufferSource();
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false), t = ticks + pt;
        ms.pushPose();
        ms.translate(o.x - cam.x, o.y - cam.y, o.z - cam.z);
        if (previa != null) {
            Via.Punto q = enPrevia(e, pt);
            ms.pushPose();
            ms.translate(q.p().x, q.p().y, q.p().z);
            VagonRenderer.dibujar(ms, b, LightTexture.FULL_BRIGHT, pose(q), true, FeriaPartials.tinte(e.colorTren), 1);
            ms.popPose();
        } else {
            if (fantasma != null) {
                int color = pega == null ? 0x7CF0A0 : 0xFF6A5A;
                float a = 0.5f + 0.18f * Mth.sin(t * 0.25f);
                RenderType tipo = RenderType.entityTranslucentCull(MontanaCliente.VIA);
                new MallaVia(b.getBuffer(tipo), ms.last().pose(), null, o, a, true).via(fantasma, fantasma.empieza[desde], fantasma.puntos() - 1, color, color, false);
                b.endBatch(tipo);
            }
            // la flecha de la punta
            if (pestana == VIA && !e.cerrada()) {
                Via.Punto p = e.via().punto(e.via().puntos() - 1);
                RenderType tipo = RenderType.entityCutout(MontanaCliente.VIA);
                MallaVia m = new MallaVia(b.getBuffer(tipo), ms.last().pose(), null, o, 1, true).con(0xFFE060, LightTexture.FULL_BRIGHT);
                double va = 0.5 + 0.35 * Mth.sin(t * 0.2f);
                for (int k = -1; k <= 1; k += 2)
                    m.viga(p.en(0, 1.5, va + 0.9), p.en(k * 0.7, 1.5, va), 0.08f, MallaVia.LISO);
                b.endBatch(tipo);
            }
            // donde se queda el tren
            Ficha f = e.ficha();
            if (!f.llega() && e.tramos().size() > 0) {
                Vec3 p = e.via().en(f.donde()).en(0, 0.8, 0);
                ms.pushPose();
                ms.translate(p.x, p.y, p.z);
                var vc = b.getBuffer(Luz.BRILLO);
                Luz.cruz(vc, ms.last().pose(), 1.4f + 0.3f * Mth.sin(t * 0.3f), 1, 0.15f, 0.1f, 1);
                Luz.cruz(vc, ms.last().pose(), 0.6f, 1, 0.5f, 0.4f, 1);
                ms.popPose();
                b.endBatch(Luz.BRILLO);
            }
        }
        ms.popPose();
        b.endBatch();
    }

    // ------------------------------------------------------------------ la pantalla

    @Override
    protected String estado() {
        return "";
    }

    @Override
    protected int colorEstado() {
        return GRIS;
    }

    @Override
    protected void dibujar(GuiGraphics g, int x, int y) {
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        // detrás se ve el mundo: solo se ponen los paneles
        if (previa != null)
            return;
        panel(g, 4, 4, IZQ, height - 34);
        panel(g, width - DER - 4, 4, DER, 178);
    }

    private static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0xFF20262D);
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, ACERO);
        g.fill(x, y, x + w + 1, y + h + 1, SOMBRA);
        g.fill(x, y, x + w, y + h, 0xE8141A22);
        g.fill(x, y + 15, x + w, y + 16, LINEA);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        EstacionBlockEntity e = estacion();
        if (e == null)
            return;
        this.mx = mx;
        this.my = my;
        nombre.visible = pestana == TREN && previa == null;
        renderBackground(g, mx, my, pt);
        for (var r : renderables)
            r.render(g, mx, my, pt);
        if (previa != null) {
            String s = "Vista previa: " + Ficha.kmh(previa.v) + " km/h   ·   clic para salir";
            g.fill(width / 2 - font.width(s) / 2 - 6, height - 26, width / 2 + font.width(s) / 2 + 6, height - 10, 0xB0101620);
            g.drawCenteredString(font, s, width / 2, height - 22, 0xFFFFFFFF);
            if (clic)
                previa = null;
            clic = false;
            return;
        }
        String[] nombres = { "Vía", "Tren", "Modelos" };
        int[] ancho = { 30, 34, 48 };
        for (int i = 0, x = 4; i < 3; x += ancho[i], i++) {
            boolean sobre = mx >= x && mx < x + ancho[i] && my >= 4 && my < 19;
            if (i == pestana)
                g.fill(x, 4, x + ancho[i], 19, 0xFF3A2A3C);
            g.drawCenteredString(font, nombres[i], x + ancho[i] / 2, 8, i == pestana ? LINEA : sobre ? 0xFFFFFFFF : GRIS);
            if (sobre && clic) {
                pulsar();
                pestana = i;
                seguro = false;
                if (i == MODELOS && modelo == null)
                    modelo = Modelo.ORUGA;
                clave = "";
            }
        }
        switch (pestana) {
            case VIA -> via(g, e);
            case TREN -> tren(g, e);
            default -> modelos(g, e);
        }
        ficha(g, e);
        abajo(g, e);
        clic = false;
    }

    /** Un botón con dibujo. Dice si el ratón está encima; el clic lo mira quien lo pone. */
    private boolean icono(GuiGraphics g, int x, int y, int w, int h, int n, boolean puesto, boolean vale, int color, @Nullable String tecla) {
        boolean sobre = mx >= x && mx < x + w && my >= y && my < y + h;
        g.fill(x, y, x + w, y + h, puesto ? color : sobre && vale ? ACERO : SOMBRA);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, puesto ? 0xFF2A3A48 : sobre && vale ? 0xFF34424F : 0xFF1C2530);
        if (!vale)
            g.setColor(0.35f, 0.35f, 0.4f, 1);
        g.blit(ICONOS, x + (w - 16) / 2, y + (h - 16) / 2, n % 8 * 16, n / 8 * 16, 16, 16, 128, 64);
        g.setColor(1, 1, 1, 1);
        if (tecla != null) {
            g.pose().pushPose();
            g.pose().translate(x + w - 5, y + h - 6, 0);
            g.pose().scale(0.5f, 0.5f, 1);
            g.drawString(font, tecla, 0, 0, 0xFF7C8894, false);
            g.pose().popPose();
        }
        return sobre;
    }

    private void via(GuiGraphics g, EstacionBlockEntity e) {
        for (int i = 0; i < 9; i++) {
            Pieza p = PIEZAS[i];
            boolean vale = !e.cerrada() && Via.cabe(e.via().fin, p);
            if (icono(g, 8 + i % 3 * 35, 24 + i / 3 * 25, 34, 24, p.ordinal(), pieza == p && !e.cerrada(), vale, VERDE, TECLAS[i]) && vale) {
                pieza = p;
                if (clic) {
                    pulsar();
                    poner(p);
                }
            }
        }
        g.drawString(font, motor.nombre, 8, 102, motor.color, false);
        for (Motor m : Motor.values())
            if (icono(g, 8 + m.ordinal() * 26, 113, 25, 20, 10 + m.ordinal(), motor == m, true, m.color, null) && clic) {
                pulsar();
                motor = m;
            }
        boolean hay = !e.tramos().isEmpty();
        if (boton(g, 8, 138, 51, "Deshacer", false, ROJO) && hay) {
            pulsar();
            obra(EstacionBlockEntity.QUITAR, 0);
        }
        if (boton(g, 61, 138, 51, "Excavar", excavar, NARANJA)) {
            pulsar();
            excavar = !excavar;
        }
        boolean cierra = hay && !e.cerrada();
        if (mx >= 8 && mx < 112 && my >= 156 && my < 172 && cierra)
            pieza = Pieza.CIERRE;
        if (boton(g, 8, 156, 104, e.cerrada() ? "Circuito cerrado" : "Cerrar circuito", cierra, VERDE) && cierra) {
            pulsar();
            poner(Pieza.CIERRE);
        }
        // vaciar pide un segundo clic
        if (hay && boton(g, 8, 174, 104, seguro ? "¿Seguro? Otra vez" : "Quitar todo", seguro, ROJO)) {
            pulsar();
            if (seguro)
                obra(EstacionBlockEntity.VACIAR, 0);
            seguro = !seguro;
        }
    }

    private void tren(GuiGraphics g, EstacionBlockEntity e) {
        g.drawString(font, "Nombre", 8, 26, GRIS, false);
        g.drawString(font, "Vagones", 8, 62, GRIS, false);
        if (boton(g, 58, 58, 16, "-", false, VERDE) && e.vagones() > 1) {
            pulsar();
            ajuste(EstacionBlockEntity.VAGONES, e.vagones() - 1);
        }
        g.drawCenteredString(font, String.valueOf(e.vagones()), 85, 62, 0xFFFFFFFF);
        if (boton(g, 96, 58, 16, "+", false, VERDE) && e.vagones() < EstacionBlockEntity.MAX_VAGONES) {
            pulsar();
            ajuste(EstacionBlockEntity.VAGONES, e.vagones() + 1);
        }
        colores(g, "Color de la vía", 80, e.colorVia, EstacionBlockEntity.VIA);
        colores(g, "De los apoyos", 120, e.colorApoyos, EstacionBlockEntity.APOYOS);
        colores(g, "Del tren", 160, e.colorTren, EstacionBlockEntity.TREN);
    }

    private void colores(GuiGraphics g, String que, int y, int tiene, int campo) {
        g.drawString(font, que, 8, y, GRIS, false);
        for (int i = 0; i < 16; i++) {
            int x = 8 + i % 8 * 13, yy = y + 11 + i / 8 * 13;
            boolean sobre = mx >= x && mx < x + 12 && my >= yy && my < yy + 12;
            g.fill(x, yy, x + 12, yy + 12, i == tiene ? 0xFFFFFFFF : sobre ? ACERO : OSCURO);
            g.fill(x + 1, yy + 1, x + 11, yy + 11, 0xFF000000 | FeriaPartials.tinte(i));
            if (sobre && clic) {
                pulsar();
                ajuste(campo, i);
            }
        }
    }

    private void modelos(GuiGraphics g, EstacionBlockEntity e) {
        int y = 24;
        for (Modelo m : Modelo.values()) {
            boolean sobre = mx >= 8 && mx < 112 && my >= y && my < y + 44, este = m == modelo;
            g.fill(8, y, 112, y + 44, este ? m.color : sobre ? ACERO : SOMBRA);
            g.fill(9, y + 1, 111, y + 43, este ? 0xFF2A3A48 : 0xFF1C2530);
            g.fill(9, y + 1, 12, y + 43, m.color);
            g.drawString(font, m.nombre, 16, y + 4, 0xFFFFFFFF, false);
            List<FormattedCharSequence> l = font.split(Component.literal(m.texto), 92);
            for (int i = 0; i < Math.min(2, l.size()); i++)
                g.drawString(font, l.get(i), 16, y + 14 + i * 9, GRIS, false);
            g.drawString(font, m.cuesta() + " tramos", 16, y + 33, NARANJA, false);
            if (sobre && clic) {
                pulsar();
                modelo = m;
                seguro = false;
            }
            y += 47;
        }
        if (boton(g, 8, y + 1, 51, "Excavar", excavar, NARANJA)) {
            pulsar();
            excavar = !excavar;
        }
        boolean borra = !e.tramos().isEmpty();
        if (boton(g, 61, y + 1, 51, seguro ? "¿Seguro?" : "Montar", seguro || pega == null && !yaEsta(e), seguro ? ROJO : VERDE) && modelo != null && !yaEsta(e)) {
            pulsar();
            // si ya hay una vía puesta, se va a cambiar por esta: se pregunta una vez
            if (borra && !seguro)
                seguro = true;
            else {
                obra(EstacionBlockEntity.MODELO, modelo.ordinal());
                seguro = false;
            }
        }
    }

    /** A la derecha: lo que da de sí la montaña. */
    private void ficha(GuiGraphics g, EstacionBlockEntity e) {
        int x = width - DER - 4, w = DER;
        Ficha f = e.ficha();
        g.drawString(font, font.plainSubstrByWidth(e.nombre(), w - 8), x + 4, 8, 0xFFFFFFFF, false);
        barra(g, x + 4, 24, w - 8, "Emoción", String.format("%.1f", f.emocion()).replace('.', ','), f.emocion() / 10, LINEA);
        barra(g, x + 4, 43, w - 8, "Mareo", String.format("%.1f", f.mareo()).replace('.', ','), f.mareo() / 10, f.mareo() > 5 ? ROJO : VERDE);
        String[] n = { "Velocidad", "Caída", "Fuerza", "Boca abajo", "Largo" };
        String[] v = { Ficha.kmh(f.maxima()) + " km/h", Math.round(f.caida()) + " m", String.format("%.1f G", f.gMax()).replace('.', ','), String.valueOf(f.vueltas()), Math.round(e.via().largo()) + " m" };
        for (int i = 0; i < 5; i++) {
            g.drawString(font, n[i], x + 4, 64 + i * 10, GRIS, false);
            g.drawString(font, v[i], x + w - 4 - font.width(v[i]), 64 + i * 10, i == 2 && f.gMax() > 4.6f ? ROJO : 0xFFFFFFFF, false);
        }
        barra(g, x + 4, 116, w - 8, "Energía", num(e.fe() / 1000) + " kFE", e.fe() / (float) e.capacidad(), NARANJA);
        boolean anda = e.tramos().size() > 1;
        if (boton(g, x + 4, 138, w - 8, "Vista previa", false, VERDE) && anda) {
            pulsar();
            previa = new Tren(e.vagones());
            previa.salir();
            previaAntes = previa.s;
            quieto = 0;
        }
        boolean fuera = e.tren.estado != Tren.EMBARCA;
        if (boton(g, x + 4, 158, w - 8, fuera ? "Traer el tren" : "Lanzar el tren", !fuera && e.lista(), fuera ? NARANJA : VERDE)) {
            pulsar();
            ajuste(fuera ? EstacionBlockEntity.REMOLCAR : EstacionBlockEntity.SALIR, 0);
        }
    }

    /** Abajo: los tramos que quedan y lo que pasa. */
    private void abajo(GuiGraphics g, EstacionBlockEntity e) {
        Ficha f = e.ficha();
        g.fill(4, height - 24, 4 + IZQ, height - 6, 0xE8141A22);
        g.renderItem(FeriaItems.TRAMO.asStack(), 6, height - 23);
        g.drawString(font, infinito() ? "sin límite" : String.valueOf(tengo()), 26, height - 19, 0xFFFFFFFF, false);
        String s;
        int color;
        if (e.tren.estado != Tren.EMBARCA) {
            s = "El tren está dando una vuelta: para cambiar la vía, espera o tráelo";
            color = NARANJA;
        } else if (pega != null && (pestana == VIA && !e.cerrada() || pestana == MODELOS)) {
            s = pega;
            color = ROJO;
        } else if (pestana == MODELOS) {
            s = modelo == null ? "Elige una montaña" : yaEsta(e) ? modelo.nombre + ": ya está montada. En la pestaña Tren le cambias los colores" : modelo.nombre + ": se monta entera de una vez";
            color = VERDE;
        } else if (e.tramos().isEmpty()) {
            s = "Pon la primera pieza: la vía sale de la estación";
            color = 0xFFFFFFFF;
        } else if (!f.llega()) {
            s = e.cerrada() ? "El tren se para donde la luz roja: le falta fuerza" : "Ojo: el tren no llega hasta la punta. Ponle cadena o impulso";
            color = NARANJA;
        } else if (e.cerrada()) {
            s = "Lista. Da una vuelta en " + f.ticks() / 20 + " segundos";
            color = VERDE;
        } else {
            s = pieza.nombre + " (" + pieza.cuesta + (pieza.cuesta == 1 ? " tramo)" : " tramos)") + ". El tren llega a la punta a " + Ficha.kmh(f.alFinal()) + " km/h";
            color = 0xFFFFFFFF;
        }
        int x0 = IZQ + 12, x1 = width - 6;
        List<FormattedCharSequence> l = font.split(Component.literal(s), x1 - x0 - 8);
        int al = l.size() * 10 + 6, an = l.stream().mapToInt(font::width).max().orElse(0) + 10, cx = (x0 + x1) / 2;
        g.fill(cx - an / 2, height - 6 - al, cx + an / 2, height - 6, 0xC0101620);
        for (int i = 0; i < l.size(); i++)
            g.drawString(font, l.get(i), cx - font.width(l.get(i)) / 2, height - 6 - al + 4 + i * 10, color, false);
    }

    // ------------------------------------------------------------------ ratón y teclas

    private boolean enPanel(double x, double y) {
        return x < IZQ + 8 || x > width - DER - 8 && y < 186;
    }

    @Override
    public boolean mouseClicked(double x, double y, int boton) {
        if (nombre.visible && nombre.mouseClicked(x, y, boton)) {
            setFocused(nombre);
            return true;
        }
        setFocused(null);
        nombre.setFocused(false);
        clic = boton == 0 && (previa != null || enPanel(x, y));
        return true;
    }

    @Override
    public boolean mouseDragged(double x, double y, int boton, double dx, double dy) {
        if (previa != null || enPanel(x, y))
            return false;
        yaw += (float) dx * 0.6f;
        pitch = Mth.clamp(pitch + (float) dy * 0.5f, -35, 88);
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double sx, double sy) {
        lejos = Mth.clamp(lejos * (sy > 0 ? 0.87f : 1.15f), 6, 90);
        return true;
    }

    @Override
    public boolean keyPressed(int tecla, int scan, int mods) {
        if (nombre != null && nombre.visible && nombre.isFocused()) {
            if (tecla == GLFW.GLFW_KEY_ENTER || tecla == GLFW.GLFW_KEY_ESCAPE) {
                setFocused(null);
                nombre.setFocused(false);
                return true;
            }
            nombre.keyPressed(tecla, scan, mods);
            return true;
        }
        if (previa != null && tecla == GLFW.GLFW_KEY_ESCAPE) {
            previa = null;
            return true;
        }
        if (pestana == VIA && previa == null) {
            int[] teclas = { GLFW.GLFW_KEY_A, GLFW.GLFW_KEY_W, GLFW.GLFW_KEY_D, GLFW.GLFW_KEY_Q, GLFW.GLFW_KEY_R, GLFW.GLFW_KEY_E, GLFW.GLFW_KEY_Z, GLFW.GLFW_KEY_F, GLFW.GLFW_KEY_X };
            for (int i = 0; i < teclas.length; i++)
                if (teclas[i] == tecla) {
                    poner(PIEZAS[i]);
                    return true;
                }
            if (tecla == GLFW.GLFW_KEY_BACKSPACE || tecla == GLFW.GLFW_KEY_DELETE) {
                obra(EstacionBlockEntity.QUITAR, 0);
                return true;
            }
            if (tecla >= GLFW.GLFW_KEY_1 && tecla <= GLFW.GLFW_KEY_4) {
                motor = Motor.de(tecla - GLFW.GLFW_KEY_1);
                return true;
            }
        }
        // la E es una curva: aquí se sale con Escape
        return tecla == GLFW.GLFW_KEY_ESCAPE && super.keyPressed(tecla, scan, mods);
    }

    @Override
    public boolean charTyped(char c, int mods) {
        return nombre != null && nombre.visible && nombre.isFocused() && nombre.charTyped(c, mods);
    }

    // ------------------------------------------------------------------ lo que cambia al dibujar el mundo

    @EventBusSubscriber(modid = VoltajeFeria.MOD_ID, value = Dist.CLIENT)
    public static class Mundo {

        @SubscribeEvent
        public static void mano(RenderHandEvent event) {
            if (Minecraft.getInstance().screen instanceof ConstructorScreen)
                event.setCanceled(true);
        }

        @SubscribeEvent
        public static void fov(ViewportEvent.ComputeFov event) {
            if (Minecraft.getInstance().screen instanceof ConstructorScreen s && event.usedConfiguredFov())
                event.setFOV(s.previa != null ? 78 + Math.min(18, Math.abs(s.previa.v) * 10) : 62);
        }

        @SubscribeEvent
        public static void cuadro(RenderFrameEvent.Pre event) {
            if (Minecraft.getInstance().screen instanceof ConstructorScreen s)
                s.colocar(event.getPartialTick().getGameTimeDeltaPartialTick(true));
        }
    }
}
