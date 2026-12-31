package com.voltaje.cromo;

import java.util.function.Supplier;

import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeComponents;
import com.voltaje.item.ObjetoConEnergia;
import com.voltaje.cromo.ciber.AnclaEntity;
import com.voltaje.cromo.ciber.CentinelaEntity;
import com.voltaje.cromo.ciber.CiberGenerador;
import com.voltaje.cromo.ciber.Conexion;
import com.voltaje.cromo.ciber.CuerpoRedEntity;
import com.voltaje.cromo.ciber.DaemonEntity;
import com.voltaje.cromo.ciber.MascotaEntity;
import com.voltaje.cromo.ciber.ProgramaMalo;
import com.voltaje.cromo.ciber.PulsoEntity;
import com.voltaje.cromo.ciber.RastreadorEntity;
import com.voltaje.cromo.ciber.TroyanoEntity;
import com.voltaje.cromo.ciber.VirusEntity;
import com.voltaje.cromo.ciudad.AerococheEntity;
import com.voltaje.cromo.ciudad.AgenteEntity;
import com.voltaje.cromo.ciudad.CiudadGenerador;
import com.voltaje.cromo.ciudad.CiudadanoEntity;
import com.voltaje.cromo.ciudad.Ficha;
import com.voltaje.cromo.cuerpo.Calidad;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.MicroMisilEntity;
import com.voltaje.cromo.arma.BalaEntity;
import com.voltaje.cromo.gente.CiberpsicopataEntity;
import com.voltaje.cromo.gente.CirujanoEntity;
import com.voltaje.cromo.gente.Cromado;
import com.voltaje.cromo.gente.JefeBandaEntity;
import com.voltaje.cromo.gente.PandilleroEntity;
import com.voltaje.cromo.gente.VoluntarioEntity;
import com.voltaje.cromo.moto.MotoEntity;
import com.voltaje.cromo.sillon.AsientoSillonEntity;
import com.voltaje.cromo.sillon.SillonBlock;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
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

