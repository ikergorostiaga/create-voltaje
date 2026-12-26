package com.voltaje.central;

import java.util.function.Supplier;

import com.voltaje.Voltaje;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registra a los que viven en la central nuclear abandonada. */
public final class CentralRegistro {

    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Voltaje.MOD_ID);

    public static final Supplier<EntityType<ArgosEntity>> ARGOS = ENTIDADES.register("argos",
            () -> EntityType.Builder.<ArgosEntity>of(ArgosEntity::new, MobCategory.MONSTER).sized(3.4f, 6.2f).fireImmune().clientTrackingRange(10).updateInterval(2).build("argos"));
    public static final Supplier<EntityType<RodadorEntity>> RODADOR = ENTIDADES.register("rodador",
            () -> EntityType.Builder.<RodadorEntity>of(RodadorEntity::new, MobCategory.MONSTER).sized(0.9f, 1.1f).eyeHeight(0.95f).fireImmune().clientTrackingRange(8).build("rodador"));
    public static final Supplier<EntityType<ZombiIrradiadoEntity>> ZOMBI = ENTIDADES.register("zombi_irradiado",
            () -> EntityType.Builder.<ZombiIrradiadoEntity>of(ZombiIrradiadoEntity::new, MobCategory.MONSTER).sized(0.6f, 1.95f).eyeHeight(1.74f).clientTrackingRange(8).build("zombi_irradiado"));
    public static final Supplier<EntityType<MisilArgosEntity>> MISIL = ENTIDADES.register("misil_argos",
            () -> EntityType.Builder.<MisilArgosEntity>of(MisilArgosEntity::new, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(8).updateInterval(1).build("misil_argos"));

    private CentralRegistro() {
    }

    public static void registrar(IEventBus bus) {
        ENTIDADES.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(ARGOS.get(), ArgosEntity.atributos().build());
            e.put(RODADOR.get(), RodadorEntity.atributos().build());
            e.put(ZOMBI.get(), ZombiIrradiadoEntity.atributos().build());
        });
        bus.addListener(ConsolaPayload::registrar);
    }
}
