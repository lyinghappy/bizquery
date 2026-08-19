package com.bizquery.router;

import com.bizquery.metadata.DatasetMetadata;
import com.bizquery.metadata.registry.MetadataRegistry;
import com.bizquery.model.QueryRequest;

public interface DSLGenerator {
    QueryRequest generateDSL(MetadataRegistry metadataRegistry, String datasetName,String question);
}
