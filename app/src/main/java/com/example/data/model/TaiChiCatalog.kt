package com.example.data.model

object TaiChiCatalog {

    val initialMasterGreeting: String
        get() = initialMasterGreeting(AppLanguage.GERMAN)

    fun initialMasterGreeting(language: AppLanguage): String = when (language) {
        AppLanguage.GERMAN -> """
            Herzlich willkommen in deinem ruhigen Übungsraum! Schön, dass du dir Zeit für dich nimmst.

            In den nächsten **30 Tagen** führe ich dich mit täglichen Einheiten von 10 bis 15 Minuten Schritt für Schritt in die fließende Kunst des Tai Chi ein – ruhig, gelenkfreundlich und ganz ohne Leistungsdruck.

            **Hauptmenü – Womit möchtest du beginnen?**
            1. **Stil-Auswahl:**
               • *Yang-Stil / Suhl-Form* (Sanft, fließend, ideal für Einsteiger & Entspannung – Standard)
               • *Chen-Stil* (Dynamischer, mit tieferen Ständen und Spiralbewegungen)
               • *Qigong-Fokus* (Reine Atem- und Standübungen für Energiefluss)
            2. **30-Tage-Challenge starten / fortsetzen:** Wähle einen Tag von **Tag 1 bis Tag 30**.
            3. **Schnell-Übung (5 Minuten):** Eine kurze Routine für zwischendurch (z. B. Nacken/Schultern oder Erdung).
            4. **Glossar & Grundlagen:** Erklärungen zu *Qi*, *Dantian*, *Wuji-Stand* oder *Wolkenhände*.

            Schreibe mir einfach deinen Wunsch (z. B. *„Tag 1“*, *„Chen-Stil“*, *„5-Minuten Nackenübung“* oder *„Was ist Dantian?“*) oder nutze die Schaltflächen unten.
        """.trimIndent()

        AppLanguage.GREEK -> """
            Καλώς ήρθες στον ήρεμο χώρο εξάσκησής σου! Χαίρομαι που αφιερώνεις αυτόν τον χρόνο στον εαυτό σου.

            Τις επόμενες **30 ημέρες** θα σε καθοδηγήσω βήμα-βήμα στη ρευστή τέχνη του Tai Chi με καθημερινές συνεδρίες 10 έως 15 λεπτών – ήρεμα, φιλικά προς τις αρθρώσεις και χωρίς καμία πίεση.

            **Κύριο Μενού – Από πού θέλεις να ξεκινήσεις;**
            1. **Επιλογή Στυλ:**
               • *Στυλ Yang / Φόρμα Suhl* (Απαλό, ρευστό, ιδανικό για αρχάριους & χαλάρωση – Προεπιλογή)
               • *Στυλ Chen* (Πιο δυναμικό, με βαθύτερες στάσεις και σπειροειδείς κινήσεις)
               • *Εστίαση Qigong* (Καθαρές ασκήσεις αναπνοής και στάσης για ροή ενέργειας)
            2. **Πρόκληση 30 Ημερών:** Επίλεξε οποιαδήποτε ημέρα από **Ημέρα 1 έως Ημέρα 30**.
            3. **Γρήγορη Άσκηση (5 λεπτά):** Σύντομη ρουτίνα για ένα διάλειμμα (π.χ. αυχένας/ώμοι ή γείωση).
            4. **Γλωσσάρι & Βασικές Αρχές:** Εξηγήσεις για *Qi*, *Dantian*, *Στάση Wuji* ή *Χέρια Σύννεφα*.

            Γράψε μου απλώς τι επιθυμείς (π.χ. *«Ημέρα 1»*, *«Στυλ Chen»*, *«Άσκηση αυχένα 5 λεπτών»* ή *«Τι είναι το Dantian;»*) ή χρησιμοποίησε τις γρήγορες επιλογές παρακάτω.
        """.trimIndent()

        AppLanguage.ENGLISH -> """
            Welcome to your peaceful practice space! It is wonderful that you are taking this time for yourself.

            Over the next **30 days**, I will guide you step by step through the flowing art of Tai Chi with daily 10-to-15-minute sessions — calm, joint-friendly, and completely free of pressure.

            **Main Menu – Where would you like to begin?**
            1. **Choose Your Style:**
               • *Yang Style / Suhl Form* (Gentle, flowing, ideal for beginners & relaxation – Default)
               • *Chen Style* (More dynamic, with deeper stances and spiraling movements)
               • *Qigong Focus* (Pure breathing and standing exercises for smooth energy flow)
            2. **Start / Continue 30-Day Challenge:** Pick any day from **Day 1 to Day 30**.
            3. **Quick Routine (5 Minutes):** A short reset anytime (e.g. neck & shoulders or grounding).
            4. **Glossary & Fundamentals:** Clear explanations of *Qi*, *Dantian*, *Wuji Stance*, or *Wave Hands Like Clouds*.

            Simply type your request (e.g. *"Day 1"*, *"Chen Style"*, *"5-minute neck routine"*, or *"What is Dantian?"*) or tap one of the quick buttons below.
        """.trimIndent()
    }

