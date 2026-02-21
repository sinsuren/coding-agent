package main

import (
	"agent/agent"
	"fmt"
	"os"
)

func main() {
	openai := agent.NewOpenAI()

	messages := []agent.Message{
		{Role: agent.RoleUser, Content: "What is the capital of France?"},
	}

	response, err := openai.Call(messages)
	if err != nil {
		fmt.Fprintf(os.Stderr, "Error: %v\n", err)
		os.Exit(1)
	}

	fmt.Println(response)
}
