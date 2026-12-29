package com.voltaje.defensa;

import com.voltaje.defensa.client.AsaltoRenderer;
import com.voltaje.defensa.client.CapsulaRenderer;
import com.voltaje.defensa.client.ColosoModel;
import com.voltaje.defensa.client.ColosoRenderer;
import com.voltaje.defensa.client.DefensaPartials;
import com.voltaje.defensa.client.DefensaScreen;
import com.voltaje.defensa.client.DirigibleModel;
import com.voltaje.defensa.client.DirigibleRenderer;
import com.voltaje.defensa.client.DronCentinelaRenderer;
import com.voltaje.defensa.client.EscuderoModel;
import com.voltaje.defensa.client.EscuderoRenderer;
import com.voltaje.defensa.client.ExplosionMisilRenderer;
import com.voltaje.defensa.client.GranadaRenderer;
import com.voltaje.defensa.client.GusanoRenderer;
import com.voltaje.defensa.client.HelicopteroRenderer;
import com.voltaje.defensa.client.MechaRenderer;
import com.voltaje.defensa.client.MedicoRenderer;
import com.voltaje.defensa.client.MeteoritoRenderer;
import com.voltaje.defensa.client.MisilSiloRenderer;
import com.voltaje.defensa.client.NaveNodrizaRenderer;
import com.voltaje.defensa.client.OvniRenderer;
import com.voltaje.defensa.client.PlasmaRenderer;
import com.voltaje.defensa.client.PlatilloRenderer;
import com.voltaje.defensa.client.PozoGravedadRenderer;
import com.voltaje.defensa.client.ProyectilRenderer;
import com.voltaje.defensa.client.RayoOrbitalRenderer;
import com.voltaje.defensa.client.SaboteadorRenderer;
import com.voltaje.defensa.client.SoldadoRenderer;
import com.voltaje.defensa.client.BarcoGuerraRenderer;
import com.voltaje.defensa.client.BarcoPirataRenderer;
import com.voltaje.defensa.client.PirataRenderer;
import com.voltaje.defensa.client.SubmarinoRenderer;
import com.voltaje.defensa.client.TaladradorModel;
import com.voltaje.defensa.client.TaladradorRenderer;
import com.voltaje.defensa.client.TanqueRenderer;
import com.voltaje.defensa.client.TitanRenderer;
import com.voltaje.defensa.ponder.DefensaPonderPlugin;

import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/** Cosas que solo existen en el juego (no en servidores): pantallas y cómo se dibujan las entidades. */
@EventBusSubscriber(modid = VoltajeDefensa.MOD_ID, value = Dist.CLIENT)
public class DefensaClient {

    @SubscribeEvent
    public static void alEmpezar(FMLClientSetupEvent event) {
        PonderIndex.addPlugin(new DefensaPonderPlugin());
        // el escudo se levanta al usarlo, como el normal
        event.enqueueWork(() -> ItemProperties.register(DefensaItems.ESCUDO_ELECTRICO.get(), ResourceLocation.withDefaultNamespace("blocking"),
                (s, level, quien, n) -> quien != null && quien.isUsingItem() && quien.getUseItem() == s ? 1 : 0));
    }

    @SubscribeEvent
    public static void pantallas(RegisterMenuScreensEvent event) {
        event.register(DefensaRegistro.MENU.get(), DefensaScreen::new);
    }

    @SubscribeEvent
    public static void entidades(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(DefensaRegistro.COLOSO.get(), ColosoRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.PROYECTIL_MORTERO.get(), c -> new ProyectilRenderer<>(c, DefensaPartials.PROYECTIL));
        event.registerEntityRenderer(DefensaRegistro.MISIL.get(), c -> new ProyectilRenderer<>(c, DefensaPartials.MISIL));
        event.registerEntityRenderer(DefensaRegistro.OBUS.get(), c -> new ProyectilRenderer<>(c, DefensaPartials.OBUS));
        event.registerEntityRenderer(DefensaRegistro.BOMBA.get(), c -> new ProyectilRenderer<>(c, DefensaPartials.BOMBA));
        event.registerEntityRenderer(DefensaRegistro.TALADRADOR.get(), TaladradorRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.ESCUDERO.get(), EscuderoRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.DIRIGIBLE.get(), DirigibleRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.DRON.get(), DronCentinelaRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.RAYO_ORBITAL.get(), RayoOrbitalRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.ASIENTO.get(), NoopRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.GRANADA.get(), GranadaRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.POZO_GRAVEDAD.get(), PozoGravedadRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.COHETE.get(), c -> new ProyectilRenderer<>(c, DefensaPartials.MISIL));
        event.registerEntityRenderer(DefensaRegistro.MECHA.get(), MechaRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.TANQUE.get(), TanqueRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.HELICOPTERO.get(), HelicopteroRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.SUBMARINO.get(), SubmarinoRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.BARCO_GUERRA.get(), BarcoGuerraRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.BALANDRA.get(), BarcoPirataRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.GALEON.get(), BarcoPirataRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.PIRATA.get(), PirataRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.BOLA_CANON.get(), c -> new ProyectilRenderer<>(c, DefensaPartials.BOLA_CANON));
        event.registerEntityRenderer(DefensaRegistro.TORPEDO.get(), c -> new ProyectilRenderer<>(c, DefensaPartials.TORPEDO));
        event.registerEntityRenderer(DefensaRegistro.CAPSULA.get(), CapsulaRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.SOLDADO.get(), SoldadoRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.MEDICO.get(), MedicoRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.SABOTEADOR.get(), SaboteadorRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.GUSANO.get(), GusanoRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.ASALTO.get(), AsaltoRenderer::soldado);
        event.registerEntityRenderer(DefensaRegistro.COMANDANTE.get(), AsaltoRenderer::comandante);
        event.registerEntityRenderer(DefensaRegistro.TITAN.get(), TitanRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.OVNI.get(), OvniRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.PLATILLO.get(), PlatilloRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.MARCIANO.get(), AsaltoRenderer::marciano);
        event.registerEntityRenderer(DefensaRegistro.NAVE_NODRIZA.get(), NaveNodrizaRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.PLASMA.get(), PlasmaRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.METEORITO.get(), MeteoritoRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.MISIL_SILO.get(), MisilSiloRenderer::new);
        event.registerEntityRenderer(DefensaRegistro.EXPLOSION_MISIL.get(), ExplosionMisilRenderer::new);
    }

    @SubscribeEvent
    public static void capas(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ColosoModel.CAPA, ColosoModel::crear);
        event.registerLayerDefinition(TaladradorModel.CAPA, TaladradorModel::crear);
        event.registerLayerDefinition(EscuderoModel.CAPA, EscuderoModel::crear);
        event.registerLayerDefinition(DirigibleModel.CAPA, DirigibleModel::crear);
    }
}
