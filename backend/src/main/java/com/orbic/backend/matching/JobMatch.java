
package com.orbic.backend.matching;

import com.orbic.backend.job.Job;
import java.util.List;

public record JobMatch(
    Job job,
    int score,
    List<String> reasons
) {}
