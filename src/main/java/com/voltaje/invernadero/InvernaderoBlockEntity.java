package com.voltaje.invernadero;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;
import com.voltaje.item.MejoraItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Invernadero eléctrico: pon semillas, brotes o plantas en sus 3 huecos y, sin gastarlas,
 * cada cierto tiempo da la cosecha de cada una (trigo, zanahorias, calabazas, madera...).
 */
public class InvernaderoBlockEntity extends MaquinaGranja {

    private int progreso = 0;

    public InvernaderoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 40_000, 3, 9);
    }

    @Override
    protected String nombre() {
        return "Invernadero eléctrico";
    }

    @Override
    public boolean aceptaMejora(MejoraItem.Tipo tipo) {
        return tipo != MejoraItem.Tipo.AREA;
    }

    @Override
    protected int limiteHueco(int slot) {
        return slot < entradas ? 1 : 64;
    }

    @Override
    protected boolean valeParaEntrada(ItemStack stack) {
        return esPlanta(stack);
    }

    /** Si el invernadero sabe cultivar este objeto. */
    public static boolean esPlanta(ItemStack stack) {
        if (stack.isEmpty())
            return false;
        Item it = stack.getItem();
        if (stack.is(ItemTags.SAPLINGS) || stack.is(ItemTags.FLOWERS))
            return true;
        if (it == Items.PUMPKIN_SEEDS || it == Items.MELON_SEEDS || it == Items.SWEET_BERRIES || it == Items.COCOA_BEANS
                || it == Items.SUGAR_CANE || it == Items.CACTUS || it == Items.BAMBOO || it == Items.KELP
                || it == Items.BROWN_MUSHROOM || it == Items.RED_MUSHROOM || it == Items.GLOW_BERRIES
                || it == Items.NETHER_WART || it == Items.VINE || it == Items.LILY_PAD)
            return true;
        return it instanceof BlockItem bi && bi.getBlock() instanceof CropBlock;
    }

    /** La cosecha de una planta. */
    public static List<ItemStack> cosecha(ServerLevel level, BlockPos pos, ItemStack planta) {
        RandomSource r = level.random;
        Item it = planta.getItem();
        List<ItemStack> l = new ArrayList<>();
        if (it == Items.PUMPKIN_SEEDS)
            l.add(new ItemStack(Items.PUMPKIN));
        else if (it == Items.MELON_SEEDS)
            l.add(new ItemStack(Items.MELON_SLICE, 3 + r.nextInt(5)));
        else if (it == Items.SWEET_BERRIES || it == Items.GLOW_BERRIES || it == Items.COCOA_BEANS)
            l.add(new ItemStack(it, 2 + r.nextInt(2)));
        else if (it == Items.SUGAR_CANE || it == Items.CACTUS || it == Items.BAMBOO || it == Items.KELP
                || it == Items.BROWN_MUSHROOM || it == Items.RED_MUSHROOM || it == Items.VINE || it == Items.LILY_PAD)
            l.add(new ItemStack(it, 1 + r.nextInt(2)));
        else if (it == Items.NETHER_WART) {
            l.addAll(Block.getDrops(Blocks.NETHER_WART.defaultBlockState().setValue(NetherWartBlock.AGE, 3),
                    level, pos, null));
            quitarUno(l, Items.NETHER_WART);
        } else if (planta.is(ItemTags.SAPLINGS)) {
            l.add(new ItemStack(tronco(it), 3 + r.nextInt(3)));
            l.add(new ItemStack(Items.STICK, r.nextInt(3)));
            if (r.nextInt(3) == 0)
                l.add(new ItemStack(it));
            if ((it == Items.OAK_SAPLING || it == Items.DARK_OAK_SAPLING) && r.nextInt(4) == 0)
                l.add(new ItemStack(Items.APPLE));
        } else if (planta.is(ItemTags.FLOWERS))
            l.add(new ItemStack(it));
        else if (it instanceof BlockItem bi && bi.getBlock() instanceof CropBlock crop) {
            BlockState madura = crop.getStateForAge(crop.getMaxAge());
            l.addAll(Block.getDrops(madura, level, pos, null));
            quitarUno(l, it);
        }
        l.removeIf(ItemStack::isEmpty);
        return l;
    }

    /** El tronco que da cada brote: "roble" -> oak_log, "manglar" -> mangrove_log... */
    private static Item tronco(Item brote) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(brote);
        String path = id.getPath();
        String log = path.endsWith("_sapling") ? path.replace("_sapling", "_log")
                : path.endsWith("_propagule") ? path.replace("_propagule", "_log") : "oak_log";
        Item t = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(id.getNamespace(), log));
        if (t == Items.AIR)
            t = BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(log));
        return t == Items.AIR ? Items.OAK_LOG : t;
    }

    private int plantas() {
        int n = 0;
        for (int i = 0; i < entradas; i++)
            if (esPlanta(items.getStackInSlot(i)))
                n++;
        return n;
    }

    @Override
    protected void trabajar(ServerLevel level) {
        int fe = VoltajeConfig.get(VoltajeConfig.INVERNADERO_FE_PER_TICK);
        if (plantas() == 0 || !hayHueco() || !gastar(fe)) {
            trabajando = false;
            return;
        }
        trabajando = true;
        if (++progreso < VoltajeConfig.get(VoltajeConfig.INVERNADERO_TICKS))
            return;
        progreso = 0;
        for (int i = 0; i < entradas; i++) {
            ItemStack s = items.getStackInSlot(i);
            if (esPlanta(s))
                guardar(cosecha(level, worldPosition, s));
        }
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, worldPosition.getX() + 0.5, worldPosition.getY() + 1.1,
                worldPosition.getZ() + 0.5, 8, 0.3, 0.1, 0.3, 0);
    }

    @Override
    public int getProgresoGui() {
        return progreso;
    }

    @Override
    public int getProgresoMaxGui() {
        return VoltajeConfig.get(VoltajeConfig.INVERNADERO_TICKS);
    }

    @Override
    protected void info(List<Component> tooltip) {
        tooltip.add(Component.literal("    Plantas: " + plantas() + " / 3").withStyle(ChatFormatting.GRAY));
        int max = Math.max(1, getProgresoMaxGui());
        tooltip.add(Component.literal("    Próxima cosecha: " + (progreso * 100 / max) + "%").withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Progreso", progreso);
        if (clientPacket) {
            // las gafas necesitan saber qué plantas hay
            CompoundTag p = new CompoundTag();
            for (int i = 0; i < entradas; i++)
                if (!items.getStackInSlot(i).isEmpty())
                    p.put("P" + i, items.getStackInSlot(i).save(registries));
            tag.put("Plantas", p);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        progreso = tag.getInt("Progreso");
        if (clientPacket && tag.contains("Plantas")) {
            CompoundTag p = tag.getCompound("Plantas");
            for (int i = 0; i < entradas; i++)
                items.setStackInSlot(i, p.contains("P" + i)
                        ? ItemStack.parseOptional(registries, p.getCompound("P" + i)) : ItemStack.EMPTY);
        }
    }
}
