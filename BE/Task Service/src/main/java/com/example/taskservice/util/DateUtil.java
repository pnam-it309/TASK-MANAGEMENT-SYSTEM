package com.example.taskservice.util;

import java.time.*;
import java.util.Date;

public class DateUtil {

    public static LocalDateTime toLocalDateTime(LocalDate date) {
        return date == null ? null : date.atStartOfDay();
    }

    public static LocalDateTime toLocalDateTime(Date date) {
        return date == null ? null : LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }
    
    public static LocalDateTime toLocalDateTime(OffsetDateTime date) {
        return date == null ? null : date.toLocalDateTime();
    }
    
    public static LocalDateTime toLocalDateTime(Instant date) {
        return date == null ? null : LocalDateTime.ofInstant(date, ZoneId.systemDefault());
    }

    public static LocalDate toLocalDate(LocalDateTime date) {
        return date == null ? null : date.toLocalDate();
    }

    public static OffsetDateTime toOffsetDateTime(LocalDate date) {
        return date == null ? null : date.atStartOfDay().atZone(ZoneId.systemDefault()).toOffsetDateTime();
    }
    
    public static OffsetDateTime toOffsetDateTime(LocalDateTime date) {
        return date == null ? null : date.atZone(ZoneId.systemDefault()).toOffsetDateTime();
    }

    public static OffsetDateTime toOffsetDateTime(Instant date) {
        return date == null ? null : date.atZone(ZoneId.systemDefault()).toOffsetDateTime();
    }
    
    public static Instant toInstant(LocalDate date) {
        return date == null ? null : date.atStartOfDay(ZoneId.systemDefault()).toInstant();
    }

    public static Instant toInstant(LocalDateTime date) {
        return date == null ? null : date.atZone(ZoneId.systemDefault()).toInstant();
    }
    
    public static LocalDate nowLocalDate() {
        return LocalDate.now();
    }

    public static LocalDateTime nowLocalDateTime() {
        return LocalDateTime.now();
    }
}
