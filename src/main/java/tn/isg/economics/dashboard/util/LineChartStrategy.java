package tn.isg.economics.dashboard.util;

import java.util.Map;

/** Line chart strategy. */
public class LineChartStrategy implements ChartStrategy {
    @Override
    public String render(Map<String, Double> data, int width) {
        return AsciiChartUtils.lineChart(data, width, 12);
    }
}
