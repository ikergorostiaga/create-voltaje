package com.voltaje;

import com.voltaje.gui.TipoGui;
import com.voltaje.gui.VoltajeScreen;
import com.voltaje.ponder.VoltajePonderPlugin;

import net.createmod.ponder.foundation.PonderIndex;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/** Cosas que solo existen en el juego (no en servidores): las escenas de Ponder. */
@EventBusSubscriber(modid = Voltaje.MOD_ID, value = Dist.CLIENT)
public class VoltajeClient {

    private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();

    /** Une cada tipo de pantalla con la clase que la dibuja. */
    @SubscribeEvent
    public static void onRegisterScreens(RegisterMenuScreensEvent event) {
        for (TipoGui tipo : TipoGui.values())
            event.register(VoltajeMenus.get(tipo), VoltajeScreen::new);
        event.register(VoltajeMenus.ALMACEN.get(), com.voltaje.client.AlmacenScreen::new);
        event.register(VoltajeMenus.RED.get(), com.voltaje.client.RedScreen::new);
        event.register(VoltajeMenus.TABLETA.get(), com.voltaje.client.TabletaScreen::new);
        event.register(VoltajeMenus.CONSTRUCTORA.get(), com.voltaje.client.ConstructoraScreen::new);
        event.register(VoltajeMenus.LABORATORIO.get(), com.voltaje.client.LaboratorioScreen::new);
    }

    /** La tecla de la mochila. */
    /** El minimapa del casco eléctrico, encima de la barra de objetos. */
    @SubscribeEvent
    public static void onRegisterGuiLayers(net.neoforged.neoforge.client.event.RegisterGuiLayersEvent event) {
        event.registerAbove(net.neoforged.neoforge.client.gui.VanillaGuiLayers.HOTBAR, com.voltaje.client.MinimapaHud.ID,
                com.voltaje.client.MinimapaHud::dibujar);
        event.registerAbove(net.neoforged.neoforge.client.gui.VanillaGuiLayers.HOTBAR, com.voltaje.client.AvionetaCliente.ID,
                com.voltaje.client.AvionetaCliente::dibujar);
        event.registerAbove(net.neoforged.neoforge.client.gui.VanillaGuiLayers.HOTBAR, com.voltaje.client.QuimeraCliente.ID,
                com.voltaje.client.QuimeraCliente::dibujar);
        event.registerBelow(net.neoforged.neoforge.client.gui.VanillaGuiLayers.CHAT, com.voltaje.client.CampanaCliente.ID,
                com.voltaje.client.CampanaCliente::dibujar);
    }

