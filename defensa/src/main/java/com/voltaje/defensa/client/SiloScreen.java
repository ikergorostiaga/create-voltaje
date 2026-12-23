package com.voltaje.defensa.client;

import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.platform.NativeImage;
import com.voltaje.defensa.nucleo.NucleoBlockEntity;
import com.voltaje.defensa.silo.SiloBlockEntity;
import com.voltaje.defensa.silo.TipoMisil;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;

/** La pantalla del silo: un mapa de los alrededores donde se elige el objetivo, las cabezas y el botón de lanzar. */
public class SiloScreen extends PantallaBloque<SiloBlockEntity> {

    private static final int W = 252, H = 184, MAPA = 140, MX = 9, MY = 23, PX = 156;
    /** Bloques por punto del mapa en cada nivel de zoom. */
    private static final int[] ZOOM = { 1, 2, 4 };

    @Nullable
    private DynamicTexture textura;
    private ResourceLocation tex;
    private int zoom = 1, reloj = 0;
    /** Hacia dónde está movido el mapa, en bloques desde el silo. */
    private double cx = 0, cz = 0;
    private boolean arrastrado = false;
    private Button lanzar, rompe;

    private SiloScreen(SiloBlockEntity be) {
        super(be, SiloBlockEntity.class, "silo_misiles", W, H);
    }

    public static void abrir(SiloBlockEntity be) {
        Minecraft mc = Minecraft.getInstance();
        if (be.formado())
            mc.setScreen(new SiloScreen(be));
        else if (mc.player != null)
            mc.player.displayClientMessage(Component.literal(be.fallo().isEmpty() ? "El silo no está montado" : be.fallo()).withStyle(ChatFormatting.GOLD), true);
    }

