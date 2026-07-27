# Core API Design

> BizQuery Developer API Design

---

# 1. Overview

BizQuery provides a simple and unified Java API for executing Business DSL.

The core design goal is:

> Developers only need to submit a Business Query and receive a standardized Java query result.

The basic execution flow:

```
Business DSL

      │

      ▼

BizQueryTemplate

      │

      ▼

QueryResult<T>
```

`BizQueryTemplate` is the primary entry point exposed to Java applications.

---

# 2. Design Goals

BizQuery API follows the following principles.

---

## 2.1 Simple Entry Point

BizQuery should expose a minimal API surface.

Developers should not need to understand internal components such as:

- DSL parser
- Query planner
- SQL generator
- Executor

The only operation developers need is:

```
Execute Business Query
```

---

## 2.2 Business Query First

The API should accept business-oriented queries.

Developers should not directly operate on:

- SQL
- Database tables
- JDBC statements

The input is Business DSL.

---

## 2.3 Unified Result Model

All query executions return a unified result type:

```java
QueryResult<T>
```

Applications do not need to handle different return formats.

---

# 3. Core API

## 3.1 BizQueryTemplate

`BizQueryTemplate` is the main execution interface of BizQuery.

Example:

```java
public interface BizQueryTemplate {

    QueryResult execute(String dsl);

}
```

---

The responsibility of `BizQueryTemplate`:

- Receive Business DSL
- Execute business query
- Return query result

It does not:

- Generate DSL
- Understand natural language
- Provide visualization
- Manage business logic

---

# 4. Basic Usage

## 4.1 Execute JSON DSL

Example:

```java
@Autowired
private BizQueryTemplate bizQueryTemplate;


String dsl = """
{
  "dataset": "park",

  "dimensions": [
    "town"
  ],

  "metrics": [
    {
      "name": "area",
      "aggregation": "sum"
    }
  ]
}
""";


QueryResult result =
        bizQueryTemplate.execute(dsl);
```

---

The execution process:

```
JSON DSL

    ↓

Business Query Model

    ↓

Query Execution

    ↓

QueryResult
```

---

# 5. BusinessQuery API

In addition to JSON DSL execution, BizQuery provides a programmatic API.

Advanced developers can construct BusinessQuery directly.

Example:

```java
BusinessQuery query =
        new BusinessQuery();

query.setDataset("park");

query.addDimension("town");

query.addMetric(
    "area",
    "sum"
);


QueryResult result =
        bizQueryTemplate.execute(query);
```

---

This API is mainly used for:

- Unit testing
- Java applications
- Internal query generation

---

# 6. QueryResult

All BizQuery executions return `QueryResult`.

Example:

```java
public class QueryResult<T> {

    private List<T> data;

    private long total;

}
```

---

Example result:

```json
{
  "data": [
    {
      "town": "Town A",
      "area": 12000
    }
  ],

  "total": 1
}
```

---

The result model is independent from:

- Database
- SQL
- Storage engine

---

# 7. Spring Boot Integration

BizQuery provides Spring Boot integration through:

```
bizquery-spring-boot-starter
```

After adding the dependency:

```xml
<dependency>
    <groupId>io.bizquery</groupId>
    <artifactId>bizquery-spring-boot-starter</artifactId>
</dependency>
```

Developers can directly inject:

```java
@Autowired
private BizQueryTemplate bizQueryTemplate;
```

---

# 8. Error Handling

BizQuery provides unified exceptions.

Example:

```java
try {

    QueryResult result =
        bizQueryTemplate.execute(dsl);

}
catch(BizQueryException e){

}
```

---

Typical errors:

## Invalid DSL

Example:

- Missing dataset
- Invalid metric
- Unknown field


---

## Query Execution Error

Example:

- Database connection failure
- SQL execution failure


---

## Metadata Error

Example:

- Dataset not found
- Field mapping missing


---

# 9. API Boundary

BizQuery intentionally keeps the public API small.

Public API:

```
BizQueryTemplate

        ↓

BusinessQuery

        ↓

QueryResult
```

Internal components are not exposed:

```
Parser

Validator

Planner

SQL Generator

Executor
```

These belong to the runtime implementation.

---

# 10. Future Extension

The MVP API keeps extension points for future capabilities.

Possible future APIs:

## DSL Builder

For Java-based query construction.

Example:

```java
BizQueryBuilder
```

---

## Multiple Execution Engines

Possible future support:

- JDBC
- REST API
- Elasticsearch
- ClickHouse


---

## Async Execution

Future possibility:

```java
CompletableFuture<QueryResult>
```

---

However, these capabilities are not part of MVP.

---

# 11. Design Philosophy

BizQuery follows the Template Pattern used by many Java frameworks.

Similar examples:

- JdbcTemplate
- RedisTemplate
- RestTemplate


The framework hides complex execution details and provides a simple business-oriented API.

---

# One Sentence

> BizQueryTemplate is the unified Java entry point for executing Business DSL and returning standardized Java query results.