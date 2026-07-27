# Business DSL Specification

> Business DSL Protocol Specification for BizQuery

---

# Purpose

Business DSL is the communication protocol between business applications and BizQuery.

It describes **what the application wants to query**, rather than **how the query should be executed**.

This specification defines the fundamental principles that every Business DSL should follow.

It does **not** define a specific DSL syntax or implementation.

---

# Goals

Business DSL is designed to be:

- Business-oriented
- Storage-independent
- Language-independent
- Extensible
- Versionable
- Serializable
- Easy to generate
- Easy to validate

---

# Core Principle

Business DSL describes **Business Intention**.

It never describes implementation details.

For example:

Correct:

```
Statistics on the Total Area of Agricultural Parks in Each Township.
```

Incorrect:

```
SELECT town, SUM(total_area)
FROM tb_park
GROUP BY town
```

Business DSL expresses business semantics.

Execution is the responsibility of BizQuery.

---

# Design Principles

## Principle 1

### Business First

Business DSL should describe business concepts.

Examples:

- Park
- Enterprise
- Inspection
- Area
- Town

Instead of:

- Table Names
- Column Names
- SQL Functions
- Database Objects

---

## Principle 2

### Storage Independent

Business DSL must not depend on any storage implementation.

It should not contain concepts such as:

- SQL
- Database Vendor
- JDBC
- ORM
- Index
- Partition

Changing the storage engine must not require changing the DSL.

---

## Principle 3

### Execution Independent

Business DSL describes desired results.

It does not describe execution strategies.

Execution planning belongs to Semantic Query.

---

## Principle 4

### Declarative

Business DSL should declare **what** is required.

It should never describe **how** to achieve it.

---

## Principle 5

### Stable Protocol

Business DSL is an application protocol.

Once published, it should evolve through versioning rather than incompatible changes.

---

## Principle 6

### Serializable

Business DSL should be serializable.

Typical representations include:

- JSON
- YAML

The Runtime should not depend on a specific serialization format.

---

## Principle 7

### Language Neutral

Business DSL must be independent of programming languages.

The same DSL should be executable by different Runtime implementations.

For example:

- Java Runtime
- Python Runtime
- Go Runtime

---

## Principle 8

### AI Friendly

Business DSL should be easy for AI systems to generate.

It should avoid unnecessary complexity and minimize ambiguity.

However, AI is only one possible producer.

Business DSL should remain usable by any system capable of generating structured data.

---

# Producers

Business DSL may be produced by:

- AI Applications
- Workflow Engines
- Rule Engines
- Low-code Platforms
- Frontend Applications
- Manual Programming

BizQuery treats all producers equally.

---

# Consumers

Business DSL is consumed by:

- BizQuery Runtime
- Validation Tools
- Testing Tools
- Playground
- Future Runtime Implementations

Consumers should never rely on how the DSL was produced.

---

# Versioning

Business DSL should support explicit versioning.

New capabilities should be introduced through backward-compatible evolution whenever possible.

Breaking changes should require a new major version.

---

# Compatibility

A valid Business DSL should remain executable regardless of:

- Database Vendor
- SQL Dialect
- ORM Framework
- Programming Language
- Infrastructure

Execution behavior may differ.

Business semantics must remain consistent.

---

# Philosophy

Business DSL is not SQL.

Business DSL is not an API.

Business DSL is not an ORM.

Business DSL is the semantic description of business intention.

It forms the contract between business systems and query runtimes.

---

# One Sentence

> Business DSL defines **what to query**.
>
> BizQuery decides **how to execute it**.
