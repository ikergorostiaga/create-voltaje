package com.voltaje.bombamano;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.voltaje.VoltajeComponents;
import com.voltaje.VoltajeConfig;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Bomba de mano: clic derecho en agua o lava se traga de golpe todo el lago o charco que toque (hasta su alcance y lo
 * que le quepa). Agachado + clic derecho pone un bloque del líquido donde apuntes, o vacía lo que lleva en un depósito
 * (tanques de Create, por ejemplo).
 */
public class BombaManoItem extends Item implements ObjetoConEnergia {

    public static final int MAX_BLOQUES = 4096;

    public BombaManoItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return 200_000;
    }

    @Override
    public int getMaxTransferencia() {
        return 10_000;
    }

    public static FluidStack liquido(ItemStack stack) {
        return stack.getOrDefault(VoltajeComponents.LIQUIDO.get(), SimpleFluidContent.EMPTY).copy();
    }

    private static void ponerLiquido(ItemStack stack, FluidStack f) {
        stack.set(VoltajeComponents.LIQUIDO.get(), f.isEmpty() ? SimpleFluidContent.EMPTY : SimpleFluidContent.copyOf(f));
    }

    private static int maxMb() {
        return VoltajeConfig.get(VoltajeConfig.BOMBA_MANO_CUBOS) * 1000;
    }

    private static Fluid fuente(Fluid f) {
        return f instanceof FlowingFluid ff ? ff.getSource() : f;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Player player = ctx.getPlayer();
        if (player == null || !player.isShiftKeyDown())
            return InteractionResult.PASS;
        Level level = ctx.getLevel();
        ItemStack stack = ctx.getItemInHand();
        FluidStack dentro = liquido(stack);
        if (dentro.isEmpty())
            return InteractionResult.PASS;
        // Vaciar en un depósito
        IFluidHandler dep = level.getCapability(Capabilities.FluidHandler.BLOCK, ctx.getClickedPos(), ctx.getClickedFace());
        if (dep != null) {
            if (!level.isClientSide) {
                int metido = dep.fill(dentro.copy(), IFluidHandler.FluidAction.EXECUTE);
                if (metido > 0) {
                    dentro.shrink(metido);
                    ponerLiquido(stack, dentro);
                    level.playSound(null, ctx.getClickedPos(), SoundEvents.BUCKET_EMPTY, SoundSource.PLAYERS, 0.8f, 1f);
                    player.displayClientMessage(Component.literal("Vaciados " + metido + " mB en el depósito").withStyle(ChatFormatting.AQUA), true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown())
            return poner(level, player, stack);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK)
            return InteractionResultHolder.pass(stack);
        BlockPos inicio = hit.getBlockPos();
        FluidState fs = level.getFluidState(inicio);
        if (fs.isEmpty())
            return InteractionResultHolder.pass(stack);
        if (level.isClientSide)
            return InteractionResultHolder.success(stack);
        Fluid tipo = fuente(fs.getType());
        FluidStack dentro = liquido(stack);
        if (!dentro.isEmpty() && !dentro.getFluid().isSame(tipo)) {
            player.displayClientMessage(Component.literal("Ya lleva otro líquido: vacíala primero").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        int fe = VoltajeConfig.get(VoltajeConfig.BOMBA_MANO_FE);
        int radio = VoltajeConfig.get(VoltajeConfig.BOMBA_MANO_RADIO);
        int sitio = (maxMb() - dentro.getAmount()) / 1000;
        int energia = player.isCreative() ? Integer.MAX_VALUE : ObjetoConEnergia.energia(stack);
        if (sitio <= 0) {
            player.displayClientMessage(Component.literal("La bomba está llena").withStyle(ChatFormatting.YELLOW), true);
            return InteractionResultHolder.fail(stack);
        }
        if (energia < fe) {
            player.displayClientMessage(Component.literal("La bomba no tiene energía").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        // Recorre todo el líquido unido del mismo tipo y se lo traga
        ArrayDeque<BlockPos> cola = new ArrayDeque<>();
        Set<BlockPos> visto = new HashSet<>();
        cola.add(inicio);
        visto.add(inicio);
        int fuentes = 0, gastado = 0, quitados = 0;
        while (!cola.isEmpty() && quitados < MAX_BLOQUES && fuentes < sitio && gastado + fe <= energia) {
            BlockPos p = cola.poll();
            BlockState st = level.getBlockState(p);
            FluidState f = st.getFluidState();
            if (f.isEmpty() || !fuente(f.getType()).isSame(tipo))
                continue;
            boolean esFuente = f.isSource();
            if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
                if (!esFuente)
                    continue;
                level.setBlock(p, st.setValue(BlockStateProperties.WATERLOGGED, false), Block.UPDATE_ALL);
            } else if (st.getBlock() instanceof LiquidBlock || st.canBeReplaced()) {
                level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            } else {
                // Algas, burbujas...: también se quitan
                level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            quitados++;
            if (esFuente) {
                fuentes++;
                gastado += fe;
            }
            for (Direction d : Direction.values()) {
                BlockPos q = p.relative(d);
                if (visto.contains(q) || q.distManhattan(inicio) > radio * 2 || Math.abs(q.getX() - inicio.getX()) > radio
                        || Math.abs(q.getZ() - inicio.getZ()) > radio || Math.abs(q.getY() - inicio.getY()) > radio)
                    continue;
                visto.add(q);
                cola.add(q);
            }
        }
        // Avisa a los vecinos de una vez (para que el agua de alrededor se recoloque)
        for (BlockPos p : visto)
            level.blockUpdated(p, level.getBlockState(p).getBlock());
        if (fuentes == 0)
            return InteractionResultHolder.pass(stack);
        if (dentro.isEmpty())
            dentro = new FluidStack(tipo, 0);
        dentro.grow(fuentes * 1000);
        ponerLiquido(stack, dentro);
        if (!player.isCreative())
            ObjetoConEnergia.setEnergia(stack, ObjetoConEnergia.energia(stack) - gastado);
        level.playSound(null, inicio, tipo.isSame(Fluids.LAVA) ? SoundEvents.BUCKET_FILL_LAVA : SoundEvents.BUCKET_FILL,
                SoundSource.PLAYERS, 1f, 0.8f);
        if (level instanceof ServerLevel server)
            server.sendParticles(ParticleTypes.CLOUD, inicio.getX() + 0.5, inicio.getY() + 1, inicio.getZ() + 0.5, 12, 0.6, 0.3, 0.6, 0.02);
        player.displayClientMessage(Component.literal("Recogidos " + fuentes + " cubos (lleva " + dentro.getAmount() / 1000 + ")")
                .withStyle(ChatFormatting.AQUA), true);
        return InteractionResultHolder.success(stack);
    }

    private InteractionResultHolder<ItemStack> poner(Level level, Player player, ItemStack stack) {
        FluidStack dentro = liquido(stack);
        if (dentro.getAmount() < 1000)
            return InteractionResultHolder.pass(stack);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (hit.getType() != HitResult.Type.BLOCK)
            return InteractionResultHolder.pass(stack);
        BlockPos p = hit.getBlockPos();
        if (!level.getBlockState(p).canBeReplaced())
            p = p.relative(hit.getDirection());
        if (level.isClientSide)
            return InteractionResultHolder.success(stack);
        BlockState st = level.getBlockState(p);
        if (!st.canBeReplaced() || !level.mayInteract(player, p))
            return InteractionResultHolder.fail(stack);
        int fe = VoltajeConfig.get(VoltajeConfig.BOMBA_MANO_FE);
        if (!player.isCreative() && ObjetoConEnergia.energia(stack) < fe)
            return InteractionResultHolder.fail(stack);
        Fluid f = dentro.getFluid();
        if (level.dimensionType().ultraWarm() && f.isSame(Fluids.WATER)) {
            level.playSound(null, p, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5f, 2.6f);
            if (level instanceof ServerLevel server)
                server.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 8, 0.3, 0.3, 0.3, 0);
        } else {
            level.setBlock(p, f.defaultFluidState().createLegacyBlock(), Block.UPDATE_ALL_IMMEDIATE);
            level.playSound(null, p, f.isSame(Fluids.LAVA) ? SoundEvents.BUCKET_EMPTY_LAVA : SoundEvents.BUCKET_EMPTY,
                    SoundSource.PLAYERS, 1f, 1f);
        }
        dentro.shrink(1000);
        ponerLiquido(stack, dentro);
        if (!player.isCreative())
            ObjetoConEnergia.setEnergia(stack, ObjetoConEnergia.energia(stack) - fe);
        return InteractionResultHolder.success(stack);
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
        FluidStack f = liquido(stack);
        if (f.isEmpty())
            tooltip.add(Component.literal("Vacía").withStyle(ChatFormatting.GRAY));
        else
            tooltip.add(Component.empty().append(f.getHoverName()).append(": " + f.getAmount() / 1000 + " / "
                    + VoltajeConfig.get(VoltajeConfig.BOMBA_MANO_CUBOS) + " cubos").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("Clic derecho en agua o lava: tragarse todo el lago").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Agachado + clic derecho: poner un bloque, o vaciarla en un depósito").withStyle(ChatFormatting.DARK_GRAY));
    }
}
