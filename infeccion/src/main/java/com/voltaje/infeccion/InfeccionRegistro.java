package com.voltaje.infeccion;

import java.util.function.Supplier;

import com.voltaje.TieneEnergia;
import com.voltaje.infeccion.bicho.BestiaEntity;
import com.voltaje.infeccion.bicho.Cepa;
import com.voltaje.infeccion.bicho.EsporaEntity;
import com.voltaje.infeccion.bicho.HinchadoEntity;
import com.voltaje.infeccion.bicho.InfectadoEntity;
import com.voltaje.infeccion.bicho.MutanteEntity;
import com.voltaje.infeccion.bicho.PacienteCeroEntity;
import com.voltaje.infeccion.bicho.TentaculoEntity;
import com.voltaje.infeccion.bicho.TrepadorEntity;
import com.voltaje.infeccion.bicho.TrozoEntity;
import com.voltaje.infeccion.cura.GranadaEntity;
import com.voltaje.infeccion.mal.Contagio;
import com.voltaje.infeccion.mal.EsporasEffect;
import com.voltaje.item.ObjetoConEnergia;

import com.mojang.serialization.Codec;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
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

/** Lo que no son bloques ni objetos: los infectados, lo enfermo que está cada uno y los sonidos. */
public class InfeccionRegistro {

    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, VoltajeInfeccion.MOD_ID);
    private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, VoltajeInfeccion.MOD_ID);
    private static final DeferredRegister<MobEffect> EFECTOS = DeferredRegister.create(Registries.MOB_EFFECT, VoltajeInfeccion.MOD_ID);
    private static final DeferredRegister<AttachmentType<?>> PEGADOS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, VoltajeInfeccion.MOD_ID);
    private static final DeferredRegister.DataComponents COMPONENTES = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, VoltajeInfeccion.MOD_ID);

    /** Lo enfermo que está cada uno. Al morir se empieza de cero. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Contagio>> CONTAGIO = PEGADOS.register("contagio", () -> AttachmentType.builder(() -> new Contagio()).serialize(Contagio.GUARDAR).build());
    public static final DeferredHolder<MobEffect, EsporasEffect> ESPORAS = EFECTOS.register("esporas", EsporasEffect::new);

    /** De qué cepa es una muestra, y la cura que le queda al pulverizador. */
    public static final Supplier<DataComponentType<Cepa>> CEPA = COMPONENTES.registerComponentType("cepa", b -> b.persistent(Cepa.CODEC).networkSynchronized(Cepa.RED));
    public static final Supplier<DataComponentType<Integer>> CARGA = COMPONENTES.registerComponentType("carga", b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final DeferredHolder<EntityType<?>, EntityType<InfectadoEntity>> INFECTADO = ENTIDADES.register("infectado",
            () -> EntityType.Builder.<InfectadoEntity>of(InfectadoEntity::new, MobCategory.MONSTER).sized(0.6f, 1.95f).clientTrackingRange(8).updateInterval(3).build("infectado"));
    public static final DeferredHolder<EntityType<?>, EntityType<BestiaEntity>> BESTIA = ENTIDADES.register("bestia",
            () -> EntityType.Builder.<BestiaEntity>of(BestiaEntity::new, MobCategory.MONSTER).sized(1.0f, 1.2f).clientTrackingRange(8).updateInterval(3).build("bestia"));
    public static final DeferredHolder<EntityType<?>, EntityType<TrepadorEntity>> TREPADOR = ENTIDADES.register("trepador",
            () -> EntityType.Builder.<TrepadorEntity>of(TrepadorEntity::new, MobCategory.MONSTER).sized(0.8f, 0.5f).clientTrackingRange(8).updateInterval(2).build("trepador"));
    public static final DeferredHolder<EntityType<?>, EntityType<HinchadoEntity>> HINCHADO = ENTIDADES.register("hinchado",
            () -> EntityType.Builder.<HinchadoEntity>of(HinchadoEntity::new, MobCategory.MONSTER).sized(1.2f, 2.0f).clientTrackingRange(8).updateInterval(3).build("hinchado"));
    public static final DeferredHolder<EntityType<?>, EntityType<MutanteEntity>> MUTANTE = ENTIDADES.register("mutante",
            () -> EntityType.Builder.<MutanteEntity>of(MutanteEntity::new, MobCategory.MONSTER).sized(2.2f, 3.7f).clientTrackingRange(10).updateInterval(2).fireImmune().build("mutante"));
    public static final DeferredHolder<EntityType<?>, EntityType<PacienteCeroEntity>> CERO = ENTIDADES.register("paciente_cero",
            () -> EntityType.Builder.<PacienteCeroEntity>of(PacienteCeroEntity::new, MobCategory.MONSTER).sized(3.0f, 6.0f).clientTrackingRange(12).updateInterval(1).fireImmune().build("paciente_cero"));
    public static final DeferredHolder<EntityType<?>, EntityType<EsporaEntity>> ESPORA = ENTIDADES.register("espora",
            () -> EntityType.Builder.<EsporaEntity>of(EsporaEntity::new, MobCategory.MISC).sized(0.4f, 0.4f).clientTrackingRange(6).updateInterval(2).fireImmune().build("espora"));
    public static final DeferredHolder<EntityType<?>, EntityType<TrozoEntity>> TROZO = ENTIDADES.register("trozo",
            () -> EntityType.Builder.<TrozoEntity>of(TrozoEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).clientTrackingRange(8).updateInterval(1).fireImmune().build("trozo"));
    public static final DeferredHolder<EntityType<?>, EntityType<TentaculoEntity>> TENTACULO = ENTIDADES.register("tentaculo",
            () -> EntityType.Builder.<TentaculoEntity>of(TentaculoEntity::new, MobCategory.MISC).sized(0.9f, 3.2f).clientTrackingRange(8).updateInterval(2).fireImmune().build("tentaculo"));
    public static final DeferredHolder<EntityType<?>, EntityType<GranadaEntity>> GRANADA = ENTIDADES.register("granada_cura",
            () -> EntityType.Builder.<GranadaEntity>of(GranadaEntity::new, MobCategory.MISC).sized(0.3f, 0.3f).clientTrackingRange(8).updateInterval(2).fireImmune().build("granada_cura"));

    // ---------------------------------------------------------------- sonidos

    public static final Supplier<SoundEvent> SON_LATIDO = sonido("latido");
    public static final Supplier<SoundEvent> SON_TOS = sonido("tos");
    public static final Supplier<SoundEvent> SON_GEMIDO = sonido("gemido");
    public static final Supplier<SoundEvent> SON_CHILLIDO = sonido("chillido");
    public static final Supplier<SoundEvent> SON_BESTIA = sonido("bestia");
    public static final Supplier<SoundEvent> SON_REVIENTA = sonido("revienta");
    public static final Supplier<SoundEvent> SON_RUGIDO = sonido("rugido");
    public static final Supplier<SoundEvent> SON_GOLPE = sonido("golpe");
    public static final Supplier<SoundEvent> SON_TENTACULO = sonido("tentaculo");
    public static final Supplier<SoundEvent> SON_BIOMASA = sonido("biomasa");
    public static final Supplier<SoundEvent> SON_CENTRIFUGA = sonido("centrifuga");
    public static final Supplier<SoundEvent> SON_BURBUJAS = sonido("burbujas");
    public static final Supplier<SoundEvent> SON_DIFUSOR = sonido("difusor");
    public static final Supplier<SoundEvent> SON_ROCIO = sonido("rocio");
    public static final Supplier<SoundEvent> SON_ALARMA = sonido("alarma");

    private static Supplier<SoundEvent> sonido(String nombre) {
        return SONIDOS.register(nombre, () -> SoundEvent.createVariableRangeEvent(VoltajeInfeccion.rl(nombre)));
    }

    public static void register(IEventBus bus) {
        ENTIDADES.register(bus);
        SONIDOS.register(bus);
        EFECTOS.register(bus);
        PEGADOS.register(bus);
        COMPONENTES.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(INFECTADO.get(), InfectadoEntity.atributos().build());
            e.put(BESTIA.get(), BestiaEntity.atributos().build());
            e.put(TREPADOR.get(), TrepadorEntity.atributos().build());
            e.put(HINCHADO.get(), HinchadoEntity.atributos().build());
            e.put(MUTANTE.get(), MutanteEntity.atributos().build());
            e.put(CERO.get(), PacienteCeroEntity.atributos().build());
        });
        bus.addListener(InfeccionRegistro::capacidades);
    }

    private static <T extends BlockEntity & TieneEnergia> void energia(RegisterCapabilitiesEvent e, BlockEntityType<T> t) {
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, t, (be, cara) -> be.getEnergyStorage());
    }

    private static <T extends com.voltaje.infeccion.cura.ConCesta> void cesta(RegisterCapabilitiesEvent e, BlockEntityType<T> t) {
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, t, (be, cara) -> be.cesta);
    }

    /** Los cables, los tubos y las tolvas ven las máquinas por aquí. */
    private static void capacidades(RegisterCapabilitiesEvent e) {
        energia(e, InfeccionBlockEntities.MICROSCOPIO.get());
        energia(e, InfeccionBlockEntities.CENTRIFUGADORA.get());
        energia(e, InfeccionBlockEntities.BIORREACTOR.get());
        energia(e, InfeccionBlockEntities.DIFUSOR.get());
        energia(e, InfeccionBlockEntities.ARCO.get());
        cesta(e, InfeccionBlockEntities.MICROSCOPIO.get());
        cesta(e, InfeccionBlockEntities.CENTRIFUGADORA.get());
        cesta(e, InfeccionBlockEntities.BIORREACTOR.get());
        cesta(e, InfeccionBlockEntities.DIFUSOR.get());
        e.registerItem(Capabilities.EnergyStorage.ITEM, (s, nada) -> new ComponentEnergyStorage(s, com.voltaje.VoltajeComponents.ENERGIA.get(),
                ((ObjetoConEnergia) s.getItem()).getCapacidad(), ((ObjetoConEnergia) s.getItem()).getMaxTransferencia(), 0), InfeccionItems.PULVERIZADOR.get(), InfeccionItems.ESCANER.get());
    }
}
