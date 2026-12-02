# **CS151 Multi-Model AI Study Assistant**

**1.**       **Project Overview**

The Multi-Model AI Study Assistant is a Java Swing application that allows users to submit a question to three local large language models (LLMs) through Ollama: Llama, Gemma, and Qwen. Each model processes the same question asynchronously and displays its response independently.

**2.**       **Key Features**

-        Concurrent requests to three local LLMs\
-        Independent response panels\
-        Asynchronous HTTP communication\
-        Response status and execution time tracking\
-        Failure, timeout, and invalid-response handling\
-        Protection against outdated responses during overlapping requests

**3.**       **System Requirements**

-        Java Development Kit (JDK) 24\
-        Apache Maven\
-        Ollama\
-        IntelliJ IDEA (recommended)

The pom.xml file defines the Java version (JDK 24), source and test directories, required dependencies (Gson and JUnit 5), and Maven Compiler and Surefire plugins. It enables Maven to automatically download dependencies, compile the application, and execute JUnit tests without manually configuring external libraries.

**4.**       **Installation and Setup**

**4.1.**  **Clone the repository**

git clone [https://github.com/hyren-bit/cs151-multi-model-ai-study-assistant.git](https://github.com/hyren-bit/cs151-multi-model-ai-study-assistant.git)

cd cs151-multi-model-ai-study-assistant

**4.2.**  **Install Ollama**

Download and install Ollama from [https://ollama.com/download](https://ollama.com/download).

**4.3.**  **Download the required models**

ollama pull llama3.2:1b\
ollama pull gemma3:1b\
ollama pull qwen3:1.7b

**4.4.**  **Start Ollama**

Ensure that Ollama is running before launching the application. If the server is not already running, execute:

ollama serve

The application communicates with the local Ollama server through:

[http://localhost:11434/api/chat](http://localhost:11434/api/chat)

**5.**         **Compiling the Application**

Compilation instruction using IntelliJ IDEA UI in case that command for Maven does not work with reader computer.

1. Open the project in IntelliJ IDEA.
2. Navigate to File → Project Structure → Project.
3. Set the Project SDK to JDK 24.
4. Navigate to View → Tool Windows → Maven.
5. Click Reload All Maven Projects to download the required dependencies.
6. Expand the project in the Maven tool window.
7. Expand Lifecycle.
8. Double-click compile.
9. Verify that the build finishes with BUILD SUCCESS.

Alternatively, select Build → Build Project from the IntelliJ IDEA menu.

**6.**         **Running the Application**

After complete compiling project, in IntelliJ:

1. Ensure that the Ollama server is running.
2. Open src/Shared/Driver.java.
3. Run the main() method.
4. Enter a question in the input field and click Ask Models.

Each model's response and status will be displayed independently.

**7.**         **Running JUnit Tests**

**7.1. JUnit 5 Setup**

The project uses JUnit 5 (version 5.12.2). The JUnit dependency and Maven Surefire Plugin are already configured in pom.xml. All required dependencies are automatically downloaded when the Maven project is reloaded. No manual JUnit installation is required.

**7.2. Run all tests**

1. Navigate to View → Tool Windows → Maven.
2. Expand the project and its Lifecycle section.
3. Double-click test.
4. Review the test results in the Run tool window.

**7.3. Run an individual test class**

1. Open the desired test class in the test/ directory.
2. Click the green Run icon next to the class declaration.
3. Select Run.
4. Review the test results.

The Strategy Layer tests use mock operations and a local fake HTTP server to simulate successful responses, HTTP failures, timeouts, invalid responses, and strategy substitution. Thus, a running Ollama instance is not required for these automated Strategy tests.

The View tests require a graphical desktop environment because they instantiate Java Swing components.

 
