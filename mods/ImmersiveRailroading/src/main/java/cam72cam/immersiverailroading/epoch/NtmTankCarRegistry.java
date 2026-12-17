package cam72cam.immersiverailroading.epoch;

import cam72cam.immersiverailroading.ImmersiveRailroading;
import cam72cam.mod.event.CommonEvents;
import net.minecraft.resources.ResourceLocation;

/** EPOCH: registers the NTM tank car menu. The screen is registered by NtmTankCarClient. */
public final class NtmTankCarRegistry {

    private NtmTankCarRegistry() {
    }

    /** Called from ImmersiveRailroading.commonEvent(CONSTRUCT). */
    public static void register() {
        CommonEvents.CONTAINER_REGISTRY.subscribe(helper -> helper.register(
                ResourceLocation.fromNamespaceAndPath(ImmersiveRailroading.MODID, "ntm_tank_car"),
                NtmTankCarMenu.TYPE));
        CommonEvents.CONTAINER_REGISTRY.subscribe(helper -> helper.register(
                ResourceLocation.fromNamespaceAndPath(ImmersiveRailroading.MODID, "locomotive_fuel"),
                LocoFuelMenu.TYPE));
    }
}
