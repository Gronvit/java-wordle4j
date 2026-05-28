package ru.yandex.practicum;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;


/*
этот класс содержит в себе всю рутину по работе с файлами словарей и с кодировками
    ему нужны методы по загрузке списка слов из файла по имени файла
    на выходе должен быть класс WordleDictionary
 */
public class WordleDictionaryLoader {

    private final PrintWriter log;

    public WordleDictionaryLoader(PrintWriter log) {
        this.log = log;
    }

    /*
     Загружает словарь из текстового файла (UTF-8), оставляет только слова из 5 букв,
     нормализует их (нижний регистр, замена ё на е).
     fileName имя файла словаря
     DictionaryLoadException если файл не найден или пуст
     */
    public WordleDictionary loadFromFile(String fileName) throws DictionaryLoadException {
        List<String> fiveLetterWords = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(fileName), StandardCharsets.UTF_8))) {

            String line;
            int total = 0;
            while ((line = reader.readLine()) != null) {
                total++;
                String normalized = line.trim().toLowerCase().replace('ё', 'е');
                if (normalized.length() == 5 && normalized.chars().allMatch(
                        c -> c >= 'а' && c <= 'я')) {
                    fiveLetterWords.add(normalized);
                }
            }

            log.println("Прочитано строк из файла: " + total);
            log.println("Найдено слов длиной 5 букв: " + fiveLetterWords.size());

        } catch (FileNotFoundException e) {
            log.println("Файл словаря не найден: " + fileName);
            throw new DictionaryLoadException("Файл словаря не найден: " + fileName, e);
        } catch (IOException e) {
            log.println("Ошибка чтения файла словаря: " + e.getMessage());
            throw new DictionaryLoadException("Ошибка чтения словаря: " + e.getMessage(), e);
        }

        if (fiveLetterWords.isEmpty()) {
            throw new DictionaryLoadException("Словарь не содержит слов из 5 букв.");
        }

        return new WordleDictionary(fiveLetterWords);
    }

}
