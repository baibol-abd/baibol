import java.util.*;
import java.util.regex.*;

public class TextAnalyzer {

  // Функция 1: Умное разбиение на предложения (Smart Sentence Segmentation)
  public static List<String> getSentences(String text) {
    // Защищаем сокращения и десятичные дроби, заменяя точки на плейсхолдеры
    String processed = text.replaceAll("(?i)\\b(Dr|Mr|Ms|Mrs|e\\.g|i\\.e|U\\.S)\\.", "$1_DOT_");
    processed = processed.replaceAll("(\\d+)\\.(\\d+)", "$1_DOT_$2");
    processed = processed.replaceAll("\\.\\.\\.", "_ELLIPSIS_");

    // Разбиваем по . ! ? (но не трогаем плейсхолдеры)
    String[] sentences = processed.split("(?<=[.!?])\\s+");

    List<String> result = new ArrayList<>();
    for (String s : sentences) {
      // Возвращаем точки обратно
      s = s.replace("_DOT_", ".").replace("_ELLIPSIS_", "...").trim();
      if (!s.isEmpty())
        result.add(s);
    }
    return result;
  }

  // Функция 2: Извлечение слов
  public static List<String> getWords(String text) {
    List<String> words = new ArrayList<>();
    Matcher m = Pattern.compile("[a-zA-Z]+(?:'[a-zA-Z]+)?").matcher(text);
    while (m.find()) {
      words.add(m.group().toLowerCase());
    }
    return words;
  }

  // Функция 3: Подсчет слогов (Heuristic Syllable Counter)
  public static int countSyllables(String word) {
    word = word.toLowerCase();
    if (word.length() <= 3)
      return 1;

    // Считаем группы гласных
    Matcher m = Pattern.compile("[aeiouy]+").matcher(word);
    int count = 0;
    while (m.find())
      count++;

    // Убираем "немую" e в конце (кроме -le)
    if (word.endsWith("e") && !word.endsWith("le") && count > 1) {
      count--;
    }
    return Math.max(1, count);
  }

  // Функция 4: Flesch Reading Ease
  public static double getFleschReadingEase(int words, int sentences, int syllables) {
    if (words == 0 || sentences == 0)
      return 0;
    return 206.835 - 1.015 * ((double) words / sentences) - 84.6 * ((double) syllables / words);
  }

  // Функция 5: Flesch-Kincaid Grade Level
  public static double getFleschKincaidGrade(int words, int sentences, int syllables) {
    if (words == 0 || sentences == 0)
      return 0;
    return 0.39 * ((double) words / sentences) + 11.8 * ((double) syllables / words) - 15.59;
  }

  // Функция 6: Type-Token Ratio (TTR)
  public static double getTTR(List<String> words) {
    if (words.isEmpty())
      return 0;
    Set<String> unique = new HashSet<>(words);
    return ((double) unique.size() / words.size()) * 100;
  }

  // Функция 7: Фильтрация стоп-слов
  public static List<String> filterStopWords(List<String> words, Set<String> stopWords) {
    List<String> filtered = new ArrayList<>();
    for (String w : words) {
      if (!stopWords.contains(w))
        filtered.add(w);
    }
    return filtered;
  }

  // Функция 8: Топ N-грамм (2-граммы и 3-граммы)
  public static Map<String, Integer> getTopNGrams(List<String> words, int n) {
    Map<String, Integer> ngrams = new HashMap<>();
    for (int i = 0; i <= words.size() - n; i++) {
      StringBuilder sb = new StringBuilder();
      for (int j = 0; j < n; j++) {
        sb.append(words.get(i + j)).append(j < n - 1 ? " " : "");
      }
      String gram = sb.toString();
      ngrams.put(gram, ngrams.getOrDefault(gram, 0) + 1);
    }
    return ngrams;
  }

  // Функция 9: Анализ тональности с учетом отрицаний (Negation-Aware Sentiment)
  public static int getSentimentScore(List<String> words, Set<String> pos, Set<String> neg, Set<String> negations) {
    int score = 0;
    for (int i = 0; i < words.size(); i++) {
      String word = words.get(i);
      int polarity = pos.contains(word) ? 1 : (neg.contains(word) ? -1 : 0);

      if (polarity != 0) {
        // Ищем отрицание в окне 2 слов перед словом
        boolean isNegated = false;
        for (int j = Math.max(0, i - 2); j < i; j++) {
          if (negations.contains(words.get(j))) {
            isNegated = true;
            break;
          }
        }
        score += isNegated ? polarity * -1 : polarity;
      }
    }
    return score;
  }

  // Функция 10: KWIC (Keyword-in-Context) - Кастомная опция (Бонус)
  public static void printKWIC(List<String> words, String target) {
    System.out.println("\n--- KWIC Concordance for \"" + target + "\" ---");
    for (int i = 0; i < words.size(); i++) {
      if (words.get(i).equalsIgnoreCase(target)) {
        int start = Math.max(0, i - 4);
        int end = Math.min(words.size() - 1, i + 4);
        for (int j = start; j <= end; j++) {
          if (j == i)
            System.out.print(" [" + words.get(j) + "] ");
          else
            System.out.print(" " + words.get(j) + " ");
        }
        System.out.println();
      }
    }
  }

  // Функция 11: Самое длинное/короткое слово
  public static String[] getLongestAndShortest(List<String> words) {
    String longest = "";
    String shortest = words.isEmpty() ? "" : words.get(0);
    for (String w : words) {
      if (w.length() > longest.length())
        longest = w;
      if (w.length() < shortest.length())
        shortest = w;
    }
    return new String[] { longest, shortest };
  }
}