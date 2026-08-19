package com.bizquery.naming;

public interface FieldNamingStrategy {
    String columnToField(String column);

    String fieldToColumn(String field);
}
