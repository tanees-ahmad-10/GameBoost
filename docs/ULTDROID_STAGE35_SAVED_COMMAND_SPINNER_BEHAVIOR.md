# UltDroid 1.7 — Stage 35: Saved Command and Spinner Behavior

## Direct DEX instruction evidence

### Preferences
`populateCommandsSpinner()`:
- Obtains SharedPreferences named `CommandPrefs`.
- Reads the string under key `SavedCommands`.
- Passes the stored JSON string to `loadSavedCommands(String)`.
- Passes the resulting list to `setSpinnerAdapter(List)`.
- Registers a selection listener with `setupSpinnerSelectionListener(List)`.

### JSON parsing
`loadSavedCommands(String)`:
- Creates an empty ArrayList.
- If the stored string is non-empty, constructs a Gson instance.
- Uses a TypeToken to obtain a generic list type.
- Parses the JSON with `Gson.fromJson()`.
- Adds parsed list items to the result.
- If the resulting list is empty, adds the prompt `Please add a command in Command Manager`.
- Adds the prompt `Please select a command` at index 0.

## Implementation implications
The original app stores its saved command collection in SharedPreferences under `CommandPrefs/SavedCommands` as JSON and uses Gson to deserialize it for the spinner. Preserve the prompt entries and their order.

## Limits
The exact item-selected callback behavior is in `RunShellCommands$2.onItemSelected()` and still needs instruction-level decoding. This stage does not establish whether selecting a command runs it automatically or only populates the input field.