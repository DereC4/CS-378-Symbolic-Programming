(load-file "cs378.clj")  
(load-file "formulas.clj")
(load-file "asg2.clj")
(load-file "test3b.clj")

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

(defn count-unknowns [eqn vals]
  (count (set (unknowns (rhs eqn) vals))))

(defn count-unknowns-sym [eqn knowns]
  (count (set (unknowns-sym (rhs eqn) knowns))))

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
        (str "Math.pow(" (tojava (second expr)) ", " (tojava (third expr)) ")")
        (= op 'exp)
        (str "Math.exp(" (tojava (second expr)) ")")
        (= op 'log)
        (str "Math.log(" (tojava (second expr)) ")")
        (= op '+)
        (str (tojava (second expr)) " + " (tojava (third expr)))
        (= op '-)
        (if (nil? (third expr))
          (str "-" (tojava (second expr)))
          (str (tojava (second expr)) " - " (tojava (third expr))))
        (= op '*)
        (str (tojava (second expr)) " * " (tojava (third expr)))
        (= op '/)
        (str (tojava (second expr)) " / " (tojava (third expr)))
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
    (cons header (append body (list returnline closebrace)))))