# Architecture

> How BizQuery Fits into Modern Java Applications

---

# Overview

BizQuery is a Business Query Runtime for Java applications.

It sits between business applications and data sources, providing a unified way to execute dynamic business queries.

Instead of writing a new Controller, Service, Mapper, and SQL for every business query, applications submit a Business DSL to BizQuery and receive standardized Java query results.

```
Business DSL

      │

      ▼

 BizQuery Runtime

      │

      ▼

 QueryResult<T>
```

BizQuery focuses only on query execution.

It does not generate Business DSL.

---

# Traditional Java Architecture

Most enterprise Java applications follow a layered architecture.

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

Each new business query usually requires:

- A new Controller API
- A new Service method
- A new Mapper method
- A new SQL statement

This approach works well for predefined business scenarios.

However, as business requirements become increasingly dynamic, the number of query interfaces continues to grow.

---

# The Dynamic Query Challenge

Modern enterprise applications are increasingly generating queries at runtime.

For example:

- AI assistants
- Workflow engines
- Rule engines
- Low-code platforms
- User-defined reports

These systems no longer invoke predefined Java methods.

Instead, they produce Business DSL dynamically.

The challenge is no longer:

> How to write SQL?

The challenge becomes:

> How can a Java application safely execute dynamically generated business queries?

BizQuery is designed to solve this problem.

---

# BizQuery Architecture

Applications submit Business DSL directly to BizQuery.

```
          Application

                │

                ▼

          Business DSL

                │

                ▼

      ==================
          BizQuery
      ==================

                │

                ▼

         Data Source

                │

                ▼

       QueryResult<T>
```

BizQuery acts as the execution layer between business semantics and data access.

---

# Relationship with Existing Frameworks

BizQuery is not a replacement for existing Java persistence frameworks.

Instead, it complements them by addressing a different problem.

## MyBatis

MyBatis is designed for predefined SQL execution.

Developers define SQL in advance.

Applications invoke predefined Java methods.

Suitable for:

- CRUD
- Fixed business APIs
- Stable business processes

---

## jOOQ

jOOQ provides a type-safe SQL DSL.

It simplifies SQL construction.

However, developers still work with:

- Tables
- Columns
- SQL semantics

---

## QueryDSL

QueryDSL provides type-safe query construction.

It focuses on generating queries from database models.

---

## BizQuery

BizQuery focuses on business semantics rather than database structures.

Applications submit business queries instead of SQL.

BizQuery determines how those queries should be executed.

---

# Different Query Models

Traditional frameworks execute predefined queries.

```
Java Method

      │

      ▼

SQL

      │

      ▼

Database
```

BizQuery executes runtime-generated business queries.

```
Business DSL

      │

      ▼

BizQuery

      │

      ▼

QueryResult<T>
```

The two models address different application scenarios.

---

# Typical Use Cases

BizQuery is suitable for scenarios where queries are generated dynamically.

Examples include:

- AI-powered business assistants
- Intelligent reporting
- Self-service analytics
- Workflow systems
- Rule-driven applications
- Low-code platforms

Traditional CRUD applications may continue using MyBatis or similar frameworks.

BizQuery is intended for dynamic business queries rather than replacing conventional persistence solutions.

---

# Integration

Integrating BizQuery into an existing Spring Boot application is straightforward.

Applications only need to submit Business DSL and receive a standardized query result.

```
Business DSL

      │

      ▼

BizQuery

      │

      ▼

QueryResult<T>
```

Business applications remain independent from the underlying query execution mechanism.

---

# Design Philosophy

BizQuery follows several fundamental principles.

## Business First

Applications describe business intent rather than database implementation.

---

## Runtime Execution

BizQuery executes Business DSL.

It does not generate Business DSL.

---

## Storage Independence

Business queries remain independent from underlying storage technologies.

---

## Framework Compatibility

BizQuery is designed to work alongside existing Java persistence frameworks rather than replace them.

---

# One Sentence

> **Traditional frameworks execute predefined queries. BizQuery executes runtime-generated business queries.**