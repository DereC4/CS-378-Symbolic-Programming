(load-file "cs378.clj")
(load-file "patm.clj")
(load-file "pats.clj")

;; asj3 
(defn vars [expr]
  (cond
    (number? expr) '()
    (symbol? expr)
    (if (member expr '(+ - * / sqrt exp log expt = sin cos tan deriv deriv2))
      '()
      (list expr))
    (cons? expr)
    (distinct (reduce concat (map vars expr)))
    :else '()))

; 1
(def substitutions
  '(((?function addnums)      (?combine +)    (?baseanswer (if (number? tree) tree 0)))
    ((?function countstrings) (?combine +)    (?baseanswer (if (string? tree) 1 0)))
    ((?function copytree)     (?combine cons) (?baseanswer tree))
    ((?function mintree)      (?combine min)  (?baseanswer (if (number? tree) tree 999999)))
    ((?function conses)       (?combine add1) (?baseanswer 0))))

; 2.1
(def algpats
  '(((= ?x (+ ?y ?z))    (= (- ?x ?y) ?z))
    ((= ?x (+ ?y ?z))    (= (- ?x ?z) ?y))
    ((= ?x (- ?y ?z))    (= (+ ?x ?z) ?y))
    ((= ?x (- ?y ?z))    (= (- ?y ?x) ?z))
    ((= ?x (* ?y ?z))    (= (/ ?x ?y) ?z))
    ((= ?x (* ?y ?z))    (= (/ ?x ?z) ?y))
    ((= ?x (/ ?y ?z))    (= (* ?x ?z) ?y))
    ((= ?x (/ ?y ?z))    (= (/ ?y ?x) ?z))
    ((= ?x (expt ?y 2))  (= (sqrt ?x) ?y))
    ((= ?x (sqrt ?y))    (= (expt ?x 2) ?y))
    ((= ?x (exp ?y))     (= (log ?x) ?y))
    ((= ?x (log ?y))     (= (exp ?x) ?y))
    ((= ?x (- ?y))       (= (- ?x) ?y))))

(defn solve [e v]
  (cond
    (= (lhs e) v) e
    (= (rhs e) v) (list '= (rhs e) (lhs e))
    (not (cons? (rhs e))) nil
    :else
    (letfn [(try-patterns [pats]
              (if (empty? pats)
                nil
                (let [transformed (transform (first pats) e)]
                  (if transformed
                    (let [result (solve transformed v)]
                      (if result 
                        result 
                        (try-patterns (rest pats))))
                    (try-patterns (rest pats))))))]
      (try-patterns algpats))))

;  3
(def optpats
  '(((+ ?x 0)   ?x)
    ((+ 0 ?x)   ?x)
    ((- ?x 0)   ?x)
    ((- 0 ?x)   (- ?x))
    ((- (- ?x)) ?x)
    ((- (- ?x ?y)) (- ?y ?x))
    ((- 2 1)    1)          
    ((- 3 1)    2)        
    ((* ?x 1)   ?x)
    ((* 1 ?x)   ?x)
    ((* ?x 0)   0)
    ((* 0 ?x)   0)
    ((/ ?x 1)   ?x)
    ((/ 0 ?x)   0)
    ((/ (* 2 ?x) (* 2 ?y)) (/ ?x ?y)) 
    ((* (/ ?g 2) (* 2 ?t)) (* ?g ?t)) 
    ((* ?x (/ ?y ?x)) ?y)
    ((* (/ ?x ?y) (* ?y ?z)) (* ?x ?z))
    ((expt ?x 1) ?x)
    ((expt ?x 0) 1)))


; 4
(def derivpats
  '(((deriv ?x ?x)   1)
    ((deriv (+ ?u ?v) ?x)  (+ (deriv ?u ?x) (deriv ?v ?x)))
    ((deriv (- ?u ?v) ?x)  (- (deriv ?u ?x) (deriv ?v ?x)))
    ((deriv (- ?u) ?x)     (- (deriv ?u ?x)))
    ((deriv (* ?u ?v) ?x)  (+ (* ?u (deriv ?v ?x)) (* ?v (deriv ?u ?x))))
    ((deriv (/ ?u ?v) ?x)  (/ (- (* ?v (deriv ?u ?x)) (* ?u (deriv ?v ?x))) (expt ?v 2)))
    ((deriv (expt ?u ?n) ?x) (* ?n (* (expt ?u (- ?n 1)) (deriv ?u ?x))))
    ((deriv (sqrt ?u) ?x)  (/ (deriv ?u ?x) (* 2 (sqrt ?u))))
    ((deriv (exp ?u) ?x)   (* (exp ?u) (deriv ?u ?x)))
    ((deriv (log ?u) ?x)   (/ (deriv ?u ?x) ?u))
    ((deriv (sin ?u) ?x)   (* (cos ?u) (deriv ?u ?x)))
    ((deriv (cos ?u) ?x)   (* (- (sin ?u)) (deriv ?u ?x)))
    ((deriv2 ?u ?x)  (deriv (deriv ?u ?x) ?x))
    ((deriv ?y ?x)   0))) 

