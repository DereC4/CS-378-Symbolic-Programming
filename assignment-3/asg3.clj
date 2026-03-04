(load-file "cs378.clj")
(load-file "formulas.clj")
(load-file "asg2.clj")

(defn vars [expr]
  (cond
    (symbol? expr) 
    (list expr)
    (cons? expr) 
    (reduce concat (map vars (rest expr)))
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
    (number? expr) 
    expr
    (symbol? expr) 
    (let [binding (assocl expr vals)]
                     (if binding
                       (second binding)
                       expr))
    (cons? expr) 
    (let [op-fn (first expr)
                       args (map (fn [arg] (myevalb arg vals)) (rest expr))]
                   (cond
                     (= op-fn '+) 
                     (apply + args)
                     (= op-fn '-) 
                     (apply - args)
                     (= op-fn '*) 
                     (apply * args)
                     (= op-fn '/) 
                     (apply / args)
                     (= op-fn 'expt) 
                     (apply expt args)
                     (= op-fn 'sqrt) 
                     (apply sqrt args)
                     (= op-fn 'exp) 
                     (apply exp args)
                     (= op-fn 'log) 
                     (apply log args)
                     :else expr))
    :else expr))
;; 
;; check if var has a value already
;; find a solvable equation
;; solve that equation
;; given multiple equations solve for a target variable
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

;; given list of eq, list of vars, and desired var (singular) if var is among knowsn return codelist
;; else looks for equation that  involves one unknown solve for that cons
(defn solveqnsc [codelist equations knowns var]
  (if (member var knowns)
    codelist
    (let [solvable (find-solvable equations knowns)]
      (if solvable
        (let [unknowns-list (unknowns (rhs solvable) knowns)
              unknown-var (first unknowns-list)
              solved (solve solvable unknown-var)
              new-codelist (cons solved codelist)
              new-knowns (cons unknown-var knowns)]
          (solveqnsc new-codelist equations new-knowns var))
        codelist))))

;; gfo backwards one by one and if left sid neede, keep and add all right side vars to needed 
;; if left side not needed, skip
(defn filtercode [codelist needed]
  (if (empty? codelist)
    '()
    (let [eqn (first codelist)
          eqn-lhs (lhs eqn)]
      (if (member eqn-lhs needed)
        (let [rhs-vars (vars (rhs eqn))
              new-needed (reduce (fn [acc v]
                                   (if (member v acc)
                                     acc
                                     (cons v acc)))
                                 needed
                                 rhs-vars)]
          (cons eqn (filtercode (rest codelist) new-needed)))
        (filtercode (rest codelist) needed)))))

(defn solvecode [name equations inputs var])

