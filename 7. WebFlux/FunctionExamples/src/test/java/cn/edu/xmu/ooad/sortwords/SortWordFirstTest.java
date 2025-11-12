package cn.edu.xmu.ooad.sortwords;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SortWordFirstTest {

    private List<String> words;

    @BeforeEach
    public void setup(){
        this.words = Arrays.asList("ada","haskell","scala", "java", "rust");
    }

    @Test
    public void rank(){
        List<String> ranked = SortWordFirst.rank(words);
        assertEquals("haskell",ranked.get(0));
        assertEquals("rust",ranked.get(1));
        assertEquals("scala",ranked.get(2));
        assertEquals("java",ranked.get(3));
        assertEquals("ada",ranked.get(4));
        System.out.println(words);
    }

    @Test
    public void rankWithStream(){
        List<String> ranked = SortWordFirst.rankWithStream(words);
        assertEquals("haskell",ranked.get(0));
        assertEquals("rust",ranked.get(1));
        assertEquals("scala",ranked.get(2));
        assertEquals("java",ranked.get(3));
        assertEquals("ada",ranked.get(4));
        System.out.println(words);
    }

    @Test
    public void rankWithComparator(){
        List<String> ranked = SortWordFirst.rankWithComparator(words, SortWordFirst.scoreComparator);
        assertEquals("haskell",ranked.get(0));
        assertEquals("rust",ranked.get(1));
        assertEquals("scala",ranked.get(2));
        assertEquals("java",ranked.get(3));
        assertEquals("ada",ranked.get(4));
        System.out.println(words);
    }

    @Test
    public void rankWithLambdaScoreFunction(){
        //非a字母数计分
        Function<String, Integer> scoreFunction =
                w -> w.replaceAll("a", "").length();
        List<String> ranked = SortWordFirst.rankWithScoreFunc(this.words, scoreFunction);
        assertEquals("haskell",ranked.get(0));
        assertEquals("rust",ranked.get(1));
        assertEquals("scala",ranked.get(2));
        assertEquals("java",ranked.get(3));
        assertEquals("ada",ranked.get(4));
        System.out.println(words);
    }

    @Test
    public void rankWithLambdaScoreFunctionGivenNewScoreFunc(){
        //非a字母数计分，包含c+5,包含s-7
        Function<String, Integer> scoreFunction =
                w -> {
                    int base = w.replaceAll("a", "").length();
                    int bonus = w.contains("c")?5:0;
                    int penalty = w.contains("s")?7:0;
                    return base + bonus - penalty;
                };
        List<String> ranked = SortWordFirst.rankWithScoreFunc(this.words, scoreFunction);
        assertEquals("java",ranked.get(0));
        assertEquals("ada",ranked.get(1));
        assertEquals("scala",ranked.get(2));
        assertEquals("haskell",ranked.get(3));
        assertEquals("rust",ranked.get(4));
        System.out.println(words);
    }

    @Test
    public void highScoreWords(){
        Function<String, Integer> scoreFunction =
                w -> {
                    int base = w.replaceAll("a", "").length();
                    int bonus = w.contains("c")?5:0;
                    int penalty = w.contains("s")?7:0;
                    return base + bonus - penalty;
                };
        List<String> highWords = SortWordFirst.highScoreWords(this.words, scoreFunction, 1);
        assertEquals("java",highWords.get(0));
        assertEquals(1, highWords.size());

        highWords = SortWordFirst.highScoreWords(this.words, scoreFunction, 0);
        assertEquals("java",highWords.get(0));
        assertEquals("ada",highWords.get(1));
        assertEquals("scala",highWords.get(2));
        assertEquals(3, highWords.size());

        highWords = SortWordFirst.highScoreWords(this.words, scoreFunction, 5);
        assertEquals(0, highWords.size());
    }


    @Test
    public void scoreWords(){
        Function<String, Integer> scoreFunction =
                w -> {
                    int base = w.replaceAll("a", "").length();
                    int bonus = w.contains("c")?5:0;
                    int penalty = w.contains("s")?7:0;
                    return base + bonus - penalty;
                };
        FiltWord filtWordFunc = SortWordFirst.highScoreWords(this.words, scoreFunction);
        List<String> highWords = filtWordFunc.filter(1);

        assertEquals("java",highWords.get(0));
        assertEquals(1, highWords.size());

        highWords = filtWordFunc.filter(0);
        assertEquals("java",highWords.get(0));
        assertEquals("ada",highWords.get(1));
        assertEquals("scala",highWords.get(2));
        assertEquals(3, highWords.size());

        highWords = filtWordFunc.filter(5);
        assertEquals(0, highWords.size());
    }

    @Test
    public void highScoreWordsCurry(){
        Function<String, Integer> scoreFunction =
                w -> {
                    int base = w.replaceAll("a", "").length();
                    int bonus = w.contains("c")?5:0;
                    int penalty = w.contains("s")?7:0;
                    return base + bonus - penalty;
                };
        Function<Function<String, Integer>, Function<Integer, List<String>>> wordFunc = SortWordFirst.highScoreWordsCurry(this.words);
        Function<Integer, List<String>> highScoreFunc = wordFunc.apply(scoreFunction);
        List<String> highWords = highScoreFunc.apply(1);
        assertEquals("java",highWords.get(0));
        assertEquals(1, highWords.size());

        Function<String, Integer> oldScoreFunction = w -> w.replaceAll("a", "").length();
        highScoreFunc = wordFunc.apply(oldScoreFunction);
        highWords = highScoreFunc.apply(0);
        assertEquals("haskell",highWords.get(0));
        assertEquals("rust",highWords.get(1));
        assertEquals("scala",highWords.get(2));
        assertEquals("java",highWords.get(3));
        assertEquals("ada",highWords.get(4));

        assertEquals(5, highWords.size());

        highWords = SortWordFirst.highScoreWordsCurry(this.words).apply(scoreFunction).apply(5);
        assertEquals(0, highWords.size());
    }

}
