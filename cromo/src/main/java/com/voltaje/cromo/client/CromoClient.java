package com.voltaje.cromo.client;

import com.voltaje.cromo.ciudad.AerococheItem;
import com.voltaje.cromo.ciudad.Ciudad;
import com.voltaje.cromo.ciudad.CiudadItems;
import com.voltaje.cromo.ciudad.CiudadanoEntity;
import com.voltaje.cromo.ciber.Ciber;
import com.voltaje.cromo.client.ciber.AvatarCapa;
import com.voltaje.cromo.client.ciber.Bichos;
import com.voltaje.cromo.client.ciber.CiberCliente;
import com.voltaje.cromo.client.ciber.CieloCiber;
import com.voltaje.cromo.client.ciudad.AerococheCliente;
import com.voltaje.cromo.client.ciudad.AerococheRenderer;
import com.voltaje.cromo.client.ciudad.CieloCiudad;
import com.voltaje.cromo.client.ciudad.CiudadCliente;
import com.voltaje.cromo.CromoItems;
import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.gente.Cromado;
import com.voltaje.cromo.item.ImplanteItem;
import com.voltaje.cromo.moto.MotoEntity;
import com.voltaje.cromo.moto.MotoItem;
import com.voltaje.cromo.ponder.CromoPonderPlugin;

