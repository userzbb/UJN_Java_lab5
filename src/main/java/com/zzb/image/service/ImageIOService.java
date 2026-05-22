package com.zzb.image.service;

import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.WritableRaster;
import java.io.File;
import java.io.IOException;

@Service
public class ImageIOService {

    public BufferedImage loadImage(File file) throws IOException {
        BufferedImage original = ImageIO.read(file);
        if (original == null) {
            throw new IOException("无法读取图像文件: " + file.getAbsolutePath());
        }
        // 转换为灰度图
        BufferedImage gray = new BufferedImage(original.getWidth(), original.getHeight(),
                BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g = gray.createGraphics();
        g.drawImage(original, 0, 0, null);
        g.dispose();
        return gray;
    }

    public void saveImage(BufferedImage image, File file) throws IOException {
        String name = file.getName().toLowerCase();
        String format = name.endsWith(".png") ? "png"
                : name.endsWith(".jpg") || name.endsWith(".jpeg") ? "jpg"
                : name.endsWith(".bmp") ? "bmp" : "png";
        ImageIO.write(image, format, file);
    }

    /**
     * 将灰度图像转为 double[][] 矩阵，值归一化到 [0, 1]
     */
    public double[][] toGrayscaleArray(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        double[][] result = new double[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y);
                int gray = rgb & 0xFF; // 灰度图上 R=G=B
                result[y][x] = gray / 255.0;
            }
        }
        return result;
    }

    /**
     * 将 double[][] 矩阵还原为灰度 BufferedImage（值自动 clamp 到 [0, 1]）
     */
    public BufferedImage arrayToImage(double[][] data) {
        int height = data.length;
        int width = data[0].length;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int val = (int) Math.round(Math.max(0, Math.min(1, data[y][x])) * 255);
                int rgb = (val << 16) | (val << 8) | val;
                image.setRGB(x, y, rgb);
            }
        }
        return image;
    }

    /**
     * 计算对数幅度谱图像（用于可视化）
     * magnitude(u,v) = log(1 + sqrt(real^2 + imag^2))
     */
    public BufferedImage toMagnitudeSpectrum(double[][] real, double[][] imag) {
        int height = real.length;
        int width = real[0].length;
        double[][] mag = new double[height][width];
        double max = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                mag[y][x] = Math.log(1 + Math.sqrt(real[y][x] * real[y][x] + imag[y][x] * imag[y][x]));
                if (mag[y][x] > max) max = mag[y][x];
            }
        }
        // 归一化到 [0, 1]
        if (max > 0) {
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    mag[y][x] /= max;
                }
            }
        }
        return arrayToImage(mag);
    }

    /**
     * 将 double[][] 矩阵转为显示用图像（不做 clamp 缩放，用于滤波器蒙版预览）
     */
    public BufferedImage maskToImage(double[][] mask) {
        int height = mask.length;
        int width = mask[0].length;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int val = (int) Math.round(mask[y][x] * 255);
                if (val < 0) val = 0;
                if (val > 255) val = 255;
                int rgb = (val << 16) | (val << 8) | val;
                image.setRGB(x, y, rgb);
            }
        }
        return image;
    }
}
