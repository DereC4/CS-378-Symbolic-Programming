; restgram.clj     Gordon S. Novak Jr.          ; 04 Dec 20; 14 May 21
; 26 Apr 19; 08 Nov 19

; Natural Language Access to Restaurant Database

; (ask '(show me a good italian restaurant in palo-alto))
; (ask '(where can i get ice-cream in berkeley))
; (ask '(show me chinese restaurants rated above 2.5 in los-altos))
; (ask '(how many chinese restaurants are in los-altos))

; Note: lexicon parts-of-speech must be disjoint from grammar nonterminals.

; The lexicon restlex.lsp defines: restaurant kindfood city county area street

(deflexicon
 '((a/an     (a an some the))
   (i/you    (i you we one))
   (get      (get find obtain eat))
   (quality  ((good 2.5) ))
   (restword (restaurant (restaurants restaurant) place (places place)))
   (command  (show tell what give))
   (that     (that which who))
   (serves   (serves serve has have))
   (street   ((el-camino el-camino-real))) 
   ))
; the following commented out: smalllex.clj
;   (kindfood   (american bakery chinese ice-cream))
;   (city       (palo-alto berkeley san-francisco))
;   (county     (santa-clara))
;   (area       (bay-area))
;   (restaurant (dennys-restaurant))
;   (street     (el-camino-real buchanan))

; Define grammar after defining lexicon.

(def grammar
'(
  (cmd      -> ((command) me) true)
  (cmd      -> (what is) true)
  (cmd      -> (what are) true)
  (cmd      -> (where is) true)
  (cmd      -> (where are) true)
  (cmd      -> (where can (i/you) (get)) true)

  (qual     -> ((quality))           (restrictb '>= 'rating $1))
  (qualb    -> (rated above (number)) (restrictb '>= 'rating $3))
  (resttype -> ((kindfood))          (restrict 'foodtype $1))
  (restname -> ((restaurant))        (restrict 'restaurant $1)) 

  (for-food    -> (for (resttype) food ?) $2)
  (good-for    -> (good for (resttype) food ?) $3)
  (that-serves -> (that serves (qual)? (resttype) food ?) (do $3 $4))

(loc      -> (in (city))           (restrict 'city $2))
  (loc      -> (in (county))         (restrict 'county $2))
  (loc      -> (in (a/an)? (area))   (restrict 'area $3))
  (loc      -> (on (street))         (restrict 'street $2))
  (loc      -> (on el-camino)        (restrict 'street 'el-camino-real)) 

  (s -> ((cmd) (a/an)? best (resttype)? (restword) (loc)? (loc)? (for-food)?)
        (do (retrieve 'restaurant)
            (retrieve 'rating)
            (retrieve 'streetno)
            (retrieve 'street)
            (postpr '(first (sort-by second > (quote $$))))))

  (s -> (how many (qual)? (resttype)? (restname)? (restword)? (for-food)? (good-for)? are there ? (loc)? (loc)?)
        (do (retrieve 'restaurant) 
            (postpr '(length (quote $$)))))

  (s -> ((cmd) (a/an)? (qual)? (resttype)? (restname)? (restword)? (for-food)? (good-for)? (loc)? (loc)? (for-food)? (that-serves)?)
        (do (retrieve 'restaurant)
            (retrieve 'streetno)
            (retrieve 'street)))

  (s -> ((cmd) (a/an)? (qual)? (resttype)? food (loc)? (loc)?)
        (do (retrieve 'restaurant)
            (retrieve 'streetno)
            (retrieve 'street)))
))

; thirty is defined in restqueries.clj
(defn testall []
  (doseq [sentence thirty]
    (println) (println sentence) (println (ask sentence)) (println) ) )