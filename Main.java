import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== TEXT ANALYZER ===");
        System.out.print("Enter the path to the text file (e.g., article_input.txt): ");
        String filePath = scanner.nextLine();

        String text;
        try {
            text = new String(Files.readAllBytes(Paths.get(filePath)));
        } catch (IOException e) {
            System.out.println("Error reading file. Make sure it exists.");
            return;
        }

        // Загрузка ресурсов (создайте эти файлы в папке с проектом)
        Set<String> stopWords = loadSet("resources/stopwords.txt");
        Set<String> posWords = loadSet("resources/positive.txt");
        Set<String> negWords = loadSet("resources/negative.txt");
        Set<String> negations = new HashSet<>(
                Arrays.asList("not", "never", "no", "hardly", "don't", "doesn't", "isn't", "wasn't", "weren't"));

        List<String> sentences = TextAnalyzer.getSentences(text);
        List<String> allWords = TextAnalyzer.getWords(text);
        List<String> filteredWords = TextAnalyzer.filterStopWords(allWords, stopWords);

        int totalWords = allWords.size();
        int totalSentences = sentences.size();
        int totalSyllables = 0;
        for (String w : allWords)
            totalSyllables += TextAnalyzer.countSyllables(w);

        while (true) {
            System.out.println("\n--- MENU ---");
            System.out.println("1. Total word count");
            System.out.println("2. Unique word count");
            System.out.println("3. Average word length");
            System.out.println("4. Sentence count");
            System.out.println("5. Most frequent words");
            System.out.println("6. Longest word");
            System.out.println("7. Shortest word");
            System.out.println("8. Custom Option: Generate Full Analysis Report (or type 'kwic')");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    System.out.println("Total words: " + totalWords);
                    break;
                case "2":
                    System.out.println("Unique words: " + new HashSet<>(allWords).size());
                    break;
                case "3":
                    double avgLen = allWords.stream().mapToInt(String::length).average().orElse(0);
                    System.out.printf("Average word length: %.2f\n", avgLen);
                    break;
                case "4":
                    System.out.println("Sentences: " + totalSentences);
                    break;
                case "5":
                    System.out.println("Top words (excluding stop-words):");
                    Map<String, Integer> freq = new HashMap<>();
                    for (String w : filteredWords)
                        freq.put(w, freq.getOrDefault(w, 0) + 1);
                    freq.entrySet().stream()
                            .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                            .limit(5)
                            .forEach(e -> System.out.println("  " + e.getKey() + " (" + e.getValue() + ")"));
                    break;
                case "6":
                    System.out.println("Longest word: " + TextAnalyzer.getLongestAndShortest(allWords)[0]);
                    break;
                case "7":
                    System.out.println("Shortest word: " + TextAnalyzer.getLongestAndShortest(allWords)[1]);
                    break;
                case "8":
                    System.out.print("Enter a word for KWIC (or press Enter to generate full report): ");
                    String kwicTarget = scanner.nextLine();
                    if (kwicTarget.isEmpty()) {
                        generateReport(filePath, text, allWords, sentences, totalSyllables, stopWords, posWords,
                                negWords, negations);
                    } else {
                        TextAnalyzer.printKWIC(allWords, kwicTarget);
                    }
                    break;
                case "0":
                    System.out.println("Exiting...");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    // Вспомогательный метод для загрузки слов из файлов
    private static Set<String> loadSet(String path) {
        try {
            return new HashSet<>(Files.readAllLines(Paths.get(path)));
        } catch (IOException e) {
            System.out.println("Warning: Could not load " + path + ". Using empty set.");
            return new HashSet<>();
        }
    }

    // Метод генерации полного отчета (сохраняет в файл)
    private static void generateReport(String fileName, String text, List<String> words,
            List<String> sentences, int syllables,
            Set<String> stopWords, Set<String> pos, Set<String> neg, Set<String> negations) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== TEXT ANALYSIS REPORT ===\n");
        sb.append("Source File: ").append(fileName).append("\n\n");

        // 1. Структурные метрики
        sb.append("--- 1. STRUCTURAL METRICS ---\n");
        sb.append("Characters (with spaces):    ").append(text.length()).append("\n");
        sb.append("Characters (no spaces):      ").append(text.replaceAll("\\s", "").length()).append("\n");
        sb.append("Alphabetic Words:            ").append(words.size()).append("\n");
        sb.append("Sentences:                   ").append(sentences.size()).append("\n");
        double avgSentLen = sentences.isEmpty() ? 0 : (double) words.size() / sentences.size();
        sb.append(String.format("Avg. Sentence Length:        %.2f words\n\n", avgSentLen));

        // 2. Читабельность
        sb.append("--- 2. READABILITY & VOCABULARY ---\n");
        sb.append("Estimated Syllables:         ").append(syllables).append("\n");
        double fre = TextAnalyzer.getFleschReadingEase(words.size(), sentences.size(), syllables);
        sb.append(String.format("Flesch Reading Ease:         %.2f / 100\n", fre));
        double fk = TextAnalyzer.getFleschKincaidGrade(words.size(), sentences.size(), syllables);
        sb.append(String.format("Flesch-Kincaid Grade:        %.2f\n", fk));
        sb.append("Unique Words:                ").append(new HashSet<>(words).size()).append("\n");
        sb.append(String.format("Vocabulary Richness (TTR):   %.2f%%\n\n", TextAnalyzer.getTTR(words)));

        // 3. Ключевые слова и N-граммы
        sb.append("--- 3. TOP KEYWORDS & PHRASES (EXCLUDING STOP-WORDS) ---\n");
        List<String> filtered = TextAnalyzer.filterStopWords(words, stopWords);
        Map<String, Integer> freq = new HashMap<>();
        for (String w : filtered)
            freq.put(w, freq.getOrDefault(w, 0) + 1);
        sb.append("Top Words: ");
        freq.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(5)
                .forEach(e -> sb.append(e.getKey()).append(" (").append(e.getValue()).append("), "));
        sb.append("\n");

        Map<String, Integer> bigrams = TextAnalyzer.getTopNGrams(filtered, 2);
        sb.append("Top 2-Grams: ");
        bigrams.entrySet().stream()
                .filter(e -> e.getValue() > 1)
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(3)
                .forEach(e -> sb.append("\"").append(e.getKey()).append("\" (").append(e.getValue()).append("), "));
        sb.append("\n\n");

        // 4. Тональность
        sb.append("--- 4. SENTIMENT & TONE ANALYSIS ---\n");
        int sentimentScore = TextAnalyzer.getSentimentScore(words, pos, neg, negations);
        sb.append("Net Sentiment Score: ").append(sentimentScore >= 0 ? "+" : "").append(sentimentScore);
        sb.append(sentimentScore > 0 ? " (POSITIVE)\n" : (sentimentScore < 0 ? " (NEGATIVE)\n" : " (NEUTRAL)\n"));

        // Сохранение в файл
        try {
            Files.write(Paths.get("analysis_report.txt"), sb.toString().getBytes());
            System.out.println("\nReport successfully saved to 'analysis_report.txt'");
        } catch (IOException e) {
            System.out.println("Error saving report: " + e.getMessage());
        }
    }
}