import { OpenAI as OpenAIClient } from "openai";

const API_KEY =
  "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";

export type Message = {
  role: "user" | "assistant" | "system";
  content: string;
};

export class OpenAI {
  private readonly client: OpenAIClient;

  constructor() {
    this.client = new OpenAIClient({
      apiKey: API_KEY,
      baseURL: "https://openrouter.ai/api/v1",
    });
  }

  async call(messages: Message[]): Promise<string> {
    console.log("Callng OpenAI with messages", messages);
    const response = await this.client.chat.completions.create({
      model: "gpt-5",
      messages: messages.map((message) => ({
        role: message.role,
        content: message.content,
      })),
    });
    const responseContent = response.choices[0].message.content ?? "";
    console.log("Response content", responseContent);
    return responseContent;
  }
}
