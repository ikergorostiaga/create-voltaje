package com.voltaje.defensa;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import com.voltaje.defensa.mar.PirataEntity;
import com.voltaje.defensa.mar.BolaCanonEntity;
import com.voltaje.defensa.mar.BarcoPirataEntity;
import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeComponents;
import com.voltaje.defensa.asalto.AsaltoEntity;
import com.voltaje.defensa.asalto.ComandanteEntity;
import com.voltaje.defensa.asalto.TitanEntity;
import com.voltaje.defensa.canon.BaseCanonBlock;
import com.voltaje.defensa.canon.CanonPesadoBlockEntity;
import com.voltaje.defensa.canon.ObusEntity;
import com.voltaje.defensa.cuartel.SoldadoEntity;
import com.voltaje.defensa.dron.DronCentinelaEntity;
import com.voltaje.defensa.granada.GranadaEntity;
import com.voltaje.defensa.granada.PozoGravedadEntity;
import com.voltaje.defensa.gui.DefensaMenu;
import com.voltaje.defensa.mar.BarcoGuerraEntity;
import com.voltaje.defensa.nucleo.ColosoEntity;
import com.voltaje.defensa.nucleo.DirigibleEntity;
import com.voltaje.defensa.nucleo.EscuderoEntity;
import com.voltaje.defensa.nucleo.GusanoEntity;
import com.voltaje.defensa.nucleo.MedicoEntity;
import com.voltaje.defensa.nucleo.MeteoritoEntity;
import com.voltaje.defensa.nucleo.SaboteadorEntity;
import com.voltaje.defensa.nucleo.TaladradorEntity;
import com.voltaje.defensa.orbital.RayoOrbitalEntity;
import com.voltaje.defensa.ovni.MarcianoEntity;
import com.voltaje.defensa.ovni.NaveNodrizaEntity;
import com.voltaje.defensa.ovni.OvniEntity;
import com.voltaje.defensa.ovni.PlasmaEntity;
import com.voltaje.defensa.ovni.PlatilloEntity;
import com.voltaje.defensa.proyectil.BombaEntity;
import com.voltaje.defensa.proyectil.MisilEntity;
import com.voltaje.defensa.proyectil.ProyectilMorteroEntity;
import com.voltaje.defensa.silo.ExplosionMisilEntity;
import com.voltaje.defensa.silo.MisilSiloEntity;
import com.voltaje.defensa.torreta.AsientoTorretaEntity;
import com.voltaje.defensa.vehiculo.CoheteEntity;
import com.voltaje.defensa.vehiculo.HelicopteroEntity;
import com.voltaje.defensa.vehiculo.MechaEntity;
import com.voltaje.defensa.vehiculo.SubmarinoEntity;
import com.voltaje.defensa.vehiculo.TanqueEntity;
import com.voltaje.defensa.vehiculo.TorpedoEntity;
import com.voltaje.granja.MaquinaGranja;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.energy.ComponentEnergyStorage;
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

    // ---------------------------------------------------------------- componentes y armaduras

    private static final DeferredRegister.DataComponents COMPONENTES = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, VoltajeDefensa.MOD_ID);
    private static final DeferredRegister<ArmorMaterial> ARMADURAS = DeferredRegister.create(Registries.ARMOR_MATERIAL, VoltajeDefensa.MOD_ID);

    /** Las balas que le quedan a un arma en el cargador. */
    public static final Supplier<DataComponentType<Integer>> MUNICION = COMPONENTES.registerComponentType("municion",
            b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> CAMUFLAJE = ARMADURAS.register("camuflaje", () -> {
        EnumMap<ArmorItem.Type, Integer> defensa = new EnumMap<>(ArmorItem.Type.class);
        defensa.put(ArmorItem.Type.HELMET, 2);
        defensa.put(ArmorItem.Type.CHESTPLATE, 4);
        defensa.put(ArmorItem.Type.LEGGINGS, 3);
        defensa.put(ArmorItem.Type.BOOTS, 1);
        defensa.put(ArmorItem.Type.BODY, 4);
        return new ArmorMaterial(defensa, 12, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.EMPTY,
                List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "camuflaje"))), 0, 0);
    });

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

    public static final DeferredHolder<EntityType<?>, EntityType<TaladradorEntity>> TALADRADOR = ENTIDADES.register("taladrador",
            () -> EntityType.Builder.<TaladradorEntity>of(TaladradorEntity::new, MobCategory.MONSTER)
                    .sized(0.8f, 1.95f)
                    .eyeHeight(1.6f)
                    .clientTrackingRange(8)
                    .build("taladrador"));

    public static final DeferredHolder<EntityType<?>, EntityType<EscuderoEntity>> ESCUDERO = ENTIDADES.register("escudero",
            () -> EntityType.Builder.<EscuderoEntity>of(EscuderoEntity::new, MobCategory.MONSTER)
                    .sized(0.75f, 2.0f)
                    .eyeHeight(1.7f)
                    .clientTrackingRange(8)
                    .build("escudero"));

    public static final DeferredHolder<EntityType<?>, EntityType<DirigibleEntity>> DIRIGIBLE = ENTIDADES.register("dirigible",
            () -> EntityType.Builder.<DirigibleEntity>of(DirigibleEntity::new, MobCategory.MONSTER)
                    .sized(3.4f, 3.4f)
                    .eyeHeight(1f)
                    .clientTrackingRange(12)
                    .fireImmune()
                    .build("dirigible"));

    public static final DeferredHolder<EntityType<?>, EntityType<DronCentinelaEntity>> DRON = ENTIDADES.register("dron_centinela",
            () -> EntityType.Builder.<DronCentinelaEntity>of(DronCentinelaEntity::new, MobCategory.MISC)
                    .sized(0.8f, 0.45f)
                    .clientTrackingRange(8)
                    .updateInterval(2)
                    .fireImmune()
                    .noSummon()
                    .build("dron_centinela"));

    public static final DeferredHolder<EntityType<?>, EntityType<AsientoTorretaEntity>> ASIENTO = ENTIDADES.register("asiento_torreta",
            () -> EntityType.Builder.<AsientoTorretaEntity>of(AsientoTorretaEntity::new, MobCategory.MISC)
                    .sized(0.1f, 0.1f)
                    .clientTrackingRange(8)
                    .updateInterval(20)
                    .noSummon()
                    .noSave()
                    .build("asiento_torreta"));

    public static final DeferredHolder<EntityType<?>, EntityType<RayoOrbitalEntity>> RAYO_ORBITAL = ENTIDADES.register("rayo_orbital",
            () -> EntityType.Builder.<RayoOrbitalEntity>of(RayoOrbitalEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f)
                    .clientTrackingRange(16)
                    .updateInterval(2)
                    .fireImmune()
                    .noSave()
                    .build("rayo_orbital"));

    public static final DeferredHolder<EntityType<?>, EntityType<ObusEntity>> OBUS = ENTIDADES.register("obus",
            () -> EntityType.Builder.<ObusEntity>of(ObusEntity::new, MobCategory.MISC)
                    .sized(0.4f, 0.4f)
                    .clientTrackingRange(10)
                    .updateInterval(5)
                    .noSummon()
                    .noSave()
                    .build("obus"));

    public static final DeferredHolder<EntityType<?>, EntityType<BombaEntity>> BOMBA = ENTIDADES.register("bomba_dirigible",
            () -> EntityType.Builder.<BombaEntity>of(BombaEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f)
                    .clientTrackingRange(10)
                    .updateInterval(5)
                    .noSummon()
                    .noSave()
                    .build("bomba_dirigible"));

    public static final DeferredHolder<EntityType<?>, EntityType<GranadaEntity>> GRANADA = ENTIDADES.register("granada",
            () -> EntityType.Builder.<GranadaEntity>of(GranadaEntity::new, MobCategory.MISC)
                    .sized(0.3f, 0.3f)
                    .clientTrackingRange(6)
                    .updateInterval(5)
                    .noSave()
                    .build("granada"));

    public static final DeferredHolder<EntityType<?>, EntityType<PozoGravedadEntity>> POZO_GRAVEDAD = ENTIDADES.register("pozo_gravedad",
            () -> EntityType.Builder.<PozoGravedadEntity>of(PozoGravedadEntity::new, MobCategory.MISC)
                    .sized(1.0f, 1.0f)
                    .clientTrackingRange(8)
                    .updateInterval(20)
                    .fireImmune()
                    .noSave()
                    .build("pozo_gravedad"));

    public static final DeferredHolder<EntityType<?>, EntityType<CoheteEntity>> COHETE = ENTIDADES.register("cohete",
            () -> EntityType.Builder.<CoheteEntity>of(CoheteEntity::new, MobCategory.MISC)
                    .sized(0.35f, 0.35f)
                    .clientTrackingRange(10)
                    .updateInterval(3)
                    .noSummon()
                    .noSave()
                    .build("cohete"));

    public static final DeferredHolder<EntityType<?>, EntityType<MechaEntity>> MECHA = ENTIDADES.register("mecha",
            () -> EntityType.Builder.<MechaEntity>of(MechaEntity::new, MobCategory.MISC)
                    .sized(1.8f, 3.3f)
                    .clientTrackingRange(10)
                    .updateInterval(2)
                    .fireImmune()
                    .build("mecha"));

    public static final DeferredHolder<EntityType<?>, EntityType<TanqueEntity>> TANQUE = ENTIDADES.register("tanque",
            () -> EntityType.Builder.<TanqueEntity>of(TanqueEntity::new, MobCategory.MISC)
                    .sized(2.8f, 1.9f)
                    .clientTrackingRange(10)
                    .updateInterval(2)
                    .fireImmune()
                    .build("tanque"));

    public static final DeferredHolder<EntityType<?>, EntityType<HelicopteroEntity>> HELICOPTERO = ENTIDADES.register("helicoptero",
            () -> EntityType.Builder.<HelicopteroEntity>of(HelicopteroEntity::new, MobCategory.MISC)
                    .sized(2.4f, 2.9f)
                    .clientTrackingRange(12)
                    .updateInterval(1)
                    .fireImmune()
                    .build("helicoptero"));

    public static final DeferredHolder<EntityType<?>, EntityType<SubmarinoEntity>> SUBMARINO = ENTIDADES.register("submarino",
            () -> EntityType.Builder.<SubmarinoEntity>of(SubmarinoEntity::new, MobCategory.MISC)
                    .sized(2.2f, 2.4f)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .fireImmune()
                    .build("submarino"));

    public static final DeferredHolder<EntityType<?>, EntityType<BarcoGuerraEntity>> BARCO_GUERRA = ENTIDADES.register("barco_guerra",
            () -> EntityType.Builder.<BarcoGuerraEntity>of(BarcoGuerraEntity::new, MobCategory.MISC)
                    .sized(4.4f, 3)
                    .clientTrackingRange(16)
                    .updateInterval(1)
                    .fireImmune()
                    .build("barco_guerra"));

    public static final DeferredHolder<EntityType<?>, EntityType<TorpedoEntity>> TORPEDO = ENTIDADES.register("torpedo",
            () -> EntityType.Builder.<TorpedoEntity>of(TorpedoEntity::new, MobCategory.MISC)
                    .sized(0.35f, 0.35f)
                    .clientTrackingRange(8)
                    .updateInterval(2)
                    .noSummon()
                    .noSave()
                    .build("torpedo"));

    public static final DeferredHolder<EntityType<?>, EntityType<com.voltaje.defensa.capsula.CapsulaEntity>> CAPSULA = ENTIDADES.register("capsula_bunker",
            () -> EntityType.Builder.<com.voltaje.defensa.capsula.CapsulaEntity>of(com.voltaje.defensa.capsula.CapsulaEntity::new, MobCategory.MISC)
                    .sized(0.45f, 0.5f)
                    .clientTrackingRange(8)
                    .updateInterval(4)
                    .fireImmune()
                    .build("capsula_bunker"));

    public static final DeferredHolder<EntityType<?>, EntityType<SoldadoEntity>> SOLDADO = ENTIDADES.register("soldado_robot",
            () -> EntityType.Builder.<SoldadoEntity>of(SoldadoEntity::new, MobCategory.MISC)
                    .sized(0.7f, 1.95f)
                    .eyeHeight(1.7f)
                    .clientTrackingRange(8)
                    .fireImmune()
                    .build("soldado_robot"));

    public static final DeferredHolder<EntityType<?>, EntityType<MedicoEntity>> MEDICO = ENTIDADES.register("medico_asedio",
            () -> EntityType.Builder.<MedicoEntity>of(MedicoEntity::new, MobCategory.MONSTER)
                    .sized(0.7f, 1.95f)
                    .eyeHeight(1.7f)
                    .clientTrackingRange(8)
                    .build("medico_asedio"));

    public static final DeferredHolder<EntityType<?>, EntityType<SaboteadorEntity>> SABOTEADOR = ENTIDADES.register("saboteador",
            () -> EntityType.Builder.<SaboteadorEntity>of(SaboteadorEntity::new, MobCategory.MONSTER)
                    .sized(0.6f, 1.8f)
                    .eyeHeight(1.6f)
                    .clientTrackingRange(8)
                    .build("saboteador"));

    public static final DeferredHolder<EntityType<?>, EntityType<GusanoEntity>> GUSANO = ENTIDADES.register("gusano_acero",
            () -> EntityType.Builder.<GusanoEntity>of(GusanoEntity::new, MobCategory.MONSTER)
                    .sized(2.2f, 2.2f)
                    .eyeHeight(1.1f)
                    .clientTrackingRange(12)
                    .updateInterval(1)
                    .fireImmune()
                    .build("gusano_acero"));

    public static final DeferredHolder<EntityType<?>, EntityType<MeteoritoEntity>> METEORITO = ENTIDADES.register("meteorito",
            () -> EntityType.Builder.<MeteoritoEntity>of(MeteoritoEntity::new, MobCategory.MISC)
                    .sized(1.0f, 1.0f)
                    .clientTrackingRange(16)
                    .updateInterval(3)
                    .fireImmune()
                    .noSave()
                    .build("meteorito"));

    public static final DeferredHolder<EntityType<?>, EntityType<MisilSiloEntity>> MISIL_SILO = ENTIDADES.register("misil_silo",
            () -> EntityType.Builder.<MisilSiloEntity>of(MisilSiloEntity::new, MobCategory.MISC)
                    .sized(0.9f, 2.6f)
                    .clientTrackingRange(20)
                    .updateInterval(5)
                    .fireImmune()
                    .noSummon()
                    .noSave()
                    .build("misil_silo"));

    public static final DeferredHolder<EntityType<?>, EntityType<ExplosionMisilEntity>> EXPLOSION_MISIL = ENTIDADES.register("explosion_misil",
            () -> EntityType.Builder.<ExplosionMisilEntity>of(ExplosionMisilEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f)
                    .clientTrackingRange(20)
                    .updateInterval(40)
                    .fireImmune()
                    .build("explosion_misil"));

    public static final DeferredHolder<EntityType<?>, EntityType<AsaltoEntity>> ASALTO = ENTIDADES.register("soldado_asalto",
            () -> EntityType.Builder.<AsaltoEntity>of(AsaltoEntity::new, MobCategory.MONSTER)
                    .sized(0.7f, 1.95f)
                    .eyeHeight(1.7f)
                    .clientTrackingRange(10)
                    .build("soldado_asalto"));

    public static final DeferredHolder<EntityType<?>, EntityType<ComandanteEntity>> COMANDANTE = ENTIDADES.register("comandante",
            () -> EntityType.Builder.<ComandanteEntity>of(ComandanteEntity::new, MobCategory.MONSTER)
                    .sized(0.85f, 2.3f)
                    .eyeHeight(2f)
                    .clientTrackingRange(10)
                    .fireImmune()
                    .build("comandante"));

    public static final DeferredHolder<EntityType<?>, EntityType<TitanEntity>> TITAN = ENTIDADES.register("titan",
            () -> EntityType.Builder.<TitanEntity>of(TitanEntity::new, MobCategory.MONSTER)
                    .sized(3.2f, 10.6f)
                    .eyeHeight(9.9f)
                    .clientTrackingRange(14)
                    .updateInterval(2)
                    .fireImmune()
                    .build("titan"));

    public static final DeferredHolder<EntityType<?>, EntityType<OvniEntity>> OVNI = ENTIDADES.register("ovni",
            () -> EntityType.Builder.<OvniEntity>of(OvniEntity::new, MobCategory.MONSTER)
                    .sized(3f, 1.4f)
                    .eyeHeight(0.7f)
                    .clientTrackingRange(12)
                    .updateInterval(2)
                    .fireImmune()
                    .build("ovni"));

    public static final DeferredHolder<EntityType<?>, EntityType<MarcianoEntity>> MARCIANO = ENTIDADES.register("marciano",
            () -> EntityType.Builder.<MarcianoEntity>of(MarcianoEntity::new, MobCategory.MONSTER)
                    .sized(0.6f, 1.55f)
                    .eyeHeight(1.3f)
                    .clientTrackingRange(10)
                    .build("marciano"));

    public static final DeferredHolder<EntityType<?>, EntityType<NaveNodrizaEntity>> NAVE_NODRIZA = ENTIDADES.register("nave_nodriza",
            () -> EntityType.Builder.<NaveNodrizaEntity>of(NaveNodrizaEntity::new, MobCategory.MONSTER)
                    .sized(9f, 6f)
                    .eyeHeight(2f)
                    .clientTrackingRange(16)
                    .updateInterval(2)
                    .fireImmune()
                    .build("nave_nodriza"));

    public static final DeferredHolder<EntityType<?>, EntityType<PlatilloEntity>> PLATILLO = ENTIDADES.register("platillo",
            () -> EntityType.Builder.<PlatilloEntity>of(PlatilloEntity::new, MobCategory.MISC)
                    .sized(3f, 1.5f)
                    .clientTrackingRange(12)
                    .updateInterval(1)
                    .fireImmune()
                    .build("platillo"));

    public static final DeferredHolder<EntityType<?>, EntityType<PlasmaEntity>> PLASMA = ENTIDADES.register("plasma",
            () -> EntityType.Builder.<PlasmaEntity>of(PlasmaEntity::new, MobCategory.MISC)
                    .sized(0.35f, 0.35f)
                    .clientTrackingRange(10)
                    .updateInterval(2)
                    .noSummon()
                    .noSave()
                    .build("plasma"));

    public static final DeferredHolder<EntityType<?>, EntityType<BarcoPirataEntity>> BALANDRA = ENTIDADES.register("balandra_pirata",
            () -> EntityType.Builder.<BarcoPirataEntity>of(BarcoPirataEntity::new, MobCategory.MONSTER)
                    .sized(3.4f, 2.9f)
                    .eyeHeight(2.5f)
                    .clientTrackingRange(14)
                    .updateInterval(1)
                    .fireImmune()
                    .build("balandra_pirata"));

    public static final DeferredHolder<EntityType<?>, EntityType<BarcoPirataEntity>> GALEON = ENTIDADES.register("galeon_pirata",
            () -> EntityType.Builder.<BarcoPirataEntity>of(BarcoPirataEntity::new, MobCategory.MONSTER)
                    .sized(5.2f, 4.8f)
                    .eyeHeight(4f)
                    .clientTrackingRange(16)
                    .updateInterval(1)
                    .fireImmune()
                    .build("galeon_pirata"));

    public static final DeferredHolder<EntityType<?>, EntityType<PirataEntity>> PIRATA = ENTIDADES.register("pirata",
            () -> EntityType.Builder.<PirataEntity>of(PirataEntity::new, MobCategory.MONSTER)
                    .sized(0.65f, 1.95f)
                    .eyeHeight(1.7f)
                    .clientTrackingRange(10)
                    .build("pirata"));

    public static final DeferredHolder<EntityType<?>, EntityType<BolaCanonEntity>> BOLA_CANON = ENTIDADES.register("bola_canon",
            () -> EntityType.Builder.<BolaCanonEntity>of(BolaCanonEntity::new, MobCategory.MISC)
                    .sized(0.45f, 0.45f)
                    .clientTrackingRange(10)
                    .updateInterval(5)
                    .fireImmune()
                    .noSummon()
                    .noSave()
                    .build("bola_canon"));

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
    public static final Supplier<SoundEvent> SON_FRANCO = sonido("francotiradora");
    public static final Supplier<SoundEvent> SON_SONICA = sonido("sonica");
    public static final Supplier<SoundEvent> SON_REPARA = sonido("reparadora");
    public static final Supplier<SoundEvent> SON_TRIPULADA = sonido("tripulada");
    public static final Supplier<SoundEvent> SON_CANON = sonido("canon_pesado");
    public static final Supplier<SoundEvent> SON_ORBITAL = sonido("rayo_orbital");
    public static final Supplier<SoundEvent> SON_ORBITAL_CARGA = sonido("orbital_carga");
    public static final Supplier<SoundEvent> SON_CAMPO = sonido("campo_energia");
    public static final Supplier<SoundEvent> SON_PORTON = sonido("porton");
    public static final Supplier<SoundEvent> SON_PINCHOS = sonido("pinchos");
    public static final Supplier<SoundEvent> SON_DRON = sonido("dron_laser");
    public static final Supplier<SoundEvent> SON_TALADRO = sonido("taladro");
    public static final Supplier<SoundEvent> SON_BURBUJA = sonido("burbuja");
    public static final Supplier<SoundEvent> SON_BOMBA = sonido("bomba_cae");
    public static final Supplier<SoundEvent> SON_DIRIGIBLE = sonido("dirigible");
    public static final Supplier<SoundEvent> SON_GRAVEDAD = sonido("gravedad");
    public static final Supplier<SoundEvent> SON_PASO_MECHA = sonido("paso_mecha");
    public static final Supplier<SoundEvent> SON_ORUGAS = sonido("orugas");
    public static final Supplier<SoundEvent> SON_GUSANO = sonido("gusano");
    public static final Supplier<SoundEvent> SON_ALARMA_SILO = sonido("alarma_silo");
    public static final Supplier<SoundEvent> SON_LANZAMIENTO = sonido("lanzamiento");
    public static final Supplier<SoundEvent> SON_ESTALLIDO = sonido("estallido");
    public static final Supplier<SoundEvent> SON_NUCLEAR = sonido("nuclear");
    public static final Supplier<SoundEvent> SON_HELICOPTERO = sonido("helicoptero");
    public static final Supplier<SoundEvent> SON_SUBMARINO = sonido("submarino");
    public static final Supplier<SoundEvent> SON_SONAR = sonido("sonar");
    public static final Supplier<SoundEvent> SON_TORPEDO = sonido("torpedo");
    public static final Supplier<SoundEvent> SON_PISTOLA = sonido("pistola");
    public static final Supplier<SoundEvent> SON_FUSIL = sonido("fusil");
    public static final Supplier<SoundEvent> SON_ESCOPETA = sonido("escopeta");
    public static final Supplier<SoundEvent> SON_RECARGA = sonido("recarga");
    public static final Supplier<SoundEvent> SON_PRENSA = sonido("prensa_trampa");
    public static final Supplier<SoundEvent> SON_SUELO_FALSO = sonido("suelo_falso");
    public static final Supplier<SoundEvent> SON_PUENTE = sonido("puente");
    public static final Supplier<SoundEvent> SON_ALARMA = sonido("alarma_panico");
    public static final Supplier<SoundEvent> SON_BOTON = sonido("boton_panico");
    public static final Supplier<SoundEvent> SON_CAPSULA = sonido("capsula");
    public static final Supplier<SoundEvent> SON_PARACAIDAS = sonido("paracaidas");
    public static final Supplier<SoundEvent> SON_TITAN = sonido("titan");
    public static final Supplier<SoundEvent> SON_TITAN_PASO = sonido("titan_paso");
    public static final Supplier<SoundEvent> SON_TITAN_RAYO = sonido("titan_rayo");
    public static final Supplier<SoundEvent> SON_TORRETA_ENEMIGA = sonido("torreta_enemiga");

    public static final Supplier<SoundEvent> SON_PLASMA = sonido("plasma");
    public static final Supplier<SoundEvent> SON_PLASMA_GOLPE = sonido("plasma_golpe");
    public static final Supplier<SoundEvent> SON_OVNI = sonido("ovni");
    public static final Supplier<SoundEvent> SON_OVNI_CAE = sonido("ovni_cae");
    public static final Supplier<SoundEvent> SON_PLATILLO = sonido("platillo");
    public static final Supplier<SoundEvent> SON_TRACTOR = sonido("rayo_tractor");
    public static final Supplier<SoundEvent> SON_ABDUCIDO = sonido("abducido");
    public static final Supplier<SoundEvent> SON_MARCIANO = sonido("marciano");
    public static final Supplier<SoundEvent> SON_NODRIZA = sonido("nave_nodriza");
    public static final Supplier<SoundEvent> SON_NODRIZA_RAYO = sonido("nodriza_rayo");
    public static final Supplier<SoundEvent> SON_TRANSMISOR = sonido("transmisor");

    public static final Supplier<SoundEvent> SON_BARCO = sonido("barco");
    public static final Supplier<SoundEvent> SON_BOCINA = sonido("bocina");
    public static final Supplier<SoundEvent> SON_CANON_PIRATA = sonido("canon_pirata");
    public static final Supplier<SoundEvent> SON_TRABUCO = sonido("trabuco");
    public static final Supplier<SoundEvent> SON_PIRATA = sonido("pirata");
    public static final Supplier<SoundEvent> SON_CAMPANA = sonido("campana");
    public static final Supplier<SoundEvent> SON_HUNDIRSE = sonido("hundirse");
    public static final Supplier<SoundEvent> SON_GUERRA = sonido("guerra");
    public static final Supplier<SoundEvent> SON_ESCUDO_GUERRA = sonido("escudo_guerra");

    private static Supplier<SoundEvent> sonido(String nombre) {
        return SONIDOS.register(nombre,
                () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, nombre)));
    }

    // ----------------------------------------------------------------

    public static void register(IEventBus bus) {
        ENTIDADES.register(bus);
        SONIDOS.register(bus);
        MENUS.register(bus);
        COMPONENTES.register(bus);
        ARMADURAS.register(bus);
        bus.addListener(DefensaRegistro::atributos);
        bus.addListener(DefensaRegistro::capacidades);
    }

    private static void atributos(EntityAttributeCreationEvent event) {
        event.put(COLOSO.get(), ColosoEntity.atributos().build());
        event.put(TALADRADOR.get(), TaladradorEntity.atributos().build());
        event.put(ESCUDERO.get(), EscuderoEntity.atributos().build());
        event.put(DIRIGIBLE.get(), DirigibleEntity.atributos().build());
        event.put(SOLDADO.get(), SoldadoEntity.atributos().build());
        event.put(MEDICO.get(), MedicoEntity.atributos().build());
        event.put(SABOTEADOR.get(), SaboteadorEntity.atributos().build());
        event.put(GUSANO.get(), GusanoEntity.atributos().build());
        event.put(ASALTO.get(), AsaltoEntity.atributos().build());
        event.put(COMANDANTE.get(), ComandanteEntity.atributos().build());
        event.put(TITAN.get(), TitanEntity.atributos().build());
        event.put(OVNI.get(), OvniEntity.atributos().build());
        event.put(MARCIANO.get(), MarcianoEntity.atributos().build());
        event.put(NAVE_NODRIZA.get(), NaveNodrizaEntity.atributos().build());
        event.put(BALANDRA.get(), BarcoPirataEntity.atributos(false).build());
        event.put(GALEON.get(), BarcoPirataEntity.atributos(true).build());
        event.put(PIRATA.get(), PirataEntity.atributos().build());
    }

    private static <T extends BlockEntity & TieneEnergia> void energia(RegisterCapabilitiesEvent event, BlockEntityType<T> tipo) {
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, tipo, (be, cara) -> be.getEnergyStorage());
    }

    private static <T extends MaquinaGranja> void maquina(RegisterCapabilitiesEvent event, BlockEntityType<T> tipo) {
        energia(event, tipo);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, tipo, (be, cara) -> be.getItemHandler());
    }

    /** Un objeto que se carga en el cargador y no devuelve la energía. */
    private static <T extends Item & ObjetoConEnergia> void bateria(RegisterCapabilitiesEvent event, T item) {
        event.registerItem(Capabilities.EnergyStorage.ITEM,
                (stack, ctx) -> new ComponentEnergyStorage(stack, VoltajeComponents.ENERGIA.get(), item.getCapacidad(), item.getMaxTransferencia(), 0), item);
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
        energia(event, DefensaBlockEntities.SONICA.get());
        energia(event, DefensaBlockEntities.REPARADORA.get());
        energia(event, DefensaBlockEntities.POSTE_ENERGIA.get());
        energia(event, DefensaBlockEntities.PINCHOS.get());
        energia(event, DefensaBlockEntities.PRENSA.get());
        energia(event, DefensaBlockEntities.HANGAR_DRON.get());
        energia(event, DefensaBlockEntities.SENUELO.get());
        energia(event, DefensaBlockEntities.TRANSMISOR.get());
        energia(event, DefensaBlockEntities.NUCLEO_GUERRA.get());
        energia(event, DefensaBlockEntities.ESTACION.get());
        energia(event, DefensaBlockEntities.MONITOR.get());
        maquina(event, DefensaBlockEntities.FRANCOTIRADORA.get());
        maquina(event, DefensaBlockEntities.TRIPULADA.get());
        maquina(event, DefensaBlockEntities.CANON_PESADO.get());
        maquina(event, DefensaBlockEntities.AMETRALLADORA.get());
        maquina(event, DefensaBlockEntities.MORTERO.get());
        maquina(event, DefensaBlockEntities.ANTIAEREA.get());
        maquina(event, DefensaBlockEntities.FABRICA.get());
        maquina(event, DefensaBlockEntities.CUARTEL.get());
        maquina(event, DefensaBlockEntities.TORRETA_TREN.get());
        energia(event, DefensaBlockEntities.SILO.get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, DefensaBlockEntities.SILO.get(), (be, cara) -> be.objetos());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, DefensaBlockEntities.PIEZA.get(), (be, cara) -> be.getEnergyStorage());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, DefensaBlockEntities.PIEZA.get(), (be, cara) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, DefensaBlockEntities.LANZALLAMAS.get(), (be, cara) -> be.getFluidHandler());

        // la plataforma del cañón pesado: cables y tolvas pegados a cualquiera de sus nueve bloques
        event.registerBlock(Capabilities.EnergyStorage.BLOCK, (level, pos, state, be, cara) -> {
            CanonPesadoBlockEntity c = BaseCanonBlock.canon(level, pos, state);
            return c == null ? null : c.getEnergyStorage();
        }, DefensaBlocks.BASE_CANON.get());
        event.registerBlock(Capabilities.ItemHandler.BLOCK, (level, pos, state, be, cara) -> {
            CanonPesadoBlockEntity c = BaseCanonBlock.canon(level, pos, state);
            return c == null ? null : c.getItemHandler();
        }, DefensaBlocks.BASE_CANON.get());

        bateria(event, DefensaItems.MANDO_ORBITAL.get());
        bateria(event, DefensaItems.ESCUDO_ELECTRICO.get());
        bateria(event, DefensaItems.MECHA.get());
        bateria(event, DefensaItems.TANQUE.get());
        bateria(event, DefensaItems.HELICOPTERO.get());
        bateria(event, DefensaItems.SUBMARINO.get());
        bateria(event, DefensaItems.BARCO_GUERRA.get());
        bateria(event, DefensaItems.PLATILLO.get());
        bateria(event, DefensaItems.FUSIL_PLASMA.get());
        bateria(event, DefensaItems.CAMUFLAJE_CHAQUETA.get());
    }
}
