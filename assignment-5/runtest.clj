; 1. Load the files into the REPL
(load-file "navload.clj")
(navload)

; ---------------------------------------------------------
; TEST 4: Distance between Austin and Dallas
; ---------------------------------------------------------
(fnfor 'test4 '(m n) '(distance (m) (n) d) nav4 navr)
(println "Test 4 Output:" (test4 'austin 'dallas))
; Expected: 290726.27195112396

; ---------------------------------------------------------
; TEST 5: Distance between (10 60) and (12 ne)
; ---------------------------------------------------------
(fnfor 'test5 '(p q) '(distance (p) (q) d) nav5 navr)
(println "Test 5 Output:" (test5 '(10 60) '(12 ne)))
; Expected: 3.4896707137814036

; ---------------------------------------------------------
; TEST 6: Bearing to San Antonio after traveling west
; ---------------------------------------------------------
(fnfor 'test6 '(r s u) '(bearing (t) (u) b) nav6 navr)
(println "Test 6 Output:" (test6 'austin '(70000 w) 'san-antonio))
; Expected: 179.1213003823762

; ---------------------------------------------------------
; TEST 7: Helicopter trip to Dallas
; ---------------------------------------------------------
(fnfor 'test7 '(v w x y) '(range-bearing (zz) (y) b) nav7 navr)
(println "Test 7 Output:" (test7 'austin '(80000 20) '(100000 nw) 'dallas))
; Expected: (186156.121384753 45.331381413000365)

; ---------------------------------------------------------
; TEST 8: Range and bearing from Austin to Waco/Dallas
; ---------------------------------------------------------
(fnfor 'test8 '(v y) '(range-bearing (v) (y) b) nav8 navr)
(println "Test 8 Output (Waco):" (test8 'austin 'waco))
; Expected: (150576.87131283034 22.254882151769802)

(println "Test 8 Output (Dallas):" (test8 'austin 'dallas))
; Expected: (290726.27195112396 17.834911296485686)

;; ai generated since im lazy right now