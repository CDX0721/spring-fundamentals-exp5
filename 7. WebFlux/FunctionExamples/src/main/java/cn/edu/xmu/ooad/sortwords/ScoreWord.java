package cn.edu.xmu.ooad.sortwords;

import java.util.List;
import java.util.function.Function;

@FunctionalInterface
public interface ScoreWord {
    public List<String> score(Function<String, Integer> scoreFunction);
}
