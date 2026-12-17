package com.voltaje.hidrogeno;

import com.voltaje.Voltaje;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** El hidrógeno: un gas que solo se mueve por tuberías y depósitos (no tiene cubo ni bloque). */
public class VoltajeFluidos {

    public static final DeferredRegister<FluidType> TIPOS = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, Voltaje.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDOS = DeferredRegister.create(Registries.FLUID, Voltaje.MOD_ID);

    public static final DeferredHolder<FluidType, FluidType> HIDROGENO_TIPO = TIPOS.register("hidrogeno",
            () -> new FluidType(FluidType.Properties.create().density(-1000).viscosity(200).temperature(300).lightLevel(0)));

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> HIDROGENO = FLUIDOS.register("hidrogeno",
            () -> new BaseFlowingFluid.Source(propiedades()));

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> HIDROGENO_FLUYENDO = FLUIDOS.register("hidrogeno_fluyendo",
            () -> new BaseFlowingFluid.Flowing(propiedades()));

    private static BaseFlowingFluid.Properties propiedades() {
        return new BaseFlowingFluid.Properties(HIDROGENO_TIPO, HIDROGENO, HIDROGENO_FLUYENDO);
    }

    // v0.13: biocombustible (sale del fermentador y lo quema el generador de biocombustible)
    public static final DeferredHolder<FluidType, FluidType> BIO_TIPO = TIPOS.register("biocombustible",
            () -> new FluidType(FluidType.Properties.create().density(850).viscosity(1500).temperature(300)));

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> BIOCOMBUSTIBLE = FLUIDOS.register("biocombustible",
            () -> new BaseFlowingFluid.Source(propiedadesBio()));

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> BIOCOMBUSTIBLE_FLUYENDO = FLUIDOS.register("biocombustible_fluyendo",
            () -> new BaseFlowingFluid.Flowing(propiedadesBio()));

    private static BaseFlowingFluid.Properties propiedadesBio() {
        return new BaseFlowingFluid.Properties(BIO_TIPO, BIOCOMBUSTIBLE, BIOCOMBUSTIBLE_FLUYENDO);
    }


    // v0.14: metales fundidos (de la fundición), petróleo y gasolina
    public record Liquido(String nombre, int color, DeferredHolder<FluidType, FluidType> tipo,
            DeferredHolder<Fluid, BaseFlowingFluid.Source> quieto, DeferredHolder<Fluid, BaseFlowingFluid.Flowing> fluyendo) {
        public boolean metal() {
            return nombre.endsWith("_fundido");
        }
    }

    public static final java.util.List<Liquido> LIQUIDOS = new java.util.ArrayList<>();

    private static Liquido liquido(String nombre, int color, int temperatura, int luz, int densidad) {
        DeferredHolder<FluidType, FluidType> tipo = TIPOS.register(nombre, () -> new FluidType(FluidType.Properties.create()
                .density(densidad).viscosity(densidad * 2).temperature(temperatura).lightLevel(luz)));
        Liquido[] yo = new Liquido[1];
        DeferredHolder<Fluid, BaseFlowingFluid.Source> q = FLUIDOS.register(nombre,
                () -> new BaseFlowingFluid.Source(propiedades(yo[0])));
        DeferredHolder<Fluid, BaseFlowingFluid.Flowing> f = FLUIDOS.register(nombre + "_fluyendo",
                () -> new BaseFlowingFluid.Flowing(propiedades(yo[0])));
        yo[0] = new Liquido(nombre, color, tipo, q, f);
        LIQUIDOS.add(yo[0]);
        return yo[0];
    }

    private static BaseFlowingFluid.Properties propiedades(Liquido l) {
        return new BaseFlowingFluid.Properties(l.tipo(), l.quieto(), l.fluyendo());
    }

    public static final Liquido HIERRO_FUNDIDO = liquido("hierro_fundido", 0xFFE0A080, 1800, 12, 3000);
    public static final Liquido ORO_FUNDIDO = liquido("oro_fundido", 0xFFFFD040, 1300, 12, 3000);
    public static final Liquido COBRE_FUNDIDO = liquido("cobre_fundido", 0xFFF08050, 1350, 12, 3000);
    public static final Liquido ZINC_FUNDIDO = liquido("zinc_fundido", 0xFFC8D8C0, 700, 10, 3000);
    public static final Liquido ACERO_FUNDIDO = liquido("acero_fundido", 0xFFC0C8E0, 1900, 12, 3000);
    public static final Liquido LATON_FUNDIDO = liquido("laton_fundido", 0xFFF0C060, 1200, 12, 3000);
    public static final Liquido PETROLEO = liquido("petroleo", 0xFFFFFFFF, 300, 0, 900);
    public static final Liquido GASOLINA = liquido("gasolina", 0xFFFFFFFF, 300, 0, 750);

    public static void register(IEventBus bus) {
        TIPOS.register(bus);
        FLUIDOS.register(bus);
    }
}
