# Mod-ai

Fabric-мод для Minecraft 26.3: друг-помощник, который следует за игроком, сражается, добывает ресурсы, крафтит и выполняет команды из чата.

## Команды в чате

Команды начинаются со слова «друг»:

- `друг, следуй` / `друг, иди` — идти за игроком
- `друг, стой` / `друг, жди` — остановиться
- `друг, атакуй` — сражаться с мобами рядом
- `друг, копай камень`, `руби дуб`, `добывай уголь` — добыча ресурсов
- `друг, крафти деревянную кирку` — скрафтить предмет
- `друг, принеси уголь` — принести предмет

Реплики друга подбираются по ситуации из заготовленного списка, без нейросети.

## Структура

- `src/main/java/dev/modai/friend/logic/` — разбор команд и выбор реплик (чистая Java, без Minecraft)
- `src/main/java/dev/modai/friend/FriendMod.java` — точка входа Fabric-мода
- `src/test/java/.../LogicSelfTest.java` — самопроверка логики
- `build.gradle.kts`, `gradle.properties` — сборка через Fabric Loom 1.17, Java 25

## Статус

- Готово: разбор команд, подбор реплик, самопроверка логики.
- Не готово: сущность друга (поведение, следование, бой, добыча, крафт) и подписка на чат через Fabric API.
- Сборка Minecraft-части требует доступа к `maven.fabricmc.net` и `piston-data.mojang.com`.

## Проверка логики

```
javac -d out src/main/java/dev/modai/friend/logic/*.java src/test/java/dev/modai/friend/logic/LogicSelfTest.java
java -ea -cp out dev.modai.friend.logic.LogicSelfTest
```

## Сборка мода

```
./gradlew build
```

Нужен JDK 25. Файл мода появится в `build/libs/`.