    val dayFocusTopics: List<String> = listOf(
        "Die Wurzel finden – Wuji-Stand & Bauchatmung",
        "Himmel und Erde verbinden – Das Öffnen der Form",
        "Sanftes Sinken – Gewicht sicher verlagern",
        "Den Ball halten – Geschmeidige Schultern & Ellbogen",
        "Die Mähne des Wildpferds teilen (Links)",
        "Die Mähne des Wildpferds teilen (Rechts & Fluss)",
        "Der weiße Kranich breitet seine Flügel aus",
        "Knie streifen und sanft nach vorn schieben",
        "Auf der Laute spielen – Balance im leeren Schritt",
        "Affen vertreiben – Fließendes Rückwärtsgehen",
        "Den Spatzenschwanz fassen – Abwehr (Peng)",
        "Den Spatzenschwanz fassen – Zurückrollen (Lü)",
        "Den Spatzenschwanz fassen – Drücken & Stoßen (Ji & An)",
        "Die einfache Peitsche – Weite und Fokus",
        "Wolkenhände (Yun Shou) – Teil 1: Taille als Zentrum",
        "Wolkenhände (Yun Shou) – Teil 2: Kontinuierlicher Fluss",
        "Hohes Streicheln des Pferdes – Öffnung des Brustkorbs",
        "Rechter Fersentritt – Stabilität auf einem Bein",
        "Linker Fersentritt – Innere Ruhe in der Balance",
        "Die Nadel auf dem Meeresgrund – Tiefes Sinken",
        "Fächer durch den Rücken – Geschmeidige Wirbelsäule",
        "Wenden und sanfter Rückenschlag",
        "Parieren, Blocken und ruhiger Fauststoß",
        "Wie versiegelt – Scheinbares Schließen",
        "Der goldene Hahn steht auf einem Bein",
        "Weberschiffchen – Diagonale Raumorientierung",
        "Den Mond vom Meeresgrund heben",
        "Der Lotus-Schwung – Weicher Übergang",
        "Hände kreuzen – Harmonie von Yin und Yang",
        "Die vollständige Abschlussform – Zurück in die Stille"
    )

    private val dayFocusTopicsEl: List<String> = listOf(
        "Βρίσκοντας τις ρίζες – Στάση Wuji & κοιλιακή αναπνοή",
        "Ένωση Ουρανού και Γης – Το Άνοιγμα της Φόρμας",
        "Απαλή βύθιση – Ασφαλής μεταφορά βάρους",
        "Κρατώντας τη σφαίρα – Χαλαροί ώμοι & αγκώνες",
        "Χωρίζοντας τη χαίτη του άγριου αλόγου (Αριστερά)",
        "Χωρίζοντας τη χαίτη του άγριου αλόγου (Δεξιά & Ροή)",
        "Ο λευκός γερανός ανοίγει τα φτερά του",
        "Χάιδεμα του γόνατος και απαλή ώθηση μπροστά",
        "Παίζοντας το λαούτο – Ισορροπία στο κενό βήμα",
        "Απομακρύνοντας τη μαϊμού – Ρευστό βάδισμα προς τα πίσω",
        "Πιάνοντας την ουρά του σπουργιτιού – Απόκρουση (Peng)",
        "Πιάνοντας την ουρά του σπουργιτιού – Κύλιση πίσω (Lü)",
        "Πιάνοντας την ουρά του σπουργιτιού – Πίεση & Ώθηση (Ji & An)",
        "Το μονό μαστίγιο – Ανοιχτός χώρος και εστίαση",
        "Χέρια Σύννεφα (Yun Shou) – Μέρος 1: Η μέση ως κέντρο",
        "Χέρια Σύννεφα (Yun Shou) – Μέρος 2: Συνεχής ροή",
        "Ψηλό χάιδεμα του αλόγου – Άνοιγμα θώρακα",
        "Δεξί λάκτισμα φτέρνας – Σταθερότητα στο ένα πόδι",
        "Αριστερό λάκτισμα φτέρνας – Εσωτερική ηρεμία στην ισορροπία",
        "Η βελόνα στον βυθό της θάλασσας – Βαθιά βύθιση",
        "Βεντάλια στην πλάτη – Ευλύγιστη σπονδυλική στήλη",
        "Στροφή και απαλό χτύπημα πίσω",
        "Απόκρουση, μπλοκάρισμα και ήρεμη γροθιά",
        "Φαινομενικό κλείσιμο – Ηρεμία στην πηγή",
        "Ο χρυσός πετεινός στέκεται στο ένα πόδι",
        "Η σαΐτα του αργαλειού – Διαγώνια κατεύθυνση στον χώρο",
        "Ανασηκώνοντας το φεγγάρι από τον βυθό",
        "Η κίνηση του λωτού – Απαλή μετάβαση",
        "Σταύρωμα χεριών – Αρμονία Γιν και Γιανγκ",
        "Η ολοκληρωμένη φόρμα – Επιστροφή στη σιωπή"
    )

    private val dayFocusTopicsEn: List<String> = listOf(
        "Finding Your Root – Wuji Stance & Belly Breathing",
        "Connecting Heaven and Earth – Opening the Form",
        "Gentle Sinking – Shifting Weight with Ease",
        "Holding the Ball – Soft Shoulders & Elbows",
        "Parting the Wild Horse's Mane (Left)",
        "Parting the Wild Horse's Mane (Right & Flow)",
        "White Crane Spreads Its Wings",
        "Brush Knee and Gently Push Forward",
        "Playing the Lute – Balance in the Empty Step",
        "Repulse Monkey – Flowing Backward Steps",
        "Grasp the Sparrow's Tail – Ward Off (Peng)",
        "Grasp the Sparrow's Tail – Roll Back (Lü)",
        "Grasp the Sparrow's Tail – Press & Push (Ji & An)",
        "Single Whip – Openness and Calm Focus",
        "Wave Hands Like Clouds (Yun Shou) – Part 1: Waist Center",
        "Wave Hands Like Clouds (Yun Shou) – Part 2: Continuous Flow",
        "High Pat on Horse – Opening the Chest",
        "Right Heel Kick – Stability on One Leg",
        "Left Heel Kick – Inner Calm in Balance",
        "Needle at Sea Bottom – Deep Grounded Sinking",
        "Fan Through the Back – Supple Spine",
        "Turn Body and Gentle Backfist",
        "Deflect, Parry, and Calm Punch",
        "Apparent Closing – Sealed with Quiet Strength",
        "Golden Rooster Stands on One Leg",
        "Fair Lady Works at Shuttles – Diagonal Space",
        "Lifting the Moon from the Sea Bottom",
        "Lotus Sweep – Soft Circular Transition",
        "Cross Hands – Harmony of Yin and Yang",
        "Complete Closing Form – Returning to Stillness"
    )

