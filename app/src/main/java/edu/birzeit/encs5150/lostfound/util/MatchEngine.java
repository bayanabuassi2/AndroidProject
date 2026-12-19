package edu.birzeit.encs5150.lostfound.util;

import android.content.Context;

import java.util.ArrayList;
import java.util.List;

import edu.birzeit.encs5150.lostfound.model.MatchResult;
import edu.birzeit.encs5150.lostfound.model.Report;

/**
 * PLACEHOLDER - not part of the original project.
 * It stands in for the real MatchEngine (section 6 (Smart Matching))
 * only so that the project can be built and run without it.
 */
public class MatchEngine {

    public static final int MIN_SCORE = 50;
    public static final int MAX_RESULTS = 5;

    private MatchEngine() {
    }

    /** No matches until section 6 is added. */
    public static List<MatchResult> findMatches(Context context, Report report) {
        return new ArrayList<>();
    }
}
