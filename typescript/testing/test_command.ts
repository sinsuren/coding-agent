import { Agent } from "../agent/agent";

const agent = new Agent();
const result = await agent.run_command("echo 'Hello from TypeScript!' && ls -la");

console.log("=== Test runCommand ===");
console.log("Stdout:", result.stdout);
console.log("Stderr:", result.stderr);
console.log("Error:", result.error);
