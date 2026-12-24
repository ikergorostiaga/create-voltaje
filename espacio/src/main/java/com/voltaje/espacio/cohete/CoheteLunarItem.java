package com.voltaje.espacio.cohete;

import java.util.List;
import java.util.function.Supplier;

import com.voltaje.cohete.PlataformaBlockEntity;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.carga.CoheteCargaEntity;
import com.voltaje.espacio.mundo.Astro;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Un cohete guardado: en la Tierra se pone en la plataforma de lanzamiento, y en los demás mundos, donde quepa. */
public class CoheteLunarItem extends Item {

    private final Supplier<? extends EntityType<? extends CoheteLunarEntity>> tipo;
    private final int capacidad;
    private final List<String> ayuda;

    public CoheteLunarItem(Properties p, Supplier<? extends EntityType<? extends CoheteLunarEntity>> tipo, int capacidad, String... ayuda) {
        super(p.stacksTo(1));
        this.tipo = tipo;
        this.capacidad = capacidad;
        this.ayuda = List.of(ayuda);
    }

    /** Antes que la plataforma: si no, ella se queda el clic. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack s, UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos p = CoheteLunarEntity.plataforma(level, ctx.getClickedPos());
        if (p == null && (!Astro.sinAire(level) || soloEnPlataforma())) {
            decir(ctx.getPlayer(), soloEnPlataforma() ? "Este cohete va en una Plataforma de lanzamiento" : "En la Tierra, el cohete va en una Plataforma de lanzamiento");
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (p != null && !(level.getBlockEntity(p) instanceof PlataformaBlockEntity be && be.libre())) {
            decir(ctx.getPlayer(), "La plataforma tiene que tener sus 8 bloques de suelo y estar libre");
            return InteractionResult.CONSUME;
        }
        CoheteLunarEntity c = tipo.get().create(level);
        if (c == null)
            return InteractionResult.FAIL;
        Vec3 donde = p != null ? p.above().getBottomCenter() : ctx.getClickLocation().add(0, 0.02, 0);
        c.moveTo(donde.x, donde.y, donde.z, ctx.getHorizontalDirection().getOpposite().toYRot(), 0);
        if (!level.noCollision(c) || !level.getEntitiesOfClass(CoheteLunarEntity.class, c.getBoundingBox()).isEmpty()) {
            decir(ctx.getPlayer(), "Aquí no cabe: necesita 3x3 bloques libres y " + (int) Math.ceil(c.getBbHeight() + 0.5) + " de alto");
            return InteractionResult.CONSUME;
        }
        c.setGasolina(s.getOrDefault(EspacioRegistro.GASOLINA.get(), 0));
        if (s.has(DataComponents.CUSTOM_NAME))
            c.setCustomName(s.getHoverName());
        if (c instanceof CoheteMarcianoEntity m && s.has(DataComponents.CONTAINER))
            m.llenarBodega(s.get(DataComponents.CONTAINER));
        if (c instanceof CoheteCargaEntity g && s.has(DataComponents.CONTAINER))
            g.llenar(s.get(DataComponents.CONTAINER));
        level.addFreshEntity(c);
        level.playSound(null, donde.x, donde.y, donde.z, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.5f, 1.2f);
        if (ctx.getPlayer() == null || !ctx.getPlayer().isCreative())
            s.shrink(1);
        return InteractionResult.CONSUME;
    }

    /** El de carga no se posa en cualquier sitio. */
    protected boolean soloEnPlataforma() {
        return false;
    }

    private static void decir(Player p, String s) {
        if (p != null)
            p.displayClientMessage(Component.literal(s).withStyle(ChatFormatting.GOLD), true);
    }

    @Override
    public boolean isBarVisible(ItemStack s) {
        return s.has(EspacioRegistro.GASOLINA.get());
    }

    @Override
    public int getBarWidth(ItemStack s) {
        return Math.round(13f * s.getOrDefault(EspacioRegistro.GASOLINA.get(), 0) / capacidad);
    }

    @Override
    public int getBarColor(ItemStack s) {
        return 0xE6A030;
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext context, List<Component> t, TooltipFlag flag) {
        t.add(Component.literal("Gasolina: " + s.getOrDefault(EspacioRegistro.GASOLINA.get(), 0) + " / " + capacidad + " mB").withStyle(ChatFormatting.GOLD));
        for (int i = 0; i < ayuda.size(); i++)
            t.add(Component.literal(ayuda.get(i)).withStyle(i == 0 ? ChatFormatting.GRAY : ChatFormatting.DARK_GRAY));
    }
}
