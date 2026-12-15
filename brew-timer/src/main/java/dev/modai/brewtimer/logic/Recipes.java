package dev.modai.brewtimer.logic;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Рецепты по умолчанию из документации BreweryX (default-recipes).
 * Если на вашем сервере значения другие, поправьте их здесь и пересоберите мод.
 */
public final class Recipes {

    private static final int NOT_SET = -1;

    public static final List<Recipe> ALL = List.of(
            new Recipe("wheatbeer", 8, 0, 2),
            new Recipe("beer", 8, 0, 3),
            new Recipe("darkbeer", 8, 0, 8),
            new Recipe("wine", 5, 0, 20),
            new Recipe("mead", 3, 0, 4),
            new Recipe("ap_mead", 4, 0, 4),
            new Recipe("cidre", 7, 0, 3),
            new Recipe("eggnog", 2, NOT_SET, 3),
            new Recipe("apple_liquor", 16, 3, 6),
            new Recipe("whiskey", 10, 2, 18),
            new Recipe("rum", 6, 2, 14),
            new Recipe("vodka", 15, 3, 0),
            new Recipe("shroom_vodka", 18, 5, 0),
            new Recipe("g_vodka", 18, 3, 0),
            new Recipe("gin", 6, 2, NOT_SET),
            new Recipe("tequila", 15, 2, 12),
            new Recipe("fire_whiskey", 12, 3, 18),
            new Recipe("absinthe", 3, 6, NOT_SET),
            new Recipe("gr_absinthe", 5, 6, NOT_SET),
            new Recipe("potato_soup", 3, NOT_SET, NOT_SET),
            new Recipe("hot_choc", 2, NOT_SET, NOT_SET),
            new Recipe("coffee", 2, NOT_SET, NOT_SET),
            new Recipe("iced_coffee", 1, NOT_SET, NOT_SET)
    );

    /** Русские и альтернативные названия, которые тоже принимаются. */
    private static final Map<String, String> ALIASES = Map.ofEntries(
            Map.entry("кофе", "coffee"),
            Map.entry("холодный кофе", "iced_coffee"),
            Map.entry("айс кофе", "iced_coffee"),
            Map.entry("горячий шоколад", "hot_choc"),
            Map.entry("картофельный суп", "potato_soup"),
            Map.entry("пшеничное пиво", "wheatbeer"),
            Map.entry("пиво", "beer"),
            Map.entry("вино", "wine"),
            Map.entry("виски", "whiskey"),
            Map.entry("ром", "rum"),
            Map.entry("водка", "vodka"),
            Map.entry("джин", "gin"),
            Map.entry("текила", "tequila")
    );

    private Recipes() {}

    public static Optional<Recipe> find(String input) {
        if (input == null) {
            return Optional.empty();
        }
        String key = input.trim().toLowerCase(Locale.ROOT).replace(' ', '_');
        String id = ALIASES.getOrDefault(input.trim().toLowerCase(Locale.ROOT), key);
        return ALL.stream().filter(r -> r.id().equals(id)).findFirst();
    }
}
