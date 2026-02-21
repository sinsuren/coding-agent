import asyncio
import sys
from pathlib import Path

# Add parent directory to path to import agent
sys.path.insert(0, str(Path(__file__).parent.parent))
from agent.openai import OpenAI

async def main():
    openai = OpenAI()
    
    response = await openai.call([
        {
            "role": "user",
            "content": "What is the capital of France?",
        },
    ])
    
    print(response)

if __name__ == "__main__":
    asyncio.run(main())


