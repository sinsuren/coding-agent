package agent

import (
	"bytes"
	"encoding/json"
	"fmt"
	"io"
	"net/http"
)

const (
	apiKey  = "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"
	baseURL = "https://openrouter.ai/api/v1/chat/completions"
)

type Role string

const (
	RoleUser      Role = "user"
	RoleAssistant Role = "assistant"
	RoleSystem    Role = "system"
)

func (r Role) IsValid() bool {
	switch r {
	case RoleUser, RoleAssistant, RoleSystem:
		return true
	}
	return false
}

type Message struct {
	Role    Role   `json:"role"`
	Content string `json:"content"`
}

type OpenAI struct {
	client *http.Client
}

func NewOpenAI() *OpenAI {
	return &OpenAI{
		client: &http.Client{},
	}
}

type chatRequest struct {
	Model    string        `json:"model"`
	Messages []chatMessage `json:"messages"`
}

type chatMessage struct {
	Role    string `json:"role"`
	Content string `json:"content"`
}

type chatResponse struct {
	Choices []choice `json:"choices"`
}

type choice struct {
	Message messageContent `json:"message"`
}

type messageContent struct {
	Content string `json:"content"`
}

func (o *OpenAI) Call(messages []Message) (string, error) {
	fmt.Println("Calling OpenAI with messages", messages)

	chatMessages := make([]chatMessage, len(messages))
	for i, m := range messages {
		if !m.Role.IsValid() {
			return "", fmt.Errorf("invalid role: %s (must be user, assistant, or system)", m.Role)
		}
		chatMessages[i] = chatMessage{
			Role:    string(m.Role),
			Content: m.Content,
		}
	}

	reqBody := chatRequest{
		Model:    "gpt-5",
		Messages: chatMessages,
	}

	jsonBody, err := json.Marshal(reqBody)
	if err != nil {
		return "", fmt.Errorf("failed to marshal request: %w", err)
	}

	req, err := http.NewRequest("POST", baseURL, bytes.NewBuffer(jsonBody))
	if err != nil {
		return "", fmt.Errorf("failed to create request: %w", err)
	}

	req.Header.Set("Authorization", "Bearer "+apiKey)
	req.Header.Set("Content-Type", "application/json")

	resp, err := o.client.Do(req)
	if err != nil {
		return "", fmt.Errorf("failed to make request: %w", err)
	}
	defer resp.Body.Close()

	if resp.StatusCode != http.StatusOK {
		body, _ := io.ReadAll(resp.Body)
		return "", fmt.Errorf("unexpected status code %d: %s", resp.StatusCode, string(body))
	}

	body, err := io.ReadAll(resp.Body)
	if err != nil {
		return "", fmt.Errorf("failed to read response: %w", err)
	}

	var chatResp chatResponse
	if err := json.Unmarshal(body, &chatResp); err != nil {
		return "", fmt.Errorf("failed to unmarshal response: %w", err)
	}

	if len(chatResp.Choices) == 0 {
		return "", fmt.Errorf("no choices in response")
	}

	responseContent := chatResp.Choices[0].Message.Content
	fmt.Println("Response content", responseContent)
	return responseContent, nil
}
