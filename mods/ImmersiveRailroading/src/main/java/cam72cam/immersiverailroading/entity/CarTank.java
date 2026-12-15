package cam72cam.immersiverailroading.entity;

import java.util.List;

import cam72cam.immersiverailroading.epoch.NtmTankCarMenu;
import cam72cam.immersiverailroading.library.Permissions;
import cam72cam.immersiverailroading.registry.CarTankDefinition;
import cam72cam.immersiverailroading.util.FluidQuantity;
import cam72cam.mod.entity.Player;
import cam72cam.mod.fluid.Fluid;

public class CarTank extends FreightTank {

	/*
	 * EPOCH: tank cars carry HBM's Nuclear Tech fluids only, in an NTM tank with the NTM tank GUI.
	 * The NTM tank itself lives in FreightTank (ntm). Tenders extend this class but keep IR's
	 * normal water tank (see Tender.usesNtmFluids).
	 */
	@Override
	public boolean usesNtmFluids() {
		return true;
	}

	@Override
	public int getInventoryWidth() {
		return 2;
	}

	@Override
	public CarTankDefinition getDefinition() {
		return super.getDefinition(CarTankDefinition.class);
	}

	@Override
	public FluidQuantity getTankCapacity() {
		return this.getDefinition().getTankCapaity(gauge);
	}

	@Override
	public List<Fluid> getFluidFilter() {
		return this.getDefinition().getFluidFilter();
	}

	@Override
	public int getInventorySize() {
		// The NTM tank has its own 6 slots (ntm.items), so no IR bucket slots.
		return usesNtmFluids() ? 0 : super.getInventorySize();
	}

	@Override
	public boolean openGui(Player player) {
		if (!usesNtmFluids()) {
			return super.openGui(player);
		}
		if (player.hasPermission(Permissions.FREIGHT_INVENTORY)) {
			NtmTankCarMenu.open(player.internal, this);
		}
		return true;
	}
}
