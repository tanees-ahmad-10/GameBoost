# UltDroid 1.7 — Stage 38: Saved Command Selection Behavior

## Original DEX methods decoded
- `RunShellCommands$2.onItemSelected(AdapterView, View, int, long)`
- `RunShellCommands$2.onNothingSelected(AdapterView)`

## Confirmed behavior
When a spinner item is selected:
1. The listener obtains the parent `RunShellCommands` fragment.
2. It obtains the command input EditText through the fragment's generated access method.
3. If the selected position is zero, it writes an empty string into the command input.
4. Otherwise, it reads the corresponding item from the saved commands list and writes it into the command input using `TextView.setText()`.

When the spinner has no selected item, the command input is cleared.

## Interpretation
Selecting a saved command populates the editable command field; the listener does not call `runShellCommand()`. The user must separately press the Run button.

## Reconstruction requirement
Preserve the spinner's prompt row, populate the command input on selection, clear it for the prompt/no-selection state, and do not auto-execute a selected saved command.