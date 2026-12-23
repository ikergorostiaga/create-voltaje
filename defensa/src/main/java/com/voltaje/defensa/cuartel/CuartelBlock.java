package com.voltaje.defensa.cuartel;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.gui.DefensaMenu;
import com.voltaje.defensa.gui.TipoDefensa;
import com.voltaje.granja.MaquinaGranjaBlock;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** El bloque del cuartel: clic derecho abre su pantalla; con un plano de patrulla, se lo da a los soldados. */
public class CuartelBlock extends MaquinaGranjaBlock<CuartelBlockEntity> {

    public CuartelBlock(Properties properties, Supplier<BlockEntityType<? extends CuartelBlockEntity>> tipo) {
        super(properties, CuartelBlockEntity.class, tipo, null);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity quien, ItemStack stack) {
        super.setPlacedBy(level, pos, state, quien, stack);
        if (!level.isClientSide && quien instanceof Player p && level.getBlockEntity(pos) instanceof CuartelBlockEntity c)
            c.setDueno(p);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof PlanoPatrullaItem && level.getBlockEntity(pos) instanceof CuartelBlockEntity c) {
            if (!level.isClientSide) {
                var puntos = PlanoPatrullaItem.puntos(stack);
                boolean lejos = puntos.stream().anyMatch(p -> p.distSqr(pos) > PlanoPatrullaItem.LEJOS * PlanoPatrullaItem.LEJOS);
                if (puntos.isEmpty())
                    decir(player, "El plano está vacío: marca antes los puntos con clic derecho en el suelo", ChatFormatting.GOLD);
                else if (lejos)
                    decir(player, "Algún punto está a más de " + PlanoPatrullaItem.LEJOS + " bloques del cuartel", ChatFormatting.RED);
                else {
                    c.setPlan(puntos);
                    decir(player, "Los soldados patrullarán esos " + puntos.size() + " puntos", ChatFormatting.GREEN);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    private static void decir(Player p, String texto, ChatFormatting color) {
        p.displayClientMessage(Component.literal(texto).withStyle(color), true);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide)
            DefensaMenu.abrir(player, level.getBlockEntity(pos), TipoDefensa.CUARTEL);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
