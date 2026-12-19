package com.airtribe.meditrack.interfaces;

/** Something that can be matched against a free-text search keyword. */
public interface Searchable {

    /** Text this object exposes to search (name, specialization, ...). */
    String getSearchableText();

    /** Default: case-insensitive "contains" match against {@link #getSearchableText()}. */
    default boolean matches(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return false;
        }
        return getSearchableText().toLowerCase().contains(keyword.trim().toLowerCase());
    }
}
