package com.example.data

import com.example.data.model.ExpositionStructurePart
import com.example.data.model.ExpressionCategory
import com.example.data.model.MimicSentence
import com.example.data.model.MimicTopic
import com.example.data.model.QuizQuestion
import com.example.data.model.QuizQuestionType
import com.example.data.model.SpeakUpPrompt
import com.example.data.model.SpeakingRubricCriterion
import com.example.data.model.UsefulExpression

object CurriculumRepository {

    val expositionStructure: List<ExpositionStructurePart> = listOf(
        ExpositionStructurePart(
            id = "thesis",
            title = "1. Thesis",
            indonesianTitle = "Pernyataan Posisi / Topik",
            description = "Memperkenalkan isu aktual yang dibahas dan menyatakan posisi atau sudut pandang pembicara secara jelas sejak awal.",
            example = "\"I strongly believe that high school students should limit screen time before sleeping.\"",
            badgeColorKey = "primary"
        ),
        ExpositionStructurePart(
            id = "arguments",
            title = "2. Arguments",
            indonesianTitle = "Alasan & Bukti Pendukung",
            description = "Menyajikan 2–3 poin argumen logis secara berurutan menggunakan kata hubung (First of all, Furthermore, In addition) disertai contoh atau fakta.",
            example = "\"First of all, blue light disrupts sleep quality. Furthermore, research shows tired students lose focus in class.\"",
            badgeColorKey = "secondary"
        ),
        ExpositionStructurePart(
            id = "reiteration",
            title = "3. Reiteration",
            indonesianTitle = "Penegasan Ulang / Kesimpulan",
            description = "Menegaskan kembali posisi pembicara di akhir monolog sebagai simpulan yang kuat tanpa membuka topik baru.",
            example = "\"In conclusion, managing screen time is essential for students' health and academic success.\"",
            badgeColorKey = "accent"
        )
    )

