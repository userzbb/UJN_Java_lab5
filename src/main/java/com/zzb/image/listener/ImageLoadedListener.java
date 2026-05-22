package com.zzb.image.listener;

import com.zzb.image.event.ImageLoadedEvent;
import com.zzb.image.gui.ImageFilterApp;
import com.zzb.image.service.FourierTransformService;
import com.zzb.image.service.ImageIOService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.awt.image.BufferedImage;

/**
 * 图像加载事件监听器 —— 实现 ApplicationListener 接口（事件处理方式 2）
 *
 * 当用户通过 GUI 打开一张图片后，自动执行 FFT 并刷新频谱显示。
 */
@Component
public class ImageLoadedListener implements ApplicationListener<ImageLoadedEvent> {

    @Autowired
    private ImageIOService imageIOService;

    @Autowired
    private FourierTransformService fourierTransformService;

    @Autowired
    private ImageFilterApp imageFilterApp;

    @Override
    public void onApplicationEvent(ImageLoadedEvent event) {
        try {
            BufferedImage image = event.getImage();

            // 1. 显示原始图像
            imageFilterApp.setOriginalImage(image);

            // 2. 转为灰度矩阵
            double[][] grayMatrix = imageIOService.toGrayscaleArray(image);

            // 3. FFT 正变换
            FourierTransformService.ComplexResult freqResult =
                    fourierTransformService.forwardTransform(grayMatrix);

            // 4. 显示幅度谱
            BufferedImage spectrumImg = imageIOService.toMagnitudeSpectrum(
                    freqResult.getReal(), freqResult.getImag());
            imageFilterApp.setSpectrumImage(spectrumImg);

            // 5. 存储频谱数据供后续滤波使用
            imageFilterApp.setCurrentSpectrum(freqResult);
            imageFilterApp.setGrayMatrix(grayMatrix);

            // 6. 触发一次滤波器更新以显示初始结果
            imageFilterApp.notifyFilterChanged();

            imageFilterApp.setStatus("图像加载完成: " + event.getFilePath());
        } catch (Exception e) {
            imageFilterApp.setStatus("处理出错: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
