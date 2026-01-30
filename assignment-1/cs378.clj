; cs378.clj      Gordon S. Novak Jr.       29 Jan 19; 04 Dec 19; 30 Aug 20

; (load-file "/u/novak/cs378/cs378.clj")
;                    tst.xyz.core
(ns user
  (:use clojure.test )
  (:require [clojure.string :as str] ))
;            [clojure.math.numeric-tower :as math]

(def lstnum '(76 85 71 83 84 89 96 84 98 97 75 85 92 64 89 87 90 65 100))

; test whether x is a cons
(defn consb? [x] (and (seq? x) (not (empty? x))))

; test whether x is a cons
(defmacro cons? [x]
  (if (seq? x)
      (list 'consb? x)
      (list 'and (list 'seq? x) (list 'not (list 'empty? x)))))

; test whether v is a variable for pattern matching,
; i.e. v is a symbol that begins with ?, such as ?x
(defn varp [v]
  (and (symbol? v)
       (str/starts-with? (name v) "?") ) )

; look up a symbol in an association list, same as assoc in lisp.
; (assocl 'ut '((rice owl) (ut bevo) (a&m dog)))  =  (ut bevo)
(defn assocl [key lst]
  (if (empty? lst)
      nil
      (if (= (first (first lst)) key)
          (first lst)
          (assocl key (rest lst)) ) ) )

; test whether two list structures (trees) are equal
; (equal '((a b) c) '((a b) c))  =  true
(defn equal [x y]
  (if (cons? x)
      (and (cons? y)
           (equal (first x) (first y))
           (equal (rest x) (rest y)))
      (= x y) ))