    val usefulExpressions: List<UsefulExpression> = listOf(
        // Stating an Opinion
        UsefulExpression(
            id = "exp_op_1",
            category = ExpressionCategory.OPINION,
            phrase = "In my humble opinion...",
            exampleSentence = "In my humble opinion, digital literacy should be taught in every high school.",
            indonesianMeaning = "Menurut pendapat saya yang sederhana, literasi digital sebaiknya diajarkan di setiap SMA.",
            pronunciationTip = "Tekankan kata 'humble' (/ˈhʌmbəl/, huruf h terdengar jelas)."
        ),
        UsefulExpression(
            id = "exp_op_2",
            category = ExpressionCategory.OPINION,
            phrase = "I strongly believe that...",
            exampleSentence = "I strongly believe that teenagers must protect their mental health.",
            indonesianMeaning = "Saya sangat yakin bahwa remaja harus menjaga kesehatan mental mereka.",
            pronunciationTip = "Lafalkan 'strongly' dengan tegas (/ˈstrɒŋli/), jeda tipis setelah 'that'."
        ),
        UsefulExpression(
            id = "exp_op_3",
            category = ExpressionCategory.OPINION,
            phrase = "From my point of view...",
            exampleSentence = "From my point of view, banning single-use plastic in schools is a smart step.",
            indonesianMeaning = "Dari sudut pandang saya, melarang plastik sekali pakai di sekolah adalah langkah cerdas.",
            pronunciationTip = "Sambungkan halus 'point of view' (/pɔɪnt əv vjuː/)."
        ),
        UsefulExpression(
            id = "exp_op_4",
            category = ExpressionCategory.OPINION,
            phrase = "It seems to me that...",
            exampleSentence = "It seems to me that balanced social media use improves creativity.",
            indonesianMeaning = "Menurut pandangan saya, penggunaan media sosial yang seimbang meningkatkan kreativitas.",
            pronunciationTip = "Bunyi 'seems' dengan /z/ lembut di akhir (/siːmz/)."
        ),
        UsefulExpression(
            id = "exp_op_5",
            category = ExpressionCategory.OPINION,
            phrase = "I am convinced that...",
            exampleSentence = "I am convinced that peer support programs reduce stress among students.",
            indonesianMeaning = "Saya yakin bahwa program dukungan sebaya mengurangi stres di kalangan siswa.",
            pronunciationTip = "Tekankan suku kata kedua pada 'convinced' (/kənˈvɪnst/)."
        ),

        // Presenting Arguments
        UsefulExpression(
            id = "exp_arg_1",
            category = ExpressionCategory.ARGUMENTS,
            phrase = "First of all...",
            exampleSentence = "First of all, excessive scrolling reduces our concentration during lessons.",
            indonesianMeaning = "Pertama-tama, menggulir layar berlebihan mengurangi konsentrasi kita saat pelajaran.",
            pronunciationTip = "Hubungkan 'First of' menjadi terdengar mengalir (/fɜːrst əv ɔːl/)."
        ),
        UsefulExpression(
            id = "exp_arg_2",
            category = ExpressionCategory.ARGUMENTS,
            phrase = "Furthermore, research shows that...",
            exampleSentence = "Furthermore, research shows that quality sleep boosts memory retention.",
            indonesianMeaning = "Lebih jauh lagi, penelitian menunjukkan bahwa tidur berkualitas meningkatkan daya ingat.",
            pronunciationTip = "Lafalkan 'research' dengan tekanan pada 're-' atau '-search' (/rɪˈsɜːrtʃ/)."
        ),
        UsefulExpression(
            id = "exp_arg_3",
            category = ExpressionCategory.ARGUMENTS,
            phrase = "In addition to that...",
            exampleSentence = "In addition to that, reusable tumblers save money for students every month.",
            indonesianMeaning = "Selain itu, botol minum pakai ulang menghemat uang siswa setiap bulan.",
            pronunciationTip = "Fokus pada 'addition' (/əˈdɪʃən/), bunyi 'sh' lembut."
        ),
        UsefulExpression(
            id = "exp_arg_4",
            category = ExpressionCategory.ARGUMENTS,
            phrase = "Another crucial reason is...",
            exampleSentence = "Another crucial reason is that clean school environments foster better focus.",
            indonesianMeaning = "Alasan penting lainnya adalah lingkungan sekolah yang bersih menumbuhkan fokus lebih baik.",
            pronunciationTip = "Lafalkan 'crucial' sebagai /ˈkruːʃəl/ (bukan 'krusial')."
        ),
        UsefulExpression(
            id = "exp_arg_5",
            category = ExpressionCategory.ARGUMENTS,
            phrase = "For instance...",
            exampleSentence = "For instance, our school canteen can serve snacks in banana leaves or paper boxes.",
            indonesianMeaning = "Sebagai contoh, kantin sekolah kita bisa menyajikan jajanan dengan daun pisang atau kotak kertas.",
            pronunciationTip = "Tekankan suku kata pertama pada 'instance' (/ˈɪnstəns/)."
        ),

        // Agreeing & Disagreeing Politely
        UsefulExpression(
            id = "exp_ag_1",
            category = ExpressionCategory.AGREE_DISAGREE,
            phrase = "I see your point, however...",
            exampleSentence = "I see your point, however, strict rules need clear alternatives for students.",
            indonesianMeaning = "Saya memahami poin Anda, namun aturan ketat tetap butuh alternatif jelas bagi siswa.",
            pronunciationTip = "Beri jeda kecil sebelum dan sesudah 'however' (/haʊˈevər/)."
        ),
        UsefulExpression(
            id = "exp_ag_2",
            category = ExpressionCategory.AGREE_DISAGREE,
            phrase = "I completely agree with the idea that...",
            exampleSentence = "I completely agree with the idea that mental health days matter for teens.",
            indonesianMeaning = "Saya sepenuhnya setuju dengan gagasan bahwa hari kesehatan mental penting bagi remaja.",
            pronunciationTip = "Tekankan 'completely' (/kəmˈpliːtli/) untuk menunjukkan antusiasme."
        ),
        UsefulExpression(
            id = "exp_ag_3",
            category = ExpressionCategory.AGREE_DISAGREE,
            phrase = "That may be true, yet...",
            exampleSentence = "That may be true, yet plastic convenience cannot outweigh environmental harm.",
            indonesianMeaning = "Hal itu mungkin benar, namun kepraktisan plastik tidak sebanding dengan kerusakan lingkungan.",
            pronunciationTip = "Nada naik tipis di 'true', lalu turun mantap di 'yet'."
        ),
        UsefulExpression(
            id = "exp_ag_4",
            category = ExpressionCategory.AGREE_DISAGREE,
            phrase = "I respectfully disagree because...",
            exampleSentence = "I respectfully disagree because smartphones can support interactive classroom quizzes.",
            indonesianMeaning = "Dengan hormat saya kurang sependapat karena ponsel dapat mendukung kuis interaktif di kelas.",
            pronunciationTip = "Lafalkan 'respectfully' secara utuh (/rɪˈspektfəli/) agar terdengar santun."
        ),
        UsefulExpression(
            id = "exp_ag_5",
            category = ExpressionCategory.AGREE_DISAGREE,
            phrase = "You have a valid argument, but...",
            exampleSentence = "You have a valid argument, but we should also consider rural students' internet access.",
            indonesianMeaning = "Argumen Anda valid, tetapi kita juga harus mempertimbangkan akses internet siswa di daerah.",
            pronunciationTip = "Tekankan kata 'valid' (/ˈvælɪd/) untuk mengapresiasi lawan bicara."
        ),

        // Concluding / Reiteration
        UsefulExpression(
            id = "exp_con_1",
            category = ExpressionCategory.CONCLUDING,
            phrase = "In conclusion, it is clear that...",
            exampleSentence = "In conclusion, it is clear that responsible social media habits benefit all teenagers.",
            indonesianMeaning = "Sebagai kesimpulan, jelas bahwa kebiasaan bermedia sosial yang bertanggung jawab bermanfaat bagi remaja.",
            pronunciationTip = "Turunkan intonasi secara mantap di akhir kalimat."
        ),
        UsefulExpression(
            id = "exp_con_2",
            category = ExpressionCategory.CONCLUDING,
            phrase = "Therefore, I reaffirm that...",
            exampleSentence = "Therefore, I reaffirm that every school needs an accessible counseling corner.",
            indonesianMeaning = "Oleh karena itu, saya menegaskan kembali bahwa setiap sekolah membutuhkan ruang konseling yang mudah diakses.",
            pronunciationTip = "Lafalkan 'reaffirm' dengan jelas (/ˌriːəˈfɜːrm/)."
        ),
        UsefulExpression(
            id = "exp_con_3",
            category = ExpressionCategory.CONCLUDING,
            phrase = "To sum up...",
            exampleSentence = "To sum up, banning plastic waste is the most effective way to keep our campus green.",
            indonesianMeaning = "Singkatnya, melarang sampah plastik adalah cara paling efektif menjaga sekolah tetap hijau.",
            pronunciationTip = "Ringkas dan jelas (/tə sʌm ʌp/), jeda sebentar sebelum inti simpulan."
        ),
        UsefulExpression(
            id = "exp_con_4",
            category = ExpressionCategory.CONCLUDING,
            phrase = "Based on these arguments...",
            exampleSentence = "Based on these arguments, digital mindfulness must become part of student life.",
            indonesianMeaning = "Berdasarkan argumen-argumen tersebut, kesadaran digital harus menjadi bagian dari kehidupan siswa.",
            pronunciationTip = "Bunyi 'Based' berakhir dengan /t/ (/beɪst/), bukan dua suku kata."
        ),
        UsefulExpression(
            id = "exp_con_5",
            category = ExpressionCategory.CONCLUDING,
            phrase = "All things considered...",
            exampleSentence = "All things considered, healthy habits today shape a stronger generation tomorrow.",
            indonesianMeaning = "Setelah mempertimbangkan semuanya, kebiasaan sehat hari ini membentuk generasi yang lebih kuat esok hari.",
            pronunciationTip = "Tekankan 'considered' (/kənˈsɪdərd/)."
        )
    )

