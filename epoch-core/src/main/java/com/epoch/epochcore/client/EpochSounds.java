package com.epoch.epochcore.client;

import com.epoch.epochcore.EpochRegistry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;

/** Sounds of the Epoch menus (EpochScreen, SkillTreeScreen). Only for Epoch Core's own GUI buttons. */
public final class EpochSounds {

    private EpochSounds() {
    }

    /** The mouse moves onto a button. */
    public static void hover() {
        play(EpochRegistry.GUI_HOVER.get());
    }

    /** A button is clicked (page turn). */
    public static void click() {
        play(EpochRegistry.GUI_CLICK.get());
    }

    private static void play(SoundEvent sound) {
        // forUI: not positional, follows the "Master" volume like Minecraft's own button clicks.
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.0F));
    }
}
