package ru.yandex.practicum;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;


/*
в главном классе нам нужно:
    создать лог-файл (он должен передаваться во все классы)
    создать загрузчик словарей WordleDictionaryLoader
    загрузить словарь WordleDictionary с помощью класса WordleDictionaryLoader
    затем создать игру WordleGame и передать ей словарь
    вызвать игровой метод в котором в цикле опрашивать пользователя и передавать информацию в игру
    вывести состояние игры и конечный результат
 */
public class Wordle {

    private static final String DICTIONARY_FILE = "words_ru.txt";
    private static final String LOG_FILE = "words_log.txt";

    public static void main(String[] args) {
        // Создаём лог-файл и направляем туда все служебные сообщения
        try (PrintWriter log = new PrintWriter(
                new OutputStreamWriter(
                        new FileOutputStream(LOG_FILE, true), StandardCharsets.UTF_8), true)) {

            // Загрузка словаря
            WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
            WordleDictionary dictionary = loader.loadFromFile(DICTIONARY_FILE);
            log.println("Словарь загружен. Слов из 5 букв: " + dictionary.size());

            // Создаём игру
            WordleGame game = new WordleGame(dictionary, log);

            // Игровой цикл
            Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
            System.out.println("Добро пожаловать в Wordle!");
            System.out.println("Загадано слово из 5 букв. У вас 6 попыток.");
            System.out.println("Для подсказки просто нажмите Enter.");

            while (!game.isGameOver()) {
                System.out.print("Введите слово (или Enter для подсказки): ");
                String input = scanner.nextLine().trim();

                if (input.isEmpty()) {
                    // Запрос подсказки
                    String hint = game.getHint();
                    if (hint == null) {
                        System.out.println("К сожалению, подсказок больше нет. Попробуйте сами.");
                    } else {
                        System.out.println("Подсказка: " + hint);
                    }
                    continue;
                }

                // Нормализация ввода
                String normalized = normalizeWord(input);
                if (normalized.length() != 5) {
                    System.out.println("Слово должно состоять из 5 букв. Попробуйте ещё раз.");
                    continue;
                }

                try {
                    String hint = game.guess(normalized);
                    System.out.println(hint);
                    if (game.isWin()) {
                        System.out.println("Поздравляем! Вы угадали слово «" + game.getAnswer() + "»!");
                        break;
                    }
                    if (game.isLost()) {
                        System.out.println("Вы проиграли. Загаданное слово: " + game.getAnswer());
                        break;
                    }
                } catch (WordNotFoundInDictionary e) {
                    System.out.println(e.getMessage());
                    // Ход не засчитывается
                }
            }

            if (game.isGameOver() && !game.isWin() && !game.isLost()) {
                // на всякий случай, хотя такого быть не должно
                System.out.println("Игра завершена. Загаданное слово: " + game.getAnswer());
            }

        } catch (DictionaryLoadException e) {
            System.err.println("Критическая ошибка при загрузке словаря: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Непредвиденная ошибка. Подробности в лог-файле.");
            e.printStackTrace();
        }
    }


    // Нормализация слова: приведение к нижнему регистру и замена 'ё' на 'е'.
    static String normalizeWord(String raw) {
        if (raw == null) return "";
        return raw.toLowerCase().replace('ё', 'е');
    }

}
