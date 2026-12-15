package dev.modai.brewtimer.logic;

import java.util.ArrayList;
import java.util.List;

/**
 * Чек-лист варки: шаги идут по порядку. Шаг с таймером отсчитывает время сам,
 * шаг без таймера (перегонка, выдержка) закрывается командой «/brew next».
 */
public final class BrewSession {

    public static final int TICKS_PER_SECOND = 20;

    public enum Event { NONE, STEP_DONE, FINISHED }

    /** @param seconds длительность шага; 0 — шаг без таймера */
    public record Step(String title, int seconds) {}

    private final String recipeName;
    private final List<Step> steps;
    private int index;
    private int ticksLeft;

    private BrewSession(String recipeName, List<Step> steps) {
        this.recipeName = recipeName;
        this.steps = List.copyOf(steps);
        this.index = 0;
        this.ticksLeft = startTicks();
    }

    public static BrewSession forRecipe(Recipe recipe) {
        List<Step> steps = new ArrayList<>();
        if (recipe.cookMinutes() > 0) {
            steps.add(new Step("Варка: " + recipe.cookMinutes() + " мин", recipe.cookMinutes() * 60));
        }
        if (recipe.distillRuns() > 0) {
            steps.add(new Step("Перегонка: " + recipe.distillRuns() + " раз (вручную)", 0));
        }
        if (recipe.ageYears() > 0) {
            steps.add(new Step("Выдержка в бочке: " + recipe.ageYears() + " игровых лет (вручную)", 0));
        }
        return new BrewSession(recipe.id(), steps);
    }

    public String recipeName() {
        return recipeName;
    }

    public List<Step> steps() {
        return steps;
    }

    /** Индекс текущего шага (совпадает с числом закрытых шагов). */
    public int index() {
        return index;
    }

    public boolean isDone() {
        return index >= steps.size();
    }

    public Step current() {
        return steps.get(index);
    }

    public int secondsLeft() {
        return (ticksLeft + TICKS_PER_SECOND - 1) / TICKS_PER_SECOND;
    }

    /** Вызывать раз в тик клиента. */
    public Event tick() {
        if (isDone() || current().seconds() == 0) {
            return Event.NONE;
        }
        if (ticksLeft > 0) {
            ticksLeft--;
        }
        if (ticksLeft == 0) {
            return advance();
        }
        return Event.NONE;
    }

    /** Закрыть текущий шаг вручную (перегонка, выдержка или досрочно). */
    public Event next() {
        if (isDone()) {
            return Event.NONE;
        }
        return advance();
    }

    private Event advance() {
        index++;
        ticksLeft = startTicks();
        return isDone() ? Event.FINISHED : Event.STEP_DONE;
    }

    private int startTicks() {
        return isDone() ? 0 : steps.get(index).seconds() * TICKS_PER_SECOND;
    }
}
