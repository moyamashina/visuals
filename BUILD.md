# Сборка jar

## Вариант 1: GitHub (без установки чего-либо)
1. Создай пустой репозиторий на github.com и загрузи в него все файлы проекта (Add file -> Upload files, перетащи содержимое папки, включая .github).
2. Открой вкладку Actions -> build -> дождись зеленой галочки (1-3 мин).
3. Внутри запуска, раздел Artifacts: скачай visuals-jar -> внутри visuals-1.0.0.jar.
4. Положи jar в .minecraft/mods вместе с Fabric API 0.119.2+1.21.4.

## Вариант 2: локально
Нужны JDK 21 и Gradle 8.12+:
    gradle build
Jar: build/libs/visuals-1.0.0.jar
