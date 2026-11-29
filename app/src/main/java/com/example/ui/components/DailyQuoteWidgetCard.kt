package com.example.ui.components

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.AppLanguage
import com.example.data.model.LocalAppLanguage
import com.example.data.model.tr
import java.text.SimpleDateFormat
import java.util.Calendar

enum class QuoteCategory(val label: String) {
    TAI_CHI("Tai-Chi"),
    MINDFULNESS("Achtsamkeit"),
    BREATH("Atem & Stille"),
    FLOW("Fluss & Balance");

    fun localizedLabel(language: AppLanguage): String = when (this) {
        TAI_CHI -> language.pick("Tai-Chi", "Τάι Τσι", "Tai Chi")
        MINDFULNESS -> language.pick("Achtsamkeit", "Ενσυνειδητότητα", "Mindfulness")
        BREATH -> language.pick("Atem & Stille", "Αναπνοή & Σιωπή", "Breath & Stillness")
        FLOW -> language.pick("Fluss & Balance", "Ροή & Ισορροπία", "Flow & Balance")
    }
}

data class DailyTaiChiQuote(
    val id: Int,
    val text: String,
    val author: String,
    val category: QuoteCategory,
    val practiceImpulse: String,
)

object DailyWisdomCatalog {
    val quotes: List<DailyTaiChiQuote> = listOf(
        DailyTaiChiQuote(1, "Auch eine Reise von tausend Meilen beginnt mit einem einzigen ruhigen Schritt.", "Laozi · Daodejing", QuoteCategory.TAI_CHI, "Beginne deine heutige Einheit ohne Eile — ein einziger bewusster Atemzug genügt als Anfang."),
        DailyTaiChiQuote(2, "Das Weiche überwindet das Harte, das Sanfte überwindet das Starre.", "Laozi · Daodejing", QuoteCategory.FLOW, "Lass heute Schultern, Kiefer und Hände spürbar weich werden, statt Kraft anzuwenden."),
        DailyTaiChiQuote(3, "In der Bewegung suche die Stille; in der Stille spüre die lebendige Bewegung.", "Tai-Chi-Klassiker", QuoteCategory.TAI_CHI, "Halte am Ende jeder Armbewegung einen halben Atemzug inne und fühle das Nachschwingen."),
        DailyTaiChiQuote(4, "Atme ein und wisse, dass du lebendig bist. Atme aus und lächle diesem Moment zu.", "Thich Nhat Hanh", QuoteCategory.BREATH, "Schenke dir beim nächsten tiefen Ausatmen ein sanftes, entspanntes Lächeln."),
        DailyTaiChiQuote(5, "Stehe wie eine Kiefer, bewege dich wie ein ruhiger Fluss.", "Traditionelle Tai-Chi-Weisheit", QuoteCategory.TAI_CHI, "Spüre deine Fußsohlen tief im Boden verwurzelt, während deine Arme schwerelos fließen."),
        DailyTaiChiQuote(6, "Achtsamkeit bedeutet, dem gegenwärtigen Augenblick ohne Urteil liebevoll zu begegnen.", "Jon Kabat-Zinn", QuoteCategory.MINDFULNESS, "Bewerte deine Haltung heute nicht als perfekt oder unperfekt — nimm sie einfach neugierig wahr."),
        DailyTaiChiQuote(7, "Die Kraft entsteht in den Füßen, wird in den Beinen gelenkt, von der Mitte geformt und in den Händen sichtbar.", "Zhang Sanfeng", QuoteCategory.TAI_CHI, "Leite heute jede Armbewegung sanft aus einer kleinen Drehung deiner Körpermitte ein."),
        DailyTaiChiQuote(8, "Wer langsam geht, spürt jeden Stein des Weges und verliert niemals sein Gleichgewicht.", "Zen-Weisheit", QuoteCategory.FLOW, "Verlangsame deine Gewichtsverlagerung heute um die Hälfte und genieße die Kontrolle."),
        DailyTaiChiQuote(9, "Wenn der Geist zur Ruhe kommt, wird das Wasser des Sees so klar, dass sich der ganze Himmel darin spiegelt.", "Zhuangzi", QuoteCategory.MINDFULNESS, "Lass Gedanken wie Wolken vorbeiziehen und richte deine Aufmerksamkeit sanft zurück auf den Atem."),
        DailyTaiChiQuote(10, "Führe die Bewegung mit deiner Aufmerksamkeit, nicht mit roher Muskelkraft.", "Yang Chengfu", QuoteCategory.TAI_CHI, "Stell dir vor, deine Hände streichen mühelos durch warmes, tragendes Wasser."),
        DailyTaiChiQuote(11, "Der Atem ist die Brücke, die deinen Körper mit der Ruhe deines Geistes verbindet.", "Thich Nhat Hanh", QuoteCategory.BREATH, "Synchronisiere heute jede Hebebewegung mit dem Einatmen und jedes Sinken mit dem Ausatmen."),
        DailyTaiChiQuote(12, "Natur eilt nicht, und doch wird alles vollendet.", "Laozi · Daodejing", QuoteCategory.MINDFULNESS, "Schon wenige ruhige Minuten pro Tag lassen dein Tai-Chi-Gefühl stetig wachsen."),
        DailyTaiChiQuote(13, "Sei im Geist so wach wie eine Katze, im Körper so gelassen wie ein Berg.", "Tai-Chi-Klassiker", QuoteCategory.TAI_CHI, "Richte deinen Scheitel sanft nach oben auf, während dein Schwerpunkt angenehm tief sinkt."),
        DailyTaiChiQuote(14, "Du kannst die Wellen nicht anhalten, aber du kannst lernen, ruhig auf ihnen zu gleiten.", "Jon Kabat-Zinn", QuoteCategory.FLOW, "Nimm innere Unruhe heute als Einladung für drei lange, weiche Ausatemzüge."),
        DailyTaiChiQuote(15, "Im Geist des Anfängers gibt es viele Möglichkeiten; im Geist des Experten nur wenige.", "Shunryu Suzuki", QuoteCategory.MINDFULNESS, "Übe eine vertraute Bewegung heute so staunend, als würdest du sie zum ersten Mal entdecken."),
        DailyTaiChiQuote(16, "Ziehe die Seide gleichmäßig: zu schnell und der Faden reißt, zu zögerlich und er verheddert sich.", "Tai-Chi-Klassiker", QuoteCategory.FLOW, "Achte heute auf fließende Übergänge ohne plötzliche Stopps zwischen den einzelnen Formen."),
        DailyTaiChiQuote(17, "Wenn du deinen Atem beruhigst, beruhigt sich dein Herz; wenn sich dein Herz beruhigt, folgt der ganze Tag.", "Qigong-Weisheit", QuoteCategory.BREATH, "Lege vor der Übung eine Hand auf deinen Unterbauch und spüre drei tiefe, ruhige Atemzüge."),
        DailyTaiChiQuote(18, "Gleichgewicht ist kein starrer Zustand, sondern ein freundliches, fortwährendes Lauschen.", "Achtsamkeits-Impuls", QuoteCategory.FLOW, "Spüre beim Verlagern des Gewichts deutlich, welches Bein gerade voll und welches leer ist."),
        DailyTaiChiQuote(19, "Ein ruhiges Herz in einer bewegten Welt ist die wahre Kunst der inneren Stärke.", "Traditionelle Tai-Chi-Weisheit", QuoteCategory.TAI_CHI, "Nimm das gelassene Gefühl deiner Übung mit in die nächste kleine Alltagssituation."),
        DailyTaiChiQuote(20, "Wohin die Aufmerksamkeit fließt, dorthin folgt sanft deine Lebensenergie.", "Qigong-Prinzip", QuoteCategory.BREATH, "Lenke deine Wahrnehmung heute bewusst in deine Handflächen und spüre Wärme oder Kribbeln."),
        DailyTaiChiQuote(21, "Der beste Zeitpunkt, einen Bambus zu pflanzen, war vor zwanzig Jahren. Der zweitbeste ist heute.", "Chinesisches Sprichwort", QuoteCategory.MINDFULNESS, "Freue dich über jeden einzelnen Tag, an dem du dir bewusst Zeit für dich nimmst."),
        DailyTaiChiQuote(22, "Biege dich wie der Bambus im Wind — so bleibst du elastisch und ungebrochen.", "Zen-Weisheit", QuoteCategory.FLOW, "Halte deine Knie stets minimal gelöst und federnd, niemals starr durchgedrückt."),
        DailyTaiChiQuote(23, "Stille ist nicht die Abwesenheit von Klang, sondern die Klarheit in dir selbst.", "Achtsamkeits-Impuls", QuoteCategory.MINDFULNESS, "Lausche vor dem Start fünf Sekunden lang allen Geräuschen im Raum, ohne sie zu bewerten."),
        DailyTaiChiQuote(24, "Jeder Ausatem ist ein kleines Loslassen; jeder Einatem ein stiller Neubeginn.", "Atem-Weisheit", QuoteCategory.BREATH, "Lass beim Ausatmen ganz bewusst die Anspannung des bisherigen Tages abfließen."),
        DailyTaiChiQuote(25, "Wahre Meisterschaft zeigt sich nicht in großen Gesten, sondern in der Hingabe an einfache Bewegungen.", "Tai-Chi-Weisheit", QuoteCategory.TAI_CHI, "Wähle heute eine einzige Grundbewegung und führe sie dreimal mit voller Präsenz aus."),
        DailyTaiChiQuote(26, "Wenn du gehst, geh einfach. Wenn du stehst, steh einfach. Vor allem: zweifle nicht.", "Yunmen · Zen-Meister", QuoteCategory.MINDFULNESS, "Sei heute für die Dauer deiner Übung ganz bei deinem Körper — alles andere darf warten."),
        DailyTaiChiQuote(27, "Leichtigkeit oben, Verwurzelung unten — so entsteht mühelose Anmut.", "Yang Chengfu", QuoteCategory.TAI_CHI, "Entspanne deinen Nacken, als würde dein Kopf sanft von einem seidenen Faden getragen."),
        DailyTaiChiQuote(28, "Nicht die Geschwindigkeit bringt dich ans Ziel, sondern die Beständigkeit deines sanften Weges.", "Daoistische Weisheit", QuoteCategory.FLOW, "Feiere deine kleine tägliche Routine — Beständigkeit schlägt Perfektion."),
        DailyTaiChiQuote(29, "Im Raum zwischen Einatmen und Ausatmen wohnt eine stille, unverletzliche Ruhe.", "Achtsamkeits-Impuls", QuoteCategory.BREATH, "Nimm heute den kurzen, friedlichen Wendepunkt zwischen Ein- und Ausatmen bewusst wahr."),
        DailyTaiChiQuote(30, "Wer sich selbst im Gleichgewicht hält, schenkt auch der Welt um sich herum Frieden.", "Laozi · Daodejing", QuoteCategory.MINDFULNESS, "Beende deine heutige Übung mit zwei ruhigen Händen auf dem Bauch und einem kurzen Gefühl von Dankbarkeit."),
    )

