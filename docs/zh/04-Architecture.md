# Architecture

> BizQuery 在企业应用中的定位

---

# 概述（Overview）

BizQuery 是一个面向 Java 的 Business Query Runtime。

它位于业务应用与数据源之间，为企业应用提供统一的动态业务查询能力。

业务系统无需针对每一个查询需求开发新的接口、Service、Mapper 和 SQL，只需提交一份 Business DSL，即可获得统一的 Java 查询结果。

整个调用过程如下：

```
Business DSL

      │

      ▼

   BizQuery

      │

      ▼

QueryResult<T>
```

BizQuery 只负责执行业务查询。

Business DSL 如何生成，不属于 BizQuery 的职责。

---

# 传统 Java 应用架构

大多数企业 Java 项目通常采用如下分层架构：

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

这种架构适用于固定业务流程。

每新增一个业务查询，通常需要新增：

- 一个 Controller 接口
- 一个 Service 方法
- 一个 Mapper 方法
- 一段 SQL

随着业务不断发展，查询接口越来越多，维护成本也随之增加。

---

# 动态查询带来的挑战

近年来，越来越多的查询不是由开发人员提前编写，而是在运行时动态产生。

例如：

- AI 应用
- 工作流引擎
- 规则引擎
- 低代码平台
- 用户自定义报表

这些系统通常不会调用某一个固定的 Java 方法，而是生成一份 Business DSL。

因此，企业应用真正需要解决的问题已经发生变化。

过去关注的是：

> 如何编写 SQL？

现在关注的是：

> 如何安全、统一地执行业务查询？

BizQuery 正是为了解决这一问题而设计。

---

# BizQuery 在应用中的位置

在采用 BizQuery 后，业务查询不再直接依赖固定接口，而是统一交由 BizQuery 执行。

```
            Application

                 │

                 ▼

          Business DSL

                 │

                 ▼

      ===================
            BizQuery
      ===================

                 │

                 ▼

           Data Source

                 │

                 ▼

         QueryResult<T>
```

BizQuery 位于业务语义与数据访问之间。

业务系统只需要描述查询意图。

至于如何执行，由 BizQuery Runtime 决定。

---

# 与现有框架的关系

BizQuery 并不是 MyBatis、jOOQ 或 QueryDSL 的替代品。

它解决的是另一类问题。

---

## MyBatis

MyBatis 面向的是预定义查询。

开发人员提前编写 SQL。

应用通过固定的 Java 方法执行查询。

适用于：

- CRUD
- 固定业务接口
- 稳定业务流程

---

## jOOQ

jOOQ 提供类型安全的 SQL DSL。

它帮助开发人员更方便地构建 SQL。

开发过程中仍然需要关注：

- 数据表
- 字段
- SQL 语义

本质上，它解决的是：

> 如何更优雅地编写 SQL。

---

## QueryDSL

QueryDSL 提供类型安全的查询构建能力。

它依然建立在数据库模型之上。

关注的是数据库访问，而不是业务语义。

---

## BizQuery

BizQuery 面向的是业务查询。

应用提交的是 Business DSL。

BizQuery 根据业务语义完成查询执行，并返回统一的 Java 查询结果。

开发人员无需针对每一种业务统计开发新的查询接口。

---

# 两种不同的查询模式

传统 Java 框架执行的是预定义查询。

```
Java Method

      │

      ▼

SQL

      │

      ▼

Database
```

BizQuery 执行的是运行时动态产生的业务查询。

```
Business DSL

      │

      ▼

BizQuery

      │

      ▼

QueryResult<T>
```

二者并不存在竞争关系。

它们面向的是不同的应用场景。

---

# 适用场景

BizQuery 适用于查询需求无法提前确定，而是在运行时动态生成的业务系统。

例如：

- AI 智能助手
- 自助分析平台
- 智能报表系统
- 工作流平台
- 规则引擎
- 低代码平台

对于传统 CRUD 系统，MyBatis 等框架仍然是非常合适的选择。

BizQuery 并不是为了替代传统 ORM 或 SQL 框架，而是补充动态业务查询能力。

---

# 集成方式

BizQuery 可以无缝集成到现有 Spring Boot 项目。

业务系统只需：

```
Business DSL

      │

      ▼

BizQuery

      │

      ▼

QueryResult<T>
```

应用无需关心底层数据访问方式。

BizQuery 负责统一完成查询执行。

---

# 设计理念（Design Principles）

## 业务优先（Business First）

业务系统描述的是业务语义，而不是数据库实现。

---

## 执行优先（Execution Only）

BizQuery 只负责执行业务查询。

Business DSL 的生成不属于框架职责。

---

## 存储无关（Storage Independent）

Business DSL 与具体的数据源实现解耦。

底层可以采用关系数据库、搜索引擎、REST API 等不同数据源。

---

## 与现有框架协同（Framework Compatibility）

BizQuery 可以与 MyBatis、JPA、jOOQ 等框架协同工作。

它并不试图替代已有的数据访问框架，而是为企业应用提供统一的 Business DSL 执行能力。

---

# 一句话描述

> **传统框架执行开发人员预定义的查询，BizQuery 执行运行时动态产生的业务查询。**