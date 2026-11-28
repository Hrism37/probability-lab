# 第三方依赖与许可证

Probability Lab 只使用成熟的开源 AndroidX / Kotlin 生态依赖，未引入闭源 SDK。

| 依赖 | 版本 | 许可证 |
| --- | --- | --- |
| Kotlin Standard Library / kotlinx-coroutines | 2.0.21 / 1.9.0 | Apache License 2.0 |
| AndroidX Core KTX | 1.15.0 | Apache License 2.0 |
| AndroidX Lifecycle (runtime-ktx / runtime-compose / viewmodel-compose) | 2.8.7 | Apache License 2.0 |
| AndroidX Activity Compose | 1.9.3 | Apache License 2.0 |
| Jetpack Compose (UI / Foundation / Material 3 / Material Icons) | BOM 2024.10.01 | Apache License 2.0 |
| AndroidX Navigation Compose | 2.8.4 | Apache License 2.0 |
| AndroidX Room (runtime / ktx / compiler) | 2.6.1 | Apache License 2.0 |
| AndroidX DataStore Preferences | 1.1.1 | Apache License 2.0 |
| Gson | 2.11.0 | Apache License 2.0 |
| JUnit 4（仅测试） | 4.13.2 | Eclipse Public License 1.0 |
| AndroidX Test JUnit / Espresso（仅测试） | 1.2.1 / 3.6.1 | Apache License 2.0 |

Android、Jetpack、Kotlin 是各自权利人的商标。本项目与 Google、JetBrains 无关联。

第三方组件的完整许可证文本可通过 Gradle 依赖缓存的 `META-INF` 目录或各项目主页获取。构建时已在 `packaging.resources.excludes` 排除重复的 `META-INF/LICENSE*` 与 `NOTICE*` 文件，这是 Android 打包的常规做法，不影响许可证效力。
