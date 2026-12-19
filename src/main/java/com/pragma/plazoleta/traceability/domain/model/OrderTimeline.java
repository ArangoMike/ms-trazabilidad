package com.pragma.plazoleta.traceability.domain.model;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class OrderTimeline {

    private OrderTimeline() {
    }

    public static List<TraceEntry> from(List<OrderTrace> traces) {
        List<OrderTrace> chronological = traces.stream()
                .sorted(Comparator.comparing(OrderTrace::changedAt))
                .toList();
        List<TraceEntry> entries = new ArrayList<>(chronological.size());
        for (int i = 0; i < chronological.size(); i++) {
            OrderTrace current = chronological.get(i);
            Duration duration = i + 1 < chronological.size()
                    ? Duration.between(current.changedAt(), chronological.get(i + 1).changedAt())
                    : null;
            entries.add(new TraceEntry(current, duration));
        }
        return entries;
    }
}