    fun dayFocusTopics(language: AppLanguage): List<String> = when (language) {
        AppLanguage.GERMAN -> dayFocusTopics
        AppLanguage.GREEK -> dayFocusTopicsEl
        AppLanguage.ENGLISH -> dayFocusTopicsEn
    }

    fun dayFocusTopic(day: Int, language: AppLanguage): String {
        val list = dayFocusTopics(language)
        return list.getOrElse(day.coerceIn(1, 30) - 1) {
            language.pick("Achtsamer Fluss", "Ενσυνείδητη ροή", "Mindful Flow")
        }
    }

    val quickRoutines: List<QuickRoutineOption>
        get() = quickRoutines(AppLanguage.GERMAN)

    fun quickRoutines(language: AppLanguage): List<QuickRoutineOption> = when (language) {
        AppLanguage.GERMAN -> listOf(
            QuickRoutineOption(
                id = "quick_neck_shoulders",
                title = "Nacken & Schultern lösen",
                subtitle = "5 Min. · Sanftes Loslassen nach dem Sitzen",
                focusPrompt = "Erstelle eine ruhige 5-Minuten-Schnell-Übung zum Lösen von Nacken und Schultern (Seidenhaspeln für Schultern, sanftes Kopfneigen im Atemrhythmus, Arme fallen lassen).",
                durationMinutes = 5
            ),
            QuickRoutineOption(
                id = "quick_grounding_breath",
                title = "Erdung & ruhiger Atem",
                subtitle = "5 Min. · Im Sturm geerdet bleiben",
                focusPrompt = "Erstelle eine ruhige 5-Minuten-Schnell-Übung für Erdung und tiefe Bauchatmung im Wuji-Stand und Dantian-Atmung.",
                durationMinutes = 5
            ),
            QuickRoutineOption(
                id = "quick_spine_flow",
                title = "Wirbelsäule wecken",
                subtitle = "5 Min. · Welle der Entspannung",
                focusPrompt = "Erstelle eine sanfte 5-Minuten-Schnell-Übung für eine bewegliche, entspannte Wirbelsäule mit Klopfen am Tor des Lebens und sanftem Drehen aus der Taille.",
                durationMinutes = 5
            )
        )

        AppLanguage.GREEK -> listOf(
            QuickRoutineOption(
                id = "quick_neck_shoulders",
                title = "Χαλάρωση αυχένα & ώμων",
                subtitle = "5 λεπτά · Απαλή αποφόρτιση μετά το καθισιό",
                focusPrompt = "Δημιούργησε μια ήρεμη 5λεπτη άσκηση για χαλάρωση αυχένα και ώμων με αργές κυκλικές κινήσεις στον ρυθμό της αναπνοής.",
                durationMinutes = 5
            ),
            QuickRoutineOption(
                id = "quick_grounding_breath",
                title = "Γείωση & ήρεμη αναπνοή",
                subtitle = "5 λεπτά · Σταθερότητα μέσα στην ημέρα",
                focusPrompt = "Δημιούργησε μια ήρεμη 5λεπτη άσκηση γείωσης και βαθιάς κοιλιακής αναπνοής σε στάση Wuji και εστίαση στο Dantian.",
                durationMinutes = 5
            ),
            QuickRoutineOption(
                id = "quick_spine_flow",
                title = "Αφύπνιση σπονδυλικής στήλης",
                subtitle = "5 λεπτά · Κύμα χαλάρωσης",
                focusPrompt = "Δημιούργησε μια απαλή 5λεπτη άσκηση για ευλύγιστη, χαλαρή σπονδυλική στήλη με ήπιες στροφές από τη μέση.",
                durationMinutes = 5
            )
        )

        AppLanguage.ENGLISH -> listOf(
            QuickRoutineOption(
                id = "quick_neck_shoulders",
                title = "Release Neck & Shoulders",
                subtitle = "5 min · Gentle relief after sitting",
                focusPrompt = "Create a calm 5-minute quick routine to release tension in the neck and shoulders using gentle silk-reeling shoulder rolls and breath-paced head tilts.",
                durationMinutes = 5
            ),
            QuickRoutineOption(
                id = "quick_grounding_breath",
                title = "Grounding & Calm Breath",
                subtitle = "5 min · Stay rooted amid a busy day",
                focusPrompt = "Create a calm 5-minute quick routine for grounding and deep belly breathing in Wuji stance with Dantian focus.",
                durationMinutes = 5
            ),
            QuickRoutineOption(
                id = "quick_spine_flow",
                title = "Awaken the Spine",
                subtitle = "5 min · Wave of relaxation",
                focusPrompt = "Create a gentle 5-minute quick routine for a supple, relaxed spine with knocking on the door of life and soft waist rotations.",
                durationMinutes = 5
            )
        )
    }

    val glossaryTerms: List<GlossaryTerm>
        get() = glossaryTerms(AppLanguage.GERMAN)

