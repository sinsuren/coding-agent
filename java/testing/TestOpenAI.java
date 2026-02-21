import agent.OpenAI;
import java.util.*;

public class TestOpenAI {
    public static void main(String[] args) {
        try {
            OpenAI openai = new OpenAI();

            List<OpenAI.Message> messages = new ArrayList<>();
            messages.add(new OpenAI.Message(
                OpenAI.Role.USER,
                "What is the capital of France?"
            ));

            String response = openai.call(messages);
            System.out.println(response);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}

