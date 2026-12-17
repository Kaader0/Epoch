package cam72cam.immersiverailroading.epoch;

import javax.annotation.Nullable;

import com.hbm.inventory.NTMItemHandler;
import com.hbm.inventory.fluid.tank.FluidTankNTM;

import cam72cam.immersiverailroading.entity.CarTank;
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
 * EPOCH: the tank car's menu. Same slots, positions and mode button as NTM's
 * ContainerMachineFluidTank, but bound to a tank car instead of the tank block.
 */
public class NtmTankCarMenu extends AbstractContainerMenu {

    public static final MenuType<NtmTankCarMenu> TYPE = IMenuTypeExtension.create(NtmTankCarMenu::fromNetwork);

    /** How far a player may walk away from the car before the menu closes. */
    private static final double MAX_DISTANCE_SQ = 20 * 20;

    private final @Nullable CarTank stock;
    private final Container machine;

    /** Opens the menu for a player (server side). */
    public static void open(net.minecraft.world.entity.player.Player player, CarTank stock) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(
                    new SimpleMenuProvider((id, inventory, p) -> new NtmTankCarMenu(id, inventory, stock),
                            Component.literal(stock.getDefinition().name())),
                    buf -> buf.writeInt(stock.getId()));
        }
    }

    /** Server side: bound to the car's real slots. */
    public NtmTankCarMenu(int containerId, Inventory playerInventory, CarTank stock) {
        this(containerId, playerInventory, stock, new HandlerContainer(stock.ntm.items));
    }

    /** Client side: the car is found by its entity id, the slots are synced by the menu. */
    private static NtmTankCarMenu fromNetwork(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        CarTank stock = World.get(playerInventory.player.level()).getEntity(buf.readInt(), CarTank.class);
        return new NtmTankCarMenu(containerId, playerInventory, stock, new SimpleContainer(NtmTankCargo.SLOTS));
    }

    private NtmTankCarMenu(int containerId, Inventory playerInventory, @Nullable CarTank stock, Container machine) {
        super(TYPE, containerId);
        this.stock = stock;
        this.machine = machine;

        // Same positions as NTM's ContainerMachineFluidTank.
        this.addSlot(validated(0, 8, 17));    // identifier in
        this.addSlot(takeOnly(1, 8, 53));     // identifier out
        this.addSlot(validated(2, 35, 17));   // full container in: drained into the tank
        this.addSlot(takeOnly(3, 35, 53));    // emptied container out
        this.addSlot(validated(4, 125, 17));  // empty container in: filled from the tank
        this.addSlot(takeOnly(5, 125, 53));   // filled container out

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    private Slot validated(int index, int x, int y) {
        return new Slot(this.machine, index, x, y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                FluidTankNTM tank = getTank();
                return tank != null && NtmTankCargo.isItemValid(tank, getContainerSlot(), stack);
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

    public @Nullable CarTank getStock() {
        return stock;
    }

    /** The tank to show / check against: the real one on the server, a synced copy on the client. */
    public @Nullable FluidTankNTM getTank() {
        if (stock == null) {
            return null;
        }
        return stock.getWorld().isClient ? stock.getNtmDisplayTank() : stock.ntm.tank;
    }

    public int getMode() {
        return stock == null ? 0 : stock.getNtmMode();
    }

    /** Button 0 = cycle the mode, like the NTM tank. */
    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == 0 && stock != null) {
            stock.ntm.cycleMode();
            return true;
        }
        return false;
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
            int invStart = NtmTankCargo.SLOTS;
            int invEnd = invStart + 36;
            if (index < invStart) {
                if (!this.moveItemStackTo(stack, invStart, invEnd, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stack, 0, NtmTankCargo.SLOTS, false)) {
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

    /** Lets vanilla menu slots read and write the car's NTM item handler. */
    private static final class HandlerContainer implements Container {
        private final NTMItemHandler handler;

        HandlerContainer(NTMItemHandler handler) {
            this.handler = handler;
        }

        @Override
        public int getContainerSize() {
            return handler.getSlots();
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

        @Override
        public ItemStack getItem(int slot) {
            return handler.getStackInSlot(slot);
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
        public void setItem(int slot, ItemStack stack) {
            handler.setStackInSlot(slot, stack);
        }

        @Override
        public void setChanged() {
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public void clearContent() {
            for (int i = 0; i < handler.getSlots(); i++) {
                handler.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
    }
}
