package com.epoch.epochcore.rail;

import javax.annotation.Nullable;

import com.epoch.epochcore.EpochRegistry;
import com.hbm.api.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort.PortDef;
import com.hbm.tileentity.TilePortShapes;

import cam72cam.immersiverailroading.entity.CarTank;
import cam72cam.immersiverailroading.entity.FreightTank;
import cam72cam.immersiverailroading.entity.LocomotiveSteam;
import cam72cam.immersiverailroading.entity.Tender;
import cam72cam.mod.fluid.Fluid;
import cam72cam.mod.fluid.FluidStack;
import cam72cam.mod.math.Vec3d;
import cam72cam.mod.world.World;
import dev.golem.core.data.DataIn;
import dev.golem.core.data.DataOut;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Tank car loading station: an NTM fluid machine (pipes connect on all six sides) with a 16,000 mB buffer
 * that serves an Immersive Railroading car stopped next to it.
 *
 *  - Loading:   NTM pipes -> buffer -> tank car, diesel locomotive (fuel only),
 *               steam locomotive or tender (water only)
 *  - Unloading: tank car -> buffer -> NTM pipes (locomotives and tenders are never unloaded)
 *
 * A tank car's mode button decides what a station may do with it:
 *   receive = only loaded, both = loaded and unloaded, send = only unloaded, off = ignored.
 */
public class TankCarStationBlockEntity extends TileEntityLoadedBase implements IFluidStandardTransceiverMK2 {

    public static final int CAPACITY = 16_000;
    /** mB moved per tick. */
    public static final int RATE = 500;
    /** The car is looked for and served every this many ticks (RATE * INTERVAL mB each time). */
    private static final int INTERVAL = 5;
    /** How far from the block a tank car may be (in blocks, sideways and up). */
    private static final double REACH = 2.0;
    private static final double MAX_SPEED_KMH = 1.0;

    // NTM tank car modes (see cam72cam.immersiverailroading.epoch.NtmTankCargo).
    private static final int CAR_RECEIVE = 0;
    private static final int CAR_SEND = 2;
    private static final int CAR_OFF = 3;

    public final FluidTankNTM tank = new FluidTankNTM(Fluids.NONE, CAPACITY);
    private final FluidTankNTM[] tanks = {tank};
    private PortDef[] ports;
    private int timer = 0;

    public TankCarStationBlockEntity(BlockPos pos, BlockState state) {
        super(EpochRegistry.TANK_CAR_STATION_BE.get(), pos, state);
    }

    public boolean isUnloading() {
        return getBlockState().getValue(TankCarStationBlock.UNLOADING);
    }

    private PortDef[] getPorts() {
        if (ports == null) {
            ports = TilePortShapes.around(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ());
        }
        return ports;
    }

    public void serverTick() {
        setupFluidPorts(getPorts());
        updatePortFIFO();

        if (++timer >= INTERVAL) {
            timer = 0;
            FreightTank car = findCar();
            if (car != null && exchange(car)) {
                setChanged();
            }
        }
    }

    // ------------------------------------------------------------------ tank car

    /** Tank cars, diesel locomotives (NTM tank), steam locomotives and tenders (water tank). */
    private static boolean isServed(FreightTank stock) {
        return stock.usesNtmFluids() || stock instanceof LocomotiveSteam || stock instanceof Tender;
    }

    private @Nullable FreightTank findCar() {
        World world = World.get(level);
        Vec3d center = new Vec3d(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5);
        Vec3d min = new Vec3d(worldPosition.getX() - REACH, worldPosition.getY() - 1, worldPosition.getZ() - REACH);
        Vec3d max = new Vec3d(worldPosition.getX() + 1 + REACH, worldPosition.getY() + 1 + REACH, worldPosition.getZ() + 1 + REACH);

        for (FreightTank car : world.getEntities((FreightTank c) -> c.getPosition().distanceTo(center) < 64, FreightTank.class)) {
            if (!isServed(car) || !car.isBuilt()) {
                continue;
            }
            if (Math.abs(car.getCurrentSpeed().metric()) > MAX_SPEED_KMH) {
                continue;
            }
            if (car.getBounds().intersects(min, max)) {
                return car;
            }
        }
        return null;
    }

