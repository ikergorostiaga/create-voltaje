package com.voltaje.vehiculo;

import java.util.function.Supplier;

import com.voltaje.Voltaje;
import com.voltaje.robot.RobotEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registra el patinete eléctrico y el robot ayudante. */
public class VehiculoRegistro {

    public static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, Voltaje.MOD_ID);

    public static final Supplier<EntityType<PatineteEntity>> PATINETE = ENTIDADES.register("patinete",
            () -> EntityType.Builder.<PatineteEntity>of(PatineteEntity::new, MobCategory.MISC)
                    .sized(0.7f, 0.5f)
                    .clientTrackingRange(10)
                    .noSummon()
                    .build("patinete"));

    public static final Supplier<EntityType<RobotEntity>> ROBOT = ENTIDADES.register("robot",
            () -> EntityType.Builder.<RobotEntity>of(RobotEntity::new, MobCategory.MISC)
                    .sized(0.6f, 1.8f)
                    .clientTrackingRange(10)
                    .build("robot"));

    public static final Supplier<EntityType<CocheEntity>> COCHE = ENTIDADES.register("coche",
            () -> EntityType.Builder.<CocheEntity>of(CocheEntity::new, MobCategory.MISC)
                    .sized(1.5f, 1.25f)
                    .clientTrackingRange(10)
                    .noSummon()
                    .build("coche"));

    public static final Supplier<EntityType<LanchaEntity>> LANCHA = ENTIDADES.register("lancha",
            () -> EntityType.Builder.<LanchaEntity>of(LanchaEntity::new, MobCategory.MISC)
                    .sized(1.375f, 0.5625f)
                    .eyeHeight(0.5625f)
                    .clientTrackingRange(10)
                    .noSummon()
                    .build("lancha"));

    public static void register(IEventBus bus) {
        ENTIDADES.register(bus);
        bus.addListener(VehiculoRegistro::atributos);
    }

    private static void atributos(EntityAttributeCreationEvent event) {
        event.put(ROBOT.get(), RobotEntity.atributos().build());
    }
}
