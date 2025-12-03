package cn.edu.xmu.ooad.sortwords;

import java.util.List;

@FunctionalInterface
public interface FiltWord {
    List<String> filter(int score);
}
