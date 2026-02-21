package agent.tools;

import agent.Tool;
import agent.ToolContext;
import agent.ToolResult;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class WriteFileTool implements Tool {

  private static final Pattern PATH_PATTERN =
      Pattern.compile("<path>\\s*(.+?)\\s*</path>", Pattern.DOTALL);
  private static final Pattern CONTENT_PATTERN =
      Pattern.compile("<content>\\s*(.+?)\\s*</content>", Pattern.DOTALL);

  @Override
  public String name() {
    return "write_file";
  }

  @Override
  public String descriptionForPrompt() {
    return "write to a file. Tags: <path>path/to/file</path> and <content>content here, use \\n for newlines</content>";
  }

  @Override
  public String execute(ToolContext context, String targetDir, String block) {
    String path = extractOneTag(PATH_PATTERN, block);
    String content = extractOneTag(CONTENT_PATTERN, block);
    if (path == null) {
      return "error: write_file requires <path>...</path>";
    }
    if (content == null) {
      return "error: write_file requires <content>...</content>";
    }
    var result = context.writeFile(targetDir, path, content);
    ToolResult tr = ToolResult.fromMap(result);
    if (!tr.isSuccess()) {
      return "error: " + tr.getStderr();
    }
    return "ok: " + tr.getStdout();
  }

  private static String extractOneTag(Pattern p, String block) {
    Matcher m = p.matcher(block);
    return m.find() ? m.group(1).trim() : null;
  }
}
