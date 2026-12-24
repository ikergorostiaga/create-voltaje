package com.voltaje.espacio.client;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.espacio.EspacioItems;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.red.Red;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** El rayo de la pistola de gravedad, de la punta a lo que lleva cogido, y el clic izquierdo para lanzarlo. */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID, value = Dist.CLIENT)
public final class RayoGravedad {

    /** Qué lleva cada jugador (por sus números de entidad) y los ticks que falta por dejar de creerlo. */
    private static final Map<Integer, int[]> RAYOS = new HashMap<>();

    private RayoGravedad() {
    }

    public static void ver(int jugador, int cosa) {
        RAYOS.put(jugador, new int[] { cosa, 5 });
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        for (Iterator<int[]> it = RAYOS.values().iterator(); it.hasNext();)
            if (--it.next()[1] <= 0)
                it.remove();
    }

    @SubscribeEvent
    public static void alPulsar(InputEvent.InteractionKeyMappingTriggered event) {
        var p = Minecraft.getInstance().player;
        if (p == null || !event.isAttack() || !p.isUsingItem() || !p.getUseItem().is(EspacioItems.PISTOLA_GRAVEDAD.get()))
            return;
        event.setSwingHand(false);
        event.setCanceled(true);
        lanzar(p);
    }

    /** Con el botón derecho pulsado el juego no atiende al izquierdo: se cuenta aparte. */
    @SubscribeEvent
    public static void mientras(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null || !mc.player.isUsingItem() || !mc.player.getUseItem().is(EspacioItems.PISTOLA_GRAVEDAD.get()))
            return;
        while (mc.options.keyAttack.consumeClick())
            lanzar(mc.player);
    }

    private static void lanzar(Player p) {
        PacketDistributor.sendToServer(new Red.Lanzar());
    }

    @SubscribeEvent
    public static void dibujar(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || RAYOS.isEmpty() || mc.level == null)
            return;
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false), t = mc.level.getGameTime() % 24000 + pt;
        Vec3 cam = event.getCamera().getPosition();
        PoseStack ms = event.getPoseStack();
        MultiBufferSource.BufferSource buffer = mc.renderBuffers().bufferSource();
        VertexConsumer vc = buffer.getBuffer(Luz.BRILLO);
        RAYOS.forEach((quien, que) -> {
            if (!(mc.level.getEntity(quien) instanceof Player p) || !(mc.level.getEntity(que[0]) instanceof Entity e))
                return;
            Vec3 hasta = e.getPosition(pt).add(0, e.getBbHeight() / 2, 0), desde = punta(p, pt, p == mc.player && mc.options.getCameraType().isFirstPerson());
            ms.pushPose();
            ms.translate(-cam.x, -cam.y, -cam.z);
            Matrix4f m = ms.last().pose();
            // tres hilos que se retuercen alrededor de una línea, y más gordos en medio
            Vec3 d = hasta.subtract(desde), lado = d.cross(new Vec3(0, 1, 0)).normalize(), alto = lado.cross(d).normalize();
            int n = 18;
            for (int hilo = 0; hilo < 3; hilo++) {
                Vec3 antes = desde;
                for (int i = 1; i <= n; i++) {
                    float f = i / (float) n, abre = Mth.sin(f * Mth.PI) * 0.22f, a = f * 9 - t * 0.55f + hilo * 2.094f;
                    Vec3 q = desde.add(d.scale(f)).add(lado.scale(Mth.cos(a) * abre)).add(alto.scale(Mth.sin(a) * abre));
                    cinta(vc, m, antes, q, cam, 0.07f, 0.55f, 0.25f, 1);
                    cinta(vc, m, antes, q, cam, 0.025f, 1, 0.85f, 1);
                    antes = q;
                }
            }
            ms.pushPose();
            ms.translate(hasta.x, hasta.y, hasta.z);
            float r = Math.max(e.getBbWidth(), e.getBbHeight()) * (0.95f + 0.08f * Mth.sin(t * 0.4f));
            Luz.cruz(vc, ms.last().pose(), r, 0.55f, 0.25f, 1, 0.5f);
            ms.popPose();
            ms.translate(desde.x, desde.y, desde.z);
            Luz.cruz(vc, ms.last().pose(), 0.22f, 0.8f, 0.5f, 1, 0.9f);
            ms.popPose();
        });
        buffer.endBatch(Luz.BRILLO);
    }

    /** Más o menos donde queda la boca de la pistola. */
    private static Vec3 punta(Player p, float pt, boolean dentro) {
        boolean derecha = (p.getUsedItemHand() == InteractionHand.MAIN_HAND) == (p.getMainArm() == HumanoidArm.RIGHT);
        Vec3 mira = p.getViewVector(pt), lado = Vec3.directionFromRotation(0, p.getViewYRot(pt) + (derecha ? 90 : -90));
        return dentro ? p.getEyePosition(pt).add(mira.scale(0.9)).add(lado.scale(0.32)).add(0, -0.24, 0) : p.getPosition(pt).add(0, 1.15, 0).add(mira.scale(0.9)).add(lado.scale(0.3));
    }

    /** Un trozo de luz entre dos puntos, siempre de cara a la cámara. */
    static void cinta(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 b, Vec3 cam, float gordo, float r, float g, float az) {
        Vec3 l = b.subtract(a).cross(cam.subtract(a)).normalize().scale(gordo);
        vc.addVertex(m, (float) (a.x - l.x), (float) (a.y - l.y), (float) (a.z - l.z)).setUv(0, 0.5f).setColor(r, g, az, 1);
        vc.addVertex(m, (float) (a.x + l.x), (float) (a.y + l.y), (float) (a.z + l.z)).setUv(1, 0.5f).setColor(r, g, az, 1);
        vc.addVertex(m, (float) (b.x + l.x), (float) (b.y + l.y), (float) (b.z + l.z)).setUv(1, 0.5f).setColor(r, g, az, 1);
        vc.addVertex(m, (float) (b.x - l.x), (float) (b.y - l.y), (float) (b.z - l.z)).setUv(0, 0.5f).setColor(r, g, az, 1);
    }
}
