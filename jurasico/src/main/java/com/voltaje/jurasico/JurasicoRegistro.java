package com.voltaje.jurasico;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeComponents;
import com.voltaje.granja.MaquinaGranja;
import com.voltaje.jurasico.dino.DinoEntity;
import com.voltaje.jurasico.dino.EscupitajoEntity;
import com.voltaje.jurasico.item.DardoEntity;
import com.voltaje.jurasico.item.RifleItem;
import com.voltaje.jurasico.laboratorio.LabMenu;
import com.voltaje.jurasico.dino.Especie;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.energy.ComponentEnergyStorage;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Lo que no son bloques ni objetos: los dinosaurios, lo que guardan los objetos y los sonidos. */
public class JurasicoRegistro {

    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, VoltajeJurasico.MOD_ID);
    private static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, VoltajeJurasico.MOD_ID);
    private static final DeferredRegister.DataComponents COMPONENTES = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, VoltajeJurasico.MOD_ID);

    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, VoltajeJurasico.MOD_ID);

    /** Un tipo de bicho por especie, todos con la misma clase. */
    public static final Map<Especie, DeferredHolder<EntityType<?>, EntityType<DinoEntity>>> DINOS = new EnumMap<>(Especie.class);

    static {
        for (Especie e : Especie.values())
            DINOS.put(e, ENTIDADES.register(e.id, () -> EntityType.Builder.<DinoEntity>of(DinoEntity::new, e.nada() ? MobCategory.WATER_CREATURE : MobCategory.CREATURE)
                    .sized(e.ancho, e.alto).eyeHeight(e.alto * 0.86f).clientTrackingRange(12).build(e.id)));
    }

    public static final DeferredHolder<EntityType<?>, EntityType<EscupitajoEntity>> ESCUPITAJO = ENTIDADES.register("escupitajo",
            () -> EntityType.Builder.<EscupitajoEntity>of(EscupitajoEntity::new, MobCategory.MISC).sized(0.3f, 0.3f).clientTrackingRange(6).updateInterval(5).noSummon().build("escupitajo"));
    public static final DeferredHolder<EntityType<?>, EntityType<DardoEntity>> DARDO = ENTIDADES.register("dardo",
            () -> EntityType.Builder.<DardoEntity>of(DardoEntity::new, MobCategory.MISC).sized(0.2f, 0.2f).clientTrackingRange(6).updateInterval(5).build("dardo"));

    public static final Supplier<MenuType<LabMenu>> MENU_LAB = MENUS.register("laboratorio_dinos", () -> IMenuTypeExtension.create(LabMenu::deRed));

    /** De qué dinosaurio es una muestra, un huevo... */
    public static final Supplier<DataComponentType<Especie>> ESPECIE = COMPONENTES.registerComponentType("especie",
            b -> b.persistent(Especie.CODEC).networkSynchronized(Especie.STREAM_CODEC));
    /** Cuánto ADN lleva la muestra, de 1 a 100. */
    public static final Supplier<DataComponentType<Integer>> GENOMA = COMPONENTES.registerComponentType("genoma",
            b -> b.persistent(com.mojang.serialization.Codec.intRange(1, 100)).networkSynchronized(ByteBufCodecs.VAR_INT));
    /** Cuál de los tres colores tendrá al nacer. */
    public static final Supplier<DataComponentType<Integer>> TONO = COMPONENTES.registerComponentType("tono",
            b -> b.persistent(com.mojang.serialization.Codec.intRange(0, 2)).networkSynchronized(ByteBufCodecs.VAR_INT));

    // ---------------------------------------------------------------- sonidos

    public static final Supplier<SoundEvent> SON_TREX = sonido("trex");
    public static final Supplier<SoundEvent> SON_TREX_RUGIDO = sonido("trex_rugido");
    public static final Supplier<SoundEvent> SON_RAPTOR = sonido("raptor");
    public static final Supplier<SoundEvent> SON_RAPTOR_ATAQUE = sonido("raptor_ataque");
    public static final Supplier<SoundEvent> SON_DILO = sonido("dilofosaurio");
    public static final Supplier<SoundEvent> SON_HERBIVORO = sonido("herbivoro");
    public static final Supplier<SoundEvent> SON_BRAQUIO = sonido("braquiosaurio");
    public static final Supplier<SoundEvent> SON_PTERA = sonido("pteranodon");
    public static final Supplier<SoundEvent> SON_MOSA = sonido("mosasaurio");
    public static final Supplier<SoundEvent> SON_PASO = sonido("paso_gigante");
    public static final Supplier<SoundEvent> SON_MORDISCO = sonido("mordisco");
    public static final Supplier<SoundEvent> SON_ESCUPE = sonido("escupitajo");
    public static final Supplier<SoundEvent> SON_DARDO = sonido("rifle_dardos");
    public static final Supplier<SoundEvent> SON_CERCA = sonido("valla_chispazo");
    public static final Supplier<SoundEvent> SON_ALARMA = sonido("alarma_parque");
    public static final Supplier<SoundEvent> SON_PORTON = sonido("porton");
    public static final Supplier<SoundEvent> SON_CASCARA = sonido("huevo_rompe");
    public static final Supplier<SoundEvent> SON_CEPILLO = sonido("limpiar_fosil");
    public static final Supplier<SoundEvent> SON_SECUENCIA = sonido("secuenciar");

    private static Supplier<SoundEvent> sonido(String nombre) {
        return SONIDOS.register(nombre, () -> SoundEvent.createVariableRangeEvent(VoltajeJurasico.rl(nombre)));
    }

    public static void register(IEventBus bus) {
        ENTIDADES.register(bus);
        SONIDOS.register(bus);
        COMPONENTES.register(bus);
        MENUS.register(bus);
        bus.addListener(JurasicoRegistro::capacidades);
        bus.addListener((EntityAttributeCreationEvent e) -> {
            for (Especie x : Especie.values())
                e.put(DINOS.get(x).get(), DinoEntity.atributos(x).build());
        });
    }

    private static <T extends BlockEntity & TieneEnergia> void energia(RegisterCapabilitiesEvent e, BlockEntityType<T> t) {
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, t, (be, cara) -> be.getEnergyStorage());
    }

    private static <T extends MaquinaGranja> void maquina(RegisterCapabilitiesEvent e, BlockEntityType<T> t) {
        energia(e, t);
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, t, (be, cara) -> be.getItemHandler());
    }

    /** Los cables, tolvas y tubos ven las máquinas por aquí. */
    private static void capacidades(RegisterCapabilitiesEvent e) {
        maquina(e, JurasicoBlockEntities.LIMPIADORA.get());
        maquina(e, JurasicoBlockEntities.SECUENCIADOR.get());
        maquina(e, JurasicoBlockEntities.INCUBADORA.get());
        energia(e, JurasicoBlockEntities.POSTE.get());
        energia(e, JurasicoBlockEntities.PUERTA.get());
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, JurasicoBlockEntities.COMEDERO.get(), (be, cara) -> be.objetos());
        RifleItem r = JurasicoItems.RIFLE.get();
        e.registerItem(Capabilities.EnergyStorage.ITEM, (s, nada) -> new ComponentEnergyStorage(s, VoltajeComponents.ENERGIA.get(), r.getCapacidad(), r.getMaxTransferencia(), 0), r);
    }
}
