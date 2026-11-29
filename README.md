# Playlist Mod (NeoForge 1.21.1)

1. Скачай официальный MDK NeoForge 1.21.1 (github.com/neoforged/MDK, ветка/тег 1.21.1) и распакуй.
2. В gradle.properties поставь: mod_id=playlistmod, mod_name=Playlist Mod, mod_group_id=com.example.playlistmod
3. Удали из MDK пример кода: src/main/java/com/example/examplemod/ (или как он у тебя называется).
4. Скопируй в MDK папку src/ из этого архива (с заменой). neoforge.mods.toml лежит в src/main/templates/META-INF/
   (если в твоём MDK шаблон лежит в src/main/resources/META-INF/ - положи файл туда).
5. ./gradlew runClient

Треки: <папка игры>/musicmod/tracks/*.ogg   Текст: тот же файл с расширением .lrc
Клавиши: M - плейлист, ] - следующий, J - субтитры. Друг должен иметь ТОЧНО ТАКИЕ ЖЕ .ogg файлы.
