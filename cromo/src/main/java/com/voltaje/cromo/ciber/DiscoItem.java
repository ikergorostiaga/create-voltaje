package com.voltaje.cromo.ciber;

import java.util.List;

import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.VoltajeCromo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/** Datos robados, impresos en el sillón. Al descifrarlo sale algo que alguien no quería que tuvieras. */
public class DiscoItem extends Item {

    public DiscoItem(Properties p) {
        super(p.stacksTo(16));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (p instanceof ServerPlayer q) {
            var t = q.server.reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, VoltajeCromo.rl("ciber/disco")));
            var c = new LootParams.Builder(q.serverLevel()).withParameter(LootContextParams.ORIGIN, q.position()).withParameter(LootContextParams.THIS_ENTITY, q).create(LootContextParamSets.CHEST);
            for (ItemStack x : t.getRandomItems(c))
                q.getInventory().placeItemBackInInventory(x);
            level.playSound(null, p.blockPosition(), CromoRegistro.SON_CODIGO_BIEN.get(), SoundSource.PLAYERS, 0.8f, 1.1f);
            if (!q.hasInfiniteMaterials())
                s.shrink(1);
            p.getCooldowns().addCooldown(this, 10);
        }
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> t, TooltipFlag flag) {
        t.add(Component.literal("Clic derecho: descifrarlo y ver qué hay").withStyle(ChatFormatting.DARK_GRAY));
    }
}
