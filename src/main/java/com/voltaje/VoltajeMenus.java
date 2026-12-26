package com.voltaje;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

import com.voltaje.gui.TipoGui;
import com.voltaje.gui.VoltajeMenu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registra un tipo de pantalla por cada {@link TipoGui}. */
public class VoltajeMenus {

    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, Voltaje.MOD_ID);
    private static final Map<TipoGui, Supplier<MenuType<VoltajeMenu>>> TYPES = new EnumMap<>(TipoGui.class);

    static {
        for (TipoGui tipo : TipoGui.values())
            TYPES.put(tipo, MENUS.register(tipo.nombre,
                    () -> IMenuTypeExtension.create((id, inv, buf) -> VoltajeMenu.fromNetwork(tipo, id, inv, buf))));
    }

    public static final Supplier<MenuType<com.voltaje.almacen.AlmacenMenu>> ALMACEN = MENUS.register("almacen",
            () -> IMenuTypeExtension.create(com.voltaje.almacen.AlmacenMenu::fromNetwork));

    public static final Supplier<MenuType<com.voltaje.red.RedMenu>> RED = MENUS.register("terminal_red",
            () -> IMenuTypeExtension.create(com.voltaje.red.RedMenu::fromNetwork));

    public static final Supplier<MenuType<com.voltaje.tableta.TabletaMenu>> TABLETA = MENUS.register("tableta",
            () -> IMenuTypeExtension.create(com.voltaje.tableta.TabletaMenu::fromNetwork));

    public static final Supplier<MenuType<com.voltaje.obra.ConstructoraMenu>> CONSTRUCTORA = MENUS.register("base_constructora",
            () -> IMenuTypeExtension.create(com.voltaje.obra.ConstructoraMenu::deRed));

    public static final Supplier<MenuType<com.voltaje.genetica.LaboratorioMenu>> LABORATORIO = MENUS.register("laboratorio_genetico",
            () -> IMenuTypeExtension.create(com.voltaje.genetica.LaboratorioMenu::deRed));

    public static MenuType<VoltajeMenu> get(TipoGui tipo) {
        return TYPES.get(tipo).get();
    }
}
