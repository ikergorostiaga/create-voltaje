package com.voltaje.enjambre.client;

import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.platform.InputConstants;
import com.voltaje.enjambre.VoltajeEnjambre;
import com.voltaje.enjambre.llegada.CapsulaEntity;
import com.voltaje.enjambre.red.Red;
import com.voltaje.enjambre.ser.Ataque;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Ordenes;

import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** El cuerpo en el juego de cada uno: las teclas, el botón derecho y la cámara mientras se forma. */
@EventBusSubscriber(modid = VoltajeEnjambre.MOD_ID, value = Dist.CLIENT)
public final class EnjambreCliente {

    private static final String GRUPO = "key.categories.voltaje_enjambre";
    public static final KeyMapping ABSORBER = new KeyMapping("key.voltaje_enjambre.absorber", InputConstants.KEY_R, GRUPO), EVOLUCION = new KeyMapping("key.voltaje_enjambre.evolucion", InputConstants.KEY_C, GRUPO);
    private static final Map<Class<?>, Boolean> USABLES = new HashMap<>();

    private static boolean absorbiendo = false, camara = false;
    private static int fuera = 0, apretada = 0;

    private EnjambreCliente() {
    }

    static void orden(int que, int dato) {
        PacketDistributor.sendToServer(new Red.Orden(que, dato));
    }

    // ------------------------------------------------------------------ cada jugador que se ve

    public static void tick(Player p, Cuerpo c) {
        if (c.ser != Cuerpo.ALIEN) {
            c.brazo = c.brazoAntes = c.charco = c.charcoAntes = 0;
            c.medir(p);
            if (p.removeTag("voltaje_enjambre"))
                p.removeTag("voltaje_aire_propio");
            if (p == Minecraft.getInstance().player)
                camara(Minecraft.getInstance(), c);
            return;
        }
        mover(p, c);
        c.medir(p);
        Disfraz.tick(p, c);
        // los otros mods miran esta marca también en el juego de cada uno
        if (!p.getTags().contains("voltaje_aire_propio"))
            p.addTag("voltaje_aire_propio");
        if (!p.getTags().contains("voltaje_enjambre"))
            p.addTag("voltaje_enjambre");
        if (p == Minecraft.getInstance().player) {
            camara(Minecraft.getInstance(), c);
            escurrir((LocalPlayer) p, c);
        }
    }

    private static int toque = 0, empuja = 0;
    private static boolean agachado = false;

    /** Lo que hace el cuerpo propio según la forma: trepar, planear, colarse por las rejas, y las dos veces agacharse. */
    private static void escurrir(LocalPlayer p, Cuerpo c) {
        boolean baja = p.input.shiftKeyDown;
        toque = Math.max(0, toque - 1);
        if (baja && !agachado && !p.getAbilities().flying && !p.isPassenger()) {
            if (toque > 0 && (c.liquido || c.sabe(com.voltaje.enjambre.ser.Habilidad.LIQUIDO))) {
                orden(Ordenes.LIQUIDO, 0);
                toque = 0;
            } else
                toque = 8;
        }
        agachado = baja;
        com.voltaje.enjambre.ser.Forma f = c.forma(p.level());
        boolean trepa = c.liquido || f != null && f.sabe(com.voltaje.enjambre.ser.Forma.TREPA);
        net.minecraft.world.phys.Vec3 v = p.getDeltaMovement();
        if (trepa && p.horizontalCollision && !p.getAbilities().flying)
            p.setDeltaMovement(v.x, baja ? 0 : c.liquido ? 0.26 : 0.22, v.z);
        else if (f != null && f.sabe(com.voltaje.enjambre.ser.Forma.PLANEA) && v.y < -0.07 && !baja && !p.onGround() && !p.isInWater())
            p.setDeltaMovement(v.x, -0.07, v.z);
        // empujando un rato contra algo con agujeros, se cuela
        net.minecraft.core.Direction d = p.getDirection();
        boolean abajo = baja && p.onGround() && com.voltaje.enjambre.ser.Liquido.poroso(p.level().getBlockState(net.minecraft.core.BlockPos.containing(p.getX(), p.getY() - 0.1, p.getZ())));
        if (c.liquido && c.nivel(com.voltaje.enjambre.ser.Habilidad.LIQUIDO) >= 2 && (abajo || p.horizontalCollision && p.input.forwardImpulse > 0)) {
            if (++empuja == 7)
                orden(Ordenes.FILTRAR, (abajo ? net.minecraft.core.Direction.DOWN : d).get3DDataValue());
            else if (empuja > 16)
                empuja = 0;
        } else
            empuja = 0;
    }

