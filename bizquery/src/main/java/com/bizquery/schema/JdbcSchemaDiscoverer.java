package com.bizquery.schema;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class JdbcSchemaDiscoverer implements SchemaDiscoverer{
    private final DataSource dataSource;


    public JdbcSchemaDiscoverer(DataSource dataSource) {
        this.dataSource = dataSource;
    }


    @Override
    public TableSchema discover(String tableName) {
        TableSchema table = new TableSchema();
        table.setTableName(tableName);

        List<ColumnSchema> columns = new ArrayList<>();

        try(Connection connection = dataSource.getConnection()) {
            DatabaseMetaData meta = connection.getMetaData();

            ResultSet rs = meta.getColumns(
                            null,
                            null,
                            tableName,
                            "%"
                    );
            while(rs.next()) {
                ColumnSchema column = new ColumnSchema();
                column.setColumnName(rs.getString("COLUMN_NAME"));
                column.setDataType(DatabaseTypeConverter.convert(
                        rs.getString("TYPE_NAME")
                ));
                column.setNullable(
                        "YES".equals(
                                rs.getString(
                                        "IS_NULLABLE"
                                )
                        )
                );

                column.setComment(
                        rs.getString(
                                "REMARKS"
                        )
                );

                columns.add(column);
            }


        }catch(Exception e){
            throw new RuntimeException("Schema discover failed", e);
        }

        table.setColumns(columns);
        return table;

    }
}
