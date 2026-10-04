# AGENTS.md for Eblin Project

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