    /** Lo que se mueve solo: el brazo que se estira, los ticks de cada postura. */
    public static void mover(LivingEntity e, Cuerpo c) {
        if (c.forma < Cuerpo.FORMAR)
            c.forma++;
        if (c.golpe > 0 && ++c.golpe > Cuerpo.GOLPE)
            c.golpe = 0;
        for (int i = 0; i < c.enfria.length; i++)
            c.enfria[i] = Math.max(0, c.enfria[i] - 1);
        if ((c.blanco != null || c.copiado >= 0) && c.avance < c.total)
            c.avance++;
        c.muda = Math.min(999, c.muda + 1);
        c.cambia = Math.min(999, c.cambia + 1);
        c.enfriaForma = Math.max(0, c.enfriaForma - 1);
        if (c.nucleo > 1)
            c.nucleo--;
        c.calambre = Math.max(0, c.calambre - 1);
        c.giganteAntes = c.gigante;
        c.gigante = Mth.approach(c.gigante, c.titan ? 1 : 0, 0.05f);
        c.charcoAntes = c.charco;
        c.charco = Mth.approach(c.charco, c.liquido ? 1 : 0, 0.16f);
        c.brazoAntes = c.brazo;
        c.tiraAntes = c.tira;
        c.pulsoAntes = c.pulso;
        c.veAntes = c.ve;
        c.brazo = Mth.approach(c.brazo, c.blanco != null || c.comiendo || c.copiado >= 0 ? 1 : 0, 0.2f);
        c.tira = Mth.approach(c.tira, c.presa >= 0 || c.agarre != null || c.ataca > 0 ? 1 : 0, 0.34f);
        if (c.ataca > 0)
            c.ataca--;
        // cuando gana masa de golpe, late
        if (c.masa > c.ve + 0.4f)
            c.pulso = Math.min(1, c.pulso + 0.2f);
        else
            c.pulso = Math.max(0, c.pulso - 0.07f);
        c.ve = Mth.lerp(0.25f, c.ve, c.masa);
        c.andar.tick(e, c.talla());
    }

    /** Mientras se junta, la cámara se pone delante para verlo; luego vuelve a donde estaba. */
    private static void camara(Minecraft mc, Cuerpo c) {
        boolean nucleo = c.ser == Cuerpo.ALIEN && c.nucleo > 0, forma = c.ser == Cuerpo.ALIEN && !c.formado() || nucleo;
        if (forma && !camara && mc.options.getCameraType() == CameraType.FIRST_PERSON && (c.forma < 32 || nucleo)) {
            mc.options.setCameraType(nucleo ? CameraType.THIRD_PERSON_BACK : CameraType.THIRD_PERSON_FRONT);
            camara = true;
            fuera = 0;
        } else if (camara && !forma && ++fuera > 22) {
            if (mc.options.getCameraType() != CameraType.FIRST_PERSON)
                mc.options.setCameraType(CameraType.FIRST_PERSON);
            camara = false;
        }
    }

