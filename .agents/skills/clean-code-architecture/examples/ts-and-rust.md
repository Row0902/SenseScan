# Examples: TypeScript & Rust

## TypeScript: Dispatch Table + Guard Clause

```ts
type Tier = "standard" | "priority";
const FEE_CENTS: Record<Tier, (subtotal: number) => number> = {
  standard: (subtotal) => subtotal + 500,
  priority: (subtotal) => subtotal + 1500,
};

export function calculateTotalCents(subtotalCents: number, tier: Tier): number {
  if (subtotalCents < 0) {
    throw new RangeError("subtotalCents must be non-negative");
  }
  return FEE_CENTS[tier](subtotalCents);
}
```

## Rust: Explicit Domain Error & Exhaustive Match

```rust
#[derive(Debug, PartialEq, Eq)]
pub enum PublishError {
    EmptyChangelog,
    RegistryRejected(String),
}

pub fn validate_notes(notes: &str) -> Result<&str, PublishError> {
    let trimmed = notes.trim();
    if trimmed.is_empty() {
        return Err(PublishError::EmptyChangelog);
    }
    Ok(trimmed)
}
```
