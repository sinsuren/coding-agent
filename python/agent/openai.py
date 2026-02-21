import asyncio
from typing import TypedDict, Literal
from openai import OpenAI as OpenAIClient

API_KEY = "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"


class Message(TypedDict):
    role: Literal["user", "assistant", "system"]
    content: str


class OpenAI:
    def __init__(self):
        self.client = OpenAIClient(
            api_key=API_KEY,
            base_url="https://openrouter.ai/api/v1",
        )

    async def call(self, messages: list[Message]) -> str:
        print("Calling OpenAI with messages", messages)
        # Run the synchronous OpenAI call in a thread pool
        response = await asyncio.to_thread(
            self.client.chat.completions.create,
            model="gpt-5",
            messages=[
                {"role": message["role"], "content": message["content"]}
                for message in messages
            ],
        )
        response_content = response.choices[0].message.content or ""
        print("Response content", response_content)
        return response_content

