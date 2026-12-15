package cam72cam.immersiverailroading.entity;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.machine.IItemFluidId;
import com.hbm.tileentity.machine.MachineFluidContainerIO;
import com.hbm.tileentity.machine.TileEntityMachineDiesel;

import cam72cam.immersiverailroading.Config;
import cam72cam.immersiverailroading.epoch.LocoFuelMenu;
import cam72cam.immersiverailroading.library.GuiTypes;
import cam72cam.immersiverailroading.library.KeyTypes;
import cam72cam.immersiverailroading.library.ModelComponentType;
import cam72cam.immersiverailroading.library.Permissions;
import cam72cam.immersiverailroading.model.part.Control;
import cam72cam.immersiverailroading.registry.LocomotiveDieselDefinition;
import cam72cam.immersiverailroading.util.BurnUtil;
import cam72cam.immersiverailroading.util.FluidQuantity;
import cam72cam.immersiverailroading.util.Speed;
import cam72cam.mod.entity.Player;
import cam72cam.mod.entity.sync.TagSync;
import cam72cam.mod.fluid.Fluid;
import cam72cam.mod.fluid.FluidStack;
import cam72cam.mod.serialization.TagField;

import java.util.*;

public class LocomotiveDiesel extends Locomotive {

	private float relativeRPM;
	private float internalBurn = 0;
	private int turnOnOffDelay = 0;

	@TagSync
	@TagField("ENGINE_TEMPERATURE")
	private float engineTemperature;

	@TagSync
	@TagField("TURNED_ON")
	private boolean turnedOn = false;

	@TagSync
	@TagField("ENGINE_OVERHEATED")
	private boolean engineOverheated = false;

	private int throttleCooldown;
	private int reverserCooldown;

	public LocomotiveDiesel() {
		engineTemperature = ambientTemperature();
	}

	@Override
	public int getInventoryWidth() {
		return getDefinition().isCabCar() ? 0 : 2;
	}

	public float getEngineTemperature() {
		return engineTemperature;
	}
	
	private void setEngineTemperature(float temp) {
		engineTemperature = temp;
	}
	
	public void setTurnedOn(boolean value) {
		if (getEmergency() && value) {
			return;
		}
		turnedOn = value;
		setControlPositions(ModelComponentType.ENGINE_START_X, turnedOn ? 1 : 0);
	}
	
	public boolean isTurnedOn() {
		return turnedOn;
	}
	
	public void setEngineOverheated(boolean value) {
		engineOverheated = value;
	}
	
	public boolean isEngineOverheated() {
		return engineOverheated && Config.ConfigBalance.canDieselEnginesOverheat;
	}
	
	public boolean isRunning() {
		if (!Config.isFuelRequired(gauge)) {
			return isTurnedOn();
		}
		return isTurnedOn() && !isEngineOverheated() && this.getLiquidAmount() > 0;
	}
	
	@Override
	public LocomotiveDieselDefinition getDefinition() {
		return super.getDefinition(LocomotiveDieselDefinition.class);
	}
	
	@Override
	public boolean openGui(Player player) {
		if (!getDefinition().isCabCar() && player.hasPermission(Permissions.LOCOMOTIVE_CONTROL)) {
			// EPOCH: NTM-style fuel GUI (fuel container + fluid identifier + tank)
			LocoFuelMenu.open(player.internal, this);
			return true;
		}
		return false;
	}

	/*
	 * EPOCH: diesel locomotives burn HBM's Nuclear Tech fuels, the same ones the NTM diesel generator burns.
	 * Slots (ntm.items): 0/1 fluid identifier in/out, 2/3 full fuel container in / empty out.
	 */
	@Override
	public boolean usesNtmFluids() {
		return true;
	}

	@Override
	public boolean acceptsNtmFluid(FluidType fluid) {
		return fluid != null && TileEntityMachineDiesel.getHEFromFuel(fluid) > 0;
	}

	@Override
	public int getInventorySize() {
		return 0; // the fuel slots are in ntm.items
	}

