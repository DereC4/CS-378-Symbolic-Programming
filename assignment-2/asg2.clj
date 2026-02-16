;; this is nested lists (cave)
;; at each position we can go first (current) or rest (the remaining)

(defn findpath [item cave]
  (cond
    (= item cave)
    '()
    (cons? cave)
    (let [pathFirst (findpath item (first cave))]
      (if (not (nil? pathFirst))
        (cons 'first pathFirst)) 
      ;; if item is in the FIRST branch
      (let [pathRest (findpath item (rest cave))]
        (if (not (nil? pathRest))
          (cons 'rest pathRest)
          nil)))) 
  )