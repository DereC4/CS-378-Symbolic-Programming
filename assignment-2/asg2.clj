;; this is nested lists (cave)
;; at each position we can go first (current) or rest (the remaining)
;; it is rest first because we return the symbol
;; (findpath 'a 'b)     = nil
;; (findpath 'a 'a)     = ()
;; (findpath 'a '(a))   = (first)
;; (findpath 'gold '(rocks gold (monster))) = (rest first)
;; return rest (ignore first item), and then grab first item of that RESTS
(defn findpath [item cave]
  (cond
    ;; 
    (= item cave)
    '()
    (seq? cave) 
    (let [pathFirst (findpath item (first cave))]
      (if (not (nil? pathFirst))
        (cons 'first pathFirst)
        )