import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ItemLike;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** Lo que se apunta al arrancar el juego: dibujos, teclas y lo que sale en pantalla. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class CromoClient {

    private CromoClient() {
    }

    @SubscribeEvent
    public static void alArrancar(FMLClientSetupEvent event) {
        PonderIndex.addPlugin(new CromoPonderPlugin());
        event.enqueueWork(() -> ItemProperties.register(CiudadItems.AEROCOCHE.get(), VoltajeCromo.rl("modelo"), (s, level, e, n) -> AerococheItem.modelo(s) / 2f));
    }

    @SubscribeEvent
    public static void entidades(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(CromoRegistro.ASIENTO.get(), NoopRenderer::new);
        event.registerEntityRenderer(CromoRegistro.MICROMISIL.get(), MicroMisilRenderer::new);
        event.registerEntityRenderer(CromoRegistro.VOLUNTARIO.get(), c -> new GenteRenderer<>(c, e -> "voluntario"));
        event.registerEntityRenderer(CromoRegistro.CIBERPSICOPATA.get(), c -> new GenteRenderer<>(c, Cromado::piel));
        event.registerEntityRenderer(CromoRegistro.PANDILLERO.get(), c -> new GenteRenderer<>(c, Cromado::piel));
        event.registerEntityRenderer(CromoRegistro.JEFE_BANDA.get(), c -> new GenteRenderer<>(c, Cromado::piel));
        event.registerEntityRenderer(CromoRegistro.CIRUJANO.get(), c -> new GenteRenderer<>(c, e -> "cirujano"));
        event.registerEntityRenderer(CromoRegistro.BALA.get(), BalaRenderer::new);
        event.registerEntityRenderer(CromoRegistro.MOTO.get(), MotoRenderer::new);
        event.registerEntityRenderer(CromoRegistro.CIUDADANO.get(), c -> new GenteRenderer<>(c, CiudadanoEntity::piel));
        event.registerEntityRenderer(CromoRegistro.AGENTE.get(), c -> new GenteRenderer<>(c, Cromado::piel));
        event.registerEntityRenderer(CromoRegistro.AEROCOCHE.get(), AerococheRenderer::new);
        Bichos.registrar(event);
    }

    @SubscribeEvent
    public static void modelos(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CromoCapa.CAPA, MallasCromo::crear);
    }

    /** El cromo, encima de los jugadores (y de los zombis y esqueletos, que también lo pueden llevar). */
    @SubscribeEvent
    public static void capas(EntityRenderersEvent.AddLayers event) {
        CromoCapa.olvidar();
        for (PlayerSkin.Model piel : event.getSkins())
            if (event.getSkin(piel) instanceof PlayerRenderer r) {
                r.addLayer(new CromoCapa<>(r, piel == PlayerSkin.Model.SLIM));
                r.addLayer(new AvatarCapa(r));
            }
        CamufladoRenderer.crear(event.getContext());
        for (EntityType<?> tipo : new EntityType<?>[] { EntityType.ZOMBIE, EntityType.HUSK, EntityType.DROWNED, EntityType.SKELETON, EntityType.PIGLIN, EntityType.PIGLIN_BRUTE })
            monstruo(event, tipo);
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static void monstruo(EntityRenderersEvent.AddLayers event, EntityType<?> tipo) {
        if (event.getRenderer((EntityType<? extends LivingEntity>) tipo) instanceof LivingEntityRenderer r && r.getModel() instanceof HumanoidModel)
            r.addLayer(new CromoCapa(r, false));
    }

    @SubscribeEvent
    public static void teclas(RegisterKeyMappingsEvent event) {
        event.register(CromoTeclas.PANEL);
        event.register(CromoTeclas.ZOOM);
        event.register(CromoTeclas.CAMUFLAJE);
        event.register(CromoTeclas.MISILES);
        event.register(CromoTeclas.LENTO);
        event.register(CromoTeclas.FURIA);
        event.register(CromoTeclas.HACKEO);
    }

    @SubscribeEvent
    public static void pantalla(RegisterGuiLayersEvent event) {
        event.registerBelow(VanillaGuiLayers.HOTBAR, VoltajeCromo.rl("vista"), CromoHud::vista);
        event.registerAbove(VanillaGuiLayers.HOTBAR, VoltajeCromo.rl("cuerpo"), CromoHud::cuerpo);
        event.registerAbove(VanillaGuiLayers.HOTBAR, VoltajeCromo.rl("moto"), MotoCliente::dibujar);
        event.registerAbove(VanillaGuiLayers.HOTBAR, VoltajeCromo.rl("aerocoche"), AerococheCliente::dibujar);
        event.registerAbove(VanillaGuiLayers.HOTBAR, VoltajeCromo.rl("ciudad"), CiudadCliente::dibujar);
        event.registerAbove(VanillaGuiLayers.HOTBAR, VoltajeCromo.rl("ciber"), CiberCliente::dibujar);
        event.registerAboveAll(VoltajeCromo.rl("velo_ciber"), CiberCliente::velo);
    }

    @SubscribeEvent
    public static void manos(RegisterClientExtensionsEvent event) {
        event.registerItem(new PistolaCliente(), CromoItems.PISTOLA.get());
    }

    @SubscribeEvent
    public static void cielos(RegisterDimensionSpecialEffectsEvent event) {
        event.register(Ciudad.MUNDO.location(), new CieloCiudad());
        event.register(Ciber.MUNDO.location(), new CieloCiber());
    }

    /** La marca de cada implante, del color de su calidad. */
    @SubscribeEvent
    public static void colores(RegisterColorHandlersEvent.Item event) {
        event.register((s, capa) -> capa == 1 ? 0xFF000000 | ImplanteItem.calidad(s).color : -1,
                CromoItems.IMPLANTES.values().stream().map(i -> (ItemLike) i.get()).toArray(ItemLike[]::new));
        // los neones de la moto guardada, de su color
        event.register((s, capa) -> capa == 1 ? 0xFF000000 | AerococheRenderer.pintura(AerococheItem.color(s)) : capa == 2 ? 0xFF000000 | MotoEntity.neon(AerococheItem.color(s)) : -1, CiudadItems.AEROCOCHE.get());
        event.register((s, capa) -> capa == 1 ? 0xFF000000 | MotoEntity.neon(MotoItem.color(s)) : capa == 2 ? 0xFF000000 | MotoEntity.pintura(MotoItem.color(s)) : -1, CromoItems.MOTO.get());
    }
}
