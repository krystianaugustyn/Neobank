package io.github.krysteq.neobank.transfers;

import java.util.List;

public record PageResponse<T>(
        List<T> items,
        int page,
        int size,
        long totalElements
) {
}
