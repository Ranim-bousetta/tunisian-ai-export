package tn.isg.economics.repository;

import tn.isg.economics.exception.DataAccessException;
import tn.isg.economics.model.ExportData;

import java.util.List;

/** Repository contract for export data. */
public interface ExportDataRepository {
    List<ExportData> loadAll() throws DataAccessException;
}
