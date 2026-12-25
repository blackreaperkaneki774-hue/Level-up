package github.catchaos8.levelup.commands;

import java.util.Collections;
import java.util.HashMap;
import net.minecraft.commands.SharedSuggestionProvider;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import github.catchaos8.levelup.registries.ModAttachments;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.arguments.EntityArgument;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Map;

public class GetStatsCommand
{
    private static final Map<String, Integer> STAT_MAP;
    private static final String[] STAT_NAMES;
    private static final SuggestionProvider<CommandSourceStack> STAT_SUGGESTIONS;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((Commands.literal("levelup").requires(source -> Commands.LEVEL_GAMEMASTERS.check(source.permissions()))).then(Commands.literal("stats").then(Commands.literal("get").then((Commands.argument("stat", StringArgumentType.word()).suggests(GetStatsCommand.STAT_SUGGESTIONS).executes(GetStatsCommand::executeSelf)).then(Commands.argument("player", EntityArgument.player()).executes(GetStatsCommand::executeOther))))));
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
        final Integer statIndex = GetStatsCommand.STAT_MAP.get(statInput);
        if (statIndex == null) {
            executor.sendSystemMessage(Component.literal("Invalid stat! Use: con, dex, str, vit, wis, int, or all"));
            return 0;
        }
        final int[] baseStats = target.getData(ModAttachments.STATS);
        final int[] limitedStats = target.getData(ModAttachments.LIMITED_STATS);
        final String playerName = target.getName().getString();
        if (statIndex == -1) {
            executor.sendSystemMessage(Component.literal("=== Stats for " + playerName + " ==="));
            for (int i = 0; i < baseStats.length; ++i) {
                executor.sendSystemMessage(Component.literal(GetStatsCommand.STAT_NAMES[i] + ": " + baseStats[i] + " (Limited: " + limitedStats[i] + ")"));
            }
        }
        else {
            executor.sendSystemMessage(Component.literal(playerName + "'s " + GetStatsCommand.STAT_NAMES[statIndex] + ": " + baseStats[statIndex] + " (Limited: " + limitedStats[statIndex] + ")"));
        }
        return 1;
    }
    
    static {
        final Map<String, Integer> map = new HashMap<String, Integer>();
        map.put("constitution", 0);
        map.put("con", 0);
        map.put("dexterity", 1);
        map.put("dex", 1);
        map.put("strength", 2);
        map.put("str", 2);
        map.put("vitality", 3);
        map.put("vit", 3);
        map.put("wisdom", 4);
        map.put("wis", 4);
        map.put("intelligence", 5);
        map.put("int", 5);
        map.put("all", -1);
        STAT_MAP = Collections.unmodifiableMap(map);
        STAT_NAMES = new String[] { "Constitution", "Dexterity", "Strength", "Vitality", "Wisdom", "Intelligence" };
        STAT_SUGGESTIONS = ((context, builder) -> SharedSuggestionProvider.suggest(GetStatsCommand.STAT_MAP.keySet(), builder));
    }
}
