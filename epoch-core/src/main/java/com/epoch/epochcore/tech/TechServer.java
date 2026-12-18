package com.epoch.epochcore.tech;

import com.epoch.epochcore.EpochCore;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Server side of the tech trees: nation research each second, syncing, the /nation commands. */
@EventBusSubscriber(modid = EpochCore.MODID)
public final class TechServer {

    private TechServer() {}

    /** Mod bus, added in EpochCore. */
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1");
        r.playToClient(TechSync.TYPE, TechSync.CODEC, (sync, ctx) -> TechSync.client = sync);
        r.playToServer(TechSync.Start.TYPE, TechSync.Start.CODEC, (start, ctx) -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            EpochData data = EpochData.get(player.server);
            String error = data.start(player.getUUID(), start.tech());
            if (error != null) player.displayClientMessage(Component.literal(error).withStyle(ChatFormatting.RED), true);
            syncNation(player.server, player.getUUID());
        });
    }

    /** Adds intelligence for work the player did (TFC anvil, ...). Server side only. */
    public static void addIntel(ServerPlayer player, double amount) {
        EpochData.get(player.server).addIntel(player.getUUID(), amount);
    }

    @SubscribeEvent
    static void onTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 20 != 0) return;
        EpochData data = EpochData.get(server);
        for (String done : data.tickSecond()) {
            String[] parts = done.split(":", 2);
            EpochData.Nation n = data.nations.get(parts[0].toLowerCase());
            Component msg = Component.literal("Your nation finished researching " + Tech.ALL.get(parts[1]).name() + ".")
                    .withStyle(ChatFormatting.GOLD);
            for (UUID m : n.members) {
                ServerPlayer p = server.getPlayerList().getPlayer(m);
                if (p != null) p.sendSystemMessage(msg);
            }
        }
        for (ServerPlayer p : server.getPlayerList().getPlayers()) sync(p);
    }

    @SubscribeEvent
    static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) sync(p);
    }

    static void sync(ServerPlayer player) {
        EpochData data = EpochData.get(player.server);
        EpochData.PlayerInfo info = data.player(player.getUUID());
        EpochData.Nation n = data.nationOf(player.getUUID());
        PacketDistributor.sendToPlayer(player, n == null
                ? new TechSync(info.intel, List.copyOf(info.techs), "", 0, List.of(), "", 0)
                : new TechSync(info.intel, List.copyOf(info.techs), n.name, data.rate(n), List.copyOf(n.techs),
                        n.researching, n.progress));
    }

    /** Syncs a player and, if they have a nation, every online member (the research is shared). */
    private static void syncNation(MinecraftServer server, UUID id) {
        EpochData.Nation n = EpochData.get(server).nationOf(id);
        for (UUID m : n == null ? List.of(id) : n.members) {
            ServerPlayer p = server.getPlayerList().getPlayer(m);
            if (p != null) sync(p);
        }
    }

    // ------------------------------------------------------------------ commands

    @SubscribeEvent
    static void onCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> d = event.getDispatcher();
        // ponytail: open nations (anyone can join) until the settlement marker, invites and the tribe -> nation
        // progression of the design doc replace /nation create.
        d.register(Commands.literal("nation")
                .then(Commands.literal("create").then(Commands.argument("name", StringArgumentType.word())
                        .executes(c -> create(c, StringArgumentType.getString(c, "name")))))
                .then(Commands.literal("join").then(Commands.argument("name", StringArgumentType.word())
                        .suggests((c, b) -> {
                            EpochData.get(c.getSource().getServer()).nations.values().forEach(n -> b.suggest(n.name));
                            return b.buildFuture();
                        })
                        .executes(c -> join(c, StringArgumentType.getString(c, "name")))))
                .then(Commands.literal("leave").executes(TechServer::leave))
                .then(Commands.literal("info").executes(TechServer::info)));
        // Testing: /epoch intel <amount> gives yourself intelligence.
        d.register(Commands.literal("epoch").requires(s -> s.hasPermission(2))
                .then(Commands.literal("intel").then(Commands.argument("amount", DoubleArgumentType.doubleArg())
                        .executes(c -> {
                            ServerPlayer p = c.getSource().getPlayerOrException();
                            EpochData data = EpochData.get(p.server);
                            data.player(p.getUUID()).intel += DoubleArgumentType.getDouble(c, "amount");
                            data.setDirty();
                            syncNation(p.server, p.getUUID());
                            return 1;
                        }))));
    }

    private static int create(CommandContext<CommandSourceStack> c, String name) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        EpochData data = EpochData.get(p.server);
        if (data.nationOf(p.getUUID()) != null) return fail(c, "You are already in a nation. /nation leave first.");
        if (data.nations.containsKey(name.toLowerCase())) return fail(c, "A nation named " + name + " already exists.");
        data.createNation(name);
        return join(c, name);
    }

    private static int join(CommandContext<CommandSourceStack> c, String name) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        EpochData data = EpochData.get(p.server);
        EpochData.Nation n = data.nations.get(name.toLowerCase());
        if (n == null) return fail(c, "No nation named " + name + ".");
        if (data.nationOf(p.getUUID()) != null) return fail(c, "You are already in a nation. /nation leave first.");
        n.members.add(p.getUUID());
        data.player(p.getUUID()).nation = n.name;
        data.setDirty();
        c.getSource().sendSuccess(() -> Component.literal("You are in the nation " + n.name
                + ". You now have access to its technology tree."), false);
        syncNation(p.server, p.getUUID());
        return 1;
    }

    private static int leave(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        EpochData data = EpochData.get(p.server);
        EpochData.Nation n = data.nationOf(p.getUUID());
        if (n == null) return fail(c, "You are not in a nation.");
        n.members.remove(p.getUUID());
        data.player(p.getUUID()).nation = "";
        if (n.members.isEmpty()) data.nations.remove(n.name.toLowerCase());
        data.setDirty();
        c.getSource().sendSuccess(() -> Component.literal("You left " + n.name + "."), false);
        sync(p);
        syncNation(p.server, n.members.isEmpty() ? p.getUUID() : n.members.iterator().next());
        return 1;
    }

    private static int info(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        EpochData data = EpochData.get(p.server);
        EpochData.Nation n = data.nationOf(p.getUUID());
        String text = n == null
                ? "You are not in a nation. You do not have a nation tech tree."
                : "You are in the nation " + n.name + " (" + n.members.size() + " members, "
                        + String.format("%.2f", data.rate(n)) + " intelligence/s).";
        c.getSource().sendSuccess(() -> Component.literal(text), false);
        return 1;
    }

    private static int fail(CommandContext<CommandSourceStack> c, String msg) {
        c.getSource().sendFailure(Component.literal(msg));
        return 0;
    }
}
