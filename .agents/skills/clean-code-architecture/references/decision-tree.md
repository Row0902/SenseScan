# Decision Tree for Ambiguous Smells

Use this tree before introducing indirection, splitting modules, or changing control flow.

## 1. Function > 50 Lines or Mixed Abstraction Levels
- Are there distinct sub-tasks with clear domain names? -> Extract cohesive collaborators and keep orchestration flat.
- Is the length purely repetitive branching? -> Replace with a dispatch table or exhaustive pattern match.

## 2. Branching Logic (`if / else if`)
- Is it an invalid state or missing precondition? -> Guard clause + early return.
- Is it selecting behavior by enum/union/tag? -> Exhaustive `match` / `when` or dispatch map.
- Is it swapping I/O or algorithm families across callers? -> Strategy / trait / port behind composition root.

## 3. File > 400 Lines or `utils/` Growth
- Do functions share one cohesive domain? -> Split into domain-scoped submodules and expose a `Facade`.
- Is it a single-use helper? -> Inline at the call site until a second real caller exists.

## 4. Interfaces & Types
- Does a single implementation exist with no planned seam? -> Use the concrete type directly.
- Does it cross a persistence, network, or clock boundary? -> Define a domain-owned port without `I` prefixes.
