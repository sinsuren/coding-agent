import agent.Agent;
import java.util.Map;

public class TestCommand {
    public static void main(String[] args) {
        Agent agent = new Agent();
        Map<String, Object> result = agent.runCommand("echo 'Hello, world!' && ls -la");

        System.out.println("=== Test runCommand ===");
        System.out.println("Stdout: " + result.get("stdout"));
        System.out.println("Stderr: " + result.get("stderr"));
        System.out.println("Error: " + result.get("error"));
    }
}
