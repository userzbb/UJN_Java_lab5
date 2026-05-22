package com.zzb.image.service;

import org.jtransforms.fft.DoubleFFT_2D;
import org.springframework.stereotype.Service;

/**
 * 二维 FFT/IFFT 运算服务
 */
@Service
public class FourierTransformService {

    /**
     * 二维 FFT 正变换（实序列输入）
     * 返回复数结果（实部+虚部，频谱已中心化 fftshift）
     */
    public ComplexResult forwardTransform(double[][] input) {
        int height = input.length;
        int width = input[0].length;

        // JTransforms 的 DoubleFFT_2D 要求数组扁平化为 double[height][2*width]
        // 实部放偶数索引，虚部放奇数索引
        double[][] flat = new double[height][2 * width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                flat[y][2 * x] = input[y][x];
                flat[y][2 * x + 1] = 0;
            }
        }

        DoubleFFT_2D fft = new DoubleFFT_2D(height, width);
        fft.complexForward(flat);

        // 提取实部和虚部
        double[][] real = new double[height][width];
        double[][] imag = new double[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                real[y][x] = flat[y][2 * x];
                imag[y][x] = flat[y][2 * x + 1];
            }
        }

        // fftshift 将低频移到中心
        fftShift(real);
        fftShift(imag);

        return new ComplexResult(real, imag);
    }

    /**
     * 二维 IFFT 逆变换
     */
    public double[][] inverseTransform(double[][] real, double[][] imag) {
        int height = real.length;
        int width = real[0].length;

        // 先复制后做 ifftshift
        double[][] r = copyMatrix(real);
        double[][] c = copyMatrix(imag);
        fftShift(r); // 再次 fftshift = ifftshift
        fftShift(c);

        // 扁平化
        double[][] flat = new double[height][2 * width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                flat[y][2 * x] = r[y][x];
                flat[y][2 * x + 1] = c[y][x];
            }
        }

        DoubleFFT_2D fft = new DoubleFFT_2D(height, width);
        fft.complexInverse(flat, true); // true = scale by 1/(width*height)

        // 提取实部
        double[][] result = new double[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                result[y][x] = flat[y][2 * x];
            }
        }
        return result;
    }

    /**
     * 频谱中心化（fftshift）：将四象限互换，低频移到中心
     */
    public void fftShift(double[][] data) {
        int h = data.length;
        int w = data[0].length;
        int halfH = h / 2;
        int halfW = w / 2;

        // 上下半交换
        for (int y = 0; y < halfH; y++) {
            double[] tmp = data[y];
            data[y] = data[y + halfH];
            data[y + halfH] = tmp;
        }

        // 左右半交换
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < halfW; x++) {
                double tmp = data[y][x];
                data[y][x] = data[y][x + halfW];
                data[y][x + halfW] = tmp;
            }
        }
    }

    private double[][] copyMatrix(double[][] src) {
        int h = src.length;
        int w = src[0].length;
        double[][] dst = new double[h][w];
        for (int y = 0; y < h; y++) {
            System.arraycopy(src[y], 0, dst[y], 0, w);
        }
        return dst;
    }

    /**
     * 复数结果（频谱已中心化）
     */
    public static class ComplexResult {
        private final double[][] real;
        private final double[][] imag;

        public ComplexResult(double[][] real, double[][] imag) {
            this.real = real;
            this.imag = imag;
        }

        public double[][] getReal() { return real; }
        public double[][] getImag() { return imag; }
        public int getWidth() { return real[0].length; }
        public int getHeight() { return real.length; }
    }
}
