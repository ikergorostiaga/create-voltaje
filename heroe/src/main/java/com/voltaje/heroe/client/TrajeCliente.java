package com.voltaje.heroe.client;

import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.platform.InputConstants;
import com.voltaje.heroe.HeroeRegistro;
import com.voltaje.heroe.VoltajeHeroe;
import com.voltaje.heroe.red.Red;
import com.voltaje.heroe.traje.Modelo;
import com.voltaje.heroe.traje.Modulo;
import com.voltaje.heroe.traje.Ordenes;
import com.voltaje.heroe.traje.Puesto;
import com.voltaje.heroe.traje.TrajeItem;
import com.voltaje.heroe.villano.AvionEntity;

import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** El traje en el juego de cada uno: las teclas, el vuelo, la carga de los rayos y la cámara mientras se monta. */
@EventBusSubscriber(modid = VoltajeHeroe.MOD_ID, value = Dist.CLIENT)
public final class TrajeCliente {

    private static final String GRUPO = "key.categories.voltaje_heroe";
    public static final KeyMapping LLAMAR = new KeyMapping("key.voltaje_heroe.llamar", InputConstants.KEY_Y, GRUPO), UNIRRAYO = new KeyMapping("key.voltaje_heroe.unirrayo", InputConstants.KEY_U, GRUPO),
            MISILES = new KeyMapping("key.voltaje_heroe.misiles", InputConstants.KEY_I, GRUPO), CENTINELA = new KeyMapping("key.voltaje_heroe.centinela", InputConstants.KEY_O, GRUPO),
            VISOR = new KeyMapping("key.voltaje_heroe.visor", InputConstants.KEY_M, GRUPO);

    /** Los ticks que hacen falta para un rayo a tope. */
    public static final int A_TOPE = 24;

    /** Los bloques por tick que lleva volando deprisa, y lo cargado que está el rayo. */
    static double vel = 0;
    static int cargando = 0;
    private static boolean izquierda = false, pecho = false, camara = false, echando = false;
    private static int avisado = 0, fuera = 0;

    private TrajeCliente() {
    }

    static void orden(int que, int dato) {
        PacketDistributor.sendToServer(new Red.Orden(que, dato));
    }

    public static void relojes(Red.Relojes m) {
        Player p = Minecraft.getInstance().player;
        Puesto x = Puesto.si(p);
        if (x == null || !x.lleva())
            return;
        x.energia(m.energia());
        TrajeItem.chapa(x.traje(), m.chapa());
        x.calor = m.calor();
    }

    /** El traje propio si está entero; si no, nada. */
    @Nullable
    static Puesto mio() {
        return Puesto.listo(Minecraft.getInstance().player);
    }

    static float carga(float pt) {
        return cargando <= 0 ? 0 : Mth.clamp((cargando + pt - 3) / (A_TOPE - 3), 0, 1);
    }

    // ------------------------------------------------------------------ cada jugador que se ve

    public static void tick(Player p, Puesto x, boolean listo) {
        Minecraft mc = Minecraft.getInstance();
        boolean yo = p == mc.player, vuela = listo && (yo ? p.getAbilities().flying : x.volando), corre = listo && x.rapido && vuela;
        if (yo && mc.player != null)
            propio(mc, mc.player, x, listo);
        x.vueloAntes = x.vuelo;
        x.tumbaAntes = x.tumba;
        x.viseraAntes = x.visera;
        x.brazoAntes = x.brazo;
        x.ladeoAntes = x.ladeo;
        x.ocultoAntes = x.oculto;
        x.vuelo = Mth.approach(x.vuelo, vuela ? 1 : 0, 0.14f);
        x.tumba = corre ? Mth.lerp(0.16f, x.tumba, 1) : Mth.approach(x.tumba, 0, 0.12f);
        x.visera = Mth.approach(x.visera, x.abierto ? 1 : 0, 0.15f);
        // agachado, el Sombra se confunde con lo que tiene detrás
        x.oculto = Mth.approach(x.oculto, listo && x.modelo() == Modelo.SOMBRA && x.energia() > 0 && p.isCrouching() && !vuela ? 1 : 0, 0.1f);
        if (x.apunta > 0)
            x.apunta--;
        x.brazo = Mth.approach(x.brazo, x.apunta > 0 ? 1 : 0, 0.34f);
        float gira = Mth.wrapDegrees(p.getYRot() - p.yRotO);
        x.ladeo = Mth.lerp(0.12f, x.ladeo, corre ? Mth.clamp(gira * 7, -60, 60) : 0);
        if (corre)
            p.yBodyRot = Mth.approachDegrees(p.yBodyRot, p.yHeadRot, 25);
        if (vuela)
            estela(p, x, corre);
        if (vuela && !mc.isPaused())
            PropulsorSonido.sonar(p);
    }

