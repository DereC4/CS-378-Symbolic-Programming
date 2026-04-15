; attempt at custom thing
; u have to specify which context to use
(defcontext 'character
 '((weapon (lightsaber blaster bowcaster none)
      ("What is the character's primary weapon?"))
   (lightsaber-color (blue green red purple white none)
      ("If they use a lightsaber, what color is it? (Type NONE if they don't use one)"))
   (affiliation (republic separatist rebellion empire underworld neutral)
      ("What is the character's main affiliation?"))
   (size (tiny normal large)
      ("What is the physical size of this character?"))
   (force-sensitive nil 
      "Is the character sensitive to the Force?")
   (has-armor nil
      "Does the character wear full or partial body armor?")
   (identity (anakin-skywalker ahsoka-tano mace-windu yoda 
              captain-rex general-grievous count-dooku darth-maul 
              han-solo darth-vader emperor-palpatine jango-fett)
      "The identity of the character.")
   (title string)
   )
 '(force-sensitive affiliation weapon) 
 '(identity title)           
)

(defrules

; 1. Anakin Skywalker
(rule01 ($and (same cntxt force-sensitive yes)
              (same cntxt affiliation republic)
              (same cntxt weapon lightsaber)
              (same cntxt lightsaber-color blue))
        (conclude cntxt identity anakin-skywalker tally 900))

(rule01a (same cntxt identity anakin-skywalker)
         (conclude cntxt title "Jedi Knight" tally 1000))

; 2. Ahsoka Tano (Padawan era)
(rule02 ($and (same cntxt force-sensitive yes)
              (same cntxt affiliation republic)
              (same cntxt weapon lightsaber)
              (same cntxt lightsaber-color green)
              (same cntxt size normal))
        (conclude cntxt identity ahsoka-tano tally 850))

(rule02a (same cntxt identity ahsoka-tano)
         (conclude cntxt title "Padawan Learner" tally 1000))

; 3. Mace Windu
(rule03 ($and (same cntxt force-sensitive yes)
              (same cntxt affiliation republic)
              (same cntxt weapon lightsaber)
              (same cntxt lightsaber-color purple))
        (conclude cntxt identity mace-windu tally 1000))

(rule03a (same cntxt identity mace-windu)
         (conclude cntxt title "Jedi Master" tally 1000))

; 4. Master Yoda
(rule04 ($and (same cntxt force-sensitive yes)
              (same cntxt affiliation republic)
              (same cntxt weapon lightsaber)
              (same cntxt lightsaber-color green)
              (same cntxt size tiny))
        (conclude cntxt identity yoda tally 1000))

(rule04a (same cntxt identity yoda)
         (conclude cntxt title "Grand Master of the Jedi Order" tally 1000))

; 5. Captain Rex (Clone Trooper)
(rule05 ($and (notsame cntxt force-sensitive yes)
              (same cntxt affiliation republic)
              (same cntxt weapon blaster)
              (same cntxt has-armor yes))
        (conclude cntxt identity captain-rex tally 850))

(rule05a (same cntxt identity captain-rex)
         (conclude cntxt title "Clone Captain of the 501st" tally 1000))

; 6. General Grievous (Uses lightsabers, but no Force!)
(rule06 ($and (notsame cntxt force-sensitive yes)
              (same cntxt affiliation separatist)
              (same cntxt weapon lightsaber)
              (same cntxt has-armor yes))
        (conclude cntxt identity general-grievous tally 950))

(rule06a (same cntxt identity general-grievous)
         (conclude cntxt title "Supreme Commander of the Droid Armies" tally 1000))

; 7. Count Dooku
(rule07 ($and (same cntxt force-sensitive yes)
              (same cntxt affiliation separatist)
              (same cntxt weapon lightsaber)
              (same cntxt lightsaber-color red))
        (conclude cntxt identity count-dooku tally 900))

(rule07a (same cntxt identity count-dooku)
         (conclude cntxt title "Darth Tyranus" tally 1000))

; 8. Jango Fett
(rule08 ($and (notsame cntxt force-sensitive yes)
              (same cntxt affiliation separatist)
              (same cntxt weapon blaster)
              (same cntxt has-armor yes))
        (conclude cntxt identity jango-fett tally 800))

(rule08a (same cntxt identity jango-fett)
         (conclude cntxt title "Mandalorian Bounty Hunter" tally 1000))

; 9. Darth Vader
(rule09 ($and (same cntxt force-sensitive yes)
              (same cntxt affiliation empire)
              (same cntxt weapon lightsaber)
              (same cntxt lightsaber-color red)
              (same cntxt has-armor yes))
        (conclude cntxt identity darth-vader tally 950))

(rule09a (same cntxt identity darth-vader)
         (conclude cntxt title "Dark Lord of the Sith" tally 1000))

; 10. Emperor Palpatine
(rule10 ($and (same cntxt force-sensitive yes)
              (same cntxt affiliation empire)
              (same cntxt weapon lightsaber)
              (same cntxt lightsaber-color red)
              (notsame cntxt has-armor yes))
        (conclude cntxt identity emperor-palpatine tally 900))

(rule10a (same cntxt identity emperor-palpatine)
         (conclude cntxt title "Darth Sidious" tally 1000))

; 11. Darth Maul
(rule11 ($and (same cntxt force-sensitive yes)
              (same cntxt affiliation underworld)
              (same cntxt weapon lightsaber)
              (same cntxt lightsaber-color red))
        (conclude cntxt identity darth-maul tally 900))

(rule11a (same cntxt identity darth-maul)
         (conclude cntxt title "Shadow Collective Leader" tally 1000))

; 12. Han Solo
(rule12 ($and (notsame cntxt force-sensitive yes)
              (same cntxt affiliation rebellion)
              (same cntxt weapon blaster)
              (notsame cntxt has-armor yes))
        (conclude cntxt identity han-solo tally 850))

(rule12a (same cntxt identity han-solo)
         (conclude cntxt title "Captain of the Millennium Falcon" tally 1000))

)