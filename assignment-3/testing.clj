(load-file "asg3.clj")
(load-file "formulas.clj")
(load-file "asg2.clj") 

(println "\n=== PART 1: solveqns (Numeric Solving) ===")
(println "Battery terminal_voltage:")
(println (solveqns eqnsbat databat 'terminal_voltage))  ; Expected: 10.8

(println "\nCircular motion angular_momentum:")
(println (solveqns eqnscirc datacirc 'angular_momentum))  ; Expected: 96.0

(println "\nLens magnification:")
(println (solveqns eqnslens datalens 'magnification))  ; Expected: 3.0

(println "\nLift power:")
(println (solveqns eqnslift datalift 'power))  ; Expected: 560.0

(println "\n=== PART 2.1: solveqnsc (Symbolic Solving) ===")
(println "Circle equations (backwards order):")
(println (solveqnsc '() eqnsc '(radius) 'circumference))
; Expected: ((= circumference (* pi diameter))
;            (= area (* pi (expt radius 2)))
;            (= diameter (* 2 radius))
;            (= pi 3.1415926))

(println "\n=== PART 2.2: filtercode (Dead Code Elimination) ===")
(println "Filtered equations (area removed):")
(println (filtercode (solveqnsc '() eqnsc '(radius) 'circumference) '(circumference)))
; Expected: ((= circumference (* pi diameter))
;            (= diameter (* 2 radius))
;            (= pi 3.1415926))

(println "\n=== PART 2.3: solvecode (Java Code Generation) ===")
(println "\nBattery function:")
(doseq [item (solvecode 'battery eqnsbat (map first databat) 'terminal_voltage)]
  (println item))

(println "\nAngular momentum function:")
(doseq [item (solvecode 'angmom eqnscirc (map first datacirc) 'angular_momentum)]
  (println item))

(println "\nLens function:")
(doseq [item (solvecode 'lens eqnslens (map first datalens) 'magnification)]
  (println item))

(println "\nLift function:")
(doseq [item (solvecode 'lift eqnslift (map first datalift) 'power)]
  (println item))

(println "\n=== ALL TESTS COMPLETE ===")