    val mimicTopics: List<MimicTopic> = listOf(
        MimicTopic(
            id = "mimic_social_media",
            number = 1,
            title = "Why Social Media Should Be Used Wisely by Teenagers",
            indonesianTitle = "Mengapa Media Sosial Harus Digunakan Secara Bijak oleh Remaja",
            durationLabel = "~50 detik",
            focusTag = "Digital Literacy",
            sentences = listOf(
                MimicSentence(
                    id = "sm_1",
                    english = "In my opinion, teenagers must use social media wisely every single day.",
                    indonesian = "Menurut pendapat saya, remaja harus menggunakan media sosial secara bijak setiap hari."
                ),
                MimicSentence(
                    id = "sm_2",
                    english = "First of all, spending too many hours scrolling can reduce our focus on school assignments.",
                    indonesian = "Pertama-tama, menghabiskan terlalu banyak waktu menggulir layar dapat mengurangi fokus kita pada tugas sekolah."
                ),
                MimicSentence(
                    id = "sm_3",
                    english = "Furthermore, constant comparison with online influencers often lowers teenagers' self-confidence.",
                    indonesian = "Lebih jauh lagi, membandingkan diri terus-menerus dengan pemengaruh daring sering menurunkan rasa percaya diri remaja."
                ),
                MimicSentence(
                    id = "sm_4",
                    english = "However, when used with discipline, these platforms become powerful tools for learning English and creativity.",
                    indonesian = "Namun, jika digunakan dengan disiplin, platform ini menjadi alat yang kuat untuk belajar bahasa Inggris dan berkreasi."
                ),
                MimicSentence(
                    id = "sm_5",
                    english = "Therefore, setting daily screen limits and verifying information are essential habits for high school students.",
                    indonesian = "Oleh karena itu, menetapkan batas layar harian dan memverifikasi informasi adalah kebiasaan penting bagi siswa SMA."
                ),
                MimicSentence(
                    id = "sm_6",
                    english = "In conclusion, smart social media habits protect both our grades and our future.",
                    indonesian = "Kesimpulannya, kebiasaan bermedia sosial yang cerdas melindungi nilai akademik sekaligus masa depan kita."
                )
            )
        ),
        MimicTopic(
            id = "mimic_mental_health",
            number = 2,
            title = "The Importance of Mental Health Awareness in High School",
            indonesianTitle = "Pentingnya Kesadaran Kesehatan Mental di Lingkungan SMA",
            durationLabel = "~55 detik",
            focusTag = "Student Wellbeing",
            sentences = listOf(
                MimicSentence(
                    id = "mh_1",
                    english = "I strongly believe that mental health awareness deserves serious attention in every high school.",
                    indonesian = "Saya sangat yakin bahwa kesadaran kesehatan mental layak mendapat perhatian serius di setiap SMA."
                ),
                MimicSentence(
                    id = "mh_2",
                    english = "First of all, eleventh graders face heavy academic pressure from exams, projects, and future career choices.",
                    indonesian = "Pertama-tama, siswa kelas sebelas menghadapi tekanan akademik yang berat dari ujian, proyek, dan pilihan karier masa depan."
                ),
                MimicSentence(
                    id = "mh_3",
                    english = "In addition, many students hesitate to speak up because they fear being judged by their peers.",
                    indonesian = "Selain itu, banyak siswa ragu berbicara karena takut dihakimi oleh teman sebaya mereka."
                ),
                MimicSentence(
                    id = "mh_4",
                    english = "For instance, open counseling corners and peer support clubs help learners manage stress early.",
                    indonesian = "Sebagai contoh, ruang konseling yang terbuka dan klub dukungan sebaya membantu pelajar mengelola stres lebih awal."
                ),
                MimicSentence(
                    id = "mh_5",
                    english = "When schools normalize emotional wellbeing, students feel safer, happier, and more motivated to learn.",
                    indonesian = "Ketika sekolah menormalkan kesejahteraan emosional, siswa merasa lebih aman, bahagia, dan termotivasi untuk belajar."
                ),
                MimicSentence(
                    id = "mh_6",
                    english = "To sum up, caring for students' mental health is the foundation of a thriving school community.",
                    indonesian = "Singkatnya, peduli terhadap kesehatan mental siswa adalah fondasi komunitas sekolah yang berkembang."
                )
            )
        ),
        MimicTopic(
            id = "mimic_plastic_waste",
            number = 3,
            title = "Why Plastic Waste Must Be Banned in School Canteens",
            indonesianTitle = "Mengapa Sampah Plastik Harus Dilarang di Kantin Sekolah",
            durationLabel = "~50 detik",
            focusTag = "Eco-School Action",
            sentences = listOf(
                MimicSentence(
                    id = "pw_1",
                    english = "From my point of view, single-use plastic should be strictly banned in all school canteens.",
                    indonesian = "Dari sudut pandang saya, plastik sekali pakai harus dilarang secara tegas di seluruh kantin sekolah."
                ),
                MimicSentence(
                    id = "pw_2",
                    english = "Firstly, plastic cups and straws create hundreds of kilograms of non-biodegradable trash every semester.",
                    indonesian = "Pertama, gelas dan sedotan plastik menghasilkan ratusan kilogram sampah yang tidak dapat terurai setiap semester."
                ),
                MimicSentence(
                    id = "pw_3",
                    english = "Furthermore, hot food served in thin plastic bags can release harmful chemicals into our meals.",
                    indonesian = "Lebih jauh lagi, makanan panas yang disajikan dalam kantong plastik tipis dapat melepaskan bahan kimia berbahaya ke makanan kita."
                ),
                MimicSentence(
                    id = "pw_4",
                    english = "Instead, students can bring reusable tumblers and lunch boxes from home every morning.",
                    indonesian = "Sebagai gantinya, siswa dapat membawa botol minum dan kotak makan pakai ulang dari rumah setiap pagi."
                ),
                MimicSentence(
                    id = "pw_5",
                    english = "This simple policy also teaches young citizens practical responsibility toward our local environment.",
                    indonesian = "Kebijakan sederhana ini juga mengajarkan warga muda tanggung jawab nyata terhadap lingkungan sekitar kita."
                ),
                MimicSentence(
                    id = "pw_6",
                    english = "Based on these arguments, a plastic-free canteen is an urgent and achievable goal for our school.",
                    indonesian = "Berdasarkan argumen tersebut, kantin bebas plastik adalah tujuan yang mendesak dan dapat dicapai bagi sekolah kita."
                )
            )
        )
    )

