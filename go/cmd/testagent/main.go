package main

import (
	"agent/agent"
	"fmt"
	"io"
	"os"
	"os/exec"
	"path/filepath"
	"strings"
)

func main() {
	if err := testAgent(); err != nil {
		fmt.Fprintf(os.Stderr, "Fatal error: %v\n", err)
		os.Exit(1)
	}
}

func testAgent() error {
	// Get the testing directory
	cwd, err := os.Getwd()
	if err != nil {
		return fmt.Errorf("failed to get working directory: %w", err)
	}

	testingDir := filepath.Join(cwd, "testing")
	sampleDir := filepath.Join(testingDir, "sample")
	samplePromptPath := filepath.Join(sampleDir, "sample.md")

	if _, err := os.Stat(samplePromptPath); os.IsNotExist(err) {
		return fmt.Errorf("Error: testing/sample/sample.md not found")
	}

	// Create runs directory if it doesn't exist
	runsDir := filepath.Join(testingDir, "runs")
	if err := os.MkdirAll(runsDir, 0755); err != nil {
		return fmt.Errorf("failed to create runs directory: %w", err)
	}

	// Find the next run attempt number
	attemptNum := 1
	for {
		runDir := filepath.Join(runsDir, fmt.Sprintf("run_attempt_%d", attemptNum))
		if _, err := os.Stat(runDir); os.IsNotExist(err) {
			break
		}
		attemptNum++
	}

	// Create the run directory
	targetDir := filepath.Join(runsDir, fmt.Sprintf("run_attempt_%d", attemptNum))
	if err := os.MkdirAll(targetDir, 0755); err != nil {
		return fmt.Errorf("failed to create target directory: %w", err)
	}

	// Copy sample.md to task.md in the run directory
	taskFile := filepath.Join(targetDir, "task.md")
	if err := copyFile(samplePromptPath, taskFile); err != nil {
		return fmt.Errorf("failed to copy sample.md to task.md: %w", err)
	}

	// Simple prompt that references task.md
	prompt := "Implement the functionality as instructed in task.md"

	fmt.Println("=== Starting Agent Test ===")
	fmt.Println("Attempt:", attemptNum)
	fmt.Println("Target Directory:", targetDir)
	fmt.Println("\nPrompt:", prompt)
	fmt.Println("\n" + strings.Repeat("=", 50) + "\n")

	// Create and run the agent
	ag := agent.NewAgent()

	if err := ag.Run(targetDir, prompt); err != nil {
		return fmt.Errorf("Agent error: %w", err)
	}

	fmt.Println("\n" + strings.Repeat("=", 50))
	fmt.Println("=== Agent Finished ===")
	fmt.Println(strings.Repeat("=", 50))

	// Run the test solution
	testSolutionPath := filepath.Join(sampleDir, "test_solution.go")
	if _, err := os.Stat(testSolutionPath); err == nil {
		fmt.Println("\n" + strings.Repeat("=", 50))
		fmt.Println("=== Running Tests ===")
		fmt.Println(strings.Repeat("=", 50) + "\n")

		cmd := exec.Command("go", "run", testSolutionPath, targetDir)
		cmd.Dir = cwd
		cmd.Stdout = os.Stdout
		cmd.Stderr = os.Stderr

		if err := cmd.Run(); err != nil {
			fmt.Println("\n" + strings.Repeat("=", 50))
			fmt.Println("❌ Tests failed!")
			fmt.Println(strings.Repeat("=", 50))
			os.Exit(1)
		}

		fmt.Println("\n" + strings.Repeat("=", 50))
		fmt.Println("✅ Tests passed!")
		fmt.Println(strings.Repeat("=", 50))
	} else {
		fmt.Println("\nNote: No test_solution.go found, skipping validation")
	}

	return nil
}

func copyFile(src, dst string) error {
	sourceFile, err := os.Open(src)
	if err != nil {
		return err
	}
	defer sourceFile.Close()

	destFile, err := os.Create(dst)
	if err != nil {
		return err
	}
	defer destFile.Close()

	_, err = io.Copy(destFile, sourceFile)
	return err
}
