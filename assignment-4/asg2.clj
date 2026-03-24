(load-file "cs378.clj")

;; this is nested lists (cave)
;; at each position we can go first (current) or rest (the remaining)
;; it is rest first because we return the symbol
;; (findpath 'a 'b)     = nil
;; (findpath 'a 'a)     = ()
;; (findpath 'a '(a))   = (first)
;; (findpath 'gold '(rocks gold (monster))) = (rest first)
;; return rest (ignore first item), and then grab first item of that RESTS
(defn findpath [item cave]
  (cond
    (= item cave)
    '()
    ;; is the current cave item a list?
    (cons? cave)
    (let [pathFirst (findpath item (first cave))]
      (if (not (nil? pathFirst))
        ;; If the item was found in the 'first' branch
        (cons 'first pathFirst)
        ;; try the rest
        (let [pathRest (findpath item (rest cave))]
          (if (not (nil? pathRest))
            (cons 'rest pathRest)
            nil))))
    :else nil))

;; read the instructions from start to finish
(defn follow [path cave]
  (if (empty? path)
    cave
    (let [firstInstruction (first path)
          restInstructions (rest path)]
      (if (= firstInstruction 'first)
        (follow restInstructions (first cave))
        (follow restInstructions (rest cave))))))

(defn corresp [item tree1 tree2]
  (let [path (findpath item tree1)]
    (follow path tree2)))
;; (solve '(= x (- y z)) 'y)
;; (solve '(= (- y x) z) 'y)   ; first try:  nil
;; (solve '(= (+ x z) y) 'y)   ; second try: succeeds
;; =>  (= y (+ x z))
;; ?????????
;;  x = y - z 
;; returns y = x + z y on LHS
(defn solve [e v]
  (cond
    (= (lhs e) v)
    e
    ;; case - variable to isolate is on the RHS so swap
    (= (rhs e) v)
    (list '= (rhs e) (lhs e))
    (not (cons? (rhs e)))
    nil
    :else
    (let [r (rhs e)
          o (op r)
          L (lhs r)
          R (rhs r)]
      (cond
        ;; check each operator
        (= o '+)
        (or (solve (list '= (list '- (lhs e) R) L) v)
            (solve (list '= (list '- (lhs e) L) R) v))
        (= o '-)
        (if (nil? R)
          (solve (list '= (list '- (lhs e)) L) v)
          (or (solve (list '= (list '+ (lhs e) R) L) v)
              (solve (list '= (list '- L (lhs e)) R) v)))
        (= o '*)
        (or (solve (list '= (list '/ (lhs e) R) L) v)
            (solve (list '= (list '/ (lhs e) L) R) v))
        ;; to isolate y divide both sides by z
        ;; to isolate z divideb oth by y
        (= o '/)
        (or (solve (list '= (list '* (lhs e) R) L) v)
            (solve (list '= (list '/ L (lhs e)) R) v))
        (= o 'sqrt)
        (solve (list '= (list 'expt (lhs e) 2) L) v)
        ;; (x = sqrt (y))
        ;; to solve for y, we square both sides
        (= o 'exp)
        (solve (list '= (list 'log (lhs e)) L) v)
        ;; x = e ^ y
        ;; y = loge(x)
        (= o 'expt)
        (solve (list '= (list 'sqrt (lhs e)) L) v)
        (= o 'log)
        ;; x = loge (y)
        ;; y = e^x
        (solve (list '= (list 'exp (lhs e)) L) v)))))
;; (= o ')



;; part 3 need to
;; take in list of equations, a variable to solve for and known vals
;; find an equation that uses the known vars + desired we r solving for
;; solves the equation ^ for the variable
;; gets a numeric answer by substituting

(defn vars [expr]
  (cond
    (number? expr) '()
    (symbol? expr)
    (if (member expr '(+ - * / sqrt exp log expt =))
      '()
      (list expr))
    (cons? expr)
    (distinct (apply concat (map vars expr)))
    :else '()))

;; function will check if  two sets of variables are equal
(defn right-equation? [equation var values]
  (let [needed-vars (cons var (map first values))
        equation-vars (vars equation)]
    (set= needed-vars equation-vars)))
;; 
;; (defn myevalb [expr values]
;;   (cond
;;     (number? expr)
;;     expr
;;     (symbol? expr)
;;     (let [binding (assocl expr values)]
;;       (if binding
;;         (second binding)
;;         expr))  ; had to fix this wtf
;;     (cons? expr)
;;     (let [op (first expr)
;;           args (map #(myevalb % values) (rest expr))]
;;       (apply (resolve op) args))
;;     :else expr))
;; ;; 
;; (defn solveit [equations var values]
;;   (if (empty? equations)
;;     nil
;;     (let [equation (first equations)]
;;       (if (right-equation? equation var values)
;;         ;; Found the right equation 
;;         (let [solved (solve equation var)]
;;           (if solved
;;             (myevalb (rhs solved) values)
;;             (solveit (rest equations) var values)))
;;         ;; Try next equation
;;         (solveit (rest equations) var values)))))

(println (solve '(= s (* 0.5 (* a (expt t 2)))) 's))
(println (solve '(= s (* 0.5 (* a (expt t 2)))) 'a))
(println (solve '(= s (* 0.5 (* a (expt t 2)))) 't))
(println (findpath 'a 'b))
(println (findpath 'a 'a))
(println (findpath 'a '(a)))
(println (findpath 'gold '(rocks gold (monster))))