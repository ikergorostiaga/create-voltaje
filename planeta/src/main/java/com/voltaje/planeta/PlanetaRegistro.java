package com.voltaje.planeta;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.voltaje.planeta.centro.CavernaStructure;
import com.voltaje.planeta.centro.CristalFeature;
import com.voltaje.planeta.centro.EscorpionEntity;
import com.voltaje.planeta.centro.GeodonEntity;
import com.voltaje.planeta.centro.LianasFeature;
import com.voltaje.planeta.centro.PuaEntity;
import com.voltaje.planeta.centro.SetaFeature;
import com.voltaje.planeta.centro.SueloCentro;
import com.voltaje.planeta.centro.TopoEntity;
import com.voltaje.planeta.centro.TuneladoraEntity;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import java.util.function.Supplier;

import com.voltaje.TieneEnergia;
import com.voltaje.planeta.desastre.OlaEntity;
import com.voltaje.planeta.desastre.TornadoEntity;
import com.voltaje.planeta.item.BotellaEntity;
import com.voltaje.planeta.item.SondaEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Lo que no son bloques ni objetos: el tornado, la ola, la sonda y los sonidos. */
public class PlanetaRegistro {

    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, VoltajePlaneta.MOD_ID);
    private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, VoltajePlaneta.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<TornadoEntity>> TORNADO = ENTIDADES.register("tornado",
            () -> EntityType.Builder.<TornadoEntity>of(TornadoEntity::new, MobCategory.MISC).sized(2, 8).clientTrackingRange(24).updateInterval(2).fireImmune().build("tornado"));
    public static final DeferredHolder<EntityType<?>, EntityType<OlaEntity>> OLA = ENTIDADES.register("ola",
            () -> EntityType.Builder.<OlaEntity>of(OlaEntity::new, MobCategory.MISC).sized(1, 1).clientTrackingRange(24).updateInterval(2).fireImmune().build("ola"));
    public static final DeferredHolder<EntityType<?>, EntityType<SondaEntity>> SONDA = ENTIDADES.register("sonda_tornados",
            () -> EntityType.Builder.<SondaEntity>of(SondaEntity::new, MobCategory.MISC).sized(0.8f, 1).clientTrackingRange(12).updateInterval(2).build("sonda_tornados"));
    public static final DeferredHolder<EntityType<?>, EntityType<BotellaEntity>> BOTELLA = ENTIDADES.register("tornado_embotellado",
            () -> EntityType.Builder.<BotellaEntity>of(BotellaEntity::new, MobCategory.MISC).sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10).build("tornado_embotellado"));

    // ---------------------------------------------------------------- el Centro de la Tierra
    private static final DeferredRegister<MapCodec<? extends DensityFunction>> TERRENOS = DeferredRegister.create(Registries.DENSITY_FUNCTION_TYPE, VoltajePlaneta.MOD_ID);
    private static final DeferredRegister<Feature<?>> RASGOS = DeferredRegister.create(Registries.FEATURE, VoltajePlaneta.MOD_ID);
    private static final DeferredRegister<StructureType<?>> ESTRUCTURAS = DeferredRegister.create(Registries.STRUCTURE_TYPE, VoltajePlaneta.MOD_ID);
    private static final DeferredRegister.DataComponents COMPONENTES = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, VoltajePlaneta.MOD_ID);

    static {
        TERRENOS.register("suelo_centro", () -> SueloCentro.MAPA);
        RASGOS.register("cristal_gigante", () -> new CristalFeature(NoneFeatureConfiguration.CODEC));
        RASGOS.register("seta_gigante", () -> new SetaFeature(NoneFeatureConfiguration.CODEC));
        RASGOS.register("lianas_techo", () -> new LianasFeature(NoneFeatureConfiguration.CODEC));
    }

    public static final Supplier<StructureType<CavernaStructure>> CAVERNA = ESTRUCTURAS.register("caverna", () -> () -> CavernaStructure.CODEC);
    /** Si la Tuneladora guardada lleva la broca de carbonado. */
    public static final Supplier<DataComponentType<Boolean>> CON_BROCA = COMPONENTES.registerComponentType("con_broca", b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

    public static final DeferredHolder<EntityType<?>, EntityType<TuneladoraEntity>> TUNELADORA = ENTIDADES.register("tuneladora",
            () -> EntityType.Builder.<TuneladoraEntity>of(TuneladoraEntity::new, MobCategory.MISC).sized(2.9f, 2.95f).clientTrackingRange(12).updateInterval(1).fireImmune().build("tuneladora"));
    public static final DeferredHolder<EntityType<?>, EntityType<PuaEntity>> PUA = ENTIDADES.register("pua",
            () -> EntityType.Builder.<PuaEntity>of(PuaEntity::new, MobCategory.MISC).sized(0.7f, 1.8f).clientTrackingRange(6).updateInterval(20).fireImmune().build("pua"));
    public static final DeferredHolder<EntityType<?>, EntityType<TopoEntity>> TOPO = ENTIDADES.register("topo_minero",
            () -> EntityType.Builder.<TopoEntity>of(TopoEntity::new, MobCategory.CREATURE).sized(0.9f, 0.75f).clientTrackingRange(8).build("topo_minero"));
    public static final DeferredHolder<EntityType<?>, EntityType<GeodonEntity>> GEODON = ENTIDADES.register("geodon",
            () -> EntityType.Builder.<GeodonEntity>of(GeodonEntity::new, MobCategory.MONSTER).sized(1.3f, 1.3f).clientTrackingRange(8).build("geodon"));
    public static final DeferredHolder<EntityType<?>, EntityType<EscorpionEntity>> ESCORPION = ENTIDADES.register("escorpion_cristal",
            () -> EntityType.Builder.<EscorpionEntity>of(EscorpionEntity::new, MobCategory.MONSTER).sized(3.8f, 2.5f).clientTrackingRange(12).updateInterval(1).fireImmune().build("escorpion_cristal"));

    // ---------------------------------------------------------------- sonidos

    public static final Supplier<SoundEvent> SON_TORNADO = sonido("tornado");
    public static final Supplier<SoundEvent> SON_TERREMOTO = sonido("terremoto");
    public static final Supplier<SoundEvent> SON_CRUJIDO = sonido("crujido");
    public static final Supplier<SoundEvent> SON_OLA = sonido("ola");
    public static final Supplier<SoundEvent> SON_ALERTA = sonido("alerta");
    public static final Supplier<SoundEvent> SON_ESTABILIZA = sonido("estabilizador");
    public static final Supplier<SoundEvent> SON_GENERADOR = sonido("generador_desastres");

    public static final Supplier<SoundEvent> SON_MOTOR = sonido("tuneladora_motor");
    public static final Supplier<SoundEvent> SON_BROCA = sonido("tuneladora_broca");
    public static final Supplier<SoundEvent> SON_ESCORPION = sonido("escorpion");
    public static final Supplier<SoundEvent> SON_RAYO = sonido("escorpion_rayo");
    public static final Supplier<SoundEvent> SON_GEODON = sonido("geodon");

    private static Supplier<SoundEvent> sonido(String nombre) {
        return SONIDOS.register(nombre, () -> SoundEvent.createVariableRangeEvent(VoltajePlaneta.rl(nombre)));
    }

    public static void register(IEventBus bus) {
        ENTIDADES.register(bus);
        SONIDOS.register(bus);
        TERRENOS.register(bus);
        RASGOS.register(bus);
        ESTRUCTURAS.register(bus);
        COMPONENTES.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(TOPO.get(), TopoEntity.atributos().build());
            e.put(GEODON.get(), GeodonEntity.atributos().build());
            e.put(ESCORPION.get(), EscorpionEntity.atributos().build());
        });
        bus.addListener((RegisterSpawnPlacementsEvent e) -> {
            e.register(TOPO.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, TopoEntity::puedeSalir, RegisterSpawnPlacementsEvent.Operation.REPLACE);
            e.register(GEODON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, GeodonEntity::puedeSalir, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        });
        bus.addListener(PlanetaRegistro::capacidades);
    }

    private static <T extends BlockEntity & TieneEnergia> void energia(RegisterCapabilitiesEvent e, BlockEntityType<T> t) {
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, t, (be, cara) -> be.getEnergyStorage());
    }

    /** Los cables ven las máquinas por aquí. */
    private static void capacidades(RegisterCapabilitiesEvent e) {
        energia(e, PlanetaBlockEntities.ESTACION.get());
        energia(e, PlanetaBlockEntities.SISMOGRAFO.get());
        energia(e, PlanetaBlockEntities.ESTABILIZADOR.get());
        energia(e, PlanetaBlockEntities.GENERADOR.get());
        e.registerEntity(Capabilities.EnergyStorage.ENTITY, TUNELADORA.get(), (t, lado) -> t);
        e.registerItem(Capabilities.EnergyStorage.ITEM, (s, nada) -> new net.neoforged.neoforge.energy.ComponentEnergyStorage(s, com.voltaje.VoltajeComponents.ENERGIA.get(),
                ((com.voltaje.item.ObjetoConEnergia) s.getItem()).getCapacidad(), ((com.voltaje.item.ObjetoConEnergia) s.getItem()).getMaxTransferencia(), 0), PlanetaItems.TUNELADORA.get(), PlanetaItems.GUANTE.get());
    }
}
