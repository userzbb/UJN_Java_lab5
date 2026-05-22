package com.zzb.image.service;

import com.zzb.image.model.FilterMode;
import com.zzb.image.model.FilterParams;
import com.zzb.image.model.FilterType;
import org.springframework.stereotype.Service;

/**
 * 频域滤波器生成与施加服务
 */
@Service
public class FrequencyFilterService {

    /**
     * 根据参数生成滤波器蒙版矩阵（尺寸与频谱图一致）
     * 蒙版值域 [0, 1]，1 表示保留，0 表示滤除
     */
    public double[][] generateFilter(int width, int height, FilterParams params) {
        double[][] filter = new double[height][width];
        double centerX = width / 2.0;
        double centerY = height / 2.0;
        double maxDist = Math.sqrt(centerX * centerX + centerY * centerY);

        // 将归一化截止频率转为像素距离
        double d0 = params.getCutoffFreq() * maxDist;
        double bandwidth = params.getBandwidth() * maxDist;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                double dist = Math.sqrt((x - centerX) * (x - centerX) + (y - centerY) * (y - centerY));

                double h;
                switch (params.getFilterType()) {
                    case LOW_PASS:
                        h = lowPass(dist, d0, params);
                        break;
                    case HIGH_PASS:
                        h = highPass(dist, d0, params);
                        break;
                    case BAND_PASS:
                        h = bandPass(dist, d0, bandwidth, params);
                        break;
                    default:
                        h = 1.0;
                }
                filter[y][x] = h;
            }
        }
        return filter;
    }

    /**
     * 将滤波器蒙版逐元素施加到频谱上
     */
    public void applyFilter(double[][] real, double[][] imag, double[][] mask) {
        int height = real.length;
        int width = real[0].length;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                real[y][x] *= mask[y][x];
                imag[y][x] *= mask[y][x];
            }
        }
    }

    // ==================== 低通 ====================

    private double lowPass(double dist, double d0, FilterParams params) {
        FilterMode mode = params.getFilterMode();
        if (mode == FilterMode.IDEAL) {
            return dist <= d0 ? 1.0 : 0.0;
        } else if (mode == FilterMode.GAUSSIAN) {
            return Math.exp(-(dist * dist) / (2.0 * d0 * d0));
        } else { // BUTTERWORTH
            int n = params.getOrder();
            if (d0 < 0.001) return 1.0;
            return 1.0 / (1.0 + Math.pow(dist / d0, 2.0 * n));
        }
    }

    // ==================== 高通 ====================

    private double highPass(double dist, double d0, FilterParams params) {
        // H_high = 1 - H_low
        // 临时占位参数只使用 mode 和 order
        FilterParams lowParams = new FilterParams(FilterType.LOW_PASS,
                params.getFilterMode(), params.getCutoffFreq(), params.getOrder(),
                params.getBandwidth());
        return 1.0 - lowPass(dist, d0, lowParams);
    }

    // ==================== 带通 ====================

    private double bandPass(double dist, double d0, double bandwidth, FilterParams params) {
        // H_band = H_low(dist, d0+band/2) × H_high(dist, d0-band/2)
        double dLow = d0 - bandwidth / 2.0;
        double dHigh = d0 + bandwidth / 2.0;
        if (dLow < 0) dLow = 0.01;

        FilterParams temp = new FilterParams(FilterType.LOW_PASS, params.getFilterMode(),
                params.getCutoffFreq(), params.getOrder(), params.getBandwidth());

        double lowH = lowPass(dist, dHigh, temp);
        double highH = 1.0 - lowPass(dist, dLow, temp);
        return lowH * highH;
    }
}
