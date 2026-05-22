package com.zzb.image.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * 图像显示面板 —— 封装图像缩放显示和标题
 */
public class ImagePanel extends JPanel {

    private BufferedImage image;
    private String title;

    public ImagePanel(String title) {
        this.title = title;
        setPreferredSize(new Dimension(400, 400));
        setBackground(Color.DARK_GRAY);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(Color.GRAY), title),
                BorderFactory.createEmptyBorder(4, 4, 4, 4)));
    }

    public void setImage(BufferedImage image) {
        this.image = image;
        repaint();
    }

    public BufferedImage getImage() {
        return image;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (image == null) {
            g.setColor(Color.LIGHT_GRAY);
            g.setFont(new Font("SansSerif", Font.PLAIN, 14));
            String msg = "无图像";
            FontMetrics fm = g.getFontMetrics();
            g.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, getHeight() / 2);
            return;
        }
        // 等比缩放绘制
        double scaleX = (double) (getWidth() - 20) / image.getWidth();
        double scaleY = (double) (getHeight() - 20) / image.getHeight();
        double scale = Math.min(scaleX, scaleY);
        int drawW = (int) (image.getWidth() * scale);
        int drawH = (int) (image.getHeight() * scale);
        int x = (getWidth() - drawW) / 2;
        int y = (getHeight() - drawH) / 2;
        g.drawImage(image, x, y, drawW, drawH, this);
    }
}
