# JSON Mapping

> JSON Mapping Specification for Business Query Model

---

# Overview

The Business Query Model is the core business abstraction of BizQuery.

To support communication, storage, and interoperability between different systems, the Business Query Model can be represented using multiple serialization formats, including:

- JSON
- YAML
- Protocol Buffers
- Java Objects

Among these formats, JSON is the default recommended serialization format for BizQuery.

This document defines the mapping relationship between the Business Query Model and JSON representation.

---

# Goals

JSON Mapping is designed to achieve the following goals:

- Preserve the structure of Business Query Model
- Preserve business semantics
- Remain independent from database implementations
- Be easy for AI systems to generate
- Be easy for applications to parse
- Support long-term evolution

JSON Mapping does not introduce new business concepts.

It only defines how the Business Query Model is represented.

---

# Mapping Relationship

The relationship between Business Query Model and JSON is:

```
Business Query Model

        │

        ▼

 JSON Mapping

        │

        ▼

 Business DSL JSON
```

When BizQuery Runtime receives JSON DSL, it should first restore it into an internal Business Query Model before execution.

Therefore:

> BizQuery executes the Business Query Model, not the JSON itself.

---

# Mapping Rules

## Dataset Mapping

Business Query Model:

```
Dataset
```

JSON representation:

```json
{
  "dataset": "park"
}
```

A Dataset is mapped to a JSON field.

The Dataset value represents a business object.

It must not represent database implementation details such as:

- Table names
- Schema names
- Physical storage objects

---

## Dimensions Mapping

Business Query Model:

```
Dimension[]
```

JSON representation:

```json
{
  "dimensions": [
    "town",
    "year"
  ]
}
```

Multiple Dimensions are represented as an array.

The array order represents the order of business dimensions.

---

## Metrics Mapping

Business Query Model:

```
Metric[]
```

JSON representation:

```json
{
  "metrics": [
    {
      "name": "area",
      "aggregation": "sum"
    }
  ]
}
```

Each Metric is represented as an object.

A Metric should contain at least:

- Metric name
- Aggregation method

Additional properties may be introduced in future versions.

---

## Filters Mapping

Business Query Model:

```
Filter[]
```

JSON representation:

```json
{
  "filters": [
    {
      "field": "year",
      "operator": "eq",
      "value": 2025
    }
  ]
}
```

Each Filter represents one business condition.

Multiple Filters are represented as an array.

---

## Orders Mapping

Business Query Model:

```
Order[]
```

JSON representation:

```json
{
  "orders": [
    {
      "field": "area",
      "direction": "desc"
    }
  ]
}
```

Orders define how query results should be sorted.

The order of elements represents the sorting priority.

---

## Limit Mapping

Business Query Model:

```
Limit
```

JSON representation:

```json
{
  "limit": 10
}
```

Limit defines the maximum number of records returned.

---

## Options Mapping

Business Query Model:

```
Options
```

JSON representation:

```json
{
  "options": {
    "returnTotal": true
  }
}
```

Options define runtime execution preferences.

They do not affect business semantics.

---

# Complete Mapping Example

Business requirement:

> Calculate the total area of agricultural parks grouped by town in 2025.

Business DSL JSON:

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

The execution flow inside BizQuery Runtime:

```
Business DSL JSON

        │

        ▼

JSON Parser

        │

        ▼

Business Query Model

        │

        ▼

Validator

        │

        ▼

Query Planner

        │

        ▼

Executor

        │

        ▼

QueryResult
```

JSON only serves as a data exchange format.

The Business Query Model remains the core object throughout the execution process.

---

# Backward Compatibility

Business DSL JSON should maintain backward compatibility.

New capabilities should preferably be introduced by adding new fields.

Existing field semantics should not be changed.

Breaking changes require a major version upgrade.

The DSL should support explicit version declaration.

Example:

```json
{
  "version": "1.0"
}
```

---

# Extension Principles

When introducing new model elements, the same mapping principles should be followed.

Future extensions may include:

- Join
- Having
- Window
- Nested Query
- Calculated Metric

New capabilities should maintain:

- Consistent structure
- Consistent naming conventions
- Backward compatibility

Existing DSL should remain executable.

---

# Philosophy

The Business Query Model is the abstraction of business queries.

JSON is only one serialization representation of the Business Query Model.

BizQuery Runtime parses JSON, reconstructs the Business Query Model, and executes the query.

Therefore:

> The Business Query Model is the core.
>
> JSON is only the carrier.

---

# One Sentence

> **JSON represents the Business Query Model, and BizQuery Runtime executes the Business Query Model.**