    private static void estela(Player p, Puesto x, boolean corre) {
        if (x.energia() <= 0 || p.isInvisible())
            return;
        boolean chatarra = x.modelo() == Modelo.CHATARRA;
        if (corre ? p.tickCount % 2 == 0 : chatarra && p.tickCount % 3 == 0) {
            Vec3 v = p.getDeltaMovement(), pies = p.position().add(0, corre ? 0.9 : 0, 0).subtract(corre ? p.getLookAngle().scale(1.1) : Vec3.ZERO);
            p.level().addParticle(chatarra ? ParticleTypes.LARGE_SMOKE : ParticleTypes.CLOUD, pies.x, pies.y, pies.z, v.x * 0.1, v.y * 0.1, v.z * 0.1);
        }
    }


    // ------------------------------------------------------------------ el propio

    private static void propio(Minecraft mc, LocalPlayer p, Puesto x, boolean listo) {
        camara(mc, x, listo);
        if (!listo) {
            cargando = 0;
            vel = 0;
            pecho = false;
            return;
        }
        volar(mc, p, x);
        disparar(mc, p, x);
        boolean u = UNIRRAYO.isDown() && mc.screen == null;
        if (u != pecho) {
            pecho = u;
            orden(Ordenes.UNIRRAYO, u ? 1 : 0);
        }
    }

    /** Mientras se monta, la cámara se pone delante para verlo; luego vuelve a donde estaba. */
    private static void camara(Minecraft mc, Puesto x, boolean listo) {
        if (x.lleva() && !listo && !camara && mc.options.getCameraType() == CameraType.FIRST_PERSON && (x.quitando || x.fase < 8)) {
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            camara = true;
            fuera = 0;
        } else if (camara && (listo || !x.lleva()) && ++fuera > (listo ? 16 : 6)) {
            if (mc.options.getCameraType() == CameraType.THIRD_PERSON_FRONT)
                mc.options.setCameraType(CameraType.FIRST_PERSON);
            camara = false;
        }
    }

    private static void volar(Minecraft mc, LocalPlayer p, Puesto x) {
        boolean quiere = p.getAbilities().flying && x.energia() > 0 && !p.isPassenger() && p.input.hasForwardImpulse() && (mc.options.keySprint.isDown() || p.isSprinting()) && p.tickCount > avisado;
        if (quiere != x.rapido) {
            x.rapido = quiere;
            orden(Ordenes.RAPIDO, quiere ? 1 : 0);
            avisado = quiere ? 0 : p.tickCount + 5;
            if (quiere)
                vel = Math.max(0.35, p.getDeltaMovement().length());
        }
        if (!x.rapido) {
            vel = Math.max(0, vel - 0.1);
            return;
        }
        Modelo m = x.modelo();
        double max = m.rapidez * (x.tiene(Modulo.TURBO) ? 1.5 : 1) * (p.isUnderWater() ? 0.5 : 1);
        vel += (max - vel) * 0.045;
        if (p.horizontalCollision)
            vel = Math.max(0.3, vel * 0.7);
        Vec3 mira = p.getLookAngle();
        if (m == Modelo.CHATARRA)
            // tose y da bandazos
            mira = mira.add(Math.sin(p.tickCount * 0.37) * 0.09, Math.sin(p.tickCount * 0.61) * 0.1 + (p.tickCount % 47 < 4 ? -0.3 : 0), Math.cos(p.tickCount * 0.29) * 0.09);
        p.setDeltaMovement(p.getDeltaMovement().lerp(mira.scale(vel), 0.4));
    }

