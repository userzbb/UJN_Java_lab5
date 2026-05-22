package com.zzb.image.listener;

import com.zzb.image.event.FilterParamChangedEvent;
import com.zzb.image.gui.ImageFilterApp;
import com.zzb.image.model.FilterParams;
import com.zzb.image.service.FourierTransformService;
import com.zzb.image.service.FrequencyFilterService;
import com.zzb.image.service.ImageIOService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.awt.image.BufferedImage;

/**
 * 滤波参数变化事件监听器 —— 使用 @EventListener 注解（事件处理方式 1）
 *
 * 当用户在 GUI 中拖动滑块修改滤波参数时，实时重新生成滤波器、
 * 施加滤波、执行 IFFT，并刷新滤波器蒙版和结果图像面板。
 */
@Component
public class FilterParamListener {

    @Autowired
    private FrequencyFilterService frequencyFilterService;

    @Autowired
    private FourierTransformService fourierTransformService;

    @Autowired
    private ImageIOService imageIOService;

    @Autowired
    private ImageFilterApp imageFilterApp;

    @EventListener
    public void onFilterParamChanged(FilterParamChangedEvent event) {
        try {
            FilterParams params = event.getParams();

            // 检查频谱数据是否已就绪
            FourierTransformService.ComplexResult spectrum = imageFilterApp.getCurrentSpectrum();
            if (spectrum == null) {
                return; // 尚未加载图像，忽略
            }

            long startTime = System.currentTimeMillis();

            int width = spectrum.getWidth();
            int height = spectrum.getHeight();

            // 1. 复制频谱数据（滤波器施加会修改原数据，需保留原始频谱）
            double[][] real = copyMatrix(spectrum.getReal());
            double[][] imag = copyMatrix(spectrum.getImag());

            // 2. 生成滤波器蒙版
            double[][] mask = frequencyFilterService.generateFilter(width, height, params);

            // 3. 显示滤波器蒙版
            BufferedImage maskImg = imageIOService.maskToImage(mask);
            imageFilterApp.setFilterMaskImage(maskImg);

            // 4. 施加滤波
            frequencyFilterService.applyFilter(real, imag, mask);

            // 5. 显示滤波后的频谱
            BufferedImage filteredSpectrum = imageIOService.toMagnitudeSpectrum(real, imag);
            imageFilterApp.setSpectrumImage(filteredSpectrum);

            // 6. IFFT 逆变换
            double[][] resultMatrix = fourierTransformService.inverseTransform(real, imag);

            // 7. 显示结果图像
            BufferedImage resultImage = imageIOService.arrayToImage(resultMatrix);
            imageFilterApp.setResultImage(resultImage);

            long elapsed = System.currentTimeMillis() - startTime;
            imageFilterApp.setStatus(String.format(
                    "滤波类型=%s  方式=%s  截止频率=%.2f  耗时=%dms",
                    params.getFilterType().getLabel(),
                    params.getFilterMode().getLabel(),
                    params.getCutoffFreq(),
                    elapsed));

        } catch (Exception e) {
            imageFilterApp.setStatus("滤波处理出错: " + e.getMessage());
            e.printStackTrace();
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
}
