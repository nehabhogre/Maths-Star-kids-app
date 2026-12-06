package com.example.domain

enum class MathModule(
    val id: String,
    val title: String,
    val shortTitle: String,
    val description: String
) {
    NUMBERS("NUMBERS", "Numbers 1–20", "Numbers", "Learn digits, spellings & sounds"),
    COUNTING("COUNTING", "Counting", "Counting", "Count fruits, toys, stars & animals"),
    ADDITION("ADDITION", "Addition", "Addition", "Combine objects & add numbers"),
    SUBTRACTION("SUBTRACTION", "Subtraction", "Subtraction", "Take away objects with no borrowing"),
    MULTIPLICATION("MULTIPLICATION", "Multiplication", "Multiplication", "Count equal groups & repeated adding"),
    FRACTIONS("FRACTIONS", "Fractions", "Fractions", "Explore halves & quarters visually")
}

enum class VisualObjectType(
    val singular: String,
    val plural: String
) {
    APPLE("apple", "apples"),
    BANANA("banana", "bananas"),
    STAR("star", "stars"),
    FLOWER("flower", "flowers"),
    BALL("ball", "balls"),
    TOY("teddy bear", "teddy bears"),
    ANIMAL("bunny", "bunnies")
}

enum class FractionShapeType(val displayName: String) {
    CIRCLE("circle"),
    PIZZA("pizza"),
    CAKE("cake"),
    FRUIT("orange")
}

enum class AvatarOption(val id: String, val label: String) {
    BOY("boy", "Boy"),
    GIRL("girl", "Girl"),
    BEAR("bear", "Bear"),
    BUNNY("bunny", "Bunny");

    companion object {
        fun fromId(id: String): AvatarOption = entries.firstOrNull { it.id == id } ?: GIRL
    }
}

data class NumberLessonItem(
    val number: Int,
    val spelling: String,
    val objectType: VisualObjectType
)

enum class QuestionVisualKind {
    NONE,
    BIG_DIGIT,
    BIG_SPELLING,
    COUNTING_OBJECTS,
    MISSING_SEQUENCE,
    ADDITION_PICTURES,
    SUBTRACTION_PICTURES,
    MULTIPLICATION_GROUPS,
    FRACTION_DIAGRAM
}

data class MathQuestion(
    val id: String,
    val module: MathModule,
    val level: Int = 1,
    val promptText: String,
    val spokenPrompt: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String,
    val visualKind: QuestionVisualKind,
    val primaryNumber: Int = 0,
    val secondaryNumber: Int = 0,
    val displayText: String = "",
    val sequence: List<Int?> = emptyList(),
    val objectType: VisualObjectType = VisualObjectType.APPLE,
    val fractionTotalParts: Int = 2,
    val fractionShadedParts: Int = 1,
    val fractionShape: FractionShapeType = FractionShapeType.CIRCLE
)

data class BadgeDefinition(
    val id: String,
    val title: String,
    val description: String,
    val requirementLabel: String,
    val targetCount: Int
)

object MathCurriculum {
    val numbers1To20: List<NumberLessonItem> = listOf(
        NumberLessonItem(1, "ONE", VisualObjectType.STAR),
        NumberLessonItem(2, "TWO", VisualObjectType.APPLE),
        NumberLessonItem(3, "THREE", VisualObjectType.FLOWER),
        NumberLessonItem(4, "FOUR", VisualObjectType.BALL),
        NumberLessonItem(5, "FIVE", VisualObjectType.STAR),
        NumberLessonItem(6, "SIX", VisualObjectType.APPLE),
        NumberLessonItem(7, "SEVEN", VisualObjectType.BANANA),
        NumberLessonItem(8, "EIGHT", VisualObjectType.FLOWER),
        NumberLessonItem(9, "NINE", VisualObjectType.TOY),
        NumberLessonItem(10, "TEN", VisualObjectType.STAR),
        NumberLessonItem(11, "ELEVEN", VisualObjectType.APPLE),
        NumberLessonItem(12, "TWELVE", VisualObjectType.BALL),
        NumberLessonItem(13, "THIRTEEN", VisualObjectType.FLOWER),
        NumberLessonItem(14, "FOURTEEN", VisualObjectType.BANANA),
        NumberLessonItem(15, "FIFTEEN", VisualObjectType.STAR),
        NumberLessonItem(16, "SIXTEEN", VisualObjectType.ANIMAL),
        NumberLessonItem(17, "SEVENTEEN", VisualObjectType.APPLE),
        NumberLessonItem(18, "EIGHTEEN", VisualObjectType.TOY),
        NumberLessonItem(19, "NINETEEN", VisualObjectType.BALL),
        NumberLessonItem(20, "TWENTY", VisualObjectType.STAR)
    )

    fun spellingFor(number: Int): String =
        numbers1To20.firstOrNull { it.number == number }?.spelling ?: number.toString()

    val badges: List<BadgeDefinition> = listOf(
        BadgeDefinition(
            id = "number_explorer",
            title = "Number Explorer",
            description = "Get 5 Numbers or Counting answers right!",
            requirementLabel = "5 Numbers/Counting correct",
            targetCount = 5
        ),
        BadgeDefinition(
            id = "addition_champion",
            title = "Addition Champion",
            description = "Get 5 Addition answers right!",
            requirementLabel = "5 Addition correct",
            targetCount = 5
        ),
        BadgeDefinition(
            id = "subtraction_star",
            title = "Subtraction Star",
            description = "Get 5 Subtraction answers right!",
            requirementLabel = "5 Subtraction correct",
            targetCount = 5
        ),
        BadgeDefinition(
            id = "multiplication_master",
            title = "Multiplication Master",
            description = "Get 5 Multiplication answers right!",
            requirementLabel = "5 Multiplication correct",
            targetCount = 5
        ),
        BadgeDefinition(
            id = "fraction_explorer",
            title = "Fraction Explorer",
            description = "Get 5 Fractions answers right!",
            requirementLabel = "5 Fractions correct",
            targetCount = 5
        ),
        BadgeDefinition(
            id = "maths_genius",
            title = "Maths Genius",
            description = "Earn 50 Stars or score 80%+ on a Daily Quiz!",
            requirementLabel = "50 Stars or 80% Daily Quiz",
            targetCount = 50
        )
    )

    val correctFeedbackPhrases = listOf(
        "Yes! You Are Right! Excellent!",
        "Excellent Work! You Did It!",
        "Wow! Amazing Job!",
        "You Are a Math Star!"
    )

    val incorrectFeedbackPhrases = listOf(
        "Oops! Try Again! You Can Do It!",
        "Almost There! Give It Another Try!",
        "Let's Try Again! You've Got This!"
    )
}
