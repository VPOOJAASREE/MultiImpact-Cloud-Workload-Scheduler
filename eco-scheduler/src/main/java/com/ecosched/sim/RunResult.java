package com.ecosched.sim;

import java.util.List;

public record RunResult(String strategy, RunMetrics metrics, List<Decision> decisions) { }
