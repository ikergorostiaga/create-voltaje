package com.voltaje.cocina.client;

import java.util.List;

import com.voltaje.cocina.carta.Plato;
import com.voltaje.cocina.red.Red;
import com.voltaje.cocina.robot.ChefBlockEntity;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** La pantalla del robot cocinero: qué está haciendo, qué le falta y qué quieres que haga. */
public class ChefScreen extends PantallaCocina {

    private static final int ENERGIA = 0xFFE8503A;

    private final BlockPos pos;

    ChefScreen(BlockPos pos) {
        super(Component.literal("Robot cocinero"));
        this.pos = pos;
    }

    private ChefBlockEntity chef() {
        return minecraft.level != null && minecraft.level.getBlockEntity(pos) instanceof ChefBlockEntity c ? c : null;
    }

    @Override
    public void tick() {
        if (chef() == null || minecraft.player.distanceToSqr(pos.getCenter()) > 80)
            onClose();
    }

    @Override
    protected int alto() {
        return 172;
    }

    @Override
    protected String estado() {
        ChefBlockEntity c = chef();
        return c == null ? "" : c.enMarcha() ? "Cocinando" : c.modo == ChefBlockEntity.PARADO ? "Parado" : c.fe() < ChefBlockEntity.GASTO * 20 ? "Sin energía" : c.falta().isEmpty() ? "Esperando" : "Le falta algo";
    }

    @Override
    protected int colorEstado() {
        ChefBlockEntity c = chef();
        return c != null && c.enMarcha() ? VERDE : NARANJA;
    }

    private void mandar(int valor) {
        pulsar();
        PacketDistributor.sendToServer(new Red.Ajuste(pos, ChefBlockEntity.MODO, valor));
    }

    @Override
    protected void dibujar(GuiGraphics g, int x, int y) {
        ChefBlockEntity c = chef();
        if (c == null)
            return;
        barra(g, x + 8, y + 22, W - 16, "Energía", num(c.fe()) + " FE", c.fe() / (float) c.capacidad(), ENERGIA);
        Plato p = c.plato();
        float a = p == null ? 0 : Math.min(1, c.avance / (float) c.total);
        barra(g, x + 8, y + 42, W - 16, p == null ? "Nada entre manos" : p.nombre, p == null ? "" : Math.round(a * 100) + " %", a, VERDE);
        if (boton(g, x + 8, y + 64, 118, "Lo que vayan pidiendo", c.modo == ChefBlockEntity.PEDIDOS, VERDE))
            mandar(ChefBlockEntity.PEDIDOS);
        if (boton(g, x + 130, y + 64, 72, "Parar", c.modo == ChefBlockEntity.PARADO, NARANJA))
            mandar(ChefBlockEntity.PARADO);
        g.drawString(font, "O siempre el mismo plato:", x + 8, y + 86, GRIS, false);
        ItemStack encima = ItemStack.EMPTY;
        for (int i = 0; i < Plato.TODOS.length; i++) {
            int cx = x + 8 + i % 9 * 21 + (i >= 9 ? 10 : 0), cy = y + 97 + i / 9 * 21;
            boolean si = c.modo == i, sobre = mx >= cx && mx < cx + 20 && my >= cy && my < cy + 20;
            g.fill(cx, cy, cx + 20, cy + 20, si ? VERDE : sobre ? ACERO : SOMBRA);
            g.fill(cx + 1, cy + 1, cx + 19, cy + 19, si ? 0xFF1E3A2A : OSCURO);
            ItemStack is = Plato.num(i).hecho(2);
            g.renderItem(is, cx + 2, cy + 2);
            if (sobre) {
                encima = is;
                if (tocado())
                    mandar(i);
            }
        }
        boolean mal = !c.falta().isEmpty();
        List<FormattedCharSequence> l = font.split(Component.literal(mal ? c.falta() : "Coge los ingredientes y los platos de los cofres y neveras de al lado, y lo deja en el pase"), W - 16);
        for (int i = 0; i < Math.min(3, l.size()); i++)
            g.drawString(font, l.get(i), x + 8, y + 142 + i * 10, mal ? NARANJA : GRIS, false);
        if (!encima.isEmpty())
            g.renderTooltip(font, encima, mx, my);
    }
}
