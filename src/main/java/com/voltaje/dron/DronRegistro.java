package com.voltaje.dron;

import java.util.function.Supplier;

import com.voltaje.Voltaje;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registra la entidad del dron de transporte. */
public class DronRegistro {

    public static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Voltaje.MOD_ID);

    public static final Supplier<EntityType<DronEntity>> DRON = ENTIDADES.register("dron",
            () -> EntityType.Builder.<DronEntity>of(DronEntity::new, MobCategory.MISC)
                    .sized(0.8f, 0.45f)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .fireImmune()
                    .noSummon()
                    .build("dron"));

    public static final Supplier<EntityType<com.voltaje.obra.DronConstructorEntity>> DRON_CONSTRUCTOR = ENTIDADES.register("dron_constructor",
            () -> EntityType.Builder.<com.voltaje.obra.DronConstructorEntity>of(com.voltaje.obra.DronConstructorEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.35f)
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .fireImmune()
                    .noSummon()
                    .noSave()
                    .build("dron_constructor"));

    public static void register(IEventBus bus) {
        ENTIDADES.register(bus);
    }
}