    fun glossaryTerms(language: AppLanguage): List<GlossaryTerm> = when (language) {
        AppLanguage.GERMAN -> listOf(
            GlossaryTerm(
                id = "qi",
                title = "Qi (Lebensenergie)",
                pinyinOrTag = "气 · Energiefluss",
                shortSummary = "Die feine, fließende Vitalkraft, die durch Atmung und entspannte Bewegung gestärkt wird.",
                detailedExplanation = "Im Tai Chi und Qigong beschreibt Qi die natürliche Lebensenergie im Körper. Wenn Muskelspannung nachlässt (Song) und der Atem ruhig bis in den Bauch fließt, kann sich das Qi wie warmes Wasser frei und gleichmäßig verteilen – oft spürbar als angenehme Wärme oder leichtes Kribbeln in den Händen."
            ),
            GlossaryTerm(
                id = "dantian",
                title = "Dantian (Energiezentrum)",
                pinyinOrTag = "丹田 · Unteres Zentrum",
                shortSummary = "Unser Schwerpunkt etwa drei Fingerbreit unterhalb des Nabels tief im Bauchraum.",
                detailedExplanation = "Das untere Dantian ist das körperliche und energetische Gleichgewichtszentrum. Jede Tai-Chi-Bewegung entspringt hier: Nicht die Arme alleine bewegen sich, sondern die sanfte Drehung aus der Mitte führt Hände und Schritte wie eine ruhige Meereswelle."
            ),
            GlossaryTerm(
                id = "wuji",
                title = "Wuji-Stand (Stand der Leere)",
                pinyinOrTag = "无极桩 · Grundhaltung",
                shortSummary = "Aufrechter, schulterbreiter Stand mit weichen Knien – der Anfang und das Ende jeder Form.",
                detailedExplanation = "Die Füße stehen parallel und hüft- bis schulterbreit, die Knie bleiben leicht durchlässig (nie durchgedrückt), das Steißbein sinkt sanft nach unten und der Scheitel strebt wie an einem feinen Seidenfaden nach oben. Aus dieser stillen Neutralität entsteht jede Bewegung."
            ),
            GlossaryTerm(
                id = "wolkenhaende",
                title = "Wolkenhände (Yun Shou)",
                pinyinOrTag = "云手 · Klassische Bewegung",
                shortSummary = "Kreisende, abwechslungsreiche Armbewegungen im Einklang mit dem Gewichtsfluss.",
                detailedExplanation = "Während das Gewicht langsam von einem Bein auf das andere fließt, ziehen die Hände abwechselnd weite, weiche Kreise vor dem Körper – wie Wolken, die ruhig über einen Bergsee ziehen. Schultern und Ellbogen bleiben dabei schwer und entspannt."
            ),
            GlossaryTerm(
                id = "song",
                title = "Song (Entspanntes Lösen)",
                pinyinOrTag = "松 · Qualitätsprinzip",
                shortSummary = "Wache, aufrechte Lockerheit ohne Zusammensacken und ohne unnötige Muskelspannung.",
                detailedExplanation = "Song bedeutet nicht Schlaffheit, sondern das bewusste Loslassen überflüssiger Anspannung in Schultern, Nacken, Hüften und Gedanken. Nur wenn der Körper weich und durchlässig ist, entsteht echte innere Stabilität."
            ),
            GlossaryTerm(
                id = "yin_yang",
                title = "Yin & Yang (Fülle und Leere)",
                pinyinOrTag = "阴阳 · Gleichgewicht",
                shortSummary = "Der ständige, fließende Wechsel zwischen Belastung (Yang) und Entlastung (Yin).",
                detailedExplanation = "Steht dein Gewicht auf dem linken Bein, ist es voll (Yang) und das rechte Bein ist leer und leicht (Yin). Dieser klare Wechsel verleiht deinen Schritten Sicherheit, Leichtigkeit und schützt die Kniegelenke."
            )
        )

        AppLanguage.GREEK -> listOf(
            GlossaryTerm(
                id = "qi",
                title = "Qi (Ζωτική Ενέργεια)",
                pinyinOrTag = "气 · Ροή ενέργειας",
                shortSummary = "Η λεπτή, ρευστή ζωτική δύναμη που ενισχύεται με την αναπνοή και τη χαλαρή κίνηση.",
                detailedExplanation = "Στο Tai Chi και το Qigong το Qi περιγράφει τη φυσική ζωτική ενέργεια του σώματος. Όταν υποχωρεί η μυϊκή ένταση (Song) και η αναπνοή ρέει ήρεμα ως την κοιλιά, το Qi κυκλοφορεί ελεύθερα σαν ζεστό νερό – συχνά αισθητό ως ευχάριστη ζεστασιά στα χέρια."
            ),
            GlossaryTerm(
                id = "dantian",
                title = "Dantian (Κέντρο Ενέργειας)",
                pinyinOrTag = "丹田 · Κάτω κέντρο",
                shortSummary = "Το κέντρο βάρους μας περίπου τρία δάχτυλα κάτω από τον αφαλό, βαθιά στην κοιλιά.",
                detailedExplanation = "Το κάτω Dantian είναι το σωματικό και ενεργειακό κέντρο ισορροπίας. Κάθε κίνηση του Tai Chi γεννιέται εδώ: δεν κινούνται απλώς τα χέρια, αλλά η απαλή στροφή από το κέντρο οδηγεί χέρια και βήματα σαν ήρεμο κύμα."
            ),
            GlossaryTerm(
                id = "wuji",
                title = "Στάση Wuji (Στάση της Κενότητας)",
                pinyinOrTag = "无极桩 · Βασική στάση",
                shortSummary = "Όρθια στάση στο άνοιγμα των ώμων με μαλακά γόνατα – η αρχή και το τέλος κάθε φόρμας.",
                detailedExplanation = "Τα πέλματα πατούν παράλληλα στο πλάτος των ώμων, τα γόνατα παραμένουν ελαφρώς λυγισμένα, ο κόκκυγας βυθίζεται απαλά και η κορυφή του κεφαλιού ανυψώνεται σαν από μεταξωτό νήμα. Από αυτή τη γαλήνια ουδετερότητα γεννιέται κάθε κίνηση."
            ),
            GlossaryTerm(
                id = "wolkenhaende",
                title = "Χέρια Σύννεφα (Yun Shou)",
                pinyinOrTag = "云手 · Κλασική κίνηση",
                shortSummary = "Κυκλικές, εναλλασσόμενες κινήσεις των χεριών σε αρμονία με τη μεταφορά βάρους.",
                detailedExplanation = "Καθώς το βάρος ρέει αργά από το ένα πόδι στο άλλο, τα χέρια διαγράφουν απαλούς, ανοιχτούς κύκλους μπροστά από το σώμα – σαν σύννεφα που περνούν ήρεμα πάνω από μια ορεινή λίμνη."
            ),
            GlossaryTerm(
                id = "song",
                title = "Song (Ενσυνείδητη Χαλάρωση)",
                pinyinOrTag = "松 · Βασική αρχή",
                shortSummary = "Ξύπνια, όρθια χαλαρότητα χωρίς κατάρρευση και χωρίς περιττή μυϊκή ένταση.",
                detailedExplanation = "Το Song δεν σημαίνει ατονία, αλλά τη συνειδητή απελευθέρωση της περιττής έντασης από ώμους, αυχένα, γοφούς και σκέψεις. Μόνο όταν το σώμα είναι μαλακό και διαπερατό γεννιέται πραγματική εσωτερική σταθερότητα."
            ),
            GlossaryTerm(
                id = "yin_yang",
                title = "Γιν & Γιανγκ (Γεμάτο και Κενό)",
                pinyinOrTag = "阴阳 · Ισορροπία",
                shortSummary = "Η συνεχής, ρευστή εναλλαγή ανάμεσα στη φόρτιση (Γιανγκ) και την αποφόρτιση (Γιν).",
                detailedExplanation = "Όταν το βάρος σου στηρίζεται στο αριστερό πόδι, αυτό είναι γεμάτο (Γιανγκ) και το δεξί είναι κενό και ελαφρύ (Γιν). Αυτή η καθαρή εναλλαγή χαρίζει σταθερότητα στα βήματα και προστατεύει τα γόνατα."
            )
        )

        AppLanguage.ENGLISH -> listOf(
            GlossaryTerm(
                id = "qi",
                title = "Qi (Vital Energy)",
                pinyinOrTag = "气 · Energy Flow",
                shortSummary = "The subtle, flowing life force nourished through calm breath and relaxed movement.",
                detailedExplanation = "In Tai Chi and Qigong, Qi describes the body's natural vital energy. When excess muscular tension melts away (Song) and breathing settles deep into the belly, Qi circulates smoothly like warm water — often felt as gentle warmth or tingling in the palms."
            ),
            GlossaryTerm(
                id = "dantian",
                title = "Dantian (Energy Center)",
                pinyinOrTag = "丹田 · Lower Center",
                shortSummary = "Your physical center of gravity roughly three finger-widths below the navel.",
                detailedExplanation = "The lower Dantian is your physical and energetic hub of balance. Every Tai Chi movement originates here: rather than moving the arms in isolation, a gentle turn from the center guides hands and steps like a calm ocean wave."
            ),
            GlossaryTerm(
                id = "wuji",
                title = "Wuji Stance (Empty Stance)",
                pinyinOrTag = "无极桩 · Foundation",
                shortSummary = "Upright, shoulder-width stance with soft knees — the beginning and closing of every form.",
                detailedExplanation = "Feet rest parallel at hip-to-shoulder width, knees stay slightly unlocked, the tailbone softens downward, and the crown rises as if suspended by a fine silk thread. Every movement emerges from this quiet neutrality."
            ),
            GlossaryTerm(
                id = "wolkenhaende",
                title = "Wave Hands Like Clouds (Yun Shou)",
                pinyinOrTag = "云手 · Classic Movement",
                shortSummary = "Circular, alternating arm arcs moving in harmony with weight shifting.",
                detailedExplanation = "As weight glides slowly from one foot to the other, the hands trace wide, soft circles in front of the torso — like clouds drifting peacefully across a mountain lake, with shoulders and elbows heavy and relaxed."
            ),
            GlossaryTerm(
                id = "song",
                title = "Song (Relaxed Release)",
                pinyinOrTag = "松 · Core Principle",
                shortSummary = "Awake, upright softness without collapsing and without unnecessary tension.",
                detailedExplanation = "Song never means limpness; it is the mindful release of unneeded tension in shoulders, neck, hips, and thoughts. True inner stability appears only when the body becomes soft and open."
            ),
            GlossaryTerm(
                id = "yin_yang",
                title = "Yin & Yang (Full and Empty)",
                pinyinOrTag = "阴阳 · Balance",
                shortSummary = "The continuous, flowing interplay between substantial weight (Yang) and lightness (Yin).",
                detailedExplanation = "When your weight rests on the left leg, it is substantial (Yang) while the right leg becomes empty and light (Yin). This clear distinction makes every step secure, fluid, and kind to the knees."
            )
        )
    }

