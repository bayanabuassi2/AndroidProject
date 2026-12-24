package edu.birzeit.encs5150.lostfound.util;

import android.content.Context;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import edu.birzeit.encs5150.lostfound.data.db.ReportDao;
import edu.birzeit.encs5150.lostfound.model.MatchResult;
import edu.birzeit.encs5150.lostfound.model.Report;

/**
 * Smart matching between LOST and FOUND reports. Our own rules, no AI service.
 *
 *   Same category ........................... +40
 *   Same campus location .................... +25
 *   Each shared keyword (title/description) . +10 (max +30)
 *   Found 1 day before to 14 days after lost  +10
 *
 * A report is a "Possible Match" when the score is at least 50.
 * Example: change the location of a report and the +25 disappears,
 * so the match can drop below 50 and leave the list.
 */
public class MatchEngine {

    public static final int MIN_SCORE = 50;
    public static final int MAX_RESULTS = 5;

    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
            "the", "and", "with", "for", "near", "from", "this", "that", "was", "were", "has", "have",
            "had", "inside", "into", "left", "some", "few", "its", "his", "her", "our", "your", "lost",
            "found", "item", "next", "after", "during", "around", "there", "them", "they", "you", "not",
            "but", "are", "one", "two", "very", "on", "in", "at", "of"));

    private MatchEngine() {
    }

    /** Possible matches of the other type for a report, best first. */
    public static List<MatchResult> findMatches(Context context, Report report) {
        String otherType = report.isLost() ? Report.TYPE_FOUND : Report.TYPE_LOST;
        List<Report> candidates = new ReportDao(context).getOpenOfType(otherType, report.getId());
        List<MatchResult> results = new ArrayList<>();
        for (Report candidate : candidates) {
            MatchResult m = score(report, candidate);
            if (m.getScore() >= MIN_SCORE) {
                results.add(m);
            }
        }
        Collections.sort(results, (a, b) -> b.getScore() - a.getScore());
        return results.size() > MAX_RESULTS ? results.subList(0, MAX_RESULTS) : results;
    }

    /** Score of "candidate" for "report". */
    public static MatchResult score(Report report, Report candidate) {
        MatchResult m = new MatchResult(candidate);
        if (report.getCategoryId() == candidate.getCategoryId()) {
            m.add(40, "Same category");
        }
        if (report.getLocationId() == candidate.getLocationId()) {
            m.add(25, "Same campus location");
        }
        Set<String> common = keywords(report);
        common.retainAll(keywords(candidate));
        if (!common.isEmpty()) {
            List<String> words = new ArrayList<>(common);
            int points = Math.min(30, words.size() * 10);
            m.add(points, "Keywords: " + android.text.TextUtils.join(", ", words.subList(0, Math.min(3, words.size()))));
        }
        Report lost = report.isLost() ? report : candidate;
        Report found = report.isLost() ? candidate : report;
        int days = DateUtils.daysBetween(lost.getItemDate(), found.getItemDate());
        if (days >= -1 && days <= 14) {
            m.add(10, "Dates are close (" + Math.abs(days) + " day" + (Math.abs(days) == 1 ? "" : "s") + ")");
        }
        return m;
    }

    /** Words of 3+ letters from the title and description, without common words. */
    static Set<String> keywords(Report r) {
        Set<String> set = new LinkedHashSet<>();
        String text = (r.getTitle() + " " + r.getDescription()).toLowerCase(Locale.ROOT);
        for (String w : text.split("[^\\p{L}\\p{N}]+")) {
            if (w.length() >= 3 && !STOP_WORDS.contains(w)) {
                set.add(w);
            }
        }
        return set;
    }
}
