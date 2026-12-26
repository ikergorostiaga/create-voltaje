package com.voltaje.escaner;

import java.util.List;

import com.voltaje.Voltaje;
import com.voltaje.VoltajeComponents;
import com.voltaje.VoltajeConfig;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.Structure;

/**
 * Escáner de exploración: agachado + clic derecho elige qué buscar (aldea, fortaleza, monumento, mansión, ciudad
 * antigua, templo, fortaleza del Nether, bastión, cámara de pruebas o chunks de slime) y clic derecho busca el más
 * cercano. Mientras lo llevas en la mano te dice hacia dónde está y a cuántos metros.
 */
public class EscanerItem extends Item implements ObjetoConEnergia {

    public record Modo(String nombre, String tag) {}

    private static final Modo[] DE_SIEMPRE = {
            new Modo("Aldea", "aldea"),
            new Modo("Fortaleza (portal del End)", "fortaleza"),
            new Modo("Monumento oceánico", "monumento"),
            new Modo("Mansión del bosque", "mansion"),
            new Modo("Ciudad antigua", "ciudad_antigua"),
            new Modo("Templo", "templo"),
            new Modo("Cámara de pruebas", "camara_pruebas"),
            new Modo("Fortaleza del Nether", "fortaleza_nether"),
            new Modo("Bastión", "bastion"),
            new Modo("Central nuclear abandonada", "central_nuclear"),
            new Modo("Chunks de slime", null),
    };

    /** Con los otros mods de la familia encuentra además sus estructuras (la etiqueta la pone cada uno). */
    public static final Modo[] MODOS = modos();

    private static Modo[] modos() {
        var l = new java.util.ArrayList<>(java.util.List.of(DE_SIEMPRE));
        if (net.neoforged.fml.ModList.get().isLoaded("voltaje_defensa"))
            l.add(new Modo("Base enemiga", "base_enemiga"));
        if (net.neoforged.fml.ModList.get().isLoaded("voltaje_espacio")) {
            l.add(new Modo("Base espacial abandonada", "base_lunar"));
            l.add(new Modo("Cráter de la reina", "crater_reina"));
        }
        return l.toArray(Modo[]::new);
    }

    public EscanerItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return 100_000;
    }

    @Override
    public int getMaxTransferencia() {
        return 5_000;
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

    public static int modo(ItemStack s) {
        return Mth.clamp(s.getOrDefault(VoltajeComponents.MODO.get(), 0), 0, MODOS.length - 1);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide)
            return InteractionResultHolder.success(stack);
        if (player.isShiftKeyDown()) {
            int m = (modo(stack) + 1) % MODOS.length;
            stack.set(VoltajeComponents.MODO.get(), m);
            stack.remove(VoltajeComponents.OBJETIVO.get());
            player.displayClientMessage(Component.literal("Escáner: " + MODOS[m].nombre()).withStyle(ChatFormatting.AQUA), true);
            level.playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.4f, 1.5f);
            return InteractionResultHolder.success(stack);
        }
        int fe = VoltajeConfig.get(VoltajeConfig.ESCANER_FE);
        if (!player.isCreative() && ObjetoConEnergia.energia(stack) < fe) {
            player.displayClientMessage(Component.literal("El escáner no tiene energía").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        ServerLevel sl = (ServerLevel) level;
        Modo modo = MODOS[modo(stack)];
        BlockPos encontrado;
        if (modo.tag() == null)
            encontrado = slime(sl, player.blockPosition());
        else {
            TagKey<Structure> tag = TagKey.create(Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "escaner/" + modo.tag()));
            encontrado = sl.findNearestMapStructure(tag, player.blockPosition(), 100, false);
        }
        if (!player.isCreative())
            ObjetoConEnergia.setEnergia(stack, ObjetoConEnergia.energia(stack) - fe);
        player.getCooldowns().addCooldown(this, 40);
        if (encontrado == null) {
            stack.remove(VoltajeComponents.OBJETIVO.get());
            player.displayClientMessage(Component.literal(modo.nombre() + ": no hay ninguna cerca en esta dimensión").withStyle(ChatFormatting.RED), true);
            level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 0.6f, 0.6f);
        } else {
            stack.set(VoltajeComponents.OBJETIVO.get(), GlobalPos.of(level.dimension(), encontrado));
            player.displayClientMessage(Component.literal(modo.nombre() + ": " + texto(player, encontrado)).withStyle(ChatFormatting.GREEN), true);
            level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 0.6f, 1.4f);
        }
        return InteractionResultHolder.success(stack);
    }

    public static boolean esSlime(ServerLevel level, int cx, int cz) {
        return WorldgenRandom.seedSlimeChunk(cx, cz, level.getSeed(), 987234911L).nextInt(10) == 0;
    }

    /** El chunk de slime más cercano (el centro, a la altura del jugador), en 8 chunks a la redonda. */
    private static BlockPos slime(ServerLevel level, BlockPos desde) {
        if (!level.dimension().equals(Level.OVERWORLD))
            return null;
        ChunkPos c = new ChunkPos(desde);
        for (int r = 0; r <= 8; r++)
            for (int dx = -r; dx <= r; dx++)
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r)
                        continue;
                    if (esSlime(level, c.x + dx, c.z + dz))
                        return new BlockPos(((c.x + dx) << 4) + 8, desde.getY(), ((c.z + dz) << 4) + 8);
                }
        return null;
    }

    private static final String[] FLECHAS = { "↑", "↗", "→", "↘", "↓", "↙", "←", "↖" };

    /** "340 m ↗" desde el jugador (la flecha según hacia dónde mira). */
    public static String texto(Entity p, BlockPos destino) {
        double dx = destino.getX() + 0.5 - p.getX(), dz = destino.getZ() + 0.5 - p.getZ();
        int metros = (int) Math.sqrt(dx * dx + dz * dz);
        if (metros < 8)
            return "¡aquí mismo!";
        double angulo = Math.toDegrees(Math.atan2(-dx, dz)) - p.getYRot();
        int i = Math.floorMod(Math.round((float) (angulo / 45.0)), 8);
        return metros + " m " + FLECHAS[i];
    }

    /** Con el escáner en la mano, la barra de acción dice hacia dónde ir. */
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean enMano) {
        if (!level.isClientSide || !(entity instanceof Player p) || level.getGameTime() % 5 != 0)
            return;
        if (p.getMainHandItem() != stack && p.getOffhandItem() != stack)
            return;
        GlobalPos g = stack.get(VoltajeComponents.OBJETIVO.get());
        if (g == null || !g.dimension().equals(level.dimension()))
            return;
        p.displayClientMessage(Component.literal(MODOS[modo(stack)].nombre() + ": " + texto(p, g.pos())).withStyle(ChatFormatting.AQUA), true);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        energyTooltip(stack, tooltip);
        tooltip.add(Component.literal("Busca: " + MODOS[modo(stack)].nombre()).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("Agachado + clic derecho: cambiar qué busca").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Clic derecho: buscar el más cercano (" + VoltajeConfig.get(VoltajeConfig.ESCANER_FE) + " FE)")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
