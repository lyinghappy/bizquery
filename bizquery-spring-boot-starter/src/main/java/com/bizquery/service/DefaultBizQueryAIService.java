package com.bizquery.service;

import com.bizquery.context.DatasetContext;
import com.bizquery.context.DatasetContextBuilder;
import com.bizquery.executor.SQLStatement;
import com.bizquery.metadata.DatasetMetadata;
import com.bizquery.metadata.registry.MetadataRegistry;
import com.bizquery.model.QueryRequest;
import com.bizquery.router.DSLGenerator;
import com.bizquery.router.DatasetRouter;
import com.bizquery.router.DefaultDatasetRouter;
import com.bizquery.runtime.BizQueryRuntime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

public class DefaultBizQueryAIService implements BizQueryAIService {
    @Autowired
    private  BizQueryRuntime bizQueryRuntime;

    private final DatasetRouter datasetRouter;

    private final DSLGenerator dslGenerator;

    private final MetadataRegistry metadataRegistry;


    public DefaultBizQueryAIService(DatasetRouter datasetRouter, DSLGenerator dslGenerator, MetadataRegistry metadataRegistry) {
        this.datasetRouter = datasetRouter;
        this.dslGenerator = dslGenerator;
        this.metadataRegistry = metadataRegistry;
    }


    @Override
    public QueryRequest generateDSL(String question) {

        List<DatasetMetadata> datasets = metadataRegistry.getDatasets().values().stream().collect(Collectors.toList());
        // 1. 选择 dataset
        String datasetName = datasetRouter.route(datasets, question);


        // 2. 获取 DatasetMetadata
        DatasetMetadata dataset = metadataRegistry.getDataset(datasetName);


        if (dataset == null) {
            throw new IllegalArgumentException("Dataset not found: " + datasetName);
        }


        // 3. 生成 DSL
        return dslGenerator.generateDSL(metadataRegistry, datasetName, question);
    }

    @Override
    public SQLStatement buildSQL(QueryRequest queryRequest) {
        return bizQueryRuntime.execute(queryRequest);
    }
}