    @Override
    protected void init() {
        super.init();
        if (textura == null) {
            textura = new DynamicTexture(MAPA, MAPA, true);
            tex = minecraft.getTextureManager().register("voltaje_defensa_silo", textura);
        }
        pintar();
        addRenderableWidget(Button.builder(Component.literal("-"), b -> acercar(1)).bounds(x0 + MX + MAPA - 30, y0 + MY + MAPA + 3, 14, 14).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> acercar(-1)).bounds(x0 + MX + MAPA - 14, y0 + MY + MAPA + 3, 14, 14).build());
        addRenderableWidget(Button.builder(Component.literal("Al silo"), b -> {
            cx = cz = 0;
            pintar();
        }).bounds(x0 + MX, y0 + MY + MAPA + 3, 44, 14).build());
        rompe = addRenderableWidget(Button.builder(Component.empty(), b -> orden(pos, SiloBlockEntity.ROMPER)).bounds(x0 + PX, y0 + 113, 87, 16).build());
        lanzar = addRenderableWidget(Button.builder(Component.literal("LANZAR"), b -> orden(pos, SiloBlockEntity.LANZAR)).bounds(x0 + PX, y0 + 133, 87, 20).build());
    }

    @Override
    public void removed() {
        super.removed();
        if (textura != null) {
            minecraft.getTextureManager().release(tex);
            textura = null;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (++reloj % 40 == 0)
            pintar();
    }

    private void acercar(int d) {
        zoom = Mth.clamp(zoom + d, 0, ZOOM.length - 1);
        pintar();
    }

    // ------------------------------------------------------------------ el mapa

    private double bloqueX(double mx) {
        return pos.getX() + 0.5 + cx + (mx - x0 - MX - MAPA / 2.0) * ZOOM[zoom];
    }

    private double bloqueZ(double my) {
        return pos.getZ() + 0.5 + cz + (my - y0 - MY - MAPA / 2.0) * ZOOM[zoom];
    }

    private int mapaX(double x) {
        return x0 + MX + MAPA / 2 + (int) Math.round((x - pos.getX() - 0.5 - cx) / ZOOM[zoom]);
    }

    private int mapaY(double z) {
        return y0 + MY + MAPA / 2 + (int) Math.round((z - pos.getZ() - 0.5 - cz) / ZOOM[zoom]);
    }

    private void pintar() {
        NativeImage img = textura == null ? null : textura.getPixels();
        ClientLevel level = minecraft == null ? null : minecraft.level;
        if (img == null || level == null)
            return;
        int paso = ZOOM[zoom], ox = pos.getX() + (int) cx - MAPA / 2 * paso, oz = pos.getZ() + (int) cz - MAPA / 2 * paso;
        int[] antes = new int[MAPA];
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int j = -1; j < MAPA; j++)
            for (int i = 0; i < MAPA; i++) {
                int x = ox + i * paso, z = oz + j * paso, rgb;
                if (!level.hasChunkAt(p.set(x, 0, z))) {
                    // lo que no está cargado, a cuadros oscuros
                    rgb = (i / 5 + j / 5) % 2 == 0 ? 0x141A20 : 0x10151A;
                    antes[i] = 0;
                } else {
                    int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
                    BlockState st = level.getBlockState(p.set(x, y, z));
                    MapColor c = st.getMapColor(level, p);
                    int col = st.getFluidState().is(FluidTags.WATER) ? 0x3A66C8 : c == MapColor.NONE ? 0x707070 : c.col;
                    float f = y > antes[i] ? 1.1f : y < antes[i] ? 0.78f : 0.95f;
                    antes[i] = y;
                    rgb = tono(col >> 16 & 255, f) << 16 | tono(col >> 8 & 255, f) << 8 | tono(col & 255, f);
                }
                if (j >= 0)
                    // NativeImage guarda ABGR
                    img.setPixelRGBA(i, j, 0xFF000000 | (rgb & 0xFF) << 16 | rgb & 0xFF00 | rgb >> 16 & 0xFF);
            }
        textura.upload();
    }

    private static int tono(int c, float f) {
        return Math.min(255, Math.round(c * f));
    }

    private boolean enMapa(double mx, double my) {
        return dentro(mx, my, MX, MY, MAPA, MAPA);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int boton) {
        arrastrado = false;
        for (TipoMisil t : TipoMisil.values())
            if (dentro(mx, my, PX, 23 + t.ordinal() * 21, 87, 19)) {
                orden(pos, SiloBlockEntity.CABEZA + t.ordinal());
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
                return true;
            }
        return super.mouseClicked(mx, my, boton) || enMapa(mx, my);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int boton, double dx, double dy) {
        if (!enMapa(mx, my))
            return super.mouseDragged(mx, my, boton, dx, dy);
        if (Math.abs(dx) + Math.abs(dy) > 0.5)
            arrastrado = true;
        cx = Mth.clamp(cx - dx * ZOOM[zoom], -SiloBlockEntity.ALCANCE, SiloBlockEntity.ALCANCE);
        cz = Mth.clamp(cz - dy * ZOOM[zoom], -SiloBlockEntity.ALCANCE, SiloBlockEntity.ALCANCE);
        pintar();
        return true;
    }

    /** Un clic sin arrastrar marca el objetivo. */
    @Override
    public boolean mouseReleased(double mx, double my, int boton) {
        if (!arrastrado && enMapa(mx, my) && minecraft != null && minecraft.level != null && boton == 0) {
            int x = Mth.floor(bloqueX(mx)), z = Mth.floor(bloqueZ(my));
            int y = minecraft.level.hasChunkAt(x >> 4 << 4, z >> 4 << 4) ? minecraft.level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) : pos.getY();
            orden(new BlockPos(x, y, z), SiloBlockEntity.OBJETIVO);
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.LEVER_CLICK, 1.4f));
            return true;
        }
        return super.mouseReleased(mx, my, boton);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (!enMapa(mx, my))
            return super.mouseScrolled(mx, my, sx, sy);
        // el sitio de debajo del ratón se queda quieto
        double x = bloqueX(mx), z = bloqueZ(my);
        zoom = Mth.clamp(zoom + (sy > 0 ? -1 : 1), 0, ZOOM.length - 1);
        cx += x - bloqueX(mx);
        cz += z - bloqueZ(my);
        pintar();
        return true;
    }

    // ------------------------------------------------------------------ dibujar

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        SiloBlockEntity s = be();
        if (s != null) {
            String mal = s.impide();
            lanzar.active = mal == null;
            rompe.setMessage(Component.literal("Romper: " + (s.rompe() ? "sí" : "no")));
        }
        super.render(g, mx, my, pt);
        if (s == null || minecraft == null || minecraft.level == null || minecraft.player == null)
            return;
        g.drawString(font, title, x0 + 10, y0 + 8, 0xFFE0E8F0, false);
        g.blit(tex, x0 + MX, y0 + MY, 0, 0, MAPA, MAPA, MAPA, MAPA);
        g.enableScissor(x0 + MX, y0 + MY, x0 + MX + MAPA, y0 + MY + MAPA);
        for (Entity e : minecraft.level.entitiesForRendering())
            if (e instanceof Enemy)
                punto(g, mapaX(e.getX()), mapaY(e.getZ()), 0xFFFF3020);
        for (Entity e : minecraft.level.players())
            punto(g, mapaX(e.getX()), mapaY(e.getZ()), 0xFFFFFFFF);
        NucleoBlockEntity n = NucleoBlockEntity.cercano(minecraft.level, pos, 128);
        if (n != null)
            punto(g, mapaX(n.getBlockPos().getX() + 0.5), mapaY(n.getBlockPos().getZ() + 0.5), 0xFF50F0FF);
        int sx = mapaX(pos.getX() + 0.5), sz = mapaY(pos.getZ() + 0.5);
        g.fill(sx - 3, sz - 3, sx + 4, sz + 4, 0xFF000000);
        g.fill(sx - 2, sz - 2, sx + 3, sz + 3, 0xFFFFC040);
        TipoMisil t = TipoMisil.de(s.getCabeza());
        BlockPos o = s.getObjetivo();
        boolean cerca = false;
        if (o != null) {
            int ox = mapaX(o.getX() + 0.5), oz = mapaY(o.getZ() + 0.5);
            circulo(g, ox, oz, t.radio / (double) ZOOM[zoom], t.color);
            int late = 4 + (reloj / 4) % 3;
            g.fill(ox - late - 2, oz, ox - 1, oz + 1, 0xFFFF2020);
            g.fill(ox + 2, oz, ox + late + 3, oz + 1, 0xFFFF2020);
            g.fill(ox, oz - late - 2, ox + 1, oz - 1, 0xFFFF2020);
            g.fill(ox, oz + 2, ox + 1, oz + late + 3, 0xFFFF2020);
            cerca = t == TipoMisil.NUCLEAR && (minecraft.player.position().subtract(o.getCenter()).horizontalDistance() < t.radio
                    || pos.getCenter().subtract(o.getCenter()).horizontalDistance() < t.radio);
        }
        g.disableScissor();
        g.drawString(font, "N", x0 + MX + MAPA / 2 - 2, y0 + MY + 2, 0xFFFF6050, true);

        for (TipoMisil c : TipoMisil.values()) {
            int y = y0 + 23 + c.ordinal() * 21;
            boolean elegida = c == t;
            g.fill(x0 + PX, y, x0 + PX + 87, y + 19, elegida ? c.color : 0xFF2A3A46);
            g.fill(x0 + PX + 1, y + 1, x0 + PX + 86, y + 18, elegida ? 0xFF26323A : 0xFF121B22);
            g.renderItem(new ItemStack(c.objeto()), x0 + PX + 2, y + 1);
            g.drawString(font, c.nombre, x0 + PX + 20, y + 6, elegida ? c.color : 0xFF90A0B0, false);
            String q = String.valueOf(s.cuantos(c.ordinal()));
            g.drawString(font, q, x0 + PX + 83 - font.width(q), y + 6, s.cuantos(c.ordinal()) > 0 ? 0xFF6CFF8C : 0xFFFF6A5A, false);
        }
        g.drawString(font, o == null ? "Sin objetivo" : "X " + o.getX() + "  Z " + o.getZ(), x0 + PX + 1, y0 + 89, 0xFFB8C8D8, false);
        if (o != null)
            g.drawString(font, "A " + Math.round(Math.sqrt(o.distToCenterSqr(pos.getX(), o.getY(), pos.getZ()))) + " bloques", x0 + PX + 1, y0 + 100, 0xFF8090A0, false);
        // en qué está
        String mal = s.impide();
        String estado = s.getCuenta() >= 0 && s.getCuenta() < SiloBlockEntity.SALE ? "Despega en " + (SiloBlockEntity.SALE - s.getCuenta() + 19) / 20
                : s.getCuenta() >= 0 ? "¡Despegue!" : s.getVuelo() > 0 ? "Llega en " + (s.getVuelo() + 19) / 20 + " s" : mal == null ? "Listo" : mal;
        int color = s.getCuenta() >= 0 || s.getVuelo() > 0 ? 0xFFFFC040 : mal == null ? 0xFF6CFF8C : 0xFFFF6A5A;
        if (cerca && mal == null) {
            estado = "¡Estás dentro de la explosión!";
            color = reloj / 8 % 2 == 0 ? 0xFFFF3020 : 0xFFFFC040;
        }
        int y = y0 + 157;
        for (var linea : font.split(Component.literal(estado), 88)) {
            g.drawString(font, linea, x0 + PX + 1, y, color, false);
            y += 9;
        }
        if (rompe.isHovered())
            g.renderTooltip(font, font.split(Component.literal("Si es «sí», el misil deja un cráter de verdad. Lo blindado y las máquinas de Voltaje aguantan"), 170), mx, my);
        else if (enMapa(mx, my)) {
            g.drawString(font, Mth.floor(bloqueX(mx)) + " " + Mth.floor(bloqueZ(my)), x0 + MX + 47, y0 + MY + MAPA + 6, 0xFF8090A0, false);
        }
        for (TipoMisil c : TipoMisil.values())
            if (dentro(mx, my, PX, 23 + c.ordinal() * 21, 87, 19))
                g.renderTooltip(font, new ItemStack(c.objeto()), mx, my);
    }

    private static void punto(GuiGraphics g, int x, int y, int color) {
        g.fill(x - 1, y - 1, x + 2, y + 2, 0xFF000000);
        g.fill(x, y, x + 1, y + 1, color);
        g.fill(x - 1, y, x + 2, y + 1, color);
        g.fill(x, y - 1, x + 1, y + 2, color);
    }

    private static void circulo(GuiGraphics g, int cx, int cy, double r, int color) {
        int n = Math.max(16, (int) (r * 6));
        for (int i = 0; i < n; i++) {
            int x = cx + (int) Math.round(Math.cos(Math.PI * 2 * i / n) * r), y = cy + (int) Math.round(Math.sin(Math.PI * 2 * i / n) * r);
            g.fill(x, y, x + 1, y + 1, color);
        }
    }
}
