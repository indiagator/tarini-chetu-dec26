package com.tarini.shared;

import java.util.List;

/** Each module except core implements this as a Spring bean; Integration's dashboard shows the numbers. */
public interface SummaryProvider {

    /** Up to three numbers that matter to the signed-in person. */
    List<Figure> summary();

    record Figure(String label, String value, String link) {}
}
