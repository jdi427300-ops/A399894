# A computational bound for the no-isosceles-trapezium grid problem

Let T(n) be the maximum number of points in {0,…,n−1}² with no four collinear and no four forming an isosceles trapezium, rectangles included. See [OEIS A399894](https://oeis.org/A399894) and [Ghosal et al., Appendix B](https://arxiv.org/pdf/2607.05255#page=23).

The computations in this package give **T(11) = 24, T(12) = 27 and 29 ≤ T(13) ≤ 30**. The upper bounds are reproducible finite computations. They have no external review or proof-assistant certificate. In particular there is no claim about the existence of a 30-point set on the last board.

## 1. Geometric predicates and witnesses

Two distinct pairs having a common perpendicular bisector must be disjoint, since reflection has a unique value at any point. Their segments lie on parallel lines. If the lines coincide, all four points are collinear. Otherwise the endpoints form a trapezium symmetric about that bisector. Conversely the bases of any isosceles trapezium share their perpendicular bisector. Four collinear points must also be checked separately.

The 11-grid witness was obtained by local search (original11). The 12- and 13-grid witnesses are the entries for 12 and 13 under no_four_isosceles_trapezium in [the authors' supplementary data](https://arxiv.org/src/2607.05255v1/anc/lower_bounds_for_small_n.json). All three sizes were already known lower bounds. verify.py tests the three pairings of every four-set for parallel bases whose midpoint difference is normal to the bases. Collinearity is checked by two signed areas. The CSV files also give the primitive integer coefficients of the perpendicular bisectors Ax+By=C, with positive first nonzero coefficient. Grids.lean checks concrete witnesses by recursion over all four-element sublists. Its lower-bound statements use the Boolean predicate allFours and Lean's native evaluator.

## 2. A one-dimensional restriction

Write e, s, b, t for the numbers of columns containing 0, 1, 2, 3 points respectively. No column can have 4 points. If the size is K, then

    e+s+b+t = n,   s+2b+3t = K.

Every vertical pair supplies the sum of its two y-coordinates, from 1 to 2n−3. Equal sums yield equal horizontal perpendicular bisectors, so

    b+3t = 2K−3n+s+3e ≤ 2n−3.
    s+3e ≤ D = 5n−3−2K.

The same calculation holds for rows. For (n,K) = (11,25), (12,28), (13,31), D equals 2, 1, 0 respectively. Thus e=0 on either shore and s ranges from 0 to D. For each s, t=K−2n+s and b=3n−K−2s. Since the conditions survive deleting points, ruling out size K rules out all larger sizes.

## 3. Generation of profiles

A profile is a multiset of n nonempty subsets of {0,…,n−1} of size at most three. Think of these as columns with actual row coordinates but without column names. All pair sums within the subsets must be globally distinct. Every row must appear once, twice or three times, with at most D singletons. The same generator gives the transposed profiles.

At a recursive call let v be the smallest sum still undecided. It is either skipped (there are exactly D−s gaps) or realized by i+j=v, i<j. Any third entry must be k>j, since the pair of smallest entries of that triple realizes its smallest sum. Both other sums must be available. This uniquely determines the branch in any completion. Singletons, which use no sums, are inserted at the end in nondecreasing order with repetition allowed.

The bit masks a,b,c in Gen.dfs indicate degrees at least 1, 2, 3. A fourth occurrence is forbidden. There can be at most K−2n+D triples on the opposite shore. If an index is below v−(n−1) it cannot occur in a further pair, so its degree can increase only by singleton insertions. Among such indices at most s may still be absent, and at most s+D may still have degree less than two. These are necessary conditions. Splitting recursion at depth three only distributes work.

We retain degree sequences lexicographically no greater than their reversals. Reflecting the grid in one coordinate reverses that sequence while leaving the other coordinate's degrees unchanged. Thus both selections can be made simultaneously. Equal sequences are kept. Reverse enumerations Census, Count12 and Count13 start at the largest sum and check degrees at the end. They compare counts by number of singleton sets on each side.

## 4. Matching and completeness

Any board is a simple bipartite graph, with a vertex per row or column and an edge per point. Its two profiles represent the same graph, with actual coordinates on opposite shores. Conversely choose compatible numberings on the two shores of a common graph to form a board.

The generator stores each subset using a 9-bit index. There are at most 13+78+286=377 nonempty subsets of size at most three. The first six indices occupy 54 bits and the remaining at most seven occupy 63 bits. The bin key mixes the initial degrees with neighbor sums symmetrically over both shores. It is unchanged under all graph isomorphisms, including transposition. Integer overflow in a hash is intentional. Collisions only add candidates. Neither implementation uses hash equality as a proof of isomorphism.

**Join and Join13.** Iterative neighbor colors restrict an exhaustive vertex-bijection search. Every edge must map to an edge, which suffices since both graphs have K edges. A graph representative stores one induced numbering per matching input per possible shore. Self-transpose types can receive both numberings from one input. Any other map of the same orientation differs from the chosen one by a shore-preserving automorphism. Applying every such automorphism on the second shore while fixing the first enumerates every relative placement. Global transposition preserves admissibility. For each assembled placement the code tests equality of perpendicular bisectors via a primitive segment direction (u,v) oriented by increasing point ID and the value u(x₁+x₂)+v(y₁+y₂). It counts pairs on each supporting line among survivors. More than three pairs on a line is equivalent to at least four points there.

**Dual.** This second backend shares profile generation, compression and binning. It chooses the first shore with smaller color sum, trying both orientations on equality. It searches bijections of just that shore using intersecting neighborhoods as necessary constraints. For a complete bijection it matches the full multiset of neighborhoods on the opposite shore, allowing permutations of identical sets. It keeps one numbering from a first-shore input and every compatible numbering for an opposite-shore input. Composing a simultaneous relabeling fixes the first map without losing any relative placement. The mirror table uses pairwise parallel and midpoint tests directly. A four-collinear test checks determinants against the two latest points of each prospective quadruple. An orientation tie between nonisomorphic shores may cause the transpose to be examined as well. Total visits are implementation-dependent and are not counts of distinct boards.

## 5. Recorded computations

| n | forbidden size | profiles | Join visits | Dual visits | accepted by either |
|---:|---:|---:|---:|---:|---:|
| 11 | 25 | 202,693,684 | 5,245,656,990 | 5,245,676,040 | 0 |
| 12 | 28 | 169,659,643 | 1,708,309,163 | 1,708,741,553 | 0 |
| 13 | 31 | 22,861,763 | 106,204,784 | 106,205,822 | 0 |

Read the logs under each grid directory. The upper bounds depend on execution of the search, not just on the checksums or reported counts. Regression tests include n=9, K=20 with positive witnesses and n=11, K=26 with no survivors. Use reproduce.py for fresh runs. See README.md for commands and resource requirements.

