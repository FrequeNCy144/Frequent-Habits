package com.example.ui.components

import androidx.compose.ui.graphics.Color
import com.example.tr

fun getEncouragementText(completed: Int, total: Int, language: String): String {
    if (total == 0) {
        val de = listOf(
            "Heute ist ein wunderbarer Tag, um eine neue Gewohnheit zu starten! 🌟",
            "Jeder Tag ist eine neue Chance, über dich hinauszuwachsen.",
            "Fang heute an und danke dir selbst morgen.",
            "Der beste Zeitpunkt zu starten ist genau jetzt.",
            "Kleine Schritte führen zu großen Veränderungen. Erstelle deine erste Gewohnheit!",
            "Träume nicht dein Leben, sondern gestalte deine Routinen.",
            "Ein neues Kapitel beginnt mit einer einzigen Entscheidung.",
            "Deine Zukunft wird durch deine heutigen Gewohnheiten geformt."
        )
        val en = listOf(
            "Today is a wonderful day to start a new habit! 🌟",
            "Every day is a new chance to grow beyond yourself.",
            "Start today and thank yourself tomorrow.",
            "The best time to start is right now.",
            "Small steps lead to big changes. Create your first habit!",
            "Don't dream your life, design your routines.",
            "A new chapter starts with a single decision.",
            "Your future is shaped by your habits today."
        )
        val fr = listOf(
            "Aujourd'hui est une excellente journée pour commencer une nouvelle habitude ! 🌟",
            "Chaque jour est une nouvelle occasion de progresser.",
            "Commencez aujourd'hui et remerciez-vous demain.",
            "Le meilleur moment pour commencer, c'est maintenant.",
            "Les petits pas mènent aux grands changements. Créez votre première habitude !",
            "Ne rêvez pas votre vie, construisez vos routines.",
            "Un nouveau chapitre commence par une seule décision.",
            "Votre avenir est façonné par vos habitudes d'aujourd'hui."
        )
        val ka = listOf(
            "დღეს მშვენიერი დღეა ახალი ჩვევის დასაწყებად! 🌟",
            "ყოველი დღე ახალი შანსია წინსვლისთვის.",
            "დაიწყეთ დღეს და მადლობელი იქნებით ხვალ.",
            "დაწყების საუკეთესო დრო სწორედ ახლაა.",
            "პატარა ნაბიჯები დიდ ცვლილებებამდე მიგვიყვანს.",
            "შექმენით თქვენი რუტინა ყოველდღიურად.",
            "ახალი თავი ერთი გადაწყვეტილებით იწყება.",
            "თქვენი მომავალი დღევანდელი ჩვევებით იქმნება."
        )
        val zh = listOf(
            "今天是开启新习惯的美好一天！🌟",
            "每一天都是超越自我的新机会。",
            "今天开始，明天的你会感谢自己。",
            "最好的开始时间就是现在。",
            "小步积累带来大改变，创建你的第一个习惯吧！",
            "用日常习惯塑造理想生活。",
            "新篇章始于一个决定。",
            "你今天的习惯决定你的未来。"
        )
        val ru = listOf(
            "Сегодня отличный день, чтобы начать новую привычку! 🌟",
            "Каждый день — новый шанс стать лучше вчерашнего себя.",
            "Начните сегодня, и завтра вы скажете себе спасибо.",
            "Лучшее время начать — прямо сейчас.",
            "Маленькие шаги ведут к большим переменам. Создайте свою первую привычку!",
            "Не мечтайте о жизни — выстраивайте свои ежедневные ритуалы.",
            "Новая глава начинается с одного решения.",
            "Ваше будущее формируется сегодняшними привычками."
        )
        val index = (completed + total + (System.currentTimeMillis() / 86400000L).toInt()).let { ((it % de.size) + de.size) % de.size }
        if (language == "ru") return ru[index]
        return tr(language, de[index], ka[index], zh[index], en[index], fr[index])
    }

    val fraction = completed.toFloat() / total
    val indexOffset = (completed + total + (System.currentTimeMillis() / 86400000L).toInt())
    return when {
        fraction == 0f -> {
            val de = listOf(
                "Fang klein an – heute ist der perfekte Tag für den ersten Schritt! 🚀",
                "Der erste Schritt ist immer der schwerste. Du schaffst das!",
                "Ein kleiner Schritt heute ist der Anfang eines großen Weges.",
                "Zögere nicht – mach einfach den ersten kleinen Haken für heute.",
                "Motivation bringt dich in Gang. Gewohnheit hält dich am Laufen.",
                "Die geheime Zutat des Erfolgs ist das Anfangen.",
                "Jeder Weg von tausend Meilen beginnt mit einem einzigen Schritt.",
                "Du musst nicht perfekt sein, du musst nur anfangen."
            )
            val en = listOf(
                "Start small - today is the perfect day for the first step! 🚀",
                "The first step is always the hardest. You can do this!",
                "A small step today is the beginning of a great journey.",
                "Don't hesitate - just check off that first tiny step for today.",
                "Motivation is what gets you started. Habit is what keeps you going.",
                "The secret of getting ahead is getting started.",
                "The journey of a thousand miles begins with a single step.",
                "You don't have to be perfect, you just have to start."
            )
            val fr = listOf(
                "Commencez petit : aujourd'hui est parfait pour le premier pas ! 🚀",
                "Le premier pas est le plus difficile. Vous allez y arriver !",
                "Un petit pas aujourd'hui marque le début d'un grand chemin.",
                "N'hésitez plus : cochez simplement votre première petite action.",
                "La motivation vous lance, l'habitude vous maintient en route.",
                "Le secret pour avancer est de commencer.",
                "Un voyage de mille lieues commence par un premier pas.",
                "Pas besoin d'être parfait, il suffit de commencer."
            )
            val ka = listOf(
                "დაიწყეთ მცირედით – დღეს იდეალური დღეა პირველი ნაბიჯისთვის! 🚀",
                "პირველი ნაბიჯი ყოველთვის რთულია. თქვენ შეძლებთ!",
                "პატარა ნაბიჯი დღეს დიდი გზის დასაწყისია.",
                "ნუ გადადებთ – მონიშნეთ პირველი ნაბიჯი დღესვე.",
                "მოტივაცია გეხმარებათ დაწყებაში, ჩვევა – გაგრძელებაში.",
                "წარმატების მთავარი საიდუმლო დაწყებაა.",
                "ყოველი გრძელი გზა ერთი ნაბიჯით იწყება.",
                "სრულყოფილება საჭირო არ არის, მთავარია დაწყება."
            )
            val zh = listOf(
                "从小处着手——今天是迈出第一步的绝佳时机！🚀",
                "万事开头难，你一定可以！",
                "今天的一小步，是伟大旅程的起点。",
                "别犹豫——先完成今天的第一个小目标。",
                "动力让你开始，习惯让你坚持。",
                "领先的秘诀就是现在开始。",
                "千里之行，始于足下。",
                "不必追求完美，先开始行动。"
            )
            val ru = listOf(
                "Начните с малого — сегодня идеальный день для первого шага! 🚀",
                "Первый шаг всегда самый трудный. У вас всё получится!",
                "Небольшой шаг сегодня — начало большого пути.",
                "Не откладывайте — просто поставьте первую галочку за сегодня.",
                "Мотивация запускает движение, а привычка помогает не останавливаться.",
                "Секрет успеха прост — нужно просто начать.",
                "Путь в тысячу миль начинается с одного шага.",
                "Не нужно быть идеальным — достаточно начать."
            )
            val index = ((indexOffset % de.size) + de.size) % de.size
            if (language == "ru") ru[index] else tr(language, de[index], ka[index], zh[index], en[index], fr[index])
        }
        fraction < 0.5f -> {
            val de = listOf(
                "Schritt für Schritt vorwärts! 🚀 Jeder Fortschritt zählt.",
                "Du bist gestartet! Bleib dran, es lohnt sich.",
                "Jede erledigte Gewohnheit bringt dich deinem Ziel näher.",
                "Konsequenz ist der Schlüssel zum Erfolg. Mach weiter so!",
                "Kleine Erfolge summieren sich. Jeder Haken ist ein Sieg!",
                "Du bist auf dem Weg. Lass dich nicht aufhalten.",
                "Besser 1% Fortschritt als 0%. Dranbleiben!",
                "Dein zukünftiges Ich klatscht bereits Beifall."
            )
            val en = listOf(
                "Step by step forward! 🚀 Every progress counts.",
                "You have started! Keep going, it's worth it.",
                "Every completed habit brings you closer to your goal.",
                "Consistency is the key to success. Keep it up!",
                "Small wins add up. Every checkmark is a victory!",
                "You are on your way. Don't let anything stop you.",
                "Better 1% progress than 0%. Keep pushing!",
                "Your future self is already applauding."
            )
            val fr = listOf(
                "Avancez pas à pas ! 🚀 Chaque progrès compte.",
                "Vous avez commencé ! Continuez, ça en vaut la peine.",
                "Chaque habitude accomplie vous rapproche de votre objectif.",
                "La régularité est la clé du succès. Continuez ainsi !",
                "Les petites victoires s'additionnent à chaque coche.",
                "Vous êtes sur la bonne voie, ne vous arrêtez pas.",
                "1 % de progrès vaut mieux que 0 %. Tenez bon !",
                "Votre futur vous vous applaudit déjà."
            )
            val ka = listOf(
                "ნაბიჯ-ნაბიჯ წინ! 🚀 ყოველი პროგრესი მნიშვნელოვანია.",
                "უკვე დაიწყეთ! გააგრძელეთ, ეს ნამდვილად ღირს.",
                "თითოეული შესრულებული ჩვევა მიზანთან გაახლოებთ.",
                "თანმიმდევრულობა წარმატების გასაღებია!",
                "პატარა გამარჯვებები დიდ შედეგს ქმნის.",
                "სწორ გზაზე ხართ, არ გაჩერდეთ.",
                "1% პროგრესი სჯობს 0%-ს. გააგრძელეთ!",
                "თქვენი მომავალი მე უკვე გიკრავთ ტაშს."
            )
            val zh = listOf(
                "一步一个脚印向前迈进！🚀 每次进步都算数。",
                "已经开局了！继续保持，一切都值得。",
                "每完成一个习惯，都离目标更近一步。",
                "持之以恒是成功的关键，加油！",
                "积小胜为大胜，每一次打卡都是胜利！",
                "你已在路上，别让任何事阻挡你。",
                "进步 1% 也胜过原地踏步，继续努力！",
                "未来的你已经在为你鼓掌。"
            )
            val ru = listOf(
                "Шаг за шагом вперёд! 🚀 Каждый прогресс важен.",
                "Вы уже начали! Продолжайте, оно того стоит.",
                "Каждая выполненная привычка приближает вас к цели.",
                "Постоянство — ключ к успеху. Так держать!",
                "Маленькие победы складываются в результат. Каждая галочка — победа!",
                "Вы на верном пути. Не позволяйте ничему себя остановить.",
                "Лучше 1% прогресса, чем 0%. Не сдавайтесь!",
                "Ваше будущее «я» уже аплодирует вам."
            )
            val index = ((indexOffset % de.size) + de.size) % de.size
            if (language == "ru") ru[index] else tr(language, de[index], ka[index], zh[index], en[index], fr[index])
        }
        fraction < 1.0f -> {
            val de = listOf(
                "Du bist auf einem fantastischen Weg! Fast geschafft für heute! 💪",
                "Großartige Arbeit! Nur noch ein kleines Stück.",
                "Spürst du die Energie? Du machst das hervorragend heute!",
                "Du ziehst es heute wirklich durch. Dranbleiben für den perfekten Tag!",
                "Die Ziellinie ist in Sicht. Gib jetzt noch mal alles!",
                "Unglaubliche Disziplin heute! Mach den Tag perfekt.",
                "Du bist fast am Ziel. Lass uns den Tag gemeinsam krönen!",
                "Deine Routine wird immer stärker. Fast vollendet!"
            )
            val en = listOf(
                "You are on a fantastic path! Almost done for today! 💪",
                "Great work! Just a little bit more.",
                "Do you feel the energy? You are doing outstandingly today!",
                "You are really pulling through today. Keep going for a perfect day!",
                "The finish line is in sight. Give it your all!",
                "Incredible discipline today! Make today perfect.",
                "You are almost there. Let's crown the day together!",
                "Your routine is growing stronger. Almost complete!"
            )
            val fr = listOf(
                "Vous êtes sur une superbe lancée ! Presque fini pour aujourd'hui ! 💪",
                "Excellent travail ! Encore un dernier petit effort.",
                "Vous sentez l'élan ? Vous assurez vraiment aujourd'hui !",
                "Vous tenez le cap aujourd'hui. Encore un peu pour une journée parfaite !",
                "La ligne d'arrivée est en vue, donnez tout !",
                "Quelle discipline aujourd'hui ! Rendez cette journée parfaite.",
                "Vous y êtes presque, terminons en beauté !",
                "Votre routine devient plus solide. Presque terminé !"
            )
            val ka = listOf(
                "შესანიშნავ გზაზე ხართ! დღეს თითქმის დასრულდა! 💪",
                "ბრწყინვალე ნამუშევარია! სულ ცოტა დარჩა.",
                "დღეს შესანიშნავად მიდიხართ!",
                "გააგრძელეთ სრულყოფილი დღისთვის!",
                "ფინიშის ხაზი უკვე ჩანს!",
                "საოცარი დისციპლინაა დღეს!",
                "თითქმის მიზანთან ხართ!",
                "თქვენი რუტინა სულ უფრო ძლიერდება!"
            )
            val zh = listOf(
                "进展非常棒！今天的任务快完成了！💪",
                "干得漂亮！只差最后一点点。",
                "状态极佳！你今天表现得非常出色！",
                "今天执行力满分，继续冲刺完美一天！",
                "终点就在眼前，再加把劲！",
                "惊人的自律！让今天圆满收官。",
                "即将达成目标，一起完成最后一步！",
                "你的习惯正变得越来越稳固，马上完成！"
            )
            val ru = listOf(
                "Вы идёте потрясающе! На сегодня осталось совсем чуть-чуть! 💪",
                "Отличная работа! Ещё совсем немного.",
                "Чувствуете импульс? Сегодня у вас всё получается превосходно!",
                "Вы уверенно держите курс. Добейте день до идеала!",
                "Финишная черта уже близко. Выложитесь до конца!",
                "Невероятная дисциплина сегодня! Сделайте этот день идеальным.",
                "Вы почти у цели. Давайте красиво завершим день!",
                "Ваша рутина становится крепче. Почти готово!"
            )
            val index = ((indexOffset % de.size) + de.size) % de.size
            if (language == "ru") ru[index] else tr(language, de[index], ka[index], zh[index], en[index], fr[index])
        }
        else -> {
            val de = listOf(
                "Tag perfekt gemeistert! ✨ Du bist unaufhaltsam!",
                "Alle Gewohnheiten erledigt! Du kannst stolz auf dich sein. 🎉",
                "100% geschafft! Ein perfekter Tag für deine persönliche Entwicklung.",
                "Hervorragend! Du hast heute alles gegeben und gewonnen!",
                "Du hast die Messlatte hoch gelegt. Atemberaubende Leistung! 🏆",
                "Perfekter Tag! Deine Disziplin ist deine Superkraft.",
                "Alles abgehakt! Genieße deinen wohlverdienten Feierabend.",
                "Meisterhaft! Du beweist dir selbst jeden Tag, was in dir steckt."
            )
            val en = listOf(
                "Day crushed! ✨ You are unstoppable!",
                "All habits completed! You can be proud of yourself. 🎉",
                "100% completed! A perfect day for your personal growth.",
                "Outstanding! You gave it your all today and won!",
                "You've set the bar high. Breathtaking performance! 🏆",
                "Perfect day! Your discipline is your superpower.",
                "Everything checked! Enjoy your well-deserved evening.",
                "Masterful! You prove to yourself every day what you are capable of."
            )
            val fr = listOf(
                "Journée réussie ! ✨ Rien ne vous arrête !",
                "Toutes les habitudes sont terminées ! Vous pouvez être fier. 🎉",
                "100 % accompli ! Une journée parfaite pour votre progression.",
                "Remarquable ! Vous avez tout donné aujourd'hui !",
                "La barre est haute, quelle performance ! 🏆",
                "Journée parfaite ! Votre discipline est votre force.",
                "Tout est coché ! Profitez bien de votre soirée.",
                "Maîtrise totale ! Vous prouvez chaque jour votre potentiel."
            )
            val ka = listOf(
                "დღე იდეალურად დასრულდა! ✨",
                "ყველა ჩვევა შესრულებულია! იამაყეთ საკუთარი თავით. 🎉",
                "100% შესრულებულია! შესანიშნავი დღე პროგრესისთვის.",
                "ბრწყინვალე შედეგია!",
                "მაღალი სტანდარტი დაამყარეთ! 🏆",
                "სრულყოფილი დღე! დისციპლინა თქვენი ძალაა.",
                "ყველაფერი მონიშნულია! დაისვენეთ.",
                "შეუდარებელია!"
            )
            val zh = listOf(
                "完美拿下今天！✨ 你势不可挡！",
                "所有习惯已全部完成！为自己感到骄傲吧。🎉",
                "100% 达成！自我成长的完美一天。",
                "太棒了！今天你全力以赴并取得了胜利！",
                "树立了高标准，令人惊叹的表现！🏆",
                "完美的一天！自律就是你的超能力。",
                "全部打卡完成！好好享受属于你的放松时光。",
                "大师级表现！你每天都在证明自己的潜力。"
            )
            val ru = listOf(
                "День выполнен блестяще! ✨ Вас не остановить!",
                "Все привычки закрыты! Вы можете гордиться собой. 🎉",
                "100% выполнено! Идеальный день для вашего развития.",
                "Превосходно! Сегодня вы выложились на полную и победили!",
                "Высокая планка взята! Потрясающий результат! 🏆",
                "Идеальный день! Ваша дисциплина — ваша суперсила.",
                "Всё отмечено! Наслаждайтесь заслуженным отдыхом.",
                "Мастерски! Каждый день вы доказываете себе, на что способны."
            )
            val index = ((indexOffset % de.size) + de.size) % de.size
            if (language == "ru") ru[index] else tr(language, de[index], ka[index], zh[index], en[index], fr[index])
        }
    }
}

