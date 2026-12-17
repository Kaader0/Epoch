package cam72cam.immersiverailroading.epoch;

import javax.annotation.Nullable;

import com.hbm.inventory.NTMItemHandler;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.items.machine.IItemFluidId;
import com.hbm.tileentity.machine.MachineFluidContainerIO;
import com.hbm.tileentity.machine.TileEntityMachineFluidTank;

import cam72cam.immersiverailroading.entity.FreightTank;
import cam72cam.immersiverailroading.entity.LocomotiveSteam;
import cam72cam.immersiverailroading.inventory.SlotFilter;
import cam72cam.mod.item.ItemStackHandler;
import cam72cam.mod.world.World;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;

/**
 * EPOCH: locomotive fuel menu, NTM style.
 *
 * DIESEL (gui textures/gui/epoch/locomotive_diesel.png): fuel container in/out, fluid identifier in/out,
 *   NTM tank. Slots are the locomotive's ntm.items: 2/3 container, 0/1 identifier.
 * STEAM (textures/gui/epoch/locomotive_steam.png): water container in/out, the boiler's water, and the
 *   firebox slots (up to 7). Slots are the locomotive's cargoItems: 0/1 container, 2.. firebox.
 *
 * Fluids only go in: nothing here takes fuel or water out of a locomotive.
 */
public class LocoFuelMenu extends AbstractContainerMenu {

    public enum Kind { DIESEL, STEAM }

    public static final MenuType<LocoFuelMenu> TYPE = IMenuTypeExtension.create(LocoFuelMenu::fromNetwork);

    /** Firebox slots shown by the steam GUI. */
    public static final int STEAM_FIREBOX_SLOTS = 7;

    private static final double MAX_DISTANCE_SQ = 20 * 20;

    private final Kind kind;
    private final @Nullable FreightTank stock;
    private final Container machine;
    private final int machineSlotCount;

