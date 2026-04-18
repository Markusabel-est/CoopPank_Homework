package com.cooppank.loanapproval.validation;

import java.time.DateTimeException;
import java.time.LocalDate;

public class EstonianPersonalCodeValidator {

    private static final int[] WEIGHTS_1 = {1, 2, 3, 4, 5, 6, 7, 8, 9, 1};
    private static final int[] WEIGHTS_2 = {3, 4, 5, 6, 7, 8, 9, 1, 2, 3};

    private EstonianPersonalCodeValidator() {}

    public static boolean isValid(String code) {
        if (code == null || !code.matches("\\d{11}")) return false;

        int[] d = code.chars().map(c -> c - '0').toArray();

        if (d[0] < 1 || d[0] > 6) return false;

        int century = switch (d[0]) {
            case 1, 2 -> 1800;
            case 3, 4 -> 1900;
            default   -> 2000;
        };
        int year  = century + d[1] * 10 + d[2];
        int month = d[3] * 10 + d[4];
        int day   = d[5] * 10 + d[6];

        try {
            LocalDate.of(year, month, day);
        } catch (DateTimeException e) {
            return false;
        }

        int sum1 = 0;
        for (int i = 0; i < 10; i++) sum1 += d[i] * WEIGHTS_1[i];
        int r1 = sum1 % 11;
        if (r1 < 10) return d[10] == r1;

        int sum2 = 0;
        for (int i = 0; i < 10; i++) sum2 += d[i] * WEIGHTS_2[i];
        int r2 = sum2 % 11;
        return d[10] == (r2 < 10 ? r2 : 0);
    }

    public static LocalDate extractBirthDate(String code) {
        int[] d = code.chars().map(c -> c - '0').toArray();
        int century = switch (d[0]) {
            case 1, 2 -> 1800;
            case 3, 4 -> 1900;
            default   -> 2000;
        };
        return LocalDate.of(century + d[1] * 10 + d[2], d[3] * 10 + d[4], d[5] * 10 + d[6]);
    }
}