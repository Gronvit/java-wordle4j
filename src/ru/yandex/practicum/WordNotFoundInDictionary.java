package ru.yandex.practicum;

// Исключение, возникающее, когда введённое слово отсутствует в словаре.


public class WordNotFoundInDictionary extends WordleGameException {
    public WordNotFoundInDictionary(String message) {
        super(message);
    }
}
