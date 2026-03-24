; run-tests4.clj
; Run Assignment 4 tests safely, even when some sections are incomplete.
; Usage:
;   clojure run-tests4.clj
;   clojure run-tests4.clj formulas opt
;   clojure run-tests4.clj all

(load-file "asg4.clj")

(defn missing-symbols [syms]
  (filter #(nil? (resolve %)) syms))

(defn run-section [name required-syms thunk]
  (let [missing (seq (missing-symbols required-syms))]
    (if missing
      (do
        (println (str "[SKIP] " name " (missing: " missing ")"))
        :skip)
      (try
        (println (str "[RUN ] " name))
        (thunk)
        (println (str "[PASS] " name))
        :pass
        (catch Throwable t
          (println (str "[FAIL] " name " -> " (.getMessage t)))
          :fail)))))

(def sections
  {"formulas" {:required ['testformulas 'formulas]
                :thunk    #(testformulas formulas)}
   "opt"      {:required ['testopt]
                :thunk    #(testopt)}
   "deriv"    {:required ['testderiv]
                :thunk    #(testderiv)}
   "java"     {:required ['testjava]
                :thunk    #(testjava)}
   "substj"   {:required ['testsubstj]
                :thunk    #(testsubstj)}
   "minmax"   {:required ['testminmax]
                :thunk    #(testminmax)}
   "all"      {:required ['testall]
                :thunk    #(testall)}})

(def default-order ["formulas" "opt" "deriv" "java" "substj" "minmax"])

(defn normalize-targets [args]
  (if (empty? args)
    default-order
    (let [expanded (mapcat #(if (= % "all") default-order [%]) args)]
      (distinct expanded))))

(defn -main [& args]
  (let [targets (normalize-targets args)
        unknown (seq (filter #(not (contains? sections %)) targets))]
    (if unknown
      (do
        (println (str "Unknown section(s): " unknown))
        (println "Valid sections: formulas opt deriv java substj minmax all")
        (System/exit 2))
      (let [results (map (fn [name]
                           (let [{:keys [required thunk]} (get sections name)]
                             (run-section name required thunk)))
                         targets)
            pass-count (count (filter #(= % :pass) results))
            fail-count (count (filter #(= % :fail) results))
            skip-count (count (filter #(= % :skip) results))]
        (println)
        (println (str "Summary: pass=" pass-count
                      " fail=" fail-count
                      " skip=" skip-count))
        (System/exit (if (pos? fail-count) 1 0))))))

(apply -main *command-line-args*)
