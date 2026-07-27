import com.bizquery.enums.DataType;
import com.bizquery.metadata.DatasetMetadata;
import com.bizquery.metadata.FieldMetadata;
import com.bizquery.metadata.registry.MetadataRegistry;
import com.bizquery.model.Metric;
import com.bizquery.model.QueryRequest;
import com.bizquery.planner.DefaultQueryPlanner;
import com.bizquery.planner.QueryPlan;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class QueryPlannerMetadataIntegrationTest {
    @Test
    public void testPlannerWithMetadataRegistry(){

        /*
         * 1. 创建 Metadata
         */
        DatasetMetadata parkMetadata =
                DatasetMetadata.builder()
                        .name("park")
                        .table("agriculture_park")
                        .fields(createFields())
                        .build();


        /*
         * 2. 创建 Registry
         */
        MetadataRegistry registry =
                new MetadataRegistry(
                        Collections.singletonList(
                                parkMetadata
                        )
                );


        /*
         * 3. 创建 QueryPlanner
         */
        DefaultQueryPlanner planner = new DefaultQueryPlanner(registry);


        /*
         * 4. 构造 DSL Request
         */

        QueryRequest request = new QueryRequest();

        request.setDataset("park");

        request.setDimensions(Arrays.asList("townName"));


        Metric metric = new Metric();

        metric.setName("totalArea");

        metric.setAggregation("SUM");

        request.setMetrics(Collections.singletonList(metric));


        /*
         * 5. 执行 Planner
         */

        QueryPlan plan = planner.build(request);

        /*
         * 6. 验证结果
         */
        assertEquals("agriculture_park", plan.getTable());

        assertEquals(2, plan.getSelectFields().size());


        assertEquals("town_name", plan.getGroupFields()
                .get(0));

        assertEquals("SUM(total_area) AS totalArea", plan.getSelectFields().get(1));
    }



    private Map<String, FieldMetadata> createFields(){


        Map<String, FieldMetadata> fields =
                new LinkedHashMap<>();


        fields.put(
                "townName",

                FieldMetadata.builder()
                        .name("townName")
                        .label("所属乡镇")
                        .column("town_name")
                        .dataType(DataType.STRING)
                        .build()
        );



        fields.put(
                "totalArea",

                FieldMetadata.builder()
                        .name("totalArea")
                        .label("园区面积")
                        .column("total_area")
                        .dataType(DataType.NUMBER)
                        .build()
        );


        return fields;

    }
}
