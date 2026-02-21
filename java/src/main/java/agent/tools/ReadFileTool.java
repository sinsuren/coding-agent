package agent.tools;

import agent.Tool;
import agent.ToolContext;
import agent.ToolParsing;
import agent.ToolResult;

import java.util.regex.Pattern;

public final class ReadFileTool implements Tool {

  private static final Pattern PATH_PATTERN =
      Pattern.compile("<path>\\s*(.+?)\\s*</path>", Pattern.DOTALL);

  @Override
  public String name() {
    return "read_file";
  }

  @Override
  public String descriptionForPrompt() {
    return "read a file (path relative to working directory). Tags: <path>path/to/file</path>";
  }

  @Override
  public String execute(ToolContext context, String targetDir, String block) {
    String path = ToolParsing.extractTag(PATH_PATTERN, block);
    if (path == null) {
      return "error: read_file requires <path>...</path>";
    }
    var result = context.readFile(targetDir, path);
    ToolResult tr = ToolResult.fromMap(result);
    if (!tr.isSuccess()) {
      return "error: " + tr.getStderr();
    }
    return "content:\n" + tr.getStdout();
  }
}
