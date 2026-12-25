# Anti-Patterns and Replacements

| Anti-Pattern | Symptom | Replacement |
| --- | --- | --- |
| Arrow Code | Deep `if / else` pyramids | Guard clauses + early returns + dispatch maps |
| God Files & Buckets | `manager.ts`, `helpers.py`, `utils/` | Domain modules `<= 400` lines + `Facade` |
| Hungarian Interface Noise | `IUserService`, `UserServiceImpl` | `UserService` + concrete adapter name |
| Primitive Obsession | Passing raw strings/ints everywhere | Validated value objects / newtypes |
| Hidden Side Effects | `Date.now()` or `env` reads in core logic | Explicit injected ports & parameters |
