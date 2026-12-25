package github.catchaos8.levelup.events;

import github.catchaos8.levelup.commands.GetStatsCommand;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import github.catchaos8.levelup.commands.SetStatCommand;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.minecraft.util.RandomSource;
import github.catchaos8.levelup.networking.PacketFunctions;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import github.catchaos8.levelup.util.MakeAttributeModifiers;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import java.util.UUID;
import github.catchaos8.levelup.registries.ModAttributes;
import java.util.function.Supplier;
import github.catchaos8.levelup.registries.ModAttachments;
import net.minecraft.server.level.ServerPlayer;
import github.catchaos8.levelup.util.FormulaParser;
import java.util.Iterator;
import github.catchaos8.levelup.LevelUP;
import github.catchaos8.levelup.Config;
import java.util.List;
import java.util.HashMap;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.core.Holder;
import java.util.Map;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = "levelup")
public class ModEvents
{
    private static Map<String, Double> blockXpCache;
    private static final Holder<Attribute>[] attributes;
    
    private static Map<String, Double> getBlockXpMap() {
        if (ModEvents.blockXpCache == null) {
            ModEvents.blockXpCache = new HashMap<String, Double>();
            for (final String entry : Config.BLOCK_XP_LIST.get()) {
                final String[] parts = entry.split(",");
                if (parts.length == 2) {
                    try {
                        ModEvents.blockXpCache.put(parts[0].trim(), Double.parseDouble(parts[1].trim()));
                    }
                    catch (final NumberFormatException e) {
                        LevelUP.LOGGER.warn("Invalid block XP entry in config: {}", entry);
                    }
                }
            }
        }
        return ModEvents.blockXpCache;
    }
    
    private static double round2dp(final double value) {
        return Math.round(value * 100.0) / 100.0;
    }
    
    private static double getXpRequired(final int level) {
        try {
            return (double)Math.round(FormulaParser.evaluate((String)Config.XP_FORMULA.get(), level));
        }
        catch (final Exception e) {
            LevelUP.LOGGER.error("Invalid XP formula in config: '{}'. Falling back to default.", Config.XP_FORMULA.get());
            return (double)Math.round(0.5 * Math.pow(2.0, level) + 24.0);
        }
    }
    
    private static void awardXp(final ServerPlayer player, double amount) {
        if (amount <= 0.0) {
            return;
        }
        final ModAttachments.ProgressData progress = player.getData(ModAttachments.PROGRESS);
        amount *= player.getAttributeValue(ModAttributes.LEVELING_SPEED);
        double newXp = round2dp(progress.xp() + amount);
        int currentLevel = progress.level();
        double freePoints = progress.freePoints();
        while (newXp >= getXpRequired(currentLevel)) {
            newXp = round2dp(newXp - getXpRequired(currentLevel));
            ++currentLevel;
            freePoints = round2dp(freePoints + (double)Config.FREE_POINTS_PER_LEVEL.get());
            LevelUP.LOGGER.debug("Player {} leveled up to level {}!", player.getName().getString(), currentLevel);
        }
        player.setData(ModAttachments.PROGRESS, new ModAttachments.ProgressData(currentLevel, newXp, freePoints));
    }
    
    @SubscribeEvent
    public static void onBlockBreak(final BreakBlockEvent event) {
        if (event.isCanceled()) return;
        final Player player2 = event.getPlayer();
        if (player2 instanceof final ServerPlayer player) {
            final Block block = event.getState().getBlock();
            final Identifier blockId = BuiltInRegistries.BLOCK.getKey(block);
            final String blockKey = blockId.toString();
            final Map<String, Double> blockXpMap = getBlockXpMap();
            double xp;
            if (blockXpMap.containsKey(blockKey)) {
                xp = blockXpMap.get(blockKey);
            }
            else {
                xp = (double)Config.DEFAULT_BLOCK_XP.get();
            }
            awardXp(player, xp);
        }
    }
    