    private val greekQuotes: List<DailyTaiChiQuote> = listOf(
        DailyTaiChiQuote(1, "Ακόμη και ένα ταξίδι χιλίων μιλίων ξεκινά με ένα μόνο ήρεμο βήμα.", "Λάο Τσε · Τάο Τε Τσινγκ", QuoteCategory.TAI_CHI, "Ξεκίνα τη σημερινή σου πρακτική χωρίς βιασύνη — μία συνειδητή αναπνοή αρκεί για αρχή."),
        DailyTaiChiQuote(2, "Το απαλό νικά το σκληρό και το ευλύγιστο ξεπερνά το άκαμπτο.", "Λάο Τσε · Τάο Τε Τσινγκ", QuoteCategory.FLOW, "Άφησε σήμερα τους ώμους, τη γνάθο και τα χέρια σου να μαλακώσουν αντί να βάλεις δύναμη."),
        DailyTaiChiQuote(3, "Μέσα στην κίνηση αναζήτησε τη σιωπή· μέσα στη σιωπή νιώσε τη ζωντανή κίνηση.", "Κλασικά κείμενα Τάι Τσι", QuoteCategory.TAI_CHI, "Σταμάτα για μισή αναπνοή στο τέλος κάθε κίνησης των χεριών και νιώσε την αίσθηση ροής."),
        DailyTaiChiQuote(4, "Εισπνέω και γνωρίζω πως είμαι ζωντανός. Εκπνέω και χαμογελώ σε αυτή τη στιγμή.", "Θιχ Νατ Χαν", QuoteCategory.BREATH, "Χάρισε στον εαυτό σου ένα απαλό, χαλαρό χαμόγελο στην επόμενη βαθιά εκπνοή."),
        DailyTaiChiQuote(5, "Στάσου σαν πεύκο, κινήσου σαν ήρεμο ποτάμι.", "Παραδοσιακή σοφία Τάι Τσι", QuoteCategory.TAI_CHI, "Νιώσε τα πέλματά σου ριζωμένα στη γη ενώ τα χέρια σου ρέουν ανάλαφρα."),
        DailyTaiChiQuote(6, "Ενσυνειδητότητα σημαίνει να συναντάς την παρούσα στιγμή με καλοσύνη και χωρίς κρίση.", "Τζον Καμπάτ-Ζιν", QuoteCategory.MINDFULNESS, "Μην κρίνεις τη στάση σου σήμερα ως τέλεια ή ατελή — απλώς παρατήρησέ τη με περιέργεια."),
        DailyTaiChiQuote(7, "Η δύναμη γεννιέται στα πέλματα, καθοδηγείται από τα πόδια, διαμορφώνεται στη μέση και εκφράζεται στα χέρια.", "Ζανγκ Σανφένγκ", QuoteCategory.TAI_CHI, "Ξεκίνα σήμερα κάθε κίνηση των χεριών από μια μικρή, απαλή στροφή της μέσης σου."),
        DailyTaiChiQuote(8, "Όποιος περπατά αργά νιώθει κάθε πέτρα του δρόμου και δεν χάνει ποτέ την ισορροπία του.", "Σοφία Ζεν", QuoteCategory.FLOW, "Επιβράδυνε τη μεταφορά βάρους σου κατά το ήμισυ σήμερα και απόλαυσε τον έλεγχο."),
        DailyTaiChiQuote(9, "Όταν ο νους ηρεμεί, το νερό της λίμνης γίνεται τόσο καθαρό που καθρεφτίζει όλο τον ουρανό.", "Τσουάνγκ Τσε", QuoteCategory.MINDFULNESS, "Άφησε τις σκέψεις να περάσουν σαν σύννεφα και φέρε απαλά την προσοχή σου πίσω στην αναπνοή."),
        DailyTaiChiQuote(10, "Οδήγησε την κίνηση με την προσοχή σου, όχι με ωμή μυϊκή δύναμη.", "Γιανγκ Τσενγκφού", QuoteCategory.TAI_CHI, "Φαντάσου πως τα χέρια σου γλιστρούν αβίαστα μέσα σε ζεστό, φιλόξενο νερό."),
        DailyTaiChiQuote(11, "Η αναπνοή είναι η γέφυρα που ενώνει το σώμα σου με την ηρεμία του νου.", "Θιχ Νατ Χαν", QuoteCategory.BREATH, "Συγχρόνισε σήμερα κάθε ανύψωση με την εισπνοή και κάθε κάθοδο με την εκπνοή."),
        DailyTaiChiQuote(12, "Η φύση δεν βιάζεται, κι όμως όλα ολοκληρώνονται.", "Λάο Τσε · Τάο Τε Τσινγκ", QuoteCategory.MINDFULNESS, "Ακόμη και λίγα ήρεμα λεπτά την ημέρα καλλιεργούν σταθερά την αίσθηση του Τάι Τσι."),
        DailyTaiChiQuote(13, "Να είσαι σε εγρήγορση στον νου σαν γάτα και γαλήνιος στο σώμα σαν βουνό.", "Κλασικά κείμενα Τάι Τσι", QuoteCategory.TAI_CHI, "Ανόρθωσε απαλά την κορυφή του κεφαλιού ενώ το κέντρο βάρους σου βυθίζεται άνετα."),
        DailyTaiChiQuote(14, "Δεν μπορείς να σταματήσεις τα κύματα, αλλά μπορείς να μάθεις να γλιστράς ήρεμα πάνω τους.", "Τζον Καμπάτ-Ζιν", QuoteCategory.FLOW, "Δες κάθε εσωτερική ανησυχία σήμερα ως πρόσκληση για τρεις μεγάλες, απαλές εκπνοές."),
        DailyTaiChiQuote(15, "Στον νου του αρχάριου υπάρχουν πολλές δυνατότητες· στον νου του ειδικού μόνο λίγες.", "Σούνριου Σουζούκι", QuoteCategory.MINDFULNESS, "Εξάσκησε μια γνώριμη κίνηση σήμερα με φρέσκο βλέμμα, σαν να την ανακαλύπτεις πρώτη φορά."),
        DailyTaiChiQuote(16, "Τράβα το μετάξι ομοιόμορφα: πολύ γρήγορα και το νήμα κόβεται, πολύ διστακτικά και μπλέκεται.", "Κλασικά κείμενα Τάι Τσι", QuoteCategory.FLOW, "Δώσε σήμερα προσοχή στις ομαλές μεταβάσεις χωρίς απότομα σταματήματα ανάμεσα στις φόρμες."),
        DailyTaiChiQuote(17, "Όταν ηρεμείς την αναπνοή σου, ηρεμεί η καρδιά σου· όταν ηρεμεί η καρδιά, ακολουθεί όλη η μέρα.", "Σοφία Τσιγκόνγκ", QuoteCategory.BREATH, "Πριν ξεκινήσεις, βάλε ένα χέρι στην κάτω κοιλιά και νιώσε τρεις βαθιές, ήρεμες αναπνοές."),
        DailyTaiChiQuote(18, "Η ισορροπία δεν είναι μια άκαμπτη κατάσταση, αλλά μια φιλική, συνεχής ακρόαση.", "Ενσυνειδητότητα", QuoteCategory.FLOW, "Όταν μεταφέρεις το βάρος, νιώσε καθαρά ποιο πόδι είναι γεμάτο και ποιο άδειο."),
        DailyTaiChiQuote(19, "Μια ήρεμη καρδιά σε έναν ανήσυχο κόσμο είναι η αληθινή τέχνη της εσωτερικής δύναμης.", "Παραδοσιακή σοφία Τάι Τσι", QuoteCategory.TAI_CHI, "Κράτησε τη γαλήνια αίσθηση της πρακτικής σου και στην επόμενη καθημερινή στιγμή."),
        DailyTaiChiQuote(20, "Εκεί όπου ρέει η προσοχή σου, εκεί ακολουθεί απαλά και η ζωτική σου ενέργεια.", "Αρχή Τσιγκόνγκ", QuoteCategory.BREATH, "Κατεύθυνε σήμερα την προσοχή σου στις παλάμες και νιώσε ζεστασιά ή ελαφρύ μυρμήγκιασμα."),
        DailyTaiChiQuote(21, "Η καλύτερη στιγμή να φυτέψεις ένα μπαμπού ήταν πριν είκοσι χρόνια. Η δεύτερη καλύτερη είναι σήμερα.", "Κινεζική παροιμία", QuoteCategory.MINDFULNESS, "Χάρηκε για κάθε μέρα που προσφέρεις συνειδητά χρόνο στον εαυτό σου."),
        DailyTaiChiQuote(22, "Λύγισε σαν το μπαμπού στον άνεμο — έτσι μένεις ελαστικός και αλύγιστος.", "Σοφία Ζεν", QuoteCategory.FLOW, "Κράτα τα γόνατά σου πάντα ελαφρώς λυγισμένα και ελαστικά, ποτέ άκαμπτα."),
        DailyTaiChiQuote(23, "Η σιωπή δεν είναι η απουσία ήχου, αλλά η διαύγεια μέσα σου.", "Ενσυνειδητότητα", QuoteCategory.MINDFULNESS, "Πριν ξεκινήσεις, άκουσε για πέντε δευτερόλεπτα όλους τους ήχους γύρω σου χωρίς κρίση."),
        DailyTaiChiQuote(24, "Κάθε εκπνοή είναι ένα μικρό άφημα· κάθε εισπνοή μια σιωπηλή νέα αρχή.", "Σοφία αναπνοής", QuoteCategory.BREATH, "Με κάθε εκπνοή, άφησε συνειδητά να φύγει η ένταση της ημέρας."),
        DailyTaiChiQuote(25, "Η αληθινή δεξιοτεχνία δεν φαίνεται σε μεγάλες κινήσεις, αλλά στην αφοσίωση στις απλές.", "Σοφία Τάι Τσι", QuoteCategory.TAI_CHI, "Διάλεξε σήμερα μία απλή βασική κίνηση και εκτέλεσέ τη τρεις φορές με πλήρη παρουσία."),
        DailyTaiChiQuote(26, "Όταν περπατάς, απλώς περπάτα. Όταν στέκεσαι, απλώς στάσου. Πάνω απ' όλα: μην αμφιβάλλεις.", "Γιουνμέν · Δάσκαλος Ζεν", QuoteCategory.MINDFULNESS, "Μείνε σήμερα ολόκληρος στο σώμα σου κατά τη διάρκεια της πρακτικής — όλα τα άλλα περιμένουν."),
        DailyTaiChiQuote(27, "Ανάλαφρο το πάνω μέρος, ριζωμένο το κάτω — έτσι γεννιέται η αβίαστη χάρη.", "Γιανγκ Τσενγκφού", QuoteCategory.TAI_CHI, "Χαλάρωσε τον αυχένα σου σαν να κρατιέται το κεφάλι σου απαλά από μια μεταξωτή κλωστή."),
        DailyTaiChiQuote(28, "Δεν σε φέρνει η ταχύτητα στον στόχο, αλλά η συνέπεια του απαλού σου δρόμου.", "Ταοϊστική σοφία", QuoteCategory.FLOW, "Γιόρτασε τη μικρή καθημερινή σου ρουτίνα — η συνέπεια νικά την τελειότητα."),
        DailyTaiChiQuote(29, "Στο κενό ανάμεσα στην εισπνοή και την εκπνοή κατοικεί μια ήσυχη, αδιατάρακτη γαλήνη.", "Ενσυνειδητότητα", QuoteCategory.BREATH, "Παρατήρησε σήμερα τη σύντομη, ειρηνική στιγμή μετάβασης ανάμεσα σε εισπνοή και εκπνοή."),
        DailyTaiChiQuote(30, "Όποιος κρατά τον εαυτό του σε ισορροπία, χαρίζει ειρήνη και στον κόσμο γύρω του.", "Λάο Τσε · Τάο Τε Τσινγκ", QuoteCategory.MINDFULNESS, "Ολοκλήρωσε τη σημερινή πρακτική με τα χέρια ήρεμα στην κοιλιά και ένα αίσθημα ευγνωμοσύνης."),
    )

