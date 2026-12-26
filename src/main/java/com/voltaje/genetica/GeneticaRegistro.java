package com.voltaje.genetica;

import java.util.function.Supplier;

import com.voltaje.Voltaje;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registra las quimeras del laboratorio genético. */
public final class GeneticaRegistro {

    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Voltaje.MOD_ID);

    public static final Supplier<EntityType<QuimeraEntity>> QUIMERA = ENTIDADES.register("quimera",
            () -> EntityType.Builder.<QuimeraEntity>of(QuimeraEntity::new, MobCategory.MISC).sized(0.9f, 1.4f).clientTrackingRange(12).updateInterval(2).build("quimera"));

    private GeneticaRegistro() {
    }

    public static void registrar(IEventBus bus) {
        ENTIDADES.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> e.put(QUIMERA.get(), QuimeraEntity.atributos().build()));
        bus.addListener(PoderPayload::registrar);
    }
}