    @SubscribeEvent
    public static void onMobKill(final LivingDeathEvent event) {
        final Entity entity = event.getSource().getEntity();
        if (entity instanceof final ServerPlayer player) {
            final LivingEntity mob = event.getEntity();
            double healthXp = 0.0;
            double damageXp = 0.0;
            double speedXp = 0.0;
            final AttributeInstance maxHealthAttr = mob.getAttribute(Attributes.MAX_HEALTH);
            if (maxHealthAttr != null) {
                healthXp = maxHealthAttr.getValue() / (double)Config.MOB_HEALTH_DIVISOR.get();
            }
            final AttributeInstance attackAttr = mob.getAttribute(Attributes.ATTACK_DAMAGE);
            if (attackAttr != null) {
                damageXp = attackAttr.getValue();
            }
            final AttributeInstance speedAttr = mob.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speedAttr != null) {
                speedXp = speedAttr.getValue() / (double)Config.MOB_SPEED_DIVISOR.get();
            }
            double totalXp = round2dp(healthXp + damageXp + speedXp);
            if (mob instanceof ServerPlayer) {
                totalXp *= 10.0;
            }
            awardXp(player, totalXp);
        }
    }
    
    @SubscribeEvent
    public static void onPickupXP(final PlayerXpEvent.PickupXp event) {
        if (!(boolean)Config.ENABLE_EXPERIENCE_ORB_XP.get()) {
            return;
        }
        final Player entity = event.getEntity();
        if (entity instanceof final ServerPlayer player) {
            final double amount = event.getOrb().getValue();
            awardXp(player, amount);
        }
    }
    
    @SubscribeEvent
    public static void onLivingTick(final EntityTickEvent.Post event) {
        final Entity entity = event.getEntity();
        if (!(entity instanceof ServerPlayer)) {
            return;
        }
        final ServerPlayer player = (ServerPlayer)entity;
        if (player.getAttributeValue(ModAttributes.PASSIVE_REGEN) <= 0.0) {
            return;
        }
        if (player.tickCount % ((double)Config.TICKS_BETWEEN_REGEN.get() + 1.0) == 0.0) {
            player.heal((float)(player.getAttributeValue(ModAttributes.PASSIVE_REGEN) / 20.0 / player.getAttributeValue(ModAttributes.HEALING_MULTIPLIER) * ((double)Config.TICKS_BETWEEN_REGEN.get() + 1.0)));
        }
    }
    
    @SubscribeEvent
    public static void onLivingHeal(final LivingHealEvent event) {
        final LivingEntity entity = event.getEntity();
        if (entity instanceof final ServerPlayer player) {
            final double multi = player.getAttributeValue(ModAttributes.HEALING_MULTIPLIER);
            event.setAmount((float)(event.getAmount() * multi));
        }
    }
    
    @SubscribeEvent
    public static void onAttributeRegistration(final EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, ModAttributes.CONSTITUTION);
        event.add(EntityType.PLAYER, ModAttributes.DEXTERITY);
        event.add(EntityType.PLAYER, ModAttributes.STRENGTH);
        event.add(EntityType.PLAYER, ModAttributes.VITALITY);
        event.add(EntityType.PLAYER, ModAttributes.WISDOM);
        event.add(EntityType.PLAYER, ModAttributes.INTELLIGENCE);
        event.add(EntityType.PLAYER, ModAttributes.PASSIVE_REGEN);
        event.add(EntityType.PLAYER, ModAttributes.HEALING_MULTIPLIER);
        event.add(EntityType.PLAYER, ModAttributes.HUNGER_COST_REDUCTION);
        event.add(EntityType.PLAYER, ModAttributes.LEVELING_SPEED);
        event.add(EntityType.PLAYER, ModAttributes.ITEM_DURABILITY_DAMAGE_REDUCTION);
        event.add(EntityType.PLAYER, ModAttributes.POTION_DURATION_MULTI);
        event.add(EntityType.PLAYER, ModAttributes.PROJECTILE_DAMAGE);
    }
    
    @SubscribeEvent
    public static void death(final PlayerEvent.Clone event) {
        final Player entity = event.getEntity();
        if (entity instanceof final ServerPlayer player) {
            if (event.isWasDeath()) {
                player.level().getServer().execute(() -> {
                    for (int i = 0; i < (int)Config.LOST_LEVELS_COUNT.get(); ++i) {
                        loseLevel(player);
                        MakeAttributeModifiers.makeModifiers(player);
                    }
                });
            }
        }
    }
    
    @SubscribeEvent
    public static void onPlayerJoin(final EntityJoinLevelEvent event) {
        final Entity entity = event.getEntity();
        if (entity instanceof final ServerPlayer player) {
            PacketFunctions.syncToPlayer(player);
        }
    }
    
    private static final Map<UUID, int[]> lastValues = new HashMap<>();

    // Quando o total de um status muda (equipamento, encantamento), ajusta o limite escolhido.
    @SubscribeEvent
    public static void onPlayerTick(final PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        final int[] current = new int[attributes.length];
        for (int i = 0; i < attributes.length; ++i) {
            final AttributeInstance instance = player.getAttribute(attributes[i]);
            if (instance != null) current[i] = (int) instance.getValue();
        }
        final int[] previous = lastValues.put(player.getUUID(), current);
        if (previous == null) return;

        final int[] limited = player.getData(ModAttachments.LIMITED_STATS).clone();
        boolean changed = false;
        for (int i = 0; i < attributes.length; ++i) {
            if (current[i] == previous[i]) continue;
            if (limited[i] == previous[i] || current[i] < limited[i]) {
                changed |= limited[i] != current[i];
                limited[i] = current[i];
            }
        }
        if (changed) {
            player.setData(ModAttachments.LIMITED_STATS, limited);
            MakeAttributeModifiers.makeModifiers(player);
            PacketFunctions.syncToPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onLogout(final PlayerEvent.PlayerLoggedOutEvent event) {
        lastValues.remove(event.getEntity().getUUID());
    }

    private static void loseLevel(final ServerPlayer player) {
        if (Config.LOSE_LEVELS.get()) {
            final int[] stats = (player.getData(ModAttachments.STATS)).clone();
            final int[] limited = (player.getData(ModAttachments.LIMITED_STATS)).clone();
            final ModAttachments.ProgressData progress = player.getData(ModAttachments.PROGRESS);
            double totalPoints = 0.0;
            for (final int stat : stats) {
                totalPoints += stat;
            }
            totalPoints += progress.freePoints();
            final double pointsPerLvl = (double)Config.FREE_POINTS_PER_LEVEL.get();
            if (progress.level() > 0 && totalPoints >= pointsPerLvl) {
                final double freePointLoss = Math.min(progress.freePoints(), pointsPerLvl);
                final double newFreepoints = progress.freePoints() - freePointLoss;
                double lostPoints = freePointLoss;
                final RandomSource random = player.getRandom();
                while (lostPoints < pointsPerLvl) {
                    final int lostStat = random.nextInt(stats.length);
                    if (stats[lostStat] > 0) {
                        final int[] array2 = stats;
                        final int n = lostStat;
                        --array2[n];
                        if (limited[lostStat] > stats[lostStat]) {
                            final int[] array3 = limited;
                            final int n2 = lostStat;
                            --array3[n2];
                        }
                        ++lostPoints;
                    }
                }
                final int newLevel = progress.level() - 1;
                player.setData(ModAttachments.STATS, stats);
                player.setData(ModAttachments.PROGRESS, new ModAttachments.ProgressData(newLevel, 0.0, newFreepoints));
                player.setData(ModAttachments.LIMITED_STATS, limited);
            }
        }
    }
    
    @SubscribeEvent
    public static void onLivingDamage(final LivingDamageEvent.Pre event) {
        final DamageSource source = event.getSource();
        final Entity attacker = source.getDirectEntity();
        if (attacker instanceof final Projectile projectile) {
            final Entity owner = projectile.getOwner();
            if (owner instanceof final Player player) {
                final double bonus = player.getAttributeValue(ModAttributes.PROJECTILE_DAMAGE);
                final float newDamage = (float)(event.getNewDamage() * (1.0 + bonus));
                event.setNewDamage(newDamage);
            }
        }
    }
    
    @SubscribeEvent
    public static void onRegisterCommands(final RegisterCommandsEvent event) {
        SetStatCommand.register(event.getDispatcher());
        GetStatsCommand.register(event.getDispatcher());
    }
    
    static {
        ModEvents.blockXpCache = null;
        attributes = new Holder[] { ModAttributes.CONSTITUTION, ModAttributes.DEXTERITY, ModAttributes.STRENGTH, ModAttributes.VITALITY, ModAttributes.WISDOM, ModAttributes.INTELLIGENCE };
    }
}
