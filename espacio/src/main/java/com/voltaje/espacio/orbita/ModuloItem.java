package com.voltaje.espacio.orbita;

import java.util.List;

import com.voltaje.espacio.EspacioBlocks;
import com.voltaje.espacio.cohete.Logro;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Un módulo plegado: con clic derecho en un Puerto de acoplamiento se despliega solo, rebanada a rebanada, y se abre el paso. */
public class ModuloItem extends Item {

    private final String plantilla, para;

    public ModuloItem(Properties p, String plantilla, String para) {
        super(p.stacksTo(16));
        this.plantilla = plantilla;
        this.para = para;
        DispenserBlock.registerBehavior(this, new Dispensa());
    }

    /** Un dispensador pegado a la parte de dentro de un puerto también lo despliega. */
    private class Dispensa extends DefaultDispenseItemBehavior {
        @Override
        protected ItemStack execute(BlockSource de, ItemStack s) {
            Direction mira = de.state().getValue(DispenserBlock.FACING);
            BlockPos puerto = de.pos().relative(mira);
            BlockState st = de.level().getBlockState(puerto);
            if (!st.is(EspacioBlocks.PUERTO.get()))
                return super.execute(de, s);
            if (st.getValue(PuertoBlock.FACING) == mira && Estacion.acoplar(de.level(), puerto, mira, plantilla, guardado(s)) == null)
                s.shrink(1);
            return s;
        }
    }

    /** El número con el que está guardado lo que lleva dentro, o vacío si es nuevo. */
    static String guardado(ItemStack s) {
        CustomData d = s.get(DataComponents.CUSTOM_DATA);
        return d == null ? "" : d.copyTag().getString("Guardado");
    }

    /** Un módulo plegado con todo lo que tenía. */
    static ItemStack con(Item modulo, String guardado) {
        ItemStack s = new ItemStack(modulo);
        CompoundTag t = new CompoundTag();
        t.putString("Guardado", guardado);
        CustomData.set(DataComponents.CUSTOM_DATA, s, t);
        s.set(DataComponents.MAX_STACK_SIZE, 1);
        return s;
    }

    /** Con el puerto delante (lo llama el propio bloque). Devuelve si ha empezado. */
    boolean desplegar(ItemStack s, Level level, BlockPos puerto, Direction hacia, Player p) {
        if (!(level instanceof ServerLevel server))
            return true;
        String pega = Estacion.acoplar(server, puerto, hacia, plantilla, guardado(s));
        if (pega != null) {
            p.displayClientMessage(Component.literal(pega).withStyle(ChatFormatting.RED), true);
            return false;
        }
        // el que lleva cosas dentro es único: se gasta también en creativo
        if (!p.isCreative() || !guardado(s).isEmpty())
            s.shrink(1);
        if (p instanceof ServerPlayer sp)
            Logro.dar(sp, "modulo");
        return true;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        if (ctx.getLevel().getBlockState(ctx.getClickedPos()).is(EspacioBlocks.PUERTO.get()))
            return InteractionResult.PASS;
        if (!ctx.getLevel().isClientSide && ctx.getPlayer() != null)
            ctx.getPlayer().displayClientMessage(Component.literal("Tiene que ser en un Puerto de acoplamiento").withStyle(ChatFormatting.GOLD), true);
        return InteractionResult.sidedSuccess(ctx.getLevel().isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext context, List<Component> t, TooltipFlag flag) {
        t.add(Component.literal(para).withStyle(ChatFormatting.GRAY));
        if (!guardado(s).isEmpty())
            t.add(Component.literal("Con todo lo que tenía dentro").withStyle(ChatFormatting.AQUA));
        t.add(Component.literal("Clic derecho en un Puerto de acoplamiento para desplegarlo").withStyle(ChatFormatting.DARK_GRAY));
        t.add(Component.literal("Para recogerlo: agachado, clic derecho con la llave inglesa en su pared").withStyle(ChatFormatting.DARK_GRAY));
    }
}
