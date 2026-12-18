package com.voltaje.impresora;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.VoltajeItems;
import com.voltaje.granja.MaquinaGranja;
import com.voltaje.sonido.VoltajeSonidos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Impresora 3D: con el plástico de la torre de destilación imprime piezas de Create. En su pantalla se elige qué
 * pieza con las flechas.
 */
public class ImpresoraBlockEntity extends MaquinaGranja {

    /** Lo que sabe imprimir: el objeto, cuántos salen y cuánto plástico gasta. */
    public record Pieza(String id, int cantidad, int plastico) {
        public ItemStack resultado() {
            Item it = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
            return it == Items.AIR ? ItemStack.EMPTY : new ItemStack(it, cantidad);
        }
    }

    public static final List<Pieza> PIEZAS = List.of(
            new Pieza("create:cogwheel", 4, 1),
            new Pieza("create:large_cogwheel", 2, 1),
            new Pieza("create:shaft", 8, 1),
            new Pieza("create:fluid_pipe", 8, 1),
            new Pieza("create:belt_connector", 2, 2),
            new Pieza("create:propeller", 1, 2),
            new Pieza("create:whisk", 1, 2),
            new Pieza("create:electron_tube", 2, 2),
            new Pieza("voltaje:circuito", 1, 2),
            new Pieza("create:precision_mechanism", 1, 4),
            new Pieza("create:brass_hand", 1, 3),
            new Pieza("minecraft:bucket", 1, 1));

    private int elegida = 0, progreso = 0;

    public ImpresoraBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 100_000, 1, 1);
    }

    public static Pieza pieza(int i) {
        return PIEZAS.get(Math.floorMod(i, PIEZAS.size()));
    }

    @Override
    protected boolean valeParaEntrada(ItemStack stack) {
        return stack.is(VoltajeItems.PLASTICO.get());
    }

    private int ticks() {
        return Math.max(1, VoltajeConfig.get(VoltajeConfig.IMPRESORA_TICKS));
    }

    @Override
    protected void trabajar(ServerLevel level) {
        Pieza p = pieza(elegida);
        ItemStack sale = p.resultado();
        trabajando = false;
        if (sale.isEmpty() || items.getStackInSlot(0).getCount() < p.plastico()) {
            progreso = 0;
            return;
        }
        ItemStack hay = items.getStackInSlot(1);
        if (!hay.isEmpty() && (!ItemStack.isSameItemSameComponents(hay, sale) || hay.getCount() + sale.getCount() > hay.getMaxStackSize()))
            return;
        if (!gastar(VoltajeConfig.get(VoltajeConfig.IMPRESORA_FE)))
            return;
        trabajando = true;
        VoltajeSonidos.cada(level, worldPosition, VoltajeSonidos.IMPRESORA, 44, 0.45f, 1f);
        if (++progreso < ticks())
            return;
        progreso = 0;
        items.extractItem(0, p.plastico(), false);
        items.insertItem(1, sale, false);
    }

    @Override
    public void botonGui(Player player, int id) {
        if (id == 0)
            elegida = Math.floorMod(elegida - 1, PIEZAS.size());
        else if (id == 1)
            elegida = Math.floorMod(elegida + 1, PIEZAS.size());
        progreso = 0;
        setChanged();
        sendData();
    }

    @Override
    public int getExtraGui(int i) {
        return i == 0 ? elegida : 0;
    }

    @Override
    public int getProgresoGui() {
        return (int) ((long) progreso * 1000 / ticks());
    }

    @Override
    public int getProgresoMaxGui() {
        return 1000;
    }

    @Override
    protected String nombre() {
        return "Impresora 3D";
    }

    @Override
    protected void info(List<Component> tooltip) {
        Pieza p = pieza(elegida);
        ItemStack s = p.resultado();
        if (!s.isEmpty())
            tooltip.add(Component.literal("    Imprime: ").append(s.getHoverName()).append(" x" + p.cantidad() + " (" + p.plastico() + " plástico)")
                    .withStyle(ChatFormatting.AQUA));
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo != com.voltaje.item.MejoraItem.Tipo.AREA;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Elegida", elegida);
        tag.putInt("Progreso", progreso);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        elegida = tag.getInt("Elegida");
        progreso = tag.getInt("Progreso");
    }
}
