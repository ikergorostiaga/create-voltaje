package com.voltaje.cromo;

import java.util.function.Supplier;

import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeComponents;
import com.voltaje.cromo.cuerpo.Calidad;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.MicroMisilEntity;
import com.voltaje.cromo.gente.VoluntarioEntity;
import com.voltaje.cromo.sillon.AsientoSillonEntity;
import com.voltaje.cromo.sillon.SillonBlock;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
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

    private static Supplier<SoundEvent> sonido(String nombre) {
        return SONIDOS.register(nombre, () -> SoundEvent.createVariableRangeEvent(VoltajeCromo.rl(nombre)));
    }

    // ----------------------------------------------------------------

    public static void register(IEventBus bus) {
        ENTIDADES.register(bus);
        SONIDOS.register(bus);
        COMPONENTES.register(bus);
        PEGADOS.register(bus);
        bus.addListener(CromoRegistro::capacidades);
        bus.addListener((EntityAttributeCreationEvent e) -> e.put(VOLUNTARIO.get(), VoluntarioEntity.atributos().build()));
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
        // la batería del cuerpo: por aquí la carga el poste de carga
        event.registerEntity(Capabilities.EnergyStorage.ENTITY, EntityType.PLAYER, (p, lado) -> {
            Cuerpo c = Cuerpo.si(p);
            return c == null || c.vacio() ? null : c.enchufe();
        });
        event.registerItem(Capabilities.EnergyStorage.ITEM, (s, nada) -> new ComponentEnergyStorage(s, VoltajeComponents.ENERGIA.get(),
                CromoItems.INYECTOR.get().getCapacidad(), CromoItems.INYECTOR.get().getMaxTransferencia(), 0), CromoItems.INYECTOR.get());
    }
}
