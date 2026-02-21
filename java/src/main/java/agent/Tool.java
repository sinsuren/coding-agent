package agent;

/**
 * A single tool the agent can invoke. Tools are registered with the agent
 * and invoked when the LLM outputs a &lt;tool_call&gt; block with the tool name.
 */
public interface Tool {

  /**
   * Unique name used in &lt;tool&gt;name&lt;/tool&gt; and in the system prompt.
   */
  String name();

  /**
   * Short description for the system prompt (e.g. "run a shell command. Tags: &lt;command&gt;...&lt;/command&gt;").
   */
  String descriptionForPrompt();

  /**
   * Execute this tool. The block is the raw content between &lt;tool_call&gt; and &lt;/tool_call&gt;.
   *
   * @param context   provides runCommandInDir, readFile, writeFile
   * @param targetDir working directory for the run
   * @param block     tool call block (includes &lt;tool&gt; and tool-specific tags)
   * @return message string to send back to the LLM (e.g. stdout or "error: ...")
   */
  String execute(ToolContext context, String targetDir, String block);
}
