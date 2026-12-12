package dev.modai.friend;

import dev.modai.friend.logic.ChatCommandParser;
import dev.modai.friend.logic.FriendPhrases;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Друг игрока: следует за владельцем, сражается с мобами и отвечает фразами из FriendPhrases. */
public class FriendEntity extends PathfinderMob {

    private static final FriendPhrases PHRASES = new FriendPhrases(System.nanoTime());
    private static final double FOLLOW_SPEED = 1.0;
    private static final float STOP_DISTANCE = 3.0F;
    private static final float START_DISTANCE = 10.0F;

    private UUID ownerId;
    private boolean staying;

    public FriendEntity(EntityType<? extends FriendEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, false));
        goalSelector.addGoal(2, new FollowOwnerGoal(this));
        goalSelector.addGoal(3, new RandomStrollGoal(this, 0.8));
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Monster.class, true));
    }

    public void setOwner(UUID owner) {
        this.ownerId = owner;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    Player findOwner() {
        return ownerId == null ? null : level().getPlayerByUUID(ownerId);
    }

    boolean isStaying() {
        return staying;
    }

    /** Выполняет команду из чата и отвечает владельцу. */
    public void handleCommand(ChatCommandParser.Command command, ServerPlayer owner) {
        switch (command.action()) {
            case FOLLOW -> {
                staying = false;
                say(owner, FriendPhrases.Situation.FOLLOW, "");
            }
            case STAY -> {
                staying = true;
                getNavigation().stop();
                say(owner, FriendPhrases.Situation.IDLE, "");
            }
            case FIGHT -> {
                LivingEntity target = findNearestHostile();
                if (target == null) {
                    say(owner, FriendPhrases.Situation.IDLE, "");
                } else {
                    setTarget(target);
                    say(owner, FriendPhrases.Situation.FIGHT_START, "");
                }
            }
            case MINE, CRAFT, FETCH -> say(owner, FriendPhrases.Situation.NOT_YET, "");
            case SPAWN -> say(owner, FriendPhrases.Situation.ALREADY_HERE, "");
            default -> say(owner, FriendPhrases.Situation.UNKNOWN_COMMAND, "");
        }
    }

    private void say(ServerPlayer owner, FriendPhrases.Situation situation, String argument) {
        owner.sendSystemMessage(Component.literal("[Друг] " + PHRASES.say(situation, argument)));
    }

    private LivingEntity findNearestHostile() {
        List<Monster> monsters = level().getEntitiesOfClass(Monster.class, getBoundingBox().inflate(16.0));
        return monsters.isEmpty() ? null : monsters.get(0);
    }

    /** Цель-следование: идёт к владельцу, если он далеко, и останавливается рядом. */
    static class FollowOwnerGoal extends Goal {
        private final FriendEntity friend;

        FollowOwnerGoal(FriendEntity friend) {
            this.friend = friend;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            Player owner = friend.findOwner();
            return owner != null && !friend.isStaying()
                    && friend.distanceToSqr(owner) > START_DISTANCE * START_DISTANCE;
        }

        @Override
        public boolean canContinueToUse() {
            Player owner = friend.findOwner();
            return owner != null && !friend.isStaying()
                    && friend.distanceToSqr(owner) > STOP_DISTANCE * STOP_DISTANCE;
        }

        @Override
        public void start() {
            moveTowardOwner();
        }

        @Override
        public void tick() {
            moveTowardOwner();
        }

        @Override
        public void stop() {
            friend.getNavigation().stop();
        }

        private void moveTowardOwner() {
            Player owner = friend.findOwner();
            if (owner != null) {
                friend.getNavigation().moveTo(owner, FOLLOW_SPEED);
            }
        }
    }
}
