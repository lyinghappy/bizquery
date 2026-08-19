package com.bizquery.metadata;

import com.bizquery.naming.FieldNamingStrategy;
import com.bizquery.naming.SnakeCaseFieldNamingStrategy;
import com.bizquery.schema.ColumnSchema;
import com.bizquery.schema.DatabaseObjectSchema;
import com.bizquery.schema.TableSchema;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MetadataGenerator {
    private final FieldNamingStrategy namingStrategy;


    public MetadataGenerator(FieldNamingStrategy namingStrategy){
        this.namingStrategy = namingStrategy;
    }


    public DatasetMetadata generate(DatabaseObjectSchema schema){
        Map<String, FieldMetadata> fields =
                schema.getColumns()
                        .stream()
                        .map(this::convert)
                        .collect(Collectors.toMap(
                                FieldMetadata::getName,
                                field -> field,
                                (oldValue,newValue)->oldValue,
                                LinkedHashMap::new
                        ));

        return DatasetMetadata.builder()
                .name(namingStrategy.columnToField(schema.getName()))
                .table(schema.getName())
                .description(schema.getComment())
                .fields(fields)
                .build();
    }

    private FieldMetadata convert(ColumnSchema column){
        return FieldMetadata.builder()
                .name(namingStrategy.columnToField(column.getColumnName()))
                .label(column.getComment())
                .column(column.getColumnName())
                .dataType(column.getDataType())
                .build();

    }

}
