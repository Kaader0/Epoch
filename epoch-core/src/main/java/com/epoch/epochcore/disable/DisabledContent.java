package com.epoch.epochcore.disable;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.epoch.epochcore.EpochCore;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.CommandEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Create features that Epoch removes.
 *
 * Their recipes, worldgen and advancements are switched off by the built-in data pack
 * resources/packs/create_removals (see EpochDataPacks). The items and blocks stay registered so old worlds and
 * inventories still load, but this class makes them inert:
 *  - they cannot be used (right click) or placed,
 *  - placed blocks from old worlds cannot be opened or configured (they can still be broken),
 *  - disabled armour is taken off and put back in the inventory,
 *  - the Extendo Grip gives no extra reach,
 *  - commands that name them (/give, /setblock, /fill, /item ...) are refused,
 *  - they are hidden from the creative menu (see DisabledCreativeTabs).
 *
 * To disable another item or block, add its id to IDS.
 */
@EventBusSubscriber(modid = EpochCore.MODID)
public final class DisabledContent {

    public static final Set<ResourceLocation> IDS = Set.of(
            // Items and equipment
            create("schematicannon"),
            create("potato_cannon"),
            create("extendo_grip"),
            create("wand_of_symmetry"),
            create("tree_fertilizer"),
            create("cardboard_helmet"),
            create("cardboard_chestplate"),
            create("cardboard_leggings"),
            create("cardboard_boots"),
            create("cardboard_sword"),
            create("cardboard"),
            create("cardboard_block"),
            create("bound_cardboard_block"),
            create("experience_nugget"),
            create("experience_block"),
            create("netherite_backtank"),
            create("netherite_diving_helmet"),
            create("netherite_diving_boots"),
            // Machinery
            create("hose_pulley"),
            create("mechanical_drill"),
            create("mechanical_harvester"),
            create("mechanical_plough"),
            create("deployer"),
            create("mechanical_crafter"),
            create("super_glue"),
            create("mechanical_bearing"),
            create("redstone_link"),
            create("rope_pulley"),
            create("elevator_pulley"),
            create("portable_storage_interface")
    );

    // Extendo Grip reach bonuses (ids from Create's ExtendoGripItem).
    private static final ResourceLocation EXTENDO_RANGE = create("single_range_attribute_modifier");
    private static final ResourceLocation EXTENDO_DUAL_RANGE = create("double_range_attribute_modifier");

    // Matches any disabled id written out in full inside a command, e.g. "create:deployer".
    private static final Pattern IDS_IN_COMMAND = Pattern.compile(
            "(?<![a-z0-9_.:/-])(" + IDS.stream()
                    .map(ResourceLocation::toString)
                    .sorted((a, b) -> b.length() - a.length())
                    .map(Pattern::quote)
                    .collect(Collectors.joining("|")) + ")(?![a-z0-9_./-])");

    private static final Component DISABLED_MESSAGE =
            Component.literal("This is disabled in Epoch.");

    private DisabledContent() {
    }

    private static ResourceLocation create(String path) {
        return ResourceLocation.fromNamespaceAndPath("create", path);
    }

    public static boolean isDisabled(ItemStack stack) {
        return !stack.isEmpty() && IDS.contains(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    public static boolean isDisabled(BlockState state) {
        return IDS.contains(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
    }

    private static void tell(Player player) {
        if (!player.level().isClientSide()) {
            player.displayClientMessage(DISABLED_MESSAGE, true);
        }
    }

    // ------------------------------------------------------------------ using items

    /** Right click in the air: potato cannon, wand, experience nugget, armour, ... */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (isDisabled(event.getItemStack())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
            tell(event.getEntity());
        }
    }

    /** Right click on a block: placing disabled blocks, tree fertilizer, opening old machines. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (isDisabled(event.getItemStack())) {
            // Stops Item#useOn, so the block is not placed and the item does nothing.
            event.setUseItem(TriState.FALSE);
            tell(event.getEntity());
        }
        if (isDisabled(event.getLevel().getBlockState(event.getPos()))) {
            // A disabled block left in an old world: no GUI, no configuring.
            // Wrenching and breaking it still work so players can remove it.
            event.setUseBlock(TriState.FALSE);
        }
    }

    /** Using a disabled item on an entity (e.g. potato cannon, glue). */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (isDisabled(event.getItemStack())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
        }
    }

    /** Hitting with a disabled weapon (cardboard sword). */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onAttack(AttackEntityEvent event) {
        if (isDisabled(event.getEntity().getMainHandItem())) {
            event.setCanceled(true);
            tell(event.getEntity());
        }
    }

    /** Last line of defence: any other way a player places a disabled block. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (isDisabled(event.getPlacedBlock())) {
            event.setCanceled(true);
            if (event.getEntity() instanceof Player player) {
                tell(player);
            }
        }
    }

    // ------------------------------------------------------------------ passive effects

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();

        // Extendo Grip: Create adds the reach bonus while it is held; take it away again.
        AttributeInstance reach = player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
        if (reach != null) {
            reach.removeModifier(EXTENDO_RANGE);
            reach.removeModifier(EXTENDO_DUAL_RANGE);
        }

        // Disabled armour (cardboard, netherite backtank and diving gear) cannot be worn.
        if (player.level().isClientSide() || player.tickCount % 10 != 0) {
            return;
        }
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (!slot.isArmor()) {
                continue;
            }
            ItemStack worn = player.getItemBySlot(slot);
            if (isDisabled(worn)) {
                player.setItemSlot(slot, ItemStack.EMPTY);
                if (!player.getInventory().add(worn)) {
                    player.drop(worn, false);
                }
                tell(player);
            }
        }
    }

    // ------------------------------------------------------------------ commands

    /** Refuses /give, /setblock, /fill, /item, /summon ... when they name a disabled id. */
    @SubscribeEvent
    public static void onCommand(CommandEvent event) {
        String input = event.getParseResults().getReader().getString();
        Matcher matcher = IDS_IN_COMMAND.matcher(input);
        if (matcher.find()) {
            event.setCanceled(true);
            event.getParseResults().getContext().getSource().sendFailure(
                    Component.literal(matcher.group(1) + " is disabled in Epoch."));
        }
    }
}
