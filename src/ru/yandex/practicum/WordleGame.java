package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.*;


/*
в этом классе хранится словарь и состояние игры
    текущий шаг
    всё что пользователь вводил
    правильный ответ

в этом классе нужны методы, которые
    проанализируют совпадение слова с ответом
    предложат слово-подсказку с учётом всего, что вводил пользователь ранее

не забудьте про специальные типы исключений для игровых и неигровых ошибок
 */
public class WordleGame {

    private final String answer;
    private int steps;
    private final WordleDictionary dictionary;
    private final List<GuessRecord> history;
    private final Set<String> offeredHints;
    private final PrintWriter log;

    // Создаёт новую игру: загадывает случайное слово и устанавливает 6 попыток.
    public WordleGame(WordleDictionary dictionary, PrintWriter log) {
        this.dictionary = dictionary;
        this.answer = dictionary.getRandomWord();
        this.steps = 6;
        this.history = new ArrayList<>();
        this.offeredHints = new HashSet<>();
        this.log = log;
        log.println("Загадано слово: " + answer);
    }

    // Конструктор для тестов
    public WordleGame(WordleDictionary dictionary, PrintWriter log, String answer) {
        this.dictionary = dictionary;
        this.answer = answer;
        this.steps = 6;
        this.history = new ArrayList<>();
        this.offeredHints = new HashSet<>();
        this.log = log;
        log.println("Загадано слово (тестовый режим): " + answer);
    }

    /*
     Обработка хода игрока.
     word нормализованное слово (уже должно быть в словаре)
     WordNotFoundInDictionary если слова нет в словаре
     */
    public String guess(String word) throws WordNotFoundInDictionary {
        if (!dictionary.contains(word)) {
            throw new WordNotFoundInDictionary("Слово «" + word + "» отсутствует в словаре.");
        }

        String hint = WordleDictionary.generateHint(answer, word);
        history.add(new GuessRecord(word, hint));
        steps--;
        log.println("Ход: " + word + " -> " + hint + " (осталось попыток: " + steps + ")");
        return hint;
    }

    /*
     Предлагает слово-подсказку, удовлетворяющее всем предыдущим результатам.
     Исключает ранее предложенные подсказки.
     */
    public String getHint() {
        List<String> candidates = new ArrayList<>();

        for (String candidate : dictionary.getWords()) {
            if (offeredHints.contains(candidate)) {
                continue;
            }
            boolean fits = true;
            for (GuessRecord record : history) {
                String expectedHint = record.hint;
                String actualHint = WordleDictionary.generateHint(candidate, record.word);
                if (!expectedHint.equals(actualHint)) {
                    fits = false;
                    break;
                }
            }
            if (fits) {
                candidates.add(candidate);
            }
        }

        if (candidates.isEmpty()) {
            return null;
        }

        String hint = candidates.get(new Random().nextInt(candidates.size()));
        offeredHints.add(hint);
        log.println("Подсказка: " + hint);
        return hint;
    }

    public boolean isWin() {
        if (history.isEmpty()) return false;
        GuessRecord last = history.get(history.size() - 1);
        return last.word.equals(answer);
    }

    public boolean isLost() {
        return steps == 0 && !isWin();
    }

    public boolean isGameOver() {
        return isWin() || isLost();
    }

    public int getRemainingSteps() {
        return steps;
    }

    public String getAnswer() {
        return answer;
    }

    // Вспомогательный класс для хранения истории ходов
    private static class GuessRecord {
        final String word;
        final String hint;

        GuessRecord(String word, String hint) {
            this.word = word;
            this.hint = hint;
        }
    }

}
