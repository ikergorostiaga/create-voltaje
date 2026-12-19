package com.voltaje.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import com.voltaje.Voltaje;
import com.voltaje.red.RedMenu;
import com.voltaje.red.RedPayload;
import com.voltaje.red.TerminalRedBlockEntity;

import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenCustomHashMap;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Pantalla de la terminal de la red: todo lo que hay en los inventarios conectados, con buscador, orden por cantidad
 * o por nombre, y una mesa de crafteo que coge los ingredientes de la red.
 * Clic izquierdo: coger un montón. Clic derecho: coger uno. Mayúsculas + clic: a tu inventario.
 * Con algo en el ratón, clic en la lista: guardarlo (clic derecho: guardar uno).
 * Con el botón "Fabricar" la lista enseña todo lo que se hace en una mesa de crafteo: clic para pedirlo y la terminal lo
 * fabrica con lo que hay en la red (y las piezas intermedias también).
 */
public class RedScreen extends AbstractContainerScreen<RedMenu> {

    private static final ResourceLocation FONDO = ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "textures/gui/terminal_red.png");
    private static final int COLS = 9, FILAS = 5, GX = 8, GY = 18;
    /** Dónde está en la imagen la flecha naranja de la mesa de crafteo. */
    private static boolean porNombre = false;
    /** Modo fabricar: la lista son recetas en vez de lo que hay. */
    private static boolean fabricar = false;
    private static final int[] CANTIDADES = { 1, 8, 16, 32, 64 };
    private static int cantidadIdx = 0;

    /** Un objeto que se puede fabricar, sus recetas y si se puede con lo que hay en la red (sin piezas intermedias). */
    private static final class Fabricable {
        final ItemStack tipo;
        final List<RecipeHolder<CraftingRecipe>> recetas = new ArrayList<>();
        boolean posible;

        Fabricable(ItemStack tipo) {
            this.tipo = tipo;
        }
    }

    private List<Fabricable> fabricables;
    private int versionPosibles = -1;
    private Button botonFabricar, botonCantidad;

    private EditBox buscador;
    private Button orden;
    private int scroll = 0;
    private int version = -1;
    private String busquedaAntes = "";
    private final List<RedMenu.Entrada> visibles = new ArrayList<>();

    public RedScreen(RedMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 194;
        imageHeight = 256;
        inventoryLabelY = 10_000; // no se dibuja: no hay sitio
    }

    @Override
    protected void init() {
        super.init();
        buscador = new EditBox(font, leftPos + 99, topPos + 5, 72, 10, Component.literal("Buscar"));
        buscador.setBordered(false);
        buscador.setMaxLength(40);
        buscador.setTextColor(0xFFFFFF);
        buscador.setHint(Component.literal("Buscar..."));
        addRenderableWidget(buscador);
        orden = addRenderableWidget(Button.builder(Component.literal(porNombre ? "A" : "#"), b -> {
            porNombre = !porNombre;
            b.setMessage(Component.literal(porNombre ? "A" : "#"));
            version = -1;
        }).bounds(leftPos + 175, topPos + 3, 14, 12).build());
        orden.setTooltip(Tooltip.create(Component.literal("Ordenar por cantidad (#) o por nombre (A)")));
        Button vaciar = addRenderableWidget(Button.builder(Component.literal("x"),
                b -> PacketDistributor.sendToServer(new RedPayload(ItemStack.EMPTY, RedPayload.VACIAR_MESA)))
                .bounds(leftPos + 10, topPos + 114, 14, 14).build());
        vaciar.setTooltip(Tooltip.create(Component.literal("Devolver la mesa de crafteo a la red")));
        botonFabricar = addRenderableWidget(Button.builder(Component.literal(fabricar ? "Volver" : "Fabricar"), b -> {
            fabricar = !fabricar;
            b.setMessage(Component.literal(fabricar ? "Volver" : "Fabricar"));
            botonCantidad.visible = fabricar;
            version = -1;
            scroll = 0;
        }).bounds(leftPos + 148, topPos + 128, 40, 13).build());
        botonFabricar.setTooltip(Tooltip.create(Component.literal("Pedir que la terminal fabrique cosas con lo que hay en la red")));
        botonCantidad = addRenderableWidget(Button.builder(Component.literal("x" + CANTIDADES[cantidadIdx]), b -> {
            cantidadIdx = (cantidadIdx + 1) % CANTIDADES.length;
            b.setMessage(Component.literal("x" + CANTIDADES[cantidadIdx]));
        }).bounds(leftPos + 148, topPos + 142, 40, 12).build());
        botonCantidad.setTooltip(Tooltip.create(Component.literal("Cuántos fabrica cada clic")));
        botonCantidad.visible = fabricar;
    }

    /** Todo lo que se hace en una mesa de crafteo (se calcula una vez al abrir la pantalla). */
    private List<Fabricable> fabricables() {
        if (fabricables != null)
            return fabricables;
        fabricables = new ArrayList<>();
        if (minecraft == null || minecraft.level == null)
            return fabricables;
        Object2ObjectLinkedOpenCustomHashMap<ItemStack, Fabricable> m = new Object2ObjectLinkedOpenCustomHashMap<>(TerminalRedBlockEntity.IGUALES);
        for (RecipeHolder<CraftingRecipe> r : minecraft.level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            if (r.value().isSpecial() || r.value().getIngredients().isEmpty())
                continue;
            ItemStack res = r.value().getResultItem(minecraft.level.registryAccess());
            if (res.isEmpty())
                continue;
            ItemStack clave = res.copyWithCount(1);
            m.computeIfAbsent(clave, k -> new Fabricable(clave)).recetas.add(r);
        }
        fabricables.addAll(m.values());
        return fabricables;
    }

    /** Marca qué se puede fabricar ya mismo con lo que hay en la red. */
    private void calcularPosibles() {
        if (versionPosibles == menu.version)
            return;
        versionPosibles = menu.version;
        java.util.Map<Item, List<Integer>> porItem = new java.util.HashMap<>();
        for (int i = 0; i < menu.lista.size(); i++)
            porItem.computeIfAbsent(menu.lista.get(i).tipo().getItem(), k -> new ArrayList<>()).add(i);
        for (Fabricable f : fabricables()) {
            f.posible = false;
            for (RecipeHolder<CraftingRecipe> r : f.recetas)
                if (posible(r.value(), porItem)) {
                    f.posible = true;
                    break;
                }
        }
    }

    private boolean posible(CraftingRecipe r, java.util.Map<Item, List<Integer>> porItem) {
        java.util.Map<Integer, Integer> usados = new java.util.HashMap<>();
        for (Ingredient ing : r.getIngredients()) {
            if (ing.isEmpty())
                continue;
            boolean ok = false;
            for (ItemStack op : ing.getItems()) {
                List<Integer> idxs = porItem.get(op.getItem());
                if (idxs == null)
                    continue;
                for (int i : idxs) {
                    RedMenu.Entrada e = menu.lista.get(i);
                    int u = usados.getOrDefault(i, 0);
                    if (u < e.cantidad() && ing.test(e.tipo())) {
                        usados.put(i, u + 1);
                        ok = true;
                        break;
                    }
                }
                if (ok)
                    break;
            }
            if (!ok)
                return false;
        }
        return true;
    }

    private void actualizar() {
        String q = buscador == null ? "" : buscador.getValue().trim().toLowerCase(Locale.ROOT);
        if (version != menu.version || !q.equals(busquedaAntes)) {
            version = menu.version;
            busquedaAntes = q;
            visibles.clear();
            if (fabricar) {
                // En modo fabricar, "cantidad" es 1 si se puede ya con lo que hay y 0 si puede que falte algo
                calcularPosibles();
                for (Fabricable f : fabricables())
                    if (coincide(f.tipo, q))
                        visibles.add(new RedMenu.Entrada(f.tipo, f.posible ? 1 : 0));
                Comparator<RedMenu.Entrada> c = Comparator.comparing(e -> -e.cantidad());
                visibles.sort(c.thenComparing(e -> e.tipo().getHoverName().getString().toLowerCase(Locale.ROOT)));
            } else {
                for (RedMenu.Entrada e : menu.lista)
                    if (coincide(e.tipo(), q))
                        visibles.add(e);
                if (porNombre)
                    visibles.sort(Comparator.comparing(e -> e.tipo().getHoverName().getString().toLowerCase(Locale.ROOT)));
                else
                    visibles.sort((x, y) -> Integer.compare(y.cantidad(), x.cantidad()));
            }
        }
        int maxScroll = Math.max(0, (visibles.size() + COLS - 1) / COLS - FILAS);
        scroll = Mth.clamp(scroll, 0, maxScroll);
    }

    private static boolean coincide(ItemStack s, String q) {
        return q.isEmpty() || s.getHoverName().getString().toLowerCase(Locale.ROOT).contains(q)
                || (q.startsWith("@") && s.getItemHolder().getRegisteredName().contains(q.substring(1)));
    }

    private static String corto(int n) {
        if (n < 1000)
            return String.valueOf(n);
        if (n < 1_000_000)
            return (n < 10_000 ? String.format(Locale.ROOT, "%.1f", n / 1000f) : String.valueOf(n / 1000)) + "k";
        return String.format(Locale.ROOT, "%.1f", n / 1_000_000f) + "M";
    }

    /** Qué hueco de la lista está debajo del ratón (-1 si ninguno). */
    private int huecoEn(double mx, double my) {
        int x = (int) (mx - leftPos - GX), y = (int) (my - topPos - GY);
        if (x < 0 || y < 0 || x >= COLS * 18 || y >= FILAS * 18)
            return -1;
        return (y / 18) * COLS + (x / 18);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        actualizar();
        super.render(g, mouseX, mouseY, partialTick);
        int h = huecoEn(mouseX, mouseY);
        int idx = h < 0 ? -1 : h + scroll * COLS;
        if (idx >= 0 && idx < visibles.size() && menu.getCarried().isEmpty()) {
            RedMenu.Entrada e = visibles.get(idx);
            List<Component> lineas = new ArrayList<>(getTooltipFromContainerItem(e.tipo()));
            if (fabricar) {
                lineas.add(e.cantidad() > 0 ? Component.literal("Se puede fabricar con lo que hay").withStyle(ChatFormatting.GREEN)
                        : Component.literal("Puede que falten ingredientes").withStyle(ChatFormatting.GRAY));
                lineas.add(Component.literal("Clic: fabricar " + CANTIDADES[cantidadIdx] + " · Clic derecho: 1").withStyle(ChatFormatting.DARK_GRAY));
                lineas.add(Component.literal("Mayúsculas + clic: guardarlo en la red").withStyle(ChatFormatting.DARK_GRAY));
            } else
            {
                lineas.add(Component.literal("En la red: " + e.cantidad()).withStyle(ChatFormatting.GRAY));
                lineas.add(Component.literal("Clic con la rueda: marcar en qué cofre está").withStyle(ChatFormatting.DARK_GRAY));
            }
            g.renderComponentTooltip(font, lineas, mouseX, mouseY);
        } else {
            renderTooltip(g, mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(FONDO, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        for (int i = 0; i < COLS * FILAS; i++) {
            int idx = i + scroll * COLS;
            if (idx >= visibles.size())
                break;
            RedMenu.Entrada e = visibles.get(idx);
            int x = leftPos + GX + (i % COLS) * 18 + 1, y = topPos + GY + (i / COLS) * 18 + 1;
            g.renderItem(e.tipo(), x, y);
            if (fabricar) {
                if (e.cantidad() == 0) {
                    g.pose().pushPose();
                    g.pose().translate(0, 0, 200);
                    g.fill(x, y, x + 16, y + 16, 0x90303038);
                    g.pose().popPose();
                }
                continue;
            }
            String n = corto(e.cantidad());
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            g.pose().scale(0.5f, 0.5f, 1f);
            g.drawString(font, n, (x + 16) * 2 - font.width(n), (y + 12) * 2, 0xFFFFFF, true);
            g.pose().popPose();
        }
        int hv = huecoEn(mouseX, mouseY);
        if (hv >= 0) {
            int x = leftPos + GX + (hv % COLS) * 18 + 1, y = topPos + GY + (hv / COLS) * 18 + 1;
            g.fill(x, y, x + 16, y + 16, 0x80FFFFFF);
        }
        // Barra de desplazamiento
        int filas = (visibles.size() + COLS - 1) / COLS;
        if (filas > FILAS) {
            int alto = FILAS * 18;
            int barra = Math.max(8, alto * FILAS / filas);
            int y = topPos + GY + (alto - barra) * scroll / Math.max(1, filas - FILAS);
            g.fill(leftPos + 175, y, leftPos + 187, y + barra, 0xFF373737);
            g.fill(leftPos + 175, y, leftPos + 186, y + barra - 1, 0xFFFFFFFF);
            g.fill(leftPos + 176, y + 1, leftPos + 186, y + barra - 1, 0xFFC6C6C6);
        }
        if (!menu.encendida)
            g.drawCenteredString(font, "Sin energía", leftPos + GX + COLS * 9, topPos + GY + FILAS * 9 - 4, 0xFF5555);
        else if (menu.lista.isEmpty() && !fabricar)
            g.drawCenteredString(font, "Conecta cofres con tubos", leftPos + GX + COLS * 9, topPos + GY + FILAS * 9 - 4, 0xAAAAAA);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, fabricar ? "Fabricar" : "Terminal", titleLabelX, titleLabelY, fabricar ? 0xB05A10 : 0x404040, false);
        String t = fabricar ? visibles.size() + " recetas" : menu.lista.size() + " tipos";
        g.drawString(font, t, 186 - font.width(t), 156, 0x606060, false);
        if (menu.remoto)
            g.drawString(font, "Mando", 150, 118, 0x3A7BD5, false);
        // El aviso del último pedido (abajo de la lista, unos segundos)
        if (System.currentTimeMillis() < menu.avisoHasta && !menu.aviso.getString().isEmpty()) {
            List<net.minecraft.util.FormattedCharSequence> l = font.split(menu.aviso, COLS * 18 - 6);
            int alto = l.size() * 10 + 4;
            int y0 = GY + FILAS * 18 - alto;
            g.pose().pushPose();
            g.pose().translate(0, 0, 300);
            g.fill(GX, y0, GX + COLS * 18, GY + FILAS * 18, 0xE0101018);
            for (int i = 0; i < l.size(); i++)
                g.drawString(font, l.get(i), GX + 3, y0 + 3 + i * 10, 0xFFFFFF, false);
            g.pose().popPose();
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int h = huecoEn(mx, my);
        if (h >= 0) {
            if (!menu.getCarried().isEmpty()) {
                int idx = h + scroll * COLS;
                // Con lo mismo en el ratón y mayúsculas: coger más en vez de guardar
                if (Screen.hasShiftDown() && idx < visibles.size()) {
                    enviar(visibles.get(idx).tipo().copyWithCount(1), button == 1 ? RedPayload.COGER_UNO : RedPayload.COGER);
                    return true;
                }
                enviar(ItemStack.EMPTY, button == 1 ? RedPayload.METER_UNO : RedPayload.METER);
                return true;
            }
            int idx = h + scroll * COLS;
            if (idx < visibles.size()) {
                ItemStack tipo = visibles.get(idx).tipo().copyWithCount(1);
                if (button == 2 && !fabricar) {
                    enviar(tipo, RedPayload.LOCALIZAR);
                    return true;
                }
                if (fabricar) {
                    int n = button == 1 ? 1 : CANTIDADES[cantidadIdx];
                    PacketDistributor.sendToServer(new RedPayload(tipo, Screen.hasShiftDown() ? RedPayload.FABRICAR_RED : RedPayload.FABRICAR, n));
                    return true;
                }
                int modo = Screen.hasShiftDown() ? RedPayload.AL_INVENTARIO
                        : button == 1 ? RedPayload.COGER_UNO : RedPayload.COGER;
                enviar(tipo, modo);
            }
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    private void enviar(ItemStack tipo, int modo) {
        PacketDistributor.sendToServer(new RedPayload(tipo, modo));
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        scroll -= (int) Math.signum(sy);
        actualizar();
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (buscador.isFocused()) {
            if (key == 256) { // Esc
                onClose();
                return true;
            }
            buscador.keyPressed(key, scan, mods);
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
