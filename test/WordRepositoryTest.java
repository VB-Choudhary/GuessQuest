package test;

import com.guessquest.game.WordRepository;

/**
 * Unit tests for WordRepository loading and fallback safety.
 */
public class WordRepositoryTest {

    public static void main(String[] args) {
        System.out.println("[Test] Running WordRepositoryTest...");

        WordRepository repo = new WordRepository();

        // 1. Minimum 60 words requirement
        int count = repo.getWordCount();
        assertTrue(count >= 60, "Must contain at least 60 words (Found: " + count + ")");
        System.out.println("  -> Loaded word count: " + count);

        // 2. Minimum 5 categories requirement
        int categoryCount = repo.getCategories().size();
        assertTrue(categoryCount >= 5, "Must contain at least 5 categories (Found: " + categoryCount + ")");
        System.out.println("  -> Categories: " + repo.getCategories());

        // 3. Random word fetch
        WordRepository.WordEntry word = repo.getRandomWord();
        assertTrue(word != null && word.getWord().length() >= 3, "Random word valid");
        assertTrue(repo.getCategories().contains(word.getCategory()), "Category recognized");

        System.out.println("[Test] WordRepositoryTest: All assertions passed!");
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) throw new AssertionError("FAILED: " + msg);
    }
}
