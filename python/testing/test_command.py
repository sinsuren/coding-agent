import asyncio
import sys
from pathlib import Path

# Add parent directory to path to import agent
sys.path.insert(0, str(Path(__file__).parent.parent))
from agent.agent import Agent

async def main():
    agent = Agent()
    result = await agent.run_command("echo 'Hello from Python!' && ls -la")

    print("=== Test runCommand ===")
    print("Stdout:", result["stdout"])
    print("Stderr:", result["stderr"])
    print("Error:", result["error"])

if __name__ == "__main__":
    asyncio.run(main())
