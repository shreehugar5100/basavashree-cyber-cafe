package com.example.data

import com.example.model.LocalizedText
import java.util.Calendar

data class MotivationalThought(
    val id: Int,
    val quote: LocalizedText,
    val author: LocalizedText,
    val category: LocalizedText
)

object DailyThoughtsCatalog {

    val thoughts: List<MotivationalThought> = listOf(
        MotivationalThought(
            id = 1,
            quote = LocalizedText(
                en = "Dream is not that which you see while sleeping; it is something that does not let you sleep.",
                kn = "ನಿದ್ದೆಯಲ್ಲಿ ಕಾಣುವುದು ಕನಸಲ್ಲ, ನಿಮ್ಮನ್ನು ನಿದ್ದೆ ಮಾಡಲು ಬಿಡದಿರುವುದೇ ನಿಜವಾದ ಕನಸು."
            ),
            author = LocalizedText("Dr. A.P.J. Abdul Kalam", "ಡಾ. ಎ.ಪಿ.ಜೆ. ಅಬ್ದುಲ್ ಕಲಾಂ"),
            category = LocalizedText("Students", "ವಿದ್ಯಾರ್ಥಿಗಳಿಗೆ")
        ),
        MotivationalThought(
            id = 2,
            quote = LocalizedText(
                en = "Arise, awake, and stop not till the goal is reached.",
                kn = "ಏಳಿ, ಎದ್ದೇಳಿ, ಗುರಿ ಮುಟ್ಟುವ ತನಕ ನಿಲ್ಲದಿರಿ."
            ),
            author = LocalizedText("Swami Vivekananda", "ಸ್ವಾಮಿ ವಿವೇಕಾನಂದ"),
            category = LocalizedText("Job Aspirants", "ಉದ್ಯೋಗ ಆಕಾಂಕ್ಷಿಗಳಿಗೆ")
        ),
        MotivationalThought(
            id = 3,
            quote = LocalizedText(
                en = "Work is worship. Sincere effort turns ordinary days into extraordinary achievements.",
                kn = "ಕಾಯಕವೇ ಕೈಲಾಸ. ನಿಷ್ಠೆಯ ದುಡಿಮೆಯು ಸಾಮಾನ್ಯ ದಿನಗಳನ್ನೂ ಅಸಾಧಾರಣ ಸಾಧನೆಯನ್ನಾಗಿ ಮಾಡುತ್ತದೆ."
            ),
            author = LocalizedText("Jagajyoti Basavanna", "ಜಗಜ್ಯೋತಿ ಬಸವಣ್ಣ"),
            category = LocalizedText("Work & Life", "ಕಾಯಕ ಮತ್ತು ಜೀವನ")
        ),
        MotivationalThought(
            id = 4,
            quote = LocalizedText(
                en = "Cultivation of the mind should be the ultimate aim of human existence.",
                kn = "ಮನಸ್ಸಿನ ವಿಕಸನವೇ ಮಾನವ ಜೀವನದ ಪರಮ ಗುರಿಯಾಗಿರಬೇಕು."
            ),
            author = LocalizedText("Dr. B.R. Ambedkar", "ಡಾ. ಬಿ.ಆರ್. ಅಂಬೇಡ್ಕರ್"),
            category = LocalizedText("Education", "ಶಿಕ್ಷಣ")
        ),
        MotivationalThought(
            id = 5,
            quote = LocalizedText(
                en = "To give real service, you must add something which cannot be bought or measured with money — sincerity and integrity.",
                kn = "ನಿಜವಾದ ಸೇವೆಗೆ ಹಣದಿಂದ ಅಳೆಯಲಾಗದ ಪ್ರಾಮಾಣಿಕತೆ ಮತ್ತು ನಿಷ್ಠೆಯನ್ನು ಸೇರಿಸಬೇಕು."
            ),
            author = LocalizedText("Sir M. Visvesvaraya", "ಸರ್ ಎಂ. ವಿಶ್ವೇಶ್ವರಯ್ಯ"),
            category = LocalizedText("Entrepreneurs", "ಉದ್ಯಮಿಗಳಿಗೆ")
        ),
        MotivationalThought(
            id = 6,
            quote = LocalizedText(
                en = "Success is the sum of small efforts repeated day in and day out.",
                kn = "ಪ್ರತಿದಿನ ನಿರಂತರವಾಗಿ ಮಾಡುವ ಸಣ್ಣ ಪ್ರಯತ್ನಗಳ ಮೊತ್ತವೇ ದೊಡ್ಡ ಯಶಸ್ಸು."
            ),
            author = LocalizedText("Robert Collier", "ರಾಬರ್ಟ್ ಕಾಲಿಯರ್"),
            category = LocalizedText("Exam Prep", "ಪರೀಕ್ಷಾ ಸಿದ್ಧತೆ")
        ),
        MotivationalThought(
            id = 7,
            quote = LocalizedText(
                en = "Do not wait for the perfect opportunity; create it through disciplined preparation every day.",
                kn = "ಪರಿಪೂರ್ಣ ಅವಕಾಶಕ್ಕಾಗಿ ಕಾಯಬೇಡಿ; ಪ್ರತಿದಿನದ ಶಿಸ್ತಿನ ಸಿದ್ಧತೆಯಿಂದ ಅದನ್ನು ನೀವೇ ಸೃಷ್ಟಿಸಿ."
            ),
            author = LocalizedText("Basavashree Study Desk", "ಬಸವಶ್ರೀ ಅಧ್ಯಯನ ಕೇಂದ್ರ"),
            category = LocalizedText("Job Aspirants", "ಉದ್ಯೋಗ ಆಕಾಂಕ್ಷಿಗಳಿಗೆ")
        ),
        MotivationalThought(
            id = 8,
            quote = LocalizedText(
                en = "You cannot change your future, but you can change your habits — and surely your habits will change your future.",
                kn = "ನಿಮ್ಮ ಭವಿಷ್ಯವನ್ನು ತಕ್ಷಣ ಬದಲಿಸಲಾಗದು, ಆದರೆ ನಿಮ್ಮ ಅಭ್ಯಾಸಗಳನ್ನು ಬದಲಿಸಿ — ಅವು ಖಂಡಿತ ಭವಿಷ್ಯವನ್ನು ಬದಲಿಸುತ್ತವೆ."
            ),
            author = LocalizedText("Dr. A.P.J. Abdul Kalam", "ಡಾ. ಎ.ಪಿ.ಜೆ. ಅಬ್ದುಲ್ ಕಲಾಂ"),
            category = LocalizedText("Students", "ವಿದ್ಯಾರ್ಥಿಗಳಿಗೆ")
        ),
        MotivationalThought(
            id = 9,
            quote = LocalizedText(
                en = "Take up one idea. Make that one idea your life — think of it, dream of it, live on that idea.",
                kn = "ಒಂದು ಉತ್ತಮ ಗುರಿಯನ್ನು ಆಯ್ದುಕೊಳ್ಳಿ. ಅದನ್ನೇ ನಿಮ್ಮ ಬದುಕನ್ನಾಗಿಸಿಕೊಂಡು ನಿರಂತರ ಪ್ರಯತ್ನಿಸಿ."
            ),
            author = LocalizedText("Swami Vivekananda", "ಸ್ವಾಮಿ ವಿವೇಕಾನಂದ"),
            category = LocalizedText("Focus", "ಏಕಾಗ್ರತೆ")
        ),
        MotivationalThought(
            id = 10,
            quote = LocalizedText(
                en = "A book is a quiet friend that opens doors to competitive exams, wisdom, and lifelong confidence.",
                kn = "ಪುಸ್ತಕವು ಸ್ಪರ್ಧಾತ್ಮಕ ಪರೀಕ್ಷೆ, ಜ್ಞಾನ ಮತ್ತು ಜೀವನಪರ್ಯಂತ ಆತ್ಮವಿಶ್ವಾಸದ ಬಾಗಿಲು ತೆರೆಯುವ ಶ್ರೇಷ್ಠ ಮಿತ್ರ."
            ),
            author = LocalizedText("Kuvempu Inspired", "ಕುವೆಂಪು ಪ್ರೇರಿತ"),
            category = LocalizedText("Reading", "ಓದು ಮತ್ತು ಜ್ಞಾನ")
        ),
        MotivationalThought(
            id = 11,
            quote = LocalizedText(
                en = "Education is the most powerful weapon which you can use to change the world.",
                kn = "ಜಗತ್ತನ್ನು ಬದಲಾಯಿಸಲು ನೀವು ಬಳಸಬಹುದಾದ ಅತ್ಯಂತ ಶಕ್ತಿಶಾಲಿ ಅಸ್ತ್ರವೇ ಶಿಕ್ಷಣ."
            ),
            author = LocalizedText("Nelson Mandela", "ನೆಲ್ಸನ್ ಮಂಡೇಲಾ"),
            category = LocalizedText("Students", "ವಿದ್ಯಾರ್ಥಿಗಳಿಗೆ")
        ),
        MotivationalThought(
            id = 12,
            quote = LocalizedText(
                en = "Discipline beats motivation on the days you feel tired. Show up for your study table anyway.",
                kn = "ಆಯಾಸವಾದ ದಿನಗಳಲ್ಲಿ ಉತ್ಸಾಹಕ್ಕಿಂತ ಶಿಸ್ತು ನಿಮ್ಮನ್ನು ಗೆಲ್ಲಿಸುತ್ತದೆ. ಪ್ರತಿದಿನ ಓದಿಗೆ ಸಮಯ ನೀಡಿ."
            ),
            author = LocalizedText("Exam Success Mantra", "ಪರೀಕ್ಷಾ ಯಶಸ್ಸಿನ ಮಂತ್ರ"),
            category = LocalizedText("Exam Prep", "ಪರೀಕ್ಷಾ ಸಿದ್ಧತೆ")
        ),
        MotivationalThought(
            id = 13,
            quote = LocalizedText(
                en = "Once you start working on something, don't be afraid of failure and don't abandon it.",
                kn = "ಒಮ್ಮೆ ಯಾವುದೇ ಕೆಲಸವನ್ನು ಪ್ರಾರಂಭಿಸಿದರೆ, ಸೋಲಿಗೆ ಹೆದರಬೇಡಿ ಮತ್ತು ಅದನ್ನು ಅರ್ಧಕ್ಕೆ ಬಿಡಬೇಡಿ."
            ),
            author = LocalizedText("Chanakya", "ಚಾಣಕ್ಯ"),
            category = LocalizedText("Entrepreneurs", "ಉದ್ಯಮಿಗಳಿಗೆ")
        ),
        MotivationalThought(
            id = 14,
            quote = LocalizedText(
                en = "Every expert was once a beginner who refused to quit after their first attempt.",
                kn = "ಪ್ರತಿಯೊಬ್ಬ ಪರಿಣಿತರೂ ಒಂದು ಕಾಲದಲ್ಲಿ ಮೊದಲ ಪ್ರಯತ್ನದ ನಂತರ ಸೋಲೊಪ್ಪದ ಆರಂಭಿಕರಾಗಿದ್ದರು."
            ),
            author = LocalizedText("Career Wisdom", "ವೃತ್ತಿ ಮಾರ್ಗದರ್ಶನ"),
            category = LocalizedText("Job Aspirants", "ಉದ್ಯೋಗ ಆಕಾಂಕ್ಷಿಗಳಿಗೆ")
        ),
        MotivationalThought(
            id = 15,
            quote = LocalizedText(
                en = "Live as if you were to die tomorrow. Learn as if you were to live forever.",
                kn = "ನಾಳೆಯೇ ಕೊನೆಯ ದಿನವೆಂಬಂತೆ ಬದುಕಿ, ಶಾಶ್ವತವಾಗಿ ಬದುಕುವವರಂತೆ ಪ್ರತಿದಿನ ಹೊಸದನ್ನು ಕಲಿಯಿರಿ."
            ),
            author = LocalizedText("Mahatma Gandhi", "ಮಹಾತ್ಮ ಗಾಂಧಿ"),
            category = LocalizedText("Lifelong Learning", "ನಿರಂತರ ಕಲಿಕೆ")
        ),
        MotivationalThought(
            id = 16,
            quote = LocalizedText(
                en = "Hard work, honest service, and customer trust are the three pillars of any lasting business.",
                kn = "ಕಠಿಣ ಪರಿಶ್ರಮ, ಪ್ರಾಮಾಣಿಕ ಸೇವೆ ಮತ್ತು ಗ್ರಾಹಕರ ವಿಶ್ವಾಸವೇ ಯಾವುದೇ ಶಾಶ್ವತ ಉದ್ಯಮದ ಮೂರು ಆಧಾರಸ್ತಂಭಗಳು."
            ),
            author = LocalizedText("Entrepreneur Note", "ಉದ್ಯಮಶೀಲತೆ"),
            category = LocalizedText("Entrepreneurs", "ಉದ್ಯಮಿಗಳಿಗೆ")
        ),
        MotivationalThought(
            id = 17,
            quote = LocalizedText(
                en = "Your background never limits your destiny; your determination and preparation define your rank.",
                kn = "ನಿಮ್ಮ ಹಿನ್ನೆಲೆ ನಿಮ್ಮ ಭವಿಷ್ಯವನ್ನು ತಡೆಯುವುದಿಲ್ಲ; ನಿಮ್ಮ ದೃಢ ಸಂಕಲ್ಪ ಮತ್ತು ಸಿದ್ಧತೆಯೇ ನಿಮ್ಮ ಶ್ರೇಣಿಯನ್ನು ನಿರ್ಧರಿಸುತ್ತದೆ."
            ),
            author = LocalizedText("Competitive Aspirants", "ಸ್ಪರ್ಧಾತ್ಮಕ ಆಕಾಂಕ್ಷಿಗಳು"),
            category = LocalizedText("Job Aspirants", "ಉದ್ಯೋಗ ಆಕಾಂಕ್ಷಿಗಳಿಗೆ")
        ),
        MotivationalThought(
            id = 18,
            quote = LocalizedText(
                en = "Knowledge is wealth that grows every time you share it and never diminishes.",
                kn = "ಹಂಚಿದಷ್ಟು ಹೆಚ್ಚಾಗುವ ಮತ್ತು ಎಂದಿಗೂ ಕಡಿಮೆಯಾಗದ ನಿಜವಾದ ಸಂಪತ್ತು ಎಂದರೆ ಜ್ಞಾನ."
            ),
            author = LocalizedText("Indian Proverb", "ಭಾರತೀಯ ಸುಭಾಷಿತ"),
            category = LocalizedText("Education", "ಶಿಕ್ಷಣ")
        ),
        MotivationalThought(
            id = 19,
            quote = LocalizedText(
                en = "Small town dreams built on big daily effort create the strongest leaders.",
                kn = "ಸಣ್ಣ ಊರಿನ ದೊಡ್ಡ ಕನಸುಗಳು ಪ್ರತಿದಿನದ ಕಠಿಣ ಶ್ರಮದೊಂದಿಗೆ ಸೇರಿದಾಗ ಶ್ರೇಷ್ಠ ಸಾಧಕರು ಹುಟ್ಟುತ್ತಾರೆ."
            ),
            author = LocalizedText("Talikoti Youth Desk", "ತಾಳಿಕೋಟಿ ಯುವ ಸ್ಫೂರ್ತಿ"),
            category = LocalizedText("Youth", "ಯುವಜನತೆಗೆ")
        ),
        MotivationalThought(
            id = 20,
            quote = LocalizedText(
                en = "If you want to shine like a sun, first burn like a sun.",
                kn = "ನೀವು ಸೂರ್ಯನಂತೆ ಪ್ರಕಾಶಿಸಬೇಕಾದರೆ, ಮೊದಲು ಸೂರ್ಯನಂತೆ ಶ್ರಮಿಸಿ ತಪಿಸಬೇಕು."
            ),
            author = LocalizedText("Dr. A.P.J. Abdul Kalam", "ಡಾ. ಎ.ಪಿ.ಜೆ. ಅಬ್ದುಲ್ ಕಲಾಂ"),
            category = LocalizedText("Students", "ವಿದ್ಯಾರ್ಥಿಗಳಿಗೆ")
        ),
        MotivationalThought(
            id = 21,
            quote = LocalizedText(
                en = "Digital skills multiply your opportunities — learn one practical computer skill every season.",
                kn = "ಡಿಜಿಟಲ್ ಕೌಶಲ್ಯಗಳು ನಿಮ್ಮ ಉದ್ಯೋಗಾವಕಾಶಗಳನ್ನು ದ್ವಿಗುಣಗೊಳಿಸುತ್ತವೆ — ಪ್ರತಿದಿನ ಹೊಸ ತಾಂತ್ರಿಕ ಕೌಶಲ್ಯ ಕಲಿಯಿರಿ."
            ),
            author = LocalizedText("Skill India Spirit", "ಕೌಶಲ್ಯ ಭಾರತ"),
            category = LocalizedText("Computer Skills", "ಕಂಪ್ಯೂಟರ್ ಕೌಶಲ್ಯ")
        ),
        MotivationalThought(
            id = 22,
            quote = LocalizedText(
                en = "Do not judge each day by the harvest you reap, but by the seeds that you plant.",
                kn = "ಪ್ರತಿ ದಿನವನ್ನು ನೀವು ಪಡೆದ ಫಲದಿಂದಲ್ಲ, ನೀವು ಬಿತ್ತಿದ ಪರಿಶ್ರಮದ ಬೀಜಗಳಿಂದ ಅಳೆಯಿರಿ."
            ),
            author = LocalizedText("Robert Louis Stevenson", "ರಾಬರ್ಟ್ ಲೂಯಿಸ್ ಸ್ಟೀವನ್ಸನ್"),
            category = LocalizedText("Patience", "ತಾಳ್ಮೆ ಮತ್ತು ಶ್ರಮ")
        ),
        MotivationalThought(
            id = 23,
            quote = LocalizedText(
                en = "Awake, arise, and educate — self-reliance begins with learning.",
                kn = "ಎದ್ದೇಳಿ, ಜಾಗೃತರಾಗಿ ಮತ್ತು ಶಿಕ್ಷಣ ಪಡೆಯಿರಿ — ಸ್ವಾವಲಂಬನೆಯು ಕಲಿಕೆಯಿಂದಲೇ ಪ್ರಾರಂಭವಾಗುತ್ತದೆ."
            ),
            author = LocalizedText("Savitribai Phule", "ಸಾವಿತ್ರಿಬಾಯಿ ಫುಲೆ"),
            category = LocalizedText("Education", "ಶಿಕ್ಷಣ")
        ),
        MotivationalThought(
            id = 24,
            quote = LocalizedText(
                en = "Consistency turns an average student into a top ranker faster than irregular brilliance.",
                kn = "ಅನಿಯಮಿತ ಬುದ್ಧಿವಂತಿಕೆಗಿಂತ ನಿರಂತರ ಅಭ್ಯಾಸವು ಸಾಮಾನ್ಯ ವಿದ್ಯಾರ್ಥಿಯನ್ನೂ ಟಾಪರ್ ಆಗಿ ಮಾಡುತ್ತದೆ."
            ),
            author = LocalizedText("KPSC & Exam Desk", "ಸ್ಪರ್ಧಾತ್ಮಕ ಪರೀಕ್ಷಾ ಸಲಹೆ"),
            category = LocalizedText("Exam Prep", "ಪರೀಕ್ಷಾ ಸಿದ್ಧತೆ")
        ),
        MotivationalThought(
            id = 25,
            quote = LocalizedText(
                en = "Start where you are. Use what you have. Do what you can — momentum will follow.",
                kn = "ನೀವಿರುವ ಸ್ಥಳದಿಂದಲೇ ಪ್ರಾರಂಭಿಸಿ. ನಿಮ್ಮಲ್ಲಿರುವ ಸಂಪನ್ಮೂಲ ಬಳಸಿ ಪ್ರಯತ್ನಿಸಿ — ಯಶಸ್ಸು ತಾನಾಗಿಯೇ ಹಿಂಬಾಲಿಸುತ್ತದೆ."
            ),
            author = LocalizedText("Arthur Ashe", "ಆರ್ಥರ್ ಆ್ಯಶ್"),
            category = LocalizedText("Entrepreneurs", "ಉದ್ಯಮಿಗಳಿಗೆ")
        ),
        MotivationalThought(
            id = 26,
            quote = LocalizedText(
                en = "Believe in yourself and all that you are. Know that there is something inside you greater than any obstacle.",
                kn = "ನಿಮ್ಮ ಮೇಲೆ ನಿಮಗೆ ನಂಬಿಕೆ ಇರಲಿ. ಯಾವುದೇ ಅಡೆತಡೆಗಿಂತ ದೊಡ್ಡ ಶಕ್ತಿ ನಿಮ್ಮ ಒಳಗಿದೆ ಎಂಬುದನ್ನು ತಿಳಿಯಿರಿ."
            ),
            author = LocalizedText("Christian D. Larson", "ಕ್ರಿಶ್ಚಿಯನ್ ಡಿ. ಲಾರ್ಸನ್"),
            category = LocalizedText("Confidence", "ಆತ್ಮವಿಶ್ವಾಸ")
        ),
        MotivationalThought(
            id = 27,
            quote = LocalizedText(
                en = "Plan your study hours carefully; respect for time is the first sign of an achiever.",
                kn = "ನಿಮ್ಮ ಓದಿನ ಸಮಯವನ್ನು ಸರಿಯಾಗಿ ಯೋಜಿಸಿ; ಸಮಯಕ್ಕೆ ಗೌರವ ನೀಡುವುದೇ ಸಾಧಕರ ಮೊದಲ ಲಕ್ಷಣ."
            ),
            author = LocalizedText("Sir M. Visvesvaraya Inspired", "ಸರ್ ಎಂ.ವಿ. ಪ್ರೇರಿತ"),
            category = LocalizedText("Time Management", "ಸಮಯ ಪಾಲನೆ")
        ),
        MotivationalThought(
            id = 28,
            quote = LocalizedText(
                en = "Failure is simply the opportunity to begin again, this time more intelligently.",
                kn = "ಸೋಲು ಎಂದರೆ ಅಂತ್ಯವಲ್ಲ, ಈ ಬಾರಿ ಇನ್ನೂ ಹೆಚ್ಚು ಬುದ್ಧಿವಂತಿಕೆಯಿಂದ ಮತ್ತೆ ಪ್ರಾರಂಭಿಸುವ ಅವಕಾಶ."
            ),
            author = LocalizedText("Henry Ford", "ಹೆನ್ರಿ ಫೋರ್ಡ್"),
            category = LocalizedText("Entrepreneurs", "ಉದ್ಯಮಿಗಳಿಗೆ")
        ),
        MotivationalThought(
            id = 29,
            quote = LocalizedText(
                en = "A clear goal written on paper is halfway achieved; review your targets every morning.",
                kn = "ಕಾಗದದ ಮೇಲೆ ಬರೆದ ಸ್ಪಷ್ಟ ಗುರಿ ಅರ್ಧದಷ್ಟು ಸಾಧಿಸಿದಂತೆ; ಪ್ರತಿದಿನ ಬೆಳಿಗ್ಗೆ ನಿಮ್ಮ ಗುರಿಯನ್ನು ನೆನಪಿಸಿಕೊಳ್ಳಿ."
            ),
            author = LocalizedText("Daily Success Habit", "ದೈನಂದಿನ ಯಶಸ್ಸಿನ ಅಭ್ಯಾಸ"),
            category = LocalizedText("Job Aspirants", "ಉದ್ಯೋಗ ಆಕಾಂಕ್ಷಿಗಳಿಗೆ")
        ),
        MotivationalThought(
            id = 30,
            quote = LocalizedText(
                en = "In a day, when you don't come across any problems — you can be sure you are travelling on the wrong path.",
                kn = "ಒಂದು ದಿನದಲ್ಲಿ ನಿಮಗೆ ಯಾವುದೇ ಸವಾಲು ಎದುರಾಗದಿದ್ದರೆ, ನೀವು ಸುಲಭವಾದ ಆದರೆ ತಪ್ಪು ದಾರಿಯಲ್ಲಿದ್ದೀರಿ ಎಂದು ತಿಳಿಯಿರಿ."
            ),
            author = LocalizedText("Swami Vivekananda", "ಸ್ವಾಮಿ ವಿವೇಕಾನಂದ"),
            category = LocalizedText("Resilience", "ಧೈರ್ಯ")
        ),
        MotivationalThought(
            id = 31,
            quote = LocalizedText(
                en = "Great businesses are built by solving real problems for ordinary people every single day.",
                kn = "ಪ್ರತಿದಿನ ಸಾಮಾನ್ಯ ಜನರ ನಿಜವಾದ ಸಮಸ್ಯೆಗಳಿಗೆ ಪರಿಹಾರ ನೀಡುವುದರಿಂದಲೇ ಶ್ರೇಷ್ಠ ಉದ್ಯಮಗಳು ಬೆಳೆಯುತ್ತವೆ."
            ),
            author = LocalizedText("Business Wisdom", "ವ್ಯಾಪಾರ ತತ್ವ"),
            category = LocalizedText("Entrepreneurs", "ಉದ್ಯಮಿಗಳಿಗೆ")
        ),
        MotivationalThought(
            id = 32,
            quote = LocalizedText(
                en = "Read one extra chapter, practice one more mock test — that extra step separates selection from regret.",
                kn = "ಒಂದು ಅಧ್ಯಾಯ ಹೆಚ್ಚು ಓದಿ, ಒಂದು ಮಾಕ್ ಟೆಸ್ಟ್ ಹೆಚ್ಚು ಅಭ್ಯಾಸ ಮಾಡಿ — ಆ ಒಂದು ಹೆಚ್ಚುವರಿ ಹೆಜ್ಜೆಯೇ ಆಯ್ಕೆಗೆ ದಾರಿ."
            ),
            author = LocalizedText("Basavashree Mentors", "ಬಸವಶ್ರೀ ಮಾರ್ಗದರ್ಶನ"),
            category = LocalizedText("Exam Prep", "ಪರೀಕ್ಷಾ ಸಿದ್ಧತೆ")
        )
    )

    fun todayIndex(): Int {
        val cal = Calendar.getInstance()
        val daySeed = cal.get(Calendar.YEAR) * 366 + cal.get(Calendar.DAY_OF_YEAR)
        return (daySeed % thoughts.size + thoughts.size) % thoughts.size
    }
}
