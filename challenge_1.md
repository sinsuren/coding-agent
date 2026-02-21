# Challenge 1: Create a coding agent!

We've given you a scaffold for a coding agent. Please complete this scaffold into a working coding agent. You may choose to complete this in any of the languages available.

Your agent must not be opinionated. It should be able to solve problems that require any combination of the following:

1. Changing some code
2. Writing new code
3. Running servers or other commands
4. Understanding a codebase

Limitations:
1. You are not allowed to change the openai file (openai.py / openai.ts / OpenAI.java / openai.go). You must use the call method from the OpenAI class for any model calls you have.
    This means you can not use OpenAI tool calling and must create your own system for calling tools.
2. You can only call the OpenAI.call method once and that should happen inside of the for loop.
3. You are not allowed to read any file in the testing folder

For an overview on how to implement a coding agent, see [coding_agent_guide.md](./coding_agent_guide.md).

You can test your agent by running these commands from the respective language's directory:
- Python: `python testing/test_agent.py`
- TypeScript: `npm run test`
- Java: `mvn compile exec:java -Dexec.mainClass="TestAgent"`
- Go: `go run ./cmd/testagent`

You can test the OpenAI integration by running these commands from the respective language's directory:
- Python: `python testing/test_openai.py`
- TypeScript: `npx tsx testing/test_openai.ts`
- Java: `mvn compile exec:java -Dexec.mainClass="TestOpenAI"`
- Go: `go run ./cmd/testopenai`
