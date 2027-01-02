package com.voltaje.enjambre;

import java.util.function.Supplier;

import com.voltaje.enjambre.llegada.CapsulaEntity;
import com.voltaje.enjambre.caza.CazadorEntity;
import com.voltaje.enjambre.caza.RedEntity;
import com.voltaje.enjambre.colmena.ReinaEntity;
import com.voltaje.enjambre.colmena.RivalEntity;
import com.voltaje.enjambre.ser.CriaEntity;
import com.voltaje.enjambre.ser.HijaEntity;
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
    /** Si vienen cazadores cuando un enjambre llama demasiado la atención. */
    public static GameRules.Key<GameRules.BooleanValue> CAZADORES, GUERRA;

    /** Lo que es cada jugador. */
    public static final Supplier<AttachmentType<Cuerpo>> CUERPO = PEGADOS.register("cuerpo", () -> AttachmentType.builder(Cuerpo::new).serialize(Cuerpo.GUARDAR).copyOnDeath().build());

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> CHISPA = PARTICULAS.register("nanite", () -> new SimpleParticleType(false));

    public static final DeferredHolder<EntityType<?>, EntityType<CapsulaEntity>> CAPSULA = ENTIDADES.register("capsula",
            () -> EntityType.Builder.<CapsulaEntity>of(CapsulaEntity::new, MobCategory.MISC).sized(2, 2.8f).clientTrackingRange(16).updateInterval(2).fireImmune().noSave().noSummon().build("capsula"));
    public static final DeferredHolder<EntityType<?>, EntityType<ReplicaEntity>> REPLICA = ENTIDADES.register("replica",
            () -> EntityType.Builder.<ReplicaEntity>of(ReplicaEntity::new, MobCategory.MISC).sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(10).updateInterval(2).fireImmune().build("replica"));

    public static final DeferredHolder<EntityType<?>, EntityType<NubeEntity>> NUBE = ENTIDADES.register("nube",
            () -> EntityType.Builder.<NubeEntity>of(NubeEntity::new, MobCategory.MISC).sized(0.8f, 0.8f).clientTrackingRange(8).updateInterval(1).fireImmune().noSave().noSummon().build("nube"));

    public static final DeferredHolder<EntityType<?>, EntityType<CriaEntity>> CRIA = ENTIDADES.register("cria", () -> EntityType.Builder.<CriaEntity>of(CriaEntity::new, MobCategory.MISC).sized(0.55f, 0.45f).eyeHeight(0.3f).clientTrackingRange(8).updateInterval(2).build("cria"));
    public static final DeferredHolder<EntityType<?>, EntityType<HijaEntity>> HIJA = ENTIDADES.register("hija", () -> EntityType.Builder.<HijaEntity>of(HijaEntity::new, MobCategory.MISC).sized(0.6f, 0.5f).eyeHeight(0.35f).clientTrackingRange(8).updateInterval(2).build("hija"));
    public static final DeferredHolder<EntityType<?>, EntityType<RivalEntity>> RIVAL = ENTIDADES.register("rival", () -> EntityType.Builder.<RivalEntity>of(RivalEntity::new, MobCategory.MONSTER).sized(0.65f, 0.55f).eyeHeight(0.35f).clientTrackingRange(8).updateInterval(2).build("rival"));
    public static final DeferredHolder<EntityType<?>, EntityType<CazadorEntity>> CAZADOR = ENTIDADES.register("cazador",
            () -> EntityType.Builder.<CazadorEntity>of(CazadorEntity::new, MobCategory.MONSTER).sized(0.6f, 1.95f).eyeHeight(1.7f).clientTrackingRange(10).updateInterval(2).build("cazador"));
    public static final DeferredHolder<EntityType<?>, EntityType<RedEntity>> RED = ENTIDADES.register("red", () -> EntityType.Builder.<RedEntity>of(RedEntity::new, MobCategory.MISC).sized(0.9f, 0.6f).clientTrackingRange(6).updateInterval(1).noSave().noSummon().build("red"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.voltaje.enjambre.nido.AndanteEntity>> ANDANTE = ENTIDADES.register("base_andante",
            () -> EntityType.Builder.<com.voltaje.enjambre.nido.AndanteEntity>of(com.voltaje.enjambre.nido.AndanteEntity::new, MobCategory.MISC).sized(4.6f, 3.4f).clientTrackingRange(14).updateInterval(1).fireImmune().noSummon().build("base_andante"));
    public static final DeferredHolder<EntityType<?>, EntityType<ReinaEntity>> REINA = ENTIDADES.register("reina",
            () -> EntityType.Builder.<ReinaEntity>of(ReinaEntity::new, MobCategory.MONSTER).sized(2.2f, 4.3f).eyeHeight(3.5f).clientTrackingRange(12).updateInterval(1).fireImmune().build("reina"));

    // ---------------------------------------------------------------- sonidos

    public static final Supplier<SoundEvent> SON_FORMAR = sonido("formar"), SON_ABSORBER = sonido("absorber"), SON_DEVORAR = sonido("devorar"), SON_APRENDER = sonido("aprender"), SON_EVOLUCION = sonido("evolucion"), SON_PINCHO = sonido("pincho"),
            SON_TENTACULO = sonido("tentaculo"), SON_MARTILLO = sonido("martillo"), SON_DOLOR = sonido("dolor"), SON_VACIO = sonido("vacio"), SON_CAIDA = sonido("caida"), SON_IMPACTO = sonido("impacto"), SON_VOZ = sonido("voz"),
            SON_CAPSULA = sonido("capsula"), SON_NUBE = sonido("nube"), SON_PIEL = sonido("piel"), SON_LIQUIDO = sonido("liquido"), SON_TRANSFORMAR = sonido("transformar"), SON_NUCLEO = sonido("nucleo"), SON_CRIA = sonido("cria"),
            SON_NIDO = sonido("nido"), SON_CARGA = sonido("carga"), SON_RAYO = sonido("rayo"), SON_RED = sonido("red"), SON_RADIO = sonido("radio"), SON_ALARMA = sonido("alarma"), SON_REINA = sonido("reina"), SON_TITAN = sonido("titan");

    private static Supplier<SoundEvent> sonido(String nombre) {
        return SONIDOS.register(nombre, () -> SoundEvent.createVariableRangeEvent(VoltajeEnjambre.rl(nombre)));
    }

    public static void register(IEventBus bus) {
        ELEGIR = GameRules.register("voltajeEnjambreElegir", GameRules.Category.PLAYER, GameRules.BooleanValue.create(true));
        GUERRA = GameRules.register("voltajeEnjambreGuerra", GameRules.Category.MOBS, GameRules.BooleanValue.create(true));
        CAZADORES = GameRules.register("voltajeEnjambreCazadores", GameRules.Category.MOBS, GameRules.BooleanValue.create(true));
        ENTIDADES.register(bus);
        SONIDOS.register(bus);
        PARTICULAS.register(bus);
        PEGADOS.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(REPLICA.get(), ReplicaEntity.atributos().build());
            e.put(CRIA.get(), CriaEntity.atributos().build());
            e.put(HIJA.get(), HijaEntity.atributos().build());
            e.put(RIVAL.get(), RivalEntity.atributos().build());
            e.put(CAZADOR.get(), CazadorEntity.atributos().build());
            e.put(REINA.get(), ReinaEntity.atributos().build());
        });
    }
}
