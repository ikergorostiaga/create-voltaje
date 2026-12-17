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

    public static void register(IEventBus bus) {
        TIPOS.register(bus);
        FLUIDOS.register(bus);
    }
}