(def javapats
  '(((if ?test ?then) (if " ( " ?test " )" \tab \return ?then))
    ((if ?test ?then ?else) (if " ( " ?test " )" \tab \return ?then \return zuntab else " " ?else))
    ((< ?x ?y)  ("(" ?x " < " ?y ")"))
    ((<= ?x ?y) ("(" ?x " <= " ?y ")"))
    ((> ?x ?y)  ("(" ?x " > " ?y ")"))
    ((>= ?x ?y) ("(" ?x " >= " ?y ")"))
    ((+ ?x ?y)  ("(" ?x " + " ?y ")"))
    ((- ?x ?y)  ("(" ?x " - " ?y ")"))
    ((* ?x ?y)  ("(" ?x " * " ?y ")"))
    ((/ ?x ?y)  ("(" ?x " / " ?y ")"))
    ((- ?x)     ("(" "-" ?x ")"))
    ((or ?x ?y) ("(" ?x " || " ?y ")"))
    ((and ?x ?y) ("(" ?x " && " ?y ")"))
    ((not ?x)   ("(! " ?x ")"))
    ((pi)       "Math.PI")
    ((min ?x ?y) (Math.min "(" ?x  ", " ?y ")"))
    ((cons ?x ?y) ("" cons "(" ?x  ", " ?y ")"))
    ((expt ?x ?n) (Math.pow "(" ?x  ", " ?n ")"))
    ((cons? ?x) (consp "(" ?x ")"))
    ((number? ?x) (numberp "(" ?x ")"))
    ((string? ?x) (stringp "(" ?x ")"))
    ((zdefun ?fun ?args ?code)
     (public " " static " " Object " " ?fun
             " " ?args \return ?code \return))
    ((arglist (?x))   ("(" Object " " ?x ")"))
    ((progn ?x) ("{" \tab \return ?x \return zuntab "}"))
    ((setq ?x ?y) (?x " = " ?y ";"))
    ((incf ?x) ("" ?x "++;")) 
    ((first ?x) ("" first "(" "(" Cons ")" ?x ")"))
    ((rest ?x) ("" rest "(" "(" Cons ")" ?x ")"))
    ((return ?x) (return " " ?x ";"))
    ((?fun ?x ?y) ("" ?fun "(" ?x ", " ?y ")"))
    ((?fun ?x)   ("" ?fun "(" ?x ")"))))      


(defn findminmax [equation var]
  (let [derivative (deriv (rhs equation) var)
        new-eq (list '= 0 derivative)
        solved (solve new-eq var)]
    (list '= (lhs solved) (simplify (rhs solved)))))

(def javarestructpats '(((return (if ?test ?then)) (if ?test (return ?then)))
                        ((return (if ?test ?then ?else))
                         (if ?test (return ?then) (return ?else)))
                        ((defn ?fun ?args ?code)
                         (zdefun ?fun (arglist ?args) (progn (return ?code))))
                        ((setq ?x (+ ?x 1)) (incf ?x))))

(defn simplify [form] (transformfp optpats form))

(defn deriv [form var]
  (simplify (transformfp derivpats (list 'deriv form var))))

(defn deriv2 [form var]
  (simplify (transformfp derivpats (list 'deriv2 form var))))

(defn tojavab [code]
  (codeprint (transformfp javapats (transformfp javarestructpats code)) 0)
  (println))