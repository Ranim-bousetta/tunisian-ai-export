package tn.isg.economics.dashboard.util;

import java.util.Map;

/** Strategy: chart renderer. */
@FunctionalInterface
public interface ChartStrategy {
    String render(Map<String, Double> data, int width);
}
