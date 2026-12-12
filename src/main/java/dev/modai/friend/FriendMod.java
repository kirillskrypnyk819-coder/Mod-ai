package dev.modai.friend;

import dev.modai.friend.logic.ChatCommandParser;
import dev.modai.friend.logic.FriendPhrases;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Точка входа мода: регистрирует друга и обрабатывает команды «друг, ...» в чате. */
public class FriendMod implements ModInitializer {

    public static final String MOD_ID = "modai_friend";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final double SEARCH_RADIUS = 64.0;

    @Override
    public void onInitialize() {
        FriendRegistry.register();
        ServerMessageEvents.CHAT_MESSAGE.register((message, sender, params) -> {
            ChatCommandParser.parse(message.signedContent())
                    .ifPresent(command -> dispatch(command, sender));
        });
        LOGGER.info("Друг загружен. Команды в чате начинаются со слова «{}».", ChatCommandParser.NAME);
    }

    private static void dispatch(ChatCommandParser.Command command, ServerPlayer sender) {
        if (command.action() == ChatCommandParser.Action.SPAWN) {
            spawnFriendFor(sender);
            return;
        }
        AABB area = sender.getBoundingBox().inflate(SEARCH_RADIUS);
        FriendEntity friend = sender.level().getEntitiesOfClass(FriendEntity.class, area).stream()
                .filter(f -> sender.getUUID().equals(f.getOwnerId()))
                .findFirst()
                .orElse(null);
        if (friend == null) {
            sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                    "[Друг] Меня пока нет рядом. Скажи «друг, появись»."));
            return;
        }
        friend.handleCommand(command, sender);
    }

    private static void spawnFriendFor(ServerPlayer sender) {
        AABB area = sender.getBoundingBox().inflate(SEARCH_RADIUS);
        boolean alreadyHere = sender.level().getEntitiesOfClass(FriendEntity.class, area).stream()
                .anyMatch(f -> sender.getUUID().equals(f.getOwnerId()));
        if (alreadyHere) {
            sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                    "[Друг] " + new FriendPhrases(System.nanoTime()).say(FriendPhrases.Situation.ALREADY_HERE)));
            return;
        }
        FriendEntity friend = FriendRegistry.FRIEND.create(sender.level(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        if (friend == null) {
            LOGGER.warn("Не удалось создать друга для {}", sender.getName().getString());
            return;
        }
        friend.setOwner(sender.getUUID());
        friend.snapTo(sender.getX() + 1.5, sender.getY(), sender.getZ());
        sender.level().addFreshEntity(friend);
        sender.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                "[Друг] " + new FriendPhrases(System.nanoTime()).say(FriendPhrases.Situation.SPAWNED)));
    }
}
