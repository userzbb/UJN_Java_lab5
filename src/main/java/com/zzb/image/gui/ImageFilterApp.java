package com.zzb.image.gui;

import com.zzb.image.event.FilterParamChangedEvent;
import com.zzb.image.event.ImageLoadedEvent;
import com.zzb.image.model.FilterMode;
import com.zzb.image.model.FilterParams;
import com.zzb.image.model.FilterType;
import com.zzb.image.service.FourierTransformService;
import com.zzb.image.service.ImageIOService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * 主 GUI 窗口 —— @Component 组件
 *
 * 使用组合而非继承 JFrame：Swing 组件在 show() 时才创建，
 * 避免测试 headless 模式下 JFrame 构造函数抛出 HeadlessException。
 *
 * 布局：左侧 2×2 图像面板网格，右侧控制面板
 */
@Component
public class ImageFilterApp {

    // 4 个图像面板（延迟初始化）
    private ImagePanel originalPanel;
    private ImagePanel spectrumPanel;
    private ImagePanel maskPanel;
    private ImagePanel resultPanel;

    // 控制控件（延迟初始化）
    private JComboBox<FilterType> filterTypeCombo;
    private JComboBox<FilterMode> filterModeCombo;
    private JSlider cutoffSlider;
    private JSlider orderSlider;
    private JSlider bandwidthSlider;
    private JLabel statusLabel;
    private JFrame frame;

    private final FilterParams currentParams = new FilterParams();

    // 当前频谱数据（供监听器使用）
    private FourierTransformService.ComplexResult currentSpectrum;
    private double[][] grayMatrix;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Autowired
    private ImageIOService imageIOService;

    /**
     * 构造函数不做任何 Swing 操作 —— 安全在 headless 模式下运行
     */
    public ImageFilterApp() {
        // 所有 UI 初始化延迟到 show() 方法
    }

    /**
     * 创建并显示 GUI（仅在非 headless 环境下调用）
     */
    public void show() {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("[ImageFilterApp] 无头模式，跳过 GUI 显示");
            return;
        }

        // 创建图像面板
        originalPanel = new ImagePanel("原始图像");
        spectrumPanel = new ImagePanel("幅度谱");
        maskPanel = new ImagePanel("滤波器蒙版");
        resultPanel = new ImagePanel("滤波结果");

        // 创建控制控件
        filterTypeCombo = new JComboBox<>(FilterType.values());
        filterModeCombo = new JComboBox<>(FilterMode.values());
        cutoffSlider = new JSlider(1, 100, 30);
        orderSlider = new JSlider(1, 10, 2);
        bandwidthSlider = new JSlider(1, 50, 20);
        statusLabel = new JLabel("就绪 — 请打开一张图片");

