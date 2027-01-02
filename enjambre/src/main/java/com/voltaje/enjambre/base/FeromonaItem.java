package com.voltaje.enjambre.base;

import java.util.List;

import com.voltaje.enjambre.EnjambreItems;
import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.nido.NidoBlockEntity;
import com.voltaje.enjambre.ser.Cuerpo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;

/** La feromona: se toca de dónde cogen y luego dónde lo dejan, y las hormigas hacen el resto. */
public class FeromonaItem extends Item {

    public FeromonaItem(Properties p) {
        super(p);
    }

    public static ItemStack para(BlockPos hormiguero) {
        ItemStack s = new ItemStack(EnjambreItems.FEROMONA.get());
        CompoundTag t = new CompoundTag();
        t.putLong("Hormiguero", hormiguero.asLong());
        s.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
        return s;
    }

    private static CompoundTag datos(ItemStack s) {
        return s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    private static void decir(Player p, String que) {
        Cuerpo.decir(p, Component.translatable("feromona.voltaje_enjambre." + que));
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack s, UseOnContext c) {
        Player p = c.getPlayer();
        Level l = c.getLevel();
        if (p == null)
            return InteractionResult.PASS;
        if (!(l instanceof ServerLevel sl))
            return InteractionResult.SUCCESS;
        BlockPos q = c.getClickedPos();
        Direction cara = c.getClickedFace();
        if (Cuerpo.alien(p) == null) {
            p.displayClientMessage(Component.translatable("feromona.voltaje_enjambre.humano").withStyle(ChatFormatting.DARK_AQUA), true);
            return InteractionResult.CONSUME;
        }
        if (l.getCapability(Capabilities.ItemHandler.BLOCK, q, cara) == null) {
            decir(p, "no_guarda");
            return InteractionResult.CONSUME;
        }
        CompoundTag t = datos(s);
        if (!t.contains("De") || !t.getString("Mundo").equals(l.dimension().location().toString())) {
            t.putLong("De", q.asLong());
            t.putByte("Cara", (byte) cara.ordinal());
            t.putString("Mundo", l.dimension().location().toString());
            s.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
            l.playSound(null, q, EnjambreRegistro.SON_ABSORBER.get(), SoundSource.PLAYERS, 0.6f, 1.5f);
            decir(p, "desde");
            return InteractionResult.CONSUME;
        }
        BlockPos de = BlockPos.of(t.getLong("De"));
        HormigueroBlockEntity h = t.contains("Hormiguero") && l.isLoaded(BlockPos.of(t.getLong("Hormiguero"))) && l.getBlockEntity(BlockPos.of(t.getLong("Hormiguero"))) instanceof HormigueroBlockEntity x && x.es(p) ? x
                : NidoBlockEntity.edificio(sl, p, HormigueroBlockEntity.class, de, x -> x.cabe(de) && x.cabe(q) && x.rutas.size() < x.maximo());
        String mal = h == null ? "sin_hormiguero" : h.nueva(sl, de, Direction.from3DDataValue(t.getByte("Cara")), q, cara);
        if (mal != null) {
            decir(p, mal);
            return InteractionResult.CONSUME;
        }
        l.playSound(null, q, EnjambreRegistro.SON_CRIA.get(), SoundSource.PLAYERS, 0.8f, 1.5f);
        decir(p, "hecho");
        s.shrink(1);
        return InteractionResult.CONSUME;
    }

    /** Agachado y al aire, se olvida del primer sitio. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        ItemStack s = p.getItemInHand(h);
        CompoundTag t = datos(s);
        if (!p.isShiftKeyDown() || !t.contains("De"))
            return InteractionResultHolder.pass(s);
        t.remove("De");
        s.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
        return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
    }

    @Override
    public boolean isFoil(ItemStack s) {
        return datos(s).contains("De");
    }

    @Override
    public void appendHoverText(ItemStack s, Item.TooltipContext c, List<Component> t, TooltipFlag f) {
        CompoundTag d = datos(s);
        if (d.contains("De")) {
            BlockPos q = BlockPos.of(d.getLong("De"));
            t.add(Component.translatable("feromona.voltaje_enjambre.marcado", q.getX(), q.getY(), q.getZ()).withStyle(ChatFormatting.AQUA));
        }
        t.add(Component.translatable("feromona.voltaje_enjambre.nota").withStyle(ChatFormatting.GRAY));
    }
}
