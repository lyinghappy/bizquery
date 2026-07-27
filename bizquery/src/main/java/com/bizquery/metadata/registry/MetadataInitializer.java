package com.bizquery.metadata.registry;

import com.bizquery.metadata.DatasetMetadata;

import java.util.List;

public interface MetadataInitializer {
    List<DatasetMetadata> initialize();
}
