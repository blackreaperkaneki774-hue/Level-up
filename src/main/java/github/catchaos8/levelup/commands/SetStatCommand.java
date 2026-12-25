package github.catchaos8.levelup.commands;

import net.minecraft.commands.SharedSuggestionProvider;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import github.catchaos8.levelup.networking.PacketFunctions;
import github.catchaos8.levelup.util.MakeAttributeModifiers;
import github.catchaos8.levelup.registries.ModAttachments;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.arguments.EntityArgument;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Map;

public class SetStatCommand
{
    private static final Map<String, Integer> STAT_MAP;
    private static final String[] STAT_NAMES;
    private static final SuggestionProvider<CommandSourceStack> STAT_SUGGESTIONS;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((Commands.literal("levelup").requires(source -> Commands.LEVEL_GAMEMASTERS.check(source.permissions()))).then(Commands.literal("stats").then(Commands.literal("set").then(Commands.argument("stat", StringArgumentType.word()).suggests(SetStatCommand.STAT_SUGGESTIONS).then((Commands.argument("amount", IntegerArgumentType.integer(0)).executes(SetStatCommand::executeSelf)).then(Commands.argument("player", EntityArgument.player()).executes(SetStatCommand::executeOther)))))));
    }
    
    private static int executeSelf(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        final ServerPlayer executor = context.getSource().getPlayerOrException();
        return execute(context, executor, executor);
    }
    
    private static int executeOther(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        final ServerPlayer executor = context.getSource().getPlayerOrException();
        final ServerPlayer target = EntityArgument.getPlayer(context, "player");
        return execute(context, executor, target);
    }
    
    private static int execute(final CommandContext<CommandSourceStack> context, final ServerPlayer executor, final ServerPlayer target) {
        final String statInput = StringArgumentType.getString(context, "stat").toLowerCase();
        final int amount = IntegerArgumentType.getInteger(context, "amount");
        final Integer statIndex = SetStatCommand.STAT_MAP.get(statInput);
        if (statIndex == null) {
            executor.sendSystemMessage(Component.literal("Invalid stat! Use: con, dex, str, vit, wis, int, or all"));
            return 0;
        }
        final int[] baseStats = (target.getData(ModAttachments.STATS)).clone();
        final int[] limitedStats = (target.getData(ModAttachments.LIMITED_STATS)).clone();
        if (statIndex == -1) {
            for (int i = 0; i < baseStats.length; ++i) {
                final int difference = amount - baseStats[i];
                baseStats[i] = amount;
                limitedStats[i] = Math.max(0, limitedStats[i] + difference);
            }
            executor.sendSystemMessage(Component.literal("Set all stats to " + amount + " for " + target.getName().getString()));
        }
        else {
            final int difference2 = amount - baseStats[statIndex];
            baseStats[statIndex] = amount;
            limitedStats[statIndex] = Math.max(0, limitedStats[statIndex] + difference2);
            executor.sendSystemMessage(Component.literal("Set " + SetStatCommand.STAT_NAMES[statIndex] + " to " + amount + " for " + target.getName().getString()));
        }
        target.setData(ModAttachments.STATS, baseStats);
        target.setData(ModAttachments.LIMITED_STATS, limitedStats);
        MakeAttributeModifiers.makeModifiers(target);
        PacketFunctions.syncToPlayer(target);
        return 1;
    }
    
    static {
        STAT_MAP = Map.ofEntries(Map.entry("constitution", 0), Map.entry("con", 0), Map.entry("dexterity", 1), Map.entry("dex", 1), Map.entry("strength", 2), Map.entry("str", 2), Map.entry("vitality", 3), Map.entry("vit", 3), Map.entry("wisdom", 4), Map.entry("wis", 4), Map.entry("intelligence", 5), Map.entry("int", 5), Map.entry("all", -1));
        STAT_NAMES = new String[] { "Constitution", "Dexterity", "Strength", "Vitality", "Wisdom", "Intelligence" };
        STAT_SUGGESTIONS = ((context, builder) -> SharedSuggestionProvider.suggest(SetStatCommand.STAT_MAP.keySet(), builder));
    }
}