; test for empty list.  Same as empty?
(defn null? [x] (or (= x nil) (= x '()) ) )

; pattern matching function
(defn matchb [pat inp bindings]
  (if (and (seq? bindings) (not (empty? bindings)))
      (if (cons? pat)
          (and (cons? inp)
               (matchb (rest pat) 
                       (rest inp)
                       (matchb (first pat)
                               (first inp) bindings)))
          (if (varp pat)
              (if (not (empty? (assocl pat bindings)))
                  (and (equal inp
                        (second (assocl pat bindings)))
                       bindings)
                  (cons (list pat
                              (if (vector? inp)
                                  (apply list inp) ; convert vector to list
                                  inp))
                        bindings))
              (and (= pat inp) bindings)))) )

; pattern matching
(defn match [pat inp]  (matchb pat inp '((t t))))

; substitute old for new in form
; (subst 'fish 'beef '(beef taco))  =  (fish taco)
(defn subst [new old form]
  (if (cons? form)
      (cons (subst new old (first form))
            (subst new old (rest form)))
      (if (= form old)
          new
          form) ) )

; substitute from an association list into form
; (sublis '((rose peach) (smell taste))
;         '(a rose by any other name would smell as sweet))
;    =  (a peach by any other name would taste as sweet)
(defn sublis [alist form]
  (if (cons? form)
      (cons (sublis alist (first form))
            (sublis alist (rest form)))
      (let [binding (assocl form alist)]
          (if binding
              (second binding)
              form) ) ) )

; make a copy of a tree structure: compare to subst and sublis
(defn copy-tree [form]
  (if (cons? form)
      (cons (copy-tree (first form))
            (copy-tree (rest form)))
      form) )

; transform an input according to a pattern-pair
; (transform '((i aint got no ?x) (i do not have any ?x))
;            '(i aint got no bananas))
;      =   (i do not have any bananas)
(defn transform [pattern-pair input]
  (let [bindings (match (first pattern-pair) input)]
    (if bindings
        (sublis bindings (second pattern-pair)) ) ))

; parts of an expression: operator, left-hand side, right-hand side
(defn op [e] (first e))
(defn lhs [e] (second e))
(defn rhs [e] (first (rest (rest e))))

; append two lists: copies the first, reuses the second
; (append '(a b c) '(d e))  =  (a b c d e)
(defn append [x y]
  (if (empty? x)
      y
      (cons (first x)
            (append (rest x) y)) ) )

; test if item is in list; returns rest of list starting with item
; (member 'dick '(tom dick harry))  =  (dick harry)
(defn member [item lst]
  (if (empty? lst)
      nil
      (if (= item (first lst))
          lst
          (member item (rest lst)) ) ) )

; intersection of two sets
; (intersection '(a b c) '(a c e))  =  (a c)     or  (c a)
(defn intersection [x y]
  (if (empty? x)
      '()
      (if (member (first x) y)
          (cons (first x)
                (intersection (rest x) y))
          (intersection (rest x) y) ) ) )

(defn trrevb [lst answer]
  (if (empty? lst)
      answer
      (trrevb (rest lst)
              (cons (first lst) answer)) ) )

; tail-recursive reverse
; (trrev '(a b c))  =  (c b a)

(defn trrev [lst] (trrevb lst '()))

(defn lengthb [lst answer]
  (if (empty? lst)         ; test for base case
      answer               ; answer for base case
      (lengthb (rest lst)  ; recursive call
               (+ answer 1)) ) )   ; update answer

; length of a list
; (length '(a b c))  =  3
(defn length [lst]
  (if (cons? lst)
      (lengthb lst 0)         ; init extra variable
      0))

(defn square [x] (* x x))

(defn abs [x] (if (< x 0) (- x) x) )

(defn sqrt [x] (Math/sqrt x))
(defn exp [x] (Math/exp x))
(defn log [x] (Math/log x))
(defn sin [x] (Math/sin x))
(defn cos [x] (Math/cos x))
(defn tan [x] (Math/tan x))
(defn atan2 [y x] (Math/atan2 y x))

; exponent, x to the nth power
(defn expt [x n]
  (if (or (float? x) (double? x))
      (Math/pow x n)
      (if (= n 0)
          1
          (if (> n 0)
              (* x (expt x (- n 1)))
              (/ 1 (expt x (- n))) ) ) ) )

; test whether x is a cons
(defn cons? [x] (and (seq? x) (not (empty? x))))

; test whether the predicate pred is true of every item in lst
;   (every (fn [x] (> x 3)) '(4 5 6))  =  true
(defn every [pred lst]
  (if (empty? lst)
      true
      (and (pred (first lst))
           (every pred (rest lst))) ) )

; test if list x is a subset of list y
(defn subset? [x y] (every (fn [z] (member z y)) x))

; test if list se4t x equals list set y
(defn set= [x y] (and (subset? x y) (subset? y x)) )

; third thing in a list.
; (third '(a b c d))  =  c
(defn third [lst] (first (rest (rest lst))))

; cause something to be quoted, unless it is self-quoting.
; (kwote 'foo)  =  (quote foo)
; (kwote '(quote foo))  =  (quote foo)
; (kwote 3)  =  3
(defn kwote [x]
  (if (or (number? x)
          (and (cons? x)
               (= (first x) 'quote)))
      x
      (list 'quote x)))

; (mapcat fn lst) is like mapcan in Lisp.

(defn sum [list]
  (if (empty? list)
    0
    (+ (first list) (sum (rest list)))))

;; A function is tail recursive if it either
;; returns an answer directly, e.g return 0;
;; the answer is exactly the result of a recursive call, return myself( something);
(defn sumtr [list answer]
  (if (empty? list)
    answer
    (sumtr (rest list) (+ answer (first list)))))

(defn sumr [list]
  (reduce + 0 (list)))

(defn sumsq  [list]
  (if (empty? list)
    0
    (+ (square (first list)) (sumsq (rest list)))))

(defn sumsqtr [list answer]
  (if (empty? list)
    answer
    (sumsqtr (rest list) (+ answer (square(first(list))))))
  )

(defn sumsqmr [list]
  (reduce + 0 (map square list)))
;; use a 0 here as the initial value of this accumulator
;; 0 then 4 then 13 

(defn stdev [lstnum]
  (sqrt (-(/ (sumsq lstnum) (count lstnum)) (square (/ (sum lstnum) (count lstnum))))) )
;; dont put inputs in parenthesis
;; anything you DO needs to be inside ( )

(defn union [lsta lstb]
  (if (empty? lsta)
    lstb
    (if (not (member (first lsta) lstb))
      (cons lsta (union (rest lsta) lstb))
      (union (rest lsta) lstb))))
;; ok they said tail recursive but they said only two parameters admashdmjashdnj

(defn set-difference [lsta lstb]
  (if (empty? lsta)
    '()
    (if (member (first lsta) lstb)
      (set-difference (rest lsta) lstb)
      (cons (first lsta) (set-difference (rest lsta) lstb)))))

;; Row n is built from row (n−1)
;; map function does the first operator on the rest of the operands element wise
;; with lists it does it element wise, ignoring the rest
(defn binomial [n]
  (if (< n 0)
    '(1)
    ;; prev = binomial(n - 1)
    ;; append new row starting with 1 
    (let [prev (binomial (- n 1))]
      (concat '(1) (map + prev (rest prev)) '(1)
    )
    )))

;; TEMP SPACER
;; SPACER COMMENT

(defn maxbt [tree]
  (if (cons? tree)
      (max (maxbt (first tree))
           (maxbt (rest tree)))
      (if (number? tree)
          tree
          -999999)))

;; expression is either a number, a symbol or a list 
;; variables are symbols that aren't operators or numbers

(defn vars [expr]
  (if (cons? expr)
    (union (vars (lhs expr))
           (vars (rhs expr)))
    (if (symbol? expr)
      (list expr)
      '())))

(defn occurs [item tree]
  (if (cons? tree)
    (or (occurs item (first tree))
        (occurs item (rest tree)))
    (= item tree)))

(defn myeval [tree]
  (if (cons? tree)
    (let [operator (op tree)
          left-val (myeval (lhs tree))
          right-side (rhs tree)]
      (cond
        (= operator '+) (+ left-val (myeval right-side))
        (= operator '*) (* left-val (myeval right-side))
        (= operator '/) (/ left-val (myeval right-side))
        (= operator 'expt) (Math/pow left-val (myeval right-side))
        (= operator '-)
        (if (nil? right-side)
          (- left-val) 
          (- left-val (myeval right-side)))  

        (= operator 'sqrt) (Math/sqrt left-val)
        (= operator 'exp) (Math/exp left-val)
        (= operator 'log) (Math/log left-val)))
    tree))

(defn myevalb [tree bindings]
  (if (cons? tree)
    (let [operator (op tree)
          left-val (myevalb (lhs tree) bindings)
          right-side (rhs tree)]
      (cond
        (= operator '+) (+ left-val (myevalb right-side bindings))
        (= operator '*) (* left-val (myevalb right-side bindings))
        (= operator '/) (/ left-val (myevalb right-side bindings))
        (= operator 'expt) (Math/pow left-val (myevalb right-side bindings))

        (= operator '-)
        (if (nil? right-side)
          (- left-val)
          (- left-val (myevalb right-side bindings)))

        (= operator 'sqrt) (Math/sqrt left-val)
        (= operator 'exp) (Math/exp left-val)
        (= operator 'log) (Math/log left-val)))
    (if (number? tree)
      tree
      (let [binding (assocl tree bindings)]
        (if binding
          (second binding)
          tree)))))

(defn tojava-aux [tree prec]
  (if (cons? tree)
    (let [operator (op tree)
          left-side (lhs tree)
          right-side (rhs tree)]
      (cond
        (= operator '=)
        (let [result (str (tojava-aux left-side 1) "=" (tojava-aux right-side 1))]
          (if (<= 1 prec) (str "(" result ")") result))

        (= operator '+)
        (let [result (str (tojava-aux left-side 5) "+" (tojava-aux right-side 5))]
          (if (<= 5 prec) (str "(" result ")") result))

        (= operator '-)
        (if (nil? right-side)
          (str "(-" (tojava-aux left-side 6) ")")
          (let [result (str (tojava-aux left-side 5) "-" (tojava-aux right-side 5))]
            (if (<= 5 prec) (str "(" result ")") result)))

        (= operator '*)
        (let [result (str (tojava-aux left-side 6) "*" (tojava-aux right-side 6))]
          (if (<= 6 prec) (str "(" result ")") result))

        (= operator '/)
        (let [result (str (tojava-aux left-side 6) "/" (tojava-aux right-side 6))]
          (if (<= 6 prec) (str "(" result ")") result))
        (= operator 'expt)
        (str "Math.pow(" (tojava-aux left-side 0) "," (tojava-aux right-side 0) ")")
        :else
        (str "Math." operator "(" (tojava-aux left-side 0) ")")))
    (str tree)))

(defn tojava [tree]
  (str (tojava-aux tree 0) ";"))

(defn exit [] (System/exit 0))
(defn quit [] (System/exit 0))