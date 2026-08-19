package com.bizquery.loader;

import com.bizquery.autoconfigure.DatasetProperties;
import com.bizquery.metadata.DatasetMetadata;
import com.bizquery.metadata.RelationMetadata;
import org.springframework.stereotype.Component;

@Component
public class JoinMetadataLoader {
    public void load(DatasetMetadata metadata, DatasetProperties properties) {
        for (RelationMetadata relation : properties.getRelations()) {
            metadata.getRelations().put(relation.getTargetDataset(), relation);
        }
    }
}
