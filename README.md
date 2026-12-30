# A399894 · No isosceles trapezoids on a square grid

[中文说明](README.zh-CN.md) · [Proof and algorithm](proof.md) · [Download the repository](https://github.com/jdi427300-ops/A399894/archive/refs/heads/main.zip)

How many points can we choose from an $n \times n$ grid if no four are collinear and no four form an isosceles trapezoid? Rectangles count. The maximum is $T(n)$, [OEIS A399894](https://oeis.org/A399894).

![Three feasible layouts on square grids of side 11, 12 and 13](boards.svg)

| Grid | Feasible set | Size excluded by search | Computational result |
|---|---:|---:|---|
| 11 × 11 | [24 points](grid11/points.json) | [25](grid11/upper.log) | **T(11) = 24** |
| 12 × 12 | [27 points](grid12/points.json) | [28](grid12/upper.log) | **T(12) = 27** |
| 13 × 13 | [29 points](grid13/points.json) | [31](grid13/upper.log) | **29 ≤ T(13) ≤ 30** |

**Status.** These are computational results awaiting external replication. Two matching and geometry implementations agree on the exclusions. They share the profile generator, encoding and partitioning. A reverse enumeration checks the profile counts. Lean checks individual witnesses. The search exclusions still require external replication.

### Half-turn symmetry on the 13 × 13 grid

**Any 30-point solution has at most nine antipodal pairs** about the board center. The [extension search](next30/grow13-10.log) covered 1,243,219,260 legal sets of ten pairs, allowing arbitrary extra points. Whether 30 points fit remains open here.

Among legal 29-point sets with at least ten pairs, exactly two classes remain up to rotations and reflections. Each has eight images. The 96 incidences with ten selected pairs include 11 choices per layout with eleven pairs, leaving 96 − 11 × 8 = 8 layouts with exactly ten pairs.

| Antipodal pairs | Layout | Coordinates | Lean witness |
|---:|---|---|---|
| 11 | [Diagram](next30/points29.svg) | [JSON](next30/points29.json) | [Near13](next30/Near13.lean) |
| 10 | [Diagram](next30/points29-10.svg) | [JSON](next30/points29-10.json) | [Near13Ten](next30/Near13Ten.lean) |

For fully half-turn invariant sets the maxima are 24, 26 and 28 on grids of side 11, 12 and 13. See the [research note and replication commands (Chinese)](next30/half-turn.md). For a quick check of the geometry, recorded counts and small grids, run the following from the repository root with JDK 21 and Python 3.10+.

~~~text
javac -d build next30/Half.java next30/Grow.java next30/CheckHalf.java
python -B next30/check_half.py --small
~~~

### Explore the boards

Download and extract the repository, then open **board.html** locally. Click an empty position to inspect the resulting forbidden quadruples, or select two marked points to see their perpendicular bisector. The interface is in Chinese. Coordinates start at the lower left.

### Reproduce the results

From the repository root, use Python 3.10+ with the standard library. The last three commands also require JDK 21 with both `javac` and `java` on PATH.

```sh
python -B verify.py              # Check coordinates, quadruples and bisectors
python -B audit.py               # Check consistency of saved evidence
python -B reproduce.py --test    # Positive and negative regression cases
python -B reproduce.py 12        # Repeat just the 12 × 12 computation
python -B reproduce.py           # Repeat all three upper-bound computations
```

Full searches run sequentially with a maximum Java heap of 6 GiB per run. Use `--threads 3` to reduce parallelism. The archived logs count candidate visits, which can include repeated or transposed layouts. See [the proof](proof.md) for the enumeration argument and the differences between the two implementations.

Optional checks use Lean 4.12.0 with Std and Node.js respectively.

```sh
lean -s65536 Grids.lean
node verification/board-test.cjs
```

### Can 30 points fit on the 13 × 13 grid?

The full case is unresolved here. Two [restricted searches](next30/README.md) exclude configurations with two singleton rows, two singleton columns and an isolated point, and show that any 30-point solution shares at most 20 points with the supplied 29-point layout. The [size log](grid13/size30.log) is partial.

### Sources

All three lower bounds were previously reported by Ghosal, Goenka, Grebennikov, Keevash, Kwan and Pham in [Appendix B](https://arxiv.org/pdf/2607.05255#page=23). The 12- and 13-grid coordinates come from [their supplementary data](https://arxiv.org/src/2607.05255v1/anc/lower_bounds_for_small_n.json). The [original 11-grid search](original11/) produced the 24-point witness used here.

The research code and documentation were developed with AI assistance. Independent reproductions and counterexamples are welcome.