        // 构建窗口
        frame = new JFrame("图像频域滤波可视化系统");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 750);
        frame.setLocationRelativeTo(null);
        frame.setJMenuBar(createMenuBar());
        frame.add(createMainPanel(), BorderLayout.CENTER);
        frame.add(createStatusBar(), BorderLayout.SOUTH);
        frame.setVisible(true);

        bindEvents();
    }

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu fileMenu = new JMenu("文件");

        JMenuItem openItem = new JMenuItem("打开图片...");
        openItem.addActionListener(e -> openImage());
        fileMenu.add(openItem);

        JMenuItem saveItem = new JMenuItem("保存结果...");
        saveItem.addActionListener(e -> saveResult());
        fileMenu.add(saveItem);

        fileMenu.addSeparator();

        JMenuItem exitItem = new JMenuItem("退出");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);

        bar.add(fileMenu);
        return bar;
    }

    private JPanel createMainPanel() {
        // 左侧：2×2 图像网格
        JPanel imageGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        imageGrid.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        imageGrid.add(originalPanel);
        imageGrid.add(spectrumPanel);
        imageGrid.add(maskPanel);
        imageGrid.add(resultPanel);

        // 右侧：控制面板
        JPanel controlPanel = createControlPanel();

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                imageGrid, controlPanel);
        splitPane.setResizeWeight(0.72);
        splitPane.setDividerLocation(860);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(splitPane, BorderLayout.CENTER);
        return mainPanel;
    }

    private JPanel createStatusBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.setBorder(BorderFactory.createLoweredSoftBevelBorder());
        bar.add(statusLabel);
        return bar;
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("滤波参数控制"));
        panel.setPreferredSize(new Dimension(300, 600));

        panel.add(createLabeledComponent("滤波类型", filterTypeCombo));
        panel.add(Box.createVerticalStrut(12));
        panel.add(createLabeledComponent("逼近方式", filterModeCombo));
        panel.add(Box.createVerticalStrut(12));

        // 截止频率
        cutoffSlider.setMajorTickSpacing(25);
        cutoffSlider.setMinorTickSpacing(5);
        cutoffSlider.setPaintTicks(true);
        cutoffSlider.setPaintLabels(true);
        JLabel cutoffLabel = new JLabel("截止频率: 0.30");
        panel.add(createLabeledSlider("截止频率", cutoffSlider, cutoffLabel,
                v -> String.format("截止频率: %.2f", v / 100.0)));
        panel.add(Box.createVerticalStrut(12));

        // 滤波器阶数
        orderSlider.setMajorTickSpacing(2);
        orderSlider.setMinorTickSpacing(1);
        orderSlider.setPaintTicks(true);
        orderSlider.setPaintLabels(true);
        JLabel orderLabel = new JLabel("滤波器阶数: 2");
        panel.add(createLabeledSlider("滤波器阶数", orderSlider, orderLabel,
                v -> "滤波器阶数: " + v));
        panel.add(Box.createVerticalStrut(12));

        // 带宽
        bandwidthSlider.setMajorTickSpacing(10);
        bandwidthSlider.setMinorTickSpacing(5);
        bandwidthSlider.setPaintTicks(true);
        bandwidthSlider.setPaintLabels(true);
        JLabel bwLabel = new JLabel("带宽: 0.20");
        panel.add(createLabeledSlider("带宽", bandwidthSlider, bwLabel,
                v -> String.format("带宽: %.2f", v / 100.0)));
        panel.add(Box.createVerticalStrut(20));

        // 图例
        panel.add(new JSeparator());
        panel.add(Box.createVerticalStrut(10));
        JTextArea legend = new JTextArea("""
                滤波器类型说明：
                • 低通 - 保留低频，平滑图像
                • 高通 - 保留高频，提取边缘
                • 带通 - 保留中间频带""");
        legend.setEditable(false);
        legend.setFont(new Font("SansSerif", Font.PLAIN, 12));
        legend.setBackground(panel.getBackground());
        legend.setMaximumSize(new Dimension(280, 80));
        panel.add(legend);

        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel createLabeledComponent(String labelText, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setMaximumSize(new Dimension(300, 35));
        p.add(new JLabel(labelText + ":"), BorderLayout.WEST);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private JPanel createLabeledSlider(String labelText, JSlider slider,
                                        JLabel valueLabel, SliderLabelUpdater updater) {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setMaximumSize(new Dimension(300, 65));
        p.add(new JLabel(labelText + ":"), BorderLayout.NORTH);
        p.add(slider, BorderLayout.CENTER);
        valueLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        p.add(valueLabel, BorderLayout.SOUTH);
        return p;
    }

    // ============ 事件绑定 ============

    private void bindEvents() {
        filterTypeCombo.addActionListener(e -> {
            updateCurrentParams();
            publishFilterEvent();
        });
        filterModeCombo.addActionListener(e -> {
            updateCurrentParams();
            publishFilterEvent();
        });

        javax.swing.Timer debounceTimer = new javax.swing.Timer(50, e -> {
            updateCurrentParams();
            publishFilterEvent();
        });
        debounceTimer.setRepeats(false);

        javax.swing.event.ChangeListener sliderListener = e -> debounceTimer.restart();
        cutoffSlider.addChangeListener(sliderListener);
        orderSlider.addChangeListener(sliderListener);
        bandwidthSlider.addChangeListener(sliderListener);
    }

    private void updateCurrentParams() {
        currentParams.setFilterType((FilterType) filterTypeCombo.getSelectedItem());
        currentParams.setFilterMode((FilterMode) filterModeCombo.getSelectedItem());
        currentParams.setCutoffFreq(cutoffSlider.getValue() / 100.0);
        currentParams.setOrder(orderSlider.getValue());
        currentParams.setBandwidth(bandwidthSlider.getValue() / 100.0);
    }

    private void publishFilterEvent() {
        updateCurrentParams();
        eventPublisher.publishEvent(new FilterParamChangedEvent(this, currentParams));
    }

    public void notifyFilterChanged() {
        publishFilterEvent();
    }

    // ============ 图像加载/保存 ============

    private void openImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "图像文件 (jpg, png, bmp)", "jpg", "jpeg", "png", "bmp"));
        if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try {
                BufferedImage img = imageIOService.loadImage(file);
                eventPublisher.publishEvent(new ImageLoadedEvent(this, img, file.getAbsolutePath()));
            } catch (Exception ex) {
                setStatus("打开图像失败: " + ex.getMessage());
                JOptionPane.showMessageDialog(frame, "无法打开图像:\n" + ex.getMessage(),
                        "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void saveResult() {
        if (resultPanel == null) return;
        BufferedImage result = resultPanel.getImage();
        if (result == null) {
            JOptionPane.showMessageDialog(frame, "没有可保存的结果图像。",
                    "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "PNG 图像 (*.png)", "png"));
        if (chooser.showSaveDialog(frame) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".png")) {
                file = new File(file.getAbsolutePath() + ".png");
            }
            try {
                imageIOService.saveImage(result, file);
                setStatus("结果已保存到: " + file.getAbsolutePath());
            } catch (Exception ex) {
                setStatus("保存失败: " + ex.getMessage());
                JOptionPane.showMessageDialog(frame, "保存失败:\n" + ex.getMessage(),
                        "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ============ 供监听器调用的显示更新方法 ============

    public void setOriginalImage(BufferedImage img) {
        if (originalPanel != null) {
            SwingUtilities.invokeLater(() -> originalPanel.setImage(img));
        }
    }

    public void setSpectrumImage(BufferedImage img) {
        if (spectrumPanel != null) {
            SwingUtilities.invokeLater(() -> spectrumPanel.setImage(img));
        }
    }

    public void setFilterMaskImage(BufferedImage img) {
        if (maskPanel != null) {
            SwingUtilities.invokeLater(() -> maskPanel.setImage(img));
        }
    }

    public void setResultImage(BufferedImage img) {
        if (resultPanel != null) {
            SwingUtilities.invokeLater(() -> resultPanel.setImage(img));
        }
    }

    public void setStatus(String msg) {
        if (statusLabel != null) {
            SwingUtilities.invokeLater(() -> statusLabel.setText(msg));
        }
    }

    // ============ 数据存取（供监听器使用）============

    public FourierTransformService.ComplexResult getCurrentSpectrum() {
        return currentSpectrum;
    }

    public void setCurrentSpectrum(FourierTransformService.ComplexResult currentSpectrum) {
        this.currentSpectrum = currentSpectrum;
    }

    public double[][] getGrayMatrix() {
        return grayMatrix;
    }

    public void setGrayMatrix(double[][] grayMatrix) {
        this.grayMatrix = grayMatrix;
    }

    @FunctionalInterface
    private interface SliderLabelUpdater {
        String format(int value);
    }
}
