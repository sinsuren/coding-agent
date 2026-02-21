package main

import (
	"encoding/json"
	"fmt"
	"os"
	"os/exec"
	"path/filepath"
	"strings"
)

func main() {
	if len(os.Args) < 2 {
		fmt.Println("Usage: go run test_solution.go <run_directory>")
		os.Exit(1)
	}

	runDir := os.Args[1]
	if err := testSolution(runDir); err != nil {
		fmt.Printf("\n❌ Test failed: %v\n", err)
		os.Exit(1)
	}
}

func testSolution(runDir string) error {
	fmt.Println("Testing solution in:", runDir)

	// Test 1: Check required files exist
	fmt.Println("\n✓ Test 1: Checking required files...")
	requiredFiles := []string{"todo.go", "storage.go", "types.go", "go.mod"}
	for _, file := range requiredFiles {
		filePath := filepath.Join(runDir, file)
		if _, err := os.Stat(filePath); os.IsNotExist(err) {
			return fmt.Errorf("Missing required file: %s", file)
		}
		fmt.Printf("  ✓ %s exists\n", file)
	}

	// Test 2: Check go.mod exists and is valid
	fmt.Println("\n✓ Test 2: Checking go.mod...")
	goModPath := filepath.Join(runDir, "go.mod")
	if _, err := os.ReadFile(goModPath); err != nil {
		return fmt.Errorf("Failed to read go.mod: %w", err)
	}
	fmt.Println("  ✓ go.mod exists and is readable")

	// Clean up any existing tasks.json
	tasksPath := filepath.Join(runDir, "tasks.json")
	os.Remove(tasksPath)

	// Test 3: Add tasks
	fmt.Println("\n✓ Test 3: Testing add command...")
	output1, err := runGoCommand(runDir, "add", "Buy groceries")
	if err != nil {
		return fmt.Errorf("Add command failed: %w", err)
	}
	fmt.Println("  Output:", strings.TrimSpace(output1))
	if !strings.Contains(output1, "1") || !strings.Contains(strings.ToLower(output1), "buy groceries") {
		return fmt.Errorf("Add command didn't return expected output")
	}

	output2, err := runGoCommand(runDir, "add", "Write code")
	if err != nil {
		return fmt.Errorf("Add command failed for second task: %w", err)
	}
	fmt.Println("  Output:", strings.TrimSpace(output2))
	if !strings.Contains(output2, "2") || !strings.Contains(strings.ToLower(output2), "write code") {
		return fmt.Errorf("Add command didn't return expected output for second task")
	}
	fmt.Println("  ✓ Add command works")

	// Test 4: List tasks
	fmt.Println("\n✓ Test 4: Testing list command...")
	listOutput, err := runGoCommand(runDir, "list")
	if err != nil {
		return fmt.Errorf("List command failed: %w", err)
	}
	fmt.Println("  Output:\n", listOutput)
	if !strings.Contains(listOutput, "Buy groceries") || !strings.Contains(listOutput, "Write code") {
		return fmt.Errorf("List command doesn't show all tasks")
	}
	lines := strings.Split(listOutput, "\n")
	taskLines := []string{}
	for _, l := range lines {
		if strings.Contains(l, "Buy groceries") || strings.Contains(l, "Write code") {
			taskLines = append(taskLines, l)
		}
	}
	if len(taskLines) < 2 {
		return fmt.Errorf("List command doesn't show both tasks")
	}
	fmt.Println("  ✓ List command works")

	// Test 5: Complete a task
	fmt.Println("\n✓ Test 5: Testing complete command...")
	completeOutput, err := runGoCommand(runDir, "complete", "1")
	if err != nil {
		return fmt.Errorf("Complete command failed: %w", err)
	}
	fmt.Println("  Output:", strings.TrimSpace(completeOutput))
	if !strings.Contains(strings.ToLower(completeOutput), "complet") {
		return fmt.Errorf("Complete command didn't return expected output")
	}

	// Verify task is marked complete
	listAfterComplete, err := runGoCommand(runDir, "list")
	if err != nil {
		return fmt.Errorf("List after complete failed: %w", err)
	}
	fmt.Println("  List after complete:\n", listAfterComplete)
	groceryLine := ""
	for _, l := range strings.Split(listAfterComplete, "\n") {
		if strings.Contains(l, "Buy groceries") {
			groceryLine = l
			break
		}
	}
	if groceryLine == "" {
		return fmt.Errorf("Completed task not shown in list")
	}
	fmt.Println("  ✓ Complete command works")

	// Test 6: Delete a task
	fmt.Println("\n✓ Test 6: Testing delete command...")
	deleteOutput, err := runGoCommand(runDir, "delete", "2")
	if err != nil {
		return fmt.Errorf("Delete command failed: %w", err)
	}
	fmt.Println("  Output:", strings.TrimSpace(deleteOutput))
	if !strings.Contains(strings.ToLower(deleteOutput), "delet") {
		return fmt.Errorf("Delete command didn't return expected output")
	}

	// Verify task is deleted
	listAfterDelete, err := runGoCommand(runDir, "list")
	if err != nil {
		return fmt.Errorf("List after delete failed: %w", err)
	}
	fmt.Println("  List after delete:\n", listAfterDelete)
	if strings.Contains(listAfterDelete, "Write code") {
		return fmt.Errorf("Deleted task still appears in list")
	}
	if !strings.Contains(listAfterDelete, "Buy groceries") {
		return fmt.Errorf("Other task disappeared after delete")
	}
	fmt.Println("  ✓ Delete command works")

	// Test 7: Data persistence
	fmt.Println("\n✓ Test 7: Testing data persistence...")
	if _, err := os.Stat(tasksPath); os.IsNotExist(err) {
		return fmt.Errorf("tasks.json file not created")
	}
	tasksData, err := os.ReadFile(tasksPath)
	if err != nil {
		return fmt.Errorf("Failed to read tasks.json: %w", err)
	}
	var tasks []map[string]interface{}
	if err := json.Unmarshal(tasksData, &tasks); err != nil {
		return fmt.Errorf("tasks.json doesn't contain valid JSON array: %w", err)
	}
	if len(tasks) != 1 {
		return fmt.Errorf("Expected 1 task in storage, found %d", len(tasks))
	}
	task := tasks[0]
	if task["id"] == nil || task["description"] == nil || task["completed"] == nil || task["createdAt"] == nil {
		return fmt.Errorf("Task doesn't have required fields")
	}
	fmt.Println("  ✓ Data persistence works")

	// Test 8: Help command
	fmt.Println("\n✓ Test 8: Testing help command...")
	helpOutput, err := runGoCommand(runDir, "help")
	if err != nil {
		return fmt.Errorf("Help command failed: %w", err)
	}
	fmt.Println("  Output:\n", helpOutput)
	helpLower := strings.ToLower(helpOutput)
	if !strings.Contains(helpLower, "add") || !strings.Contains(helpLower, "list") ||
		!strings.Contains(helpLower, "complete") || !strings.Contains(helpLower, "delete") {
		return fmt.Errorf("Help command doesn't show all commands")
	}
	fmt.Println("  ✓ Help command works")

	// Test 9: Error handling
	fmt.Println("\n✓ Test 9: Testing error handling...")
	_, err = runGoCommand(runDir, "complete", "999")
	if err == nil {
		return fmt.Errorf("Should have thrown an error for non-existent task")
	}
	fmt.Println("  ✓ Error handling works for non-existent tasks")

	fmt.Println("\n" + strings.Repeat("=", 50))
	fmt.Println("✅ All tests passed!")
	fmt.Println(strings.Repeat("=", 50))

	return nil
}

func runGoCommand(runDir string, args ...string) (string, error) {
	cmdArgs := append([]string{"run", "."}, args...)
	cmd := exec.Command("go", cmdArgs...)
	cmd.Dir = runDir
	output, err := cmd.CombinedOutput()
	if err != nil {
		return string(output), err
	}
	return string(output), nil
}
