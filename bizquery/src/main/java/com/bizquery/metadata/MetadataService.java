package com.bizquery.metadata;

public interface MetadataService {

    /**
     * 获取数据集
     */
    DatasetMetadata getDataset(String dataset);

    /**
     * 获取字段定义
     */
    FieldMetadata getField(String dataset, String field);

}
