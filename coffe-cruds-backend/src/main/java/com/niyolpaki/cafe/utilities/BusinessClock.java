package com.niyolpaki.cafe.utilities;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public final class BusinessClock {

    private BusinessClock() {
    }

    public static Instant startOf(LocalDate day) {
        return day.atStartOfDay(ZoneId.systemDefault()).toInstant();
    }
}
