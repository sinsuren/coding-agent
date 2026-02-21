package main

import (
	"agent/agent"
	"fmt"
)

func main() {
	a := agent.NewAgent()
	result := a.RunCommand("echo 'Hello from Go!' && ls -la")

	fmt.Println("=== Test runCommand ===")
	fmt.Println("Stdout:", result.Stdout)
	fmt.Println("Stderr:", result.Stderr)
	if result.Error != nil {
		fmt.Println("Error:", result.Error)
	}
}
