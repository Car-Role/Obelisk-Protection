# Obelisk Protection Plugin

A RuneLite plugin that helps protect players from accidentally using their POH Wilderness Obelisk when carrying valuable items, potentially preventing costly mistakes and item loss.

[![ko-fi](https://ko-fi.com/img/githubbutton_sm.svg)](https://ko-fi.com/car_role)

## Features


https://github.com/user-attachments/assets/6f6ddc4b-8ae3-4016-946c-65bd4d1a57b9


- **Wealth-Based Protection**: Automatically prevents teleport options when carrying items exceeding a configurable value threshold
  - Calculates risk value excluding your 3 most valuable items (similar to item protection mechanics)
  - Counts everything while you are skulled, because you keep nothing on death (can be turned off)
  - Counts everything for Ultimate Ironmen, who keep nothing on death
  - Every item in a stack counts by itself, the same way the game decides what you keep
  - Default threshold is set to 1M GP
  - Removes teleport-related menu options when protection is active

- **Visual Indicators**: 
  - Displays "Protection Active" text on the ground near the obelisk when protection is engaged
  - Customizable marker color to match your preferences
  - Option to toggle ground markers on/off

## Configuration

The plugin offers several configurable options:

- **Wealth Threshold**: Set the minimum risk value (excluding 3 most valuable items) that will trigger protection
- **Count All When Skulled**: Count your 3 most valuable items too while you are skulled (default: on)
- **Show Ground Marker**: Toggle the visibility of the "Protection Active" ground text
- **Marker Color**: Customize the color of the ground marker text

## How It Works

1. The plugin monitors your inventory and equipment value
2. When interacting with a POH Wilderness Obelisk, it:
   - Calculates your risk value (excluding 3 most valuable items)
   - If the risk exceeds your set threshold:
     - Removes the teleport menu options
     - Displays the ground marker (if enabled)
   - If risk is below threshold:
     - Allows normal obelisk operation

## Protected Menu Options

Every teleport option on the obelisk is removed while protection is active. "Examine", and "Remove" in build mode, stay.

## What Is Not Counted

- Items without a price. An untradeable item only counts if RuneLite knows what its tradeable version or parts are worth
- Items inside a looting bag or other container. The runes in a rune pouch do count

The Protect Item prayer is ignored, so it can only make the plugin more careful than needed.

If RuneLite can't load item prices, the plugin can't tell what you risk. It then blocks the obelisk when you carry more items than you would keep, and the ground text says so.

## Safety Note

While this plugin helps prevent accidental teleports, it's always recommended to:
- Double-check your inventory value before entering the wilderness
- Keep valuable items in your bank when possible
- Be aware that disabling the plugin or raising the threshold brings the options back

## Support

For issues, suggestions, or contributions, please visit the plugin's repository on GitHub.

---

Tags: `wilderness`, `obelisk`, `protection`, `poh`
