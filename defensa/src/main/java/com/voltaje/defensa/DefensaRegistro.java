package com.voltaje.defensa;

import java.util.function.Supplier;

import com.voltaje.TieneEnergia;
import com.voltaje.defensa.gui.DefensaMenu;
import com.voltaje.defensa.nucleo.ColosoEntity;
import com.voltaje.defensa.proyectil.MisilEntity;
import com.voltaje.defensa.proyectil.ProyectilMorteroEntity;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Lo que no son bloques ni objetos: entidades, sonidos, la pantalla y las conexiones con otros mods (energía, tolvas...). */
public class DefensaRegistro {

    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, VoltajeDefensa.MOD_ID);
    private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, VoltajeDefensa.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, VoltajeDefensa.MOD_ID);

    public static final Supplier<MenuType<DefensaMenu>> MENU = MENUS.register("defensa",
            () -> IMenuTypeExtension.create(DefensaMenu::fromNetwork));

    // ---------------------------------------------------------------- entidades

    public static final DeferredHolder<EntityType<?>, EntityType<ColosoEntity>> COLOSO = ENTIDADES.register("coloso_asedio",
            () -> EntityType.Builder.<ColosoEntity>of(ColosoEntity::new, MobCategory.MONSTER)
                    .sized(1.7f, 3.2f)
                    .eyeHeight(2.8f)
                    .clientTrackingRange(10)
                    .fireImmune()
                    .build("coloso_asedio"));

    public static final DeferredHolder<EntityType<?>, EntityType<ProyectilMorteroEntity>> PROYECTIL_MORTERO = ENTIDADES.register("proyectil_mortero",
            () -> EntityType.Builder.<ProyectilMorteroEntity>of(ProyectilMorteroEntity::new, MobCategory.MISC)
                    .sized(0.35f, 0.35f)
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .noSummon()
                    .noSave()
                    .build("proyectil_mortero"));

    public static final DeferredHolder<EntityType<?>, EntityType<MisilEntity>> MISIL = ENTIDADES.register("misil",
            () -> EntityType.Builder.<MisilEntity>of(MisilEntity::new, MobCategory.MISC)
                    .sized(0.35f, 0.35f)
                    .clientTrackingRange(10)
                    .updateInterval(3)
                    .noSummon()
                    .noSave()
                    .build("misil"));

    // ---------------------------------------------------------------- sonidos (herramientas/sonidos/sonidos_defensa.py)

    public static final Supplier<SoundEvent> SON_BALA = sonido("ametralladora");
    public static final Supplier<SoundEvent> SON_HIELO = sonido("criogenica");
    public static final Supplier<SoundEvent> SON_LLAMAS = sonido("lanzallamas");
    public static final Supplier<SoundEvent> SON_MORTERO = sonido("mortero");
    public static final Supplier<SoundEvent> SON_MISIL = sonido("misil");
    public static final Supplier<SoundEvent> SON_CUERNO = sonido("cuerno_oleada");
    public static final Supplier<SoundEvent> SON_NUCLEO_GOLPE = sonido("nucleo_golpe");
    public static final Supplier<SoundEvent> SON_CALAMBRE = sonido("calambre");
    public static final Supplier<SoundEvent> SON_HUMO = sonido("mina_humo");

    private static Supplier<SoundEvent> sonido(String nombre) {
        return SONIDOS.register(nombre,
                () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, nombre)));
    }

    // ----------------------------------------------------------------

    public static void register(IEventBus bus) {
        ENTIDADES.register(bus);
        SONIDOS.register(bus);
        MENUS.register(bus);
        bus.addListener(DefensaRegistro::atributos);
        bus.addListener(DefensaRegistro::capacidades);
    }

    private static void atributos(EntityAttributeCreationEvent event) {
        event.put(COLOSO.get(), ColosoEntity.atributos().build());
    }

    private static <T extends BlockEntity & TieneEnergia> void energia(RegisterCapabilitiesEvent event, BlockEntityType<T> tipo) {
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, tipo, (be, cara) -> be.getEnergyStorage());
    }

    private static <T extends MaquinaGranja> void maquina(RegisterCapabilitiesEvent event, BlockEntityType<T> tipo) {
        energia(event, tipo);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, tipo, (be, cara) -> be.getItemHandler());
    }

    /** Los cables, tolvas y tuberías ven estos bloques por aquí. */
    private static void capacidades(RegisterCapabilitiesEvent event) {
        energia(event, DefensaBlockEntities.NUCLEO.get());
        energia(event, DefensaBlockEntities.RADAR_BASE.get());
        energia(event, DefensaBlockEntities.CENTRO_MANDO.get());
        energia(event, DefensaBlockEntities.ALAMBRADA.get());
        energia(event, DefensaBlockEntities.MINA_ELECTRICA.get());
        energia(event, DefensaBlockEntities.LANZALLAMAS.get());
        energia(event, DefensaBlockEntities.CRIOGENICA.get());
        maquina(event, DefensaBlockEntities.AMETRALLADORA.get());
        maquina(event, DefensaBlockEntities.MORTERO.get());
        maquina(event, DefensaBlockEntities.ANTIAEREA.get());
        maquina(event, DefensaBlockEntities.FABRICA.get());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, DefensaBlockEntities.LANZALLAMAS.get(), (be, cara) -> be.getFluidHandler());
    }
}
