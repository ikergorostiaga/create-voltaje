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

/** Registra los vehículos eléctricos y el robot ayudante. */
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

    public static final Supplier<EntityType<AvionetaEntity>> AVIONETA = ENTIDADES.register("avioneta",
            () -> EntityType.Builder.<AvionetaEntity>of(AvionetaEntity::new, MobCategory.MISC)
                    .sized(1.6f, 1.6f)
                    .clientTrackingRange(16)
                    .updateInterval(1)
                    .build("avioneta"));

    /** Lo que lleva por dentro de los tubos al que viaja: no se ve, y se guarda con él por si sale del juego a medio camino. */
    public static final Supplier<EntityType<com.voltaje.viaje.ViajeroEntity>> VIAJERO = ENTIDADES.register("viajero",
            () -> EntityType.Builder.<com.voltaje.viaje.ViajeroEntity>of(com.voltaje.viaje.ViajeroEntity::new, MobCategory.MISC)
                    .sized(0.4f, 0.4f)
                    .clientTrackingRange(10)
                    .updateInterval(10)
                    .fireImmune()
                    .build("viajero"));

    public static void register(IEventBus bus) {
        ENTIDADES.register(bus);
        bus.addListener(VehiculoRegistro::atributos);
    }

    private static void atributos(EntityAttributeCreationEvent event) {
        event.put(ROBOT.get(), RobotEntity.atributos().build());
    }
}
