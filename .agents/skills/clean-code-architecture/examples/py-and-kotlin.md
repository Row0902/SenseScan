# Examples: Python & Kotlin

## Python: Early Return & Explicit Clock

```python
from datetime import datetime, timezone


def is_token_expired(expires_at: datetime, now: datetime) -> bool:
    if expires_at.tzinfo is None or now.tzinfo is None:
        raise ValueError("Timestamps must be timezone-aware")
    return now.astimezone(timezone.utc) >= expires_at.astimezone(timezone.utc)
```

## Kotlin: Sealed Result & Exhaustive `when`

```kotlin
sealed interface ParseResult<out T> {
    data class Ok<T>(val value: T) : ParseResult<T>
    data class Err(val reason: String) : ParseResult<Nothing>
}

fun describeResult(result: ParseResult<Int>): String = when (result) {
    is ParseResult.Ok -> "value=${result.value}"
    is ParseResult.Err -> "error=${result.reason}"
}
```
