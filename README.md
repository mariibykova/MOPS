# IoT Service (Kotlin/Spring Boot)

Многосервисный пример: прием телеметрии (ingest), обработка правил (rule-engine), генерация данных (simulator). Решение собирается из нескольких микросервисов на базе Spring Boot.

## Возможности
- Прием и валидация телеметрии (REST API)
- Instant и Continuous правила для алертинга
- Дедупликация пакетов (MongoDB)
- Асинхронная обработка через RabbitMQ
- Генерация синтетической нагрузки (Data Simulator)
- Метрики (Prometheus + Grafana) — HTTP + бизнес-метрики
- Контейнеризация (Docker + Docker Compose)

## Структура
- `iot_controller` — сервис приёма/валидации сообщений (Ingest Service).
- `rule_engine` — сервис применения правил (Rule Engine).
- `data_simulator` — генератор телеметрии.
- `observability/` — конфигурация Prometheus и Grafana.
- `LAB_REPORT.md` — отчет о выполненной работе.

## Быстрый старт

### Локальный запуск (требует Java 17+)
1. Соберите проект: `./gradlew build`.
2. Запустите инфраструктуру (MongoDB, RabbitMQ): `docker-compose up -d mongodb rabbitmq`.
3. Запускайте сервисы отдельно через IDE или Gradle:
   - `./gradlew :iot_controller:bootRun`
   - `./gradlew :rule_engine:bootRun`
   - `./gradlew :data_simulator:bootRun`

### Docker Compose (Рекомендуемый способ)

**Полный стек** (сервисы + MongoDB + RabbitMQ + Prometheus + Grafana):
```bash
docker-compose up -d --build
```

#### Порты

| Сервис | Порт | URL |
|--------|------|-----|
| IoT Controller | 8000 | http://localhost:8000 |
| Rule Engine | 8001 | http://localhost:8001 |
| Data Simulator | - | (внутренний сервис) |
| RabbitMQ Management | 15672 | http://localhost:15672 (guest / guest) |
| MongoDB | 27017 | mongodb://localhost:27017 |
| **Prometheus** | **9090** | http://localhost:9090 |
| **Grafana** | **3000** | http://localhost:3000 (admin / admin) |

**Остановка**: `docker-compose down` (для очистки данных добавить `-v`).

## Observability Stack

Система включает метрики из коробки.

### Metrics (Prometheus + Grafana)
- **Prometheus** собирает метрики каждые 15 секунд из `/actuator/prometheus` endpoint
- **Grafana** с преднастроенным dashboard
- **Бизнес-метрики**:
  - `iot_telemetry_received_total{status}` — принятые пакеты (accepted, rejected, duplicate)
  - `iot_messages_processed_total{status}` — обработанные сообщения (success, error)
  - `iot_alerts_triggered_total{rule_type}` — сработавшие алерты (instant, continuous)

### Быстрый старт observability
```bash
# 1. Запустить full stack
docker-compose up -d --build

# 2. Открыть UI
open http://localhost:9090  # Prometheus
open http://localhost:3000  # Grafana (admin/admin)

# 3. Проверить метрики в Prometheus: iot_telemetry_received_total
# 4. Проверить dashboard в Grafana
```

## Документация
- **[LAB_REPORT.md](LAB_REPORT.md)** — подробный отчет о выполненной лабораторной работе, архитектуре и реализации.