package com.zzb.image.model;

/**
 * 滤波参数值对象
 */
public class FilterParams {
    private FilterType filterType;
    private FilterMode filterMode;
    private double cutoffFreq;      // 截止频率 D0，归一化值 (0~1)
    private int order;              // 巴特沃斯阶数 n
    private double bandwidth;       // 带宽 W，归一化值 (0~1)，用于带通

    public FilterParams() {
        this.filterType = FilterType.LOW_PASS;
        this.filterMode = FilterMode.GAUSSIAN;
        this.cutoffFreq = 0.3;
        this.order = 2;
        this.bandwidth = 0.2;
    }

    public FilterParams(FilterType filterType, FilterMode filterMode,
                        double cutoffFreq, int order, double bandwidth) {
        this.filterType = filterType;
        this.filterMode = filterMode;
        this.cutoffFreq = cutoffFreq;
        this.order = order;
        this.bandwidth = bandwidth;
    }

    public FilterType getFilterType() { return filterType; }
    public void setFilterType(FilterType filterType) { this.filterType = filterType; }

    public FilterMode getFilterMode() { return filterMode; }
    public void setFilterMode(FilterMode filterMode) { this.filterMode = filterMode; }

    public double getCutoffFreq() { return cutoffFreq; }
    public void setCutoffFreq(double cutoffFreq) { this.cutoffFreq = cutoffFreq; }

    public int getOrder() { return order; }
    public void setOrder(int order) { this.order = order; }

    public double getBandwidth() { return bandwidth; }
    public void setBandwidth(double bandwidth) { this.bandwidth = bandwidth; }
}
