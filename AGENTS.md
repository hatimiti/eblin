# AGENTS.md for Eblin Project

## 基本ルール

- 日本語で回答してください。
- 目的を達成できない場合に、同一の手順を試行するのは3回までとする。その回数を超える場合は下記の選択肢をとること。
  1. さらに同一の手順を試行することで成功する可能性がある判断ができていること。但し、その場合はその理由を示し、承認を得てから進めること。
  2. 別の手段を試行する。
  3. 別の手段が無い場合は失敗した理由と、次に取るべきアクションを示して終了する。

## Project Overview
Eblin is a game project built using the **libGDX** framework, leveraging Kotlin for application logic and LWJGL3 for desktop platform support. The project is structured to separate core logic from platform-specific implementations.

## Project Structure
- core: This is the heart of the project. All main game logic, entity systems, and shared components should reside here.
- lwjgl3: Contains the LWJGL3-specific desktop platform implementation. Only platform-specific code (e.g., window handling, input mapping) should be placed here.
- assets: Contains all game assets (images, sounds, etc.). The build system automatically generates assets.txt based on this folder's contents.
- build: Gradle build output (ignored by version control).

## Tech Stack & Dependencies
- **Language**: Kotlin (Target JVM 21)
- **Framework**: libGDX (v1.14.2)
- **Graphics/Desktop**: LWJGL3 (v3.4.3)
- **UI & Utilities**:
    - gdxControllers (v2.2.4)
    - anim8 (v0.7.0)
    - lml (v1.10.1.12.1)
- **Build Tool**: Gradle (using Kotlin/Groovy DSL)

## Build & Run Commands
You can use the Gradle wrapper for all build operations.
- **Clean and Build**: gradlew clean build or ./gradlew clean build
- **Run Project**: gradlew run or ./gradlew run
- **Build & Run**: gradlew clean build run or ./gradlew clean build run
- **Build LWJGL3 Jar**: ./gradlew lwjgl3:jar (Output in lwjgl3/build/libs)
- **Run LWJGL3**: ./gradlew lwjgl3:run

## Coding Guidelines & Rules
1. **Logic Separation**: Ensure that no game logic is placed in the lwjgl3 module. All shared logic must be in the core module.
2. **Kotlin Style**: Follow standard Kotlin coding conventions. Use proper null safety and idiomatic Kotlin features (e.g., apply, let, 
un).
3. **Asset Management**: When adding new assets, place them in the assets/ folder. The system will automatically update assets.txt during the build process.
4. **Gradle Management**: Use the gradle.properties file to manage versions. Do not hardcode version numbers in build.gradle if they are already defined in properties.
5. **JVM Target**: Always ensure that the Kotlin compilation target is set to JVM 21.

## Known Context
- The project uses a generateAssetList task which is tied to processResources.
- The gdx-liftoff template was used for initial setup.

## File Write
- ファイル修正を行う場合は、最後に正常に書き込みが行えたかのチェックを行い、対象のファイルに修正が反映されていない場合は書き込み処理を実行すること。
- Windows環境でファイルへの書き込みは、下記の path にあるスクリプトを利用可能です。
  - path: docs\ai-docs\scripts\windows\WriteContents.ps1
  - 実行例: `"0行目\n2行目\n3行目" | docs\ai-docs\scripts\windows\WriteContents.ps1 -FilePath core\src\main\kotlin\com\github\hatimiti\game\eblin\EblinMain.kt`

## web_search

- 外部ネットワークから情報を検索する場合、下記に示される許可サイト以外からは取得しないように制限してください。
  - https://libgdx.com/wiki/
  - https://javadoc.io/doc/com.badlogicgames.gdx
  - https://imagemagick.org/

## 画像の生成

- imagemagic が利用できる環境であれば利用しても良い。他に良い代替手段があればそちらを優先しても良い。