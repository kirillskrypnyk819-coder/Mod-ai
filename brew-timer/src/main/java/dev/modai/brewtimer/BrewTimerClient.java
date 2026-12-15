package dev.modai.brewtimer;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import dev.modai.brewtimer.logic.BrewSession;
import dev.modai.brewtimer.logic.Recipes;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * Клиентский таймер варки. Всё локально: пакеты на сервер не отправляются,
 * поэтому таймер видите только вы.
 *
 * Команды:
 *   /brew <рецепт>  — начать чек-лист (например: /brew coffee, /brew кофе)
 *   /brew next      — закрыть шаг без таймера (перегонка, выдержка)
 *   /brew stop      — остановить таймер
 *   /brew list      — показать доступные рецепты
 */
public class BrewTimerClient implements ClientModInitializer {

    private static final int DISPLAY_EVERY_TICKS = 20;

    private static BrewSession session;
    private static int tickCounter;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> onTick());
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("modai_brewtimer", "brew_panel"), new BrewHud());

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
                LiteralArgumentBuilder.<FabricClientCommandSource>literal("brew")
                        .then(LiteralArgumentBuilder.<FabricClientCommandSource>literal("list").executes(ctx -> {
                            list();
                            return 1;
                        }))
                        .then(LiteralArgumentBuilder.<FabricClientCommandSource>literal("next").executes(ctx -> {
                            next();
                            return 1;
                        }))
                        .then(LiteralArgumentBuilder.<FabricClientCommandSource>literal("stop").executes(ctx -> {
                            stop();
                            return 1;
                        }))
                        .then(RequiredArgumentBuilder.<FabricClientCommandSource, String>argument(
                                        "recipe", StringArgumentType.greedyString())
                                .executes(ctx -> {
                                    start(StringArgumentType.getString(ctx, "recipe"));
                                    return 1;
                                }))
        ));
    }

    /** Текущая сессия для HUD; null, если ничего не варится. */
    static BrewSession session() {
        return session;
    }

    private static void start(String name) {
        Recipes.find(name).ifPresentOrElse(recipe -> {
            session = BrewSession.forRecipe(recipe);
            tickCounter = 0;
            say("Начинаю: " + recipe.id() + ". Шаг 1: " + session.current().title());
            if (session.current().seconds() > 0) {
                say("Таймер запущен, " + session.secondsLeft() + " с.");
            }
        }, () -> say("Не знаю рецепта «" + name + "». Список: /brew list"));
    }

    private static void next() {
        if (session == null) {
            say("Сейчас ничего не варится.");
            return;
        }
        handle(session.next());
    }

    private static void stop() {
        session = null;
        say("Таймер остановлен.");
    }

    private static void list() {
        StringBuilder sb = new StringBuilder("Рецепты: ");
        Recipes.ALL.forEach(r -> sb.append(r.id()).append(' '));
        say(sb.toString().trim());
    }

    private static void onTick() {
        if (session == null || session.isDone()) {
            return;
        }
        handle(session.tick());
        tickCounter++;
        if (!session.isDone() && session.current().seconds() > 0 && tickCounter % DISPLAY_EVERY_TICKS == 0) {
            showActionBar("Варка: " + session.secondsLeft() + " с · " + session.current().title());
        }
    }

    private static void handle(BrewSession.Event event) {
        switch (event) {
            case STEP_DONE -> say("Шаг готов. Дальше: " + session.current().title());
            case FINISHED -> {
                say("Готово! Заберите напиток.");
                session = null;
            }
            case NONE -> { }
        }
    }

    private static void say(String text) {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null) {
            client.player.sendSystemMessage(Component.literal("[Варка] " + text));
        }
    }

    private static void showActionBar(String text) {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null) {
            client.player.sendOverlayMessage(Component.literal(text));
        }
    }
}
