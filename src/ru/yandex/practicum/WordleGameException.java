package ru.yandex.practicum;

// Базовое игровое исключение (непроверяемое).

public class WordleGameException extends RuntimeException {
    public WordleGameException(String message) {
        super(message);
    }
}
