package com.voltaje.item;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.voltaje.VoltajeComponents;
import com.voltaje.VoltajeConfig;
import com.voltaje.sonido.VoltajeSonidos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * Varita de construcción: pone de golpe una fila, una pared o un suelo del mismo bloque que tocas,
 * sacando los bloques de tu inventario y gastando energía. Agachado + clic derecho cambia el modo.
 */
public class VaritaItem extends Item implements ObjetoConEnergia {

    public static final String[] MODOS = { "Superficie", "Cuadrado 3x3", "Cuadrado 5x5", "Línea de 8" };

    public VaritaItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static int modo(ItemStack stack) {
        return Math.floorMod(stack.getOrDefault(VoltajeComponents.MODO.get(), 0), MODOS.length);
    }

    @Override
    public int getCapacidad() {
        return 500_000;
    }

    @Override
    public int getMaxTransferencia() {
        return 10_000;
    }

    /** ¿Se puede copiar este bloque con la varita? Nada con inventario ni bloques de dos piezas. */
    public static boolean copiable(BlockState st) {
        Block b = st.getBlock();
        return !st.isAir() && !st.hasBlockEntity() && b.asItem() != net.minecraft.world.item.Items.AIR
                && !(b instanceof DoorBlock) && !(b instanceof BedBlock) && !(b instanceof DoublePlantBlock);
    }

    /** El bloque que se pone: igual que el tocado, pero nunca con agua dentro (si no, se podría copiar agua). */
    public static BlockState copia(BlockState st) {
        return st.hasProperty(BlockStateProperties.WATERLOGGED) ? st.setValue(BlockStateProperties.WATERLOGGED, false) : st;
    }

    private static boolean libre(Level level, BlockPos p) {
        BlockState st = level.getBlockState(p);
        return st.isAir() || st.canBeReplaced() && level.getFluidState(p).isEmpty();
    }

    /**
     * Dónde pondría bloques la varita. Se usa en el servidor para ponerlos y en el cliente para dibujar la vista
     * previa, así que no puede tocar nada del cliente.
     */
    public static List<BlockPos> posiciones(Level level, BlockPos tocado, Direction cara, int modo, int max) {
        List<BlockPos> lista = new ArrayList<>();
        BlockState origen = level.getBlockState(tocado);
        if (!copiable(origen))
            return lista;
        switch (modo) {
            case 0 -> {
                // Superficie: todos los bloques iguales y unidos en el plano de la cara que tienen aire delante
                Direction[] lados = ladosDelPlano(cara);
                ArrayDeque<BlockPos> cola = new ArrayDeque<>();
                Set<BlockPos> vistos = new HashSet<>();
                cola.add(tocado);
                vistos.add(tocado);
                while (!cola.isEmpty() && lista.size() < max) {
                    BlockPos p = cola.poll();
                    BlockPos delante = p.relative(cara);
                    if (!libre(level, delante))
                        continue;
                    lista.add(delante);
                    for (Direction d : lados) {
                        BlockPos q = p.relative(d);
                        if (vistos.add(q) && q.distManhattan(tocado) <= 32 && level.getBlockState(q).getBlock() == origen.getBlock())
                            cola.add(q);
                    }
                }
            }
            case 1, 2 -> {
                int r = modo == 1 ? 1 : 2;
                Direction[] lados = ladosDelPlano(cara);
                BlockPos centro = tocado.relative(cara);
                for (int a = -r; a <= r; a++)
                    for (int b = -r; b <= r; b++) {
                        BlockPos p = centro.relative(lados[0], a).relative(lados[2], b);
                        if (libre(level, p) && lista.size() < max)
                            lista.add(p);
                    }
            }
            default -> {
                // Línea: 8 bloques seguidos saliendo de la cara (puentes y columnas)
                BlockPos p = tocado;
                for (int i = 0; i < 8 && lista.size() < max; i++) {
                    p = p.relative(cara);
                    if (!libre(level, p))
                        break;
                    lista.add(p);
                }
            }
        }
        return lista;
    }

    /** Las cuatro direcciones que se mueven dentro del plano de la cara (las dos primeras y las dos últimas son ejes). */
    private static Direction[] ladosDelPlano(Direction cara) {
        return switch (cara.getAxis()) {
            case Y -> new Direction[] { Direction.EAST, Direction.WEST, Direction.SOUTH, Direction.NORTH };
            case X -> new Direction[] { Direction.UP, Direction.DOWN, Direction.SOUTH, Direction.NORTH };
            case Z -> new Direction[] { Direction.UP, Direction.DOWN, Direction.EAST, Direction.WEST };
        };
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            cambiarModo(level, player, stack);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return InteractionResultHolder.pass(stack);
    }

