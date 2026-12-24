package com.voltaje.espacio.client;

import java.util.List;

import com.voltaje.espacio.EspacioItems;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.luna.Luna;
import com.voltaje.espacio.marte.Marte;
import com.voltaje.espacio.oxigeno.TrajeEspacialItem;
import com.voltaje.espacio.ponder.EspacioPonderPlugin;
import com.voltaje.espacio.propulsores.Propulsores;

import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Cosas que solo existen en el juego (no en servidores): cómo se dibuja todo, los cielos y las ayudas. */
public final class EspacioClient {

    private EspacioClient() {
    }

    @EventBusSubscriber(modid = VoltajeEspacio.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static final class AlCargar {

        private AlCargar() {
        }

        @SubscribeEvent
        public static void alEmpezar(FMLClientSetupEvent event) {
            PonderIndex.addPlugin(new EspacioPonderPlugin());
            // el icono de las piezas blindadas
            event.enqueueWork(() -> {
                for (var i : List.of(EspacioItems.CASCO, EspacioItems.PECHERA, EspacioItems.PANTALONES, EspacioItems.BOTAS))
                    ItemProperties.register(i.get(), VoltajeEspacio.rl("blindado"), (s, nivel, quien, semilla) -> TrajeEspacialItem.blindado(s) ? 1 : 0);
            });
        }

        @SubscribeEvent
        public static void entidades(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(EspacioRegistro.COHETE.get(), CoheteRenderer::new);
            event.registerEntityRenderer(EspacioRegistro.COHETE_MARCIANO.get(), CoheteMarcianoRenderer::new);
            event.registerEntityRenderer(EspacioRegistro.COHETE_CARGA.get(), CoheteCargaRenderer::new);
            event.registerEntityRenderer(EspacioRegistro.ROVER.get(), RoverRenderer::new);
            event.registerEntityRenderer(EspacioRegistro.METEORITO.get(), MeteoritoRenderer::new);
        }

        @SubscribeEvent
        public static void capas(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(TrajeModelo.CAPA, TrajeModelo::crear);
        }

        @SubscribeEvent
        public static void cielos(RegisterDimensionSpecialEffectsEvent event) {
            event.register(Luna.MUNDO.location(), new CieloLunar());
            event.register(Marte.MUNDO.location(), new CieloMarciano());
        }

        @SubscribeEvent
        public static void menus(RegisterMenuScreensEvent event) {
            event.register(EspacioRegistro.MENU_CARGA.get(), TorreCargaScreen::new);
        }

        @SubscribeEvent
        public static void particulas(RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(EspacioRegistro.HUELLA.get(), d -> new HuellaParticle.Fabrica(0.17f, 1600, d));
            event.registerSpriteSet(EspacioRegistro.POLVO.get(), PolvoParticle.Fabrica::new);
            event.registerSpriteSet(EspacioRegistro.RODADA.get(), d -> new HuellaParticle.Fabrica(0.36f, 1200, d));
        }

        @SubscribeEvent
        public static void pantalla(RegisterGuiLayersEvent event) {
            event.registerAbove(VanillaGuiLayers.HOTBAR, VoltajeEspacio.rl("aire"), OxigenoHud::dibujar);
            event.registerAbove(VanillaGuiLayers.HOTBAR, VoltajeEspacio.rl("cohete"), CoheteCliente::dibujar);
            event.registerAbove(VanillaGuiLayers.HOTBAR, VoltajeEspacio.rl("rover"), RoverCliente::dibujar);
        }

        /** Puesto, el traje se dibuja con su modelo 3D (menos los pantalones). */
        @SubscribeEvent
        public static void extensiones(RegisterClientExtensionsEvent event) {
            event.registerItem(new IClientItemExtensions() {
                @Override
                public HumanoidModel<?> getHumanoidArmorModel(LivingEntity quien, ItemStack stack, EquipmentSlot hueco, HumanoidModel<?> original) {
                    return hueco == EquipmentSlot.LEGS ? original : TrajeModelo.get(Propulsores.tiene(stack));
                }
            }, EspacioItems.CASCO.get(), EspacioItems.PECHERA.get(), EspacioItems.BOTAS.get());
        }
    }

    // ------------------------------------------------------------------ mientras se juega

    @EventBusSubscriber(modid = VoltajeEspacio.MOD_ID, value = Dist.CLIENT)
    public static final class AlJugar {

        private static final String PASOS = VoltajeEspacio.MOD_ID + "_pasos";

        private AlJugar() {
        }

        @SubscribeEvent
        public static void cadaTick(PlayerTickEvent.Post event) {
            Player p = event.getEntity();
            if (!p.level().isClientSide)
                return;
            huellas(p);
            if (p instanceof LocalPlayer yo)
                flotar(yo);
        }

        /** Sin gravedad, la tecla de saltar empuja hacia arriba y la de agacharse hacia abajo. */
        private static void flotar(LocalPlayer p) {
            if (p.getAbilities().flying || p.isPassenger() || p.isInWater() || p.getAttributeValue(Attributes.GRAVITY) > 1e-4)
                return;
            double y = (p.input.jumping ? 0.014 : 0) - (p.input.shiftKeyDown ? 0.014 : 0);
            Vec3 v = p.getDeltaMovement();
            // sin tocar nada se va frenando, para poder quedarse quieto en el aire
            p.setDeltaMovement(v.x, y == 0 ? v.y * 0.94 : Mth.clamp(v.y + y, -0.22, 0.22), v.z);
        }

        /** Cada paso en el polvo de la Luna (o en la arena de Marte) deja su pisada. */
        private static void huellas(Player p) {
            if (!p.onGround() || p.isPassenger() || p.isSpectator())
                return;
            var datos = p.getPersistentData();
            Vec3 antes = new Vec3(datos.getDouble(PASOS + "x"), 0, datos.getDouble(PASOS + "z"));
            if (antes.distanceToSqr(p.getX(), 0, p.getZ()) < 0.6 || !p.level().getBlockState(BlockPos.containing(p.getX(), p.getY() - 0.1, p.getZ())).is(Luna.POLVO))
                return;
            int pie = datos.getInt(PASOS) == 1 ? -1 : 1;
            double rumbo = Math.atan2(-(p.getX() - antes.x), p.getZ() - antes.z);
            if (antes.distanceToSqr(p.getX(), 0, p.getZ()) > 9)
                rumbo = p.yBodyRot * Mth.DEG_TO_RAD;
            datos.putDouble(PASOS + "x", p.getX());
            datos.putDouble(PASOS + "z", p.getZ());
            datos.putInt(PASOS, pie);
            // cada pie a su lado
            p.level().addParticle(EspacioRegistro.HUELLA.get(), true, p.getX() + Math.cos(rumbo) * 0.13 * pie, p.getY() + 0.012 + p.getRandom().nextDouble() * 0.006, p.getZ() + Math.sin(rumbo) * 0.13 * pie,
                    rumbo, 0, pie);
        }
    }
}
