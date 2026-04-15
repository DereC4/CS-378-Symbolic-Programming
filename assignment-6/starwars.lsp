; attempt at custom thing

(defcontext 'character
 '((weapon (lightsaber blaster bowcaster none)
      ("What is the character's primary weapon?"))
   (affiliation (rebellion empire neutral)
      ("What is the character's main affiliation?"))
   (force-sensitive nil 
      "Is the character sensitive to the Force?")
   (is-droid nil 
      "Is the character a droid?")
   (wears-armor nil
      "Does the character wear full body armor?")
   (identity (luke-skywalker darth-vader han-solo chewbacca r2-d2 boba-fett)
      "The identity of the character.")
   )
 '(weapon affiliation) ; Ask these first
 '(identity)           ; The goal of the consultation
)

(defrules

; 1. Luke Skywalker
(rule01 ($and (same cntxt force-sensitive yes)
              (same cntxt weapon lightsaber)
              (same cntxt affiliation rebellion))
        (conclude cntxt identity luke-skywalker tally 900))

; 2. Darth Vader
(rule02 ($and (same cntxt force-sensitive yes)
              (same cntxt weapon lightsaber)
              (same cntxt affiliation empire)
              (same cntxt wears-armor yes))
        (conclude cntxt identity darth-vader tally 1000))

; 3. Han Solo
(rule03 ($and (notsame cntxt force-sensitive yes)
              (notsame cntxt is-droid yes)
              (same cntxt weapon blaster)
              (same cntxt affiliation rebellion))
        (conclude cntxt identity han-solo tally 850))

; 4. Chewbacca
(rule04 ($and (notsame cntxt force-sensitive yes)
              (notsame cntxt is-droid yes)
              (same cntxt weapon bowcaster)
              (same cntxt affiliation rebellion))
        (conclude cntxt identity chewbacca tally 950))

; 5. R2-D2
(rule05 ($and (same cntxt is-droid yes)
              (same cntxt affiliation rebellion)
              (same cntxt weapon none))
        (conclude cntxt identity r2-d2 tally 900))

; 6. Boba Fett
(rule06 ($and (notsame cntxt force-sensitive yes)
              (notsame cntxt is-droid yes)
              (same cntxt wears-armor yes)
              (same cntxt weapon blaster)
              (same cntxt affiliation neutral))
        (conclude cntxt identity boba-fett tally 900))

)