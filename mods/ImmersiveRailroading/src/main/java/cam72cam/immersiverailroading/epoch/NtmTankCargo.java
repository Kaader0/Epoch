package cam72cam.immersiverailroading.epoch;

import com.hbm.inventory.NTMItemHandler;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.items.machine.IItemFluidId;
import com.hbm.tileentity.machine.MachineFluidContainerIO;
import com.hbm.tileentity.machine.TileEntityMachineFluidTank;

import cam72cam.mod.serialization.TagCompound;
import cam72cam.mod.serialization.TagField;
import cam72cam.mod.serialization.TagMapped;
import cam72cam.mod.serialization.TagMapper;
import net.minecraft.world.item.ItemStack;

/**
 * EPOCH: the cargo of a tank car. It is the same thing as HBM's Nuclear Tech fluid tank block
 * (TileEntityMachineFluidTank): one NTM tank, the same 6 slots and the same mode button.
 *
 * Slots, exactly like the NTM tank:
 *   0 / 1  fluid identifier in / out (sets the tank's fluid)
 *   2 / 3  full container in / emptied container out (fills the tank)
 *   4 / 5  empty container in / filled container out (empties the tank)
 *
 * Only NTM fluids exist in this tank, so a tank car can only carry NTM fluids.
 */
@TagMapped(NtmTankCargo.Mapper.class)
public class NtmTankCargo {

    public static final int SLOTS = 6;
    /** 0 = receive, 1 = both, 2 = send, 3 = off (the NTM tank's modes). */
    public static final int MODES = 4;

    public FluidTankNTM tank;
    public final NTMItemHandler items = new NTMItemHandler(SLOTS);
    public int mode = 0;

    public NtmTankCargo() {
        this.tank = new FluidTankNTM(Fluids.NONE, 0);
    }

    /** Follows the car's capacity (it depends on the car and its gauge). */
    public void setCapacity(int milliBuckets) {
        if (tank.getMaxFill() != milliBuckets) {
            tank.changeTankSize(milliBuckets);
        }
    }

    public void cycleMode() {
        mode = (mode + 1) % MODES;
    }

    /** One server tick of the NTM tank block's item handling (TileEntityMachineFluidTank.serverTick). */
    public void tickItems() {
        tank.setType(items, 0, 1);
        MachineFluidContainerIO.identify(tank, items, 2);
        MachineFluidContainerIO.load(tank, items, 2, 3);
        MachineFluidContainerIO.unload(tank, items, 4, 5);
    }

    /** Which items a player may put in each slot, same rules as TileEntityMachineFluidTank. */
    public static boolean isItemValid(FluidTankNTM tank, int slot, ItemStack stack) {
        return switch (slot) {
            case 0 -> stack.getItem() instanceof IItemFluidId;
            case 2 -> TileEntityMachineFluidTank.isDrainable(tank, stack);
            case 4 -> TileEntityMachineFluidTank.isFillable(tank, stack);
            default -> false; // 1, 3, 5 are outputs
        };
    }

    // ------------------------------------------------------------------ saving

    private TagCompound save() {
        TagCompound out = new TagCompound();
        tank.writeCarried(out.internal, "tank");
        out.setInteger("mode", mode);
        for (int i = 0; i < SLOTS; i++) {
            ItemStack stack = items.getStackInSlot(i);
            if (!stack.isEmpty()) {
                out.set("item" + i, new cam72cam.mod.item.ItemStack(stack).toTag());
            }
        }
        return out;
    }

    private static NtmTankCargo load(TagCompound in) {
        NtmTankCargo cargo = new NtmTankCargo();
        // The tank clamps its fill to its size, so create it with the saved size first.
        Integer max = in.getInteger("tank_max");
        cargo.tank = new FluidTankNTM(Fluids.NONE, max == null ? 0 : max);
        try {
            cargo.tank.readCarried(in.internal, "tank");
        } catch (RuntimeException e) {
            // Unknown or mismatched fluid (e.g. a fluid that no longer exists): start empty.
            cargo.tank = new FluidTankNTM(Fluids.NONE, max == null ? 0 : max);
        }
        Integer mode = in.getInteger("mode");
        cargo.mode = mode == null ? 0 : Math.floorMod(mode, MODES);
        for (int i = 0; i < SLOTS; i++) {
            if (in.hasKey("item" + i)) {
                cargo.items.setStackInSlot(i, new cam72cam.mod.item.ItemStack(in.get("item" + i)).internal());
            }
        }
        return cargo;
    }

    public static class Mapper implements TagMapper<NtmTankCargo> {
        @Override
        public TagAccessor<NtmTankCargo> apply(Class<NtmTankCargo> type, String fieldName, TagField tag) {
            return new TagAccessor<>(
                    (data, cargo) -> data.set(fieldName, (cargo == null ? new NtmTankCargo() : cargo).save()),
                    data -> data.hasKey(fieldName) ? load(data.get(fieldName)) : new NtmTankCargo());
        }
    }
}