    /** Moves fluid between the buffer and the car. Returns true if anything moved. */
    private boolean exchange(FreightTank car) {
        boolean tankCar = car instanceof CarTank && car.usesNtmFluids();
        int carMode = car.ntm.mode;
        FluidTankNTM carTank = car.ntm.tank;
        int amount = RATE * INTERVAL;

        if (!isUnloading()) {
            // Loading: buffer -> car. A tank car must accept loading.
            if (tankCar && (carMode == CAR_SEND || carMode == CAR_OFF)) {
                return false;
            }
            if (!car.usesNtmFluids()) {
                return loadWater(car, amount);
            }
            // An empty station takes the car's fluid so the pipes know what to send.
            adoptFluid(carTank.getFluid());
            if (tank.getFill() == 0 || !car.acceptsNtmFluid(tank.getFluid())) {
                return false; // e.g. a fluid a diesel locomotive cannot burn
            }
            int moved = carTank.fill(tank.getFluid(), Math.min(amount, tank.getFill()), true);
            if (moved > 0) {
                tank.setFill(tank.getFill() - moved);
            }
            return moved > 0;
        } else {
            // Unloading: only tank cars, and the car must accept unloading.
            if (!tankCar || carMode == CAR_RECEIVE || carMode == CAR_OFF || carTank.getFill() == 0) {
                return false;
            }
            FluidType fluid = carTank.getFluid();
            adoptFluid(fluid);
            int moved = tank.fill(fluid, Math.min(amount, carTank.getFill()), true);
            if (moved > 0) {
                carTank.setFill(carTank.getFill() - moved);
            }
            return moved > 0;
        }
    }

    /** Steam locomotives and tenders keep IR's water tank: NTM water goes straight into it. */
    private boolean loadWater(FreightTank car, int amount) {
        adoptFluid(Fluids.WATER);
        if (tank.getFluid() != Fluids.WATER || tank.getFill() == 0) {
            return false;
        }
        int moved = car.theTank.fill(new FluidStack(Fluid.WATER, Math.min(amount, tank.getFill())), false);
        if (moved > 0) {
            tank.setFill(tank.getFill() - moved);
        }
        return moved > 0;
    }

    /** While the buffer is empty it switches to the given fluid (this also updates the connected pipes). */
    private void adoptFluid(@Nullable FluidType fluid) {
        if (fluid == null || fluid == Fluids.NONE || tank.getFill() > 0 || tank.getFluid() == fluid) {
            return;
        }
        tank.setTankTypeByIdentifier(fluid);
        setChanged();
    }

    /** Sets the buffer's fluid by hand (fluid identifier). Only while it is empty. */
    public boolean setFluid(FluidType fluid) {
        if (tank.getFill() > 0) {
            return false;
        }
        tank.setTankTypeByIdentifier(fluid);
        setChanged();
        return true;
    }

    public Component status() {
        FluidType fluid = tank.getFluid();
        Component fluidName = fluid == null || fluid == Fluids.NONE ? Component.literal("none") : fluid.getDisplayName();
        return Component.literal((isUnloading() ? "Unloading" : "Loading") + " | ")
                .append(fluidName)
                .append(Component.literal(" | " + tank.getFill() + " / " + tank.getMaxFill() + " mB"));
    }

    // ------------------------------------------------------------------ NTM fluid network

    @Override
    public FluidTankNTM[] getAllTanks() {
        return tanks;
    }

    @Override
    public FluidTankNTM[] getSendingTanks() {
        return tanks;
    }

    @Override
    public FluidTankNTM[] getReceivingTanks() {
        return tanks;
    }

    /** Loading: takes fluid from the pipes. Unloading: takes nothing. */
    @Override
    public long getDemand(FluidType type, int pressure) {
        if (isUnloading() || tank.getPressure() != pressure) {
            return 0;
        }
        return tank.accepts(type) ? tank.getMaxFill() - tank.getFill() : 0;
    }

    /** Unloading: gives fluid to the pipes. Loading: gives nothing. */
    @Override
    public long getFluidAvailable(FluidType type, int pressure) {
        if (!isUnloading() || tank.getPressure() != pressure) {
            return 0;
        }
        return tank.provides(type) ? tank.getFill() : 0;
    }

    // ------------------------------------------------------------------ saving

    @Override
    protected void saveData(DataOut output) {
        super.saveData(output);
        tank.writeToNBT(output, "tank");
    }

    @Override
    protected void loadData(DataIn input) {
        super.loadData(input);
        tank.readFromNBT(input, "tank");
    }
}
