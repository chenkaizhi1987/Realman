# Snake Android

一个 Android 手机版贪吃蛇小游戏（Kotlin 版）。

## 已完成

- [x] Git 仓库初始化
- [x] Android 工程最小骨架（`app` 模块）
- [x] 贪吃蛇核心逻辑（移动、吃食物、碰撞判定、计分）
- [x] 方向键控制 + 重新开始

## 目录说明

- `app/src/main/java/com/example/snakeandroid/MainActivity.kt`：主页面与按钮交互
- `app/src/main/java/com/example/snakeandroid/SnakeGameView.kt`：贪吃蛇游戏绘制与循环逻辑
- `app/src/main/res/layout/activity_main.xml`：页面布局

## 运行方式

1. 用 Android Studio 打开当前目录：`d:\20-kaifa\小游戏`
2. 等待 Gradle 同步完成
3. 连接 Android 手机（打开开发者模式和 USB 调试）或启动模拟器
4. 点击 Run 运行应用

## 常用 Git 命令

```bash
git status
git add .
git commit -m "feat: add snake game"
git log --oneline --decorate -n 5
```
