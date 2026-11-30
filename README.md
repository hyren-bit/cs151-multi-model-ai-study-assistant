# CS151 Multi-Model AI Study Assistant

A Java Swing desktop application that sends the same prompt to three locally hosted language models (Llama, Gemma, and Qwen) through Ollama and displays their responses independently.

> **Project note:** This README is written for the team's current project structure on the `dev` branch. Confirm the application's entry point and behavior against the final integrated code before delivery.

## Contents
- [Features](#features)
- [Architecture](#architecture)
- [Prerequisites](#prerequisites)
- [1-clone-the-repository](#1-clone-the-repository)
- [2-install-java-24](#2-install-java-24)
- [3-install-ollama](#3-install-ollama)
- [4-download-the-models](#4-download-the-models)
- [5-open-the-project-and-resolve-dependencies](#5-open-the-project-and-resolve-dependencies)
- [6-build-the-project](#6-build-the-project)
- [7-run-the-application](#7-run-the-application)
- [8-test-ollama-independently](#8-test-ollama-independently)
- [Troubleshooting](#troubleshooting)
- [Project structure](#project-structure)
- [Dependencies](#dependencies)

## Features
- Submits one prompt to three local LLMs.
- Displays each model's response and state independently.
- Asynchronous request handling intended to keep the Swing UI responsive.
- Reports response timing and request outcomes.
- Uses Strategy and Observer-based MVC design.
- Uses a shared HTTP client for Ollama API communication.
- Runs local models; no cloud AI API key is required.

## Architecture
The project is designed around these responsibilities:

- **Model:** stores response/application state and notifies registered observers.
- **View:** Swing UI; reusable response views display model data.
- **Controller:** handles user actions, updates Model through its mutators, and invokes strategies.
- **Strategy:** `LLMStrategy` and its concrete implementations provide interchangeable model-specific behavior.
- **OllamaClient:** centralizes HTTP communication with Ollama's Chat API.

See the project UML and technical report for the architecture as implemented in the final version.

## Prerequisites
Install the following software:

| Software | Required | Purpose |
|---|---|---|
| Java JDK 24 | Yes | Compile and run the application (the Maven compiler target is Java 24) |
| Git | Yes | Clone and update the repository |
| Ollama | Yes | Run the LLMs locally |
| IntelliJ IDEA | Recommended | Open, build, and run the Java project |
| Apache Maven | Optional if IntelliJ/Maven support is available; recommended for command-line builds | Build and run tests |

You need enough memory and disk space for the selected models. Ollama model sizes and hardware requirements vary; check each model's Ollama library page.

## 1. Clone the repository

Open PowerShell, Windows Terminal, macOS Terminal, or Linux terminal.

```bash
git clone https://github.com/hyren-bit/cs151-multi-model-ai-study-assistant.git
cd cs151-multi-model-ai-study-assistant
git checkout dev
git pull origin dev
```

If you already cloned the repository, navigate to the project directory and update the branch:

```bash
git switch dev
git pull origin dev
```

## 2. Install Java 24

1. Download and install a JDK 24 distribution (not only a JRE). Oracle, Adoptium, and other vendors provide JDK builds.
2. Close and reopen your terminal after installation.
3. Confirm Java is available:

```bash
java -version
javac -version
```

Both commands should report a Java 24 version.

If Java is not recognized, configure your system's `PATH` and (where required) `JAVA_HOME` to point to the JDK installation.

## 3. Install Ollama

1. Download Ollama from **https://ollama.com/download**.
2. Install it for your operating system.
3. Launch Ollama. On Windows and macOS, the desktop application normally starts the local service.
4. Open a terminal and confirm the CLI is available:

```bash
ollama --version
```

The Ollama service normally exposes its local API at:

```
http://localhost:11434
```

If the service is not running, start it in a separate terminal:

```bash
ollama serve
```

Keep the service running while using the application.

## 4. Download the models

The current project strategies are configured to use these model tags. Tags must match the names in the source code:

| Model in application | Ollama model tag |
|---|---|
| Llama | `llama3.2:1b` |
| Gemma | `gemma3:1b` |
| Qwen | `qwen3:1.7b` |

Download them individually:

```bash
ollama pull llama3.2:1b
ollama pull gemma3:1b
ollama pull qwen3:1.7b
```

This may take time depending on your internet connection. Models are stored locally after downloading.

Confirm the downloads:

```bash
ollama list
```

The list should include the three model tags above. If the strategy source uses different tags in the final code, use those exact tags instead.

## 5. Open the project and resolve dependencies

### Option A — IntelliJ IDEA (recommended)

1. Open IntelliJ IDEA.
2. Select **File → Open**.
3. Select the cloned project folder (the folder containing `pom.xml`).
4. If prompted, choose to open/import the project as a Maven project.
5. Allow IntelliJ to load Maven and download dependencies.
6. Confirm that the project SDK is set to JDK 24:
   - **File → Project Structure → Project**
   - Set **Project SDK** to JDK 24.
   - Set **Language level** to the appropriate level for Java 24.
7. In the Maven tool window, click **Reload All Maven Projects** if dependencies have not loaded.

Do not manually download Gson or JUnit JAR files. Maven manages the dependencies declared in `pom.xml`.

### Option B — Command line

Install Apache Maven if it is not already available. Confirm installation:

```bash
mvn -version
```

The output should show Maven and a Java 24 runtime.

From the repository root (the directory containing `pom.xml`), Maven resolves project dependencies automatically.

## 6. Build the project

From the project root, run:

```bash
mvn clean compile
```

To run the unit tests:

```bash
mvn test
```

To package the project:

```bash
mvn package
```

If tests are not yet fully integrated or require an external Ollama service, check the team's finalized test setup and test instructions. Do not treat a skipped test run as a passing test run.

## 7. Run the application

### Run using IntelliJ IDEA

1. Locate `src/Shared/Driver.java`.
2. Confirm that it contains a valid Java entry point:

```java
public static void main(String[] args)
```

3. If the current source still declares `public void main(String[] args)`, it is **not** a standard Java application entry point. The team must correct it to `public static void main(String[] args)` before launching.
4. In IntelliJ, open `Driver.java`.
5. Run the `main()` method using the green run icon, or create a run configuration:
   - Main class: `Shared.Driver`
   - Module/classpath: the project module
   - JDK: Java 24
6. Confirm Ollama is running and the three model tags are installed before submitting prompts.

### Run from command line

The current Maven configuration does not declare a packaged executable JAR or a dedicated application-launch plugin. Use IntelliJ's run configuration unless the team adds and verifies a command-line launch configuration in the final version.

## 8. Test Ollama independently

Before testing the Java application, verify each model directly. Run the following commands separately; each opens an interactive model session:

```bash
ollama run llama3.2:1b
ollama run gemma3:1b
ollama run qwen3:1.7b
```

Type a test question, then exit each session (the CLI's exit behavior may vary by platform/version). A model that responds in the CLI confirms that it is downloaded and can be invoked locally.

## Troubleshooting

### `java`, `javac`, or `mvn` is not recognized
- Install the JDK or Maven.
- Configure `PATH` (and `JAVA_HOME` if needed).
- Restart the terminal and check the version commands again.

### Ollama is not reachable
- Launch the Ollama desktop application, or start `ollama serve` in a terminal.
- Verify the local service is available at `http://localhost:11434`.
- Check that no firewall or other process is blocking the local port.

### Model not found
- Run `ollama list`.
- Pull the exact tag expected by the code, e.g. `ollama pull gemma3:1b`.
- Check that the model name in the concrete strategy matches the installed tag.

### Maven dependency download or import issue
- Confirm internet access on first Maven import.
- In IntelliJ, reload Maven projects.
- Try `mvn clean compile` from the repository root.
- Check the Maven output for the exact dependency or compilation error.

### Application does not launch
- Confirm `Shared.Driver` has `public static void main(String[] args)`.
- Confirm the project SDK and run configuration use JDK 24.
- Check the run console for errors.

### One model fails but the others respond
- Check Ollama and the exact model tag for the failing strategy.
- Inspect the displayed status and error message.
- This behavior should be verified as part of the project's independent-execution and exception-handling demo.

## Project structure

The source folders are organized by package. The team should keep this section synchronized with the final repository tree.

```text
.
├── pom.xml
├── src/
│   ├── Client/       # Ollama HTTP client
│   ├── Controller/   # Application controller
│   ├── Model/        # State and observer contracts
│   ├── Shared/      # Application entry point
│   ├── Strategy/    # LLM strategy interface and implementations
│   └── View/        # Swing GUI and reusable views
└── test/            # JUnit tests
```

## Dependencies

Dependencies are managed by Maven through `pom.xml`.

| Library/tool | Version (configured in pom.xml) | Purpose |
|---|---|---|
| Gson | 2.13.1 | JSON serialization/parsing for Ollama API messages |
| JUnit Jupiter | 5.12.2 | Unit tests |
| Maven Compiler Plugin | 3.14.1 | Compiles the project using Java release 24 |
| Maven Surefire Plugin | 3.5.3 | Executes JUnit tests |
| Java HttpClient | Built into Java | Sends asynchronous HTTP requests to Ollama |

**No cloud API keys are required** for the local Ollama setup described in this README.

## Credits and resources
- Ollama: https://ollama.com/
- Ollama model library: https://ollama.com/library
- Apache Maven: https://maven.apache.org/
- Gson: https://github.com/google/gson
- JUnit: https://junit.org/

---
`README.md` is maintained by the CS151 project team. Update installation instructions, model tags, screenshots, and launch instructions as the implementation evolves.
