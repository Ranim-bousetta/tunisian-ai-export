package tn.isg.economics.dashboard.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import tn.isg.economics.model.PricePrediction;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Export utilities (CSV/JSON/Markdown). */
public final class ExportUtil {
    private static final ObjectMapper MAPPER = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

    private ExportUtil() {}

    public static Path exportCsv(List<PricePrediction> predictions, Path out) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("predictionDate,productType,predictedPrice,confidence,modelName,status\n");
        for (PricePrediction p : predictions) {
            sb.append(p.predictionDate()).append(',')
                    .append(p.productType().name()).append(',')
                    .append(String.format("%.4f", p.predictedPrice())).append(',')
                    .append(String.format("%.4f", p.confidence())).append(',')
                    .append(escape(p.modelName())).append(',')
                    .append(p.status().name()).append('\n');
        }
        Files.writeString(out, sb.toString());
        return out;
    }

    public static Path exportJson(List<PricePrediction> predictions, Path out) throws IOException {
        Files.writeString(out, MAPPER.writeValueAsString(predictions));
        return out;
    }

    public static Path exportMarkdownReport(String report, Path out) throws IOException {
        Files.writeString(out, report);
        return out;
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace(",", "_");
    }
}
