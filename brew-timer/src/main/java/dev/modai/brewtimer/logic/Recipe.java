package dev.modai.brewtimer.logic;

/**
 * Рецепт варки по умолчанию из BreweryX.
 * Значение -1 означает «не задано».
 *
 * @param id          техническое имя рецепта в BreweryX (coffee, wheatbeer, ...)
 * @param cookMinutes время варки в реальных минутах
 * @param distillRuns сколько раз перегнать
 * @param ageYears    выдержка в бочке в игровых годах
 */
public record Recipe(String id, int cookMinutes, int distillRuns, int ageYears) {}
