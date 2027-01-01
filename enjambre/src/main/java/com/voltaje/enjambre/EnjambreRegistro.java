package com.voltaje.enjambre;

import java.util.function.Supplier;

import com.voltaje.enjambre.llegada.CapsulaEntity;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.NubeEntity;
import com.voltaje.enjambre.ser.ReplicaEntity;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Las entidades, los sonidos y lo demás que hay que apuntar en el juego. */
public class EnjambreRegistro {

    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, VoltajeEnjambre.MOD_ID);
    private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, VoltajeEnjambre.MOD_ID);
    private static final DeferredRegister<ParticleType<?>> PARTICULAS = DeferredRegister.create(Registries.PARTICLE_TYPE, VoltajeEnjambre.MOD_ID);
    private static final DeferredRegister<AttachmentType<?>> PEGADOS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, VoltajeEnjambre.MOD_ID);

    /** Si a los jugadores nuevos se les pregunta qué quieren ser. */
    public static GameRules.Key<GameRules.BooleanValue> ELEGIR;

    /** Lo que es cada jugador. */
    public static final Supplier<AttachmentType<Cuerpo>> CUERPO = PEGADOS.register("cuerpo", () -> AttachmentType.builder(Cuerpo::new).serialize(Cuerpo.GUARDAR).copyOnDeath().build());

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> CHISPA = PARTICULAS.register("nanite", () -> new SimpleParticleType(false));

    public static final DeferredHolder<EntityType<?>, EntityType<CapsulaEntity>> CAPSULA = ENTIDADES.register("capsula",
            () -> EntityType.Builder.<CapsulaEntity>of(CapsulaEntity::new, MobCategory.MISC).sized(2, 2.8f).clientTrackingRange(16).updateInterval(2).fireImmune().noSave().noSummon().build("capsula"));
    public static final DeferredHolder<EntityType<?>, EntityType<ReplicaEntity>> REPLICA = ENTIDADES.register("replica",
            () -> EntityType.Builder.<ReplicaEntity>of(ReplicaEntity::new, MobCategory.MISC).sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(10).updateInterval(2).fireImmune().build("replica"));

    public static final DeferredHolder<EntityType<?>, EntityType<NubeEntity>> NUBE = ENTIDADES.register("nube",
            () -> EntityType.Builder.<NubeEntity>of(NubeEntity::new, MobCategory.MISC).sized(0.8f, 0.8f).clientTrackingRange(8).updateInterval(1).fireImmune().noSave().noSummon().build("nube"));

    // ---------------------------------------------------------------- sonidos

    public static final Supplier<SoundEvent> SON_FORMAR = sonido("formar"), SON_ABSORBER = sonido("absorber"), SON_DEVORAR = sonido("devorar"), SON_APRENDER = sonido("aprender"), SON_EVOLUCION = sonido("evolucion"), SON_PINCHO = sonido("pincho"),
            SON_TENTACULO = sonido("tentaculo"), SON_MARTILLO = sonido("martillo"), SON_DOLOR = sonido("dolor"), SON_VACIO = sonido("vacio"), SON_CAIDA = sonido("caida"), SON_IMPACTO = sonido("impacto"), SON_VOZ = sonido("voz"),
            SON_CAPSULA = sonido("capsula"), SON_NUBE = sonido("nube"), SON_PIEL = sonido("piel"), SON_LIQUIDO = sonido("liquido"), SON_TRANSFORMAR = sonido("transformar"), SON_NUCLEO = sonido("nucleo");

    private static Supplier<SoundEvent> sonido(String nombre) {
        return SONIDOS.register(nombre, () -> SoundEvent.createVariableRangeEvent(VoltajeEnjambre.rl(nombre)));
    }

    public static void register(IEventBus bus) {
        ELEGIR = GameRules.register("voltajeEnjambreElegir", GameRules.Category.PLAYER, GameRules.BooleanValue.create(true));
        ENTIDADES.register(bus);
        SONIDOS.register(bus);
        PARTICULAS.register(bus);
        PEGADOS.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> e.put(REPLICA.get(), ReplicaEntity.atributos().build()));
    }
}