fun getStrengthLabel(strength: Int, language: String): String {
    return when {
        strength == 0 -> tr(
            language,
            "Ausstehend - Auf geht's!",
            "მომლოდინე - წავიდეთ!",
            "未完成 - 开始行动！",
            "Pending - Let's go!",
            "En attente - C'est parti !"
        )
        strength < 30 -> tr(
            language,
            "Anfang gemacht - Weiter so! 🌱",
            "დაიწყო - გააგრძელე! 🌱",
            "已起步 - 继续保持！🌱",
            "Started - Keep going! 🌱",
            "C'est parti - Continuez ! 🌱"
        )
        strength < 60 -> tr(
            language,
            "Mittelmäßig - Dranbleiben! ✨",
            "სამართლიანი - ასე გააგრძელე! ✨",
            "良好 - 继续加油！✨",
            "Fair - Keep it up! ✨",
            "Correct - Tenez bon ! ✨"
        )
        strength < 85 -> tr(
            language,
            "Solide - Starker Einsatz! 💪",
            "მყარი - ძლიერად მიდის! 💪",
            "扎实 - 势头强劲！💪",
            "Solid - Going strong! 💪",
            "Solide - Belle lancée ! 💪"
        )
        else -> tr(
            language,
            "Exzellent - Unaufhaltsam! 🔥",
            "შესანიშნავი - შეუჩერებელი! 🔥",
            "卓越 - 势不可挡！🔥",
            "Excellent - Unstoppable! 🔥",
            "Excellent - Inarrêtable ! 🔥"
        )
    }
}

data class Achievement(
    val type: String, // "STREAK", "COMPLETIONS", "PERFECT_DAYS"
    val tier: String, // e.g. "WOOD", "COMP_10", "PERF_7" etc.
    val title: String,
    val description: String,
    val habitName: String? = null,
    val habitColor: Color? = null,
    val targetValue: Int,
    val currentValue: Int = 0,
    val isUnlocked: Boolean = false
)
