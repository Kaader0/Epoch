package cam72cam.immersiverailroading.entity;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankNTM;

import cam72cam.immersiverailroading.Config.ConfigDebug;
import cam72cam.immersiverailroading.epoch.NtmTankCargo;
import cam72cam.immersiverailroading.inventory.SlotFilter;
import cam72cam.immersiverailroading.library.GuiTypes;
import cam72cam.immersiverailroading.library.Permissions;
import cam72cam.immersiverailroading.util.FluidQuantity;
import cam72cam.mod.entity.Player;
import cam72cam.mod.entity.sync.TagSync;
import cam72cam.mod.fluid.ITank;
import cam72cam.mod.fluid.Fluid;
import cam72cam.mod.fluid.FluidTank;
import cam72cam.mod.item.ItemStack;
import cam72cam.mod.serialization.StrictTagMapper;
import cam72cam.mod.serialization.TagField;
import org.apache.commons.lang3.ArrayUtils;

import java.util.List;

public abstract class FreightTank extends Freight {
	@TagField("tank")
	public FluidTank theTank = new FluidTank(null, 0);

	@TagSync
	@TagField("FLUID_AMOUNT")
	private int fluidAmount = 0;

	@TagSync
	@TagField(value = "FLUID_TYPE", mapper = StrictTagMapper.class)
	private String fluidType = null;

	/*
	 * EPOCH: stock that carries HBM's Nuclear Tech fluids keeps them in an NTM tank (ntm) instead of
	 * theTank, which is then kept at size 0. Used by tank cars (any NTM fluid) and diesel locomotives
	 * (diesel generator fuels). See cam72cam.immersiverailroading.epoch.
	 */
	@TagField("epoch_ntm")
	public NtmTankCargo ntm = new NtmTankCargo();

	// Synced to the client for the GUIs, the HUD readouts and the weight.
	@TagSync
	@TagField("EPOCH_NTM_FILL")
	private int ntmFill = 0;

	@TagSync
	@TagField("EPOCH_NTM_FLUID")
	private String ntmFluid = "";

	@TagSync
	@TagField("EPOCH_NTM_PINNED")
	private boolean ntmPinned = false;

	@TagSync
	@TagField("EPOCH_NTM_MODE")
	private int ntmMode = 0;

	/** EPOCH: true if this stock keeps its fluid in the NTM tank (ntm). */
	public boolean usesNtmFluids() {
		return false;
	}

	/** EPOCH: which NTM fluids the NTM tank may hold. */
	public boolean acceptsNtmFluid(FluidType fluid) {
		return true;
	}

	/** EPOCH: one server tick of the NTM tank's item slots (default: the NTM tank block's 6 slots). */
	protected void tickNtmItems() {
		ntm.tickItems();
	}

	/*
	 * 
	 * Specifications
	 */
	public abstract FluidQuantity getTankCapacity();

	public abstract List<Fluid> getFluidFilter();

	protected int[] getContainerInputSlots() {
		return new int[] { 0 };
	}

	protected int[] getContainertOutputSlots() {
		int[] result = new int[getInventorySize()];
		for (int i = 0; i < getInventorySize(); i++) {
			result[i] = i;
		}

		for (int i : getContainerInputSlots()) {
			result = ArrayUtils.removeElement(result, i);
		}

		return result;
	}

	/*
	 * 
	 * Freight Specification Overrides
	 */
	@Override
	public int getInventorySize() {
		return 2;
	}
	
	public int getLiquidAmount() {
		if (usesNtmFluids()) {
			return getWorld().isServer ? ntm.tank.getFill() : ntmFill;
		}
		return fluidAmount;
	}
	
	public Fluid getLiquid() {
		if (usesNtmFluids()) {
			return null; // NTM fluids are not normal fluids, see getNtmDisplayTank
		}
		if (fluidType == null) {
			return null;
		}
		return Fluid.getFluid(fluidType);
	}
	
	@Override
	protected void initContainerFilter() {
		cargoItems.filter.clear();
		cargoItems.filter.put(0, SlotFilter.FLUID_CONTAINER);
		cargoItems.filter.put(1, SlotFilter.FLUID_CONTAINER);
		cargoItems.defaultFilter = SlotFilter.NONE;
	}
	
	
	/*
	 * 
	 * Server functions
	 * 
	 */
	
	@Override
	public void onAssemble() {
		super.onAssemble();
		this.theTank.setCapacity(this.getTankCapacity().MilliBuckets());
		this.theTank.setFilter(this::getFluidFilter);
		this.theTank.onChanged(this::onTankContentsChanged);
		onTankContentsChanged();
		if (usesNtmFluids()) {
			this.theTank.setCapacity(0);
			this.ntm.setCapacity(getTankCapacity().MilliBuckets());
		}
	}
	
	@Override
	public void onDissassemble() {
		super.onDissassemble();
		this.theTank.setCapacity(0);
		onTankContentsChanged();
		if (usesNtmFluids() && getWorld().isServer) {
			for (int i = 0; i < NtmTankCargo.SLOTS; i++) {
				net.minecraft.world.item.ItemStack stack = ntm.items.getStackInSlot(i);
				if (!stack.isEmpty()) {
					getWorld().dropItem(new ItemStack(stack.copy()), getPosition());
					ntm.items.setStackInSlot(i, net.minecraft.world.item.ItemStack.EMPTY);
				}
			}
		}
	}

	protected void onTankContentsChanged() {
		if (getWorld().isClient) {
			return;
		}
		
		fluidAmount =  theTank.getContents().getAmount();
		if (theTank.getContents().getFluid() == null) {
			fluidType = null;
		} else {
			fluidType = theTank.getContents().getFluid().ident;
		}
	}
	
