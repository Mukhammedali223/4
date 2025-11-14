package com.smartcity.smartscheduling.util;

/**
 * Simple metrics container — counters and timing fields.
 */
public class Metrics {
    public long sccNodeVisits = 0;
    public long sccEdgeTraversals = 0;
    public long kahnPushes = 0;
    public long kahnPops = 0;
    public long dagRelaxations = 0;

    public long timeSCCNs = 0;
    public long timeCondensationNs = 0;
    public long timeTopoNs = 0;
    public long timeDagSpNs = 0;

    @Override
    public String toString() {
        return String.format(
                "Metrics{ sccNodeVisits=%d, sccEdgeTraversals=%d, kahnPushes=%d, kahnPops=%d, dagRelaxations=%d, timeSCCms=%.3f, timeTopoMs=%.3f, timeDagSpMs=%.3f }",
                sccNodeVisits, sccEdgeTraversals, kahnPushes, kahnPops, dagRelaxations,
                timeSCCNs/1e6, timeTopoNs/1e6, timeDagSpNs/1e6
        );
    }
}
