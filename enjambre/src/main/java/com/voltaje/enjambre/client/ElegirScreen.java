package com.voltaje.enjambre.client;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Ordenes;
import com.voltaje.enjambre.ser.ReplicaEntity;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** Al empezar: ¿humano, o un enjambre que llega del cielo? No se cierra hasta que se elige. */
public class ElegirScreen extends Screen {

    private final ReplicaEntity alien;
    private float hum = 0, ali = 0;
    private int ticks = 0;
    private boolean elegido = false;

    public ElegirScreen() {
        super(Component.translatable("elegir.voltaje_enjambre.titulo"));
        var l = net.minecraft.client.Minecraft.getInstance().level;
        alien = l == null ? null : new ReplicaEntity(EnjambreRegistro.REPLICA.get(), l);
        if (alien != null) {
            alien.cuerpo.forma = 0;
            alien.setOnGround(true);
            alien.cuerpo.ve = alien.cuerpo.veAntes = 100;
        }
    }

    @Override
    public void tick() {
        ticks++;
        if (alien != null) {
            alien.tickCount = ticks;
            EnjambreCliente.mover(alien, alien.cuerpo);
        }
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        float t = ticks + pt;
        g.fillGradient(0, 0, width, height, 0xFF0A1016, 0xFF05080C);
        boolean der = mx > width / 2;
        hum = Mth.lerp(0.12f, hum, der ? 0 : 1);
        ali = Mth.lerp(0.12f, ali, der ? 1 : 0);
        g.fillGradient(0, 0, width / 2, height, (int) (70 * hum) << 24 | 0xC88A4A, (int) (150 * hum) << 24 | 0x3A2414);
        g.fillGradient(width / 2, 0, width, height, (int) (60 * ali) << 24 | 0x1A6A7A, (int) (150 * ali) << 24 | 0x06303A);
        // las piezas que vagan por el lado del alien
        for (int i = 0; i < 130; i++) {
            float a = Celulas.azar(i, 1), v = 0.15f + 0.5f * Celulas.azar(i, 2), x = width / 2f + (Celulas.azar(i, 3) * width / 2f + Mth.sin(t * 0.02f * v + i) * 22) % (width / 2f), y = height - (a * height + t * v) % (height + 20) + 10;
            boolean brilla = i % 4 == 0;
            Trazo.hexagono(g, x, y, 1.5f + 2.4f * Celulas.azar(i, 4), (int) ((70 + 120 * ali) * (0.4f + 0.6f * Celulas.azar(i, 5))) << 24 | (brilla ? 0x3CE8FF : 0x8A96A2));
        }
        g.fillGradient(width / 2 - 1, 0, width / 2 + 1, height, 0xFF3CE8C8, 0xFF9A6A3A);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        int c = width / 2, q = width / 4;
        g.pose().pushPose();
        g.pose().translate(c, 12, 0);
        g.pose().scale(1.5f, 1.5f, 1);
        g.drawCenteredString(font, title, 0, 0, 0xFFFFFFFF);
        g.pose().popPose();
        lado(g, q, mx, my, pt, "humano", 0xFFFFC080, minecraft.player, hum, 200);
        lado(g, c + q, mx, my, pt, "alien", 0xFF5CF0FF, alien, ali, 160);
    }

    private void lado(GuiGraphics g, int x, int mx, int my, float pt, String cual, int color, LivingEntity e, float k, float giro) {
        int pie = height - 92, talla = Math.round(Math.min(96, (height - 150) / 2f) * (0.92f + 0.12f * k));
        g.fill(x - 34, pie + 1, x + 34, pie + 3, (int) (60 + 150 * k) << 24 | color & 0xFFFFFF);
        if (e != null) {
            float yb = e.yBodyRot, yr = e.getYRot(), xr = e.getXRot(), yh = e.yHeadRot, yo = e.yHeadRotO, ybo = e.yBodyRotO;
            float mira = Mth.clamp((mx - x) / 6f, -30, 30);
            e.yBodyRot = e.yBodyRotO = giro + mira * 0.4f;
            e.setYRot(giro + mira);
            e.setXRot(Mth.clamp((my - pie + talla) / 8f, -20, 20));
            e.yHeadRot = e.yHeadRotO = e.getYRot();
            InventoryScreen.renderEntityInInventory(g, x, pie, talla, new Vector3f(0, 0, 0), new Quaternionf().rotateZ(Mth.PI), null, e);
            e.yBodyRot = yb;
            e.yBodyRotO = ybo;
            e.setYRot(yr);
            e.setXRot(xr);
            e.yHeadRot = yh;
            e.yHeadRotO = yo;
        }
        g.drawCenteredString(font, Component.translatable("elegir.voltaje_enjambre." + cual), x, pie + 9, color);
        int y = pie + 22;
        for (FormattedCharSequence s : font.split(Component.translatable("elegir.voltaje_enjambre." + cual + ".que"), width / 2 - 30)) {
            g.drawCenteredString(font, s, x, y, 0xFFB8C4CE);
            y += 10;
        }
        int bw = 120, by = height - 24;
        boolean sobre = mx >= x - bw / 2 && mx < x + bw / 2 && my >= by && my < by + 18;
        g.fill(x - bw / 2, by, x + bw / 2, by + 18, sobre ? color : 0xFF55606C);
        g.fill(x - bw / 2 + 1, by + 1, x + bw / 2 - 1, by + 17, sobre ? 0xFF2A3A48 : 0xFF1A222C);
        g.drawCenteredString(font, Component.translatable("elegir.voltaje_enjambre." + cual + ".boton"), x, by + 5, sobre ? 0xFFFFFFFF : color);
    }

    @Override
    public boolean mouseClicked(double x, double y, int boton) {
        if (elegido || boton != 0 || ticks < 10 || y < height - 24 || y >= height - 6)
            return true;
        boolean der = x > width / 2.0;
        if (Math.abs(x - (der ? width * 3 / 4.0 : width / 4.0)) > 60)
            return true;
        elegido = true;
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
        EnjambreCliente.orden(Ordenes.SER, der ? Cuerpo.ALIEN : Cuerpo.HUMANO);
        minecraft.setScreen(null);
        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    /** Solo, el mundo espera a que se elija. */
    @Override
    public boolean isPauseScreen() {
        return true;
    }
}