	/*
	 * EPOCH: NTM tank
	 */

	private void tickNtm() {
		ntm.setCapacity(getTankCapacity().MilliBuckets());
		convertOldFluid();
		tickNtmItems();
		if (ntm.tank.getFill() > 0 && !acceptsNtmFluid(ntm.tank.getFluid())) {
			ntm.tank.resetTank(); // e.g. a fuel this locomotive cannot burn
		}

		FluidTankNTM tank = ntm.tank;
		FluidType fluid = tank.getFluid();
		ntmFill = tank.getFill();
		ntmFluid = fluid == null || fluid == Fluids.NONE ? "" : fluid.getRegistryName();
		ntmPinned = tank.isStrict();
		ntmMode = ntm.mode;
	}

	/** Stock from before Epoch may still hold a normal fluid: move it into the NTM tank once. */
	private void convertOldFluid() {
		net.neoforged.neoforge.fluids.FluidStack old = this.theTank.internal.getFluid();
		if (old.isEmpty()) {
			return;
		}
		if (ntm.tank.getFill() == 0) {
			FluidType type = Fluids.fromVanillaExact(old.getFluid());
			if (type != null && type != Fluids.NONE && acceptsNtmFluid(type)) {
				ntm.tank.fill(type, old.getAmount(), true);
			}
		}
		this.theTank.internal.setFluid(net.neoforged.neoforge.fluids.FluidStack.EMPTY);
	}

	public int getNtmMode() {
		return ntmMode;
	}

	/** Client copy of the NTM tank, rebuilt from the synced values, for the GUIs. */
	public FluidTankNTM getNtmDisplayTank() {
		FluidTankNTM tank = new FluidTankNTM(Fluids.NONE, Math.max(1, getTankCapacity().MilliBuckets()));
		FluidType fluid = Fluids.byRegistryNameExact(ntmFluid);
		if (fluid == null || fluid == Fluids.NONE) {
			return tank;
		}
		if (ntmPinned) {
			tank.setTankTypeByIdentifier(fluid);
		} else {
			tank.setTankType(fluid);
		}
		if (ntmFill > 0) {
			tank.fill(fluid, ntmFill, true);
		}
		return tank;
	}

	public int getServerLiquidAmount() {
		if (usesNtmFluids()) {
			return ntm.tank.getFill();
		}
		return theTank.getContents().getAmount();
	}

	/*
	 * 
	 * Freight Overrides
	 */

	@Override
	public boolean openGui(Player player) {
		if (player.hasPermission(Permissions.FREIGHT_INVENTORY)) {
			GuiTypes.TANK.open(player, this);
		}
		return true;
	}

	@Override
	public void onTick() {
		super.onTick();
		checkInvent();
	}

	protected void checkInvent() {

		if (getWorld().isClient) {
			return;
		}
		
		if (!this.isBuilt()) {
			return;
		}

		if (usesNtmFluids()) {
			tickNtm();
			return;
		}
		
		if (cargoItems.getSlotCount() == 0) {
			return;
		}

		for (int inputSlot : getContainerInputSlots()) {
			ItemStack input = cargoItems.get(inputSlot);

			final ItemStack[] inputCopy = {input.copy()};
			inputCopy[0].setCount(1);
			ITank inputTank = ITank.getTank(inputCopy[0], (ItemStack stack) -> inputCopy[0] = stack);

			if (inputTank == null) {
				continue;
			}

			// This is kind of funky but it works
			// WILL BE CALLED RECUSIVELY from onInventoryChanged
			if (input.getCount() > 0) {
				// First try to drain the container, if we can't do that we try
				// to fill it

				for (Boolean doFill : new Boolean[] { false, true }) {
					boolean success;
					if (doFill) {
						success = theTank.drain(inputTank, theTank.getCapacity(), true) > 0;
					} else {
						success = theTank.fill(inputTank, theTank.getCapacity(), true) > 0;
					}

					if (success) {
						// We were able to drain into the container

						// Can we move it to an output slot?
						ItemStack out = inputCopy[0].copy();
						for (Integer slot : this.getContainertOutputSlots()) {
							if (this.cargoItems.insert(slot, out, true).getCount() == 0) {
								// Move Liquid
								if (doFill) {
									theTank.drain(inputTank, theTank.getCapacity(), false);
								} else {
									theTank.fill(inputTank, theTank.getCapacity(), false);
								}
								if (!ConfigDebug.debugInfiniteLiquids) {
									// Decrease input
									cargoItems.extract(inputSlot, 1, false);
									
									// Increase output
									this.cargoItems.insert(slot, out, false);
									break;
								}
							}
						}
					}
				}
			}
		}
	}

	/*
	 * 
	 * ITank Overrides
	 * 
	 */
	
	@Override
	public double getWeight() {
		double fLoad = super.getWeight();
		if (this.getLiquidAmount() > 0 && this.getLiquid() != null) {
			fLoad += this.getLiquidAmount() * this.getLiquid().getDensity() / Fluid.BUCKET_VOLUME;
		}
		if (usesNtmFluids()) {
			fLoad += this.getLiquidAmount(); // EPOCH: NTM fluids weigh 1 kg per mB, like water
		}
		return fLoad;
	}

	@Override
	public double getMaxWeight() {
		double waterDensity = 1000;
		return super.getMaxWeight() + getTankCapacity().Buckets() * waterDensity;
	}

	public int getPercentLiquidFull() {
		return this.getLiquidAmount() * 100 / this.getTankCapacity().MilliBuckets();
	}
}
