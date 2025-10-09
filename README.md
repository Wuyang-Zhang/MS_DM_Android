## Android Studio project structure

```pgsql
MyApplication/                      ← 项目根目录
│
├─ .idea/                           ← Android Studio 工程配置
├─ gradle/                          ← Gradle Wrapper 脚本目录
│   └─ wrapper/
│       └─ gradle-wrapper.properties  ← Gradle 版本配置
│
├─ app/                             ← 默认的应用模块（Module）
│   ├─ build/                       ← 构建输出目录（自动生成）
│   ├─ libs/                        ← 本地依赖库 (jar/aar)
│   ├─ src/                         ← 源码与资源
│   │   ├─ main/                    ← 主源码目录
│   │   │   ├─ java/                ← Java/Kotlin 源代码
│   │   │   │   └─ com/example/myapplication/
│   │   │   │       └─ MainActivity.java
│   │   │   │
│   │   │   ├─ res/                 ← 应用资源
│   │   │   │   ├─ layout/          ← 界面布局 XML
│   │   │   │   │   └─ activity_main.xml
│   │   │   │   ├─ drawable/        ← 图片/矢量图
│   │   │   │   ├─ mipmap/          ← 应用图标
│   │   │   │   └─ values/          ← 常量资源（strings.xml, colors.xml 等）
│   │   │   │
│   │   │   └─ AndroidManifest.xml  ← 应用清单（权限、组件）
│   │   │
│   │   ├─ test/                    ← 单元测试
│   │   └─ androidTest/             ← 仿真/仪器化测试
│   │
│   └─ build.gradle                 ← app 模块的构建脚本
│
├─ build.gradle                     ← 项目根构建脚本（插件/依赖）
├─ settings.gradle                  ← 项目模块声明
├─ gradle.properties                ← 全局 Gradle 配置
└─ local.properties                 ← 本地 SDK 配置（不会提交到仓库）

```

This is the original MyApplicationCAMERAL2 project. Note that MyApplication is only the first version.

## Getting started

You can download the weights through [Baidu Netdisk](https://pan.baidu.com/s/1aEh54UrGD1nRuzd_T8YRqA) (fpru) and put them in the `app/src/main/assets path`.

## The **core files most frequently modified** in an Android Studio project

### **AndroidManifest.xml**

Location: `app/src/main/AndroidManifest.xml`
 Purpose: The "ID card" of the application, declaring app information, permissions, and the four major components (Activity / Service / BroadcastReceiver / ContentProvider).

### **app/build.gradle**

Location: `app/build.gradle`
 Purpose: Configures the app’s SDK version, dependencies (such as RecyclerView, Glide), plugins, etc.

It controls the **SDK version** and **dependencies**.

### **activity_main.xml**

Location: `app/src/main/res/layout/activity_main.xml`
 Purpose: Defines the layout of the main interface of the application.

It determines **what the interface looks like** (UI layout).

### **MainActivity.java**

Location: `app/src/main/java/com/example/myapplication/MainActivity.java`
 Purpose: The main entry **Activity** of the application, responsible for logic code.

It controls the **UI logic**, such as updating text after a button click.

## Shortcuts

In **Android Studio**, “uncomment an entire block” uses the **same toggle shortcut for comment/uncomment**:

- **Windows / Linux**
  - Line comment: `Ctrl` + `/`  (select multiple lines to uncomment in batch)
  - Block comment: `Ctrl` + `Shift` + `/`  (press the same shortcut again to uncomment)

## Run in Android Studio

### Real device connection

Refer to [here](https://onfix.cn/course/3838?bid=1&mid=28279)（taking Xiaomi 14 as an example）to find t***he Developer Mode*** on the phone.

Turn on the developer mode on your phone,

- enable **USB debugging (wired debugging)**, and make sure to turn on the ***USB installation*** option;
- choose **Wireless debugging**, and use Android Studio’s *Pair using QR code* or *Pair using pairing code*.

Android Studio：

![image-20250928220100633](image/README/image-20250928220100633.png)

Already connected!

### Problems encountered during running and their solutions

The following problems may occur during operation. Here are the specific problems and solutions:

```bash
Could not install Gradle distribution from 'https://services.gradle.org/distributions/gradle-8.0-bin.zip'.
The cached zip file C:\Users\ZHIQIN ZHANG\.gradle\wrapper\dists\gradle-8.0-bin\ca5e32bp14vu59qr306oxotwh\gradle-8.0-bin.zip may be corrupted.
```

This indicates that the local cache of the **Gradle 8.0** installation package is corrupted or the download was interrupted. Clear the corrupted cache and re-download：

1. **Close Android Studio**.
2. Open **PowerShell** in the project root directory and stop the daemon first:

   ```powershell
   .\gradlew --stop
   ```
3. Delete the corrupted cache and download lock:

   ```powershell
   rd "$env:USERPROFILE\.gradle\wrapper\dists\gradle-8.0-bin" -Recurse -Force
   rd "$env:USERPROFILE\.gradle\wrapper\dl-locks" -Recurse -Force 2>$null
   ```
4. Reopen ***Android Studio*** and click **Sync Project with Gradle Files** to let it re-download.

After reopening, this logo appears;

![image-20250928222018500](image/README/image-20250928222018500.png)

If this doesn't work, just [***download***](https://services.gradle.org/distributions/gradle-8.0-bin.zip) and put it in “*C:\Users\ZHIQIN ZHANG\.gradle\wrapper\dists\gradle-8.0-bin\ca5e32bp14vu59qr306oxotwh\gradle-8.0-bin.zip*” .

Then click **Sync Project with Gradle Files** to start automatic downloading and configuration；

![image-20250928225314586](image/README/image-20250928225314586.png)

```
09/29 00:23:12: Launching 'app' on Device.
```

 **Android Studio is compiling and packaging the application into an APK, then pushing it to the phone/emulator to launch.** If no error appears afterward, it means the application has started normally.

```bash
 Launching 'app' on Xiaomi 23127PN0CC.
Installation did not succeed.
The application could not be installed: INSTALL_FAILED_USER_RESTRICTED

List of apks:
[0] 'G:\MyApplication\app\build\intermediates\apk\debug\app-debug.apk'
Installation via USB is disabled.
Retry
Failed to launch an application on all devices
```

If you encounter the above issue, try turning on the "***USB installation***" option in the ***developer options*** and opening the ***USB installation manager*** to view the applications installed via USB.

```
: Launching 'app' on Xiaomi 23127PN0CC.
Install successfully finished in 10 s 165 ms.
$ adb shell am start -n "com.example.myapplication/com.example.myapplication.MainActivity" -a android.intent.action.MAIN -c android.intent.category.LAUNCHER --splashscreen-show-icon
Open logcat panel for Xiaomi 23127PN0CC (ad569107)
Connected to process 16613 on device 'xiaomi-23127pn0cc-ad569107'.
```

finish!

If you encounter this problem： `Caused by: org.gradle.api.internal.plugins.PluginApplicationException: Failed to apply plugin 'com.android.internal.application'`., please refer [here](https://blog.csdn.net/weixin_43789311/article/details/112902471) ；

If you encounter this problem： `Intel HAXM is required to run this AVD. HAXM is not installed.  Install Intel HAXM for better emulation performance`.Not yet resolved.

HAXM 是 Android 模拟器的硬件加速工具
