package com.example.data

import com.example.model.AcademicSite
import com.example.model.AcademicSubject
import com.example.model.SubjectCategory
import com.example.model.SubjectIconType

object SubjectCatalog {

    val researchPortalSites: List<AcademicSite> = listOf(
        AcademicSite("Wikipedia", "Free encyclopedia across every discipline", "https://en.wikipedia.org/wiki/Main_Page"),
        AcademicSite("Khan Academy", "Interactive math, science & humanities lessons", "https://www.khanacademy.org"),
        AcademicSite("MIT OpenCourseWare", "University lecture notes & problem sets", "https://ocw.mit.edu"),
        AcademicSite("PhET Simulations", "Interactive physics & chemistry labs", "https://phet.colorado.edu"),
        AcademicSite("NASA Science", "Space, Earth & astrophysics discoveries", "https://science.nasa.gov"),
        AcademicSite("PubMed Central", "Biomedical & life sciences archive", "https://pmc.ncbi.nlm.nih.gov"),
        AcademicSite("Project Gutenberg", "70,000+ free classic books & literature", "https://www.gutenberg.org"),
        AcademicSite("WolframAlpha", "Computational math & science engine", "https://www.wolframalpha.com")
    )

    val allSubjects: List<AcademicSubject> = listOf(
        // STEM
        AcademicSubject(
            id = "mathematics",
            name = "Mathematics",
            tagline = "Algebra, calculus, geometry, probability & proofs",
            category = SubjectCategory.STEM,
            iconType = SubjectIconType.MATH,
            topics = listOf("Linear Algebra", "Calculus & Derivatives", "Quadratic Equations", "Probability & Statistics", "Trigonometry"),
            starterQuestions = listOf(
                "Explain why the derivative of x² is 2x intuitively",
                "Walk me through solving a quadratic equation by completing the square",
                "How does Bayes' theorem work with a real example?"
            ),
            researchSites = listOf(
                AcademicSite("Khan Academy Math", "Structured video & practice paths", "https://www.khanacademy.org/math"),
                AcademicSite("Wolfram MathWorld", "Comprehensive math encyclopedia", "https://mathworld.wolfram.com")
            )
        ),
        AcademicSubject(
            id = "physics",
            name = "Physics",
            tagline = "Mechanics, thermodynamics, electromagnetism & quantum",
            category = SubjectCategory.STEM,
            iconType = SubjectIconType.PHYSICS,
            topics = listOf("Newtonian Mechanics", "Electricity & Magnetism", "Waves & Optics", "Thermodynamics", "Quantum Basics"),
            starterQuestions = listOf(
                "Explain conservation of momentum with an everyday collision",
                "What is the difference between voltage, current, and resistance?",
                "How does time dilation work in special relativity?"
            ),
            researchSites = listOf(
                AcademicSite("PhET Physics Labs", "Interactive simulations", "https://phet.colorado.edu/en/simulations/filter?subjects=physics"),
                AcademicSite("HyperPhysics", "Concept maps for physics topics", "http://hyperphysics.phy-astr.gsu.edu/hbase/hframe.html")
            )
        ),
        AcademicSubject(
            id = "chemistry",
            name = "Chemistry",
            tagline = "Atomic structure, reactions, organic & stoichiometry",
            category = SubjectCategory.STEM,
            iconType = SubjectIconType.CHEMISTRY,
            topics = listOf("Periodic Table Trends", "Chemical Bonding", "Stoichiometry", "Acids & Bases", "Organic Chemistry"),
            starterQuestions = listOf(
                "How do ionic and covalent bonds differ?",
                "Teach me step-by-step how to balance redox equations",
                "Why does pH use a logarithmic scale?"
            ),
            researchSites = listOf(
                AcademicSite("ChemLibreTexts", "Open-access chemistry textbooks", "https://chem.libretexts.org"),
                AcademicSite("Royal Society Periodic Table", "Interactive element profiles", "https://www.rsc.org/periodic-table")
            )
        ),
        AcademicSubject(
            id = "biology",
            name = "Biology",
            tagline = "Cells, genetics, evolution, anatomy & ecosystems",
            category = SubjectCategory.STEM,
            iconType = SubjectIconType.BIOLOGY,
            topics = listOf("Cell Structure & Mitosis", "DNA & Protein Synthesis", "Genetics & Inheritance", "Human Physiology", "Ecology & Evolution"),
            starterQuestions = listOf(
                "Compare photosynthesis and cellular respiration",
                "How does mRNA translate into a protein?",
                "Explain natural selection with a clear example"
            ),
            researchSites = listOf(
                AcademicSite("Khan Academy Biology", "Cells to ecosystems", "https://www.khanacademy.org/science/biology"),
                AcademicSite("PubMed Central", "Peer-reviewed biology research", "https://pmc.ncbi.nlm.nih.gov")
            )
        ),
        AcademicSubject(
            id = "computer_science",
            name = "Computer Science",
            tagline = "Algorithms, data structures, Python, Kotlin & AI",
            category = SubjectCategory.STEM,
            iconType = SubjectIconType.COMPUTER_SCIENCE,
            topics = listOf("Algorithms & Big-O", "Data Structures", "Python Fundamentals", "Object-Oriented Design", "Machine Learning Basics"),
            starterQuestions = listOf(
                "Explain Big-O notation with O(1), O(log n), and O(n²)",
                "How does a binary search tree work?",
                "Teach me recursion by solving factorial and Fibonacci"
            ),
            researchSites = listOf(
                AcademicSite("MDN Web Docs", "Web & programming reference", "https://developer.mozilla.org"),
                AcademicSite("CS50 OpenCourseWare", "Harvard CS foundations", "https://cs50.harvard.edu")
            )
        ),
        AcademicSubject(
            id = "astronomy",
            name = "Astronomy & Earth",
            tagline = "Stars, exoplanets, geology, climate & cosmology",
            category = SubjectCategory.STEM,
            iconType = SubjectIconType.ASTRONOMY,
            topics = listOf("Solar System Dynamics", "Stellar Evolution", "Black Holes & Cosmology", "Plate Tectonics", "Climate Systems"),
            starterQuestions = listOf(
                "How do stars fuse elements and form supernovae?",
                "What causes Earth's seasons and ocean tides?",
                "How do astronomers detect exoplanets?"
            ),
            researchSites = listOf(
                AcademicSite("NASA Science", "Missions & planetary data", "https://science.nasa.gov"),
                AcademicSite("ESA Space Science", "European Space Agency portal", "https://www.esa.int/Science_Exploration")
            )
        ),

        // Humanities & Social Sciences
        AcademicSubject(
            id = "world_history",
            name = "World History",
            tagline = "Ancient civilizations, revolutions & modern global eras",
            category = SubjectCategory.HUMANITIES,
            iconType = SubjectIconType.HISTORY,
            topics = listOf("Ancient Civilizations", "Silk Road & Trade", "Renaissance & Enlightenment", "Industrial Revolution", "20th Century Geopolitics"),
            starterQuestions = listOf(
                "What were the main causes and consequences of the Industrial Revolution?",
                "Compare the Roman Republic and Roman Empire",
                "How did the printing press reshape Europe?"
            ),
            researchSites = listOf(
                AcademicSite("World History Encyclopedia", "Peer-reviewed historical articles", "https://www.worldhistory.org"),
                AcademicSite("Wikipedia History Portal", "Timelines and primary context", "https://en.wikipedia.org/wiki/Portal:History")
            )
        ),
        AcademicSubject(
            id = "geography",
            name = "Geography",
            tagline = "Physical landscapes, cartography, cultures & urbanization",
            category = SubjectCategory.HUMANITIES,
            iconType = SubjectIconType.GEOGRAPHY,
            topics = listOf("Biomes & Climates", "Population & Migration", "Cartography & GIS", "River & Mountain Systems", "Urban Geography"),
            starterQuestions = listOf(
                "Why do rain shadows form behind mountain ranges?",
                "Explain the demographic transition model",
                "How do ocean currents regulate regional climates?"
            ),
            researchSites = listOf(
                AcademicSite("National Geographic Education", "Maps & Earth systems", "https://education.nationalgeographic.org"),
                AcademicSite("CIA World Factbook", "Country profiles & geography", "https://www.cia.gov/the-world-factbook")
            )
        ),
        AcademicSubject(
            id = "literature",
            name = "Literature & Writing",
            tagline = "Literary analysis, essay craft, poetry & world classics",
            category = SubjectCategory.HUMANITIES,
            iconType = SubjectIconType.LITERATURE,
            topics = listOf("Thesis & Essay Structure", "Literary Devices", "Shakespeare & Drama", "Modern World Novels", "Poetry & Meter"),
            starterQuestions = listOf(
                "How do I write a strong argumentative thesis statement?",
                "Explain dramatic irony with examples from classic literature",
                "Break down the structure of a Shakespearean sonnet"
            ),
            researchSites = listOf(
                AcademicSite("Project Gutenberg", "Full-text literary classics", "https://www.gutenberg.org"),
                AcademicSite("Poetry Foundation", "Poems & poet biographies", "https://www.poetryfoundation.org")
            )
        ),
        AcademicSubject(
            id = "philosophy",
            name = "Philosophy & Ethics",
            tagline = "Logic, epistemology, ethics & great thinkers",
            category = SubjectCategory.HUMANITIES,
            iconType = SubjectIconType.PHILOSOPHY,
            topics = listOf("Formal & Informal Logic", "Virtue & Utilitarian Ethics", "Ancient Greek Philosophy", "Epistemology", "AI & Modern Ethics"),
            starterQuestions = listOf(
                "Contrast utilitarianism, deontology, and virtue ethics",
                "What are the most common logical fallacies to avoid?",
                "Explain Plato's Allegory of the Cave"
            ),
            researchSites = listOf(
                AcademicSite("Stanford Encyclopedia of Philosophy", "Academic philosophy reference", "https://plato.stanford.edu"),
                AcademicSite("Internet Encyclopedia of Philosophy", "Accessible philosophy guides", "https://iep.utm.edu")
            )
        ),
        AcademicSubject(
            id = "economics",
            name = "Economics",
            tagline = "Microeconomics, macroeconomics, markets & policy",
            category = SubjectCategory.HUMANITIES,
            iconType = SubjectIconType.ECONOMICS,
            topics = listOf("Supply & Demand", "Inflation & Monetary Policy", "GDP & Growth", "Game Theory", "International Trade"),
            starterQuestions = listOf(
                "How do interest rate hikes affect inflation and employment?",
                "Explain opportunity cost and comparative advantage",
                "What is the Prisoner's Dilemma in game theory?"
            ),
            researchSites = listOf(
                AcademicSite("CORE Econ", "Open-access economics textbook", "https://www.core-econ.org"),
                AcademicSite("Khan Academy Economics", "Micro and macro tutorials", "https://www.khanacademy.org/economics-finance-domain")
            )
        ),
        AcademicSubject(
            id = "psychology",
            name = "Psychology",
            tagline = "Cognition, memory, behavior, neuroscience & development",
            category = SubjectCategory.HUMANITIES,
            iconType = SubjectIconType.PSYCHOLOGY,
            topics = listOf("Memory & Learning", "Cognitive Biases", "Classical & Operant Conditioning", "Brain & Neurotransmitters", "Social Psychology"),
            starterQuestions = listOf(
                "How does spaced repetition strengthen long-term memory?",
                "Compare classical and operant conditioning",
                "Explain confirmation bias and anchoring with examples"
            ),
            researchSites = listOf(
                AcademicSite("Simply Psychology", "Core theories & studies", "https://www.simplypsychology.org"),
                AcademicSite("OpenStax Psychology", "Free college textbook", "https://openstax.org/details/books/psychology-2e")
            )
        ),
        AcademicSubject(
            id = "civics",
            name = "Civics & Law",
            tagline = "Constitutions, governance, human rights & legal systems",
            category = SubjectCategory.HUMANITIES,
            iconType = SubjectIconType.CIVICS,
            topics = listOf("Separation of Powers", "Constitutional Rights", "Comparative Governments", "International Law", "Public Policy Analysis"),
            starterQuestions = listOf(
                "How do checks and balances prevent concentration of power?",
                "Compare parliamentary and presidential democracies",
                "How does judicial review work?"
            ),
            researchSites = listOf(
                AcademicSite("Wikipedia Law Portal", "Legal concepts & history", "https://en.wikipedia.org/wiki/Portal:Law"),
                AcademicSite("Cornell LII", "Legal Information Institute", "https://www.law.cornell.edu")
            )
        ),

        // Languages
        AcademicSubject(
            id = "spanish",
            name = "Spanish",
            tagline = "Conversational fluency, verb tenses & Hispanic culture",
            category = SubjectCategory.LANGUAGES,
            iconType = SubjectIconType.LANGUAGE_SPANISH,
            topics = listOf("Ser vs. Estar", "Preterite vs. Imperfect", "Subjunctive Mood", "Everyday Conversation", "Travel & Idioms"),
            starterQuestions = listOf(
                "Explain when to use 'ser' vs 'estar' with clear examples",
                "Practice a short cafe conversation with me in Spanish",
                "Teach me the 15 most useful Spanish irregular verbs"
            ),
            researchSites = listOf(
                AcademicSite("SpanishDict Grammar", "Verb conjugations & guides", "https://www.spanishdict.com/guide"),
                AcademicSite("RAE Dictionary", "Real Academia Española", "https://dle.rae.es")
            )
        ),
        AcademicSubject(
            id = "french",
            name = "French",
            tagline = "Pronunciation, grammar, reading & Francophone culture",
            category = SubjectCategory.LANGUAGES,
            iconType = SubjectIconType.LANGUAGE_FRENCH,
            topics = listOf("Pronunciation & Liaison", "Passé Composé vs. Imparfait", "Pronouns & Articles", "Conversational Dialogues", "French Idioms"),
            starterQuestions = listOf(
                "Explain passé composé vs imparfait with memory tips",
                "Teach me essential French greetings and polite phrases",
                "How do French nasal vowels work?"
            ),
            researchSites = listOf(
                AcademicSite("Lawless French", "Grammar & vocabulary guides", "https://www.lawlessfrench.com"),
                AcademicSite("TV5MONDE Apprendre", "French listening exercises", "https://apprendre.tv5monde.com")
            )
        ),
        AcademicSubject(
            id = "mandarin",
            name = "Mandarin Chinese",
            tagline = "Tones, Pinyin, Hanzi characters & daily dialogue",
            category = SubjectCategory.LANGUAGES,
            iconType = SubjectIconType.LANGUAGE_MANDARIN,
            topics = listOf("Four Tones & Pinyin", "Radical System & Hanzi", "Measure Words", "Essential Sentence Patterns", "Daily Conversation"),
            starterQuestions = listOf(
                "Teach me the 4 Mandarin tones with tone-pair examples",
                "Explain how Chinese character radicals convey meaning",
                "How do measure words like 个 (gè) and 本 (běn) work?"
            ),
            researchSites = listOf(
                AcademicSite("Arch Chinese", "Character stroke order & radicals", "https://www.archchinese.com"),
                AcademicSite("MDBG Dictionary", "Chinese-English lookup", "https://www.mdbg.net/chinese/dictionary")
            )
        ),
        AcademicSubject(
            id = "japanese",
            name = "Japanese",
            tagline = "Hiragana, Katakana, Kanji, particles & polite speech",
            category = SubjectCategory.LANGUAGES,
            iconType = SubjectIconType.LANGUAGE_JAPANESE,
            topics = listOf("Hiragana & Katakana", "Core Particles (は/が/を/に)", "Verb Conjugation & Te-form", "Keigo Polite Forms", "Essential Kanji"),
            starterQuestions = listOf(
                "Explain the difference between particles は (wa) and が (ga)",
                "How do I form the te-form of Japanese verbs?",
                "Quiz me on 10 essential Hiragana characters"
            ),
            researchSites = listOf(
                AcademicSite("Tae Kim's Guide", "Japanese grammar reference", "https://guidetojapanese.org/learn"),
                AcademicSite("Jisho.org", "Japanese dictionary & kanji", "https://jisho.org")
            )
        ),
        AcademicSubject(
            id = "english_rhetoric",
            name = "English & Rhetoric",
            tagline = "Grammar precision, vocabulary, speaking & academic style",
            category = SubjectCategory.LANGUAGES,
            iconType = SubjectIconType.ENGLISH_RHETORIC,
            topics = listOf("Active vs. Passive Voice", "Punctuation Mastery", "Rhetorical Appeals", "Academic Vocabulary", "Editing & Clarity"),
            starterQuestions = listOf(
                "Explain ethos, pathos, and logos in persuasive writing",
                "How do I use semicolons, colons, and em-dashes properly?",
                "Help me polish a paragraph for clarity and conciseness"
            ),
            researchSites = listOf(
                AcademicSite("Purdue OWL", "Academic writing & citation guide", "https://owl.purdue.edu"),
                AcademicSite("Merriam-Webster", "Dictionary & usage notes", "https://www.merriam-webster.com")
            )
        ),
        AcademicSubject(
            id = "bengali_language",
            name = "Bengali (বাংলা)",
            tagline = "বর্ণমালা, ব্যাকরণ, সাহিত্য, রচনা ও শুদ্ধ উচ্চারণ",
            category = SubjectCategory.LANGUAGES,
            iconType = SubjectIconType.LANGUAGE_BENGALI,
            topics = listOf("স্বরবর্ণ ও ব্যঞ্জনবর্ণ", "বাংলা ব্যাকরণ ও সমাস", "সন্ধি ও কারক", "রবীন্দ্র ও নজরুল সাহিত্য", "প্রবন্ধ ও চিঠিপত্র রচনা"),
            starterQuestions = listOf(
                "সন্ধি ও সমাসের মধ্যে মূল পার্থক্য উদাহরণসহ সহজভাবে বোঝাও",
                "বাংলা কারক ও বিভক্তি নির্ণয়ের সহজ কৌশল শেখাও",
                "একটি ভালো বাংলা প্রবন্ধ লেখার ধাপগুলো কী কী?"
            ),
            researchSites = listOf(
                AcademicSite("বাংলা উইকিপিডিয়া", "বাংলা জ্ঞানকোষ ও সাহিত্য তথ্য", "https://bn.wikipedia.org"),
                AcademicSite("বাংলাদেশ জাতীয় তথ্য বাতায়ন", "ভাষা ও সংস্কৃতি সম্পদ", "https://bangladesh.gov.bd")
            )
        ),
        AcademicSubject(
            id = "urdu_language",
            name = "Urdu (اردو)",
            tagline = "حروف تہجی، قواعد، غزل، نثر اور شستہ تحریر",
            category = SubjectCategory.LANGUAGES,
            iconType = SubjectIconType.LANGUAGE_URDU,
            topics = listOf("حروف تہجی اور اعراب", "اردو قواعد و انشا", "اسماء اور افعال", "غزل اور نظم کی تشریح", "غالب و اقبال کا ادب"),
            starterQuestions = listOf(
                "اردو میں مذکر اور مؤنث پہچاننے کے بنیادی اصول سکھائیں",
                "غزل اور نظم کے درمیان بنیادی فرق مثالوں سے سمجھائیں",
                "علامہ اقبال اور مرزا غالب کے اسلوب کا تعارف کروائیں"
            ),
            researchSites = listOf(
                AcademicSite("Rekhta Urdu", "Urdu poetry, dictionary & prose", "https://www.rekhta.org"),
                AcademicSite("اردو ویکیپیڈیا", "Urdu encyclopedia & literature", "https://ur.wikipedia.org")
            )
        ),
        AcademicSubject(
            id = "persian_language",
            name = "Persian (فارسی)",
            tagline = "الفبا، دستور زبان، گلستان سعدی، شعر و مکالمه روزمره",
            category = SubjectCategory.LANGUAGES,
            iconType = SubjectIconType.LANGUAGE_PERSIAN,
            topics = listOf("الفبا و تلفظ فارسی", "ساختار جمله و افعال", "اضافه و صفات", "شعر حافظ، سعدی و مولانا", "نگارش و مکالمه روزمره"),
            starterQuestions = listOf(
                "قواعد کسره اضافه در زبان فارسی را با مثال آموزش بده",
                "تفاوت زمان حال ساده و ماضی در فارسی چیست؟",
                "گزیده‌ای از گلستان سعدی و دیوان حافظ را شرح بده"
            ),
            researchSites = listOf(
                AcademicSite("ویکی‌پدیای فارسی", "دانشنامه آزاد فارسی", "https://fa.wikipedia.org"),
                AcademicSite("گنجور", "آرشیو کامل شعر کلاسیک فارسی", "https://ganjoor.net")
            )
        ),

        // Arts & Practical Skills
        AcademicSubject(
            id = "music_theory",
            name = "Music Theory",
            tagline = "Scales, harmony, rhythm, ear training & composition",
            category = SubjectCategory.ARTS_SKILLS,
            iconType = SubjectIconType.MUSIC,
            topics = listOf("Circle of Fifths", "Intervals & Chords", "Rhythm & Time Signatures", "Chord Progressions", "Counterpoint & Form"),
            starterQuestions = listOf(
                "Explain the Circle of Fifths and how to memorize key signatures",
                "Why does a V7 chord resolve so strongly to I?",
                "Compare major, natural minor, and Dorian scales"
            ),
            researchSites = listOf(
                AcademicSite("musictheory.net", "Interactive theory lessons", "https://www.musictheory.net/lessons"),
                AcademicSite("Open Music Theory", "Open-source music curriculum", "https://viva.pressbooks.pub/openmusictheory")
            )
        ),
        AcademicSubject(
            id = "art_history",
            name = "Art History",
            tagline = "Visual analysis, movements, architecture & design",
            category = SubjectCategory.ARTS_SKILLS,
            iconType = SubjectIconType.ART_HISTORY,
            topics = listOf("Renaissance Perspective", "Impressionism & Color", "Modernism & Bauhaus", "World Architecture", "Visual Composition"),
            starterQuestions = listOf(
                "How did linear perspective transform Renaissance painting?",
                "Compare Impressionism and Post-Impressionism",
                "Explain the core principles of Bauhaus design"
            ),
            researchSites = listOf(
                AcademicSite("Smarthistory", "Free art history essays & guides", "https://smarthistory.org"),
                AcademicSite("The Met Heilbrunn Timeline", "Art history timeline", "https://www.metmuseum.org/toah")
            )
        ),
        AcademicSubject(
            id = "financial_literacy",
            name = "Financial Literacy",
            tagline = "Budgeting, compound interest, investing & taxes",
            category = SubjectCategory.ARTS_SKILLS,
            iconType = SubjectIconType.FINANCE,
            topics = listOf("Compound Interest", "Budgeting Frameworks", "Index Funds & Risk", "Credit & Debt", "Taxes & Retirement"),
            starterQuestions = listOf(
                "Show me how compound interest grows $100/month over 30 years",
                "Compare Roth vs Traditional retirement accounts",
                "How do credit scores get calculated?"
            ),
            researchSites = listOf(
                AcademicSite("Khan Academy Personal Finance", "Free personal finance lessons", "https://www.khanacademy.org/college-careers-more/personal-finance"),
                AcademicSite("Investor.gov", "SEC financial education", "https://www.investor.gov")
            )
        ),

        // Arabic Studies (All Arabic Subjects)
        AcademicSubject(
            id = "arabic_language",
            name = "Arabic Language (العربية)",
            tagline = "Alphabet, harakat, reading, writing & Modern Standard Arabic",
            category = SubjectCategory.ARABIC_STUDIES,
            iconType = SubjectIconType.ARABIC_LANGUAGE,
            topics = listOf("Arabic Alphabet & Shapes", "Harakat & Tashkeel (الحركات)", "Nominal & Verbal Sentences", "Reading Comprehension", "Modern Standard Arabic (الفصحى)"),
            starterQuestions = listOf(
                "Teach me how Arabic letters change shape at the start, middle, and end of a word",
                "Explain short vowels (Fatha, Kasra, Damma) and Tanween with examples",
                "Help me practice a polite Arabic introduction in Fusha"
            ),
            researchSites = listOf(
                AcademicSite("Aljazeera Learning Arabic", "Interactive Arabic lessons by level", "https://learning.aljazeera.net"),
                AcademicSite("Almaany Dictionary", "Comprehensive Arabic-English dictionary", "https://www.almaany.com")
            )
        ),
        AcademicSubject(
            id = "arabic_grammar",
            name = "Arabic Grammar (النحو والصرف)",
            tagline = "Nahw syntax, I'rab case endings, Sarf morphology & root patterns",
            category = SubjectCategory.ARABIC_STUDIES,
            iconType = SubjectIconType.ARABIC_GRAMMAR,
            topics = listOf("Mubtada & Khabar (المبتدأ والخبر)", "Fa'il & Maf'ul Bih (الفاعل والمفعول)", "Kana & Inna Sisters (كان وإنّ)", "Trilateral Root & Awzan (الأوزان)", "I'rab Case Endings (الإعراب)"),
            starterQuestions = listOf(
                "Explain I'rab (المرفوع والمنصوب والمجرور) in simple steps",
                "How do the 10 Arabic verb forms (الأوزان) change a 3-letter root's meaning?",
                "Teach me the rules of Kana (كان وأخواتها) vs Inna (إنّ وأخواتها)"
            ),
            researchSites = listOf(
                AcademicSite("Arabic Wikipedia — Nahw", "Arabic syntax reference", "https://ar.wikipedia.org/wiki/%D8%B9%D9%84%D9%85_%D8%A7%D9%84%D9%86%D8%AD%D9%88"),
                AcademicSite("Mawdoo3 Arabic Grammar", "Structured Arabic grammar guides", "https://mawdoo3.com")
            )
        ),
        AcademicSubject(
            id = "arabic_rhetoric",
            name = "Arabic Rhetoric (البلاغة)",
            tagline = "Ilm al-Bayan, al-Ma'ani, al-Badi', metaphor & eloquence",
            category = SubjectCategory.ARABIC_STUDIES,
            iconType = SubjectIconType.ARABIC_RHETORIC,
            topics = listOf("Tashbih & Simile (التشبيه)", "Isti'arah & Metaphor (الاستعارة)", "Kinayah & Metonymy (الكناية)", "Ilm al-Ma'ani (علم المعاني)", "Ilm al-Badi' & Jinas (البديع والجناس)"),
            starterQuestions = listOf(
                "Explain the difference between Tashbih (التشبيه) and Isti'arah (الاستعارة) with poetic examples",
                "What are the three branches of Arabic Balaghah?",
                "Give examples of Tibaq (الطباق) and Jinas (الجناس) in Arabic prose"
            ),
            researchSites = listOf(
                AcademicSite("Arabic Wikipedia — Balaghah", "Foundations of Arabic rhetoric", "https://ar.wikipedia.org/wiki/%D8%A8%D9%84%D8%A7%D8%BA%D8%A9"),
                AcademicSite("Aldiwan Poetry", "Classical & modern Arabic poetry archive", "https://www.aldiwan.net")
            )
        ),
        AcademicSubject(
            id = "arabic_literature",
            name = "Arabic Literature (الأدب العربي)",
            tagline = "Pre-Islamic Mu'allaqat, classical prose, Andalusian & modern works",
            category = SubjectCategory.ARABIC_STUDIES,
            iconType = SubjectIconType.ARABIC_LITERATURE,
            topics = listOf("Pre-Islamic Poetry (الشعر الجاهلي)", "Abbasid Literary Golden Age", "Andalusian Muwashahat (الموشحات)", "Arabic Meters & Arud (العروض)", "Modern Arabic Novels & Poetry"),
            starterQuestions = listOf(
                "Introduce the Mu'allaqat (المعلقات) and why they are celebrated in Arabic poetry",
                "Who were the major poets of the Abbasid era like Al-Mutanabbi?",
                "How do Andalusian Muwashahat differ from classical Qasida form?"
            ),
            researchSites = listOf(
                AcademicSite("Aldiwan Encyclopedia", "Arabic poets and classical verses", "https://www.aldiwan.net"),
                AcademicSite("Hindawi Foundation", "Free Arabic literature & books", "https://www.hindawi.org")
            )
        ),
        AcademicSubject(
            id = "arabic_calligraphy",
            name = "Arabic Calligraphy (الخط العربي)",
            tagline = "Naskh, Thuluth, Ruq'ah, Diwani, Kufic proportions & penmanship",
            category = SubjectCategory.ARABIC_STUDIES,
            iconType = SubjectIconType.ARABIC_CALLIGRAPHY,
            topics = listOf("Naskh Script (خط النسخ)", "Ruq'ah Daily Script (خط الرقعة)", "Thuluth Monumental Script (الثلث)", "Diwani & Kufic Styles", "Qalam Angles & Nuqta Proportions"),
            starterQuestions = listOf(
                "Compare Naskh (النسخ) and Ruq'ah (الرقعة) for everyday Arabic handwriting",
                "How does the dot system (النقطة) establish proportions in Arabic calligraphy?",
                "Tell me the history of Kufic and Thuluth architectural scripts"
            ),
            researchSites = listOf(
                AcademicSite("Arabic Wikipedia — Calligraphy", "History and styles of Arabic script", "https://ar.wikipedia.org/wiki/%D8%AE%D8%B7_%D8%B9%D8%B1%D8%A8%D9%8A"),
                AcademicSite("Wikipedia Islamic Calligraphy", "Overview of major scripts", "https://en.wikipedia.org/wiki/Arabic_calligraphy")
            )
        ),
        AcademicSubject(
            id = "quran_tajweed",
            name = "Quran & Tajweed (القرآن والتجويد)",
            tagline = "Makharij articulation, Noon/Meem rules, Madd & Tafsir study",
            category = SubjectCategory.ARABIC_STUDIES,
            iconType = SubjectIconType.QURAN_TAJWEED,
            topics = listOf("Makharij al-Huruf (مخارج الحروف)", "Noon Sakinah & Tanween Rules", "Meem Sakinah Rules", "Rules of Madd (أحكام المد)", "Foundations of Tafsir & Vocabulary"),
            starterQuestions = listOf(
                "Explain the 4 rules of Noon Sakinah and Tanween (الإظهار والإدغام والإقلاب والإخفاء)",
                "Where are the main articulation points (Makharij) of Arabic letters?",
                "Explain Qalqalah (القلقلة) and its five letters with clear examples"
            ),
            researchSites = listOf(
                AcademicSite("Quran.com", "Quran text, translations & Tafsir", "https://quran.com"),
                AcademicSite("KSU Electronic Moshaf", "King Saud University Quran & Tafsir", "https://quran.ksu.edu.sa")
            )
        ),
        AcademicSubject(
            id = "islamic_studies",
            name = "Islamic Studies (التربية الإسلامية)",
            tagline = "Aqeedah, Seerah, Hadith sciences, Fiqh principles & ethics",
            category = SubjectCategory.ARABIC_STUDIES,
            iconType = SubjectIconType.ISLAMIC_STUDIES,
            topics = listOf("Prophetic Seerah (السيرة النبوية)", "Pillars & Ethics (الأخلاق والعبادات)", "Usul al-Fiqh Foundations", "Hadith Terminology (مصطلح الحديث)", "Islamic Civilization & Values"),
            starterQuestions = listOf(
                "Summarize the key milestones of the Seerah in Makkah and Madinah",
                "Explain the five Maqasid al-Shariah (higher objectives of Islamic law)",
                "How do scholars classify Sahih, Hasan, and Da'if Hadith?"
            ),
            researchSites = listOf(
                AcademicSite("Sunnah.com", "Hadith collections with Arabic & English", "https://sunnah.com"),
                AcademicSite("Arabic Wikipedia — Islamic Studies", "Reference on Islamic sciences", "https://ar.wikipedia.org/wiki/%D8%B9%D9%84%D9%88%D9%85_%D8%A5%D8%B3%D9%84%D8%A7%D9%85%D9%8A%D8%A9")
            )
        ),
        AcademicSubject(
            id = "arab_history",
            name = "Arab History (التاريخ العربي)",
            tagline = "Arabian Peninsula, Baghdad House of Wisdom, Al-Andalus & modern era",
            category = SubjectCategory.ARABIC_STUDIES,
            iconType = SubjectIconType.ARAB_HISTORY,
            topics = listOf("Early Arab Kingdoms & Trade", "Umayyad & Abbasid Eras", "House of Wisdom & Science (بيت الحكمة)", "Al-Andalus Civilization", "Modern Arab World & Nahda"),
            starterQuestions = listOf(
                "How did Baghdad's House of Wisdom (بيت الحكمة) advance algebra, optics, and medicine?",
                "Explain the cultural and scientific legacy of Al-Andalus",
                "What was the 19th-century Arab Nahda (النهضة) renaissance?"
            ),
            researchSites = listOf(
                AcademicSite("Arabic Wikipedia — Arab History", "Comprehensive historical timelines", "https://ar.wikipedia.org/wiki/%D8%AA%D8%A7%D8%B1%D9%8A%D8%AE_%D8%A7%D9%84%D8%B9%D8%B1%D8%A8"),
                AcademicSite("1001 Inventions", "Golden Age of Arab & Muslim science", "https://www.1001inventions.com")
            )
        ),
        AcademicSubject(
            id = "arabic_dialects",
            name = "Arabic Dialects (اللهجات العربية)",
            tagline = "Levantine, Egyptian, Gulf & Maghrebi conversational Arabic",
            category = SubjectCategory.ARABIC_STUDIES,
            iconType = SubjectIconType.ARABIC_DIALECTS,
            topics = listOf("Egyptian Arabic (المصرية)", "Levantine Arabic (الشامية)", "Gulf / Khaleeji Arabic (الخليجية)", "Maghrebi Arabic (المغاربية)", "Fusha vs. Spoken Comparison"),
            starterQuestions = listOf(
                "Compare how 'How are you?' and 'What do you want?' are said in Egyptian, Levantine, and Gulf Arabic",
                "Help me roleplay ordering food in Levantine Arabic",
                "What are the main pronunciation shifts between Fusha and spoken dialects?"
            ),
            researchSites = listOf(
                AcademicSite("Living Arabic", "Dialect & MSA dictionary", "https://www.livingarabic.com"),
                AcademicSite("Arabic Wikipedia — Dialects", "Linguistic map of Arabic dialects", "https://ar.wikipedia.org/wiki/%D9%84%D9%87%D8%AC%D8%A7%D8%AA_%D8%B9%D8%B1%D8%A8%D9%8A%D8%A9")
            )
        )
    )

    fun findById(id: String?): AcademicSubject? = allSubjects.find { it.id == id }
}
