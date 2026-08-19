package com.bizquery.context;

import com.bizquery.metadata.DatasetMetadata;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.stream.Collectors;

@Data
@Builder
public class DatasetContextBuilder {
    public List<DatasetContext> build(List<DatasetMetadata> datasets){
        return datasets.stream()
                .map(dataset ->
                        DatasetContext.builder()
                                .name(dataset.getName())
                                .description(dataset.getDescription())
                                .build()
                )
                .collect(Collectors.toList());
    }
}
