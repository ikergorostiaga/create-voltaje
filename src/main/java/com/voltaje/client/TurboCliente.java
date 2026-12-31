package com.voltaje.client;

import com.voltaje.Voltaje;
import com.voltaje.vehiculo.Turbo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/** El turbo de los vehículos mejorados: la tecla, su barra y las llamas del escape. */
@EventBusSubscriber(modid = Voltaje.MOD_ID, value = Dist.CLIENT)
public final class TurboCliente {

    /** El vehículo que lleva turbo y su depósito: quien lo conduce lo apunta cada tick. */
    private static Turbo mio;
    private static int nivel, hace = 100;

    private TurboCliente() {
    }

    public static boolean pide(LivingEntity e) {
        Minecraft mc = Minecraft.getInstance();
        return e == mc.player && mc.screen == null && mc.options.keySprint.isDown();
    }

    public static void conducir(Turbo t, int n) {
        mio = t;
        nivel = n;
        hace = 0;
    }

    /** Dos llamas azules y naranjas por detrás, a esa distancia y esa altura. */
    public static void llamas(Entity e, double detras, double lado, double alto) {
        Vec3 f = Vec3.directionFromRotation(0, e.getYRot());
        for (int s = -1; s <= 1; s += 2) {
            double x = e.getX() - f.x * detras - f.z * lado * s, z = e.getZ() - f.z * detras + f.x * lado * s;
            e.level().addParticle(e.level().random.nextBoolean() ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME, x, e.getY() + alto, z, -f.x * 0.12, 0.01, -f.z * 0.12);
        }
    }

    @SubscribeEvent
    public static void alDibujar(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mio == null || nivel <= 0 || mc.player == null || mc.options.hideGui || !mc.player.isPassenger() || ++hace > 40)
            return;
        GuiGraphics g = event.getGuiGraphics();
        float v = Mth.lerp(event.getPartialTick().getGameTimeDeltaPartialTick(true), mio.llenoAntes, mio.lleno);
        int w = 82, x = g.guiWidth() / 2 + 9, y = g.guiHeight() - 46;
        g.fill(x - 1, y - 1, x + w + 1, y + 6, 0xC0101820);
        int n = Math.round(w * v);
        g.fillGradient(x, y, x + n, y + 5, mio.dando ? 0xFFFFF0A0 : 0xFF58D8FF, mio.dando ? 0xFFFF7A1E : 0xFF1E78C8);
        for (int i = 1; i < 4; i++)
            g.fill(x + w * i / 4, y, x + w * i / 4 + 1, y + 5, 0x80101820);
        g.drawString(mc.font, "TURBO", x + w - mc.font.width("TURBO"), y - 9, mio.dando ? 0xFFFFC24A : v >= 1 ? 0xFF8CE4FF : 0xFF8494A0);
    }
}
