package com.bizquery.schema;

import com.bizquery.enums.DatabaseObjectType;
import com.bizquery.naming.SnakeCaseFieldNamingStrategy;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class JdbcSchemaDiscoverer implements SchemaDiscoverer{
    private final DataSource dataSource;


    public JdbcSchemaDiscoverer(DataSource dataSource) {
        this.dataSource = dataSource;
    }


    @Override
    public DatabaseObjectSchema discover(String objectName) {
        String databaseObjectName = SnakeCaseFieldNamingStrategy.camelToSnake(objectName);
        DatabaseObjectType type = getObjectType(databaseObjectName);
        DatabaseObjectSchema schema;

        switch (type) {
            case TABLE:
                schema = new TableSchema();
                break;
            case VIEW:
                schema = new ViewSchema();
                break;
            case MATERIALIZED_VIEW:
                schema = new MaterializedViewSchema();
                break;
            default:
                throw new RuntimeException("Unsupported database object type:" + type);
        }

        schema.setName(databaseObjectName);
        schema.setType(type);
        schema.setComment(discoverComment(databaseObjectName));
        schema.setColumns(discoverColumns(databaseObjectName));

        return schema;
    }

    private DatabaseObjectType getObjectType(String databaseObjectName){
        try(Connection connection = dataSource.getConnection()) {
            DatabaseMetaData meta = connection.getMetaData();

            ResultSet rs = meta.getTables(null, null, databaseObjectName,
                            new String[]{"TABLE", "VIEW", "MATERIALIZED VIEW"}
                         );

            if(rs.next()){
                String type = rs.getString("TABLE_TYPE");
                if("TABLE".equalsIgnoreCase(type)){
                    return DatabaseObjectType.TABLE;
                }

                if("VIEW".equalsIgnoreCase(type)){
                    return DatabaseObjectType.VIEW;
                }

                if("MATERIALIZED VIEW".equalsIgnoreCase(type)){
                    return DatabaseObjectType.MATERIALIZED_VIEW;
                }
            }
        }catch(Exception e){
            throw new RuntimeException("Discover object type failed", e);
        }

        throw new RuntimeException("Database object not found:" + databaseObjectName);
    }

    private List<ColumnSchema> discoverColumns(String objectName){
        List<ColumnSchema> columns = new ArrayList<>();

        try(Connection connection = dataSource.getConnection()) {
            DatabaseMetaData meta = connection.getMetaData();

            ResultSet rs = meta.getColumns(
                            null,
                            null,
                            objectName,
                            "%"
                          );

            while(rs.next()){
                ColumnSchema column = new ColumnSchema();
                column.setColumnName(rs.getString("COLUMN_NAME"));
                column.setDataType(
                        DatabaseTypeConverter.convert(rs.getString("TYPE_NAME"))
                );

                column.setNullable(
                        "YES".equals(rs.getString("IS_NULLABLE"))
                );

                column.setComment(
                        rs.getString("REMARKS")
                );
                columns.add(column);
            }
        }catch(Exception e){
            throw new RuntimeException("Discover columns failed", e);
        }
        return columns;
    }

    private String discoverComment(String objectName){
        String sql = " SELECT obj_description( ?::regclass) ";

        try{
            Connection connection = dataSource.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, objectName);
            ResultSet rs = ps.executeQuery();

            if(rs.next()){
                return rs.getString(1);
            }
        }catch(Exception e){
            throw new RuntimeException("Discover comment failed", e);
        }

        return null;
    }
}