/** Lo que no son bloques ni objetos: el cuerpo que va pegado al jugador, la calidad, los sonidos, el asiento y las conexiones de energía. */
public class CromoRegistro {

    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, VoltajeCromo.MOD_ID);
    private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, VoltajeCromo.MOD_ID);
    private static final DeferredRegister.DataComponents COMPONENTES = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, VoltajeCromo.MOD_ID);
    private static final DeferredRegister<AttachmentType<?>> PEGADOS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, VoltajeCromo.MOD_ID);

    public static final Supplier<AttachmentType<Cuerpo>> CUERPO = PEGADOS.register("cuerpo",
            () -> AttachmentType.builder(() -> new Cuerpo()).serialize(Cuerpo.GUARDAR).copyOnDeath().build());

    public static final Supplier<DataComponentType<Calidad>> CALIDAD = COMPONENTES.registerComponentType("calidad",
            b -> b.persistent(Calidad.CODEC).networkSynchronized(Calidad.STREAM_CODEC));

    public static final DeferredHolder<EntityType<?>, EntityType<AsientoSillonEntity>> ASIENTO = ENTIDADES.register("asiento_sillon",
            () -> EntityType.Builder.<AsientoSillonEntity>of(AsientoSillonEntity::new, MobCategory.MISC)
                    .sized(0.1f, 0.1f).clientTrackingRange(8).updateInterval(20).fireImmune().noSummon().build("asiento_sillon"));

    public static final DeferredHolder<EntityType<?>, EntityType<VoluntarioEntity>> VOLUNTARIO = ENTIDADES.register("voluntario",
            () -> EntityType.Builder.<VoluntarioEntity>of(VoluntarioEntity::new, MobCategory.MISC).sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(10).build("voluntario"));

    public static final DeferredHolder<EntityType<?>, EntityType<MicroMisilEntity>> MICROMISIL = ENTIDADES.register("micromisil",
            () -> EntityType.Builder.<MicroMisilEntity>of(MicroMisilEntity::new, MobCategory.MISC).sized(0.2f, 0.2f).clientTrackingRange(8).updateInterval(2).fireImmune().build("micromisil"));

    public static final DeferredHolder<EntityType<?>, EntityType<CiberpsicopataEntity>> CIBERPSICOPATA = ENTIDADES.register("ciberpsicopata",
            () -> EntityType.Builder.<CiberpsicopataEntity>of(CiberpsicopataEntity::new, MobCategory.MONSTER).sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(10).build("ciberpsicopata"));

    public static final DeferredHolder<EntityType<?>, EntityType<PandilleroEntity>> PANDILLERO = ENTIDADES.register("pandillero",
            () -> EntityType.Builder.<PandilleroEntity>of(PandilleroEntity::new, MobCategory.MONSTER).sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(10).build("pandillero"));

    public static final DeferredHolder<EntityType<?>, EntityType<JefeBandaEntity>> JEFE_BANDA = ENTIDADES.register("jefe_banda",
            () -> EntityType.Builder.<JefeBandaEntity>of(JefeBandaEntity::new, MobCategory.MONSTER).sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(10).build("jefe_banda"));

    public static final DeferredHolder<EntityType<?>, EntityType<CirujanoEntity>> CIRUJANO = ENTIDADES.register("cirujano",
            () -> EntityType.Builder.<CirujanoEntity>of(CirujanoEntity::new, MobCategory.MISC).sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(10).build("cirujano"));

    public static final DeferredHolder<EntityType<?>, EntityType<BalaEntity>> BALA = ENTIDADES.register("bala_inteligente",
            () -> EntityType.Builder.<BalaEntity>of(BalaEntity::new, MobCategory.MISC).sized(0.15f, 0.15f).clientTrackingRange(6).updateInterval(1).fireImmune().noSave().build("bala_inteligente"));

    public static final DeferredHolder<EntityType<?>, EntityType<MotoEntity>> MOTO = ENTIDADES.register("moto_neon",
            () -> EntityType.Builder.<MotoEntity>of(MotoEntity::new, MobCategory.MISC).sized(1, 1.05f).clientTrackingRange(10).updateInterval(2).fireImmune().build("moto_neon"));

    // ---------------------------------------------------------------- la ciudad

    /** Lo que la ciudad sabe de cada uno: la policía, la fama y el encargo que lleva. */
    public static final Supplier<AttachmentType<Ficha>> FICHA = PEGADOS.register("ficha", () -> AttachmentType.builder(() -> new Ficha()).serialize(Ficha.GUARDAR).copyOnDeath().build());

    public static final DeferredHolder<EntityType<?>, EntityType<CiudadanoEntity>> CIUDADANO = ENTIDADES.register("ciudadano",
            () -> EntityType.Builder.<CiudadanoEntity>of(CiudadanoEntity::new, MobCategory.MISC).sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(6).build("ciudadano"));

    public static final DeferredHolder<EntityType<?>, EntityType<AgenteEntity>> AGENTE = ENTIDADES.register("agente",
            () -> EntityType.Builder.<AgenteEntity>of(AgenteEntity::new, MobCategory.MONSTER).sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(8).build("agente"));

    public static final DeferredHolder<EntityType<?>, EntityType<AerococheEntity>> AEROCOCHE = ENTIDADES.register("aerocoche",
            () -> EntityType.Builder.<AerococheEntity>of(AerococheEntity::new, MobCategory.MISC).sized(2.2f, 1.25f).clientTrackingRange(10).updateInterval(2).fireImmune().build("aerocoche"));

    // ---------------------------------------------------------------- el ciberespacio

    /** Los datos que tiene en la red y, mientras está conectado, todo lo que ha dejado fuera. */
    public static final Supplier<AttachmentType<Conexion>> CONEXION = PEGADOS.register("conexion", () -> AttachmentType.builder(() -> new Conexion()).serialize(Conexion.GUARDAR).copyOnDeath().build());

    private static <T extends net.minecraft.world.entity.Entity> DeferredHolder<EntityType<?>, EntityType<T>> deRed(String id, EntityType.EntityFactory<T> f, MobCategory c, float ancho, float alto, int lejos, int cada) {
        return ENTIDADES.register(id, () -> EntityType.Builder.of(f, c).sized(ancho, alto).clientTrackingRange(lejos).updateInterval(cada).fireImmune().build(id));
    }

    public static final DeferredHolder<EntityType<?>, EntityType<VirusEntity>> VIRUS = deRed("virus", VirusEntity::new, MobCategory.MONSTER, 0.85f, 0.85f, 8, 3);
    public static final DeferredHolder<EntityType<?>, EntityType<RastreadorEntity>> RASTREADOR = deRed("rastreador", RastreadorEntity::new, MobCategory.MONSTER, 0.9f, 1.1f, 8, 3);
    public static final DeferredHolder<EntityType<?>, EntityType<CentinelaEntity>> CENTINELA = deRed("centinela", CentinelaEntity::new, MobCategory.MONSTER, 0.9f, 0.9f, 8, 2);
    public static final DeferredHolder<EntityType<?>, EntityType<TroyanoEntity>> TROYANO = deRed("troyano", TroyanoEntity::new, MobCategory.MONSTER, 0.95f, 1.5f, 8, 3);
    public static final DeferredHolder<EntityType<?>, EntityType<AnclaEntity>> ANCLA = deRed("ancla", AnclaEntity::new, MobCategory.MONSTER, 1.2f, 2.6f, 8, 10);
    public static final DeferredHolder<EntityType<?>, EntityType<DaemonEntity>> DAEMON = deRed("daemon", DaemonEntity::new, MobCategory.MONSTER, 3.4f, 3.4f, 10, 1);
    public static final DeferredHolder<EntityType<?>, EntityType<PulsoEntity>> PULSO = deRed("pulso_red", PulsoEntity::new, MobCategory.MISC, 0.3f, 0.3f, 8, 1);
    public static final DeferredHolder<EntityType<?>, EntityType<CuerpoRedEntity>> CUERPO_RED = deRed("cuerpo_conectado", CuerpoRedEntity::new, MobCategory.MISC, 0.8f, 0.8f, 8, 10);
    public static final DeferredHolder<EntityType<?>, EntityType<MascotaEntity>> MASCOTA = deRed("virus_domesticado", MascotaEntity::new, MobCategory.MISC, 0.5f, 0.5f, 8, 2);

    private static final DeferredRegister<com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.chunk.ChunkGenerator>> GENERADORES = DeferredRegister.create(Registries.CHUNK_GENERATOR, VoltajeCromo.MOD_ID);

    static {
        GENERADORES.register("ciudad", () -> CiudadGenerador.CODEC);
        GENERADORES.register("ciberespacio", () -> CiberGenerador.CODEC);
    }

    // ---------------------------------------------------------------- sonidos

    public static final Supplier<SoundEvent> SON_OPERACION = sonido("operacion");
    public static final Supplier<SoundEvent> SON_ENCENDER = sonido("implante_encender");
    public static final Supplier<SoundEvent> SON_APAGAR = sonido("implante_apagar");
    public static final Supplier<SoundEvent> SON_ARRANQUE = sonido("arranque");
    public static final Supplier<SoundEvent> SON_CAMUFLAJE = sonido("camuflaje");
    public static final Supplier<SoundEvent> SON_CAMUFLAJE_FIN = sonido("camuflaje_fin");
    public static final Supplier<SoundEvent> SON_SUPERSALTO = sonido("supersalto");
    public static final Supplier<SoundEvent> SON_CAIDA = sonido("caida_titanio");
    public static final Supplier<SoundEvent> SON_CORAZON = sonido("segundo_corazon");
    public static final Supplier<SoundEvent> SON_PLACA = sonido("golpe_placa");
    public static final Supplier<SoundEvent> SON_ZOOM = sonido("zoom");
    public static final Supplier<SoundEvent> SON_DIGESTOR = sonido("digestor");
    public static final Supplier<SoundEvent> SON_INYECTOR = sonido("inyector");
    public static final Supplier<SoundEvent> SON_CUCHILLAS = sonido("cuchillas");
    public static final Supplier<SoundEvent> SON_CUCHILLAS_SALIR = sonido("cuchillas_salir");
    public static final Supplier<SoundEvent> SON_GORILA = sonido("gorila");
    public static final Supplier<SoundEvent> SON_GORILA_SUELO = sonido("gorila_suelo");
    public static final Supplier<SoundEvent> SON_LATIGO = sonido("latigo");
    public static final Supplier<SoundEvent> SON_MISIL = sonido("misil_brazo");
    public static final Supplier<SoundEvent> SON_MISIL_ESTALLA = sonido("misil_brazo_estalla");
    public static final Supplier<SoundEvent> SON_LENTO = sonido("camara_lenta");
    public static final Supplier<SoundEvent> SON_LENTO_FIN = sonido("camara_lenta_fin");
    public static final Supplier<SoundEvent> SON_FURIA = sonido("berserker");
    public static final Supplier<SoundEvent> SON_HACKEO = sonido("hackeo");
    public static final Supplier<SoundEvent> SON_HACKEADO = sonido("hackeado");
    public static final Supplier<SoundEvent> SON_HACKEO_FALLO = sonido("hackeo_fallo");
    public static final Supplier<SoundEvent> SON_PSICOSIS = sonido("psicosis");
    public static final Supplier<SoundEvent> SON_GLITCH = sonido("glitch");
    public static final Supplier<SoundEvent> SON_SUSURRO = sonido("susurro");
    public static final Supplier<SoundEvent> SON_INHIBIDOR = sonido("inhibidor");
    public static final Supplier<SoundEvent> SON_PISTOLA = sonido("pistola_inteligente");
    public static final Supplier<SoundEvent> SON_KATANA = sonido("katana");
    public static final Supplier<SoundEvent> SON_MOTO_ARRANCA = sonido("moto_arranca");
    public static final Supplier<SoundEvent> SON_MOTO_MOTOR = sonido("moto_motor");
    public static final Supplier<SoundEvent> SON_MOTO_TURBO = sonido("moto_turbo");

    public static final Supplier<SoundEvent> SON_AEROCOCHE = sonido("aerocoche");
    public static final Supplier<SoundEvent> SON_AEROCOCHE_MOTOR = sonido("aerocoche_motor");
    public static final Supplier<SoundEvent> SON_PUERTA_COCHE = sonido("puerta_coche");
    public static final Supplier<SoundEvent> SON_CLAXON = sonido("claxon");
    public static final Supplier<SoundEvent> SON_SIRENA = sonido("sirena");
    public static final Supplier<SoundEvent> SON_BUSCADO = sonido("buscado");
    public static final Supplier<SoundEvent> SON_ALARMA = sonido("alarma");
    public static final Supplier<SoundEvent> SON_CAJERO = sonido("cajero");
    public static final Supplier<SoundEvent> SON_LATA = sonido("lata");
    public static final Supplier<SoundEvent> SON_FORZAR = sonido("forzar_caja");
    public static final Supplier<SoundEvent> SON_CAJA = sonido("abrir_caja");
    public static final Supplier<SoundEvent> SON_ELEVADOR = sonido("elevador");
    public static final Supplier<SoundEvent> SON_ENCARGO = sonido("encargo");
    public static final Supplier<SoundEvent> SON_ENCARGO_HECHO = sonido("encargo_hecho");
    public static final Supplier<SoundEvent> SON_EMBOSCADA = sonido("emboscada");
    public static final Supplier<SoundEvent> SON_CIUDAD = sonido("ambiente_ciudad");
    /** La suena el bioma de la ciudad. */
    public static final Supplier<SoundEvent> MUSICA_CIUDAD = sonido("musica_ciudad");

    public static final Supplier<SoundEvent> SON_INMERSION = sonido("inmersion");
    public static final Supplier<SoundEvent> SON_DESCONEXION = sonido("desconexion");
    public static final Supplier<SoundEvent> SON_EXPULSADO = sonido("expulsado");
    public static final Supplier<SoundEvent> SON_PULSO = sonido("pulso");
    public static final Supplier<SoundEvent> SON_PAQUETE = sonido("salto_paquete");
    public static final Supplier<SoundEvent> SON_PARCHE = sonido("parche");
    public static final Supplier<SoundEvent> SON_MURO = sonido("muro_cae");
    public static final Supplier<SoundEvent> SON_LASER = sonido("laser_red");
    public static final Supplier<SoundEvent> SON_RASTRO = sonido("rastro");
    public static final Supplier<SoundEvent> SON_CODIGO_TECLA = sonido("codigo_tecla");
    public static final Supplier<SoundEvent> SON_CODIGO_BIEN = sonido("codigo_bien");
    public static final Supplier<SoundEvent> SON_CODIGO_MAL = sonido("codigo_mal");
    public static final Supplier<SoundEvent> SON_VIRUS = sonido("virus");
    public static final Supplier<SoundEvent> SON_VIRUS_GOLPE = sonido("virus_golpe");
    public static final Supplier<SoundEvent> SON_VIRUS_MUERE = sonido("virus_muere");
    public static final Supplier<SoundEvent> SON_RASTREADOR = sonido("rastreador");
    public static final Supplier<SoundEvent> SON_TROYANO = sonido("troyano");
    public static final Supplier<SoundEvent> SON_DAEMON = sonido("daemon");
    public static final Supplier<SoundEvent> SON_DAEMON_ESCUDO = sonido("daemon_escudo");
    public static final Supplier<SoundEvent> SON_DAEMON_ONDA = sonido("daemon_onda");
    public static final Supplier<SoundEvent> SON_DAEMON_CARGA = sonido("daemon_carga");
    public static final Supplier<SoundEvent> SON_DAEMON_RAYO = sonido("daemon_rayo");
    /** La suena el bioma del ciberespacio. */
    public static final Supplier<SoundEvent> MUSICA_CIBER = sonido("musica_ciber");

    private static Supplier<SoundEvent> sonido(String nombre) {
        return SONIDOS.register(nombre, () -> SoundEvent.createVariableRangeEvent(VoltajeCromo.rl(nombre)));
    }

    // ----------------------------------------------------------------

    public static void register(IEventBus bus) {
        ENTIDADES.register(bus);
        SONIDOS.register(bus);
        COMPONENTES.register(bus);
        PEGADOS.register(bus);
        GENERADORES.register(bus);
        bus.addListener(CromoRegistro::capacidades);
        bus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(VOLUNTARIO.get(), VoluntarioEntity.atributos().build());
            e.put(CIBERPSICOPATA.get(), Cromado.atributos(170, 0.31, 9).add(Attributes.ARMOR, 6).add(Attributes.KNOCKBACK_RESISTANCE, 0.5).build());
            e.put(PANDILLERO.get(), Cromado.atributos(28, 0.3, 4).add(Attributes.ARMOR, 3).build());
            e.put(JEFE_BANDA.get(), Cromado.atributos(240, 0.3, 11).add(Attributes.ARMOR, 8).add(Attributes.KNOCKBACK_RESISTANCE, 0.7).add(Attributes.SCALE, 1.15).build());
            e.put(CIRUJANO.get(), CirujanoEntity.atributos().build());
            e.put(VIRUS.get(), ProgramaMalo.atributos(10, 0.32, 3).build());
            e.put(RASTREADOR.get(), ProgramaMalo.atributos(22, 0.4, 4).add(Attributes.KNOCKBACK_RESISTANCE, 0.4).build());
            e.put(CENTINELA.get(), ProgramaMalo.atributos(14, 0.3, 2.5).build());
            e.put(TROYANO.get(), ProgramaMalo.atributos(36, 0.33, 6).add(Attributes.ARMOR, 4).add(Attributes.KNOCKBACK_RESISTANCE, 0.6).build());
            e.put(ANCLA.get(), ProgramaMalo.atributos(28, 0, 0).add(Attributes.KNOCKBACK_RESISTANCE, 1).build());
            e.put(DAEMON.get(), ProgramaMalo.atributos(180, 0.3, 5).add(Attributes.KNOCKBACK_RESISTANCE, 1).build());
            e.put(CUERPO_RED.get(), CuerpoRedEntity.atributos().build());
            e.put(MASCOTA.get(), MascotaEntity.atributos().build());
            e.put(CIUDADANO.get(), CiudadanoEntity.atributos().build());
            e.put(AGENTE.get(), Cromado.atributos(30, 0.32, 5).add(Attributes.ARMOR, 6).add(Attributes.KNOCKBACK_RESISTANCE, 0.1).build());
        });
    }

    private static <T extends BlockEntity & TieneEnergia> void energia(RegisterCapabilitiesEvent event, BlockEntityType<T> tipo) {
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, tipo, (be, cara) -> be.getEnergyStorage());
    }

    private static void capacidades(RegisterCapabilitiesEvent event) {
        energia(event, CromoBlockEntities.SILLON.get());
        // el sillón son dos bloques: a la cabecera también le entra energía
        event.registerBlock(Capabilities.EnergyStorage.BLOCK, (level, pos, state, be, cara) -> {
            var principal = SillonBlock.sillon(level, pos, state);
            return principal == null ? null : principal.getEnergyStorage();
        }, CromoBlocks.SILLON.get());
        energia(event, CromoBlockEntities.SILLON_RED.get());
        event.registerBlock(Capabilities.EnergyStorage.BLOCK, (level, pos, state, be, cara) -> {
            var principal = com.voltaje.cromo.ciber.SillonRedBlock.sillon(level, pos, state);
            return principal == null ? null : principal.getEnergyStorage();
        }, com.voltaje.cromo.ciber.CiberBlocks.SILLON.get());
        // la batería del cuerpo: por aquí la carga el poste de carga
        event.registerEntity(Capabilities.EnergyStorage.ENTITY, EntityType.PLAYER, (p, lado) -> {
            Cuerpo c = Cuerpo.si(p);
            return c == null || c.vacio() ? null : c.enchufe();
        });
        // la moto se carga en el poste de carga
        event.registerEntity(Capabilities.EnergyStorage.ENTITY, MOTO.get(), (m, lado) -> m);
        event.registerEntity(Capabilities.EnergyStorage.ENTITY, AEROCOCHE.get(), (c, lado) -> c.modo() == AerococheEntity.LIBRE ? c : null);
        objeto(event, CromoItems.PISTOLA.get());
        objeto(event, CromoItems.MOTO.get());
        objeto(event, com.voltaje.cromo.ciber.CiberItems.CUBIERTA.get());
        objeto(event, com.voltaje.cromo.ciudad.CiudadItems.AEROCOCHE.get());
        event.registerItem(Capabilities.EnergyStorage.ITEM, (s, nada) -> new ComponentEnergyStorage(s, VoltajeComponents.ENERGIA.get(),
                CromoItems.INYECTOR.get().getCapacidad(), CromoItems.INYECTOR.get().getMaxTransferencia(), 0), CromoItems.INYECTOR.get());
    }

    private static <T extends Item & ObjetoConEnergia> void objeto(RegisterCapabilitiesEvent event, T i) {
        event.registerItem(Capabilities.EnergyStorage.ITEM, (s, nada) -> new ComponentEnergyStorage(s, VoltajeComponents.ENERGIA.get(), i.getCapacidad(), i.getMaxTransferencia(), 0), i);
    }
}
