package com.marlowefinch.ops;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * The one-line stand-up summary for a date range: the four headline KPIs plus the carrier
 * with the lowest on-time rate and the ticket category with the most tickets.
 * {@code onTimeRate}, {@code worstCarrier} and {@code busiestTicketCategory} are null
 * when the range holds nothing to rank.
 */
public record Summary(
        LocalDate from,
        LocalDate to,
        Double onTimeRate,
        long openTickets,
        BigDecimal revenue,
        long orders,
        String worstCarrier,
        String busiestTicketCategory) {
}
