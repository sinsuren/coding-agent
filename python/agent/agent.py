from .openai import OpenAI
import subprocess
from typing import Dict, Any, Optional

class Agent:
    def __init__(self, max_turns: int = 50):
        self.openai = OpenAI()
        self.max_turns = max_turns

    # Hint: Allow the model to use run_command method as a tool
    async def run_command(
        self, command: str
    ) -> Dict[str, Any]:
        try:
            result = subprocess.run(
                command,
                shell=True,
                capture_output=True,
                text=True,
                timeout=300,  # 5 minute timeout
            )
            return {
                "stdout": result.stdout,
                "stderr": result.stderr,
                "error": None,
            }
        except subprocess.TimeoutExpired as e:
            return {
                "stdout": "",
                "stderr": "",
                "error": e,
            }
        except Exception as e:
            return {
                "stdout": "",
                "stderr": "",
                "error": e,
            }

    async def run(self, target_dir: str, prompt: str) -> None:
        # Challenge 1: Single Run
        for i in range(self.max_turns):
            continue

    async def runTopN(
        self, target_dir: str, prompt: str, n: int
    ) -> Dict[str, str]:
        raise NotImplementedError("Not implemented")
        # Challenge 2: Top of N