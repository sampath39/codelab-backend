package com.testmoz.backend.services;

import com.testmoz.backend.models.TestCase;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class CodeExecutionService {

    public boolean runTestCase(String code, String language, TestCase testCase) {
        String output = execute(code, language, testCase.getInputData()).getOutput();
        
        if (output != null) {
            return output.trim().equals(testCase.getExpectedOutput().trim());
        }
        return false;
    }

    public com.testmoz.backend.dto.RunResponse execute(String code, String language, String input) {
        Path tempDir = null;
        try {
            tempDir = Files.createTempDirectory("code_exec_");
            ProcessBuilder pb = new ProcessBuilder();
            pb.directory(tempDir.toFile());

            switch (language.toLowerCase()) {
                case "python":
                    Path pyFile = tempDir.resolve("script.py");
                    Files.writeString(pyFile, code);
                    pb.command("python", "script.py");
                    break;
                case "javascript":
                    Path jsFile = tempDir.resolve("script.js");
                    Files.writeString(jsFile, code);
                    pb.command("node", "script.js");
                    break;
                case "java":
                    Path javaFile = tempDir.resolve("Main.java");
                    Files.writeString(javaFile, code);
                    pb.command("java", "Main.java");
                    break;
                case "cpp":
                    Path cppFile = tempDir.resolve("main.cpp");
                    Files.writeString(cppFile, code);
                    // Compile first
                    Process compileCpp = new ProcessBuilder("g++", "main.cpp", "-o", "main.exe")
                            .directory(tempDir.toFile())
                            .start();
                    if (compileCpp.waitFor(5, TimeUnit.SECONDS) && compileCpp.exitValue() == 0) {
                        pb.command("./main.exe");
                    } else {
                        return new com.testmoz.backend.dto.RunResponse("", "Compilation Error (C++)");
                    }
                    break;
                case "c":
                    Path cFile = tempDir.resolve("main.c");
                    Files.writeString(cFile, code);
                    Process compileC = new ProcessBuilder("gcc", "main.c", "-o", "main.exe")
                            .directory(tempDir.toFile())
                            .start();
                    if (compileC.waitFor(5, TimeUnit.SECONDS) && compileC.exitValue() == 0) {
                        pb.command("./main.exe");
                    } else {
                        return new com.testmoz.backend.dto.RunResponse("", "Compilation Error (C)");
                    }
                    break;
                case "typescript":
                    Path tsFile = tempDir.resolve("script.ts");
                    Files.writeString(tsFile, code);
                    pb.command("ts-node", "script.ts");
                    break;
                case "go":
                    Path goFile = tempDir.resolve("main.go");
                    Files.writeString(goFile, code);
                    pb.command("go", "run", "main.go");
                    break;
                case "html":
                    return new com.testmoz.backend.dto.RunResponse(code, null); // Just return the code for HTML
                default:
                    return new com.testmoz.backend.dto.RunResponse("", "Language not supported: " + language);
            }

            Process process = pb.start();

            if (input != null && !input.isEmpty()) {
                try (OutputStream os = process.getOutputStream();
                     BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os))) {
                    writer.write(input);
                    writer.newLine();
                }
            } else {
                process.getOutputStream().close();
            }

            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }

            StringBuilder error = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    error.append(line).append("\n");
                }
            }

            boolean finished = process.waitFor(10, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                return new com.testmoz.backend.dto.RunResponse("", "Execution timed out (10s limit)");
            }

            return new com.testmoz.backend.dto.RunResponse(output.toString(), error.length() > 0 ? error.toString() : null);

        } catch (Exception e) {
            return new com.testmoz.backend.dto.RunResponse("", "Server Error: " + e.getMessage());
        } finally {
            if (tempDir != null) {
                try {
                    Files.walk(tempDir)
                            .sorted(java.util.Comparator.reverseOrder())
                            .map(Path::toFile)
                            .forEach(File::delete);
                } catch (IOException ignored) {}
            }
        }
    }
}
