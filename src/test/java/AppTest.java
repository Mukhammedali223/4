import com.smartcity.smartscheduling.graph.model.Graph;
import com.smartcity.smartscheduling.graph.scc.TarjanSCC;
import com.smartcity.smartscheduling.util.Metrics;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AppTest {

    @Test
    public void testSmallCycle() {
        Graph g = new Graph(3);
        g.addEdge(0,1,1);
        g.addEdge(1,2,1);
        g.addEdge(2,0,1);
        Metrics m = new Metrics();
        TarjanSCC t = new TarjanSCC(g, m);
        List<List<Integer>> comps = t.run();
        // all nodes in one SCC
        assertEquals(1, comps.size());
        assertEquals(3, comps.get(0).size());
    }

    @Test
    public void testSimpleChain() {
        Graph g = new Graph(4);
        g.addEdge(0,1,1);
        g.addEdge(1,2,1);
        g.addEdge(2,3,1);
        Metrics m = new Metrics();
        TarjanSCC t = new TarjanSCC(g, m);
        List<List<Integer>> comps = t.run();
        // all singletons
        assertEquals(4, comps.size());
    }
}
