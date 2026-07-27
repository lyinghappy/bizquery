package com.bizquery.metadata.registry;


import com.bizquery.metadata.DatasetMetadata;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Getter
public class MetadataRegistry {
    /**
     * dataset -> metadata
     */
    private final Map<String, DatasetMetadata> datasets = new LinkedHashMap<>();

    public MetadataRegistry(List<DatasetMetadata> metadataList) {
        for(DatasetMetadata metadata : metadataList){
            register(metadata);
        }
    }

    public void register(DatasetMetadata dataset) {
        datasets.put(dataset.getName(), dataset);
    }

    public DatasetMetadata getDataset(String name) {
        DatasetMetadata metadata = datasets.get(name);

        if(metadata == null){
            throw new IllegalArgumentException("Dataset not found: " + name);
        }

        return metadata;
    }

}
