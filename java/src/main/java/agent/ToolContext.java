package agent;

import java.util.Map;

/**
 * Context provided to tools when executing. Allows tools to run commands,
 * read/write files within the agent's working directory without depending on Agent directly.
 */
public interface ToolContext {

  /**
   * Run a shell command, optionally in a target directory.
   *
   * @param targetDir working directory (null for current directory)
   * @param command   shell command to run
   * @return result map with "stdout", "stderr", "error" (null if success)
   */
  Map<String, Object> runCommandInDir(String targetDir, String command);

  /**
   * Read a file relative to the target directory.
   *
   * @param targetDir working directory
   * @param path      relative path to file
   * @return result map with "stdout" (content), "stderr", "error"
   */
  Map<String, Object> readFile(String targetDir, String path);

  /**
   * Write content to a file relative to the target directory.
   *
   * @param targetDir working directory
   * @param path      relative path to file
   * @param content   content (use \n for newlines)
   * @return result map with "stdout", "stderr", "error"
   */
  Map<String, Object> writeFile(String targetDir, String path, String content);
}
