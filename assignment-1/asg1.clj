
(defn sum [list]
  (if (empty? list)
    0
    (+ (first list) (sum (rest list)))))

;; A function is tail recursive if it either
;; returns an answer directly, e.g return 0;
;; the answer is exactly the result of a recursive call, return myself( something);
(defn sumtr
  ([list] (sumtr list 0))  
  ([list answer]           
   (if (empty? list)
     answer
     (sumtr (rest list) (+ answer (first list))))))

(defn sumr [list]
  (reduce + 0 list))

(defn sumsq  [list]
  (if (empty? list)
    0
    (+ (square (first list)) (sumsq (rest list)))))

(defn sumsqtr
  ([list] (sumsqtr list 0))
  ([list answer]
   (if (empty? list)
     answer
     (sumsqtr (rest list) (+ answer (square (first list)))))))

(defn sumsqmr [list]
  (reduce + 0 (map square list)))
;; use a 0 here as the initial value of this accumulator
;; 0 then 4 then 13 

(defn stdev [lstnum]
  (sqrt (- (/ (sumsq lstnum) (count lstnum)) (square (/ (sum lstnum) (count lstnum))))))
;; dont put inputs in parenthesis
;; anything you DO needs to be inside ( )

(defn union [lsta lstb]
  (if (empty? lsta)
    lstb
    (if (not (member (first lsta) lstb))
      (cons (first lsta) (union (rest lsta) lstb))  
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
  (if (<= n 0)  
    '(1)
    (let [prev (binomial (- n 1))]
      (concat '(1) (map + prev (rest prev)) '(1)))))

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