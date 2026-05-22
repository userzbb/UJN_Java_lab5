package com.zzb.image.runner;

import com.zzb.image.gui.ImageFilterApp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 应用启动器 —— 在 Spring 上下文就绪后启动 Swing GUI
 * 无头模式（如测试环境）下自动跳过 GUI 初始化
 */
@Component
public class AppRunner implements CommandLineRunner {

    @Autowired
    private ImageFilterApp imageFilterApp;

    @Override
    public void run(String... args) {
        imageFilterApp.show();
    }
}