    val dailyAffirmations: List<DailyAffirmation> = listOf(
        DailyAffirmation("Tag 1", "Erdung & Anfang", "Wie ein junger Bambus finde ich heute meine ruhigen Wurzeln und wachse gelassen in den Tag.", "Einatmen: Ankommen · Ausatmen: Schultern senken"),
        DailyAffirmation("Tag 2", "Weite & Verbindung", "Ich trage Weite in meinem Brustkorb und lasse Himmel und Erde sanft in mir zusammenfließen.", "Einatmen: Öffnen · Ausatmen: Weich werden"),
        DailyAffirmation("Tag 3", "Sanftes Sinken", "Ich muss nichts erzwingen – wenn ich loslasse, trägt mich der Boden mit stiller Kraft.", "Einatmen: Wachsen · Ausatmen: Tiefer sinken"),
        DailyAffirmation("Tag 4", "Geschmeidigkeit", "Meine Schultern dürfen leicht werden; jede Bewegung fließt weich aus meiner Mitte.", "Einatmen: Raum schaffen · Ausatmen: Spannung abgeben"),
        DailyAffirmation("Tag 5", "Ruhige Präsenz", "Mit jedem langsamen Schritt schenke ich meinem Geist Klarheit und meinem Körper Vertrauen.", "Einatmen: Kraft sammeln · Ausatmen: Sanft teilen"),
        DailyAffirmation("Tag 6", "Fließender Übergang", "Wo eine Bewegung endet, beginnt die nächste schon leise – alles darf heute im Fluss bleiben.", "Einatmen: Übergang spüren · Ausatmen: Weiterfließen"),
        DailyAffirmation("Tag 7", "Leichtigkeit", "Wie der weiße Kranich breite ich meine Flügel ruhig aus und finde mühelose Balance.", "Einatmen: Weite spüren · Ausatmen: Ruhen"),
        DailyAffirmation("Tag 8", "Klarer Fokus", "Mein Blick ist sanft, mein Stand ist stabil – ich begegne diesem Tag mit ruhiger Entschlossenheit.", "Einatmen: Fokus sammeln · Ausatmen: Nach vorn fließen"),
        DailyAffirmation("Tag 9", "Leere & Fülle", "In der Stille zwischen zwei Atemzügen liegt meine größte innere Ruhe.", "Einatmen: Leichtigkeit · Ausatmen: Erdung"),
        DailyAffirmation("Tag 10", "Gelassenes Zurücktreten", "Ich darf einen Schritt zurücktreten, um wieder ganz bei mir selbst anzukommen.", "Einatmen: Mitte halten · Ausatmen: Ballast abgeben"),
        DailyAffirmation("Tag 11", "Sanfte Stärke", "Wahre Kraft ist nicht hart – wie Wasser umfließt sie Hindernisse mit Geduld.", "Einatmen: Dantian füllen · Ausatmen: Sanft stützen"),
        DailyAffirmation("Tag 12", "Nachgeben & Wandeln", "Indem ich weich bleibe, bewahre ich meine Mitte selbst in bewegten Momenten.", "Einatmen: Annehmen · Ausatmen: Loslassen"),
        DailyAffirmation("Tag 13", "Tiefe der Mitte", "Jede Welle meiner Hände entspringt der Ruhe meines Bauches.", "Einatmen: Sammeln · Ausatmen: Ausstrahlen"),
        DailyAffirmation("Tag 14", "Offener Horizont", "Ich öffne meinen Raum mit Achtsamkeit und spüre, wie viel Platz in diesem Augenblick ist.", "Einatmen: Aufrichten · Ausatmen: Ausdehnen"),
        DailyAffirmation("Tag 15", "Wolkenziehen", "Gedanken ziehen wie Wolken vorüber; ich bleibe der stille, weite Himmel dahinter.", "Einatmen: Drehen · Ausatmen: Sanft gleiten"),
        DailyAffirmation("Tag 16", "Ununterbrochener Fluss", "Mein Atem und meine Bewegung tanzen heute im selben ruhigen Takt.", "Einatmen: Heben · Ausatmen: Sinken"),
        DailyAffirmation("Tag 17", "Herzöffnung", "Mit freundlicher Geduld mir selbst gegenüber wird jede Übung zu einem Geschenk.", "Einatmen: Herzraum weiten · Ausatmen: Lächeln"),
        DailyAffirmation("Tag 18", "Stabilität auf einem Bein", "Auch wenn sich vieles bewegt, ruht mein Gleichgewicht tief in meiner eigenen Achse.", "Einatmen: Aufrichten · Ausatmen: Wurzeln schlagen"),
        DailyAffirmation("Tag 19", "Mut zur Langsamkeit", "Langsamkeit ist keine Schwäche, sondern die Kunst, jeden Moment wirklich zu erleben.", "Einatmen: Verlangsamen · Ausatmen: Verfeinern"),
        DailyAffirmation("Tag 20", "Tiefe Gelassenheit", "Ich sinke ruhig nach unten und vertraue darauf, dass ich danach wieder mühelos aufsteige.", "Einatmen: Lösen · Ausatmen: Tief sinken"),
        DailyAffirmation("Tag 21", "Lebendige Wirbelsäule", "Mein Rücken ist geschmeidig und aufrecht zugleich – eine ruhige Brücke zwischen Himmel und Erde.", "Einatmen: Strecken · Ausatmen: Öffnen"),
        DailyAffirmation("Tag 22", "Achtsame Wendung", "Wenn ich meine Richtung ändere, nehme ich meine innere Ruhe einfach mit.", "Einatmen: Zentrieren · Ausatmen: Wenden"),
        DailyAffirmation("Tag 23", "Klare Präsenz", "Ich bündle meine Energie ruhig und zielgerichtet, ohne Hektik und ohne Druck.", "Einatmen: Sammeln · Ausatmen: Klar fließen"),
        DailyAffirmation("Tag 24", "Innerer Frieden", "Nichts fehlt in diesem Augenblick – mein Atem genügt, um ganz anzukommen.", "Einatmen: Fülle · Ausatmen: Stille"),
        DailyAffirmation("Tag 25", "Würde & Haltung", "Ich stehe aufrecht, leicht und verwurzelt – getragen von meiner eigenen Aufmerksamkeit.", "Einatmen: Aufsteigen · Ausatmen: Stabil bleiben"),
        DailyAffirmation("Tag 26", "Offenheit im Raum", "Nach jeder Drehung finde ich mühelos in mein Gleichgewicht zurück.", "Einatmen: Orientieren · Ausatmen: Weich öffnen"),
        DailyAffirmation("Tag 27", "Stilles Licht", "Wie sich der Mond im ruhigen Wasser spiegelt, zeigt sich Klarheit, wenn ich still werde.", "Einatmen: Heben · Ausatmen: Klären"),
        DailyAffirmation("Tag 28", "Anmut im Übergang", "Ich bewege mich rund und freundlich mit meinem Körper, nicht gegen ihn.", "Einatmen: Schwung fühlen · Ausatmen: Abrunden"),
        DailyAffirmation("Tag 29", "Harmonie von Yin & Yang", "Aktivität und Ruhe ergänzen einander in mir wie Einatmen und Ausatmen.", "Einatmen: Yang wecken · Ausatmen: In Yin ruhen"),
        DailyAffirmation("Tag 30", "Vollendung & Neubeginn", "Dreißig Tage der Achtsamkeit tragen mich weiter – die Ruhe des Tai Chi gehört nun zu meinem Alltag.", "Einatmen: Dankbarkeit · Ausatmen: Im Dantian sammeln")
    )

