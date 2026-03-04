(load-file "cs378.clj")
(load-file "formulas.clj")

(defn vars [expr]
  (cond
    (symbol? expr) (list expr)
    (cons? expr) (reduce concat (map vars (rest expr)))
    :else '()))

(defn unknowns [expr vals]
  (let [all-vars (vars expr)]
    (filter (fn [v] (not (assocl v vals))) all-vars)))

(defn count-unknowns [eqn vals]
  (count (set (unknowns (rhs eqn) vals))))

(defn find-solvable [eqns vals]
  (if (empty? eqns)
    nil
    (let [eqn (first eqns)
          unknown-count (count-unknowns eqn vals)]
      (if (= unknown-count 1)
        eqn
        (find-solvable (rest eqns) vals)))))

; this does calculate the value of an expression using known values
(defn myevalb [expr vals]
  (cond
    (number? expr) expr
    (symbol? expr) (let [binding (assocl expr vals)]
                     (if binding
                       (second binding)
                       expr))
    (cons? expr) (let [op-fn (first expr)
                       args (map (fn [arg] (myevalb arg vals)) (rest expr))]
                   (cond
                     (= op-fn '+) (apply + args)
                     (= op-fn '-) (apply - args)
                     (= op-fn '*) (apply * args)
                     (= op-fn '/) (apply / args)
                     (= op-fn 'expt) (apply expt args)
                     (= op-fn 'sqrt) (apply sqrt args)
                     (= op-fn 'exp) (apply exp args)
                     (= op-fn 'log) (apply log args)
                     :else expr))
    :else expr))

; this does solve multiple equations to find the value of a variable
(defn solveqns [eqns vals v]
  (if (assocl v vals)
    (second (assocl v vals))
    (let [solvable (find-solvable eqns vals)]
      (if solvable
        (let [unknowns-list (unknowns (rhs solvable) vals)
              unknown-var (first unknowns-list)
              solved (solve solvable unknown-var)
              new-val (myevalb (rhs solved) vals)
              new-vals (cons (list unknown-var new-val) vals)]
          (solveqns eqns new-vals v))
        nil))))


(defn solveqns [eqns vals v])

(defn solveqnsc [codelist equations knowns var])

(defn filtercode [codelist needed])

(defn solvecode [name equations inputs var])

