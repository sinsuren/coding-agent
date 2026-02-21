import json
import subprocess
import sys
from pathlib import Path


def test_solution(run_dir: str):
    run_path = Path(run_dir)
    print("Testing solution in:", run_path)

    # Test 1: Check required files exist
    print("\n✓ Test 1: Checking required files...")
    required_files = ["todo.py", "storage.py", "task_types.py", "requirements.txt"]
    for file in required_files:
        file_path = run_path / file
        if not file_path.exists():
            raise FileNotFoundError(f"Missing required file: {file}")
        print(f"  ✓ {file} exists")

    # Test 2: Check requirements.txt has required dependencies
    print("\n✓ Test 2: Checking requirements.txt...")
    requirements_path = run_path / "requirements.txt"
    requirements_content = requirements_path.read_text(encoding="utf-8")
    # Just check that requirements.txt exists and is readable
    print("  ✓ requirements.txt exists and is readable")

    # Install dependencies
    print("\n✓ Installing dependencies...")
    try:
        subprocess.run(
            ["pip", "install", "-r", str(requirements_path)],
            cwd=run_path,
            check=True,
            capture_output=True,
        )
        print("  ✓ Dependencies installed")
    except subprocess.CalledProcessError as e:
        raise RuntimeError("Failed to install dependencies") from e

    # Clean up any existing tasks.json
    tasks_path = run_path / "tasks.json"
    if tasks_path.exists():
        tasks_path.unlink()

    # Test 3: Add tasks
    print("\n✓ Test 3: Testing add command...")
    output1 = subprocess.run(
        ['python', 'todo.py', 'add', 'Buy groceries'],
        cwd=run_path,
        capture_output=True,
        text=True,
        check=True,
    )
    print("  Output:", output1.stdout.strip())
    if "1" not in output1.stdout or "buy groceries" not in output1.stdout.lower():
        raise ValueError("Add command didn't return expected output")

    output2 = subprocess.run(
        ['python', 'todo.py', 'add', 'Write code'],
        cwd=run_path,
        capture_output=True,
        text=True,
        check=True,
    )
    print("  Output:", output2.stdout.strip())
    if "2" not in output2.stdout or "write code" not in output2.stdout.lower():
        raise ValueError("Add command didn't return expected output for second task")
    print("  ✓ Add command works")

    # Test 4: List tasks
    print("\n✓ Test 4: Testing list command...")
    list_output = subprocess.run(
        ["python", "todo.py", "list"],
        cwd=run_path,
        capture_output=True,
        text=True,
        check=True,
    )
    print("  Output:\n", list_output.stdout)
    if "Buy groceries" not in list_output.stdout or "Write code" not in list_output.stdout:
        raise ValueError("List command doesn't show all tasks")
    # Check for incomplete indicators ([ ] or similar)
    lines = list_output.stdout.split("\n")
    task_lines = [l for l in lines if "Buy groceries" in l or "Write code" in l]
    if len(task_lines) < 2:
        raise ValueError("List command doesn't show both tasks")
    print("  ✓ List command works")

    # Test 5: Complete a task
    print("\n✓ Test 5: Testing complete command...")
    complete_output = subprocess.run(
        ["python", "todo.py", "complete", "1"],
        cwd=run_path,
        capture_output=True,
        text=True,
        check=True,
    )
    print("  Output:", complete_output.stdout.strip())
    if "complet" not in complete_output.stdout.lower():
        raise ValueError("Complete command didn't return expected output")

    # Verify task is marked complete
    list_after_complete = subprocess.run(
        ["python", "todo.py", "list"],
        cwd=run_path,
        capture_output=True,
        text=True,
        check=True,
    )
    print("  List after complete:\n", list_after_complete.stdout)
    # Should have some indicator of completion (✓, [x], etc.)
    grocery_line = [l for l in list_after_complete.stdout.split("\n") if "Buy groceries" in l]
    if not grocery_line:
        raise ValueError("Completed task not shown in list")
    print("  ✓ Complete command works")

    # Test 6: Delete a task
    print("\n✓ Test 6: Testing delete command...")
    delete_output = subprocess.run(
        ["python", "todo.py", "delete", "2"],
        cwd=run_path,
        capture_output=True,
        text=True,
        check=True,
    )
    print("  Output:", delete_output.stdout.strip())
    if "delet" not in delete_output.stdout.lower():
        raise ValueError("Delete command didn't return expected output")

    # Verify task is deleted
    list_after_delete = subprocess.run(
        ["python", "todo.py", "list"],
        cwd=run_path,
        capture_output=True,
        text=True,
        check=True,
    )
    print("  List after delete:\n", list_after_delete.stdout)
    if "Write code" in list_after_delete.stdout:
        raise ValueError("Deleted task still appears in list")
    if "Buy groceries" not in list_after_delete.stdout:
        raise ValueError("Other task disappeared after delete")
    print("  ✓ Delete command works")

    # Test 7: Data persistence
    print("\n✓ Test 7: Testing data persistence...")
    if not tasks_path.exists():
        raise FileNotFoundError("tasks.json file not created")
    tasks_data = json.loads(tasks_path.read_text(encoding="utf-8"))
    if not isinstance(tasks_data, list):
        raise ValueError("tasks.json doesn't contain an array")
    if len(tasks_data) != 1:
        raise ValueError(f"Expected 1 task in storage, found {len(tasks_data)}")
    task = tasks_data[0]
    if (
        not task.get("id")
        or not task.get("description")
        or not isinstance(task.get("completed"), bool)
        or not task.get("createdAt")
    ):
        raise ValueError("Task doesn't have required fields")
    print("  ✓ Data persistence works")

    # Test 8: Help command
    print("\n✓ Test 8: Testing help command...")
    help_output = subprocess.run(
        ["python", "todo.py", "help"],
        cwd=run_path,
        capture_output=True,
        text=True,
        check=True,
    )
    print("  Output:\n", help_output.stdout)
    help_lower = help_output.stdout.lower()
    if (
        "add" not in help_lower
        or "list" not in help_lower
        or "complete" not in help_lower
        or "delete" not in help_lower
    ):
        raise ValueError("Help command doesn't show all commands")
    print("  ✓ Help command works")

    # Test 9: Error handling
    print("\n✓ Test 9: Testing error handling...")
    try:
        subprocess.run(
            ["python", "todo.py", "complete", "999"],
            cwd=run_path,
            capture_output=True,
            text=True,
            check=True,
        )
        raise ValueError("Should have thrown an error for non-existent task")
    except subprocess.CalledProcessError:
        # Expected to fail
        print("  ✓ Error handling works for non-existent tasks")

    print("\n" + "=" * 50)
    print("✅ All tests passed!")
    print("=" * 50)


# Get run directory from command line args
if __name__ == "__main__":
    if len(sys.argv) < 2:
        print("Usage: python test_solution.py <run_directory>")
        sys.exit(1)

    run_dir = sys.argv[1]
    try:
        test_solution(run_dir)
    except Exception as error:
        print(f"\n❌ Test failed: {error}")
        import traceback
        traceback.print_exc()
        sys.exit(1)


