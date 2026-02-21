package agent;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Coding agent that uses an LLM and a set of tools to complete tasks in a working directory.
 * Tools are pluggable via {@link ToolRegistry}; use the default registry or register custom tools.
 */
public class Agent implements ToolContext {

  private static final String TOOL_CALL_START = "<tool_call>";
  private static final String TOOL_CALL_END = "</tool_call>";
  private static final Pattern TOOL_PATTERN =
      Pattern.compile("<tool>\\s*(.+?)\\s*</tool>", Pattern.DOTALL);

  private final OpenAI openai;
  private final ToolRegistry tools;
  private final int maxTurns;

  public Agent() {
    this(50);
  }

  public Agent(int maxTurns) {
    this(new OpenAI(), ToolRegistry.defaultTools(), maxTurns);
  }

  /**
   * Full constructor for extensibility: inject LLM and tool registry.
   */
  public Agent(OpenAI openai, ToolRegistry tools, int maxTurns) {
    this.openai = openai;
    this.tools = tools;
    this.maxTurns = maxTurns;
  }

  /**
   * Get the tool registry so callers can register additional tools before running.
   */
  public ToolRegistry getTools() {
    return tools;
  }

  // --- ToolContext implementation (used by tools) ---

  @Override
  public Map<String, Object> runCommandInDir(String targetDir, String command) {
    Map<String, Object> result = new HashMap<>();
    try {
      ProcessBuilder builder;
      boolean isWindows = System.getProperty("os.name").toLowerCase().startsWith("windows");
      if (isWindows) {
        builder = new ProcessBuilder("cmd.exe", "/c", command);
      } else {
        builder = new ProcessBuilder("bash", "-c", command);
      }
      if (targetDir != null && !targetDir.isEmpty()) {
        builder.directory(Paths.get(targetDir).toFile());
      }

      Process process = builder.start();
      BufferedReader stdoutReader =
          new BufferedReader(new InputStreamReader(process.getInputStream()));
      BufferedReader stderrReader =
          new BufferedReader(new InputStreamReader(process.getErrorStream()));
      StringBuilder stdout = new StringBuilder();
      StringBuilder stderr = new StringBuilder();
      String line;
      while ((line = stdoutReader.readLine()) != null) {
        stdout.append(line).append("\n");
      }
      while ((line = stderrReader.readLine()) != null) {
        stderr.append(line).append("\n");
      }
      int exitCode = process.waitFor();

      result.put("stdout", stdout.toString());
      result.put("stderr", stderr.toString());
      result.put(
          "error", exitCode != 0 ? new Exception("Command exited with code " + exitCode) : null);
    } catch (Exception e) {
      result.put("stdout", "");
      result.put("stderr", "");
      result.put("error", e);
    }
    return result;
  }

  @Override
  public Map<String, Object> readFile(String targetDir, String path) {
    Map<String, Object> result = new HashMap<>();
    try {
      Path base = Paths.get(targetDir).toAbsolutePath().normalize();
      Path resolved = base.resolve(path).normalize();
      if (!resolved.startsWith(base)) {
        result.put("error", new SecurityException("Path escapes target directory"));
        result.put("stdout", "");
        result.put("stderr", "Path not allowed");
        return result;
      }
      String content = Files.readString(resolved, StandardCharsets.UTF_8);
      result.put("stdout", content);
      result.put("stderr", "");
      result.put("error", null);
    } catch (Exception e) {
      result.put("stdout", "");
      result.put("stderr", e.getMessage() != null ? e.getMessage() : e.toString());
      result.put("error", e);
    }
    return result;
  }

