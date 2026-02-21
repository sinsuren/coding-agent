# Build Coding Agent Interview - Python

A Python implementation of the coding agent interview project.

## Setup

1. Install Python 3.10 or higher
2. Install dependencies:

```bash
pip install -r requirements.txt
```

Or using uv:

```bash
uv pip install -r requirements.txt
```

## Running Tests

Test the OpenAI integration:

```bash
python testing/test_openai.py
```

Test the agent:

```bash
python testing/test_agent.py
```

## Project Structure

- `agent/` - Agent implementation
  - `agent.py` - Main agent class
  - `openai.py` - OpenAI wrapper (do not modify)
- `testing/` - Test files and sample tasks
  - `sample/` - Sample task and test solution
    - `sample.md` - Sample task description
    - `test_solution.py` - Test validator
  - `runs/` - Generated run directories for agent execution
  - `test_agent.py` - Main test runner
  - `test_openai.py` - OpenAI integration test
- `challenge_1.md` - Challenge 1 description
- `challenge_2.md` - Challenge 2 description
- `coding_agent_guide.md` - Guide on how coding agents work

## Notes

- The `openai.py` file should not be modified
- Use the `call()` method from the OpenAI class for all model calls
- The agent scaffold is provided in `agent/agent.py` - implement the `run()` method


