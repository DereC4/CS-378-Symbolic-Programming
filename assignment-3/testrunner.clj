(declare solveqnsc filtercode solvecode)

(load-file "asg3.clj")
(load-file "test3.clj")

(defn run-loaded [sym]
  (if-let [f (resolve sym)]
    (f)
    (println "Missing function:" sym)))

(defn run-all-tests []
  (println "\n=== CS 378 Assignment 3 Test Runner ===")
  (println "\n[1] Numeric solveqns results")
  (run-loaded 'testsolveqns)

  (println "\n[2] Backward code lists + dead code elimination")
  (run-loaded 'testfiltercodebat)
  (run-loaded 'testfiltercodecirc)
  (run-loaded 'testfiltercodelens)
  (run-loaded 'testfiltercodelift)

  (println "\n[3] Generated Java functions")
  (run-loaded 'testsolvecode)

  (println "\n=== Test Runner Complete ==="))

(run-all-tests)
