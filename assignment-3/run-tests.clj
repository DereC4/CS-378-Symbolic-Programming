(load-file "asg3.clj")
(load-file "test3.clj")
(load-file "test3b.clj")

(println "\n=== Running test3.clj (testall) ===")
(testall)

(println "\n=== Running test3b.clj ===")
(println "\n(testsolveqnscc):")
(println (testsolveqnscc))

(println "\n(testfilc (testsolveqnscc)):")
(println (testfilc (testsolveqnscc)))

(println "\n(solvecode 'rtoc eqnsc '(radius) 'circumference):")
(doseq [line (solvecode 'rtoc eqnsc '(radius) 'circumference)]
  (println line))

(println "\n=== Done ===")