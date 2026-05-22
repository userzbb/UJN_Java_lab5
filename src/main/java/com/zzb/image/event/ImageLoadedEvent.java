package com.zzb.image.event;

import org.springframework.context.ApplicationEvent;

import java.awt.image.BufferedImage;

/**
 * 图像加载完成事件 —— 由 ApplicationListener 接口监听
 */
public class ImageLoadedEvent extends ApplicationEvent {

    private final BufferedImage image;
    private final String filePath;

    public ImageLoadedEvent(Object source, BufferedImage image, String filePath) {
        super(source);
        this.image = image;
        this.filePath = filePath;
    }

    public BufferedImage getImage() {
        return image;
    }

    public String getFilePath() {
        return filePath;
    }
}
