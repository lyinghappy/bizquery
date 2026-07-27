package com.bizquery.schema;

public interface SchemaDiscoverer {
    TableSchema discover(String tableName);
}
