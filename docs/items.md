# Items

`ItemBridge` handles common item compatibility work:

- plain display name
- plain lore
- PDC-backed custom string data
- custom model data
- item component capability reporting

On modern servers, `setCustomModelDataCompat` writes the custom-model-data
component float list. It falls back to the legacy integer setter on older
servers or when the component API is unavailable.

Current custom data storage uses `PersistentDataContainer` under the McVersion plugin namespace. It does not write raw NMS tags.

Custom-data keys are trimmed, normalized to lowercase, and must contain only
`a-z`, `0-9`, `/`, `.`, `_`, or `-`. Invalid keys throw
`IllegalArgumentException`; they are never rewritten to another key because
that could make distinct inputs overwrite the same stored value.

Methods return the same `ItemStack` instance after mutation where possible. If the item or metadata is unavailable, methods return the original value without crashing.
