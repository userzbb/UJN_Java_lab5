package com.zzb.image.model;

/**
 * 滤波器逼近方式枚举
 */
public enum FilterMode {
    IDEAL("理想滤波器"),
    GAUSSIAN("高斯滤波器"),
    BUTTERWORTH("巴特沃斯滤波器");

    private final String label;

    FilterMode(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
