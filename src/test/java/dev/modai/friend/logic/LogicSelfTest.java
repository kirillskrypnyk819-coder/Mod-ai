package dev.modai.friend.logic;

import dev.modai.friend.logic.ChatCommandParser.Action;
import dev.modai.friend.logic.FriendPhrases.Situation;

/**
 * Самопроверка без JUnit и без Minecraft:
 * javac -d out src/main/java/dev/modai/friend/logic/*.java src/test/java/dev/modai/friend/logic/LogicSelfTest.java
 * java -ea -cp out dev.modai.friend.logic.LogicSelfTest
 */
public final class LogicSelfTest {

    private static int failures = 0;

    public static void main(String[] args) {
        checkCommand("друг, следуй", Action.FOLLOW, "");
        checkCommand("Друг иди", Action.FOLLOW, "");
        checkCommand("друг, копай камень", Action.MINE, "камень");
        checkCommand("друг: руби дуб", Action.MINE, "дуб");
        checkCommand("друг, крафти деревянную кирку", Action.CRAFT, "деревянную кирку");
        checkCommand("друг принеси уголь", Action.FETCH, "уголь");
        checkCommand("друг, атакуй", Action.FIGHT, "");
        checkCommand("друг, появись", Action.SPAWN, "");
        checkCommand("друг вызови", Action.SPAWN, "");
        checkCommand("друг, стой", Action.STAY, "");
        checkCommand("друг, танцуй", Action.UNKNOWN, "танцуй");
        checkCommand("друг", Action.UNKNOWN, "");
        check(ChatCommandParser.parse("другой мир").isEmpty(), "«другой мир» не должен быть командой");
        check(ChatCommandParser.parse("привет всем").isEmpty(), "обычный чат не должен быть командой");
        check(ChatCommandParser.parse(null).isEmpty(), "null не должен падать");

        FriendPhrases phrases = new FriendPhrases(42L);
        String mining = phrases.say(Situation.MINING, "камень");
        check(mining.equals("Копаю камень.") || mining.equals("Сейчас добуду камень."),
                "фраза добычи должна подставлять предмет");
        check(!phrases.say(Situation.FOLLOW).contains("%s"), "фраза без %s не должна содержать шаблон");

        String prev = null;
        boolean repeated = false;
        for (int i = 0; i < 200; i++) {
            String now = phrases.say(Situation.IDLE);
            if (now.equals(prev)) {
                repeated = true;
            }
            prev = now;
        }
        check(!repeated, "одна и та же реплика не должна повторяться подряд");

        if (failures == 0) {
            System.out.println("OK: все проверки прошли");
        } else {
            System.out.println("FAILED: " + failures);
            System.exit(1);
        }
    }

    private static void checkCommand(String message, Action expectedAction, String expectedArg) {
        ChatCommandParser.Command cmd = ChatCommandParser.parse(message).orElse(null);
        if (cmd == null) {
            check(false, "команда не распознана: " + message);
            return;
        }
        check(cmd.action() == expectedAction,
                message + " → ожидали " + expectedAction + ", получили " + cmd.action());
        check(cmd.argument().equals(expectedArg),
                message + " → аргумент «" + expectedArg + "», получили «" + cmd.argument() + "»");
    }

    private static void check(boolean condition, String description) {
        if (!condition) {
            failures++;
            System.out.println("FAIL: " + description);
        }
    }
}
