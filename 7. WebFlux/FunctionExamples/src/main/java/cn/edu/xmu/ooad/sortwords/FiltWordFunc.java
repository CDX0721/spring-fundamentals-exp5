package cn.edu.xmu.ooad.sortwords;

@FunctionalInterface
public interface FiltWordFunc {
    ScoreWord filter(int score);
}
