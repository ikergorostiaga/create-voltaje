package com.voltaje.pescador;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;
import com.voltaje.xp.BancoXpBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/**
 * Pescador automático: puesto encima o al lado del agua, pesca solo con energía y guarda los peces en sus huecos (que se
 * vacían solos en el cofre de al lado). Con una caña en su hueco usa sus encantamientos (Atracción: más rápido;
 * Suerte marina: más tesoros) y la va gastando. Con mucha agua alrededor (mar abierto) también saca tesoros, como
 * una caña de verdad. La experiencia va a un banco de experiencia pegado, o sale en orbes.
 */
public class PescadorBlockEntity extends MaquinaGranja {

    /** Bloques de agua alrededor para pescar tesoros (agua abierta). */
    public static final int AGUA_ABIERTA = 16;

    private int progreso = 0;
    private int agua = -1;
    private int timerAgua = 0;
    private boolean conCana = false;

    public PescadorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 50_000, 1, 9);
    }

    @Override
    protected boolean valeParaEntrada(ItemStack stack) {
        return stack.getItem() instanceof FishingRodItem;
    }

    @Override
    protected int limiteHueco(int slot) {
        return slot == 0 ? 1 : 64;
    }

    private int contarAgua(ServerLevel level) {
        int n = 0;
        for (int dx = -2; dx <= 2; dx++)
            for (int dz = -2; dz <= 2; dz++)
                for (int dy = -1; dy <= 0; dy++) {
                    if (dx == 0 && dz == 0 && dy == 0)
                        continue;
                    FluidState f = level.getFluidState(worldPosition.offset(dx, dy, dz));
                    if (f.is(FluidTags.WATER) && f.isSource())
                        n++;
                }
        return n;
    }

    private int nivel(ResourceKey<Enchantment> e) {
        ItemStack cana = items.getStackInSlot(0);
        if (cana.isEmpty() || level == null)
            return 0;
        return EnchantmentHelper.getItemEnchantmentLevel(
                level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(e), cana);
    }

    /** Ticks que tarda cada pez con ese nivel de Atracción. */
    private int ticksPorPez() {
        int base = VoltajeConfig.get(VoltajeConfig.PESCADOR_TICKS);
        int atraccion = Math.min(5, nivel(Enchantments.LURE));
        return Math.max(10, base - atraccion * base / 6);
    }

    @Override
    protected void trabajar(ServerLevel level) {
        if (agua < 0 || ++timerAgua >= 40) {
            timerAgua = 0;
            agua = contarAgua(level);
        }
        trabajando = false;
        if (agua == 0 || !hayHueco())
            return;
        if (!gastar(VoltajeConfig.get(VoltajeConfig.PESCADOR_FE)))
            return;
        trabajando = true;
        RandomSource r = level.random;
        if (r.nextInt(30) == 0) {
            BlockPos p = aguaAlAzar(level, r);
            if (p != null)
                level.sendParticles(ParticleTypes.FISHING, p.getX() + r.nextDouble(), p.getY() + 0.95, p.getZ() + r.nextDouble(),
                        2, 0.1, 0, 0.1, 0);
        }
        if (++progreso < ticksPorPez())
            return;
        progreso = 0;
        pescar(level);
    }

    private BlockPos aguaAlAzar(ServerLevel level, RandomSource r) {
        for (int i = 0; i < 6; i++) {
            BlockPos p = worldPosition.offset(r.nextInt(5) - 2, -r.nextInt(2), r.nextInt(5) - 2);
            if (level.getFluidState(p).is(FluidTags.WATER) && !level.getFluidState(p.above()).is(FluidTags.WATER))
                return p;
        }
        return null;
    }

    private void pescar(ServerLevel level) {
        ItemStack cana = items.getStackInSlot(0);
        int suerte = Math.min(5, nivel(Enchantments.LUCK_OF_THE_SEA));
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(worldPosition))
                .withParameter(LootContextParams.TOOL, cana.isEmpty() ? new ItemStack(Items.FISHING_ROD) : cana)
                .withLuck(suerte)
                .create(LootContextParamSets.FISHING);
        LootTable tabla = level.getServer().reloadableRegistries().getLootTable(tabla(level.random, suerte));
        List<ItemStack> drops = tabla.getRandomItems(params);
        guardar(drops);

        if (!cana.isEmpty()) {
            cana.hurtAndBreak(1, level, (net.minecraft.server.level.ServerPlayer) null, item -> level.playSound(null, worldPosition, SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 0.6f, 1f));
            setChanged();
        }

        int xp = 1 + level.random.nextInt(6);
        for (Direction d : Direction.values())
            if (xp > 0 && level.getBlockEntity(worldPosition.relative(d)) instanceof BancoXpBlockEntity banco)
                xp = banco.meterXp(xp);
        if (xp > 0)
            ExperienceOrb.award(level, Vec3.atCenterOf(worldPosition).add(0, 0.7, 0), xp);

        BlockPos p = aguaAlAzar(level, level.random);
        if (p != null)
            level.sendParticles(ParticleTypes.SPLASH, p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5, 12, 0.3, 0.05, 0.3, 0.1);
        level.playSound(null, worldPosition, SoundEvents.FISHING_BOBBER_SPLASH, SoundSource.BLOCKS, 0.4f, 1f);
    }

    /** Peces, basura o tesoro, con los mismos pesos que la caña de pescar de verdad. */
    private ResourceKey<LootTable> tabla(RandomSource r, int suerte) {
        int peces = Math.max(0, 85 - suerte);
        int basura = Math.max(0, 10 - 2 * suerte);
        int tesoro = agua >= AGUA_ABIERTA ? 5 + 2 * suerte : 0;
        int n = r.nextInt(peces + basura + tesoro);
        if (n < peces)
            return BuiltInLootTables.FISHING_FISH;
        if (n < peces + basura)
            return BuiltInLootTables.FISHING_JUNK;
        return BuiltInLootTables.FISHING_TREASURE;
    }

    @Override
    public int getProgresoGui() {
        return progreso;
    }

    @Override
    public int getProgresoMaxGui() {
        return ticksPorPez();
    }

    @Override
    protected String nombre() {
        return "Pescador automático";
    }

    @Override
    protected void info(List<Component> tooltip) {
        if (agua == 0)
            tooltip.add(Component.literal("    Necesita agua debajo o al lado").withStyle(ChatFormatting.RED));
        else if (agua >= AGUA_ABIERTA)
            tooltip.add(Component.literal("    Agua abierta: también saca tesoros").withStyle(ChatFormatting.AQUA));
        else
            tooltip.add(Component.literal("    Poca agua: solo peces y basura (" + agua + "/" + AGUA_ABIERTA + ")").withStyle(ChatFormatting.GRAY));
        if (!conCana)
            tooltip.add(Component.literal("    Con una caña encantada pesca mejor").withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo != com.voltaje.item.MejoraItem.Tipo.AREA;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Progreso", progreso);
        tag.putInt("Agua", agua);
        if (clientPacket)
            tag.putBoolean("Cana", !items.getStackInSlot(0).isEmpty());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        progreso = tag.getInt("Progreso");
        agua = tag.contains("Agua") ? tag.getInt("Agua") : -1;
        if (clientPacket)
            conCana = tag.getBoolean("Cana");
    }
}
