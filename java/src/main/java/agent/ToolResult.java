package agent;

import java.util.Map;

/**
 * Standard result of a tool execution. Keeps stdout, stderr, and error in one place
 * for consistent handling and optional conversion to a string message for the LLM.
 */
public final class ToolResult {

  private final String stdout;
  private final String stderr;
  private final Exception error;

  public ToolResult(String stdout, String stderr, Exception error) {
    this.stdout = stdout != null ? stdout : "";
    this.stderr = stderr != null ? stderr : "";
    this.error = error;
  }

  public static ToolResult fromMap(Map<String, Object> map) {
    String out = (String) map.get("stdout");
    String err = (String) map.get("stderr");
    Exception ex = (Exception) map.get("error");
    return new ToolResult(out, err, ex);
  }

  public String getStdout() {
    return stdout;
  }

  public String getStderr() {
    return stderr;
  }

  public Exception getError() {
    return error;
  }

  public boolean isSuccess() {
    return error == null;
  }

  /**
   * Format this result as a string to append to the conversation for the LLM.
   */
  public String toMessage() {
    StringBuilder sb = new StringBuilder();
    sb.append("stdout: ").append(stdout);
    if (!stderr.isEmpty()) {
      sb.append("\nstderr: ").append(stderr);
    }
    if (error != null) {
      sb.append("\nerror: ").append(error);
    }
    return sb.toString();
  }
}
