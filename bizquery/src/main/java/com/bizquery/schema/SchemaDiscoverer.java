package com.bizquery.schema;

public interface SchemaDiscoverer {
    DatabaseObjectSchema discover(String name);
}