	@Override
	protected void tickNtmItems() {
		// Identifier: only accepted if it names a fuel.
		net.minecraft.world.item.ItemStack id = ntm.items.getStackInSlot(0);
		if (id.getItem() instanceof IItemFluidId identifier
				&& acceptsNtmFluid(identifier.getType(null, 0, 0, 0, id))) {
			ntm.tank.setType(ntm.items, 0, 1);
		}
		// Container: an empty tank takes the container's fluid, but only if it is a fuel.
		if (ntm.tank.getFill() == 0 && !ntm.tank.isStrict()) {
			MachineFluidContainerIO.identify(ntm.tank, ntm.items, 2);
			if (!acceptsNtmFluid(ntm.tank.getFluid())) {
				ntm.tank.resetTank();
			}
		}
		if (acceptsNtmFluid(ntm.tank.getFluid())) {
			MachineFluidContainerIO.load(ntm.tank, ntm.items, 2, 3);
		}
	}

	/** Burn value of the NTM fuel in the tank, on IR's scale: NTM diesel = 200 (IR's diesel value). */
	private float ntmBurnTime() {
		long fuel = TileEntityMachineDiesel.getHEFromFuel(ntm.tank.getFluid());
		long diesel = TileEntityMachineDiesel.getHEFromFuel(Fluids.DIESEL);
		if (fuel <= 0) {
			return 0;
		}
		return diesel <= 0 ? 200 : 200f * fuel / diesel;
	}

	/*
	 * Sets the throttle or brake on all connected diesel locomotives if the throttle or brake has been changed
	 */
	@Override
	public void handleKeyPress(Player source, KeyTypes key, boolean disableIndependentThrottle) {
		switch(key) {
			case START_STOP_ENGINE:
				if (turnOnOffDelay == 0) {
					turnOnOffDelay = 10;
					setTurnedOn(!isTurnedOn());
				}
				break;
			case REVERSER_UP:
			case REVERSER_ZERO:
			case REVERSER_DOWN:
				if (this.reverserCooldown > 0) {
					return;
				}
				reverserCooldown = 3;
				super.handleKeyPress(source, key, disableIndependentThrottle);
				break;
			case THROTTLE_UP:
			case THROTTLE_ZERO:
			case THROTTLE_DOWN:
				if (this.throttleCooldown > 0) {
					return;
				}
				throttleCooldown = 2;
				super.handleKeyPress(source, key, disableIndependentThrottle);
				break;
			default:
				super.handleKeyPress(source, key, disableIndependentThrottle);
		}
	}

	@Override
	public float getThrottleDelta() {
		return 1F / this.getDefinition().getThrottleNotches();
	}

	@Override
	public boolean providesElectricalPower() {
		return this.isRunning();
	}

    @Override
	protected float getReverserDelta() {
		return 0.51f;
	}

	@Override
	public void setThrottle(float newThrottle) {
		int targetNotch = Math.round(newThrottle / getThrottleDelta());
		//issue #1526: when dragging or control with augment throttle glitches
		super.setThrottle(targetNotch * getThrottleDelta());
	}

	@Override
	public void setReverser(float newReverser) {
		super.setReverser(Math.round(newReverser));

	}

	@Override
	public double getAppliedTractiveEffort(Speed speed) {
		if (isRunning() && (getEngineTemperature() > 75 || !Config.isFuelRequired(gauge))) {
			double maxPower_W = this.getDefinition().getWatt(gauge);
			double efficiency = 0.82; // Similar to a *lot* of imperial references
			double speed_M_S = (Math.abs(speed.metric())/3.6);
			double maxPowerAtSpeed = maxPower_W * efficiency / Math.max(0.001, speed_M_S);
			double applied = maxPowerAtSpeed * relativeRPM * getReverser();
			if (getDefinition().hasDynamicTractionControl) {
				double max = getStaticTractiveEffort(speed);
				if (Math.abs(applied) > max) {
					return Math.copySign(max, applied) * 0.95;
				}

			}
			return applied;
		}
		return 0;
	}

