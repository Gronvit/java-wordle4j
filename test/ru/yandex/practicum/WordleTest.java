package ru.yandex.practicum;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

class WordleTest {

    private PrintWriter log;
    private WordleDictionary dictionary;
    private WordleGame game;

    @BeforeEach
    void setUp() {
        log = new PrintWriter(System.out, true);
        dictionary = new WordleDictionary(Arrays.asList(
                "герой", "гонец", "огонь", "океан", "мороз", "ветер", "аббат", "парад", "замок", "танец"));
        game = new WordleGame(dictionary, log, "герой");
    }

    // --------------------- Wordle.normalizeWord -------------------------

    @Test
    @DisplayName("Нормализация: нижний регистр и замена ё на е")
    void normalizeWord_shouldConvertToLowercaseAndReplaceYo() {
        assertEquals("привет", Wordle.normalizeWord("ПрИвЕт"));
        assertEquals("еж", Wordle.normalizeWord("ёж"));
        assertEquals("ежики", Wordle.normalizeWord("ЁжИкИ"));
        assertEquals("", Wordle.normalizeWord(""));
        assertEquals("", Wordle.normalizeWord(null));
    }

    // --------------------- WordleDictionary -----------------------------

    @Test
    @DisplayName("Словарь содержит переданные слова")
    void dictionaryContainsGivenWords() {
        assertTrue(dictionary.contains("герой"));
        assertTrue(dictionary.contains("гонец"));
        assertFalse(dictionary.contains("слово"));
    }

    @Test
    @DisplayName("Размер словаря соответствует количеству слов")
    void sizeMatchesInputList() {
        assertEquals(10, dictionary.size());
    }

    @Test
    @DisplayName("Случайное слово берётся из словаря")
    void randomWordIsFromDictionary() {
        String word = dictionary.getRandomWord();
        assertTrue(dictionary.contains(word));
    }

    @Test
    @DisplayName("Пустой словарь выбрасывает исключение при запросе случайного слова")
    void randomWordFromEmptyDictionaryThrowsException() {
        WordleDictionary emptyDict = new WordleDictionary(Collections.emptyList());
        assertThrows(IllegalStateException.class, emptyDict::getRandomWord);
    }

    // ---- Тесты generateHint ----

    @Test
    @DisplayName("Полное совпадение даёт +++++")
    void allExactMatches() {
        String hint = WordleDictionary.generateHint("герой", "герой");
        assertEquals("+++++", hint);
    }

    @Test
    @DisplayName("Все буквы не на своих местах, но присутствуют -> ^^^^^")
    void allLettersInWrongPlace() {
        String hint = WordleDictionary.generateHint("герой", "йогер");
        assertEquals("^^^^^", hint);
    }

    @Test
    @DisplayName("Буквы отсутствуют в ответе -> -----")
    void lettersNotInAnswer() {
        String hint = WordleDictionary.generateHint("герой", "аббат");
        assertEquals("-----", hint);
    }

    @Test
    @DisplayName("Смешанная подсказка +^-^-")
    void mixedHint() {
        String hint = WordleDictionary.generateHint("герой", "гонец");
        assertEquals("+^-^-", hint);
    }

    @Test
    @DisplayName("Повторяющиеся буквы в ответе корректно обрабатываются")
    void repeatedLettersInAnswer() {
        String hint = WordleDictionary.generateHint("комок", "океан");
        assertEquals("^^---", hint);
    }

    // --------------------- WordleGame -----------------------------------

    @Test
    @DisplayName("Верный ответ сразу – выигрыш")
    void correctGuessWins() throws WordNotFoundInDictionary {
        game.guess("герой");
        assertTrue(game.isWin());
        assertTrue(game.isGameOver());
        assertFalse(game.isLost());
    }

    @Test
    @DisplayName("Неверное слово вызывает WordNotFoundInDictionary")
    void guessNotInDictionaryThrowsException() {
        assertThrows(WordNotFoundInDictionary.class, () -> game.guess("слово"));
    }

    @Test
    @DisplayName("Шаги уменьшаются после правильного хода")
    void stepsDecreaseOnValidGuess() throws WordNotFoundInDictionary {
        assertEquals(6, game.getRemainingSteps());
        game.guess("гонец");
        assertEquals(5, game.getRemainingSteps());
    }

    @Test
    @DisplayName("При исчерпании попыток наступает проигрыш")
    void loseWhenOutOfSteps() throws WordNotFoundInDictionary {
        List<String> words = Arrays.asList("гонец", "огонь", "океан", "мороз", "ветер", "аббат");
        for (String w : words) {
            game.guess(w);
        }
        assertTrue(game.isLost());
        assertTrue(game.isGameOver());
        assertFalse(game.isWin());
    }

    @Test
    @DisplayName("Подсказка с пустой историей возвращает слово из словаря")
    void hintWithEmptyHistoryReturnsWordFromDictionary() {
        String hint = game.getHint();
        assertNotNull(hint);
        assertTrue(dictionary.contains(hint));
    }

    @Test
    @DisplayName("Подсказка учитывает предыдущие ходы")
    void hintFiltersBasedOnHistory() throws WordNotFoundInDictionary {
        game.guess("гонец");
        String hint = game.getHint();
        String feedback = WordleDictionary.generateHint(hint, "гонец");
        assertEquals("+^-^-", feedback);
        assertNotEquals("гонец", hint);
    }

    @Test
    @DisplayName("Одно и то же слово не выдаётся дважды в подсказках")
    void hintDoesNotRepeat() {
        String first = game.getHint();
        String second = game.getHint();
        if (second != null) {
            assertNotEquals(first, second);
        }
    }

    @Test
    @DisplayName("Метод getAnswer возвращает загаданное слово")
    void getAnswerReturnsCorrectWord() {
        assertEquals("герой", game.getAnswer());
    }

    // --------------------- WordleDictionaryLoader -----------------------

    @Test
    @DisplayName("Загрузка из файла отбирает только пятибуквенные слова")
    void loadFromFileFiltersFiveLetterWords(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("test_dict.txt");
        String content = "аббат\nгерой\nгонец\nслово\nдлинноеслово\nкоротк\nёжики\nЕль\nМосква\n12345\n";
        Files.writeString(file, content, StandardCharsets.UTF_8);

        WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
        WordleDictionary dict = loader.loadFromFile(file.toString());

        // Только слова длиной 5 букв: аббат, герой, гонец, ежики
        assertEquals(5, dict.size());
        assertTrue(dict.contains("аббат"));
        assertTrue(dict.contains("герой"));
        assertTrue(dict.contains("гонец"));
        assertTrue(dict.contains("ежики"));
        assertFalse(dict.contains("москва"));
    }

    @Test
    @DisplayName("Исключение при отсутствии файла")
    void fileNotFoundThrowsException() {
        WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
        assertThrows(DictionaryLoadException.class, () -> loader.loadFromFile("nonexistent.txt"));
    }

    @Test
    @DisplayName("Исключение, если в файле нет слов из 5 букв")
    void noFiveLetterWordsThrowsException(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("empty_dict.txt");
        Files.writeString(file, "длинное\nкоротк\n", StandardCharsets.UTF_8);
        WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
        assertThrows(DictionaryLoadException.class, () -> loader.loadFromFile(file.toString()));
    }
}
