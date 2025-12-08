package com.group10.android10.activity;

import java.util.function.Predicate;

public class SearchPredicate {
    public static final Predicate<String> isPair = s -> {
        String[] split = s.split("=");
        return split.length == 2 && !split[0].isEmpty() && !split[1].isEmpty();
    };

    private static final Predicate<String> hasConjunction = s -> s.equals("OR") || s.equals("AND");

    public static Predicate<String> validQuery = s -> {
        if (s == null || s.isEmpty()) {return false;}

        String[] split = s.split(" ");

        if (!(split.length == 3 || split.length == 1)) {return false;}

        if (!isPair.test(split[0])) {return false;}

        if (split.length == 1) {return true;}

        if (!hasConjunction.test(split[1])) {return false;}

        return isPair.test(split[2]);

    };
}
