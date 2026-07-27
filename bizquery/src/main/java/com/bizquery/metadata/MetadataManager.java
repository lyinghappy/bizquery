package com.bizquery.metadata;


import com.bizquery.metadata.registry.MetadataRegistry;


public class MetadataManager {

    private final MetadataRegistry registry;

    public MetadataManager(MetadataRegistry registry){
        this.registry = registry;
    }


    public DatasetMetadata getDataset(String name){
        return registry.getDataset(name);
    }
}
