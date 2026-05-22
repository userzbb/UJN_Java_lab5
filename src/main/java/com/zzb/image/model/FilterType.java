package com.zzb.image.model;

/**
 * 滤波类型枚举
 */
public enum FilterType {
    LOW_PASS("低通滤波"),
    HIGH_PASS("高通滤波"),
    BAND_PASS("带通滤波");

    private final String label;

    FilterType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
