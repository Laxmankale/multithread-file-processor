package org.fileprocessor.model;

public class StatsResult {

    public double totalSalary;
    public double maxSalary;
    public int count;

    public StatsResult(double totalSalary, double maxSalary, int count) {
        this.totalSalary = totalSalary;
        this.maxSalary = maxSalary;
        this.count = count;
    }
}
