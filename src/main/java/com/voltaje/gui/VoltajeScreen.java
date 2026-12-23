package com.voltaje.gui;

import com.voltaje.Voltaje;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** Lo que se dibuja en la pantalla: el fondo, la barra de energía y la flecha de progreso. */
public class VoltajeScreen extends AbstractContainerScreen<VoltajeMenu> {

    private static final int BAR_X = 10, BAR_Y = 17, BAR_W = 12, BAR_H = 52;
    /** Dónde están en la imagen la flecha naranja y la llama encendida (herramientas/texturas/gui_progreso.py). */
    private static final int FLECHA_U = 180, FLECHA_V = 0, LLAMA_U = 180, LLAMA_V = 20;
    private final ResourceLocation texture;

    public VoltajeScreen(VoltajeMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = imageHeight - 94;
        this.texture = ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "textures/gui/" + menu.tipo.nombre + ".png");
    }

    @Override
    protected void init() {
        super.init();
        // La batería tiene un botón para elegir por qué cara sale la energía
        if (menu.tipo == TipoGui.BATERIA || menu.tipo == TipoGui.TUBO_FILTRO)
            addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("Caras"),
                    b -> com.voltaje.client.PantallaCaras.abrirDesdeMenu(menu.pos))
                    .bounds(leftPos + imageWidth - 50, topPos + 4, 44, 14).build());
        // La mesa de encantar: elegir encantamiento y nivel, y encantar
        if (menu.tipo == TipoGui.ENCANTADORA) {
            boton("<", 58, 18, 12, 0);
            boton(">", 158, 18, 12, 1);
            boton("-", 58, 34, 12, 2);
            boton("+", 158, 34, 12, 3);
            boton("Encantar", 82, 52, 64, 4);
        }
        // La impresora 3D: elegir qué pieza imprime (y el generador de bloques, qué bloque)
        if (menu.tipo == TipoGui.IMPRESORA || menu.tipo == TipoGui.GENERADOR_BLOQUES) {
            boton("<", 30, 17, 12, 0);
            boton(">", 66, 17, 12, 1);
        }
        // El comerciante: elegir el trato. El exportador: cuántos mantener.
        if (menu.tipo == TipoGui.COMPACTADOR)
            boton("Modo", 85, 56, 30, 0);
        if (menu.tipo == TipoGui.COMERCIANTE) {
            boton("<", 50, 17, 12, 0);
            boton(">", 136, 17, 12, 1);
        }
        if (menu.tipo == TipoGui.EXPORTADOR_RED) {
            boton("-", 100, 44, 20, 0);
            boton("+", 124, 44, 20, 1);
        }
        // El equipo de sonido: atrás, poner o parar, siguiente, qué hace al acabar y el volumen
        if (menu.tipo == TipoGui.EQUIPO_SONIDO) {
            boton("«", 90, 44, 18, 0);
            boton("", 110, 44, 20, 1);
            boton("»", 132, 44, 18, 2);
            boton("", 90, 59, 60, 3);
            boton("+", 153, 44, 14, 5);
            boton("-", 153, 59, 14, 4);
        }
        // El banco de experiencia: guardar y sacar
        if (menu.tipo == TipoGui.BANCO_XP) {
            boton("Guardar 1", 30, 40, 46, 0);
            boton("Todo", 78, 40, 30, 1);
            boton("Sacar 1", 30, 56, 46, 2);
            boton("Todo", 78, 56, 30, 3);
        }
    }

    private void boton(String texto, int x, int y, int ancho, int id) {
        addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal(texto),
                b -> {
                    if (minecraft != null && minecraft.gameMode != null)
                        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
                })
                .bounds(leftPos + x, topPos + y, ancho, 13).build());
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        if (menu.tipo == TipoGui.IMPRESORA) {
            var p = com.voltaje.impresora.ImpresoraBlockEntity.pieza(menu.getExtra(0));
            net.minecraft.world.item.ItemStack s = p.resultado();
            g.renderItem(s, 46, 16);
            g.renderItemDecorations(font, s, 46, 16);
            g.drawString(font, Component.literal(p.plastico() + " plástico"), 82, 21, 0xFF404040, false);
            return;
        }
        if (menu.tipo == TipoGui.GENERADOR_BLOQUES) {
            net.minecraft.world.item.ItemStack s = com.voltaje.genbloques.GeneradorBloquesBlockEntity.bloque(menu.getExtra(0)).resultado();
            g.renderItem(s, 46, 16);
            return;
        }
        if (menu.tipo == TipoGui.BANCO_XP) {
            long pts = (menu.getExtra(0) & 0xFFFFL) | ((menu.getExtra(1) & 0xFFFFL) << 16);
            int nivel = com.voltaje.xp.Experiencia.nivelCon(pts);
            g.drawString(font, Component.literal("Nivel " + nivel), 30, 18, 0xFF3F9F1F, false);
            g.drawString(font, Component.literal(pts + " puntos"), 30, 28, 0xFF606060, false);
            return;
        }
        if (menu.tipo == TipoGui.COMERCIANTE) {
            var of = tratoElegido();
            if (of == null) {
                g.drawString(font, Component.literal("Pon un aldeano"), 66, 21, 0xFF606060, false);
                return;
            }
            net.minecraft.world.item.ItemStack a = of.getCostA(), b = of.getCostB(), r = of.getResult();
            g.renderItem(a, 64, 17);
            g.renderItemDecorations(font, a, 64, 17);
            if (!b.isEmpty()) {
                g.renderItem(b, 82, 17);
                g.renderItemDecorations(font, b, 82, 17);
            }
            g.drawString(font, "→", 103, 21, 0xFF404040, false);
            g.renderItem(r, 116, 17);
            g.renderItemDecorations(font, r, 116, 17);
            String n = (menu.getExtra(0) + 1) + "/" + menu.getExtra(1);
            g.drawString(font, n, 102 - font.width(n) / 2, 35, 0xFF606060, false);
            return;
        }
        if (menu.tipo == TipoGui.EQUIPO_SONIDO) {
            musica(g);
            return;
        }
        if (menu.tipo == TipoGui.VENTILADOR_ELECTRICO) {
            String[] modos = { "Sin bloque", "Lavar", "Ahumar", "Fundir", "Embrujar", "Otro" };
            int i = Math.max(0, Math.min(5, menu.getExtra(0)));
            String m = modos[i];
            g.drawString(font, m, 100 - font.width(m) / 2, 22, i == 0 ? 0xFFB03030 : 0xFF2F6FB0, false);
            return;
        }
        if (menu.tipo == TipoGui.PAPELERA) {
            g.drawString(font, Component.literal("Filtro"), 100, 39, 0xFF404040, false);
            return;
        }
        if (menu.tipo == TipoGui.COMPACTADOR) {
            String m = menu.getExtra(0) == 1 ? "1→9" : "9→1";
            g.drawString(font, m, 100 - font.width(m) / 2, 22, 0xFF2F6FB0, false);
            return;
        }
        if (menu.tipo == TipoGui.EXPORTADOR_RED) {
            g.drawString(font, Component.literal("Mantener"), 100, 19, 0xFF404040, false);
            g.drawString(font, Component.literal(menu.getExtra(0) + " de cada"), 100, 30, 0xFF2F6FB0, false);
            return;
        }
        if (menu.tipo == TipoGui.ALQUIMISTA) {
            // Marca el ingrediente que se está echando
            int paso = menu.getExtra(0);
            if (paso >= 0 && paso < 4 && menu.getProgreso() > 0) {
                int x = 29 + paso * 18;
                g.fill(x, 35, x + 18, 37, 0xFFE07020);
            }
            return;
        }
        if (menu.tipo != TipoGui.ENCANTADORA || minecraft == null || minecraft.level == null)
            return;
        net.minecraft.world.item.ItemStack stack = menu.getSlot(0).getItem();
        var ops = com.voltaje.encantadora.EncantadoraBlockEntity.opciones(stack, minecraft.level.registryAccess());
        int centro = 58 + (170 - 58) / 2;
        if (ops.isEmpty()) {
            g.drawCenteredString(font, Component.literal(stack.isEmpty() ? "Pon un objeto" : "Nada que poner"), centro, 21, 0xFFAAAAAA);
            return;
        }
        var h = ops.get(Math.floorMod(menu.getExtra(0), ops.size()));
        int nivel = Math.max(1, Math.min(menu.getExtra(1), h.value().getMaxLevel()));
        Component nombre = h.value().description();
        if (font.width(nombre) > 84)
            nombre = Component.literal(font.plainSubstrByWidth(nombre.getString(), 80) + ".");
        g.drawCenteredString(font, nombre, centro, 21, 0xFFC890FF);
        g.drawCenteredString(font, Component.literal("Nivel ").append(Component.translatable("enchantment.level." + nivel)), centro, 37, 0xFFFFFFFF);
        int fe = com.voltaje.encantadora.EncantadoraBlockEntity.coste(nivel);
        g.drawCenteredString(font, Component.literal(String.format("%,d FE · %d lapis", fe, nivel).replace(',', '.')), centro + 6, 68,
                menu.getEnergia() >= fe ? 0xFF55FF55 : 0xFFFF5555);
    }

    /** La pantallita del equipo de sonido: la canción (si no cabe, va pasando), por dónde va, el volumen y cuántos altavoces tiene. */
    private void musica(GuiGraphics g) {
        int puesto = menu.getExtra(0), extra = menu.getExtra(1), vol = extra % 10, modo = extra / 10 % 10, altavoces = extra / 100;
        boolean suena = puesto >= 0 && puesto < 9;
        if (suena) {
            // el que suena, con el hueco marcado
            int x = 30 + puesto % 3 * 18, y = 17 + puesto / 3 * 18;
            g.renderOutline(x - 1, y - 1, 18, 18, 0xFF35D0E0);
        }
        Component nombre = Component.literal("Pon un disco");
        if (suena && minecraft != null && minecraft.level != null) {
            var c = net.minecraft.world.item.JukeboxSong.fromStack(minecraft.level.registryAccess(), menu.getSlot(puesto).getItem());
            nombre = c.isPresent() ? c.get().value().description() : Component.literal("...");
        } else
            for (int i = 0; i < 9; i++)
                if (menu.getSlot(i).hasItem())
                    nombre = Component.literal("Parado");
        int ancho = font.width(nombre), cabe = 73, corre = 0;
        if (ancho > cabe) {
            // espera un momento en cada punta
            int de = ancho - cabe, t = (int) (net.minecraft.Util.getMillis() / 40 % (de * 2 + 80));
            corre = t < 40 ? 0 : t < 40 + de ? t - 40 : t < 80 + de ? de : de * 2 + 80 - t;
        }
        g.enableScissor(leftPos + 92, topPos + 17, leftPos + 92 + cabe, topPos + 28);
        g.drawString(font, nombre, 92 - corre, 19, suena ? 0xFF7DF0F8 : 0xFF6A8890, false);
        g.disableScissor();
        if (suena && menu.getProgresoMax() > 0) {
            int t = Math.min(menu.getProgreso(), menu.getProgresoMax()), m = menu.getProgresoMax();
            g.fill(92, 29, 165, 31, 0xFF1A3A44);
            g.fill(92, 29, 92 + 73 * t / m, 31, 0xFF35D0E0);
            g.drawString(font, String.format("%d:%02d", t / 60, t % 60), 92, 33, 0xFF6FB4C0, false);
        } else
            g.drawString(font, altavoces + (altavoces == 1 ? " altavoz" : " altavoces"), 92, 32, 0xFF6A8890, false);
        for (int i = 0; i < com.voltaje.mueble.EquipoSonidoBlockEntity.MAX_VOLUMEN; i++)
            g.fill(147 + i * 3, 39 - i, 149 + i * 3, 40, i < vol ? 0xFF35D0E0 : 0xFF1F444E);
        String m = com.voltaje.mueble.EquipoSonidoBlockEntity.MODOS[Math.min(2, modo)];
        g.pose().pushPose();
        g.pose().translate(0, 0, 50);
        g.drawCenteredString(font, m, 120, 62, 0xFFFFFFFF);
        // sonando, el botón de poner es el de parar
        if (suena)
            g.fill(117, 47, 124, 54, 0xFFFFFFFF);
        else
            for (int i = 0; i < 4; i++)
                g.fill(117 + i * 2, 47 + i, 119 + i * 2, 54 - i, 0xFFFFFFFF);
        g.pose().popPose();
    }

    /** El trato que tiene elegido el comerciante (lo lee del bloque, que manda sus tratos al jugador). */
    @org.jetbrains.annotations.Nullable
    private net.minecraft.world.item.trading.MerchantOffer tratoElegido() {
        if (minecraft == null || minecraft.level == null
                || !(minecraft.level.getBlockEntity(menu.pos) instanceof com.voltaje.comerciante.ComercianteBlockEntity c))
            return null;
        var ofs = c.ofertas();
        if (ofs == null || ofs.isEmpty())
            return null;
        return ofs.get(Math.floorMod(menu.getExtra(0), ofs.size()));
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(texture, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        // Barra de energía (de abajo arriba)
        int cap = Math.max(1, menu.getCapacidad());
        if (!menu.tipo.tieneEnergia())
            cap = Integer.MAX_VALUE;
        int h = (int) ((long) menu.getEnergia() * BAR_H / cap);
        if (h > 0) {
            int x = leftPos + BAR_X + 1, y = topPos + BAR_Y + 1 + BAR_H - h;
            g.fill(x, y, x + BAR_W - 2, topPos + BAR_Y + 1 + BAR_H, 0xFFD43A1E);
            g.fill(x, y, x + 3, topPos + BAR_Y + 1 + BAR_H, 0xFFFF7B4A);
        }

        TipoGui t = menu.tipo;

        // Depósito de líquido (de abajo arriba)
        int[] tq = t.tanque();
        if (tq != null && menu.getTanque() > 0) {
            int th = menu.getTanque() * (tq[3] - 2) / 1000;
            int x = leftPos + tq[0] + 1, yb = topPos + tq[1] + tq[3] - 1;
            int[] col = t.colorTanque();
            g.fill(x, yb - th, x + tq[2] - 2, yb, col[0]);
            g.fill(x, yb - th, x + 3, yb, col[1]);
        }
        // Flecha de progreso: se va enseñando la flecha naranja (guardada en la propia imagen, en x=180)
        // de izquierda a derecha, con la misma forma que la flecha gris del fondo
        if (t.flechaX >= 0 && menu.getProgresoMax() > 0) {
            int largo = t.largoFlecha();
            int w = Math.min(largo, (int) ((long) menu.getProgreso() * largo / menu.getProgresoMax()));
            if (w > 0)
                g.blit(texture, leftPos + t.flechaX, topPos + t.flechaY, FLECHA_U, FLECHA_V, w, 17);
        }

        // Llama del combustible (se va haciendo pequeña al gastarse, de arriba abajo)
        if (t.llamaX >= 0 && menu.getProgresoMax() > 0 && menu.getProgreso() > 0) {
            int fh = Math.max(1, Math.min(14, (int) ((long) menu.getProgreso() * 14 / menu.getProgresoMax())));
            g.blit(texture, leftPos + t.llamaX, topPos + t.llamaY + 14 - fh, LLAMA_U, LLAMA_V + 14 - fh, 14, fh);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
        int x = mouseX - leftPos, y = mouseY - topPos;
        if (menu.tipo.tieneEnergia() && x >= BAR_X && x < BAR_X + BAR_W && y >= BAR_Y && y < BAR_Y + BAR_H + 2)
            g.renderTooltip(font, Component.literal(menu.getEnergia() + " / " + menu.getCapacidad() + " FE"), mouseX, mouseY);
        if (menu.tipo == TipoGui.IMPRESORA && x >= 45 && x < 63 && y >= 15 && y < 33) {
            net.minecraft.world.item.ItemStack s = com.voltaje.impresora.ImpresoraBlockEntity.pieza(menu.getExtra(0)).resultado();
            if (!s.isEmpty())
                g.renderTooltip(font, s, mouseX, mouseY);
        }
        int[] tq = menu.tipo.tanque();
        if (tq != null && x >= tq[0] && x < tq[0] + tq[2] && y >= tq[1] && y < tq[1] + tq[3])
            g.renderTooltip(font, Component.literal(menu.tipo.nombreTanque() + ": " + Math.max(0, menu.getTanque()) * menu.tipo.capacidadTanque() / 1000
                    + " / " + menu.tipo.capacidadTanque() + " mB"), mouseX, mouseY);
        if (menu.tipo == TipoGui.GENERADOR_BLOQUES && x >= 45 && x < 63 && y >= 15 && y < 33) {
            net.minecraft.world.item.ItemStack s = com.voltaje.genbloques.GeneradorBloquesBlockEntity.bloque(menu.getExtra(0)).resultado();
            if (!s.isEmpty())
                g.renderTooltip(font, s, mouseX, mouseY);
        }
        if (menu.tipo == TipoGui.COMERCIANTE && y >= 16 && y < 34) {
            var of = tratoElegido();
            net.minecraft.world.item.ItemStack s = of == null ? net.minecraft.world.item.ItemStack.EMPTY
                    : x >= 63 && x < 81 ? of.getCostA() : x >= 81 && x < 99 ? of.getCostB() : x >= 115 && x < 133 ? of.getResult()
                    : net.minecraft.world.item.ItemStack.EMPTY;
            if (!s.isEmpty())
                g.renderTooltip(font, s, mouseX, mouseY);
        }
        if ((menu.tipo == TipoGui.IMPORTADOR_RED && x >= 61 && x < 116 || menu.tipo == TipoGui.EXPORTADOR_RED && x >= 29 && x < 84)
                && y >= 16 && y < 71 && menu.getCarried().isEmpty() && (hoveredSlot == null || !hoveredSlot.hasItem()))
            g.renderTooltip(font, Component.literal(menu.tipo == TipoGui.IMPORTADOR_RED
                    ? "Muestras: mete en la red solo esto (vacío = todo)" : "Muestras: lo que mantiene en el cofre de delante"), mouseX, mouseY);
        if (menu.tipo == TipoGui.ALQUIMISTA && y >= 7 && y < 16 && x >= 29 && x < 101)
            g.renderTooltip(font, Component.literal("Ingredientes: se echan en orden, de izquierda a derecha"), mouseX, mouseY);
    }
}
