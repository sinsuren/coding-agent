import asyncio
import subprocess
import shutil
from pathlib import Path
import sys

# Add parent directory to path to import agent
sys.path.insert(0, str(Path(__file__).parent.parent))
from agent.agent import Agent

async def test_agent():
    sample_dir = Path(__file__).resolve().parent / "sample"
    sample_prompt_path = sample_dir / "sample.md"

    if not sample_prompt_path.exists():
        print("Error: testing/sample/sample.md not found")
        sys.exit(1)

    # Create runs directory if it doesn't exist
    runs_dir = Path(__file__).resolve().parent / "runs"
    runs_dir.mkdir(exist_ok=True)

    # Find the next run attempt number
    attempt_num = 1
    while (runs_dir / f"run_attempt_{attempt_num}").exists():
        attempt_num += 1

    # Create the run directory
    target_dir = runs_dir / f"run_attempt_{attempt_num}"
    target_dir.mkdir(parents=True, exist_ok=True)

    # Copy sample.md to task.md in the run directory
    task_file = target_dir / "task.md"
    shutil.copy(sample_prompt_path, task_file)

    # Simple prompt that references task.md
    prompt = "Implement the functionality as instructed in task.md"

    print("=== Starting Agent Test ===")
    print("Attempt:", attempt_num)
    print("Target Directory:", target_dir)
    print("\nPrompt:", prompt)
    print("\n" + "=" * 50 + "\n")

    # Create and run the agent
    agent = Agent()

    try:
        await agent.run(str(target_dir), prompt)
        print("\n" + "=" * 50)
        print("=== Agent Finished ===")
        print("=" * 50)
        
        # Run the test solution
        test_solution_path = sample_dir / "test_solution.py"
        if test_solution_path.exists():
            print("\n" + "=" * 50)
            print("=== Running Tests ===")
            print("=" * 50 + "\n")

            try:
                subprocess.run(
                    ["python", str(test_solution_path), str(target_dir)],
                    cwd=Path(__file__).parent.parent,
                    check=True,
                )
                print("\n" + "=" * 50)
                print("✅ Tests passed!")
                print("=" * 50)
            except subprocess.CalledProcessError:
                print("\n" + "=" * 50)
                print("❌ Tests failed!")
                print("=" * 50)
                sys.exit(1)
        else:
            print("\nNote: No test_solution.py found, skipping validation")
    except Exception as error:
        print(f"Agent error: {error}")
        import traceback
        traceback.print_exc()
        sys.exit(1)

if __name__ == "__main__":
    asyncio.run(test_agent())


