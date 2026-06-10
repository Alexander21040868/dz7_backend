# Observability Stack Documentation

---

## ELK Stack

- **[Elasticsearch Documentation](https://www.elastic.co/guide/en/elasticsearch/reference/current/index.html)** - Complete reference for Elasticsearch
- **[Logstash Documentation](https://www.elastic.co/guide/en/logstash/current/index.html)** - Log processing pipeline
- **[Kibana Documentation](https://www.elastic.co/guide/en/kibana/current/index.html)** - Visualization and dashboarding
- **[Elastic Stack Getting Started](https://www.elastic.co/guide/en/elastic-stack/current/index.html)** - Full stack guide
- **[Baeldung - Introduction to ELK Stack](https://www.baeldung.com/ops/elk)** - ELK Stack overview
- **[Baeldung - Logging with ELK Stack in Spring Boot](https://www.baeldung.com/java-application-logs-to-elastic-stack)** - Complete integration guide

---

## Prometheus + Grafana

- **[Prometheus Documentation](https://prometheus.io/docs/)** - Complete Prometheus docs
- **[Prometheus Getting Started](https://prometheus.io/docs/prometheus/latest/getting_started/)** - Quick start guide
- **[Grafana Documentation](https://grafana.com/docs/)** - Grafana docs and tutorials
- **[Grafana Dashboards](https://grafana.com/grafana/dashboards/)** - Pre-built dashboards

### PromQL (Prometheus Query Language)

- **[PromQL Documentation](https://prometheus.io/docs/prometheus/latest/querying/basics/)** - Query language basics
- **[Prometheus Query Functions](https://prometheus.io/docs/prometheus/latest/querying/functions/)** - Available functions
- **[Grafana - PromQL Guide](https://grafana.com/blog/2020/02/04/introduction-to-promql-the-prometheus-query-language/)** - Introduction to PromQL
- **[Baeldung - Spring Boot with Prometheus](https://www.baeldung.com/spring-boot-prometheus)** - Complete integration tutorial
- **[Micrometer Documentation](https://micrometer.io/docs/registry/prometheus)** - Micrometer Prometheus registry
- **[Spring Boot Actuator + Prometheus](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html#actuator.metrics.export.prometheus)** - Official Spring Boot docs

---

## Jaeger (Distributed Tracing)

- **[Jaeger Documentation](https://www.jaegertracing.io/docs/)** - Complete Jaeger docs
- **[Jaeger Getting Started](https://www.jaegertracing.io/docs/latest/getting-started/)** - Quick start
- **[OpenTelemetry Documentation](https://opentelemetry.io/docs/)** - OpenTelemetry (modern standard)
- **[Spring Boot 3 + OpenTelemetry](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html#actuator.tracing)** - Official Spring Boot 3 tracing docs

---

## Demo: бизнес-логика с if-else (наблюдаемость)

Сервис `PaymentService` принимает запрос на платёж и выбирает одну из четырёх веток `if-else`. В каждой ветке пишется лог, добавляется событие в спан и инкрементируется метрика.

**Эндпоинт:** `POST /api/payments`

```json
{ "amount": 5000, "currency": "USD", "customerTier": "PREMIUM" }
```

**Ветки решения:**

| Условие | Решение | reason | Лог |
|---|---|---|---|
| `amount <= 0` | REJECTED | `invalid_amount` | warn |
| `amount <= 1000` | APPROVED | `auto` | info |
| `tier = PREMIUM` | APPROVED | `premium` | info |
| иначе | REVIEW | `manual` | info |

**Метрики (Prometheus / Grafana):**

- `payment_decisions_total{decision, reason}` — счётчик решений по веткам.
- `payment_process_seconds_bucket` — гистограмма времени обработки (`@Timed`).

Дашборд: **Payments business logic** (`grafana/dashboards/payments.json`).

**PromQL примеры:**

```promql
sum by (decision, reason) (rate(payment_decisions_total[5m]))
sum by (decision) (payment_decisions_total)
histogram_quantile(0.95, sum by (le) (rate(payment_process_seconds_bucket[5m])))
```

**Трейсы (Jaeger):** спан `PaymentService.process` с атрибутами `payment.amount`, `payment.tier`, `payment.decision` и событием выбранной ветки.

**Логи (Kibana):** сообщения `Payment rejected`, `Payment auto-approved`, `Payment approved`, `Payment sent to manual review` с trace_id/span_id.

Скриншоты из Grafana, Kibana и Jaeger — в каталоге `screenshots/` (см. `screenshots/README.md`).
