package cam72cam.immersiverailroading.epoch;

import cam72cam.mod.event.ClientEvents;

/** EPOCH: client only. Registers the NTM tank car screen. */
public final class NtmTankCarClient {

    private NtmTankCarClient() {
    }

    /** Called from ImmersiveRailroading.clientEvent(CONSTRUCT). */
    public static void register() {
        ClientEvents.MENU_SCREENS_REGISTER.subscribe(event -> event.register(NtmTankCarMenu.TYPE, NtmTankCarScreen::new));
        ClientEvents.MENU_SCREENS_REGISTER.subscribe(event -> event.register(LocoFuelMenu.TYPE, LocoFuelScreen::new));
    }
}
