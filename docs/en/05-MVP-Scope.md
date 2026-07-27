# MVP Scope

> Definition of BizQuery v0.1.0 Minimum Viable Product Scope

---

# 1. Overview

BizQuery v0.1.0 is the first validation release of the Business Query Runtime.

The goal of this version is not to build a complete data analytics platform, nor to replace existing ORM or SQL frameworks.

The core objective of this MVP is to verify:

> Can a Java application execute dynamic business queries through Business DSL at runtime and return standardized Java query results?

The core workflow:

```
Business DSL

      │

      ▼

 BizQuery Runtime

      │

      ▼

 QueryResult<T>
```

---

# 2. MVP Goals

BizQuery v0.1.0 aims to validate the following core values.

---

## 2.1 Dynamic Query Capability

Business queries should not require predefined:

- Controllers
- Services
- Mappers
- SQL statements

Instead, queries are described through Business DSL.

---

## 2.2 Separation Between Business Semantics and Data Access

Applications should describe:

```
What to query
```

instead of:

```
How to query the database
```

For example:

Business intent:

```
Calculate the total park area by town
```

should be represented as Business DSL rather than manually written SQL.

---

## 2.3 Unified Java Output

Regardless of the underlying execution mechanism, BizQuery always returns a standardized Java query result:

```java
QueryResult<T>
```

Applications do not need to understand how the query is executed internally.

---

# 3. MVP Use Case

The v0.1.0 version uses a typical enterprise query scenario for validation.

## Agricultural Park Query

Database:

```
park
```

Data model:

| Field | Description |
|---|---|
| id | Identifier |
| name | Park name |
| town | Town |
| area | Park area |
| year | Year |

---

User requirement:

> Calculate the total agricultural park area by town in 2025.

Business DSL:

```json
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
  ],

  "filters": [
    {
      "field": "year",
      "operator": "eq",
      "value": 2025
    }
  ]
}
```

Execution result:

```json
{
  "data": [
    {
      "town": "Town A",
      "area": 12000
    },
    {
      "town": "Town B",
      "area": 8000
    }
  ]
}
```

---

# 4. MVP Scope

## 4.1 DSL Input

Supported:

- JSON Business DSL

Example:

```json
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
```

---

## 4.2 Data Sources

v0.1.0 supports:

- JDBC data sources

Target databases:

- PostgreSQL
- MySQL

---

## 4.3 Query Capabilities

Supported:

---

### Dataset

Defines the business dataset.

Example:

```
park
```

---

### Dimension

Supports business dimensions.

Examples:

```
town
year
```

---

### Metric

Supports metric calculations.

Examples:

```
sum(area)

count(id)

avg(value)
```

---

### Filter

Supports basic filtering conditions.

Example:

```json
{
  "field": "year",
  "operator": "eq",
  "value": 2025
}
```

Supported operators:

- eq
- ne
- gt
- ge
- lt
- le

---

### Group Query

Supports grouped aggregation based on dimensions.

Example:

```
Calculate area statistics by town
```

---

# 5. MVP API Goal

BizQuery provides a simple developer experience.

Example:

```java
@Autowired
BizQueryClient client;


QueryResult result =
        client.execute(dsl);
```

Developers only need to:

1. Provide Business DSL
2. Execute BizQuery
3. Receive QueryResult

---

# 6. MVP Modules

The v0.1.0 release includes:

```
bizquery

├── bizquery-core

├── bizquery-json

├── bizquery-jdbc

└── bizquery-spring-boot-starter
```

---

## bizquery-core

Core model module.

Responsibilities:

- Business Query Model
- QueryResult
- Core interfaces

Dependencies:

- No Spring dependency
- No JSON dependency
- No JDBC dependency

---

## bizquery-json

JSON parsing module.

Responsibility:

```
JSON DSL

    ↓

Business Query Model
```

---

## bizquery-jdbc

JDBC execution module.

Responsibility:

```
Business Query Model

        ↓

SQL

        ↓

Database

        ↓

Result
```

---

## bizquery-spring-boot-starter

Spring Boot integration module.

Provides:

- Auto configuration
- Spring integration

---

# 7. Out of Scope

To keep the MVP focused, the following capabilities are intentionally excluded.

---

## AI Capabilities

Not supported:

- Prompt engineering
- LLM integration
- Agent framework
- Automatic DSL generation


Reason:

AI is a Business DSL Producer.

It is not the responsibility of BizQuery Runtime.

---

## BI Capabilities

Not supported:

- Dashboard
- Chart visualization
- Report designer
- Data visualization


---

## Complex Queries

Not supported:

- Join
- Nested Query
- Window Function
- Multi-level aggregation


---

## Multiple Data Sources

Not supported:

- Elasticsearch
- ClickHouse
- REST API
- Graph databases


---

## Metadata Platform

Not supported:

- Metadata management system
- Visual configuration tools
- Ontology platform


The MVP only requires simple configuration.

---

# 8. MVP Success Criteria

The success of BizQuery v0.1.0 is not measured by code size.

The key validation criteria are:

---

## Developer Experience

A Java developer should be able to complete:

- Add dependency
- Configure database
- Define data model
- Submit Business DSL
- Receive query results

within:

```
30 minutes
```

---

## Technical Validation

The complete execution pipeline should work:

```
Business DSL

        ↓

BizQuery

        ↓

SQL

        ↓

Database

        ↓

QueryResult
```

---

## Value Validation

BizQuery should demonstrate that for dynamic business query scenarios it can reduce:

- Repeated API development
- Repeated SQL writing
- Scattered query logic

---

# 9. MVP Design Principles

## Small Core

v0.1.0 keeps the core implementation minimal.

The priority is validating:

```
Business DSL

↓

QueryResult
```

---

## No Over Engineering

MVP does not attempt to become:

- BI platform
- ORM framework
- AI platform

---

## Extension Ready

Future extensions may include:

- AI DSL Generator
- Metadata Engine
- Multiple Data Sources
- Query Optimizer

However, these capabilities are not part of MVP.

---

# One Sentence

> BizQuery v0.1.0 aims to prove that Java applications can execute dynamic business queries through Business DSL and return standardized Java query results with minimal implementation.