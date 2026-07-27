# Semantic Query

> **A Business DSL Runtime for Java**

BizQuery is a lightweight Java framework for executing Business DSL.

It accepts Business DSL as input, executes business queries through a unified runtime, and returns standard Java query results.

BizQuery **does not generate Business DSL**.

Its sole responsibility is to **execute Business DSL**.

---

# Vision

## Design Statement

Applications should describe **what to query**, not **how to query**.

---

## Background

Enterprise applications are evolving from **fixed APIs** to **dynamic business queries**.

Traditional Java backend applications are typically built around the following architecture:

```
Controller
      │
      ▼
 Service
      │
      ▼
 Mapper
      │
      ▼
 Database
```

Every new business query usually requires:

- A new Controller endpoint
- A new Service method
- A new Mapper method
- A new SQL statement

As applications grow, the number of query interfaces continues to increase, making systems harder to maintain.

Meanwhile, technologies such as AI, Large Language Models (LLMs), workflow engines, rule engines, and low-code platforms are making **dynamic business query generation** increasingly common.

For example, an AI application may receive the following request:

> Calculate the total park area grouped by town for the current year.

and generate the following Business DSL:

```json
{
  "dataset": "park",
  "dimensions": ["town"],
  "metrics": [
    {
      "field": "area",
      "aggregation": "sum"
    }
  ]
}
```

Business DSL is not limited to AI.

It can also be produced by:

- AI applications
- Workflow engines
- Rule engines
- Low-code platforms
- Frontend applications
- Manual programming

The challenge is no longer:

> **How do we generate business queries?**

Instead, the real challenge is:

> **How can Java applications execute Business DSL safely, consistently, and efficiently?**

Semantic Query is designed to solve this problem.

---

# Mission

Provide a unified Business DSL Runtime for Java applications.

Instead of creating countless Service methods, Mapper methods, and SQL statements for every possible business query, applications execute Business DSL through a single runtime.

```
Business DSL
       │
       ▼
BizQuery
       │
       ▼
QueryResult<T>
```

BizQuery focuses exclusively on execution.

Nothing more.

---

# Scope

BizQuery is responsible for:

- Parsing Business DSL
- Validating Business DSL
- Resolving Business Metadata
- Building Query Plans
- Executing Queries
- Mapping Query Results
- Returning standard Java query objects

Everything outside this execution pipeline is beyond the scope of the framework.

---

# Out of Scope

BizQuery is **NOT**:

- An AI Framework
- An Agent Framework
- A Workflow Engine
- A Prompt Framework
- A Text-to-SQL Engine
- A BI Platform
- A Dashboard
- An ORM Framework
- A CRUD Framework
- A Metadata Management Platform
- A Visual Modeling Tool

These systems may generate Business DSL.

BizQuery only consumes and executes it.

---

# Core Concepts

## Business DSL

Business DSL describes **business intent**.

It is independent of:

- SQL
- Database schemas
- ORM frameworks
- Storage implementations

Business DSL is an application-level query protocol.

It belongs to the application, not to BizQuery.

---

## Business Metadata

Business Metadata describes **business semantics**, not database structures.

Developers define concepts such as:

```
Park
Enterprise
Inspection
Town
Area
```

instead of:

```
tb_park
enterprise_info
inspection_record
total_area
```

BizQuery resolves business semantics into executable queries.

---

## Query Runtime

BizQuery is the execution runtime for Business DSL.

Its responsibility is to transform Business DSL into executable query operations.

Once a standard Java query result is returned, its job is complete.

---

# Design Principles

## Principle 1: Execution Only

BizQuery executes Business DSL.

It does not generate DSL.

It does not understand natural language.

It does not make business decisions.

---

## Principle 2: Business First

Applications should be modeled around business concepts.

Database structures are implementation details.

Business semantics should be the primary abstraction.

---

## Principle 3: DSL Is a Protocol

Business DSL belongs to the application.

It is not part of the framework.

Any system capable of producing Business DSL can integrate with Semantic Query.

---

## Principle 4: Java Is the Output

BizQuery always returns Java query results.

It does not produce:

- Dashboards
- Charts
- HTML
- SQL scripts

Its unified output is:

```java
QueryResult<T>
```

---

## Principle 5: Pluggable Execution

SQL is only one execution strategy.

Future execution providers may include:

- PostgreSQL
- MySQL
- Oracle
- ClickHouse
- Elasticsearch
- REST APIs
- Graph Databases
- Other data sources

Execution strategies may evolve.

BizQuery remains unchanged.

---

## Principle 6: Keep the Core Small

The core framework should focus exclusively on:

Business DSL → QueryResult

Any functionality outside this responsibility should be implemented as an extension rather than becoming part of the core framework.

A small and stable core is more maintainable, extensible, and sustainable.

---

# Ecosystem

BizQuery serves as the **execution layer** within the Business Semantic ecosystem.

```
           Natural Language
                  │
                  ▼
 Semantic DSL Generator (Optional)
                  │
                  ▼
             Business DSL
                  │
                  ▼
=================================
        BizQuery
=================================
                  │
                  ▼
          QueryResult<T>
                  │
                  ▼
      Spring Boot Application
```

BizQuery has only one input:

Business DSL.

How the DSL is generated is outside the responsibility of BizQuery.

---

# Philosophy

Separate:

**Business Intent** from **Query Execution**.

Separate:

**DSL Generation** from **DSL Execution**.

Separate:

**Business Semantics** from **Database Implementation**.

By enforcing these separations, BizQuery provides Java applications with a unified, secure, and extensible runtime for business query execution.

---

# One Sentence

> **Execute Business DSL. Return Java Query Results.**

Nothing more.

---

# Long-term Vision

The future of enterprise applications is not about creating more query APIs.

It is about executing business semantics through a unified Business DSL Runtime.

BizQuery aims to become the foundational runtime that bridges **Business Semantics** and **Data Access** in the Java ecosystem.
