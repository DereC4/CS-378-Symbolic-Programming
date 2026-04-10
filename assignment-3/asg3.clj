(load-file "cs378.clj")
(load-file "formulas.clj")

; i moved it here
(defn solve [e v]
  (cond
    (= (lhs e) v)
    e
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
        (= o '/)
        (or (solve (list '= (list '* (lhs e) R) L) v)
            (solve (list '= (list '/ L (lhs e)) R) v))
        (= o 'sqrt)
        (solve (list '= (list 'expt (lhs e) 2) L) v)
        (= o 'exp)
        (solve (list '= (list 'log (lhs e)) L) v)
        (= o 'expt)
        (solve (list '= (list 'sqrt (lhs e)) L) v)
        (= o 'log)
        (solve (list '= (list 'exp (lhs e)) L) v)))))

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

(defn unknowns-sym [expr knowns]
  (let [all-vars (vars expr)]
    (filter (fn [v] (not (member v knowns))) all-vars)))

(defn eqn-unknowns [eqn vals]
  (let [all (set (concat (vars (lhs eqn)) (vars (rhs eqn))))]
    (filter (fn [v] (not (assocl v vals))) all)))

(defn find-solvable [eqns vals]
  (cond
    (empty? eqns) nil
    :else
    (let [eqn (first eqns)
          u   (eqn-unknowns eqn vals)]
      (if (= 1 (count u))
        (list eqn (first u)); return both the equation and the unknown var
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
      (if (every? number? args)
        (cond
          (= op-fn '+) (apply + args)
          (= op-fn '-) (apply - args)
          (= op-fn '*) (apply * args)
          (= op-fn '/) (apply / args)
          (= op-fn 'expt) (apply expt args)
          (= op-fn 'sqrt) (apply sqrt args)
          (= op-fn 'exp) (apply exp args)
          (= op-fn 'log) (apply log args)
          :else expr)
        expr))
    :else expr))

;; check if var has a value already
;; find a solvable equation
;; solve that equation
;; given multiple equations solve for a target variable
(defn solveqns [eqns vals v]
  (if (assocl v vals)
    (second (assocl v vals))
    (let [hit (find-solvable eqns vals)]
      (if hit
        (let [eqn      (first hit)
              uvar     (second hit)
              solved   (solve eqn uvar)                 ; solved to (= uvar <expr>)
              new-val  (myevalb (rhs solved) vals)]
          (solveqns eqns (cons (list uvar new-val) vals) v))
        nil))))

(defn known? [v knowns] (some #(= v %) knowns))

(defn eqn-unknowns-knowns [eqn knowns]
  (let [all (set (concat (vars (lhs eqn)) (vars (rhs eqn))))]
    (filter (fn [v] (not (known? v knowns))) all)))

(defn find-solvable-knowns [equations knowns]
  (some (fn [eqn]
          (let [u (eqn-unknowns-knowns eqn knowns)]
            (when (= 1 (count u))
              [eqn (first u)])))
        equations))

;; given list of eq, list of vars, and desired var (singular) if var is among knowsn return codelist
;; else looks for equation that  involves one unknown solve for that cons
(defn solveqnsc [codelist equations knowns var]
  (if (known? var knowns)
    codelist
    (let [hit (find-solvable-knowns equations knowns)]
      (when hit
        (let [[eqn uvar] hit
              solved     (solve eqn uvar)]
          (solveqnsc (cons solved codelist)
                     equations
                     (cons uvar knowns)
                     var))))))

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

(defn arglist [inputs]
  (if (empty? inputs)
    ""
    (if (empty? (rest inputs))
      (str "double " (first inputs))
      (str "double " (first inputs) ", " (arglist (rest inputs))))))

(defn tojava [expr]
  (cond
    (number? expr)
    (str expr)
    (symbol? expr)
    (str expr)
    (cons? expr)
    (let [op (first expr)]
      (cond
        (= op 'sqrt)
        (str "Math.sqrt(" (tojava (second expr)) ")")
        (= op 'expt)
        (str "Math.pow(" (tojava (second expr)) ", " (tojava (nth expr 2)) ")")
        (= op 'exp)
        (str "Math.exp(" (tojava (second expr)) ")")
        (= op 'log)
        (str "Math.log(" (tojava (second expr)) ")")
        (= op '+)
        (str "(" (tojava (second expr)) " + " (tojava (nth expr 2)) ")")
        (= op '-)
        (if (nil? (nth expr 2 nil))
          (str "(-" (tojava (second expr)) ")")
          (str "(" (tojava (second expr)) " - " (tojava (nth expr 2)) ")"))
        (= op '*)
        (str "(" (tojava (second expr)) " * " (tojava (nth expr 2)) ")")
        (= op '/)
        (str "(" (tojava (second expr)) " / " (tojava (nth expr 2)) ")")
        :else
        (str expr)))
    :else
    (str expr)))

(defn eqntocode [eqn]
  (str "    double " (lhs eqn) " = " (tojava (rhs eqn)) ";"))

(defn solvecode [name equations inputs var]
  (let [codelist (solveqnsc '() equations inputs var)
        filtered (filtercode codelist (list var))
        reversed (reverse filtered)
        header (str "  public static double " name "(" (arglist inputs) ") {")
        body (map eqntocode reversed)
        returnline (str "    return " var ";")
        closebrace "  }"]
      (cons header (concat body (list returnline closebrace)))))