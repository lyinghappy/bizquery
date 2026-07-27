import com.bizquery.builder.DefaultSQLBuilder;
import com.bizquery.builder.SQLBuilder;
import com.bizquery.executor.SQLStatement;
import com.bizquery.planner.QueryCondition;
import com.bizquery.planner.QueryPlan;
import org.junit.jupiter.api.Test;


import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;


import static org.junit.jupiter.api.Assertions.*;


public class SQLBuilderTest {

    @Test
    public void testBuildSQL(){
        QueryCondition condition = QueryCondition.builder()
                        .field("town")
                        .column("town_name")
                        .operator("=")
                        .build();

        Map<String,Object> parameters = new HashMap<>();
        parameters.put("town","兴庆区");


        QueryPlan plan = QueryPlan.builder().table("agriculture_park")
                        .selectFields(Arrays.asList("town_name", "SUM(total_area) AS area"))
                        .groupFields(
                                Arrays.asList(
                                        "town_name"
                                )
                        )
                        .conditions(
                                Arrays.asList(
                                      condition
                                )
                        )
                        .parameters(parameters)
                        .build();



        SQLBuilder builder = new DefaultSQLBuilder();
        SQLStatement sql = builder.build(plan);

        System.out.println(sql.getSql());
        System.out.println(sql.getParameters());


        assertEquals(
                "SELECT town_name, SUM(total_area) AS area FROM agriculture_park WHERE town_name = #{filters.town} GROUP BY town_name;",
                sql.getSql()
        );

    }

}