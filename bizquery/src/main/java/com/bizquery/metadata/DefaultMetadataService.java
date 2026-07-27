package com.bizquery.metadata;

import com.bizquery.metadata.registry.MetadataRegistry;

public class DefaultMetadataService implements MetadataService {

    private final MetadataRegistry registry;

    public DefaultMetadataService(MetadataRegistry registry) {
        this.registry = registry;
    }

    @Override
    public DatasetMetadata getDataset(String dataset) {
        DatasetMetadata metadata = registry.getDataset(dataset);

        if (metadata == null) {
            throw new IllegalArgumentException("Dataset not found : " + dataset);
        }
        return metadata;

    }

    @Override
    public FieldMetadata getField(String dataset, String field) {

        DatasetMetadata metadata = getDataset(dataset);

        FieldMetadata fieldMetadata = metadata.getFields().get(field);

        if (fieldMetadata == null) {
            throw new IllegalArgumentException("Field not found : " + field);
        }
        return fieldMetadata;

    }

}
