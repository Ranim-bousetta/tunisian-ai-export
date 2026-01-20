package tn.isg.economics.util;

import java.util.Collection;

/** Small validation helpers. */
public final class ValidationUtils {
    private ValidationUtils() {}

    public static <T> void requireNonEmpty(Collection<T> c, String message) {
        if (c == null || c.isEmpty()) throw new IllegalArgumentException(message);
    }

    public static double clamp01(double x) {
        if (x < 0) return 0;
        if (x > 1) return 1;
        return x;
    }
}
