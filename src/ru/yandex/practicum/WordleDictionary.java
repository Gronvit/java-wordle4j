package ru.yandex.practicum;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import java.util.List;

/*
этот класс содержит в себе список слов List<String>
    его методы похожи на методы списка, но учитывают особенности игры
    также этот класс может содержать рутинные функции по сравнению слов, букв и т.д.
 */
public class WordleDictionary {

    private List<String> words;
    private final Random random;

    public WordleDictionary(List<String> words) {
        this.words = Collections.unmodifiableList(new ArrayList<>(words));
        this.random = new Random();
    }

    public int size() {
        return words.size();
    }

    public boolean contains(String word) {
        return words.contains(word);
    }

    // Возвращает случайное слово из словаря.
    public String getRandomWord() {
        if (words.isEmpty()) {
            throw new IllegalStateException("Словарь пуст, невозможно выбрать слово.");
        }
        return words.get(random.nextInt(words.size()));
    }

    // Возвращает полный список слов (немодифицируемый).

    public List<String> getWords() {
        return words;
    }

    /*
     Генерирует подсказку по правилам Wordle:
     '+' – буква на своём месте,
     '^' – буква есть в слове, но не на этой позиции,
     '-' – такой буквы нет в загаданном слове (или все вхождения уже использованы).
     */
    public static String generateHint(String answer, String guess) {
        int len = answer.length();
        char[] hint = new char[len];
        boolean[] usedInAnswer = new boolean[len];

        // Первый проход – точные совпадения
        for (int i = 0; i < len; i++) {
            if (guess.charAt(i) == answer.charAt(i)) {
                hint[i] = '+';
                usedInAnswer[i] = true;
            } else {
                hint[i] = '-'; // временно
            }
        }

        // Второй проход – буквы есть, но на других позициях
        for (int i = 0; i < len; i++) {
            if (hint[i] == '-') {
                char c = guess.charAt(i);
                for (int j = 0; j < len; j++) {
                    if (!usedInAnswer[j] && answer.charAt(j) == c) {
                        hint[i] = '^';
                        usedInAnswer[j] = true;
                        break;
                    }
                }
                // если не нашли – остаётся '-'
            }
        }

        return new String(hint);
    }

}