    /** En tercera persona, la base andante no cabe si la cámara no se aleja. */
    @SubscribeEvent
    public static void lejos(net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent event) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p != null && p.getVehicle() instanceof com.voltaje.enjambre.nido.AndanteEntity)
            event.setDistance(Math.max(event.getDistance(), 17));
    }

    // ------------------------------------------------------------------ las teclas

    @SubscribeEvent
    public static void alTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        EnjambreHud.tick(p);
        EfectosCliente.tick();
        if (p == null) {
            Disfraz.olvidar();
            camara = absorbiendo = false;
            apretada = 0;
            return;
        }
        Cuerpo c = Cuerpo.alien(p);
        boolean quiere = c != null && mc.screen == null && ABSORBER.isDown() && !p.isSpectator();
        if (quiere != absorbiendo) {
            absorbiendo = quiere;
            orden(Ordenes.ABSORBER, quiere ? 1 : 0);
        }
        // un toque abre la evolución; si se mantiene, sale la rueda
        if (c == null || mc.screen != null) {
            apretada = 0;
            while (EVOLUCION.consumeClick()) {
            }
            return;
        }
        boolean toque = false;
        while (EVOLUCION.consumeClick())
            toque = true;
        if (EVOLUCION.isDown()) {
            if (++apretada == 6) {
                mc.setScreen(new RuedaScreen());
                apretada = 0;
            }
        } else if (apretada > 0 || toque) {
            apretada = 0;
            mc.setScreen(new EvolucionScreen());
        }
    }

    static boolean absorbiendo() {
        return absorbiendo;
    }

    /** ¿Hace algo ese bloque al hacerle clic derecho con la mano vacía? Lo dice si su clase cambia ese método. */
    static boolean usable(BlockState st) {
        return st.hasBlockEntity() || USABLES.computeIfAbsent(st.getBlock().getClass(), k -> {
            for (Class<?> x = k; x != null && x != Block.class && x != BlockBehaviour.class; x = x.getSuperclass())
                try {
                    x.getDeclaredMethod("useWithoutItem", BlockState.class, Level.class, net.minecraft.core.BlockPos.class, Player.class, BlockHitResult.class);
                    return true;
                } catch (ReflectiveOperationException | LinkageError e) {
                    // esa clase no lo cambia: se mira la de arriba
                }
            return false;
        });
    }

    /** Con la mano vacía, el botón derecho ataca, menos si hay una puerta, un cofre o alguien con quien hablar. */
    @SubscribeEvent
    public static void alPulsar(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        Cuerpo c = Cuerpo.alien(p);
        if (p != null && p.getVehicle() instanceof CapsulaEntity) {
            event.setCanceled(true);
            event.setSwingHand(false);
            return;
        }
        if (p != null && p.getVehicle() instanceof com.voltaje.enjambre.nido.AndanteEntity) {
            // desde la proa, los dos botones clavan una pata donde se mira
            if (c != null && event.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND)
                orden(Ordenes.PISAR, 0);
            event.setCanceled(true);
            event.setSwingHand(false);
            return;
        }
        if (c == null || !c.formado())
            return;
        // sin cuerpo no se pega ni se usa nada; hecho un charco, el derecho es salir de golpe
        if (c.nucleo > 0 || c.liquido) {
            if (c.liquido && event.isUseItem() && event.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND)
                orden(Ordenes.ATACAR, 0);
            event.setCanceled(true);
            event.setSwingHand(false);
            return;
        }
        if (absorbiendo && event.isAttack()) {
            event.setCanceled(true);
            event.setSwingHand(false);
            return;
        }
        if (!event.isUseItem() || !p.getMainHandItem().isEmpty() || p.isPassenger() || c.criatura.isEmpty() && !c.titan && !c.sabe(Ataque.TODOS[c.ataque].habilidad))
            return;
        HitResult h = mc.hitResult;
        if (c.presa < 0 && h != null && (h.getType() == HitResult.Type.ENTITY && h instanceof net.minecraft.world.phys.EntityHitResult e && !(e.getEntity() instanceof net.minecraft.world.entity.monster.Enemy)
                && !(e.getEntity() instanceof net.minecraft.world.entity.animal.Animal) || h instanceof BlockHitResult b && h.getType() == HitResult.Type.BLOCK && usable(p.level().getBlockState(b.getBlockPos()))))
            return;
        if (event.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND)
            orden(Ordenes.ATACAR, 0);
        event.setCanceled(true);
        event.setSwingHand(false);
    }

    /** Lo que daría cada cosa al absorberla. */
    @SubscribeEvent
    public static void alMirar(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent event) {
        if (Cuerpo.alien(event.getEntity()) == null)
            return;
        com.voltaje.enjambre.ser.Alimento.Da d = com.voltaje.enjambre.ser.Alimento.de(event.getItemStack());
        if (d == null)
            return;
        String m = d.masa() == Math.round(d.masa()) ? "" + Math.round(d.masa()) : String.format("%.1f", d.masa()).replace('.', ',');
        var t = net.minecraft.network.chat.Component.translatable("tooltip.voltaje_enjambre.da", m);
        if (d.materia() != null)
            t.append(net.minecraft.network.chat.Component.translatable("tooltip.voltaje_enjambre.materia", d.cuanta(), d.materia().texto()));
        event.getToolTip().add(t.withStyle(net.minecraft.ChatFormatting.DARK_AQUA));
    }

    /** Mientras se junta, quieto. Y con el martillo en alto, casi. */
    @SubscribeEvent
    public static void alMoverse(MovementInputUpdateEvent event) {
        Cuerpo c = Cuerpo.alien(event.getEntity());
        if (c == null)
            return;
        var i = event.getInput();
        if (!c.formado() || c.calambre > 0 && !event.getEntity().getAbilities().flying) {
            i.forwardImpulse = i.leftImpulse = 0;
            i.jumping = false;
            // enredado en una red sí puede agacharse: hecho un charco se escapa
            i.shiftKeyDown &= c.formado();
        } else if (c.liquido && event.getEntity().isVisuallyCrawling()) {
            // debajo de algo bajo el juego cree que va a gatas: un charco no frena por eso
            i.forwardImpulse /= 0.3f;
            i.leftImpulse /= 0.3f;
        } else if (c.golpe > 0) {
            i.forwardImpulse *= 0.35f;
            i.leftImpulse *= 0.35f;
            i.jumping = false;
        }
    }
}
