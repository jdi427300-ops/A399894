import Std

/- Direct checks of lower bounds for A399894 on the 13-grid.
   The checker visits each four-element sublist in index order.
   It uses integer arithmetic; native_decide trusts Lean's native evaluator. -/
namespace TrapezoidsTen
abbrev P := Int × Int

def parallel (a b c d : P) : Bool :=
  (a.1-b.1)*(c.2-d.2) == (a.2-b.2)*(c.1-d.1)

def badBases (a b c d : P) : Bool :=
  parallel a b c d &&
  ((a.1-b.1)*(a.1+b.1-c.1-d.1) + (a.2-b.2)*(a.2+b.2-c.2-d.2) == 0)

def good (a b c d : P) : Bool :=
  !((parallel a b a c && parallel a b a d) ||
     badBases a b c d || badBases a c b d || badBases a d b c)

def forPairs (f : P → P → Bool) : List P → Bool
| [] => true
| a :: t => t.all (f a) && forPairs f t

def forTriples (f : P → P → P → Bool) : List P → Bool
| [] => true
| a :: t => forPairs (f a) t && forTriples f t

def allFours : List P → Bool
| [] => true
| a :: t => forTriples (good a) t && allFours t

def valid (n : Int) (s : List P) : Prop :=
  s.Nodup ∧ (∀ p ∈ s, 0 ≤ p.1 ∧ p.1 < n ∧ 0 ≤ p.2 ∧ p.2 < n) ∧ allFours s = true

def near13 : List P := [(0, 0), (1, 0), (2, 0), (2, 1), (5, 1), (8, 1), (3, 2), (5, 2), (7, 3), (8, 3), (12, 3), (6, 4), (12, 4), (2, 5), (11, 6), (9, 7), (0, 8), (6, 8), (0, 9), (4, 9), (1, 10), (4, 10), (8, 10), (4, 11), (7, 11), (10, 11), (10, 12), (11, 12), (12, 12)]

def paired (s : List P) : List P :=
  s.filter (fun p => decide (p.1 + 13*p.2 < 84) && s.contains (12-p.1, 12-p.2))

theorem witness : near13.length = 29 /\ valid 13 near13 /\ (paired near13).length = 10 := by
  unfold valid
  native_decide
#print axioms witness
end TrapezoidsTen
