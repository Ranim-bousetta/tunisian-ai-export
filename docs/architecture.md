# Architecture Overview

## Goal
Predict export prices for Tunisian agricultural products, display analytics in a dashboard, and generate an intelligence report.

## Layers
### 1) Domain layer (`tn.isg.economics.model`)
- Immutable records: `ExportData`, `PricePrediction`, `FilterPreset`
- Enums: `ProductType`, `MarketIndicator`, `PredictionStatus`

### 2) Data access layer (`tn.isg.economics.repository`)
- `ExportDataRepository` (interface)
- `CsvExportDataRepository` (implementation)

### 3) AI / Intelligence layer (`tn.isg.economics.ai`, `tn.isg.economics.service`)
- `PredictionService` (interface)
- `BaseAIModel` (abstract class)
- `DjlHeuristicPredictionService` (DJL-based implementation)
- `OnnxRuntimePredictionService` (optional ONNX implementation)
- `ReportGenerator` (interface)
- `LLMReportService` (LangChain4j implementation, fallback if no LLM configured)
- `EconomicIntelligenceService` orchestrates prediction + report

### 4) Dashboard layer (`tn.isg.economics.dashboard.*`)
- MVC:
  - `DashboardController`
  - `DashboardView` + `ConsoleDashboardView`
- Statistics: `StatisticsService` + `DefaultStatisticsService`
- Patterns:
  - Observer: `EventBus` + `DashboardEvent`
  - Strategy + Factory: `ChartStrategy` + `ChartFactory`
  - Command: `CommandManager` + `ApplyFilterCommand` (undo/redo)

## AI/ML integrations
- DJL: preprocessing using NDArrays and a replaceable prediction module
- ONNX Runtime: optional inference if you provide an ONNX model path
- LangChain4j: LLM-driven report (Ollama/OpenAI)

## Extensibility
- Replace `DjlHeuristicPredictionService` by a real model without changing controllers.
- Swap dashboard UI from console to JavaFX/Spring MVC using the same services.