	@Override
	public void onTick() {
		super.onTick();

		if (turnOnOffDelay > 0) {
			turnOnOffDelay -= 1;
		}

		float absThrottle = Math.abs(this.getThrottle());
		if (this.relativeRPM > absThrottle) {
			this.relativeRPM -= Math.min(0.01f, this.relativeRPM - absThrottle);
		} else if (this.relativeRPM < absThrottle) {
			this.relativeRPM += Math.min(0.01f, absThrottle - this.relativeRPM);
		}
		if (getWorld().isClient) {
			return;
		}

		OptionalDouble control = this.getDefinition().getModel().getControls().stream()
		                             .filter(x -> x.part.type == ModelComponentType.HORN_CONTROL_X)
		                             .mapToDouble(this::getControlPosition)
		                             .max();
		if (control.isPresent() && control.getAsDouble() > 0) {
			this.setHorn(10, hornPlayer);
		}

		float engineTemperature = getEngineTemperature();
		float heatUpSpeed = 0.0029167f * Config.ConfigBalance.dieselLocoHeatTimeScale / 1.7f;
		float ambientDelta = engineTemperature - ambientTemperature();
		float coolDownSpeed = heatUpSpeed * Math.copySign((float)Math.pow(ambientDelta / 130, 2), ambientDelta);

		if (throttleCooldown > 0) {
			throttleCooldown--;
		}

		if (reverserCooldown > 0) {
			reverserCooldown--;
		}

		engineTemperature -= coolDownSpeed;
		
		if (this.getLiquidAmount() > 0 && isRunning()) {
			float consumption = Math.abs(getThrottle()) + 0.05f;
			float burnTime;
			if (usesNtmFluids()) {
				burnTime = ntmBurnTime(); // EPOCH
			} else {
				burnTime = getDefinition().getOverriddenFuels().getOrDefault(this.getLiquid(), 0);
				if (burnTime == 0) {
					burnTime = BurnUtil.getBurnTime(this.getLiquid());
				}
			}
			if (burnTime == 0) {
				burnTime = 200;
			}
			burnTime *= getDefinition().getFuelEfficiency()/100f;
			burnTime *= (Config.ConfigBalance.locoDieselFuelEfficiency / 100f);
			burnTime *= 10; // This is a workaround for the 10x tank size bug that existed for a long time and was tuned to

			while (internalBurn < 0 && this.getLiquidAmount() > 0) {
				internalBurn += burnTime;
				if (usesNtmFluids()) {
					ntm.tank.setFill(Math.max(0, ntm.tank.getFill() - 1)); // EPOCH
				} else {
					theTank.drain(new FluidStack(theTank.getContents().getFluid(), 1), false);
				}
			}
			
			consumption *= 100;
			consumption *= gauge.scale();
			
			internalBurn -= consumption;
			
			engineTemperature += heatUpSpeed * (Math.abs(getThrottle()) + 0.2f);
			
			if (engineTemperature > 150) {
				engineTemperature = 150;
				setEngineOverheated(true);
			}
		}
		
		if (engineTemperature < 100 && isEngineOverheated()) {
			setEngineOverheated(false);
		}

		setEngineTemperature(engineTemperature);
	}

	@Override
	public List<Fluid> getFluidFilter() {
		Set<Fluid> set = getDefinition().getOverriddenFuels().keySet();
		return set.isEmpty() ? BurnUtil.burnableFluids() : new ArrayList<>(set);
	}

	@Override
	public FluidQuantity getTankCapacity() {
		return this.getDefinition().getFuelCapacity(gauge);
	}
	
	@Override
	public void onDissassemble() {
		super.onDissassemble();
		setEngineTemperature(ambientTemperature());
		setEngineOverheated(false);
		setTurnedOn(false);
	}

	public float getRelativeRPM() {
		return relativeRPM;
	}

	@Override
	public void onDragRelease(Control<?> component) {
		super.onDragRelease(component);
		if (component.part.type == ModelComponentType.ENGINE_START_X) {
			setTurnedOn(getDefinition().getModel().getControls().stream()
					.filter(c -> c.part.type == ModelComponentType.ENGINE_START_X)
					.allMatch(c -> getControlPosition(c) == 1));
		}
		if (component.part.type == ModelComponentType.REVERSER_X) {
			// Make sure reverser is sync'd
			setControlPositions(ModelComponentType.REVERSER_X, getReverser()/-2 + 0.5f);
		}
	}
	
	@Override
	public void setEmergency(boolean emergency) {
		super.setEmergency(emergency);
		if (emergency) {
			setTurnedOn(false);
		}
	}
}