  @Override
  public Map<String, Object> writeFile(String targetDir, String path, String content) {
    Map<String, Object> result = new HashMap<>();
    try {
      Path base = Paths.get(targetDir).toAbsolutePath().normalize();
      Path resolved = base.resolve(path).normalize();
      if (!resolved.startsWith(base)) {
        result.put("error", new SecurityException("Path escapes target directory"));
        result.put("stdout", "");
        result.put("stderr", "Path not allowed");
        return result;
      }
      Path parent = resolved.getParent();
      if (parent != null) Files.createDirectories(parent);
      String actualContent = content.replace("\\n", "\n");
      Files.writeString(resolved, actualContent, StandardCharsets.UTF_8);
      result.put("stdout", "ok");
      result.put("stderr", "");
      result.put("error", null);
    } catch (Exception e) {
      result.put("stdout", "");
      result.put("stderr", e.getMessage() != null ? e.getMessage() : e.toString());
      result.put("error", e);
    }
    return result;
  }

  // --- Public API (convenience) ---

  /** Run a shell command in the current directory. */
  public Map<String, Object> runCommand(String command) {
    return runCommandInDir(null, command);
  }

  private String buildSystemPrompt(String targetDir) {
    return "You are a coding agent. Your working directory is: " + targetDir + "\n\n"
        + "You have these tools. To use one, output exactly one block in this format:\n"
        + TOOL_CALL_START + "\n"
        + "<tool>TOOL_NAME</tool>\n"
        + "... tool-specific tags ...\n"
        + TOOL_CALL_END + "\n\n"
        + "Tools:\n"
        + tools.buildPromptSection()
        + "\nAfter each tool result you will see the output. Continue with more tool calls or reasoning until the task is complete.\n"
        + "When the task is complete, reply with a short summary and do NOT include any " + TOOL_CALL_START + " block.";
  }

  private static String extractOneTag(Pattern p, String block) {
    Matcher m = p.matcher(block);
    return m.find() ? m.group(1).trim() : null;
  }

  private String executeToolCall(String targetDir, String block) {
    String toolName = extractOneTag(TOOL_PATTERN, block);
    if (toolName == null) {
      return "error: no <tool> tag in tool_call block";
    }
    Tool tool = tools.get(toolName);
    if (tool == null) {
      List<String> names = new ArrayList<>();
      for (Tool t : tools.all()) names.add(t.name());
      return "error: unknown tool " + toolName + ". Use: " + String.join(", ", names);
    }
    return tool.execute(this, targetDir, block);
  }

  private static boolean containsToolCall(String response) {
    return response != null
        && response.contains(TOOL_CALL_START)
        && response.contains(TOOL_CALL_END);
  }

  private static String extractFirstToolCallBlock(String response) {
    int start = response.indexOf(TOOL_CALL_START);
    int end = response.indexOf(TOOL_CALL_END);
    if (start < 0 || end < 0 || end <= start) return null;
    return response.substring(start + TOOL_CALL_START.length(), end).trim();
  }

  public void run(String targetDir, String prompt) throws Exception {
    List<OpenAI.Message> messages = new ArrayList<>();
    messages.add(new OpenAI.Message(OpenAI.Role.SYSTEM, buildSystemPrompt(targetDir)));
    messages.add(new OpenAI.Message(OpenAI.Role.USER, prompt));

    for (int turn = 0; turn < maxTurns; turn++) {
      String response = openai.call(messages);
      if (response == null) response = "";

      if (!containsToolCall(response)) {
        return;
      }

      String block = extractFirstToolCallBlock(response);
      if (block == null) {
        messages.add(new OpenAI.Message(OpenAI.Role.ASSISTANT, response));
        messages.add(new OpenAI.Message(OpenAI.Role.USER,
            "Your last message did not contain a valid <tool_call> block. Use the required format."));
        continue;
      }

      String toolResult = executeToolCall(targetDir, block);
      messages.add(new OpenAI.Message(OpenAI.Role.ASSISTANT, response));
      messages.add(new OpenAI.Message(OpenAI.Role.USER,
          "Tool result:\n" + toolResult + "\n\nContinue with the task. Use another tool call if needed, or reply without a tool call when done."));
    }
  }
}
