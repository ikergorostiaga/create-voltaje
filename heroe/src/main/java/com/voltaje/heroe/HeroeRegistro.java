package com.voltaje.heroe;

import java.util.List;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeComponents;
import com.voltaje.heroe.traje.CentinelaEntity;
import com.voltaje.heroe.traje.Modelo;
import com.voltaje.heroe.traje.MisilEntity;
import com.voltaje.heroe.traje.Puesto;
import com.voltaje.heroe.villano.AvionEntity;
import com.voltaje.heroe.villano.MeteoritoEntity;
import com.voltaje.heroe.villano.VillanoEntity;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.energy.ComponentEnergyStorage;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Las entidades, los sonidos y lo demás que hay que apuntar en el juego. */
public class HeroeRegistro {

    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, VoltajeHeroe.MOD_ID);
    private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, VoltajeHeroe.MOD_ID);
    private static final DeferredRegister.DataComponents COMPONENTES = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, VoltajeHeroe.MOD_ID);
    private static final DeferredRegister<AttachmentType<?>> PEGADOS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, VoltajeHeroe.MOD_ID);

    /** Lo que le queda de chapa a un traje y los módulos que lleva (un bit cada uno). */
    public static final Supplier<DataComponentType<Integer>> CHAPA = numero("chapa"), MODULOS = numero("modulos");
    /** Los tres colores: principal, secundario y luz. */
    public static final List<Supplier<DataComponentType<Integer>>> COLORES = List.of(numero("color_a"), numero("color_b"), numero("color_luz"));

    /** El traje que lleva puesto cada jugador. */
    public static final Supplier<AttachmentType<Puesto>> PUESTO = PEGADOS.register("traje", () -> AttachmentType.builder(Puesto::new).serialize(Puesto.GUARDAR).build());

    private static Supplier<DataComponentType<Integer>> numero(String id) {
        return COMPONENTES.registerComponentType(id, b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    }

    public static final DeferredHolder<EntityType<?>, EntityType<MisilEntity>> MISIL = ENTIDADES.register("misil",
            () -> EntityType.Builder.<MisilEntity>of(MisilEntity::new, MobCategory.MISC).sized(0.25f, 0.25f).clientTrackingRange(8).updateInterval(2).fireImmune().noSave().noSummon().build("misil"));
    public static final DeferredHolder<EntityType<?>, EntityType<CentinelaEntity>> CENTINELA = ENTIDADES.register("centinela",
            () -> EntityType.Builder.<CentinelaEntity>of(CentinelaEntity::new, MobCategory.MISC).sized(0.7f, 1.95f).eyeHeight(1.65f).clientTrackingRange(10).updateInterval(2).fireImmune().build("centinela"));
    public static final DeferredHolder<EntityType<?>, EntityType<VillanoEntity>> VILLANO = ENTIDADES.register("villano",
            () -> EntityType.Builder.<VillanoEntity>of(VillanoEntity::new, MobCategory.MONSTER).sized(0.7f, 1.95f).eyeHeight(1.65f).clientTrackingRange(10).updateInterval(2).fireImmune().build("villano"));
    public static final DeferredHolder<EntityType<?>, EntityType<MeteoritoEntity>> METEORITO = ENTIDADES.register("meteorito",
            () -> EntityType.Builder.<MeteoritoEntity>of(MeteoritoEntity::new, MobCategory.MISC).sized(5, 5).clientTrackingRange(16).updateInterval(2).fireImmune().build("meteorito"));
    public static final DeferredHolder<EntityType<?>, EntityType<AvionEntity>> AVION = ENTIDADES.register("avion",
            () -> EntityType.Builder.<AvionEntity>of(AvionEntity::new, MobCategory.MISC).sized(4, 3).clientTrackingRange(16).updateInterval(2).fireImmune().build("avion"));

    // ---------------------------------------------------------------- sonidos

    public static final Supplier<SoundEvent> SON_PIEZA = sonido("pieza"), SON_MALETA = sonido("maleta"), SON_LISTO = sonido("listo"), SON_QUITAR = sonido("quitar"), SON_LLAMADA = sonido("llamada"), SON_PROPULSOR = sonido("propulsor"),
            SON_DESPEGUE = sonido("despegue"), SON_BOOM = sonido("boom"), SON_ATERRIZAJE = sonido("aterrizaje"), SON_CARGA = sonido("carga"), SON_RAYO = sonido("rayo"), SON_RAYO_FUERTE = sonido("rayo_fuerte"), SON_LLAMA = sonido("llama"),
            SON_UNIRRAYO_CARGA = sonido("unirrayo_carga"), SON_UNIRRAYO = sonido("unirrayo"), SON_MISIL = sonido("misil"), SON_ESTALLA = sonido("estalla"), SON_GOLPE = sonido("golpe"), SON_ESCUDO = sonido("escudo"), SON_AVISO = sonido("aviso"),
            SON_VISERA = sonido("visera"), SON_ROTO = sonido("roto"), SON_BRAZO = sonido("brazo"), SON_ALARMA = sonido("alarma"), SON_METEORITO = sonido("meteorito"), SON_AVION = sonido("avion"), SON_VILLANO = sonido("villano"),
            SON_FAMA = sonido("fama");

    private static Supplier<SoundEvent> sonido(String nombre) {
        return SONIDOS.register(nombre, () -> SoundEvent.createVariableRangeEvent(VoltajeHeroe.rl(nombre)));
    }

    public static void register(IEventBus bus) {
        ENTIDADES.register(bus);
        SONIDOS.register(bus);
        COMPONENTES.register(bus);
        PEGADOS.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(CENTINELA.get(), CentinelaEntity.atributos().build());
            e.put(VILLANO.get(), VillanoEntity.atributos().build());
        });
        bus.addListener(HeroeRegistro::capacidades);
    }

    private static <T extends BlockEntity & TieneEnergia> void energia(RegisterCapabilitiesEvent e, BlockEntityType<T> t) {
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, t, (be, cara) -> be.getEnergyStorage());
    }

    private static void capacidades(RegisterCapabilitiesEvent e) {
        energia(e, HeroeBlockEntities.PLATAFORMA.get());
        energia(e, HeroeBlockEntities.CENTRAL.get());
        for (Modelo m : Modelo.TODOS) {
            var item = HeroeItems.TRAJES.get(m).get();
            e.registerItem(Capabilities.EnergyStorage.ITEM, (s, ctx) -> new ComponentEnergyStorage(s, VoltajeComponents.ENERGIA.get(), item.getCapacidad(), item.getMaxTransferencia(), 0), item);
        }
    }
}
