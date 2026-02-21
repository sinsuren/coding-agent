package agent

import (
	"bytes"
	"os/exec"
)

type CommandResult struct {
	Stdout string
	Stderr string
	Error  error
}

type Agent struct {
	openai   *OpenAI
	maxTurns int
}

func NewAgent() *Agent {
	return NewAgentWithMaxTurns(50)
}

func NewAgentWithMaxTurns(maxTurns int) *Agent {
	return &Agent{
		openai:   NewOpenAI(),
		maxTurns: maxTurns,
	}
}

// Hint: Allow the model to use RunCommand method as a tool
func (a *Agent) RunCommand(command string) CommandResult {
	cmd := exec.Command("sh", "-c", command)
	var stdout, stderr bytes.Buffer
	cmd.Stdout = &stdout
	cmd.Stderr = &stderr

	err := cmd.Run()

	return CommandResult{
		Stdout: stdout.String(),
		Stderr: stderr.String(),
		Error:  err,
	}
}

func (a *Agent) Run(targetDir string, prompt string) error {
	// Challenge 1: Single Run
	for i := 0; i < a.maxTurns; i++ {
		continue
	}
	return nil
}

func (a *Agent) RunTopN(targetDir string, prompt string, n int) (string, error) {
	// Challenge 2: Top of N
	return "", nil
}
