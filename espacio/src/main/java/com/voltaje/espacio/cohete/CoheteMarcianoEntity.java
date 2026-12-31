package com.voltaje.espacio.cohete;

import java.util.List;

import com.voltaje.espacio.EspacioItems;
import com.voltaje.espacio.mundo.Astro;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * El cohete de Marte: el doble de grande, con cuatro plazas, bodega y destino a elegir. Desde la Tierra sale con dos propulsores a
 * los lados que se sueltan a mitad de la subida; para volver le basta con sus motores, porque en la Luna y en Marte se pesa menos.
 */
public class CoheteMarcianoEntity extends CoheteLunarEntity implements HasCustomInventoryScreen {

    public static final int CAPACIDAD = 40_000, HUECOS = 54;
    /** Los ticks de subida a los que se sueltan los propulsores, y lo que tardan en acoplarse los nuevos en la plataforma. */
    public static final int SUELTA = 118, ACOPLA = 50;
    private static final Vec3[] SITIOS = { new Vec3(0.42, 9.05, 0.5), new Vec3(-0.42, 9.05, 0.5), new Vec3(0.42, 9.05, -0.55), new Vec3(-0.42, 9.05, -0.55) };

    private final SimpleContainer bodega = new SimpleContainer(HUECOS);
    /** En el juego del jugador: de 0 (sin propulsores) a ACOPLA (puestos). */
    public int acoplados = -1;

    public CoheteMarcianoEntity(EntityType<? extends CoheteMarcianoEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public int capacidad() {
        return CAPACIDAD;
    }

    @Override
    protected Vec3[] sitios() {
        return SITIOS;
    }

    @Override
    protected ItemStack nuevo() {
        return new ItemStack(EspacioItems.COHETE_MARCIANO.get());
    }

    @Override
    protected List<Astro> alcance() {
        return List.of(Astro.TIERRA, Astro.ORBITA, Astro.LUNA, Astro.MARTE, Astro.VENUS, Astro.ASTEROIDES, Astro.EUROPA);
    }

    @Override
    protected double escalerilla() {
        return 3.6;
    }

    /** Si ahora mismo lleva los propulsores de los lados. */
    public boolean conPropulsores() {
        return !Astro.sinAire(level()) && estado() != BAJANDO && (estado() != SUBIENDO || ticks <= SUELTA);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide)
            return;
        if (acoplados < 0)
            // recién puesto o recién cargado ya los tiene; si está llegando, no
            acoplados = estado() == BAJANDO ? 0 : ACOPLA;
        if (!conPropulsores())
            acoplados = estado() == SUBIENDO ? acoplados : 0;
        else if (acoplados < ACOPLA && estado() == TIERRA && ticks > 30 && ++acoplados == ACOPLA)
            level().playLocalSound(getX(), getY() + 3, getZ(), SoundEvents.IRON_DOOR_CLOSE, SoundSource.NEUTRAL, 1.2f, 0.6f, false);
        if (estado() == SUBIENDO && ticks == SUELTA && acoplados == ACOPLA && Astro.de(level()) == Astro.TIERRA)
            level().playLocalSound(getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.NEUTRAL, 3, 1.5f, false);
    }

    // ------------------------------------------------------------------ la bodega

    public SimpleContainer bodega() {
        return bodega;
    }

    private NonNullList<ItemStack> cosas() {
        NonNullList<ItemStack> l = NonNullList.withSize(HUECOS, ItemStack.EMPTY);
        for (int i = 0; i < HUECOS; i++)
            l.set(i, bodega.getItem(i));
        return l;
    }

    public void llenarBodega(ItemContainerContents c) {
        NonNullList<ItemStack> l = NonNullList.withSize(HUECOS, ItemStack.EMPTY);
        c.copyInto(l);
        for (int i = 0; i < HUECOS; i++)
            bodega.setItem(i, l.get(i));
    }

    /** Con la tecla del inventario, desde dentro. */
    @Override
    public void openCustomInventoryScreen(Player p) {
        p.openMenu(new SimpleMenuProvider((id, inv, q) -> ChestMenu.sixRows(id, inv, bodega), Component.literal("Bodega del cohete")));
    }

    /** Agachado se abre la bodega (se recoge dándole un golpe). */
    @Override
    public InteractionResult interact(Player p, InteractionHand mano) {
        if (!p.isShiftKeyDown())
            return super.interact(p, mano);
        if (!level().isClientSide && !vuela()) {
            if (!p.getItemInHand(mano).isEmpty() && FluidUtil.interactWithFluidHandler(p, mano, deposito()))
                return InteractionResult.CONSUME;
            openCustomInventoryScreen(p);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean hurt(DamageSource fuente, float n) {
        if (level().isClientSide || isRemoved() || !(fuente.getEntity() instanceof Player p) || estado() != TIERRA || !getPassengers().isEmpty())
            return false;
        p.getInventory().placeItemBackInInventory(comoObjeto());
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.4f, 1.3f);
        discard();
        return true;
    }

    @Override
    public ItemStack comoObjeto() {
        ItemStack s = super.comoObjeto();
        if (!bodega.isEmpty())
            s.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(cosas()));
        return s;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        NonNullList<ItemStack> l = NonNullList.withSize(HUECOS, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag.getCompound("Bodega"), l, registryAccess());
        for (int i = 0; i < HUECOS; i++)
            bodega.setItem(i, l.get(i));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("Bodega", ContainerHelper.saveAllItems(new CompoundTag(), cosas(), registryAccess()));
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 380 * 380;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(6, 60, 6);
    }
}
