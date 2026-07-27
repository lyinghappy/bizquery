
import com.bizquery.metadata.DatasetMetadata;
import com.bizquery.metadata.FieldMetadata;
import com.bizquery.metadata.registry.MetadataRegistry;
import com.bizquery.model.Dimension;
import com.bizquery.model.Metric;
import com.bizquery.model.QueryRequest;
import com.bizquery.planner.DefaultQueryPlanner;
import com.bizquery.planner.QueryPlan;
import com.bizquery.planner.QueryPlanner;
import org.junit.jupiter.api.Test;


import java.util.*;


import static org.junit.jupiter.api.Assertions.*;


public class QueryPlannerTest {


    @Test
    public void testBuildQueryPlan(){
        /*
         * 1. 创建 Metadata
         *
         * 业务字段:
         *
         * town
         * area
         *
         * 映射数据库:
         *
         * town_name
         * total_area
         */

        Map<String, FieldMetadata> fields = new HashMap<>();
        fields.put(
                "town",
                FieldMetadata.builder()
                        .name("town")
                        .column("town_name")
                        .build()
        );

        fields.put(
                "area",
                FieldMetadata.builder()
                        .name("area")
                        .column("total_area")
                        .build()
        );

        DatasetMetadata metadata =
                DatasetMetadata.builder()
                        .name("park")
                        .table("agriculture_park")
                        .fields(fields)
                        .build();



        /*
         * 2. 创建 QueryRequest
         *
         * 等价于 DSL:
         *
         * {
         *   dataset:"park",
         *
         *   dimensions:[
         *      {
         *        name:"town"
         *      }
         *   ],
         *
         *   metrics:[
         *      {
         *        name:"area",
         *        aggregation:"sum"
         *      }
         *   ]
         * }
         *
         */

        List dimensions = new ArrayList();
        dimensions.add("town");

        List metrics = new ArrayList();
        metrics.add(Metric.builder()
                .name("area")
                .aggregation("sum")
                .build());

        QueryRequest request =
                QueryRequest.builder()
                        .dataset("park")
                        .dimensions(dimensions)
                        .metrics(
                               metrics
                        )
                        .build();



        /*
         * 3. 执行 QueryPlanner
         */

        MetadataRegistry registry = new MetadataRegistry(Arrays.asList(metadata));


        QueryPlanner planner = new DefaultQueryPlanner(registry);

        QueryPlan plan = planner.build(
                        request,
                        metadata
                );


        /*
         * 4. 验证结果
         */

        List selectedFields = new ArrayList();
        selectedFields.add("town_name");
        selectedFields.add("SUM(total_area) AS area");

        List groupFields = new ArrayList();
        groupFields.add("town_name");

        assertEquals(
                "agriculture_park",
                plan.getTable()
        );

        assertEquals(
                selectedFields,
                plan.getSelectFields()

        );

        assertEquals(
               groupFields, plan.getGroupFields()

        );

        System.out.println(
                "table:"
                        +
                        plan.getTable()
        );


        System.out.println(
                "select:"
                        +
                        plan.getSelectFields()
        );


        System.out.println(
                "group:"
                        +
                        plan.getGroupFields()
        );

    }

}