    val quizQuestions: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q1",
            type = QuizQuestionType.TEXT_MCQ,
            categoryLabel = "Struktur Teks",
            prompt = "Which part of an Analytical Exposition states the speaker's main position at the beginning?",
            options = listOf("Reiteration", "Orientation", "Thesis", "Complication"),
            correctIndex = 2,
            explanation = "Thesis berada di bagian awal untuk memperkenalkan isu dan menyatakan posisi/pendapat utama pembicara."
        ),
        QuizQuestion(
            id = "q2",
            type = QuizQuestionType.AUDIO_MCQ,
            categoryLabel = "Listening & Connective",
            prompt = "Listen to the audio carefully. Which transitional phrase did the speaker say?",
            audioText = "Furthermore, research shows that quality sleep improves student focus.",
            options = listOf("In conclusion", "Furthermore", "For instance", "On the other hand"),
            correctIndex = 1,
            explanation = "Penutur mengucapkan 'Furthermore' untuk menambahkan argumen pendukung yang lebih kuat."
        ),
        QuizQuestion(
            id = "q3",
            type = QuizQuestionType.TEXT_MCQ,
            categoryLabel = "Academic Vocabulary",
            prompt = "Choose the best meaning of the word 'reaffirm' in a concluding statement: \"Therefore, I reaffirm that...\"",
            options = listOf(
                "Menolak pendapat orang lain secara kasar",
                "Menegaskan kembali posisi atau pendapat secara mantap",
                "Mengajukan pertanyaan baru yang belum dibahas",
                "Mengubah topik pembicaraan di akhir pidato"
            ),
            correctIndex = 1,
            explanation = "'Reaffirm' berarti menegaskan kembali pendapat utama pada bagian Reiteration/Conclusion."
        ),
        QuizQuestion(
            id = "q4",
            type = QuizQuestionType.AUDIO_MCQ,
            categoryLabel = "Audio Comprehension",
            prompt = "Listen to the spoken sentence. What is the main topic being argued?",
            audioText = "Single-use plastic cups create non-biodegradable trash in school canteens.",
            options = listOf(
                "School uniform regulations",
                "Reducing plastic waste at school",
                "Online homework deadlines",
                "Using digital textbooks"
            ),
            correctIndex = 1,
            explanation = "Kalimat audio membahas sampah plastik sekali pakai (single-use plastic) di kantin sekolah."
        ),
        QuizQuestion(
            id = "q5",
            type = QuizQuestionType.TEXT_MCQ,
            categoryLabel = "Polite Disagreement",
            prompt = "Which expression shows polite disagreement during a classroom discussion?",
            options = listOf(
                "You are completely wrong about this!",
                "Stop talking, nobody agrees with you.",
                "I see your point, however, we need more evidence.",
                "In conclusion, my opinion is the only fact."
            ),
            correctIndex = 2,
            explanation = "'I see your point, however...' menghargai argumen lawan bicara sebelum menyampaikan perbedaan pendapat."
        ),
        QuizQuestion(
            id = "q6",
            type = QuizQuestionType.AUDIO_MCQ,
            categoryLabel = "Pronunciation & Meaning",
            prompt = "Listen to the academic word pronounced. Which word did you hear?",
            audioText = "Crucial. Another crucial reason is student wellbeing.",
            options = listOf("Casual", "Crucial", "Cultural", "Curious"),
            correctIndex = 1,
            explanation = "'Crucial' (/ˈkruːʃəl/) berarti sangat penting atau krusial dalam menyusun argumen."
        ),
        QuizQuestion(
            id = "q7",
            type = QuizQuestionType.TEXT_MCQ,
            categoryLabel = "Connectives",
            prompt = "Complete the argument: \"Many students bring reusable bottles. _____, canteen trash decreases significantly.\"",
            options = listOf("However", "Consequently", "Although", "Nevertheless"),
            correctIndex = 1,
            explanation = "'Consequently' (akibatnya/oleh karena itu) menunjukkan hubungan sebab-akibat yang logis antar kalimat."
        ),
        QuizQuestion(
            id = "q8",
            type = QuizQuestionType.TEXT_MCQ,
            categoryLabel = "Language Features",
            prompt = "Which grammatical tense is predominantly used in Analytical Exposition texts?",
            options = listOf(
                "Simple Past Tense",
                "Past Continuous Tense",
                "Simple Present Tense",
                "Future Perfect Tense"
            ),
            correctIndex = 2,
            explanation = "Analytical Exposition membahas fakta umum dan opini yang berlaku saat ini sehingga dominan memakai Simple Present Tense."
        ),
        QuizQuestion(
            id = "q9",
            type = QuizQuestionType.AUDIO_MCQ,
            categoryLabel = "Listening Detail",
            prompt = "Listen to the speaker's conclusion. What action is recommended?",
            audioText = "In conclusion, setting daily screen limits protects both our grades and our mental health.",
            options = listOf(
                "Deleting all school applications",
                "Setting daily screen limits",
                "Studying only at midnight",
                "Buying a faster smartphone"
            ),
            correctIndex = 1,
            explanation = "Kesimpulan dalam audio merekomendasikan pembatasan waktu layar harian (setting daily screen limits)."
        ),
        QuizQuestion(
            id = "q10",
            type = QuizQuestionType.TEXT_MCQ,
            categoryLabel = "Reiteration",
            prompt = "Which sentence is the strongest Reiteration for a speech about Mental Health Awareness?",
            options = listOf(
                "Once upon a time, a student felt very stressed before exams.",
                "First, let me explain what mental health means in the dictionary.",
                "Based on these arguments, prioritizing students' mental wellbeing is urgent for every school.",
                "Do you like going to the school canteen during break time?"
            ),
            correctIndex = 2,
            explanation = "Kalimat C menggunakan penanda kesimpulan 'Based on these arguments' dan menegaskan kembali tesis secara kuat."
        )
    )

    val speakUpPrompts: List<SpeakUpPrompt> = listOf(
        SpeakUpPrompt(
            id = "prompt_social_media",
            title = "Wise Social Media Habits for Gen-Z Students",
            indonesianTopic = "Kebiasaan Bijak Bermedia Sosial bagi Pelajar SMA",
            promptQuestion = "Should high school students limit their daily social media use to 1 hour on school days?",
            thesisGuide = "Nyatakan posisimu: Apakah kamu setuju/tidak setuju pembatasan 1 jam media sosial di hari sekolah?",
            argument1Guide = "Argumen 1: Dampak terhadap fokus belajar, manajemen waktu, atau kualitas tidur.",
            argument2Guide = "Argumen 2: Contoh nyata atau bukti (misalnya fitur screen timer atau manfaat digital detox).",
            conclusionGuide = "Penegasan ulang: Ringkas posisimu dengan ungkapan penutup yang tegas.",
            suggestedExpressions = listOf(
                "I strongly believe that...",
                "First of all...",
                "Furthermore, research shows...",
                "In conclusion, it is clear that..."
            )
        ),
        SpeakUpPrompt(
            id = "prompt_plastic_canteen",
            title = "Zero Single-Use Plastic in School Canteens",
            indonesianTopic = "Kantin Sekolah Bebas Plastik Sekali Pakai",
            promptQuestion = "Why must school canteens completely replace single-use plastics with reusable containers?",
            thesisGuide = "Nyatakan pendapatmu tentang urgensi melarang plastik sekali pakai di kantin SMA.",
            argument1Guide = "Argumen 1: Volume sampah harian dan dampaknya pada kebersihan sekolah/lingkungan.",
            argument2Guide = "Argumen 2: Kesehatan siswa (makanan panas dalam plastik) & kebiasaan membawa tumbler.",
            conclusionGuide = "Penegasan ulang: Ajak komunitas sekolah bertindak melalui simpulan kuat.",
            suggestedExpressions = listOf(
                "From my point of view...",
                "In addition to that...",
                "For instance...",
                "Based on these arguments..."
            )
        ),
        SpeakUpPrompt(
            id = "prompt_mental_health",
            title = "Mental Health Support Corner at School",
            indonesianTopic = "Pentingnya Ruang Dukungan Kesehatan Mental di SMA",
            promptQuestion = "Why is an accessible mental health counseling program essential for Grade XI students?",
            thesisGuide = "Buka dengan pernyataan tegas mengapa kesadaran kesehatan mental penting di kelas XI.",
            argument1Guide = "Argumen 1: Beban tugas, ujian, dan tekanan sosial yang dialami remaja.",
            argument2Guide = "Argumen 2: Manfaat peer support atau konselor ramah siswa dalam mencegah burnout.",
            conclusionGuide = "Penegasan ulang: Tegaskan hubungan kesehatan mental dan prestasi belajar.",
            suggestedExpressions = listOf(
                "In my humble opinion...",
                "Another crucial reason is...",
                "I completely agree with the idea that...",
                "Therefore, I reaffirm that..."
            )
        ),
        SpeakUpPrompt(
            id = "prompt_smartphones_class",
            title = "Smartphones in the Classroom: Tool or Distraction?",
            indonesianTopic = "Ponsel di Ruang Kelas: Alat Belajar atau Gangguan?",
            promptQuestion = "Should smartphones be allowed during English lessons for interactive learning?",
            thesisGuide = "Pilih posisi jelas: Mendukung penggunaan terkontrol atau melarang total selama jam pelajaran.",
            argument1Guide = "Argumen 1: Keuntungan/kerugian utama dalam aktivitas belajar di kelas.",
            argument2Guide = "Argumen 2: Antisipasi penyalahgunaan (misalnya aturan guru atau alternatif media).",
            conclusionGuide = "Penegasan ulang: Simpulkan kebijakan terbaik bagi siswa kelas XI.",
            suggestedExpressions = listOf(
                "I am convinced that...",
                "I see your point, however...",
                "First of all...",
                "To sum up..."
            )
        )
    )

    val speakingRubric: List<SpeakingRubricCriterion> = listOf(
        SpeakingRubricCriterion(
            id = "fluency",
            title = "1. Fluency & Coherence",
            weightLabel = "25%",
            level4 = "Berbicara lancar dengan tempo alami (110–140 WPM), jeda logis, tanpa keraguan berulang.",
            level3 = "Cukup lancar, sesekali berpikir mencari kata namun alur argumen tetap mudah diikuti.",
            level2 = "Sering berhenti/ragu-ragu sehingga alur argumen terkadang terputus.",
            level1 = "Sangat terputus-putus, banyak jeda panjang yang menghambat pemahaman."
        ),
        SpeakingRubricCriterion(
            id = "pronunciation",
            title = "2. Pronunciation & Intonation",
            weightLabel = "25%",
            level4 = "Pelafalan jelas, penekanan kata tepat, dan intonasi naik-turun mendukung persuasi.",
            level3 = "Pelafalan umumnya jelas meski ada sedikit aksen atau kesalahan bunyi minor.",
            level2 = "Beberapa kesalahan pelafalan kata kunci membuat pendengar perlu menebak.",
            level1 = "Pelafalan sering tidak jelas sehingga makna kalimat sulit dipahami."
        ),
        SpeakingRubricCriterion(
            id = "vocabulary",
            title = "3. Vocabulary & Expressions",
            weightLabel = "25%",
            level4 = "Menggunakan variasi ungkapan Analytical Exposition (opinion, connectives, conclusion) secara tepat.",
            level3 = "Menggunakan beberapa ungkapan opini dan kata hubung dasar dengan tepat.",
            level2 = "Kosakata masih terbatas dan cenderung mengulang kata penghubung yang sama.",
            level1 = "Sangat terbatas, tidak menggunakan penanda struktur argumen lisan."
        ),
        SpeakingRubricCriterion(
            id = "content",
            title = "4. Content & Argument Structure",
            weightLabel = "25%",
            level4 = "Memuat Thesis jelas, minimal 2 argumen kuat beserta contoh, dan Reiteration yang padu.",
            level3 = "Struktur lengkap namun salah satu argumen atau contoh masih kurang mendalam.",
            level2 = "Hanya menyampaikan opini tanpa dukungan alasan yang jelas atau tanpa simpulan.",
            level1 = "Topik tidak terarah dan struktur Analytical Exposition belum terbentuk."
        )
    )

    val reflectionChecklistItems: List<Pair<String, String>> = listOf(
        "ref_thesis" to "Saya mampu membuka pendapat dengan ungkapan Thesis yang jelas (mis. 'I strongly believe that...').",
        "ref_connectives" to "Saya menggunakan kata hubung logis (First of all, Furthermore, Therefore) saat berargumen.",
        "ref_pronunciation" to "Saya melatih pelafalan dan intonasi melalui fitur Audio Speaker & Watch & Mimic.",
        "ref_confidence" to "Saya berani merekam argumen lisan Bahasa Inggris selama 1–2 menit secara mandiri."
    )
}
