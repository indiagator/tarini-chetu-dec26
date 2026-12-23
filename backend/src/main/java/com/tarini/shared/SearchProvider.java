package com.tarini.shared;

import java.util.List;
import java.util.UUID;

/** Each module except core implements this as a Spring bean; Integration's search box asks them all. */
public interface SearchProvider {

    /** Only what the signed-in person may open, at most {@code limit} hits. */
    List<Hit> search(String text, int limit);

    /** @param link the page in the React app, for example {@code /orders/123} */
    record Hit(String type, UUID id, String title, String subtitle, String link) {}
}
