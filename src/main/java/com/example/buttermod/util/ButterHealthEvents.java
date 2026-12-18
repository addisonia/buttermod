package com.example.buttermod.util;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.ButterBoyEntity;
import com.example.buttermod.entity.GreasyWormEntity;
import com.example.buttermod.entity.MrButtermanEntity;
import com.example.buttermod.item.ButterboyCompassItem;
import com.example.buttermod.registry.ModDimensions;
import com.example.buttermod.registry.ModEffects;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModItems;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Iterator;
import java.util.List;
import java.util.UUID;

public final class ButterHealthEvents {
    public static final ResourceKey<DamageType> STROKE_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE,
            ButterMod.id("stroke"));

    public static void register() {
        // Track eating Cake slices (a full 7-bite cake totals exactly 5 sugar
        // equivalents)
        UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
            if (!level.isClientSide && player instanceof ServerPlayer sp && sp.canEat(false)) {
                BlockState state = level.getBlockState(hitResult.getBlockPos());
                if (state.getBlock() instanceof CakeBlock) {
                    int bites = state.getValue(CakeBlock.BITES);
                    // Award 1 sugar eq on bites 0, 1, 2, 4, 6 -> exact 5 per whole cake
                    int sugar = (bites == 3 || bites == 5) ? 0 : 1;
                    if (sugar > 0) {
                        onPlayerEatSugar(sp, sugar);
                    }
                }
            }
            return InteractionResult.PASS;
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            ButterWorldData data = ButterWorldData.get(server);
            int tickCount = server.getTickCount();

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (!player.isAlive()) {
                    continue;
                }

                // Keep every Butterboy Compass in the player's inventory locked onto Butter Boy
                if (tickCount % 10 == 0 && data.lastButterBoyPos != null) {
                    for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                        ItemStack s = player.getInventory().getItem(i);
                        if (s.is(ModItems.BUTTERBOY_COMPASS)) {
                            ButterboyCompassItem.updateTarget(s, data.lastButterBoyPos);
                        }
                    }
                }

                if (player.level().dimension().equals(ModDimensions.BUTTER_DIMENSION_KEY)) {
                    // 1. Spawn Butter Boy the first time a player enters the Butter Dimension
                    if (data.markVisitedButterDimension(player.getUUID())) {
                        spawnButterBoyNear(player.serverLevel(), player.blockPosition());
                    }

                    // 2. "Who's This Guy??" advancement upon finding Mr. Butterman
                    if (tickCount % 15 == 0) {
                        List<MrButtermanEntity> bosses = player.serverLevel().getEntitiesOfClass(
                                MrButtermanEntity.class,
                                player.getBoundingBox().inflate(34.0),
                                MrButtermanEntity::isAlive);
                        if (!bosses.isEmpty()) {
                            ModAdvancements.grant(player, "whos_this_guy");
                        }
                    }
                }

                // 3. Permanent Heart Disease I..V & Type 2 Diabetes enforcement + 1-minute
                // rolls
                ButterWorldData.PlayerHealthRecord rec = data.getHealth(player.getUUID());
                if (rec.hasType2Diabetes && !player.hasEffect(ModEffects.TYPE_2_DIABETES)) {
                    player.addEffect(new MobEffectInstance(
                            ModEffects.TYPE_2_DIABETES,
                            MobEffectInstance.INFINITE_DURATION,
                            0, false, false, true));
                }

                if (rec.heartDiseaseLevel > 0) {
                    int amp = rec.heartDiseaseLevel - 1;
                    MobEffectInstance existing = player.getEffect(ModEffects.HEART_DISEASE);
                    if (existing == null || existing.getAmplifier() != amp) {
                        player.addEffect(new MobEffectInstance(
                                ModEffects.HEART_DISEASE,
                                MobEffectInstance.INFINITE_DURATION,
                                amp, false, false, true));
                    }

                    // Slowness I (HD II), Slowness II (HD III & IV), Slowness III (HD V)
                    if (rec.heartDiseaseLevel >= 2 && tickCount % 20 == 0) {
                        int slowAmp = switch (rec.heartDiseaseLevel) {
                            case 2 -> 0;
                            case 3, 4 -> 1;
                            default -> 2; // Heart Disease V -> Slowness III
                        };
                        player.addEffect(new MobEffectInstance(
                                MobEffects.MOVEMENT_SLOWDOWN, 60, slowAmp, true, false, true));
                    }

                    // Once per minute (1200 ticks)
                    rec.minuteTickCounter++;
                    if (rec.minuteTickCounter >= 1200) {
                        rec.minuteTickCounter = 0;
                        data.setDirty();
                        performStrokeRolls(player, rec.heartDiseaseLevel);
                    }
                }
            }

            // 4. Butter Boy worm vengeance wave cleanup & respawn
            if (data.revengeActive && tickCount % 20 == 0) {
                ServerLevel butterLevel = server.getLevel(ModDimensions.BUTTER_DIMENSION_KEY);
                if (butterLevel != null && data.butterBoyRespawnPos != null) {
                    Iterator<UUID> it = data.activeWorms.iterator();
                    while (it.hasNext()) {
                        Entity e = butterLevel.getEntity(it.next());
                        if (e == null || !e.isAlive()) {
                            it.remove();
                            data.setDirty();
                        }
                    }

                    BlockPos center = data.butterBoyRespawnPos;
                    List<ServerPlayer> aliveNearby = butterLevel.getEntitiesOfClass(
                            ServerPlayer.class,
                            new AABB(center).inflate(64.0),
                            p -> p.isAlive() && !p.isSpectator());

                    if (data.activeWorms.isEmpty() || aliveNearby.isEmpty()) {
                        for (UUID wId : data.activeWorms) {
                            Entity w = butterLevel.getEntity(wId);
                            if (w instanceof GreasyWormEntity) {
                                w.discard();
                            }
                        }
                        BlockPos respawnAnchor = center;
                        ServerPlayer nearest = butterLevel.players().stream()
                                .filter(p -> p.isAlive() && !p.isSpectator())
                                .min(java.util.Comparator.comparingDouble(p -> p.blockPosition().distSqr(center)))
                                .orElse(null);
                        if (nearest != null) {
                            respawnAnchor = nearest.blockPosition();
                        }
                        spawnButterBoyNear(butterLevel, respawnAnchor);
                        data.clearButterBoyRevenge();
                        for (ServerPlayer p : butterLevel.players()) {
                            if (p.blockPosition().distSqr(center) <= 96 * 96) {
                                p.displayClientMessage(Component.literal("Butter Boy has returned..."), true);
                            }
                        }
                    }
                }
            }
        });

        // On player death: grant "Cholesterol" if stroke, and reset Heart Disease +
        // Type 2 Diabetes
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (entity instanceof ServerPlayer player && player.getServer() != null) {
                if (damageSource.is(STROKE_DAMAGE)) {
                    ModAdvancements.grant(player, "cholesterol");
                }
                ButterWorldData data = ButterWorldData.get(player.getServer());
                ButterWorldData.PlayerHealthRecord rec = data.getHealth(player.getUUID());
                rec.heartDiseaseLevel = 0;
                rec.hasType2Diabetes = false;
                rec.consecutiveButters = 0;
                rec.minuteTickCounter = 0;
                rec.intakeHistory.clear();
                rec.sugarHistory.clear();
                data.setDirty();
            }
        });
    }

    public static void onPlayerEatFood(ServerPlayer player, ItemStack stack) {
        if (player.getServer() == null) {
            return;
        }
        Item item = stack.getItem();
        ButterWorldData data = ButterWorldData.get(player.getServer());
        ButterWorldData.PlayerHealthRecord rec = data.getHealth(player.getUUID());
        long now = player.level().getGameTime();

        // 1. Consecutive butter nausea streak (2->30%, 3->50%, 4->70%, 5+->85%)
        if (isButterFood(item)) {
            rec.consecutiveButters++;
            float nauseaChance = switch (rec.consecutiveButters) {
                case 0, 1 -> 0.0F;
                case 2 -> 0.30F;
                case 3 -> 0.50F;
                case 4 -> 0.70F;
                default -> 0.85F;
            };
            if (nauseaChance > 0.0F && player.getRandom().nextFloat() < nauseaChance) {
                player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));
            }
        } else {
            rec.consecutiveButters = 0;
        }

        // 2. Cholesterol / Heart Disease I..V tracking (6 pts = 1 fried food
        // equivalent)
        int cholPoints = getCholesterolPoints(item);
        if (cholPoints > 0) {
            rec.intakeHistory.add(new long[] { now, cholPoints });
            int total = rec.totalCholesterolPoints(now);

            if (rec.heartDiseaseLevel == 0 && total >= 60) { // 10 fried eq
                rec.heartDiseaseLevel = 1;
                rec.minuteTickCounter = 0;
                rec.intakeHistory.clear();
                applyHeartDiseaseEffect(player, 1);
                ModAdvancements.grant(player, "who_needs_nutrition_anyways");
                player.displayClientMessage(
                        Component.literal("Your arteries tighten... You developed Heart Disease I!"), false);
            } else if (rec.heartDiseaseLevel == 1 && total >= 48) { // +8 fried eq
                rec.heartDiseaseLevel = 2;
                rec.intakeHistory.clear();
                applyHeartDiseaseEffect(player, 2);
                player.displayClientMessage(Component.literal("Your chest aches... Heart Disease progressed to II!"),
                        false);
            } else if (rec.heartDiseaseLevel == 2 && total >= 36) { // +6 fried eq
                rec.heartDiseaseLevel = 3;
                rec.intakeHistory.clear();
                applyHeartDiseaseEffect(player, 3);
                player.displayClientMessage(Component.literal("Critical cholesterol! Heart Disease progressed to III!"),
                        false);
            } else if (rec.heartDiseaseLevel == 3 && total >= 24) { // +4 fried eq
                rec.heartDiseaseLevel = 4;
                rec.intakeHistory.clear();
                applyHeartDiseaseEffect(player, 4);
                player.displayClientMessage(Component.literal("Severe chest pains! Heart Disease progressed to IV!"),
                        false);
            } else if (rec.heartDiseaseLevel == 4 && total >= 18) { // +3 fried eq
                rec.heartDiseaseLevel = 5;
                rec.intakeHistory.clear();
                applyHeartDiseaseEffect(player, 5);
                ModAdvancements.grant(player, "obesity");
                player.displayClientMessage(Component.literal("Heart failure imminent! Heart Disease progressed to V!"),
                        false);
            }
        }

        // 3. Sugar / Type 2 Diabetes tracking
        int sugar = getSugarEquivalents(item);
        if (sugar > 0) {
            onPlayerEatSugar(player, sugar);
        }

        data.setDirty();
    }

    public static void onPlayerEatSugar(ServerPlayer player, int sugarEquivalents) {
        if (player.getServer() == null) {
            return;
        }
        ButterWorldData data = ButterWorldData.get(player.getServer());
        ButterWorldData.PlayerHealthRecord rec = data.getHealth(player.getUUID());
        long now = player.level().getGameTime();

        rec.sugarHistory.add(new long[] { now, sugarEquivalents });
        int totalSugar = rec.totalSugarPoints(now);

        if (!rec.hasType2Diabetes && totalSugar >= 20) {
            rec.hasType2Diabetes = true;
            player.addEffect(new MobEffectInstance(
                    ModEffects.TYPE_2_DIABETES, MobEffectInstance.INFINITE_DURATION, 0, false, false, true));
            ModAdvancements.grant(player, "sweet_tooth");
            player.displayClientMessage(
                    Component.literal("Blood sugar spike! You developed Type 2 Diabetes!"), false);
        } else if (rec.hasType2Diabetes) {
            // Each time a diabetic player eats a sugar equivalent:
            // 5% Darkness, 5% Nausea, 5% 0.5-3 hearts damage, 20% Hunger
            if (player.getRandom().nextFloat() < 0.05F) {
                player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160, 0));
            }
            if (player.getRandom().nextFloat() < 0.05F) {
                player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 180, 0));
            }
            if (player.getRandom().nextFloat() < 0.05F) {
                float dmg = 1.0F + player.getRandom().nextInt(6); // 1..6 = 0.5..3 hearts
                player.hurt(player.damageSources().magic(), dmg);
            }
            if (player.getRandom().nextFloat() < 0.20F) {
                player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 0));
            }
        }

        data.setDirty();
    }

    private static void applyHeartDiseaseEffect(ServerPlayer player, int level) {
        player.addEffect(new MobEffectInstance(
                ModEffects.HEART_DISEASE,
                MobEffectInstance.INFINITE_DURATION,
                level - 1, false, false, true));
    }

    private static void performStrokeRolls(ServerPlayer player, int level) {
        DamageSource stroke = new DamageSource(
                player.level().registryAccess()
                        .registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(STROKE_DAMAGE));

        if (level >= 5) {
            // Heart Disease V: 50%/min instant fatal stroke + 70%/min 0.5-5 hearts damage
            if (player.getRandom().nextFloat() < 0.50F) {
                dealStrokeHit(player, stroke, 1000.0F);
                return;
            }
            if (player.getRandom().nextFloat() < 0.70F) {
                float dmg = 1.0F + player.getRandom().nextInt(10); // 1..10 = 0.5..5 hearts
                dealStrokeHit(player, stroke, dmg);
            }
            return;
        }

        // Base Heart Disease I roll: 5% chance for 7 whole hearts (14 dmg)
        if (player.getRandom().nextFloat() < 0.05F) {
            dealStrokeHit(player, stroke, 14.0F);
        }
        if (!player.isAlive()) {
            return;
        }

        // Tier II roll: separate 5% chance for 5 whole hearts (10 dmg)
        if (level == 2) {
            if (player.getRandom().nextFloat() < 0.05F) {
                dealStrokeHit(player, stroke, 10.0F);
            }
        } else if (level >= 3) {
            // Tier III & IV roll: additional 10% chance for 9 whole hearts (18 dmg)
            if (player.getRandom().nextFloat() < 0.10F) {
                dealStrokeHit(player, stroke, 18.0F);
            }
            if (!player.isAlive()) {
                return;
            }
            // Tier IV roll: additional 40% chance for 0.5-3 hearts (1..6 dmg)
            if (level == 4 && player.getRandom().nextFloat() < 0.40F) {
                float dmg = 1.0F + player.getRandom().nextInt(6);
                dealStrokeHit(player, stroke, dmg);
            }
        }
    }

    private static void dealStrokeHit(ServerPlayer player, DamageSource stroke, float damage) {
        player.invulnerableTime = 0;
        player.hurt(stroke, damage);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.4F, 0.75F);
    }

    public static void spawnButterBoyNear(ServerLevel level, BlockPos nearPos) {
        ButterBoyEntity boy = ModEntities.BUTTER_BOY.create(level);
        if (boy == null) {
            return;
        }
        BlockPos safePos = findSafeSpotNear(level, nearPos);
        boy.moveTo(safePos.getX() + 0.5, safePos.getY(), safePos.getZ() + 0.5,
                level.random.nextFloat() * 360.0F, 0.0F);
        boy.setPersistenceRequired();
        level.addFreshEntity(boy);
        if (level.getServer() != null) {
            ButterWorldData.get(level.getServer()).updateButterBoyPos(boy.blockPosition());
        }
    }

    private static BlockPos findSafeSpotNear(ServerLevel level, BlockPos origin) {
        for (int radius = 2; radius <= 10; radius++) {
            for (int angleStep = 0; angleStep < 12; angleStep++) {
                double angle = (angleStep * Math.PI * 2.0) / 12.0;
                int x = origin.getX() + (int) Math.round(Math.cos(angle) * radius);
                int z = origin.getZ() + (int) Math.round(Math.sin(angle) * radius);
                int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                BlockPos candidate = new BlockPos(x, surfaceY, z);
                BlockPos below = candidate.below();
                if (surfaceY > level.getMinBuildHeight() + 4
                        && level.getBlockState(below).isSolidRender(level, below)
                        && level.getFluidState(below).isEmpty()
                        && level.getFluidState(candidate).isEmpty()
                        && level.getBlockState(candidate).isAir()
                        && level.getBlockState(candidate.above()).isAir()) {
                    return candidate;
                }
            }
        }
        return origin.above();
    }

    private static boolean isButterFood(Item item) {
        return item == ModItems.BUTTER_STICK || item == ModItems.BUTTER_BOTTLE;
    }

    /** 6 points = 1 deep-fried food equivalent. */
    private static int getCholesterolPoints(Item item) {
        // 1 deep fried food = 1 fried eq (6 pts)
        if (item == ModItems.DEEP_FRIED_BEEF
                || item == ModItems.DEEP_FRIED_PORKCHOP
                || item == ModItems.DEEP_FRIED_CHICKEN
                || item == ModItems.DEEP_FRIED_MUTTON
                || item == ModItems.DEEP_FRIED_RABBIT
                || item == ModItems.DEEP_FRIED_FISH
                || item == ModItems.DEEP_FRIED_BUTTERFISH) {
            return 6;
        }
        // 2 sticks/bottles of butter, 2 marinated pork, or 2 buttery venison = 1 fried
        // eq (3 pts each)
        if (item == ModItems.BUTTER_STICK
                || item == ModItems.BUTTER_BOTTLE
                || item == ModItems.MARINATED_PORKCHOP
                || item == ModItems.COOKED_MARINATED_PORKCHOP
                || item == ModItems.BUTTERY_VENISON
                || item == ModItems.COOKED_BUTTERY_VENISON) {
            return 3;
        }
        // 3 vanilla pork or beef (raw or cooked) = 1 fried eq (2 pts each)
        if (item == Items.PORKCHOP
                || item == Items.COOKED_PORKCHOP
                || item == Items.BEEF
                || item == Items.COOKED_BEEF) {
            return 2;
        }
        return 0;
    }

    private static int getSugarEquivalents(Item item) {
        if (item == ModItems.ICE_CREAM || item == ModItems.BUTTERSCOTCH || item == Items.COOKIE) {
            return 1;
        }
        return 0;
    }

    private ButterHealthEvents() {
    }
}