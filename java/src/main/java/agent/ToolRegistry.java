package agent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Registry of tools available to the agent. Supports adding tools by name
 * and looking them up for execution. Order of registration is preserved for prompt building.
 */
public final class ToolRegistry {

  private final Map<String, Tool> byName = new LinkedHashMap<>();
  private final List<Tool> order = new ArrayList<>();

  public ToolRegistry() {}

  /**
   * Create a registry with the default tools (run_command, read_file, write_file).
   */
  public static ToolRegistry defaultTools() {
    ToolRegistry r = new ToolRegistry();
    r.register(new agent.tools.RunCommandTool());
    r.register(new agent.tools.ReadFileTool());
    r.register(new agent.tools.WriteFileTool());
    return r;
  }

  /**
   * Register a tool. If a tool with the same name exists, it is replaced.
   */
  public void register(Tool tool) {
    String name = tool.name();
    if (!byName.containsKey(name)) {
      order.add(tool);
    } else {
      order.removeIf(t -> t.name().equals(name));
      order.add(tool);
    }
    byName.put(name, tool);
  }

  public Tool get(String name) {
    return byName.get(name);
  }

  /**
   * All registered tools in registration order.
   */
  public List<Tool> all() {
    return new ArrayList<>(order);
  }

  /**
   * Build the tools section for the system prompt (numbered list with descriptions).
   */
  public String buildPromptSection() {
    StringBuilder sb = new StringBuilder();
    int i = 1;
    for (Tool t : order) {
      sb.append(i++).append(". ").append(t.name()).append(" - ").append(t.descriptionForPrompt()).append("\n");
    }
    return sb.toString();
  }
}
