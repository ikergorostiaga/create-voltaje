package com.voltaje.radiacion;

import com.voltaje.VoltajeBlocks;
import com.voltaje.VoltajeItems;
import com.voltaje.fision.BarraCombustibleBlock;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * La radiación: la sueltan el mineral de uranio, los residuos radiactivos, el corio, las nubes verdes, las barras de combustible de un reactor
 * encendido y el uranio que lleves encima. Cuanto más cerca, más. El traje antirradiación quita un 25 % por pieza.
 * <p>
 * Niveles: menos de 0,3 no pasa nada; desde 0,3 da hambre; desde 1 envenena; desde 4 te va secando (wither).
 */
public final class Radiacion {

    public static final int RADIO = 7;
    public static final float BAJA = 0.3f, MEDIA = 1f, ALTA = 4f;

    private Radiacion() {
    }

    /** Lo que radia cada bloque (0 = nada). */
    public static float fuente(BlockState st) {
        if (st.is(VoltajeBlocks.MINERAL_URANIO.get()) || st.is(VoltajeBlocks.MINERAL_URANIO_PROFUNDO.get()))
            return 0.4f;
        if (st.is(VoltajeBlocks.BLOQUE_RESIDUOS.get()))
            return 6f;
        if (st.is(VoltajeBlocks.BARRA_COMBUSTIBLE.get()))
            return st.getValue(BarraCombustibleBlock.ACTIVA) ? 3f : 0.15f;
        if (st.is(VoltajeBlocks.CORIO.get()))
            return 3f;
        if (st.is(VoltajeBlocks.BIDON_RESIDUOS.get()))
            return 0.5f;
        return 0;
    }

    /** La radiación de los bloques de alrededor de un sitio. */
    public static float deBloques(Level level, BlockPos centro) {
        float total = 0;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int r2 = RADIO * RADIO;
        for (int dx = -RADIO; dx <= RADIO; dx++)
            for (int dy = -RADIO; dy <= RADIO; dy++)
                for (int dz = -RADIO; dz <= RADIO; dz++) {
                    int d2 = dx * dx + dy * dy + dz * dz;
                    if (d2 > r2)
                        continue;
                    p.set(centro.getX() + dx, centro.getY() + dy, centro.getZ() + dz);
                    if (!level.isLoaded(p))
                        continue;
                    float f = fuente(level.getBlockState(p));
                    if (f > 0)
                        total += f / (1 + d2);
                }
        return total;
    }

    /** Lo que radia lo que lleva un jugador en el inventario. */
    public static float deInventario(Player player) {
        float total = 0;
        for (ItemStack s : player.getInventory().items)
            total += deObjeto(s);
        for (ItemStack s : player.getInventory().offhand)
            total += deObjeto(s);
        return total;
    }

    public static float deObjeto(ItemStack s) {
        if (s.isEmpty())
            return 0;
        if (s.is(VoltajeItems.URANIO_CRUDO.get()) || s.is(VoltajeItems.LINGOTE_URANIO.get()))
            return 0.01f * s.getCount();
        if (s.is(VoltajeItems.RESIDUO_NUCLEAR.get()))
            return 0.08f * s.getCount();
        if (s.is(VoltajeBlocks.BLOQUE_RESIDUOS.get().asItem()))
            return 0.7f * s.getCount();
        if (s.is(VoltajeBlocks.CORIO.get().asItem()) || s.is(VoltajeBlocks.BIDON_RESIDUOS.get().asItem()))
            return 0.3f * s.getCount();
        if (s.is(VoltajeBlocks.MINERAL_URANIO.get().asItem()) || s.is(VoltajeBlocks.MINERAL_URANIO_PROFUNDO.get().asItem()))
            return 0.02f * s.getCount();
        return 0;
    }

    /** La radiación que hay donde está el jugador (sin contar el traje). */
    public static float ambiente(Player player) {
        return deBloques(player.level(), BlockPos.containing(player.getEyePosition())) + deInventario(player) + com.voltaje.central.Central.deNubes(player.level(), player.position());
    }

    /** Cuántas piezas del traje antirradiación lleva puestas (0 a 4). */
    public static int piezasTraje(LivingEntity e) {
        int n = 0;
        for (EquipmentSlot s : new EquipmentSlot[] { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET })
            if (e.getItemBySlot(s).getItem() instanceof TrajeItem)
                n++;
        return n;
    }

    /** La que le llega de verdad (con el traje restando). */
    public static float recibida(Player player) {
        return ambiente(player) * (1 - 0.25f * piezasTraje(player));
    }

    public static String nivel(float r) {
        if (r < 0.05f)
            return "Normal";
        if (r < BAJA)
            return "Baja";
        if (r < MEDIA)
            return "Media (da hambre)";
        if (r < ALTA)
            return "Alta (envenena)";
        return "Mortal";
    }

    public static ChatFormatting color(float r) {
        if (r < 0.05f)
            return ChatFormatting.GREEN;
        if (r < BAJA)
            return ChatFormatting.YELLOW;
        if (r < MEDIA)
            return ChatFormatting.GOLD;
        if (r < ALTA)
            return ChatFormatting.RED;
        return ChatFormatting.DARK_RED;
    }

    public static String numero(float r) {
        return String.format(java.util.Locale.ROOT, "%.2f", r).replace('.', ',');
    }
}
