# Focus Flow - 专注番茄钟 + 白噪音播放器

## 项目概述

Focus Flow 是一个结合了番茄工作法和白噪音播放的专注应用，帮助用户提高工作效率和专注力。

## 核心功能

### 1. 番茄钟倒计时
- ✅ 自定义倒计时View（圆形进度条显示）
- ✅ 三种模式：专注时间（25分钟）、短休息（5分钟）、长休息（15分钟）
- ✅ 开始、暂停、重置功能
- ✅ 实时时间更新显示

### 2. 白噪音播放
- ✅ 支持四种白噪音类型：雨声、林涛、海浪、篝火
- ✅ 音量可调节（0-100%）
- ✅ 后台播放支持
- ✅ 与倒计时同步控制

### 3. 后台服务保活
- ✅ Foreground Service 实现
- ✅ 系统通知栏显示倒计时
- ✅ 服务保活机制（START_STICKY）
- ✅ 支持应用切换到后台继续运行

## 技术实现

### 自定义View
- **CountdownView**: 圆形倒计时显示，包含进度条和时间文本

### Service
- **FocusService**: 
  - 处理倒计时逻辑
  - 管理MediaPlayer播放白噪音
  - 前台服务保活
  - 通知栏更新

### 架构
- MVVM模式（使用ViewModel和LiveData）
- 协程处理异步任务
- Service绑定机制

## 文件结构

```
app/src/main/
├── java/com/fenghaohao/a202305100107/mytest/
│   ├── FocusFlowApplication.kt          # 应用入口
│   ├── MainActivity.kt                   # 主界面
│   ├── service/
│   │   └── FocusService.kt              # 后台服务
│   └── ui/view/
│       └── CountdownView.kt             # 自定义倒计时View
├── res/
│   ├── layout/
│   │   └── activity_main.xml           # 主界面布局
│   ├── values/
│   │   ├── strings.xml                 # 字符串资源
│   │   └── colors.xml                  # 颜色资源
│   └── raw/
│       └── README.md                   # 音频文件说明
└── AndroidManifest.xml                  # 应用配置
```

## 使用说明

### 1. 添加白噪音音频文件

在 `app/src/main/res/raw/` 文件夹中添加以下音频文件：
- `rain.mp3` - 雨声
- `forest.mp3` - 林涛
- `ocean.mp3` - 海浪
- `fire.mp3` - 篝火

**注意**：如果没有这些文件，白噪音功能将无法正常工作。

### 2. 运行应用

1. 选择专注模式（专注/短休息/长休息）
2. 点击"开始"按钮启动倒计时
3. 可选择白噪音类型并调节音量
4. 应用切换到后台仍可继续运行

### 3. 权限说明

应用需要以下权限：
- `FOREGROUND_SERVICE` - 前台服务权限
- `WAKE_LOCK` - 保持屏幕唤醒
- `POST_NOTIFICATIONS` - 显示通知（Android 13+）

## 技术要点

1. **Service保活**：使用START_STICKY确保服务被系统杀死后自动重启
2. **MediaPlayer**：循环播放白噪音，支持音量调节
3. **自定义View**：Canvas绘制圆形进度条和文本
4. **前台服务**：确保应用在后台也能正常运行
5. **协程**：使用Kotlin协程处理倒计时逻辑

## 待优化功能

- [ ] 添加统计功能（完成次数、专注时长）
- [ ] 添加自定义时间设置
- [ ] 添加更多白噪音类型
- [ ] 添加专注完成提醒音效
- [ ] 添加数据持久化（SharedPreferences/数据库）

## 注意事项

1. 首次运行需要在Android 13+设备上授予通知权限
2. 白噪音音频文件需要用户自行添加
3. 建议使用循环播放的音频文件以确保无缝衔接
4. 应用需要保持前台服务运行，会显示在通知栏

## 开发环境

- Android Studio
- Kotlin
- minSdk: 26
- targetSdk: 33
- compileSdk: 33






