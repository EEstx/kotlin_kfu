# учебные работы на kotlin

четыре отдельных проекта. для запуска нужен jdk 21, первый запуск ещё скачивает gradle и зависимости из интернета. установленный отдельно gradle не нужен: в каждой папке есть wrapper.

| папка | что делает |
| --- | --- |
| lagrange-interpolation | окно с точками и полиномом лагранжа |
| matrices | матрицы и операции над ними |
| alchemy-crafter | предметы, инвентарь и рецепты |
| rpg-characters | воин, маг и паладин |

из папки любого проекта в powershell:

```powershell
.\gradlew.bat build
.\gradlew.bat run
```

`build` собирает приложение и запускает проверки через задачу `verify`. отдельно проверки: `.\gradlew.bat verify`. в linux и macos: `sh ./gradlew build` и `sh ./gradlew run`.

подробности есть в readme каждого проекта. результаты запуска записаны в `verification.md`.
