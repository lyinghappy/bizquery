package com.bizquery.context;

import com.bizquery.metadata.DatasetMetadata;
import com.bizquery.metadata.FieldMetadata;
import com.bizquery.metadata.ProjectionMetadata;
import com.bizquery.metadata.RelationMetadata;
import com.bizquery.metadata.registry.MetadataRegistry;
import lombok.Builder;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Builder
public class DSLContextBuilder {
    public DatasetDSLContext build(MetadataRegistry metadataRegistry,String datasetName){
        DatasetMetadata dataset = metadataRegistry.getDataset(datasetName);
        // 获取关联数据集上下文
        List<DatasetDSLContext> relatedDatasets = new ArrayList<>();
        if(dataset.getRelations() != null && !dataset.getRelations().isEmpty()){
            for(RelationMetadata relation : dataset.getRelations().values()){
                // 构建关系数据集
                DatasetMetadata relatedDatasetMetadata = metadataRegistry.getDataset(relation.getTargetDataset());
                DatasetDSLContext relatedDataset = DatasetDSLContext.builder()
                        .name(relation.getTargetDataset())
                        .description(relatedDatasetMetadata.getDescription())
                        .fields(
                                relatedDatasetMetadata.getFields()
                                        .values()
                                        .stream()
                                        .map(this::convertField)
                                        .collect(Collectors.toList())
                        )
                        .build();
                // 添加到关联数据集上下文
                relatedDatasets.add(relatedDataset);
            }
        }

        return DatasetDSLContext.builder()
                .name(dataset.getName())
                .description(dataset.getDescription())
                .fields(
                        dataset.getFields()
                                .values()
                                .stream()
                                .map(this::convertField)
                                .collect(Collectors.toList())
                )
                .projections(
                        dataset.getProjections()
                                .values()
                                .stream()
                                .map(this::convertProjection)
                                .collect(Collectors.toList())
                )
                .relatedDatasets(relatedDatasets)
                .build();
    }

    private FieldContext convertField(FieldMetadata field) {
        return FieldContext.builder()
                .name(field.getName())
                .description(field.getLabel())
                .dataType(field.getDataType())
                .build();
    }

    private ProjectionContext convertProjection(ProjectionMetadata projection) {
        return ProjectionContext.builder()
                .name(projection.getName())
                .description(projection.getLabel())
                .fields(projection.getFields())
                .build();
    }
}
