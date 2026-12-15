package dev.modai.brewtimer.logic;

import java.util.Optional;

/**
 * Самопроверка без Minecraft:
 * javac -d out src/main/java/dev/modai/brewtimer/logic/*.java src/test/java/dev/modai/brewtimer/logic/LogicSelfTest.java
 * java -ea -cp out dev.modai.brewtimer.logic.LogicSelfTest
 */
public final class LogicSelfTest {

    private static int failures = 0;

    public static void main(String[] args) {
        check(Recipes.find("coffee").map(Recipe::id).orElse("").equals("coffee"), "coffee находится");
        check(Recipes.find("Кофе").map(Recipe::id).orElse("").equals("coffee"), "«Кофе» по-русски находится");
        check(Recipes.find("холодный кофе").map(Recipe::id).orElse("").equals("iced_coffee"), "холодный кофе");
        check(Recipes.find("apple liquor").map(Recipe::id).orElse("").equals("apple_liquor"), "пробел → подчёркивание");
        check(Recipes.find("nope").isEmpty(), "неизвестный рецепт не находится");

        BrewSession coffee = BrewSession.forRecipe(Recipes.find("coffee").orElseThrow());
        check(coffee.steps().size() == 1, "у кофе один шаг (варка)");
        check(coffee.secondsLeft() == 120, "варка кофе 2 минуты = 120 с, а не " + coffee.secondsLeft());

        int ticks = 0;
        BrewSession.Event last = BrewSession.Event.NONE;
        while (!coffee.isDone() && ticks < 10_000) {
            last = coffee.tick();
            ticks++;
        }
        check(last == BrewSession.Event.FINISHED, "кофе завершается событием FINISHED");
        check(ticks == 120 * BrewSession.TICKS_PER_SECOND,
                "кофе идёт 2400 тиков, а не " + ticks);

        BrewSession whiskey = BrewSession.forRecipe(Recipes.find("whiskey").orElseThrow());
        check(whiskey.steps().size() == 3, "у виски три шага: варка, перегонка, выдержка");
        check(whiskey.current().seconds() == 600, "первый шаг виски — варка 10 минут");
        for (int i = 0; i < 10 * 60 * BrewSession.TICKS_PER_SECOND; i++) {
            whiskey.tick();
        }
        check(whiskey.current().seconds() == 0, "после таймера варки ждём ручной перегонки");
        check(whiskey.next() == BrewSession.Event.STEP_DONE, "перегонка закрывается вручную");
        check(whiskey.next() == BrewSession.Event.FINISHED, "выдержка закрывается вручную → FINISHED");

        if (failures == 0) {
            System.out.println("OK: все проверки прошли");
        } else {
            System.out.println("FAILED: " + failures);
            System.exit(1);
        }
    }

    private static void check(boolean condition, String description) {
        if (!condition) {
            failures++;
            System.out.println("FAIL: " + description);
        }
    }
}
