package dev.modai.friend;

import dev.modai.friend.logic.ChatCommandParser;
import dev.modai.friend.logic.FriendPhrases;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Точка входа мода. Пока это каркас: логика разбора команд и реплик готова,
 * а сущность друга и подписка на чат (Fabric API) будут добавлены на следующем шаге,
 * когда появится возможность собрать мод против Minecraft 26.3.
 */
public class FriendMod implements ModInitializer {

    public static final String MOD_ID = "modai_friend";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Друг загружен. Команды в чате начинаются со слова «{}».", ChatCommandParser.NAME);
        // TODO: зарегистрировать EntityType друга и подписаться на чат,
        // где результат ChatCommandParser.parse(text) передаётся в поведение друга,
        // а реплики берутся из FriendPhrases.
    }
}
