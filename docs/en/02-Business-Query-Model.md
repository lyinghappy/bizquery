# Business Query Model

> The Abstract Model of Business Queries

The Business Query Model defines the core abstraction of Business DSL.

It describes **what constitutes a business query**, rather than **how the query is represented**.

JSON, YAML, Java objects, and other formats are merely different representations of the same Business Query Model.

Semantic Query always parses, validates, and executes queries based on this model.

---

# Goals

The Business Query Model is designed to be:

- Business-oriented
- Model-first
- Storage-independent
- Serialization-independent
- Extensible
- Easy to understand
- Easy to generate
- Easy to execute

---

# Core Idea

A business query is fundamentally a description of business intent.

For example:

> Calculate the total park area grouped by town for the current year.

From a business perspective, this query answers several fundamental questions:

- Which business object is being queried?
- Which business metrics are required?
- Is aggregation required?
- Should the result be grouped?
- Are there filtering conditions?
- Should the result be ordered?
- Should the number of returned records be limited?

The Business Query Model provides a unified abstraction for answering these questions.

---

# Overall Structure

A Business Query consists of the following components:

```
Business Query
│
├── Dataset
├── Dimensions
├── Metrics
├── Filters
├── Orders
├── Limit
└── Options
```

Every business query can be expressed as a combination of these fundamental components.

---

# Core Components

## Dataset

A Dataset represents the primary business object being queried.

Examples include:

- Park
- Enterprise
- Inspection
- Project
- Land Parcel

A Dataset represents a business entity.

It is **not**:

- a database
- a table
- a schema

Every Business Query should contain at least one Dataset.

---

## Dimension

A Dimension represents the perspective from which business data is analyzed.

Examples include:

- Year
- Month
- Town
- Park Type
- Enterprise Category

Dimensions are commonly used for:

- Classification
- Grouping
- Business Analysis

A query may contain multiple Dimensions.

---

## Metric

A Metric represents a measurable business indicator.

Examples include:

- Area
- Quantity
- Amount
- Length
- Population

Metrics may support different aggregation operations, such as:

- Sum
- Average
- Maximum
- Minimum
- Count

Metrics describe business indicators rather than database columns.

---

## Filter

A Filter defines the business constraints applied to a query.

Examples include:

- Year = 2025
- Status = Active
- Area > 1000
- Enterprise Type = Leading Enterprise

Filters describe business conditions.

They are **not** SQL WHERE clauses.

---

## Order

Order defines how query results should be sorted.

Examples include:

- Area descending
- Name ascending
- Creation time descending

Ordering belongs to query behavior rather than business semantics.

Therefore, it is modeled independently from Datasets, Dimensions, and Metrics.

---

## Limit

Limit specifies the maximum number of records returned.

Examples include:

- Top 10
- First 100 records
- Pagination

Limit affects only the size of the result set.

It does not change the business meaning of the query.

---

## Options

Options represent runtime execution preferences.

Examples include:

- Return total count
- Include null values
- Enable cache
- Enable debug mode

Options belong to runtime behavior rather than business semantics.

They remain independent from the business query itself.

---

# Component Relationships

A Business Query can be understood as the following logical process:

```
Business Query
        │
        ▼
Select the business object (Dataset)
        │
        ▼
Choose business metrics (Metrics)
        │
        ▼
Analyze by business dimensions (Dimensions)
        │
        ▼
Apply business constraints (Filters)
        │
        ▼
Organize the result (Order / Limit)
```

This represents the fundamental composition of every Business Query.

---

# Characteristics

## Business-Oriented

The Business Query Model describes business concepts rather than database structures.

Business concepts remain stable.

Storage implementations may evolve.

---

## Storage Independent

The model is independent of any specific storage technology.

Whether the underlying implementation uses:

- PostgreSQL
- MySQL
- Oracle
- ClickHouse
- Elasticsearch
- REST APIs

the Business Query Model remains unchanged.

---

## Serialization Independent

The Business Query Model can be represented using different formats, including:

- JSON
- YAML
- Java Objects
- Python Objects
- Protocol Buffers

Serialization formats do not affect the model itself.

---

## Extensible

The model is designed for long-term evolution.

Future capabilities may include:

- Join
- Having
- Window Functions
- Union
- Calculated Metrics
- Nested Queries

New capabilities should extend the model without breaking existing queries.

---

# Relationship to SQL

The Business Query Model is **not** an abstraction of SQL.

SQL describes:

> How data should be accessed.

The Business Query Model describes:

> What business result is required.

SQL is an execution language.

The Business Query Model is a semantic model.

Semantic Query Runtime transforms:

```
Business Query
        │
        ▼
Execution Plan
        │
        ▼
Data Source
        │
        ▼
QueryResult
```

Applications should not be concerned with the execution process.

---

# Philosophy

The Business Query Model is the central abstraction of Semantic Query.

It provides a unified semantic representation of business queries.

Business DSL, JSON, YAML, Java objects, and other formats are simply different representations of the same underlying model.

Semantic Query is built around this unified abstraction.

---

# One Sentence

> **The Business Query Model defines what a business query is, not how it is represented.**