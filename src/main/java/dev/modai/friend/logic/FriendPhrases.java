package dev.modai.friend.logic;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Подбор реплик друга по ситуации: обычный алгоритм без нейросети.
 * Одна и та же реплика не повторяется два раза подряд.
 * Фразы с «%s» принимают название предмета или блока.
 */
public final class FriendPhrases {

    public enum Situation {
        FOLLOW, FIGHT_START, LOW_HEALTH, MINING, CRAFTED, FETCHED, UNKNOWN_COMMAND, IDLE
    }

    private static final Map<Situation, List<String>> LINES = Map.of(
            Situation.FOLLOW, List.of("Иду за тобой.", "Пошли, я рядом."),
            Situation.FIGHT_START, List.of("Вот он! Атакую!", "Держись, я разберусь с ним."),
            Situation.LOW_HEALTH, List.of("Мне нужна передышка!", "Здоровья мало, отхожу."),
            Situation.MINING, List.of("Копаю %s.", "Сейчас добуду %s."),
            Situation.CRAFTED, List.of("Скрафтил %s!", "Готово: %s."),
            Situation.FETCHED, List.of("Принёс %s.", "Держи, это %s."),
            Situation.UNKNOWN_COMMAND, List.of("Не понял, повтори.", "Такой команды я не знаю."),
            Situation.IDLE, List.of("Я тут, если что.", "Жду тебя.")
    );

    private final Random random;
    private final Map<Situation, String> lastPicked = new EnumMap<>(Situation.class);

    public FriendPhrases(long seed) {
        this.random = new Random(seed);
    }

    public String say(Situation situation) {
        return say(situation, "");
    }

    public String say(Situation situation, String argument) {
        List<String> options = LINES.get(situation);
        String previous = lastPicked.get(situation);
        String pick = options.get(random.nextInt(options.size()));
        if (options.size() > 1) {
            while (pick.equals(previous)) {
                pick = options.get(random.nextInt(options.size()));
            }
        }
        lastPicked.put(situation, pick);
        return String.format(pick, argument);
    }
}
