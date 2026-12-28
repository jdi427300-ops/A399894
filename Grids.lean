import Std

/- Direct checks of lower bounds for A399894 on the three square grids.
   The checker visits each four-element sublist in index order.
   It uses integer arithmetic; native_decide trusts Lean's native evaluator. -/
namespace Trapezoids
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

def grid11 : List P := [(0,3),(0,7),(1,3),(1,4),(2,3),(2,10),(3,6),(3,9),(3,10),(4,2),(4,9),(5,5),(6,1),(6,2),(6,7),(7,0),(7,4),(8,8),(9,0),(9,1),(9,5),(10,4),(10,8),(10,10)]
theorem lower11 : ∃ s : List P, s.length = 24 ∧ valid 11 s := by
  refine ⟨grid11, ?_⟩
  unfold valid
  native_decide
#print axioms lower11

def grid12 : List P := [(11,8),(7,10),(3,11),(1,2),(9,8),(10,0),(11,9),(4,5),(3,5),(11,10),(2,4),(6,0),(2,2),(2,9),(5,0),(8,8),(1,6),(0,6),(6,4),(9,1),(7,11),(3,9),(0,4),(8,7),(4,7),(10,3),(0,1)]
theorem lower12 : ∃ s : List P, s.length = 27 ∧ valid 12 s := by
  refine ⟨grid12, ?_⟩
  unfold valid
  native_decide
#print axioms lower12

def grid13 : List P := [(0,8),(9,12),(5,10),(7,11),(10,4),(11,2),(6,4),(5,1),(0,9),(4,1),(3,5),(10,6),(8,12),(12,0),(5,11),(1,1),(3,8),(9,10),(8,7),(4,8),(11,6),(0,7),(12,2),(11,12),(1,0),(2,9),(10,0),(12,3),(6,3)]
theorem lower13 : ∃ s : List P, s.length = 29 ∧ valid 13 s := by
  refine ⟨grid13, ?_⟩
  unfold valid
  native_decide
#print axioms lower13
end Trapezoids
