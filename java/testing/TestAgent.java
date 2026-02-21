import agent.Agent;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;

public class TestAgent {
    public static void main(String[] args) {
        try {
            testAgent();
        } catch (Exception error) {
            System.err.println("Fatal error: " + error.getMessage());
            error.printStackTrace();
            System.exit(1);
        }
    }

    private static void testAgent() throws Exception {
        // Get the testing directory (parent of this file's directory)
        Path testingDir = Paths.get(System.getProperty("user.dir"), "testing");
        Path sampleDir = testingDir.resolve("sample");
        Path samplePromptPath = sampleDir.resolve("sample.md");

        if (!Files.exists(samplePromptPath)) {
            System.err.println("Error: testing/sample/sample.md not found");
            System.exit(1);
        }

        // Create runs directory if it doesn't exist
        Path runsDir = testingDir.resolve("runs");
        if (!Files.exists(runsDir)) {
            Files.createDirectories(runsDir);
        }

        // Find the next run attempt number
        int attemptNum = 1;
        while (Files.exists(runsDir.resolve("run_attempt_" + attemptNum))) {
            attemptNum++;
        }

        // Create the run directory
        Path targetDir = runsDir.resolve("run_attempt_" + attemptNum);
        Files.createDirectories(targetDir);

        // Copy sample.md to task.md in the run directory
        Path taskFile = targetDir.resolve("task.md");
        Files.copy(samplePromptPath, taskFile);

        // Simple prompt that references task.md
        String prompt = "Implement the functionality as instructed in task.md";

        System.out.println("=== Starting Agent Test ===");
        System.out.println("Attempt: " + attemptNum);
        System.out.println("Target Directory: " + targetDir);
        System.out.println("\nPrompt: " + prompt);
        System.out.println("\n" + "=".repeat(50) + "\n");

        // Create and run the agent
        Agent agent = new Agent();

        try {
            agent.run(targetDir.toString(), prompt);
            System.out.println("\n" + "=".repeat(50));
            System.out.println("=== Agent Finished ===");
            System.out.println("=".repeat(50));

            // Run the test solution
            Path testSolutionPath = sampleDir.resolve("test_solution.ts");
            if (Files.exists(testSolutionPath)) {
                System.out.println("\n" + "=".repeat(50));
                System.out.println("=== Running Tests ===");
                System.out.println("=".repeat(50) + "\n");

                try {
                    ProcessBuilder processBuilder = new ProcessBuilder(
                        "npx", "tsx", testSolutionPath.toString(), targetDir.toString()
                    );
                    processBuilder.directory(new File(System.getProperty("user.dir")));
                    processBuilder.inheritIO();

                    Process process = processBuilder.start();
                    int exitCode = process.waitFor();

                    if (exitCode == 0) {
                        System.out.println("\n" + "=".repeat(50));
                        System.out.println("✅ Tests passed!");
                        System.out.println("=".repeat(50));
                    } else {
                        System.out.println("\n" + "=".repeat(50));
                        System.out.println("❌ Tests failed!");
                        System.out.println("=".repeat(50));
                        System.exit(1);
                    }
                } catch (Exception error) {
                    System.out.println("\n" + "=".repeat(50));
                    System.out.println("❌ Tests failed!");
                    System.out.println("=".repeat(50));
                    System.exit(1);
                }
            } else {
                System.out.println("\nNote: No test_solution.ts found, skipping validation");
            }
        } catch (Exception error) {
            System.err.println("Agent error: " + error.getMessage());
            error.printStackTrace();
            System.exit(1);
        }
    }
}

