package com.bizquery.metadata.registry;


import com.bizquery.metadata.DatasetMetadata;
import com.bizquery.metadata.MetadataGenerator;
import com.bizquery.schema.SchemaDiscoverer;
import com.bizquery.schema.TableSchema;


import java.util.List;
import java.util.stream.Collectors;



public class JdbcMetadataInitializer implements MetadataInitializer {
    private final SchemaDiscoverer schemaDiscoverer;

    private final MetadataGenerator metadataGenerator;

    private final List<String> tables;


    public JdbcMetadataInitializer(SchemaDiscoverer schemaDiscoverer, MetadataGenerator metadataGenerator, List<String> tables){
        this.schemaDiscoverer = schemaDiscoverer;
        this.metadataGenerator = metadataGenerator;
        this.tables = tables;
    }



    @Override
    public List<DatasetMetadata> initialize(){
        return tables.stream()
                .map(schemaDiscoverer::discover)
                .map(metadataGenerator::generate)
                .collect(Collectors.toList());
    }

}
