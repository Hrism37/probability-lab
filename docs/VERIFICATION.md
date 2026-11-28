# 构建与验证记录（1.0.0）

本文件记录本次交付实际执行过的验证，便于复现。

## 环境

| 项目 | 值 |
| --- | --- |
| 系统 | Ubuntu 24.04 (proot, aarch64) |
| JDK | OpenJDK 17.0.21 |
| Gradle | 8.11.1 |
| Android SDK | platform 35, build-tools 35.0.0 |
| AAPT2 | 通过 qemu-x86_64-static 包装运行 x86_64 版 aapt2 |

## 命令与结果

```bash
./gradlew :app:testDebugUnitTest
# BUILD SUCCESSFUL — 11 个测试类、58 个测试、0 失败

./gradlew :app:assembleDebug
# BUILD SUCCESSFUL — app-debug.apk

./gradlew :app:assembleRelease
# BUILD SUCCESSFUL — app-release.apk（默认关闭 R8；-PminifyRelease=true 可开启）
```

## APK 检查

- 包名 `com.probabilitylab.app`，versionName `1.0.0`，minSdk 26，targetSdk 35。
- launchable activity：`com.probabilitylab.app.MainActivity`。
- 权限：没有 `android.permission.INTERNET`；仅包含 AndroidX 合并的
  `com.probabilitylab.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`。
- `apksigner verify --print-certs` 通过，签名证书 SHA-256：
  `52fa50d1b9aed33dbc40f8be2dfb64f6ee64d4bc85a3a9c42c55b7f5a4d04f81`。
- SHA-256 文件摘要：

```text
cd237b756c2d10ce1d1477b40481bae56a18e49a9c3a767ef0938cb5e56f93d6  app-release.apk (7.1 MB)
a605b1b76047aadb227c3dd399fc790a0d5753e8ad686624a439800eb7789543  app-debug.apk (11 MB)
```

## 未执行项

- 当前构建环境没有 adb，未做真机安装/UI 自动化测试；布局自适应逻辑由纯函数单元测试
  （`core/WindowInfoTest.kt`）覆盖，界面已在手机/平板窗口尺寸分支下编译通过。
- 截图占位见 `docs/screenshots/README.md`。
