import com.bizquery.model.QueryRequest;
import com.bizquery.parser.DSLParser;
import com.bizquery.parser.JsonDSLParser;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

public class DSLParserTest {
    @Test
    public void testParse(){

        String json = "{" +
                "\"dataset\":\"park\"," +
                "\"dimensions\":[" +
                "\"town\"" +
                "]," +
                "\"metrics\":[" +
                "{" +
                "\"name\":\"area\"," +
                "\"aggregation\":\"sum\"" +
                "}" +
                "]" +
                "}";


        DSLParser parser = new JsonDSLParser();

        QueryRequest request = parser.parse(json);


        System.out.println(request.getDataset());

        System.out.println(
                request.getMetrics()
                        .get(0)
                        .getName()
        );

    }

}