    private val englishQuotes: List<DailyTaiChiQuote> = listOf(
        DailyTaiChiQuote(1, "Even a journey of a thousand miles begins with a single calm step.", "Laozi · Dao De Jing", QuoteCategory.TAI_CHI, "Begin today's session without hurry — a single mindful breath is enough to start."),
        DailyTaiChiQuote(2, "The soft overcomes the hard; the gentle overcomes the rigid.", "Laozi · Dao De Jing", QuoteCategory.FLOW, "Let your shoulders, jaw, and hands soften noticeably today instead of using force."),
        DailyTaiChiQuote(3, "In movement seek stillness; in stillness feel the living movement.", "Tai Chi Classics", QuoteCategory.TAI_CHI, "Pause for half a breath at the end of each arm movement and feel its gentle resonance."),
        DailyTaiChiQuote(4, "Breathe in and know you are alive. Breathe out and smile at this moment.", "Thich Nhat Hanh", QuoteCategory.BREATH, "Offer yourself a soft, relaxed smile on your next deep exhale."),
        DailyTaiChiQuote(5, "Stand like a pine tree, move like a tranquil river.", "Traditional Tai Chi Wisdom", QuoteCategory.TAI_CHI, "Feel the soles of your feet rooted deeply while your arms flow weightlessly."),
        DailyTaiChiQuote(6, "Mindfulness means meeting the present moment with warmth and without judgment.", "Jon Kabat-Zinn", QuoteCategory.MINDFULNESS, "Do not judge your posture as perfect or imperfect today — simply observe it with curiosity."),
        DailyTaiChiQuote(7, "Power is rooted in the feet, guided by the legs, shaped by the waist, and expressed in the hands.", "Zhang Sanfeng", QuoteCategory.TAI_CHI, "Initiate each arm movement today from a small, gentle turn of your waist."),
        DailyTaiChiQuote(8, "One who walks slowly feels every stone on the path and never loses balance.", "Zen Wisdom", QuoteCategory.FLOW, "Slow your weight shift by half today and savor the quiet sense of control."),
        DailyTaiChiQuote(9, "When the mind grows still, the water of the lake becomes clear enough to reflect the entire sky.", "Zhuangzi", QuoteCategory.MINDFULNESS, "Let thoughts drift past like clouds and gently bring your awareness back to the breath."),
        DailyTaiChiQuote(10, "Guide the movement with your intention, not with raw muscular force.", "Yang Chengfu", QuoteCategory.TAI_CHI, "Imagine your hands gliding effortlessly through warm, supportive water."),
        DailyTaiChiQuote(11, "Breath is the bridge that connects your body with the stillness of your mind.", "Thich Nhat Hanh", QuoteCategory.BREATH, "Synchronize every rising movement today with inhaling and every sinking motion with exhaling."),
        DailyTaiChiQuote(12, "Nature does not hurry, yet everything is accomplished.", "Laozi · Dao De Jing", QuoteCategory.MINDFULNESS, "Even a few calm minutes each day steadily nurture your Tai Chi flow."),
        DailyTaiChiQuote(13, "Be as alert in mind as a cat, and as serene in body as a mountain.", "Tai Chi Classics", QuoteCategory.TAI_CHI, "Lift the crown of your head gently upward while letting your center of gravity sink comfortably."),
        DailyTaiChiQuote(14, "You cannot stop the waves, but you can learn to glide calmly across them.", "Jon Kabat-Zinn", QuoteCategory.FLOW, "Treat any inner restlessness today as an invitation for three long, soft exhales."),
        DailyTaiChiQuote(15, "In the beginner's mind there are many possibilities; in the expert's mind there are few.", "Shunryu Suzuki", QuoteCategory.MINDFULNESS, "Practice a familiar form today with fresh wonder, as if discovering it for the very first time."),
        DailyTaiChiQuote(16, "Reel the silk evenly: pull too fast and the thread breaks; hesitate too much and it tangles.", "Tai Chi Classics", QuoteCategory.FLOW, "Focus today on smooth transitions with no abrupt stops between movements."),
        DailyTaiChiQuote(17, "When you calm your breath, your heart calms; when your heart calms, the whole day follows.", "Qigong Wisdom", QuoteCategory.BREATH, "Place one hand on your lower belly before starting and feel three slow, steady breaths."),
        DailyTaiChiQuote(18, "Balance is not a rigid state, but a friendly, ongoing listening.", "Mindfulness Impulse", QuoteCategory.FLOW, "As you shift your weight, clearly notice which leg feels full and which feels empty."),
        DailyTaiChiQuote(19, "A calm heart in a moving world is the true art of inner strength.", "Traditional Tai Chi Wisdom", QuoteCategory.TAI_CHI, "Carry the grounded feeling of your practice into the next small moment of your day."),
        DailyTaiChiQuote(20, "Where your attention flows, your vital energy gently follows.", "Qigong Principle", QuoteCategory.BREATH, "Direct your awareness into your palms today and notice warmth or subtle tingling."),
        DailyTaiChiQuote(21, "The best time to plant bamboo was twenty years ago. The second best time is today.", "Chinese Proverb", QuoteCategory.MINDFULNESS, "Appreciate every single day you intentionally set aside a few minutes for yourself."),
        DailyTaiChiQuote(22, "Bend like bamboo in the wind — so you remain supple and unbroken.", "Zen Wisdom", QuoteCategory.FLOW, "Keep your knees softly unlocked and springy at all times, never locked stiff."),
        DailyTaiChiQuote(23, "Stillness is not the absence of sound, but clarity within yourself.", "Mindfulness Impulse", QuoteCategory.MINDFULNESS, "Before you begin, listen for five seconds to every sound in the room without judging."),
        DailyTaiChiQuote(24, "Every exhale is a small letting go; every inhale is a quiet new beginning.", "Breath Wisdom", QuoteCategory.BREATH, "With each exhale, consciously let the tension of the day melt away."),
        DailyTaiChiQuote(25, "True mastery is revealed not in grand gestures, but in devotion to simple movements.", "Tai Chi Wisdom", QuoteCategory.TAI_CHI, "Choose one simple foundation movement today and repeat it three times with full presence."),
        DailyTaiChiQuote(26, "When walking, just walk. When standing, just stand. Above all, do not wobble.", "Yunmen · Zen Master", QuoteCategory.MINDFULNESS, "Stay completely with your body for the duration of today's session — everything else can wait."),
        DailyTaiChiQuote(27, "Lightness above, rootedness below — from this arises effortless grace.", "Yang Chengfu", QuoteCategory.TAI_CHI, "Relax your neck as though the crown of your head were gently suspended by a silk thread."),
        DailyTaiChiQuote(28, "It is not speed that brings you to the goal, but the steadiness of your gentle path.", "Daoist Wisdom", QuoteCategory.FLOW, "Celebrate your small daily ritual — consistency always beats perfection."),
        DailyTaiChiQuote(29, "In the space between inhale and exhale dwells a quiet, untouchable peace.", "Mindfulness Impulse", QuoteCategory.BREATH, "Notice the brief, peaceful turning point between breathing in and breathing out today."),
        DailyTaiChiQuote(30, "One who keeps inner balance also offers peace to the world around them.", "Laozi · Dao De Jing", QuoteCategory.MINDFULNESS, "Close today's session with both hands resting calmly on your belly and a brief moment of gratitude."),
    )