    private val greekAffirmationThemes = listOf(
        "Γείωση & Αρχή", "Άνοιγμα & Σύνδεση", "Απαλή Βύθιση", "Ευλυγισία", "Ήρεμη Παρουσία",
        "Ρευστή Μετάβαση", "Ελαφρότητα", "Καθαρή Εστίαση", "Κενό & Γεμάτο", "Ήρεμο Βήμα Πίσω",
        "Απαλή Δύναμη", "Υποχώρηση & Ροή", "Βάθος του Κέντρου", "Ανοιχτός Ορίζοντας", "Χέρια Σύννεφα",
        "Συνεχής Ροή", "Άνοιγμα Καρδιάς", "Σταθερότητα", "Τέχνη της Αργής Κίνησης", "Βαθιά Γαλήνη",
        "Ζωντανή Πλάτη", "Ενσυνείδητη Στροφή", "Διαύγεια", "Εσωτερική Ειρήνη", "Όρθια Στάση",
        "Άνοιγμα στον Χώρο", "Ήσυχο Φως", "Χάρη στη Μετάβαση", "Αρμονία Γιν & Γιανγκ", "Ολοκλήρωση & Νέα Αρχή"
    )

    private val greekAffirmationQuotes = listOf(
        "Σαν ένα νεαρό μπαμπού, βρίσκω σήμερα τις ήρεμες ρίζες μου και μεγαλώνω γαλήνια.",
        "Ανοίγω χώρο στο στήθος μου και αφήνω Ουρανό και Γη να ενωθούν απαλά μέσα μου.",
        "Δεν χρειάζεται να πιέσω τίποτα — όταν αφήνομαι, το έδαφος με στηρίζει με ήσυχη δύναμη.",
        "Οι ώμοι μου μαλακώνουν και κάθε κίνηση ρέει αβίαστα από το κέντρο μου.",
        "Με κάθε αργό βήμα χαρίζω διαύγεια στον νου και εμπιστοσύνη στο σώμα μου.",
        "Εκεί που τελειώνει μια κίνηση, αρχίζει ήσυχα η επόμενη — όλα παραμένουν σε ροή.",
        "Σαν τον λευκό γερανό, ανοίγω ήρεμα τα φτερά μου και βρίσκω αβίαστη ισορροπία.",
        "Το βλέμμα μου είναι απαλό, η στάση μου σταθερή — συναντώ τη μέρα με ήρεμη σιγουριά.",
        "Στη σιωπή ανάμεσα σε δύο αναπνοές κατοικεί η βαθύτερη εσωτερική μου ηρεμία.",
        "Επιτρέπω στον εαυτό μου ένα βήμα πίσω για να επιστρέψω ολόκληρος στο κέντρο μου.",
        "Η αληθινή δύναμη δεν είναι σκληρή — σαν το νερό, αγκαλιάζει τα εμπόδια με υπομονή.",
        "Μένοντας μαλακός, κρατώ την ισορροπία μου ακόμα και σε στιγμές έντασης.",
        "Κάθε απαλό κύμα των χεριών μου γεννιέται από τη γαλήνη της κοιλιάς μου.",
        "Ανοίγω τον χώρο μου με επίγνωση και νιώθω πόση ευρυχωρία υπάρχει σε αυτή τη στιγμή.",
        "Οι σκέψεις περνούν σαν σύννεφα· εγώ παραμένω ο ήρεμος, ανοιχτός ουρανός πίσω τους.",
        "Η αναπνοή και η κίνησή μου χορεύουν σήμερα στον ίδιο γαλήνιο ρυθμό.",
        "Με καλοσύνη και υπομονή προς τον εαυτό μου, κάθε άσκηση γίνεται δώρο.",
        "Ακόμα κι όταν όλα γύρω κινούνται, η ισορροπία μου αναπαύεται βαθιά στον άξονά μου.",
        "Η αργή κίνηση δεν είναι αδυναμία, αλλά η τέχνη να βιώνεις πραγματικά κάθε στιγμή.",
        "Βυθίζομαι ήρεμα προς τη γη και εμπιστεύομαι πως θα ανυψωθώ ξανά αβίαστα.",
        "Η πλάτη μου είναι ευλύγιστη και όρθια — μια ήρεμη γέφυρα ανάμεσα σε Ουρανό και Γη.",
        "Όταν αλλάζω κατεύθυνση, παίρνω απλώς μαζί μου την εσωτερική μου ηρεμία.",
        "Συγκεντρώνω την ενέργειά μου ήρεμα και καθαρά, χωρίς βιασύνη και χωρίς πίεση.",
        "Τίποτα δεν λείπει από αυτή τη στιγμή — η αναπνοή μου αρκεί για να είμαι παρών.",
        "Στέκομαι όρθιος, ελαφρύς και γειωμένος, στηριγμένος από τη δική μου προσοχή.",
        "Μετά από κάθε στροφή επιστρέφω αβίαστα στο κέντρο της ισορροπίας μου.",
        "Όπως το φεγγάρι καθρεφτίζεται στο ήρεμο νερό, έτσι φανερώνεται η διαύγεια στη σιωπή.",
        "Κινούμαι κυκλικά και φιλικά με το σώμα μου, ποτέ ενάντια σε αυτό.",
        "Η δράση και η ηρεμία συμπληρώνονται μέσα μου όπως η εισπνοή και η εκπνοή.",
        "Τριάντα ημέρες ενσυνειδητότητας με συνοδεύουν — η ηρεμία του Tai Chi ανήκει πλέον στην καθημερινότητά μου."
    )

