package dev.modai.friend.logic;

import java.util.Locale;
import java.util.Optional;

/**
 * Разбирает сообщения вида «друг, копай камень». Чистая логика без классов Minecraft,
 * поэтому её можно проверить отдельно.
 */
public final class ChatCommandParser {

    public static final String NAME = "друг";

    public enum Action { SPAWN, FOLLOW, STAY, FIGHT, MINE, CRAFT, FETCH, UNKNOWN }

    public record Command(Action action, String argument) {}

    private ChatCommandParser() {}

    public static Optional<Command> parse(String message) {
        if (message == null) {
            return Optional.empty();
        }
        String text = message.trim().toLowerCase(Locale.ROOT);
        if (!isAddressedToFriend(text)) {
            return Optional.empty();
        }

        String rest = text.substring(NAME.length()).replaceFirst("^[,:!\\s]+", "");
        if (rest.isEmpty()) {
            return Optional.of(new Command(Action.UNKNOWN, ""));
        }

        String[] parts = rest.split("\\s+", 2);
        String verb = parts[0];
        String argument = parts.length > 1 ? parts[1].trim() : "";

        Action action = switch (verb) {
            case "появись", "вызови" -> Action.SPAWN;
            case "следуй", "иди" -> Action.FOLLOW;
            case "стой", "жди" -> Action.STAY;
            case "атакуй", "сражайся", "бей" -> Action.FIGHT;
            case "копай", "руби", "добывай", "собирай" -> Action.MINE;
            case "крафти", "скрафти", "сделай" -> Action.CRAFT;
            case "принеси", "неси", "таскай" -> Action.FETCH;
            default -> Action.UNKNOWN;
        };
        return Optional.of(new Command(action, action == Action.UNKNOWN ? rest : argument));
    }

    /** «друг» должен стоять отдельным словом: «другой мир» командой не считается. */
    private static boolean isAddressedToFriend(String text) {
        if (!text.startsWith(NAME)) {
            return false;
        }
        if (text.length() == NAME.length()) {
            return true;
        }
        char next = text.charAt(NAME.length());
        return next == ',' || next == ':' || next == '!' || Character.isWhitespace(next);
    }
}
