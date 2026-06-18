# Origin of Jya

Interactive Scala and HTML visualizations exploring Aryabhata's Jya table, finite differences, and approximation of pi.

## Visualizations

- [Jya and finite differences](https://vmayakumar.github.io/origin-of-jya/jya-finite-differences.html)
- [Aryabhata's approximation of pi](https://vmayakumar.github.io/origin-of-jya/aryabhata-pi.html)

## Run locally

```bash
sbt "runMain jya.JyaWebMain"
```

Then open <http://127.0.0.1:8000/docs/jya-animation.html>.

## Test

```bash
sbt test
```

## Historical scope

The finite-difference computation is a modern educational reconstruction. It should not be interpreted as a historically established reproduction of Aryabhata's exact computational procedure.
