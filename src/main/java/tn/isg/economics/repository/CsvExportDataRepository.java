package tn.isg.economics.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tn.isg.economics.exception.DataAccessException;
import tn.isg.economics.model.ExportData;
import tn.isg.economics.model.MarketIndicator;
import tn.isg.economics.model.ProductType;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * CSV repository (from classpath resource).
 * Header: date,productType,pricePerTon,volume,destinationCountry,indicator
 */
public class CsvExportDataRepository implements ExportDataRepository {
    private static final Logger log = LoggerFactory.getLogger(CsvExportDataRepository.class);
    private final String classpathResource;

    public CsvExportDataRepository(String classpathResource) {
        this.classpathResource = classpathResource.startsWith("/") ? classpathResource : "/" + classpathResource;
    }

    @Override
    public List<ExportData> loadAll() throws DataAccessException {
        try (var is = CsvExportDataRepository.class.getResourceAsStream(classpathResource)) {
            if (is == null) throw new DataAccessException("Resource not found: " + classpathResource);

            try (var br = new BufferedReader(new InputStreamReader(is))) {
                String header = br.readLine();
                if (header == null) return List.of();

                List<ExportData> out = new ArrayList<>();
                String line;
                int lineNo = 1;

                while ((line = br.readLine()) != null) {
                    lineNo++;
                    if (line.isBlank()) continue;

                    String[] parts = line.split(",", -1);
                    if (parts.length != 6) {
                        log.warn("Skipping bad CSV line {}: {}", lineNo, line);
                        continue;
                    }

                    LocalDate date = LocalDate.parse(parts[0].trim());
                    ProductType pt = ProductType.valueOf(parts[1].trim());
                    double price = Double.parseDouble(parts[2].trim());
                    double volume = Double.parseDouble(parts[3].trim());
                    String country = parts[4].trim();
                    MarketIndicator ind = MarketIndicator.valueOf(parts[5].trim());

                    out.add(new ExportData(date, pt, price, volume, country, ind));
                }
                return out;
            }
        } catch (DataAccessException e) {
            throw e;
        } catch (Exception e) {
            throw new DataAccessException("Failed to read CSV: " + classpathResource, e);
        }
    }
}