    @SubscribeEvent
    public static void onRegisterKeys(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) {
        event.register(com.voltaje.client.MochilaTecla.TECLA);
        event.register(com.voltaje.client.CampanaCliente.TECLA);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        PonderIndex.addPlugin(new VoltajePonderPlugin());
        // el plano se ve abierto cuando tiene un edificio copiado
        event.enqueueWork(() -> net.minecraft.client.renderer.item.ItemProperties.register(VoltajeItems.PLANO_CONSTRUCCION.get(),
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "escrito"), (s, w, e, n) -> com.voltaje.obra.PlanoItem.ficha(s) == null ? 0 : 1));
    }

    /** Cómo se dibuja el dron de transporte. */
    @SubscribeEvent
    public static void onRegisterRenderers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(com.voltaje.dron.DronRegistro.DRON.get(), com.voltaje.client.DronRenderer::new);
        event.registerEntityRenderer(com.voltaje.dron.DronRegistro.DRON_CONSTRUCTOR.get(), com.voltaje.client.DronConstructorRenderer::new);
        event.registerEntityRenderer(com.voltaje.vehiculo.VehiculoRegistro.PATINETE.get(), com.voltaje.client.PatineteRenderer::new);
        event.registerEntityRenderer(com.voltaje.vehiculo.VehiculoRegistro.COCHE.get(), com.voltaje.client.CocheRenderer::new);
        event.registerEntityRenderer(com.voltaje.vehiculo.VehiculoRegistro.LANCHA.get(), com.voltaje.client.LanchaRenderer::new);
        event.registerEntityRenderer(com.voltaje.vehiculo.VehiculoRegistro.AVIONETA.get(), com.voltaje.client.AvionetaRenderer::new);
        event.registerEntityRenderer(com.voltaje.vehiculo.VehiculoRegistro.VIAJERO.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(com.voltaje.vehiculo.VehiculoRegistro.ROBOT.get(), com.voltaje.client.RobotRenderer::new);
        event.registerEntityRenderer(com.voltaje.genetica.GeneticaRegistro.QUIMERA.get(), com.voltaje.client.QuimeraRenderer::new);
        event.registerEntityRenderer(com.voltaje.central.CentralRegistro.ARGOS.get(), com.voltaje.client.ArgosRenderer::new);
        event.registerEntityRenderer(com.voltaje.central.CentralRegistro.RODADOR.get(), com.voltaje.client.RodadorRenderer::new);
        event.registerEntityRenderer(com.voltaje.central.CentralRegistro.ZOMBI.get(), com.voltaje.client.ZombiIrradiadoRenderer::new);
        event.registerEntityRenderer(com.voltaje.central.CentralRegistro.MISIL.get(), com.voltaje.client.MisilArgosRenderer::new);
    }

    /** El líquido de las muestras de ADN es del color del huevo de ese bicho. */
    @SubscribeEvent
    public static void onItemColors(net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item event) {
        event.register((s, capa) -> {
            var t = capa == 0 ? com.voltaje.genetica.Adn.bicho(s) : null;
            if (t == null)
                return capa == 0 ? 0xFF8A94A0 : 0xFFFFFFFF;
            var huevo = net.minecraft.world.item.SpawnEggItem.byId(t);
            return 0xFF000000 | (huevo == null ? com.voltaje.genetica.Gen.de(t).color : huevo.getColor(0));
        }, VoltajeItems.MUESTRA_ADN.get());
    }

    /** Las piezas 3D del jetpack. */
    @SubscribeEvent
    public static void onLayerDefinitions(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(com.voltaje.client.JetpackModelo.CAPA, com.voltaje.client.JetpackModelo::crear);
    }

    /** Puesto en el pecho, el jetpack se dibuja con su modelo 3D en vez de pintado sobre el cuerpo. */
    @SubscribeEvent
    public static void onClientExtensions(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent event) {
        event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            @Override
            public net.minecraft.client.model.HumanoidModel<?> getHumanoidArmorModel(net.minecraft.world.entity.LivingEntity entity,
                    net.minecraft.world.item.ItemStack stack, net.minecraft.world.entity.EquipmentSlot slot,
                    net.minecraft.client.model.HumanoidModel<?> original) {
                return com.voltaje.client.JetpackModelo.get();
            }
        }, VoltajeItems.JETPACK.get());
        event.registerFluidType(new net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions() {
            @Override
            public net.minecraft.resources.ResourceLocation getStillTexture() {
                return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/hidrogeno_quieto");
            }

            @Override
            public net.minecraft.resources.ResourceLocation getFlowingTexture() {
                return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/hidrogeno_fluyendo");
            }
        }, com.voltaje.hidrogeno.VoltajeFluidos.HIDROGENO_TIPO.get());
        event.registerFluidType(new net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions() {
            @Override
            public net.minecraft.resources.ResourceLocation getStillTexture() {
                return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/biocombustible_quieto");
            }

            @Override
            public net.minecraft.resources.ResourceLocation getFlowingTexture() {
                return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/biocombustible_fluyendo");
            }
        }, com.voltaje.hidrogeno.VoltajeFluidos.BIO_TIPO.get());
        for (var l : com.voltaje.hidrogeno.VoltajeFluidos.LIQUIDOS) {
            String tex = l.metal() ? "metal_fundido" : l.nombre();
            event.registerFluidType(new net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions() {
                @Override
                public net.minecraft.resources.ResourceLocation getStillTexture() {
                    return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/" + tex + "_quieto");
                }

                @Override
                public net.minecraft.resources.ResourceLocation getFlowingTexture() {
                    return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/" + tex + "_fluyendo");
                }

                @Override
                public int getTintColor() {
                    return l.color();
                }
            }, l.tipo().get());
        }
    }

    /** Cambia la capa de los jugadores por una que se esconde con el jetpack puesto, para que se vea. */
    @SubscribeEvent
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static void onAddLayers(net.neoforged.neoforge.client.event.EntityRenderersEvent.AddLayers event) {
        for (net.minecraft.client.resources.PlayerSkin.Model skin : event.getSkins()) {
            Object r = event.getSkin(skin);
            if (!(r instanceof net.minecraft.client.renderer.entity.player.PlayerRenderer renderer))
                continue;
            try {
                java.util.List layers = net.neoforged.fml.util.ObfuscationReflectionHelper.getPrivateValue(
                        net.minecraft.client.renderer.entity.LivingEntityRenderer.class, renderer, "layers");
                for (int i = 0; i < layers.size(); i++)
                    if (layers.get(i).getClass() == net.minecraft.client.renderer.entity.layers.CapeLayer.class)
                        layers.set(i, new com.voltaje.client.CapaSinJetpack(renderer));
            } catch (RuntimeException e) {
                LOGGER.warn("No se pudo cambiar la capa para el jetpack", e);
            }
        }
    }
}
