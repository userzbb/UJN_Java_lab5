package com.zzb.image.runner;

import com.zzb.image.gui.ImageFilterApp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;

/**
 * 应用启动器 —— 在 Spring 上下文就绪后启动 Swing GUI
 * 无头模式（如测试/CI 环境）下自动跳过
 */
@Component
public class AppRunner implements CommandLineRunner {

    @Autowired
    private ImageFilterApp imageFilterApp;

    @Override
    public void run(String... args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("[AppRunner] 无头模式，跳过 GUI 启动");
            return;
        }
        System.out.println("[AppRunner] 正在启动 GUI...");
        SwingUtilities.invokeLater(() -> {
            imageFilterApp.show();
            System.out.println("[AppRunner] GUI 窗口已显示");
        });
    }
}
