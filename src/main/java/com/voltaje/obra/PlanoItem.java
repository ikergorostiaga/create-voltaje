package com.voltaje.obra;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.voltaje.VoltajeComponents;
import com.voltaje.VoltajeConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.level.Level;

/**
 * El plano de construcción. En blanco: clic derecho en una esquina, clic derecho en la otra, y agachado + clic derecho lo copia.
 * Escrito: se mete en la Base constructora. Agachado + clic derecho al aire lo borra.
 */
public class PlanoItem extends Item {

    /** Lo que se sabe del plano sin abrir su archivo. */
    public record Ficha(String id, int x, int y, int z, int bloques) {
        public static final Codec<Ficha> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.STRING.fieldOf("id").forGetter(Ficha::id), Codec.INT.fieldOf("x").forGetter(Ficha::x),
                Codec.INT.fieldOf("y").forGetter(Ficha::y), Codec.INT.fieldOf("z").forGetter(Ficha::z), Codec.INT.fieldOf("bloques").forGetter(Ficha::bloques)).apply(i, Ficha::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Ficha> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Ficha::id, ByteBufCodecs.VAR_INT, Ficha::x,
                ByteBufCodecs.VAR_INT, Ficha::y, ByteBufCodecs.VAR_INT, Ficha::z, ByteBufCodecs.VAR_INT, Ficha::bloques, Ficha::new);
    }

    public PlanoItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static Ficha ficha(ItemStack s) {
        return s.get(VoltajeComponents.PLANO.get());
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Player p = ctx.getPlayer();
        ItemStack s = ctx.getItemInHand();
        if (p == null || ficha(s) != null)
            return InteractionResult.PASS;
        if (ctx.getLevel().isClientSide)
            return InteractionResult.SUCCESS;
        if (p.isShiftKeyDown())
            copiar((ServerLevel) ctx.getLevel(), p, s);
        else
            marcar(p, s, ctx.getClickedPos());
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (!(level instanceof ServerLevel sl))
            return InteractionResultHolder.success(s);
        if (ficha(s) != null) {
            if (p.isShiftKeyDown()) {
                s.remove(VoltajeComponents.PLANO.get());
                decir(p, "Plano borrado: ya puedes copiar otro edificio", SoundEvents.BOOK_PAGE_TURN, 0.8f);
            } else
                p.displayClientMessage(Component.literal("Mételo en una Base constructora. Agachado + clic derecho lo borra"), true);
        } else if (p.isShiftKeyDown()) {
            if (s.has(VoltajeComponents.PUNTO.get()) && s.has(VoltajeComponents.OBJETIVO.get()))
                copiar(sl, p, s);
            else {
                s.remove(VoltajeComponents.PUNTO.get());
                p.displayClientMessage(Component.literal("Esquinas borradas"), true);
            }
        } else
            p.displayClientMessage(Component.literal("Clic derecho en una esquina del edificio y luego en la contraria"), true);
        return InteractionResultHolder.success(s);
    }

    private static void marcar(Player p, ItemStack s, BlockPos donde) {
        GlobalPos aqui = GlobalPos.of(p.level().dimension(), donde.immutable()), a = s.get(VoltajeComponents.PUNTO.get());
        if (a == null || !a.dimension().equals(aqui.dimension())) {
            s.set(VoltajeComponents.PUNTO.get(), aqui);
            s.remove(VoltajeComponents.OBJETIVO.get());
            decir(p, "Primera esquina marcada. Ahora la contraria, arriba del todo", SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 1.2f);
            return;
        }
        int max = VoltajeConfig.get(VoltajeConfig.PLANO_LADO), x = Math.abs(a.pos().getX() - donde.getX()) + 1, y = Math.abs(a.pos().getY() - donde.getY()) + 1,
                z = Math.abs(a.pos().getZ() - donde.getZ()) + 1;
        if (Math.max(x, Math.max(y, z)) > max) {
            decir(p, "Demasiado grande: " + x + "x" + y + "x" + z + " (como mucho " + max + " por lado)", SoundEvents.VILLAGER_NO, 1);
            return;
        }
        s.set(VoltajeComponents.OBJETIVO.get(), aqui);
        decir(p, x + "x" + y + "x" + z + ". Agachado + clic derecho para copiarlo, o marca otra vez esta esquina", SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 1.5f);
    }

    private static void copiar(ServerLevel level, Player p, ItemStack s) {
        GlobalPos a = s.get(VoltajeComponents.PUNTO.get()), b = s.get(VoltajeComponents.OBJETIVO.get());
        if (a == null || b == null) {
            p.displayClientMessage(Component.literal("Marca antes las dos esquinas con clic derecho"), true);
            return;
        }
        if (!a.dimension().equals(level.dimension()) || p.distanceToSqr(a.pos().getCenter()) > 128 * 128 || !level.hasChunksAt(a.pos(), b.pos())) {
            decir(p, "Estás demasiado lejos de lo que quieres copiar", SoundEvents.VILLAGER_NO, 1);
            return;
        }
        Plano plano = Plano.copiar(level, a.pos(), b.pos());
        int n = plano.cuantos();
        if (n == 0) {
            decir(p, "Ahí no hay nada que copiar", SoundEvents.VILLAGER_NO, 1);
            return;
        }
        s.set(VoltajeComponents.PLANO.get(), new Ficha(ArchivoPlano.guardar(level.getServer(), plano), plano.tam.getX(), plano.tam.getY(), plano.tam.getZ(), n));
        s.remove(VoltajeComponents.PUNTO.get());
        s.remove(VoltajeComponents.OBJETIVO.get());
        decir(p, "Edificio copiado: " + n + " bloques. Mételo en una Base constructora", SoundEvents.UI_LOOM_TAKE_RESULT, 1);
    }

    private static void decir(Player p, String texto, SoundEvent sonido, float tono) {
        p.displayClientMessage(Component.literal(texto), true);
        p.level().playSound(null, p.blockPosition(), sonido, SoundSource.PLAYERS, 0.6f, tono);
    }

    @Override
    public boolean isFoil(ItemStack s) {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext context, List<Component> t, TooltipFlag flag) {
        Ficha f = ficha(s);
        if (f != null) {
            t.add(Component.literal(f.x + "x" + f.y + "x" + f.z + ", " + f.bloques + " bloques").withStyle(ChatFormatting.AQUA));
            t.add(Component.literal("Mételo en una Base constructora").withStyle(ChatFormatting.GRAY));
            t.add(Component.literal("Agachado + clic derecho al aire: borrarlo").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        t.add(Component.literal("Clic derecho en dos esquinas contrarias de un edificio").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("y agachado + clic derecho para copiarlo").withStyle(ChatFormatting.GRAY));
    }
}
