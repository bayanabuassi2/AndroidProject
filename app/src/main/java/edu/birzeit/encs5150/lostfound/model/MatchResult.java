package edu.birzeit.encs5150.lostfound.model;

import java.util.ArrayList;
import java.util.List;

/** A possible match between a lost report and a found report, with its score and reasons. */
public class MatchResult {

    private final Report report;
    private int score;
    private final List<String> reasons = new ArrayList<>();

    public MatchResult(Report report) {
        this.report = report;
    }

    public Report getReport() { return report; }

    public int getScore() { return score; }

    public void add(int points, String reason) {
        score += points;
        reasons.add(reason + " (+" + points + ")");
    }

    public List<String> getReasons() { return reasons; }
}
