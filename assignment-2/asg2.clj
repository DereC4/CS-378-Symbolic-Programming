;; this is nested lists (cave)
;; at each position we can go first (current) or rest (the remaining)
;; it is rest first because we return the symbol
;; (findpath 'a 'b)     = nil
;; (findpath 'a 'a)     = ()
;; (findpath 'a '(a))   = (first)
;; (findpath 'gold '(rocks gold (monster))) = (rest first)
;; return rest (ignore first item), and then grab first item of that RESTS
(defn findpath [item cave]
  (if (= item (first cave))
    (first cave)

    (findpath item (rest cave))))





