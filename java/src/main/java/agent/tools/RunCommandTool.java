package agent.tools;

import agent.Tool;
import agent.ToolContext;
import agent.ToolParsing;
import agent.ToolResult;

import java.util.regex.Pattern;

public final class RunCommandTool implements Tool {

  private static final Pattern COMMAND_PATTERN =
      Pattern.compile("<command>\\s*(.+?)\\s*</command>", Pattern.DOTALL);

  @Override
  public String name() {
    return "run_command";
  }

  @Override
  public String descriptionForPrompt() {
    return "run a shell command. Tags: <command>your command</command>";
  }

  @Override
  public String execute(ToolContext context, String targetDir, String block) {
    String command = ToolParsing.extractTag(COMMAND_PATTERN, block);
    if (command == null) {
      return "error: run_command requires <command>...</command>";
    }
    var result = context.runCommandInDir(targetDir, command);
    return ToolResult.fromMap(result).toMessage();
  }
}
