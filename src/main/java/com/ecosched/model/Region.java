package com.ecosched.model;

public record Region(String id, String name, String zone, int clearance,
                     int vcpuCapacity, double memCapacityGb,
                     double pricePerVcpuHour, double egressPerGb,
                     double pue, double utcOffset, String dataClass) { }
