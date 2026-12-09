package com.ecosched.sim;

import com.ecosched.model.Action;
import com.ecosched.model.Emissions;

public record Decision(int jobId, String strategy, String status, Action action, String region, int start, int completion,
                       Emissions emissions, double cost, double transferGb, int feasibleCount, String rationale) { }