    private val englishAffirmationThemes = listOf(
        "Grounding & Beginning", "Space & Connection", "Gentle Sinking", "Suppleness", "Calm Presence",
        "Flowing Transition", "Lightness", "Clear Focus", "Empty & Full", "Graceful Yielding",
        "Soft Strength", "Yield & Transform", "Depth of Center", "Open Horizon", "Drifting Clouds",
        "Continuous Flow", "Open Heart", "Rooted Balance", "Art of Slowness", "Deep Serenity",
        "Supple Spine", "Mindful Turning", "Clear Presence", "Inner Peace", "Dignity & Posture",
        "Openness in Space", "Still Light", "Grace in Motion", "Yin & Yang Harmony", "Completion & New Beginning"
    )

    private val englishAffirmationQuotes = listOf(
        "Like young bamboo, I find my calm roots today and grow steadily into the day.",
        "I carry spaciousness in my chest and let Heaven and Earth meet gently within me.",
        "I need not force anything — when I let go, the ground supports me with quiet strength.",
        "My shoulders soften and every movement flows effortlessly from my center.",
        "With each unhurried step, I offer clarity to my mind and trust to my body.",
        "Where one movement finishes, the next softly begins — everything remains in flow.",
        "Like the white crane, I spread my wings calmly and rest in effortless balance.",
        "My gaze is soft, my stance is steady — I meet this day with calm clarity.",
        "In the stillness between two breaths rests my deepest inner peace.",
        "I allow myself a mindful step back so I can arrive fully in myself again.",
        "True strength is never rigid — like water, it flows patiently around every obstacle.",
        "By staying soft, I preserve my center even in busy, moving moments.",
        "Every gentle wave of my hands arises from the quiet calm of my belly.",
        "I open my space with mindfulness and notice how much room lives in this moment.",
        "Thoughts drift past like clouds; I remain the quiet, open sky behind them.",
        "My breath and my movement dance together today in one peaceful rhythm.",
        "With patient kindness toward myself, every practice becomes a gift.",
        "Even when much is shifting around me, my balance rests deeply in my own axis.",
        "Slowness is not weakness; it is the art of truly experiencing every moment.",
        "I sink calmly downward and trust that I will rise again with effortless ease.",
        "My spine is supple and upright — a calm bridge between Heaven and Earth.",
        "Whenever I change direction, I simply carry my inner stillness along with me.",
        "I gather my energy calmly and clearly, without hurry and without pressure.",
        "Nothing is missing in this moment — my breath alone is enough to arrive.",
        "I stand upright, light, and rooted — carried by my own quiet awareness.",
        "After every turn, I return effortlessly to the center of my balance.",
        "Just as the moon reflects in still water, clarity appears when I grow quiet.",
        "I move smoothly and kindly with my body, never against it.",
        "Activity and stillness complete each other within me like inhale and exhale.",
        "Thirty days of mindfulness carry me forward — the calm of Tai Chi now lives in my daily life."
    )

