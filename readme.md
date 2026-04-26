## Agent Ollama_off

Невеликий Spring Boot застосунок, який працює як AI-агент поверх локальної `Ollama`.
Сервіс приймає текстовий запит, вирішує чи потрібен tool call, виконує файлові інструменти і повертає результат через HTTP API.

### Що вміє

- відповідати без інструментів, якщо це можливо;
- отримувати список файлів у директорії через `list_files`;
- читати вміст файлу через `read_file`;
- повертати результат у JSON-форматі.

## Технології

- Java 21+  
  У поточному середовищі перевірено `OpenJDK 23.0.1`.
- Spring Boot `4.0.6`
- Maven Wrapper (`./mvnw`)
- Ollama

## Структура

- `src/main/java/com/example/ypon/agent_ollama_off/agents`  
  Логіка агента, prompt-building, orchestration, reply/policy services.
- `src/main/java/com/example/ypon/agent_ollama_off/controllers`  
  HTTP controller.
- `src/main/java/com/example/ypon/agent_ollama_off/tools`  
  Tool abstraction, parser, dispatcher.
- `src/main/java/com/example/ypon/agent_ollama_off/tools/file`  
  Файлові інструменти: `ListFilesTool`, `ReadFileTool`.
- `src/main/resources/application.properties`  
  Базова конфігурація Ollama.

## Конфігурація

Поточні налаштування:

```properties
spring.application.name=Agent Ollama_off
ollama.url=http://localhost:11434/api/generate
ollama.model=llama3
```

За замовчуванням сервіс очікує:

- локально запущену `Ollama` на `http://localhost:11434`
- встановлену модель `llama3`

## Встановлення Ollama

### macOS

Найпростіше:

1. Завантажити Ollama з офіційного сайту.
2. Встановити застосунок.
3. Переконатися, що CLI доступний:

```bash
ollama --help
```

### Потрібні команди Ollama

З локальної довідки `ollama --help`:

- `ollama serve` — запуск сервера Ollama
- `ollama run <model>` — запуск моделі
- `ollama pull <model>` — завантаження моделі
- `ollama list` — список встановлених моделей
- `ollama ps` — список активних моделей
- `ollama stop <model>` — зупинка активної моделі

## Перший запуск Ollama

### 1. Запусти сервер

```bash
ollama serve
```

Це foreground-процес. Якщо він запущений у терміналі, зупиняється через `Ctrl+C`.

### 2. Завантаж модель

```bash
ollama pull llama3
```

### 3. За потреби прогрій модель

```bash
ollama run llama3
```

Після запуску можна вийти з interactive mode.

## Перевірка статусу Ollama

### Список моделей

```bash
ollama list
```

### Активні моделі

```bash
ollama ps
```

### Інформація по моделі

```bash
ollama show llama3
```

## Зупинка Ollama

### Зупинити модель

```bash
ollama stop llama3
```

### Зупинити сервер

Якщо `ollama serve` запущений у поточному терміналі:

```bash
Ctrl+C
```

## Запуск Java-застосунку

### З кореня проєкту

```bash
./mvnw spring-boot:run
```

Альтернатива:

```bash
./mvnw test
./mvnw package
java -jar target/Agent_Ollama_off-0.0.1-SNAPSHOT.jar
```

## API

### Базовий endpoint

- `POST http://localhost:8080/agent`

### Формат запиту

`Content-Type: text/plain`

Body — звичайний текстовий запит користувача.

Приклади:

```text
Надай список файлів з /Users/uriiponomarenko/Desktop
```

```text
Прочитай файл /Users/uriiponomarenko/Desktop/example.txt
```

```text
Покажи вміст файлу та коротко опиши його /Users/uriiponomarenko/Desktop/example.txt
```

### Формат відповіді

```json
{
  "status": "OK",
  "message": "..."
}
```

або

```json
{
  "status": "ERROR",
  "message": "..."
}
```

### Приклад через curl

```bash
curl -X POST \
  http://localhost:8080/agent \
  -H "Content-Type: text/plain" \
  --data 'Надай список файлів з /Users/uriiponomarenko/Desktop'
```

## Як це працює

1. `AgentController` приймає HTTP-запит.
2. `AgentService` запускає agent loop.
3. `StructuredReplyService` звертається до Ollama і очікує валідний JSON-контракт.
4. Якщо LLM просить tool:
   - `ToolDispatcher` знаходить потрібний tool;
   - `ListFilesTool` або `ReadFileTool` виконує дію.
5. Результат або повертається напряму, або йде в наступний LLM-крок.

## Корисні деталі

- Для `read_file` прості запити на кшталт `Прочитай файл ...` можуть повертатися напряму без додаткового переформатування LLM.
- Якщо файл містить лапки й переноси рядків, у JSON-відповіді вони можуть бути екрановані як `\"` і `\n`. Це нормально для JSON transport.
- Якщо `Ollama` щойно стартувала, перший запит може бути повільнішим через прогрів моделі.

## Типові проблеми

### `Failed to parse Ollama response after 2 attempts`

Означає, що модель повернула невалідний JSON або зламала очікуваний контракт.

Що перевірити:

- чи Ollama запущена;
- чи модель `llama3` встановлена;
- чи prompt не провокує модель повертати текст поза JSON;
- лог `Ollama response` у `AgentService` / `StructuredReplyService`.

### `Unknown tool`

Означає, що модель попросила tool, якого немає в `ToolDispatcher`.

### `File not found` / `Path is not a file`

Це помилки файлових tool-ів. Перевір шлях і тип ресурсу.

## Джерела довідки, використані для цього README

- локальний `HELP.md` проєкту
- локальна довідка `ollama --help`
- локальна перевірка Java через `java --version`
