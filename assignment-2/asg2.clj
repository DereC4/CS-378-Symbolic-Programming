;; this is nested lists (cave)
;; at each position we can go first (current) or rest (the remaining)

(defn findpath [item cave]
  (if (= item (first cave))
      '()
    findpath item (rest cave)
  )

  

  
  )