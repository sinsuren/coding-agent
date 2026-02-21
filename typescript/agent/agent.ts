import { OpenAI } from "./openai";
import { exec } from "child_process";

export class Agent {
  private readonly openai: OpenAI;

  constructor(private readonly maxTurns: number = 50) {
    this.openai = new OpenAI();
  }

  // Hint: Allow the model to use run_command method as a tool
  async run_command(
    command: string
  ): Promise<{ stdout: string; stderr: string; error: Error | null }> {
    return new Promise((resolve) => {
      exec(command, (error, stdout, stderr) => {
        if (error) {
          resolve({
            stdout: "",
            stderr: stderr || "",
            error: error,
          });
        } else {
          resolve({ stdout, stderr, error: null });
        }
      });
    });
  }

  async run(target_dir: string, prompt: string): Promise<void> {
    // Challenge 1: Single Run
    for (let i = 0; i < this.maxTurns; i++) {
      continue;
    }
  }

  async runTopN(
    target_dir: string,
    prompt: string,
    n: number
  ): Promise<{
    best_target_dir: string;
  }> {
    throw new Error("Not implemented");
    // Challenge 2: Top of N
  }
}
