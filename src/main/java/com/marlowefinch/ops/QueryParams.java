package com.marlowefinch.ops;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Shared validation of the query parameters that reach the repositories (TODO-232).
 * Problems are collected into one list so a request reports everything wrong at once.
 */
public final class QueryParams {

    public static final int MAX_SPAN_DAYS = 366;
    public static final int MIN_LIMIT = 1;
    public static final int MAX_LIMIT = 500;

    private QueryParams() {
    }

    /** Validates from/to only; throws {@link InvalidRequestException} on any problem. */
    public static DateRange dateRange(String from, String to, Clock clock) {
        List<String> errors = new ArrayList<>();
        DateRange range = dateRange(from, to, clock, errors);
        throwIfAny(errors);
        return range;
    }

    /**
     * Validates from/to, appending problems to {@code errors}. Returns null if any problem
     * was found. The span is counted as ChronoUnit.DAYS.between(from, to), so it must be
     * at most 366 (2026-01-01..2027-01-02 is accepted; one day further is rejected).
     */
    public static DateRange dateRange(String from, String to, Clock clock, List<String> errors) {
        LocalDate today = LocalDate.now(clock);
        LocalDate start = parse(from, "from", today.minusDays(DateRange.DEFAULT_DAYS), errors);
        LocalDate end = parse(to, "to", today, errors);
        if (start == null || end == null) {
            return null;
        }
        if (start.isAfter(end)) {
            errors.add("from must be on or before to");
            return null;
        }
        if (ChronoUnit.DAYS.between(start, end) > MAX_SPAN_DAYS) {
            errors.add("the range may span at most 366 days");
            return null;
        }
        return new DateRange(start, end);
    }

    /** Blank or missing gives {@code defaultValue}; otherwise an integer in 1..500, else an error is recorded and 0 returned. */
    public static int limit(String limit, int defaultValue, List<String> errors) {
        if (limit == null || limit.isBlank()) {
            return defaultValue;
        }
        try {
            int value = Integer.parseInt(limit.trim());
            if (value >= MIN_LIMIT && value <= MAX_LIMIT) {
                return value;
            }
        } catch (NumberFormatException e) {
            // falls through to the error below
        }
        errors.add("limit must be an integer between 1 and 500");
        return 0;
    }

    public static void throwIfAny(List<String> errors) {
        if (!errors.isEmpty()) {
            throw new InvalidRequestException(errors);
        }
    }

    private static LocalDate parse(String value, String name, LocalDate defaultValue, List<String> errors) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            errors.add(name + " must be an ISO date (YYYY-MM-DD)");
            return null;
        }
    }
}
