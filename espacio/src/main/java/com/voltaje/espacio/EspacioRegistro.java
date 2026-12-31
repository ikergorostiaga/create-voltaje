package com.voltaje.espacio;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeComponents;
import com.voltaje.espacio.alien.AcidoEntity;
import com.voltaje.espacio.alien.LarvaEntity;
import com.voltaje.espacio.alien.NidoFeature;
import com.voltaje.espacio.alien.ReinaEntity;
import com.voltaje.espacio.alien.SelenitaEntity;
import com.voltaje.espacio.asteroides.CorazonFeature;
import com.voltaje.espacio.asteroides.DronMineroEntity;
import com.voltaje.espacio.asteroides.NaveMineraEntity;
import com.voltaje.espacio.asteroides.SueloAsteroides;
import com.voltaje.espacio.carga.CoheteCargaEntity;
import com.voltaje.espacio.carga.RegistroCarga;
import com.voltaje.espacio.portal.RegistroPortales;
import com.voltaje.espacio.carga.TorreCargaMenu;
import com.voltaje.espacio.cohete.CoheteLunarEntity;
import com.voltaje.espacio.cohete.CoheteMarcianoEntity;
import com.voltaje.espacio.europa.ArponEntity;
import com.voltaje.espacio.europa.BatiscafoEntity;
import com.voltaje.espacio.europa.FondoEuropaFeature;
import com.voltaje.espacio.europa.GeiserFeature;
import com.voltaje.espacio.europa.LeviatanEntity;
import com.voltaje.espacio.europa.MedusaEntity;
import com.voltaje.espacio.europa.PenitentesFeature;
import com.voltaje.espacio.europa.RapeEntity;
import com.voltaje.espacio.europa.SueloEuropa;
import com.voltaje.gigante.PiezaBlockEntity;
import com.voltaje.espacio.luna.MeteoritoLunarEntity;
import com.voltaje.espacio.luna.SueloLunar;
import com.voltaje.espacio.marte.SueloMarciano;
import com.voltaje.espacio.propulsores.Propulsores;
import com.voltaje.espacio.rover.RoverEntity;
import com.voltaje.espacio.venus.CangrejoEntity;
import com.voltaje.espacio.venus.ColonoEntity;
import com.voltaje.espacio.venus.ColosoEntity;
import com.voltaje.espacio.venus.GloboEntity;
import com.voltaje.espacio.venus.GondolaEntity;
import com.voltaje.espacio.venus.JardinFeature;
import com.voltaje.espacio.venus.MantaEntity;
import com.voltaje.espacio.venus.PedruscoEntity;
import com.voltaje.espacio.venus.SueloVenus;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
import net.neoforged.neoforge.energy.ComponentEnergyStorage;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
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
    private static final DeferredRegister<Feature<?>> RASGOS = DeferredRegister.create(Registries.FEATURE, VoltajeEspacio.MOD_ID);
    private static final DeferredRegister<ArmorMaterial> ARMADURAS = DeferredRegister.create(Registries.ARMOR_MATERIAL, VoltajeEspacio.MOD_ID);

    static {
        TERRENOS.register("suelo_lunar", () -> SueloLunar.MAPA);
        TERRENOS.register("suelo_marciano", () -> SueloMarciano.MAPA);
        TERRENOS.register("suelo_europa", () -> SueloEuropa.MAPA);
        TERRENOS.register("suelo_asteroides", () -> SueloAsteroides.MAPA);
        TERRENOS.register("suelo_venus", () -> SueloVenus.MAPA);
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

    /** Si el casco lleva montado el visor abisal. */
    public static final Supplier<DataComponentType<Boolean>> VISOR = COMPONENTES.registerComponentType("visor",
            b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
    /** Si una pieza del traje lleva placas térmicas, para el suelo de Venus. */
    public static final Supplier<DataComponentType<Boolean>> TERMICO = COMPONENTES.registerComponentType("termico",
            b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
    /** Lo que le falta al casco de un batiscafo guardado, de 0 (entero) a 100. */
    public static final Supplier<DataComponentType<Integer>> CASCO_ROTO = COMPONENTES.registerComponentType("casco_roto",
            b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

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

    public static final DeferredHolder<EntityType<?>, EntityType<LarvaEntity>> LARVA = ENTIDADES.register("larva_selenita",
            () -> EntityType.Builder.<LarvaEntity>of(LarvaEntity::new, MobCategory.MONSTER).sized(0.7f, 0.5f).eyeHeight(0.3f).clientTrackingRange(8).build("larva_selenita"));

    public static final DeferredHolder<EntityType<?>, EntityType<SelenitaEntity>> SELENITA = ENTIDADES.register("selenita",
            () -> EntityType.Builder.<SelenitaEntity>of(SelenitaEntity::new, MobCategory.MONSTER).sized(0.8f, 1.95f).eyeHeight(1.7f).clientTrackingRange(8).build("selenita"));

    public static final DeferredHolder<EntityType<?>, EntityType<ReinaEntity>> REINA = ENTIDADES.register("reina_selenita",
            () -> EntityType.Builder.<ReinaEntity>of(ReinaEntity::new, MobCategory.MONSTER).sized(3, 3.6f).eyeHeight(3.1f).clientTrackingRange(12).fireImmune().build("reina_selenita"));

    public static final DeferredHolder<EntityType<?>, EntityType<AcidoEntity>> ACIDO = ENTIDADES.register("acido_selenita",
            () -> EntityType.Builder.<AcidoEntity>of(AcidoEntity::new, MobCategory.MISC).sized(0.4f, 0.4f).clientTrackingRange(6).updateInterval(2).build("acido_selenita"));

    public static final DeferredHolder<EntityType<?>, EntityType<BatiscafoEntity>> BATISCAFO = ENTIDADES.register("batiscafo",
            () -> EntityType.Builder.<BatiscafoEntity>of(BatiscafoEntity::new, MobCategory.MISC)
                    .sized(2.6f, 2.5f)
                    .clientTrackingRange(12)
                    .updateInterval(2)
                    .fireImmune()
                    .build("batiscafo"));

    public static final DeferredHolder<EntityType<?>, EntityType<ArponEntity>> ARPON = ENTIDADES.register("arpon",
            () -> EntityType.Builder.<ArponEntity>of(ArponEntity::new, MobCategory.MISC).sized(0.4f, 0.4f).clientTrackingRange(8).updateInterval(1).build("arpon"));

    public static final DeferredHolder<EntityType<?>, EntityType<MedusaEntity>> MEDUSA = ENTIDADES.register("medusa_europa",
            () -> EntityType.Builder.<MedusaEntity>of(MedusaEntity::new, MobCategory.WATER_CREATURE).sized(1, 1.3f).eyeHeight(0.7f).clientTrackingRange(8).build("medusa_europa"));

    public static final DeferredHolder<EntityType<?>, EntityType<RapeEntity>> RAPE = ENTIDADES.register("rape_abisal",
            () -> EntityType.Builder.<RapeEntity>of(RapeEntity::new, MobCategory.MONSTER).sized(1.1f, 1.05f).eyeHeight(0.6f).clientTrackingRange(8).build("rape_abisal"));

    public static final DeferredHolder<EntityType<?>, EntityType<LeviatanEntity>> LEVIATAN = ENTIDADES.register("leviatan",
            () -> EntityType.Builder.<LeviatanEntity>of(LeviatanEntity::new, MobCategory.MONSTER).sized(2.4f, 2).eyeHeight(1.2f).clientTrackingRange(16).updateInterval(1).fireImmune().build("leviatan"));

    public static final DeferredHolder<EntityType<?>, EntityType<NaveMineraEntity>> NAVE_MINERA = ENTIDADES.register("nave_minera",
            () -> EntityType.Builder.<NaveMineraEntity>of(NaveMineraEntity::new, MobCategory.MISC)
                    .sized(2.6f, 2)
                    .clientTrackingRange(16)
                    .updateInterval(2)
                    .fireImmune()
                    .build("nave_minera"));

    public static final DeferredHolder<EntityType<?>, EntityType<DronMineroEntity>> DRON_MINERO = ENTIDADES.register("dron_minero",
            () -> EntityType.Builder.<DronMineroEntity>of(DronMineroEntity::new, MobCategory.MONSTER).sized(0.95f, 0.95f).eyeHeight(0.5f).clientTrackingRange(10).updateInterval(2).fireImmune().build("dron_minero"));

    public static final DeferredHolder<EntityType<?>, EntityType<GondolaEntity>> GONDOLA = ENTIDADES.register("gondola",
            () -> EntityType.Builder.<GondolaEntity>of(GondolaEntity::new, MobCategory.MISC).sized(2.6f, 2.9f).clientTrackingRange(20).updateInterval(1).fireImmune().noSave().build("gondola"));

    public static final DeferredHolder<EntityType<?>, EntityType<GloboEntity>> GLOBO = ENTIDADES.register("globo_venusiano",
            () -> EntityType.Builder.<GloboEntity>of(GloboEntity::new, MobCategory.MISC).sized(2.4f, 2.4f).clientTrackingRange(16).updateInterval(2).fireImmune().build("globo_venusiano"));

    public static final DeferredHolder<EntityType<?>, EntityType<CangrejoEntity>> CANGREJO = ENTIDADES.register("cangrejo_escoria",
            () -> EntityType.Builder.<CangrejoEntity>of(CangrejoEntity::new, MobCategory.MONSTER).sized(1.15f, 0.95f).eyeHeight(0.6f).clientTrackingRange(8).fireImmune().build("cangrejo_escoria"));

    public static final DeferredHolder<EntityType<?>, EntityType<MantaEntity>> MANTA = ENTIDADES.register("manta_nubes",
            () -> EntityType.Builder.<MantaEntity>of(MantaEntity::new, MobCategory.CREATURE).sized(2.6f, 0.9f).eyeHeight(0.5f).clientTrackingRange(12).updateInterval(2).build("manta_nubes"));

    public static final DeferredHolder<EntityType<?>, EntityType<ColosoEntity>> COLOSO = ENTIDADES.register("coloso",
            () -> EntityType.Builder.<ColosoEntity>of(ColosoEntity::new, MobCategory.MONSTER).sized(3.4f, 6.8f).eyeHeight(5.9f).clientTrackingRange(14).fireImmune().build("coloso"));

    public static final DeferredHolder<EntityType<?>, EntityType<PedruscoEntity>> PEDRUSCO = ENTIDADES.register("pedrusco",
            () -> EntityType.Builder.<PedruscoEntity>of(PedruscoEntity::new, MobCategory.MISC).sized(1.1f, 1.1f).clientTrackingRange(10).updateInterval(1).fireImmune().build("pedrusco"));

    public static final DeferredHolder<EntityType<?>, EntityType<ColonoEntity>> COLONO = ENTIDADES.register("colono_venus",
            () -> EntityType.Builder.<ColonoEntity>of(ColonoEntity::new, MobCategory.MISC).sized(0.6f, 1.95f).eyeHeight(1.62f).clientTrackingRange(10).build("colono_venus"));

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
    public static final Supplier<SoundEvent> SON_SELENITA = sonido("selenita");
    public static final Supplier<SoundEvent> SON_SELENITA_DANO = sonido("selenita_dano");
    public static final Supplier<SoundEvent> SON_REINA = sonido("reina_rugido");
    public static final Supplier<SoundEvent> SON_ESCUPIR = sonido("escupir");
    public static final Supplier<SoundEvent> SON_GRAVITON = sonido("rayo_gravedad");
    public static final Supplier<SoundEvent> SON_LANZAR = sonido("lanzar_gravedad");

    public static final Supplier<SoundEvent> SON_GEISER = sonido("geiser");
    public static final Supplier<SoundEvent> SON_BATISCAFO = sonido("batiscafo");
    public static final Supplier<SoundEvent> SON_SONAR = sonido("sonar");
    public static final Supplier<SoundEvent> SON_ARPON = sonido("arpon");
    public static final Supplier<SoundEvent> SON_CALAMBRE = sonido("calambre");
    public static final Supplier<SoundEvent> SON_RAPE = sonido("rape");
    public static final Supplier<SoundEvent> SON_LEVIATAN = sonido("leviatan");
    public static final Supplier<SoundEvent> SON_LEVIATAN_CARGA = sonido("leviatan_carga");

    public static final Supplier<SoundEvent> SON_NAVE = sonido("nave_minera");
    public static final Supplier<SoundEvent> SON_LASER_NAVE = sonido("laser_nave");
    public static final Supplier<SoundEvent> SON_DRON = sonido("dron_rebelde");
    public static final Supplier<SoundEvent> SON_DRON_APUNTA = sonido("dron_apunta");
    public static final Supplier<SoundEvent> SON_DRON_DISPARA = sonido("dron_dispara");
    public static final Supplier<SoundEvent> SON_TERRAFORMADOR = sonido("terraformador");
    public static final Supplier<SoundEvent> SON_PORTAL_GIRO = sonido("portal_giro");
    public static final Supplier<SoundEvent> SON_PORTAL_CIERRE = sonido("portal_cierre");
    public static final Supplier<SoundEvent> SON_PORTAL_ABRIR = sonido("portal_abrir");
    public static final Supplier<SoundEvent> SON_PORTAL = sonido("portal");
    public static final Supplier<SoundEvent> SON_PORTAL_PASAR = sonido("portal_pasar");
    public static final Supplier<SoundEvent> SON_PORTAL_CERRAR = sonido("portal_cerrar");

    public static final Supplier<SoundEvent> SON_GONDOLA = sonido("gondola");
    public static final Supplier<SoundEvent> SON_QUEMADOR = sonido("quemador");
    public static final Supplier<SoundEvent> SON_CONDENSADOR = sonido("condensador");
    public static final Supplier<SoundEvent> SON_CANGREJO = sonido("cangrejo");
    public static final Supplier<SoundEvent> SON_MANTA = sonido("manta");
    public static final Supplier<SoundEvent> SON_COLOSO = sonido("coloso");
    public static final Supplier<SoundEvent> SON_COLOSO_GOLPE = sonido("coloso_golpe");
    public static final Supplier<SoundEvent> SON_COLOSO_LANZA = sonido("coloso_lanza");
    public static final Supplier<SoundEvent> SON_VIENTO_VENUS = sonido("viento_venus");
    public static final Supplier<SoundEvent> SON_TRUENO_VENUS = sonido("trueno_venus");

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
        RASGOS.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(LARVA.get(), LarvaEntity.atributos().build());
            e.put(SELENITA.get(), SelenitaEntity.atributos().build());
            e.put(REINA.get(), ReinaEntity.atributos().build());
            e.put(MEDUSA.get(), Squid.createAttributes().build());
            e.put(RAPE.get(), RapeEntity.atributos().build());
            e.put(LEVIATAN.get(), LeviatanEntity.atributos().build());
            e.put(DRON_MINERO.get(), DronMineroEntity.atributos().build());
            e.put(CANGREJO.get(), CangrejoEntity.atributos().build());
            e.put(MANTA.get(), MantaEntity.atributos().build());
            e.put(COLOSO.get(), ColosoEntity.atributos().build());
            e.put(COLONO.get(), ColonoEntity.atributos().build());
        });
        bus.addListener((RegisterSpawnPlacementsEvent e) -> {
            e.register(LARVA.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SelenitaEntity::puedeSalir, RegisterSpawnPlacementsEvent.Operation.REPLACE);
            e.register(SELENITA.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SelenitaEntity::puedeSalir, RegisterSpawnPlacementsEvent.Operation.REPLACE);
            e.register(MEDUSA.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, MedusaEntity::puedeSalir, RegisterSpawnPlacementsEvent.Operation.REPLACE);
            e.register(RAPE.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, RapeEntity::puedeSalir, RegisterSpawnPlacementsEvent.Operation.REPLACE);
            e.register(DRON_MINERO.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, DronMineroEntity::puedeSalir, RegisterSpawnPlacementsEvent.Operation.REPLACE);
            e.register(CANGREJO.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, CangrejoEntity::puedeSalir, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        });
        bus.addListener((RegisterTicketControllersEvent e) -> {
            e.register(RegistroCarga.CONTROLADOR);
            e.register(RegistroPortales.CONTROLADOR);
        });
        bus.addListener(EspacioRegistro::capacidades);
    }

    /** El nido de las cuevas de la Luna. */
    public static final Supplier<Feature<NoneFeatureConfiguration>> NIDO = RASGOS.register("nido_selenita", () -> new NidoFeature(NoneFeatureConfiguration.CODEC));
    /** Los géiseres del hielo de Europa y la vida del fondo de su mar. */
    public static final Supplier<Feature<NoneFeatureConfiguration>> GEISER = RASGOS.register("geiser", () -> new GeiserFeature(NoneFeatureConfiguration.CODEC));
    public static final Supplier<Feature<NoneFeatureConfiguration>> FONDO = RASGOS.register("fondo_europa", () -> new FondoEuropaFeature(NoneFeatureConfiguration.CODEC));
    public static final Supplier<Feature<NoneFeatureConfiguration>> PENITENTES = RASGOS.register("penitentes", () -> new PenitentesFeature(NoneFeatureConfiguration.CODEC));
    /** El hueco del corazón de los asteroides grandes, con el iridio dentro. */
    public static final Supplier<Feature<NoneFeatureConfiguration>> CORAZON_ASTEROIDE = RASGOS.register("corazon_asteroide", () -> new CorazonFeature(NoneFeatureConfiguration.CODEC));

    /** Los jardines de vejigas que flotan sobre las nubes de Venus. */
    public static final Supplier<Feature<NoneFeatureConfiguration>> JARDIN = RASGOS.register("jardin_flotante", () -> new JardinFeature(NoneFeatureConfiguration.CODEC));

    private static <T extends BlockEntity & TieneEnergia> void energia(RegisterCapabilitiesEvent event, BlockEntityType<T> tipo) {
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, tipo, (be, cara) -> be.getEnergyStorage());
    }

    private static <T extends BlockEntity & TieneEnergia & PiezaBlockEntity.Entradas> void gigante(RegisterCapabilitiesEvent event, BlockEntityType<T> tipo) {
        energia(event, tipo);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, tipo, (be, cara) -> be.objetos());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, tipo, (be, cara) -> be.fluidos());
    }

    /** Los cables, tolvas y tuberías ven estos bloques por aquí. */
    private static void capacidades(RegisterCapabilitiesEvent event) {
        energia(event, EspacioBlockEntities.GENERADOR_OXIGENO.get());
        energia(event, EspacioBlockEntities.GENERADOR_GRAVEDAD.get());
        energia(event, EspacioBlockEntities.GENERADOR_HELIO.get());
        energia(event, EspacioBlockEntities.HUERTO.get());
        energia(event, EspacioBlockEntities.GENERADOR_HIDROTERMAL.get());
        // a las gigantes les entra por cualquiera de sus bloques: las piezas las pone Voltaje
        gigante(event, EspacioBlockEntities.TERRAFORMADOR.get());
        energia(event, EspacioBlockEntities.PORTAL.get());
        energia(event, EspacioBlockEntities.CABRESTANTE.get());
        energia(event, EspacioBlockEntities.CORAZON_CIUDAD.get());
        energia(event, EspacioBlockEntities.CONDENSADOR.get());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, EspacioBlockEntities.CONDENSADOR.get(), (be, cara) -> be.fluidos());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, EspacioBlockEntities.CONDENSADOR.get(), (be, cara) -> be.objetos());
        event.registerEntity(Capabilities.EnergyStorage.ENTITY, GLOBO.get(), (globo, lado) -> globo);
        event.registerItem(Capabilities.EnergyStorage.ITEM, (s, nada) -> new ComponentEnergyStorage(s, VoltajeComponents.ENERGIA.get(),
                EspacioItems.GLOBO.get().getCapacidad(), EspacioItems.GLOBO.get().getMaxTransferencia(), 0), EspacioItems.GLOBO.get());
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
        event.registerEntity(Capabilities.EnergyStorage.ENTITY, BATISCAFO.get(), (batiscafo, lado) -> batiscafo);
        event.registerEntity(Capabilities.EnergyStorage.ENTITY, NAVE_MINERA.get(), (nave, lado) -> nave);
        // los objetos que se cargan: el rover guardado, y la mochila si lleva propulsores
        event.registerItem(Capabilities.EnergyStorage.ITEM, (s, nada) -> new ComponentEnergyStorage(s, VoltajeComponents.ENERGIA.get(),
                EspacioItems.ROVER.get().getCapacidad(), EspacioItems.ROVER.get().getMaxTransferencia(), 0), EspacioItems.ROVER.get());
        event.registerItem(Capabilities.EnergyStorage.ITEM, (s, nada) -> Propulsores.tiene(s) ? new ComponentEnergyStorage(s, VoltajeComponents.ENERGIA.get(),
                Propulsores.CAPACIDAD, Propulsores.ENTRADA, 0) : null, EspacioItems.PECHERA.get());
        event.registerItem(Capabilities.EnergyStorage.ITEM, (s, nada) -> new ComponentEnergyStorage(s, VoltajeComponents.ENERGIA.get(),
                EspacioItems.PISTOLA_GRAVEDAD.get().getCapacidad(), EspacioItems.PISTOLA_GRAVEDAD.get().getMaxTransferencia(), 0), EspacioItems.PISTOLA_GRAVEDAD.get());
        event.registerItem(Capabilities.EnergyStorage.ITEM, (s, nada) -> new ComponentEnergyStorage(s, VoltajeComponents.ENERGIA.get(),
                EspacioItems.BATISCAFO.get().getCapacidad(), EspacioItems.BATISCAFO.get().getMaxTransferencia(), 0), EspacioItems.BATISCAFO.get());
        event.registerItem(Capabilities.EnergyStorage.ITEM, (s, nada) -> new ComponentEnergyStorage(s, VoltajeComponents.ENERGIA.get(),
                EspacioItems.NAVE_MINERA.get().getCapacidad(), EspacioItems.NAVE_MINERA.get().getMaxTransferencia(), 0), EspacioItems.NAVE_MINERA.get());
        event.registerItem(Capabilities.EnergyStorage.ITEM, (s, nada) -> new ComponentEnergyStorage(s, VoltajeComponents.ENERGIA.get(),
                EspacioItems.ARPON.get().getCapacidad(), EspacioItems.ARPON.get().getMaxTransferencia(), 0), EspacioItems.ARPON.get());
    }
}
