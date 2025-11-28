package com.example.javalearn.utils;

///  IO classes (streams, readers, exceptions)
import java.io.*;
/// create files/dirs, write, read
import java.nio.file.Files;
import java.nio.file.Path;

public class CodeRunner {

    /// this method takes code as a string and returns a string containing compilation + execution output
    public static String runJavaCode(String code) {
        StringBuilder output = new StringBuilder(); /// collects text efficiently (better than string concatenation in loop)

        try {
            // Create a temporary directory
            Path tempDir = Files.createTempDirectory("javacode"); /// creates a new directory in the system temp area (store on %temp% on windows)

            // Write user's code to Main.java
            Path javaFile = tempDir.resolve("Main.java"); /// resolve builds a path representing tempDir/Main.java using default charset (platform default)
            Files.writeString(javaFile, code); /// writes the code string to the file Main.java using default charset | this creates the file and overwrites if exists

            // Compile the Java file ProcessBuilder can run command like java or javac
            Process compileProcess = new ProcessBuilder("javac", javaFile.toString()) /// builds a process to execute the javac command with the path to the java file as argument | ProcessBuilder is the recommended way to launch external processes
                    .directory(tempDir.toFile()) /// sets the working directory for the process
                    .redirectErrorStream(true) /// merges the process's STDERR(standard error) into STDOUT(standard output) so you can read both via a single stream
                    .start(); /// starts the process and returns a Process object representing the running process

            output.append("🔹 Compiling...\n"); /// add a message to the output
            output.append(readProcessOutput(compileProcess)); /// call helper methods to read the process stdout (and stderr due to redirect) and appends it. This will include compiler errors/warnings

            int compileResult = compileProcess.waitFor(); /// waitfor() blocks the current thread until the compile process exits, returning the exit code (0 = success conventionally)

            if (compileResult != 0) { /// if javac returned non-zero (compile errors), append message and return all collected output so caller sees compiler messages
                output.append("❌ Compilation failed.\n");
                return output.toString();
            }

            output.append("✅ Compilation successful!\n"); /// if compile Result is equal to 0 it means it is successful

            // Run the compiled class
            /// Runs the java interpreted with Main as the class name (must have public static void main(String[] args) method in the compiled Main.clas)
            Process runProcess = new ProcessBuilder("java", "Main")
                    .directory(tempDir.toFile()) /// working directory set to tempDir so the JVM finds Main.class in the class path (current directory)
                    .redirectErrorStream(true)
                    .start();

            output.append(readProcessOutput(runProcess)); /// reads runtime output and appends it (program printed output)

            runProcess.waitFor(); /// wait for the program to finish executing

        } catch (Exception e) { /// if anything throws (IO, interpreted, or process creation errors), append the execution message
            output.append("⚠️ Error: ").append(e.getMessage());
        }

        return output.toString(); /// return entire log(compilation message, runtime output or error info)
    }

    private static String readProcessOutput(Process process) throws IOException {
        /// Wraps that with BufferedReader for efficient readLine() access.
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader( /// can read text line by line
                /// creates an inputStream() on process.getInputStream() this stream contains the merged stdout+stderr because redirectErrorStream(true) was set.
                new InputStreamReader(process.getInputStream()))) { /// process.getInputStream() returns an InputStream connected to child process stdout
            String line;
            int maxLines = 2000;
            int count = 0;
            while ((line = reader.readLine()) != null && count++ < maxLines) { /// readLine() use to read each line until EOF (readLine() returns null),
                builder.append(line).append("\n"); /// appending line to a StringBuilder
            }
            if(count >= maxLines) builder.append("...output truncated...\n");
        }
        return builder.toString();
    }
}
