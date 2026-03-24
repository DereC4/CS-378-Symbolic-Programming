(load-file "cs378.clj")
(load-file "patm.clj")
(load-file "test4.clj")

(def binaryfn
  '(defn ?function [tree]
     (if (cons? tree)
       (?combine (?function (first tree))
                 (?function (rest tree)))
       ?baseanswer)))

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

; 2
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