    fun quotesFor(language: AppLanguage): List<DailyTaiChiQuote> = when (language) {
        AppLanguage.GERMAN -> quotes
        AppLanguage.GREEK -> greekQuotes
        AppLanguage.ENGLISH -> englishQuotes
    }

    fun daySeed(calendar: Calendar = Calendar.getInstance()): Int {
        val year = calendar.get(Calendar.YEAR)
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        return year * 366 + dayOfYear
    }

    fun quoteIndexForDay(daySeed: Int): Int {
        val size = quotes.size
        return ((daySeed % size) + size) % size
    }

    fun formattedTodayLabel(
        language: AppLanguage = AppLanguage.GERMAN,
        calendar: Calendar = Calendar.getInstance(),
    ): String {
        val pattern = when (language) {
            AppLanguage.GERMAN -> "d. MMM"
            AppLanguage.GREEK -> "d MMM"
            AppLanguage.ENGLISH -> "MMM d"
        }
        return SimpleDateFormat(pattern, language.javaLocale()).format(calendar.time)
    }
}

@Composable
fun DailyQuoteWidgetCard(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val lang = LocalAppLanguage.current

    var currentDaySeed by remember { mutableIntStateOf(DailyWisdomCatalog.daySeed()) }
    var browseOffset by remember { mutableIntStateOf(0) }

    // Automatically refresh quote when the user returns to the app on a new calendar day
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val freshSeed = DailyWisdomCatalog.daySeed()
                if (freshSeed != currentDaySeed) {
                    currentDaySeed = freshSeed
                    browseOffset = 0
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val localizedQuotes = remember(lang) { DailyWisdomCatalog.quotesFor(lang) }
    val todayLabel = remember(currentDaySeed, lang) { DailyWisdomCatalog.formattedTodayLabel(lang) }
    val totalQuotes = localizedQuotes.size
    val todayIndex = remember(currentDaySeed) { DailyWisdomCatalog.quoteIndexForDay(currentDaySeed) }
    val activeIndex = ((todayIndex + browseOffset) % totalQuotes + totalQuotes) % totalQuotes
    val activeQuote = localizedQuotes[activeIndex]
    val isShowingTodayQuote = browseOffset == 0

    val primaryColor = MaterialTheme.colorScheme.primary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val surfaceLowest = MaterialTheme.colorScheme.surfaceContainerLowest
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val tertiaryContainer = MaterialTheme.colorScheme.tertiaryContainer

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_quote_widget_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = surfaceLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            surfaceLowest,
                            primaryContainer.copy(alpha = 0.24f),
                            tertiaryContainer.copy(alpha = 0.16f),
                        )
                    )
                )
                .drawBehind {
                    // Subtle Zen Enso brushstroke ring in the top-right backdrop
                    val arcDiameter = size.minDimension * 0.62f
                    val topLeft = Offset(
                        x = size.width - arcDiameter * 0.72f,
                        y = -arcDiameter * 0.22f
                    )
                    drawArc(
                        color = primaryColor.copy(alpha = 0.08f),
                        startAngle = 35f,
                        sweepAngle = 295f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(arcDiameter, arcDiameter),
                        style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = tertiaryColor.copy(alpha = 0.06f),
                        startAngle = 140f,
                        sweepAngle = 120f,
                        useCenter = false,
                        topLeft = Offset(topLeft.x + 10.dp.toPx(), topLeft.y + 10.dp.toPx()),
                        size = Size(arcDiameter - 20.dp.toPx(), arcDiameter - 20.dp.toPx()),
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header Row: Seal Icon, Title, Date Pill & Category Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.FormatQuote,
                                    contentDescription = tr("Zitat des Tages", "Απόφθεγμα της ημέρας", "Quote of the day"),
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = if (isShowingTodayQuote) {
                                    tr("Zitat des Tages", "Απόφθεγμα της ημέρας", "Quote of the Day")
                                } else {
                                    tr("Inspiration · Archiv", "Έμπνευση · Αρχείο", "Inspiration · Archive")
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isShowingTodayQuote) {
                                    lang.pick(
                                        de = "Tagesimpuls · $todayLabel",
                                        el = "Ημερήσια έμπνευση · $todayLabel",
                                        en = "Daily impulse · $todayLabel",
                                    )
                                } else {
                                    lang.pick(
                                        de = "Impuls ${activeIndex + 1} von $totalQuotes",
                                        el = "Σκέψη ${activeIndex + 1} από $totalQuotes",
                                        en = "Quote ${activeIndex + 1} of $totalQuotes",
                                    )
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = activeQuote.category.localizedLabel(lang),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // Animated Quote Body with Left Jade-to-Terracotta Accent Bar
                AnimatedContent(
                    targetState = activeQuote,
                    transitionSpec = {
                        (fadeIn() + slideInVertically { it / 6 }) togetherWith
                            (fadeOut() + slideOutVertically { -it / 6 })
                    },
                    label = "daily_quote_transition"
                ) { quote ->
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.5.dp)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(primaryColor, tertiaryColor)
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = lang.pick(
                                        de = "„${quote.text}“",
                                        el = "«${quote.text}»",
                                        en = "“${quote.text}”",
                                    ),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontStyle = FontStyle.Italic,
                                        fontWeight = FontWeight.Medium,
                                        lineHeight = MaterialTheme.typography.titleLarge.lineHeight
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.testTag("daily_quote_text")
                                )
                                Text(
                                    text = "— ${quote.author}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.testTag("daily_quote_author")
                                )
                            }
                        }

                        // Practical Mindfulness Impulse Pill
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.82f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Spa,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(16.dp)
                                )
                                Text(
                                    text = quote.practiceImpulse,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Bottom Action Row: Return to Today / Browse Another / Share Quote
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isShowingTodayQuote) {
                        TextButton(
                            onClick = { browseOffset = 0 },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("daily_quote_reset_today_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Today,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr("Heutiges Zitat", "Σημερινό απόφθεγμα", "Today's quote"))
                        }
                    } else {
                        Text(
                            text = tr(
                                de = "Wechselt täglich automatisch",
                                el = "Αλλάζει αυτόματα κάθε μέρα",
                                en = "Refreshes automatically daily",
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val shareChooserTitle = tr("Zitat teilen", "Κοινοποίηση αποφθέγματος", "Share quote")
                        FilledTonalIconButton(
                            onClick = {
                                val shareText = lang.pick(
                                    de = "„${activeQuote.text}“\n— ${activeQuote.author}\n\nImpuls aus Tai Chi 30: ${activeQuote.practiceImpulse}",
                                    el = "«${activeQuote.text}»\n— ${activeQuote.author}\n\nΈμπνευση από το Tai Chi 30: ${activeQuote.practiceImpulse}",
                                    en = "“${activeQuote.text}”\n— ${activeQuote.author}\n\nTai Chi 30 impulse: ${activeQuote.practiceImpulse}",
                                )
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                    type = "text/plain"
                                }
                                context.startActivity(
                                    Intent.createChooser(sendIntent, shareChooserTitle)
                                )
                            },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("daily_quote_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = shareChooserTitle,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        FilledTonalIconButton(
                            onClick = { browseOffset = (browseOffset + 1) % totalQuotes },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("daily_quote_next_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = tr("Weiteres Zitat anzeigen", "Επόμενο απόφθεγμα", "Show another quote"),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