    /** Opens the menu for a player (server side). */
    public static void open(Player player, FreightTank stock) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        Kind kind = stock instanceof LocomotiveSteam ? Kind.STEAM : Kind.DIESEL;
        Container container = kind == Kind.STEAM
                ? new CargoContainer(stock.cargoItems, Math.min(stock.cargoItems.getSlotCount(), 2 + STEAM_FIREBOX_SLOTS))
                : new NtmContainer(stock.ntm.items);
        serverPlayer.openMenu(
                new SimpleMenuProvider((id, inventory, p) -> new LocoFuelMenu(id, inventory, stock, kind, container),
                        Component.literal(stock.getDefinition().name())),
                buf -> {
                    buf.writeInt(stock.getId());
                    buf.writeVarInt(kind.ordinal());
                    buf.writeVarInt(container.getContainerSize());
                });
    }

    private static LocoFuelMenu fromNetwork(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        FreightTank stock = World.get(playerInventory.player.level()).getEntity(buf.readInt(), FreightTank.class);
        Kind kind = Kind.values()[buf.readVarInt()];
        int size = buf.readVarInt();
        return new LocoFuelMenu(containerId, playerInventory, stock, kind, new SimpleContainer(size));
    }

    private LocoFuelMenu(int containerId, Inventory playerInventory, @Nullable FreightTank stock, Kind kind, Container machine) {
        super(TYPE, containerId);
        this.kind = kind;
        this.stock = stock;
        this.machine = machine;

        int invX;
        int invY;
        if (kind == Kind.DIESEL) {
            this.addSlot(validated(2, 8, 17));   // full fuel container in
            this.addSlot(takeOnly(3, 8, 53));    // empty container out
            this.addSlot(validated(0, 35, 17));  // fluid identifier in
            this.addSlot(takeOnly(1, 35, 53));   // fluid identifier out
            invX = 8;
            invY = 117;
        } else {
            this.addSlot(validated(0, 35, 17));  // full water container in
            this.addSlot(takeOnly(1, 35, 53));   // empty container out
            int firebox = Math.max(0, machine.getContainerSize() - 2);
            for (int i = 0; i < firebox; i++) {
                this.addSlot(validated(2 + i, 27 + i * 18, 112));
            }
            invX = 9;
            invY = 171;
        }
        this.machineSlotCount = this.slots.size();

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, invX + col * 18, invY + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, invX + col * 18, invY + 58));
        }
    }

    public Kind getKind() {
        return kind;
    }

    public @Nullable FreightTank getStock() {
        return stock;
    }

    /** Number of firebox slots (steam only). */
    public int getFireboxSlots() {
        return kind == Kind.STEAM ? Math.max(0, machine.getContainerSize() - 2) : 0;
    }

    /** The tank to draw: the NTM fuel tank (diesel) or the boiler water shown as NTM water (steam). */
    public @Nullable FluidTankNTM getDisplayTank() {
        if (stock == null) {
            return null;
        }
        if (kind == Kind.DIESEL) {
            return stock.getWorld().isClient ? stock.getNtmDisplayTank() : stock.ntm.tank;
        }
        FluidTankNTM water = new FluidTankNTM(Fluids.WATER, Math.max(1, stock.getTankCapacity().MilliBuckets()));
        water.setTankTypeByIdentifier(Fluids.WATER);
        if (stock.getLiquidAmount() > 0) {
            water.fill(Fluids.WATER, stock.getLiquidAmount(), true);
        }
        return water;
    }

    /** Steam: true while any firebox slot is burning. */
    public boolean isBurning() {
        if (stock instanceof LocomotiveSteam steam) {
            return steam.getBurnTime().values().stream().anyMatch(t -> t > 0);
        }
        return false;
    }

    // ------------------------------------------------------------------ slots

    private boolean accepts(int index, ItemStack stack) {
        if (stock == null) {
            return false;
        }
        if (kind == Kind.DIESEL) {
            FluidTankNTM tank = getDisplayTank();
            if (index == 0) {
                return stack.getItem() instanceof IItemFluidId identifier
                        && stock.acceptsNtmFluid(identifier.getType(null, 0, 0, 0, stack));
            }
            if (index == 2 && tank != null) {
                FluidType fuel = tank.getTankType() == Fluids.NONE && tank.getFill() == 0
                        ? MachineFluidContainerIO.heldFluid(stack)
                        : tank.getTankType();
                return stock.acceptsNtmFluid(fuel) && TileEntityMachineFluidTank.isDrainable(tank, stack);
            }
            return false;
        }
        cam72cam.mod.item.ItemStack umc = new cam72cam.mod.item.ItemStack(stack);
        if (index == 0) {
            return TileEntityMachineFluidTank.isDrainable(getDisplayTank(), stack) || SlotFilter.FLUID_CONTAINER.apply(umc);
        }
        return index >= 2 && SlotFilter.BURNABLE.apply(umc);
    }

    private Slot validated(int index, int x, int y) {
        return new Slot(this.machine, index, x, y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return accepts(getContainerSlot(), stack);
            }
        };
    }

    private Slot takeOnly(int index, int x, int y) {
        return new Slot(this.machine, index, x, y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        };
    }

    @Override
    public boolean stillValid(Player player) {
        return stock != null
                && !stock.internal.isRemoved()
                && stock.isBuilt()
                && player.distanceToSqr(stock.internal) <= MAX_DISTANCE_SQ;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            int invStart = machineSlotCount;
            int invEnd = invStart + 36;
            if (index < invStart) {
                if (!this.moveItemStackTo(stack, invStart, invEnd, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stack, 0, machineSlotCount, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            slot.onTake(player, stack);
        }
        return result;
    }

    // ------------------------------------------------------------------ containers

    /** Vanilla slots over an NTM item handler (diesel fuel slots). */
    private static final class NtmContainer extends SimpleContainer {
        private final NTMItemHandler handler;

        NtmContainer(NTMItemHandler handler) {
            super(handler.getSlots());
            this.handler = handler;
        }

        @Override
        public ItemStack getItem(int slot) {
            return handler.getStackInSlot(slot);
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            handler.setStackInSlot(slot, stack);
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            ItemStack stack = handler.getStackInSlot(slot);
            if (stack.isEmpty() || amount <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack taken = stack.split(amount);
            handler.setStackInSlot(slot, stack);
            return taken;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            ItemStack stack = handler.getStackInSlot(slot);
            handler.setStackInSlot(slot, ItemStack.EMPTY);
            return stack;
        }

        @Override
        public boolean isEmpty() {
            for (int i = 0; i < handler.getSlots(); i++) {
                if (!handler.getStackInSlot(i).isEmpty()) {
                    return false;
                }
            }
            return true;
        }
    }

    /** Vanilla slots over IR's own inventory (steam water container + firebox). */
    private static final class CargoContainer extends SimpleContainer {
        private final ItemStackHandler handler;

        CargoContainer(ItemStackHandler handler, int size) {
            super(size);
            this.handler = handler;
        }

        @Override
        public ItemStack getItem(int slot) {
            return handler.get(slot).internal();
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            handler.setUnchecked(slot, new cam72cam.mod.item.ItemStack(stack));
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            ItemStack stack = handler.get(slot).internal().copy();
            if (stack.isEmpty() || amount <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack taken = stack.split(amount);
            handler.setUnchecked(slot, new cam72cam.mod.item.ItemStack(stack));
            return taken;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            ItemStack stack = handler.get(slot).internal().copy();
            handler.setUnchecked(slot, cam72cam.mod.item.ItemStack.EMPTY);
            return stack;
        }

        @Override
        public boolean isEmpty() {
            for (int i = 0; i < getContainerSize(); i++) {
                if (!handler.get(i).isEmpty()) {
                    return false;
                }
            }
            return true;
        }
    }
}
