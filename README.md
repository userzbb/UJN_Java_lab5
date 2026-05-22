# 图像频域滤波可视化系统

基于 Spring Boot + Java Swing 的图像频域滤波桌面应用，结合通信工程中傅里叶变换与频域分析理论，实现图像在频率域的可视化处理。

## 功能

- **图像加载**：通过 GUI 文件选择器打开本地图片（JPG/PNG/BMP）
- **FFT 变换**：二维快速傅里叶变换，对数幅度谱可视化
- **频域滤波**：支持低通/高通/带通 × 理想/高斯/巴特沃斯，共 9 种组合
- **实时预览**：拖动滑块实时更新滤波器蒙版和滤波结果
- **结果保存**：将处理后的图像导出为 PNG

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.9+

### 编译运行

```bash
# 编译
./mvnw clean compile

# 运行
./mvnw spring-boot:run

# 测试
./mvnw test
```

### 使用说明

1. 启动后弹出 GUI 窗口
2. 点击 **文件 → 打开图片** 选择本地图片
3. 左侧四个面板分别显示：原始图像、幅度谱、滤波器蒙版、滤波结果
4. 右侧控制面板切换滤波类型和参数，结果实时更新
5. 点击 **文件 → 保存结果** 导出处理后的图像

## 项目结构

```
src/main/java/com/zzb/image/
├── ImageApplication.java          # Spring Boot 入口
├── model/                          # 数据模型
│   ├── FilterType.java            #   低通/高通/带通
│   ├── FilterMode.java            #   理想/高斯/巴特沃斯
│   └── FilterParams.java          #   滤波参数
├── event/                          # 自定义事件
│   ├── ImageLoadedEvent.java      #   图像加载完成
│   └── FilterParamChangedEvent.java # 滤波参数变更
├── service/                        # 业务逻辑（@Service）
│   ├── ImageIOService.java        #   图像读写、频谱可视化
│   ├── FourierTransformService.java # FFT/IFFT 运算
│   └── FrequencyFilterService.java  # 滤波器生成与施加
├── listener/                       # 事件监听
│   ├── ImageLoadedListener.java   #   ApplicationListener 接口
│   └── FilterParamListener.java   #   @EventListener 注解
├── gui/                            # Swing 界面
│   ├── ImageFilterApp.java        #   主窗口
│   └── ImagePanel.java            #   图像显示面板
└── runner/                         # 启动器
    └── AppRunner.java             #   CommandLineRunner
```

## 技术栈

| 技术 | 说明 |
|------|------|
| Spring Boot 4.0.6 | IoC 容器、事件机制 |
| JTransforms 3.1 | 二维 FFT 计算 |
| Java Swing | GUI 界面 |
| Maven | 构建管理 |

## 滤波器类型

| 类型 | 效果 | 通信类比 |
|------|------|----------|
| 低通 | 保留低频，平滑图像 | 去噪 |
| 高通 | 保留高频，提取边缘 | 边沿检测 |
| 带通 | 保留中间频带 | 带通滤波 |

## 文档

详细设计文档见 [docs/开发文档.md](docs/开发文档.md)
# UJN_Java_lab5
