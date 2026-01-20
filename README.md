# Tunisian Agricultural Export AI (Exam Project Starter)

Java **21+** / **Maven** console application aligned with the exam statement:
- OOP: records, enums, custom annotations, interfaces, functional interfaces
- AI/ML: DJL + ONNX Runtime (deps included)
- LLM: LangChain4j (Ollama/OpenAI) with fallback template
- Dashboard (console): stats, filtering, ASCII charts, exports, report generation
- Patterns: MVC + Observer + Strategy + Factory + Command

## Run

```bash
mvn -q test
mvn -q package
java -jar target/tunisian-export-ai-1.0.0.jar
```

## LLM configuration

### Ollama (local)
```bash
export USE_OLLAMA=true
export OLLAMA_BASE_URL=http://localhost:11434
export OLLAMA_MODEL=llama3
```

### OpenAI
```bash
export USE_OPENAI=true
export OPENAI_API_KEY=...
export OPENAI_MODEL=gpt-4o-mini
```

## Data

`src/main/resources/exports.csv` contains a small synthetic dataset you can replace.