    /** Si al apretar el botón derecho toca disparar, y no abrir un cofre o hablar con alguien. */
    private static boolean libre(Minecraft mc, LocalPlayer p) {
        HitResult h = mc.hitResult;
        if (h instanceof EntityHitResult e && h.getType() != HitResult.Type.MISS)
            return e.getEntity() instanceof Enemy;
        return h == null || h.getType() == HitResult.Type.MISS || !(h instanceof BlockHitResult);
    }

    private static boolean puede(Minecraft mc, LocalPlayer p, Puesto x) {
        return mc.screen == null && p.getMainHandItem().isEmpty() && !p.isPassenger() && !p.isSpectator() && !p.isUsingItem() && x.energia() > 0 && x.unirrayo == 0;
    }

    private static void disparar(Minecraft mc, LocalPlayer p, Puesto x) {
        boolean abajo = mc.options.keyUse.isDown(), puede = puede(mc, p, x);
        if (x.modelo() == Modelo.CHATARRA) {
            echando = abajo && puede && !x.frito && (echando || libre(mc, p));
            if (echando) {
                x.izquierda = false;
                x.apunta = 4;
                orden(Ordenes.LLAMA, 0);
            }
            return;
        }
        if (abajo && puede && (cargando > 0 || libre(mc, p))) {
            if (cargando == 0)
                x.izquierda = izquierda = !izquierda;
            x.apunta = 6;
            if (++cargando == 4)
                p.playSound(HeroeRegistro.SON_CARGA.get(), 0.6f, 1);
        } else if (cargando > 0) {
            if (puede) {
                orden(Ordenes.DISPARO, Math.round(carga(0) * 100) | (izquierda ? 256 : 0));
                x.apunta = 9;
            }
            cargando = 0;
        }
    }

    // ------------------------------------------------------------------ los sucesos del juego

    @SubscribeEvent
    public static void alTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        HeroeHud.tick(p);
        RayosCliente.tick();
        if (p == null) {
            camara = false;
            return;
        }
        while (LLAMAR.consumeClick())
            orden(Ordenes.LLAMAR, 0);
        Puesto x = mio();
        while (MISILES.consumeClick())
            if (x != null)
                orden(Ordenes.MISILES, 0);
        while (CENTINELA.consumeClick())
            orden(Ordenes.CENTINELA, 0);
        while (VISOR.consumeClick())
            if (x != null)
                orden(Ordenes.VISOR, 0);
    }

    /** Con la mano vacía, el botón derecho dispara. */
    @SubscribeEvent
    public static void alPulsar(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        Puesto x = mio();
        if (x != null && event.isUseItem() && mc.player != null && puede(mc, mc.player, x) && (cargando > 0 || echando || libre(mc, mc.player))) {
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }

    /** Mientras los brazos te lo montan, quieto. */
    @SubscribeEvent
    public static void alMoverse(MovementInputUpdateEvent event) {
        Puesto x = Puesto.si(event.getEntity());
        if (x == null || !x.lleva() || x.listo() && x.aterriza <= 8)
            return;
        if (x.listo() || x.como == Puesto.PLATAFORMA || x.quitando) {
            var i = event.getInput();
            i.forwardImpulse = i.leftImpulse = 0;
            i.jumping = i.shiftKeyDown = false;
        }
    }

    @SubscribeEvent
    public static void alMirar(ComputeFovModifierEvent event) {
        Puesto x = mio();
        if (x != null && event.getPlayer() == Minecraft.getInstance().player)
            event.setNewFovModifier(event.getNewFovModifier() * (1 + 0.16f * x.tumba * (float) Math.min(1, vel / 1.5)) * (1 - 0.06f * carga(0)));
    }

    static boolean sujeta(Player p) {
        return p.getVehicle() instanceof AvionEntity;
    }
}
