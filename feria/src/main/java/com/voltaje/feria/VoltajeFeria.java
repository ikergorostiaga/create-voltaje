package com.voltaje.feria;

import java.util.List;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.voltaje.feria.montana.VagonEntity;
import com.voltaje.feria.noria.CabinaEntity;
import com.voltaje.feria.puesto.AlgodonBlockEntity;
import com.voltaje.feria.red.Red;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Voltaje: Feria. Un mod aparte para montar tu propio parque de atracciones: una montaña rusa que diseñas pieza a pieza, una noria, coches de
 * choque y visitantes que pagan por entrar. Necesita Create: Voltaje.
 */
@Mod(VoltajeFeria.MOD_ID)
public class VoltajeFeria {

    public static final String MOD_ID = "voltaje_feria";

    public static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();

    public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MOD_ID).defaultCreativeTab((ResourceKey<CreativeModeTab>) null);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_TABS.register("feria",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.voltaje_feria"))
                    .icon(FeriaBlocks.NORIA::asStack)
                    .displayItems((params, output) -> {
                        output.accept(FeriaBlocks.ESTACION.asStack());
                        output.accept(FeriaItems.TRAMO.asStack());
                        output.accept(FeriaBlocks.NORIA.asStack());
                        output.accept(FeriaBlocks.CHOQUE.asStack());
                        output.accept(FeriaBlocks.PISTA.asStack());
                        for (int c : new int[] { 14, 4, 11, 5, 10, 1 })
                            output.accept(tinte(FeriaItems.AUTO.asStack(), c));
                        output.accept(FeriaBlocks.META.asStack());
                        output.accept(FeriaBlocks.TALLER.asStack());
                        for (int c : new int[] { 14, 11, 4, 5 })
                            output.accept(tinte(FeriaItems.BOLIDO.asStack(), c));
                        for (var b : List.of(FeriaBlocks.ASFALTO, FeriaBlocks.PARRILLA, FeriaBlocks.PIANO, FeriaBlocks.LINEA_META, FeriaBlocks.NEUMATICOS))
                            output.accept(b.asStack());
                        for (var b : List.of(FeriaBlocks.VALLA, FeriaBlocks.COPA_ORO, FeriaBlocks.COPA_PLATA, FeriaBlocks.COPA_BRONCE))
                            output.accept(b.asStack());
                        for (var b : List.of(FeriaBlocks.TAQUILLA, FeriaBlocks.ALGODON, FeriaBlocks.MARTILLO, FeriaBlocks.POSTE))
                            output.accept(b.asStack());
                        for (int s = 0; s < AlgodonBlockEntity.COLORES.length; s++)
                            output.accept(tinte(FeriaItems.ALGODON.asStack(), s));
                        for (int c : new int[] { 14, 1, 4, 5, 3, 11, 10, 6 })
                            output.accept(tinte(FeriaItems.GLOBO.asStack(), c));
                        for (var b : List.of(FeriaBlocks.PELUCHE_CREEPER, FeriaBlocks.PELUCHE_VACA, FeriaBlocks.PELUCHE_DINO, FeriaBlocks.PELUCHE_PATO))
                            output.accept(b.asStack());
                    })
                    .build());

    public VoltajeFeria(IEventBus modEventBus, ModContainer modContainer) {
        REGISTRATE.registerEventListeners(modEventBus);
        FeriaBlocks.register();
        FeriaItems.register();
        FeriaBlockEntities.register();
        FeriaRegistro.register(modEventBus);
        modEventBus.addListener(Red::registrar);
        if (FMLEnvironment.dist.isClient())
            com.voltaje.feria.client.FeriaPartials.init();
        CREATIVE_TABS.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(VoltajeFeria::alBajarse);
    }

    /** Con la atracción en marcha no se baja nadie: la barra de seguridad está echada. */
    private static void alBajarse(EntityMountEvent e) {
        if (!e.isDismounting() || !(e.getEntityMounting() instanceof Player p) || !p.isShiftKeyDown() || !p.isAlive() || p.isSpectator() || e.getEntityBeingMounted().isRemoved())
            return;
        String no = e.getEntityBeingMounted() instanceof VagonEntity v && v.barra() ? "La barra de seguridad está echada: espera a llegar"
                : e.getEntityBeingMounted() instanceof CabinaEntity c && !c.abajo() ? "Espera a que la cabina pase por abajo" : null;
        if (no == null)
            return;
        e.setCanceled(true);
        p.displayClientMessage(Component.literal(no).withStyle(ChatFormatting.YELLOW), true);
    }

    private static ItemStack tinte(ItemStack s, int color) {
        s.set(FeriaRegistro.COLOR.get(), color);
        return s;
    }

    public static ResourceLocation rl(String ruta) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, ruta);
    }
}
