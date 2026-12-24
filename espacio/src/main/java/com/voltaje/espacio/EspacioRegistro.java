package com.voltaje.espacio;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeComponents;
import com.voltaje.espacio.carga.CoheteCargaEntity;
import com.voltaje.espacio.carga.RegistroCarga;
import com.voltaje.espacio.carga.TorreCargaMenu;
import com.voltaje.espacio.cohete.CoheteLunarEntity;
import com.voltaje.espacio.cohete.CoheteMarcianoEntity;
import com.voltaje.espacio.luna.MeteoritoLunarEntity;
import com.voltaje.espacio.luna.SueloLunar;
import com.voltaje.espacio.marte.SueloMarciano;
import com.voltaje.espacio.propulsores.Propulsores;
import com.voltaje.espacio.rover.RoverEntity;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.energy.ComponentEnergyStorage;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Lo que no son bloques ni objetos: entidades, sonidos, el terreno de la Luna y las conexiones con otros mods. */
public class EspacioRegistro {

    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, VoltajeEspacio.MOD_ID);
    private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, VoltajeEspacio.MOD_ID);
    private static final DeferredRegister<ParticleType<?>> PARTICULAS = DeferredRegister.create(Registries.PARTICLE_TYPE, VoltajeEspacio.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends DensityFunction>> TERRENOS = DeferredRegister.create(Registries.DENSITY_FUNCTION_TYPE, VoltajeEspacio.MOD_ID);
    private static final DeferredRegister.DataComponents COMPONENTES = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, VoltajeEspacio.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, VoltajeEspacio.MOD_ID);
    private static final DeferredRegister<ArmorMaterial> ARMADURAS = DeferredRegister.create(Registries.ARMOR_MATERIAL, VoltajeEspacio.MOD_ID);

    static {
        TERRENOS.register("suelo_lunar", () -> SueloLunar.MAPA);
        TERRENOS.register("suelo_marciano", () -> SueloMarciano.MAPA);
    }

    // ---------------------------------------------------------------- componentes, armadura y partículas

    /** Los segundos de aire que quedan en un traje o en una bombona. */
    public static final Supplier<DataComponentType<Integer>> OXIGENO = COMPONENTES.registerComponentType("oxigeno",
            b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    /** La gasolina de un cohete guardado, en mB. */
    public static final Supplier<DataComponentType<Integer>> GASOLINA = COMPONENTES.registerComponentType("gasolina",
            b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Si la mochila del traje lleva propulsores. */
    public static final Supplier<DataComponentType<Boolean>> PROPULSORES = COMPONENTES.registerComponentType("propulsores",
            b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

    /** Si una pieza del traje va reforzada con wolframio. */
    public static final Supplier<DataComponentType<Boolean>> BLINDADO = COMPONENTES.registerComponentType("blindado",
            b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> TRAJE = ARMADURAS.register("espacial", () -> {
        EnumMap<ArmorItem.Type, Integer> defensa = new EnumMap<>(ArmorItem.Type.class);
        defensa.put(ArmorItem.Type.HELMET, 3);
        defensa.put(ArmorItem.Type.CHESTPLATE, 6);
        defensa.put(ArmorItem.Type.LEGGINGS, 5);
        defensa.put(ArmorItem.Type.BOOTS, 2);
        defensa.put(ArmorItem.Type.BODY, 6);
        return new ArmorMaterial(defensa, 10, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.EMPTY,
                List.of(new ArmorMaterial.Layer(VoltajeEspacio.rl("espacial"))), 1, 0);
    });

    public static final Supplier<SimpleParticleType> HUELLA = PARTICULAS.register("huella", () -> new SimpleParticleType(true));

    public static final Supplier<SimpleParticleType> RODADA = PARTICULAS.register("rodada", () -> new SimpleParticleType(true));

    /** El polvo de Marte que arrastra el viento. */
    public static final Supplier<SimpleParticleType> POLVO = PARTICULAS.register("polvo_marciano", () -> new SimpleParticleType(true));

    // ---------------------------------------------------------------- menús

    public static final Supplier<MenuType<TorreCargaMenu>> MENU_CARGA = MENUS.register("torre_carga", () -> IMenuTypeExtension.create(TorreCargaMenu::deRed));

    // ---------------------------------------------------------------- entidades

    public static final DeferredHolder<EntityType<?>, EntityType<CoheteLunarEntity>> COHETE = ENTIDADES.register("cohete_lunar",
            () -> EntityType.Builder.<CoheteLunarEntity>of(CoheteLunarEntity::new, MobCategory.MISC)
                    .sized(2.3f, 9.2f)
                    .clientTrackingRange(24)
                    .updateInterval(1)
                    .fireImmune()
                    .build("cohete_lunar"));

    public static final DeferredHolder<EntityType<?>, EntityType<CoheteMarcianoEntity>> COHETE_MARCIANO = ENTIDADES.register("cohete_marciano",
            () -> EntityType.Builder.<CoheteMarcianoEntity>of(CoheteMarcianoEntity::new, MobCategory.MISC)
                    .sized(2.9f, 14)
                    .clientTrackingRange(28)
                    .updateInterval(1)
                    .fireImmune()
                    .build("cohete_marciano"));

    public static final DeferredHolder<EntityType<?>, EntityType<CoheteCargaEntity>> COHETE_CARGA = ENTIDADES.register("cohete_carga",
            () -> EntityType.Builder.<CoheteCargaEntity>of(CoheteCargaEntity::new, MobCategory.MISC)
                    .sized(2, 6.6f)
                    .clientTrackingRange(24)
                    .updateInterval(1)
                    .fireImmune()
                    .build("cohete_carga"));

    public static final DeferredHolder<EntityType<?>, EntityType<RoverEntity>> ROVER = ENTIDADES.register("rover",
            () -> EntityType.Builder.<RoverEntity>of(RoverEntity::new, MobCategory.MISC)
                    .sized(2.6f, 2.3f)
                    .clientTrackingRange(12)
                    .updateInterval(2)
                    .fireImmune()
                    .build("rover"));

    public static final DeferredHolder<EntityType<?>, EntityType<MeteoritoLunarEntity>> METEORITO = ENTIDADES.register("meteorito_lunar",
            () -> EntityType.Builder.<MeteoritoLunarEntity>of(MeteoritoLunarEntity::new, MobCategory.MISC)
                    .sized(1, 1)
                    .clientTrackingRange(12)
                    .updateInterval(1)
                    .fireImmune()
                    .build("meteorito_lunar"));

    // ---------------------------------------------------------------- sonidos

    public static final Supplier<SoundEvent> SON_DESPEGUE = sonido("despegue");
    public static final Supplier<SoundEvent> SON_MOTOR = sonido("motor_cohete");
    public static final Supplier<SoundEvent> SON_ATERRIZAJE = sonido("aterrizaje");
    public static final Supplier<SoundEvent> SON_CUENTA = sonido("cuenta_cohete");
    public static final Supplier<SoundEvent> SON_AIRE = sonido("aire");
    public static final Supplier<SoundEvent> SON_POCO_AIRE = sonido("poco_aire");
    public static final Supplier<SoundEvent> SON_GRAVEDAD = sonido("gravedad");
    public static final Supplier<SoundEvent> SON_HELIO = sonido("helio");
    public static final Supplier<SoundEvent> SON_METEORITO = sonido("meteorito");
    public static final Supplier<SoundEvent> SON_COMPUERTA = sonido("compuerta");
    public static final Supplier<SoundEvent> SON_PROPULSOR = sonido("propulsor");
    public static final Supplier<SoundEvent> SON_ROVER = sonido("rover");
    public static final Supplier<SoundEvent> SON_VIENTO = sonido("viento_marte");

    private static Supplier<SoundEvent> sonido(String nombre) {
        return SONIDOS.register(nombre, () -> SoundEvent.createVariableRangeEvent(VoltajeEspacio.rl(nombre)));
    }

    // ----------------------------------------------------------------

    public static void register(IEventBus bus) {
        ENTIDADES.register(bus);
        SONIDOS.register(bus);
        PARTICULAS.register(bus);
        TERRENOS.register(bus);
        COMPONENTES.register(bus);
        ARMADURAS.register(bus);
        MENUS.register(bus);
        bus.addListener((RegisterTicketControllersEvent e) -> e.register(RegistroCarga.CONTROLADOR));
        bus.addListener(EspacioRegistro::capacidades);
    }

    private static <T extends BlockEntity & TieneEnergia> void energia(RegisterCapabilitiesEvent event, BlockEntityType<T> tipo) {
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, tipo, (be, cara) -> be.getEnergyStorage());
    }

    /** Los cables, tolvas y tuberías ven estos bloques por aquí. */
    private static void capacidades(RegisterCapabilitiesEvent event) {
        energia(event, EspacioBlockEntities.GENERADOR_OXIGENO.get());
        energia(event, EspacioBlockEntities.GENERADOR_GRAVEDAD.get());
        energia(event, EspacioBlockEntities.GENERADOR_HELIO.get());
        energia(event, EspacioBlockEntities.HUERTO.get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, EspacioBlockEntities.HUERTO.get(), (be, cara) -> be.objetos());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, EspacioBlockEntities.GENERADOR_OXIGENO.get(), (be, cara) -> be.fluidos());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, EspacioBlockEntities.GENERADOR_OXIGENO.get(), (be, cara) -> be.objetos());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, EspacioBlockEntities.GENERADOR_HELIO.get(), (be, cara) -> be.objetos());
        // el cohete se llena también con bidones y con tuberías que den a entidades
        event.registerEntity(Capabilities.FluidHandler.ENTITY, COHETE.get(), (cohete, lado) -> cohete.deposito());
        event.registerEntity(Capabilities.FluidHandler.ENTITY, COHETE_MARCIANO.get(), (cohete, lado) -> cohete.deposito());
        event.registerEntity(Capabilities.FluidHandler.ENTITY, COHETE_CARGA.get(), (cohete, lado) -> cohete.deposito());
        energia(event, EspacioBlockEntities.TORRE_CARGA.get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, EspacioBlockEntities.TORRE_CARGA.get(), (be, cara) -> be.objetos());
        event.registerEntity(Capabilities.EnergyStorage.ENTITY, ROVER.get(), (rover, lado) -> rover);
        // los objetos que se cargan: el rover guardado, y la mochila si lleva propulsores
        event.registerItem(Capabilities.EnergyStorage.ITEM, (s, nada) -> new ComponentEnergyStorage(s, VoltajeComponents.ENERGIA.get(),
                EspacioItems.ROVER.get().getCapacidad(), EspacioItems.ROVER.get().getMaxTransferencia(), 0), EspacioItems.ROVER.get());
        event.registerItem(Capabilities.EnergyStorage.ITEM, (s, nada) -> Propulsores.tiene(s) ? new ComponentEnergyStorage(s, VoltajeComponents.ENERGIA.get(),
                Propulsores.CAPACIDAD, Propulsores.ENTRADA, 0) : null, EspacioItems.PECHERA.get());
    }
}
