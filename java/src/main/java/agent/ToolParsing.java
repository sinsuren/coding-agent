package agent;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Shared parsing helpers for tool call blocks. */
public final class ToolParsing {

  private ToolParsing() {}

  /**
   * Extract the first match of the pattern in the block (e.g. &lt;command&gt;...&lt;/command&gt;).
   * Returns trimmed inner content or null if not found.
   */
  public static String extractTag(Pattern pattern, String block) {
    if (block == null) return null;
    Matcher m = pattern.matcher(block);
    return m.find() ? m.group(1).trim() : null;
  }
}