    private void cambiarModo(Level level, Player player, ItemStack stack) {
        int nuevo = (modo(stack) + 1) % MODOS.length;
        stack.set(VoltajeComponents.MODO.get(), nuevo);
        if (!level.isClientSide)
            player.displayClientMessage(Component.literal("Modo: " + MODOS[nuevo]).withStyle(ChatFormatting.AQUA), true);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Player player = ctx.getPlayer();
        Level level = ctx.getLevel();
        ItemStack varita = ctx.getItemInHand();
        if (player == null)
            return InteractionResult.PASS;
        if (player.isShiftKeyDown()) {
            cambiarModo(level, player, varita);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        BlockState tocado = level.getBlockState(ctx.getClickedPos());
        BlockState origen = copia(tocado);
        if (!copiable(tocado)) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.literal("La varita no puede copiar ese bloque").withStyle(ChatFormatting.RED), true);
            return InteractionResult.FAIL;
        }
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        int fe = VoltajeConfig.get(VoltajeConfig.VARITA_FE);
        boolean creativo = player.isCreative();
        int max = VoltajeConfig.get(VoltajeConfig.VARITA_MAX);
        if (!creativo && fe > 0)
            max = Math.min(max, ObjetoConEnergia.energia(varita) / fe);
        Item bloque = origen.getBlock().asItem();
        if (!creativo)
            max = Math.min(max, contar(player, bloque));
        if (max <= 0) {
            player.displayClientMessage(Component.literal(ObjetoConEnergia.energia(varita) < fe && !creativo
                    ? "La varita no tiene energía" : "No te quedan bloques de ese tipo").withStyle(ChatFormatting.RED), true);
            return InteractionResult.FAIL;
        }
        List<BlockPos> sitios = posiciones(level, ctx.getClickedPos(), ctx.getClickedFace(), modo(varita), max);
        int puestos = 0;
        for (BlockPos p : sitios) {
            if (!level.mayInteract(player, p) || !player.mayUseItemAt(p, ctx.getClickedFace(), varita))
                continue;
            if (!level.isUnobstructed(origen, p, CollisionContext.empty()))
                continue;
            if (!level.setBlock(p, origen, Block.UPDATE_ALL))
                continue;
            puestos++;
            if (level instanceof ServerLevel server && puestos % 2 == 0)
                server.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 2, 0.3, 0.3, 0.3, 0.02);
        }
        if (puestos == 0)
            return InteractionResult.FAIL;
        if (!creativo) {
            quitar(player, bloque, puestos);
            ObjetoConEnergia.setEnergia(varita, ObjetoConEnergia.energia(varita) - puestos * fe);
        }
        VoltajeSonidos.una(level, ctx.getClickedPos(), VoltajeSonidos.VARITA, 0.8f, 0.9f + level.random.nextFloat() * 0.2f);
        level.playSound(null, ctx.getClickedPos(), origen.getSoundType().getPlaceSound(), net.minecraft.sounds.SoundSource.BLOCKS, 1f, 0.9f);
        return InteractionResult.SUCCESS;
    }

    private static int contar(Player player, Item item) {
        int n = 0;
        for (ItemStack s : player.getInventory().items)
            if (s.is(item))
                n += s.getCount();
        for (ItemStack s : player.getInventory().offhand)
            if (s.is(item))
                n += s.getCount();
        return n;
    }

    private static void quitar(Player player, Item item, int cuantos) {
        for (ItemStack s : player.getInventory().items) {
            if (cuantos <= 0)
                return;
            if (s.is(item)) {
                int q = Math.min(cuantos, s.getCount());
                s.shrink(q);
                cuantos -= q;
            }
        }
        for (ItemStack s : player.getInventory().offhand) {
            if (cuantos <= 0)
                return;
            if (s.is(item)) {
                int q = Math.min(cuantos, s.getCount());
                s.shrink(q);
                cuantos -= q;
            }
        }
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return barWidth(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return barColor(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        energyTooltip(stack, tooltip);
        tooltip.add(Component.literal("Modo: " + MODOS[modo(stack)]).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("Clic derecho en un bloque: pone copias de ese bloque").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Agachado + clic derecho: cambia el modo").withStyle(ChatFormatting.DARK_GRAY));
    }
}
