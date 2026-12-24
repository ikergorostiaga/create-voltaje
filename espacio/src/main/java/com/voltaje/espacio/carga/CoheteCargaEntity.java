package com.voltaje.espacio.carga;

import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.EspacioItems;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.cohete.CoheteLunarEntity;
import com.voltaje.espacio.mundo.Astro;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * El cohete de carga: sin nadie dentro. Lo mandan las torres de carga: lo llenan, le dicen a qué otra torre ir y, al llegar, lo
 * vacían. Mientras va de camino no existe en ningún mundo (lo lleva RegistroCarga).
 */
public class CoheteCargaEntity extends CoheteLunarEntity {

    public static final int CAPACIDAD = 14_000, HUECOS = 27;
    private static final EntityDataAccessor<Integer> LLENOS = SynchedEntityData.defineId(CoheteCargaEntity.class, EntityDataSerializers.INT);

    private NonNullList<ItemStack> carga = NonNullList.withSize(HUECOS, ItemStack.EMPTY);
    @Nullable
    private UUID va;
    /** Si lo que lleva es para esta torre: acaba de llegar con ello. */
    private boolean porDescargar = false;

    public CoheteCargaEntity(EntityType<? extends CoheteCargaEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LLENOS, 0);
    }

    @Override
    public int capacidad() {
        return CAPACIDAD;
    }

    @Override
    protected ItemStack nuevo() {
        return new ItemStack(EspacioItems.COHETE_CARGA.get());
    }

    @Override
    protected List<Astro> alcance() {
        return List.of(Astro.values());
    }

    @Override
    protected boolean canAddPassenger(Entity e) {
        return false;
    }

    @Override
    protected boolean listo() {
        return true;
    }

    /** La gasolina que gasta de un mundo a otro (o dentro del mismo). */
    public static int coste(@Nullable Astro desde, @Nullable Astro hasta) {
        return desde == null || hasta == null || desde == hasta ? 1_000 : desde.hasta(hasta) * 2 / 5;
    }

    // ------------------------------------------------------------------ la carga

    public boolean porDescargar() {
        return porDescargar;
    }

    /** Cuántos huecos lleva ocupados. */
    public int llenos() {
        return entityData.get(LLENOS);
    }

    private void contar() {
        int n = 0;
        for (ItemStack s : carga)
            if (!s.isEmpty())
                n++;
        entityData.set(LLENOS, n);
        if (n == 0)
            porDescargar = false;
    }

    /** Mete lo que quepa y devuelve lo que sobra. */
    public ItemStack meter(ItemStack s) {
        ItemStack r = s.copy();
        for (int vuelta = 0; vuelta < 2 && !r.isEmpty(); vuelta++)
            for (int i = 0; i < HUECOS && !r.isEmpty(); i++) {
                ItemStack h = carga.get(i);
                if (vuelta == 0 && !h.isEmpty() && ItemStack.isSameItemSameComponents(h, r)) {
                    int n = Math.min(r.getCount(), h.getMaxStackSize() - h.getCount());
                    h.grow(n);
                    r.shrink(n);
                } else if (vuelta == 1 && h.isEmpty()) {
                    carga.set(i, r);
                    r = ItemStack.EMPTY;
                }
            }
        contar();
        return r;
    }

    /** Lo primero que lleva, sin sacarlo. */
    public ItemStack primero() {
        for (ItemStack s : carga)
            if (!s.isEmpty())
                return s;
        return ItemStack.EMPTY;
    }

    /** Cambia eso que llevaba por lo que no ha cabido fuera. */
    public void sacar(ItemStack que, ItemStack queda) {
        for (int i = 0; i < HUECOS; i++)
            if (carga.get(i) == que) {
                carga.set(i, queda);
                break;
            }
        contar();
    }

    // ------------------------------------------------------------------ los viajes

    /** La torre lo manda a otra. */
    public void mandar(UUID torre) {
        if (estado() != TIERRA)
            return;
        va = torre;
        pasarA(CUENTA);
        level().playSound(null, getX(), getY(), getZ(), EspacioRegistro.SON_DESPEGUE.get(), SoundSource.NEUTRAL, 5, 1.15f);
    }

    @Override
    protected void viajar(ServerLevel server) {
        RegistroCarga r = RegistroCarga.de(server.getServer());
        RegistroCarga.Torre t = r.torre(va);
        ServerLevel d = t == null || t.plataforma == null ? null : server.getServer().getLevel(t.mundo);
        if (d == null) {
            // han quitado la torre mientras subía: vuelve por donde ha venido
            pasarA(BAJANDO);
            return;
        }
        r.salir(carga, getGasolina() - coste(Astro.de(server), Astro.de(d)), hasCustomName() ? getCustomName().getString() : "", t, server.getServer().overworld().getGameTime());
        carga = NonNullList.withSize(HUECOS, ItemStack.EMPTY);
        discard();
    }

    /** Aparece bajando hacia esa plataforma, con lo que traía. */
    void llegar(BlockPos plataforma, NonNullList<ItemStack> trae, int gasolina, String nombre) {
        Vec3 p = plataforma.above().getBottomCenter();
        moveTo(p.x, p.y + LLEGADA, p.z, 0, 0);
        carga = trae;
        porDescargar = true;
        contar();
        setGasolina(gasolina);
        if (!nombre.isEmpty())
            setCustomName(Component.literal(nombre));
        pasarA(BAJANDO);
    }

    // ------------------------------------------------------------------ recogerlo

    @Override
    public InteractionResult interact(Player p, InteractionHand mano) {
        if (p.isShiftKeyDown() || !p.getItemInHand(mano).isEmpty())
            return super.interact(p, mano);
        if (!level().isClientSide)
            p.displayClientMessage(Component.literal("Lo lleva una Torre de carga, puesta al lado de la plataforma").withStyle(ChatFormatting.GOLD), true);
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public ItemStack comoObjeto() {
        ItemStack s = super.comoObjeto();
        if (llenos() > 0)
            s.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(carga));
        return s;
    }

    public void llenar(ItemContainerContents c) {
        c.copyInto(carga);
        contar();
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        carga = NonNullList.withSize(HUECOS, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag.getCompound("Carga"), carga, registryAccess());
        va = tag.hasUUID("Va") ? tag.getUUID("Va") : null;
        porDescargar = tag.getBoolean("PorDescargar");
        contar();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("Carga", ContainerHelper.saveAllItems(new CompoundTag(), carga, registryAccess()));
        if (va != null)
            tag.putUUID("Va", va);
        tag.putBoolean("PorDescargar", porDescargar);
    }
}