    fun affirmationForDay(
        dayNumber: Int,
        language: AppLanguage = AppLanguage.GERMAN,
    ): DailyAffirmation {
        val safeDay = dayNumber.coerceIn(1, 30)
        val idx = safeDay - 1
        return when (language) {
            AppLanguage.GERMAN -> dailyAffirmations[idx]
            AppLanguage.GREEK -> DailyAffirmation(
                dayLabel = "Ημέρα $safeDay",
                theme = greekAffirmationThemes[idx],
                quote = greekAffirmationQuotes[idx],
                breathAnchor = "Εισπνοή: Ήρεμη ενέργεια · Εκπνοή: Απαλή χαλάρωση"
            )
            AppLanguage.ENGLISH -> DailyAffirmation(
                dayLabel = "Day $safeDay",
                theme = englishAffirmationThemes[idx],
                quote = englishAffirmationQuotes[idx],
                breathAnchor = "Inhale: Gather calm · Exhale: Soften and release"
            )
        }
    }

    fun affirmationForQuickRoutine(
        routine: QuickRoutineOption,
        language: AppLanguage = AppLanguage.GERMAN,
    ): DailyAffirmation = DailyAffirmation(
        dayLabel = language.pick("5-Minuten-Pause", "Διάλειμμα 5 λεπτών", "5-Minute Reset"),
        theme = routine.title,
        quote = language.pick(
            "Schon fünf ruhige Minuten voller Achtsamkeit genügen, um meinen Geist zu klären und neue Leichtigkeit zu spüren.",
            "Μόλις πέντε ήρεμα λεπτά ενσυνειδητότητας αρκούν για να καθαρίσει ο νους και να νιώσω νέα ελαφρότητα.",
            "Even five quiet minutes of mindfulness are enough to clear my mind and invite fresh lightness."
        ),
        breathAnchor = language.pick(
            "Einatmen: Frische aufnehmen · Ausatmen: Anspannung abgeben",
            "Εισπνοή: Φρεσκάδα · Εκπνοή: Απελευθέρωση έντασης",
            "Inhale: Welcome freshness · Exhale: Release tension"
        )
    )
}
