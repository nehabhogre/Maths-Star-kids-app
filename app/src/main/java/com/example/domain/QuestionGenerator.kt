package com.example.domain

import kotlin.random.Random

/**
 * Reusable, mathematically verified question bank + dynamic generator for Math Star Kids.
 *
 * Mathematical guarantees:
 * - Every question has 4 distinct valid options and exactly 1 matches [MathQuestion.correctAnswer].
 * - Addition sums stay within 20 (Level 1 <= 10, Level 2 <= 20).
 * - Subtraction NEVER produces negative numbers and NEVER requires borrowing/regrouping:
 *   (a >= b) AND ((a % 10) >= (b % 10)).
 * - Multiplication answers accurately equal (groups * perGroup) with verified repeated addition.
 * - Fraction diagrams have strictly equal parts (2 or 4) and valid shaded counts (1..totalParts).
 */
class QuestionGenerator(
    private val random: Random = Random.Default
) {
    private val recentIds = ArrayDeque<String>()

    private fun rememberId(id: String) {
        recentIds.addLast(id)
        while (recentIds.size > 16) {
            recentIds.removeFirst()
        }
    }

    private fun buildUniqueNumericOptions(
        correct: Int,
        minVal: Int,
        maxVal: Int
    ): List<String> {
        val set = linkedSetOf(correct)
        val candidates = listOf(
            correct - 2,
            correct - 1,
            correct + 1,
            correct + 2,
            correct + 3,
            correct - 3,
            correct + 4
        ).filter { it in minVal..maxVal && it != correct }.shuffled(random)

        for (c in candidates) {
            if (set.size == 4) break
            set.add(c)
        }
        var fallback = minVal
        while (set.size < 4 && fallback <= maxVal + 10) {
            if (fallback >= minVal && fallback != correct) set.add(fallback)
            fallback++
        }
        return set.map { it.toString() }.shuffled(random)
    }

    // -------------------------------------------------------------------------
    // 20+ Predefined Practice Questions per Main Module
    // -------------------------------------------------------------------------

    fun predefinedQuestionsFor(module: MathModule): List<MathQuestion> = when (module) {
        MathModule.NUMBERS -> buildPredefinedNumbersQuestions()
        MathModule.COUNTING -> buildPredefinedCountingQuestions()
        MathModule.ADDITION -> buildPredefinedAdditionQuestions()
        MathModule.SUBTRACTION -> buildPredefinedSubtractionQuestions()
        MathModule.MULTIPLICATION -> buildPredefinedMultiplicationQuestions()
        MathModule.FRACTIONS -> buildPredefinedFractionQuestions()
    }

    private fun buildPredefinedNumbersQuestions(): List<MathQuestion> {
        val list = mutableListOf<MathQuestion>()
        // 10 spelling match questions (1..10) + 5 recognition (11..15) + 5 missing number (1..20) = 20
        for (n in 1..10) {
            list.add(createSpellingMatchQuestion(n))
        }
        for (n in 11..15) {
            list.add(createNumberRecognitionQuestion(n))
        }
        val missingStarts = listOf(1, 3, 6, 11, 15)
        missingStarts.forEachIndexed { idx, start ->
            list.add(createMissingNumberQuestion(start, (idx % 3) + 1))
        }
        return list
    }

    private fun buildPredefinedCountingQuestions(): List<MathQuestion> {
        val types = VisualObjectType.entries
        return (1..20).map { i ->
            val count = ((i - 1) % 10) + 1
            val type = types[i % types.size]
            createCountingQuestion(count, type, idSuffix = "pre_$i")
        }
    }

    private fun buildPredefinedAdditionQuestions(): List<MathQuestion> {
        val pairsL1 = listOf(
            1 to 2, 2 to 3, 4 to 1, 3 to 3, 5 to 2,
            2 to 4, 3 to 4, 5 to 3, 4 to 4, 6 to 3
        )
        val pairsL2 = listOf(
            10 to 2, 11 to 3, 12 to 4, 15 to 2, 13 to 5,
            14 to 3, 11 to 6, 12 to 7, 16 to 3, 15 to 5
        )
        val types = VisualObjectType.entries
        val out = mutableListOf<MathQuestion>()
        pairsL1.forEachIndexed { idx, (a, b) ->
            out.add(createAdditionQuestion(a, b, level = 1, usePictures = idx < 7, missingAddend = idx >= 7, objectType = types[idx % types.size]))
        }
        pairsL2.forEachIndexed { idx, (a, b) ->
            out.add(createAdditionQuestion(a, b, level = 2, usePictures = false, missingAddend = idx >= 7, objectType = types[idx % types.size]))
        }
        return out
    }

    private fun buildPredefinedSubtractionQuestions(): List<MathQuestion> {
        // Strictly verified: no borrowing (a % 10 >= b % 10) and non-negative (a >= b)
        val pairsL1 = listOf(
            5 to 2, 8 to 3, 9 to 4, 7 to 2, 6 to 1,
            4 to 2, 7 to 4, 8 to 5, 9 to 3, 6 to 4
        )
        val pairsL2 = listOf(
            15 to 3, 18 to 5, 19 to 7, 16 to 4, 17 to 2,
            14 to 3, 19 to 4, 18 to 6, 17 to 5, 16 to 2
        )
        val types = listOf(
            VisualObjectType.APPLE,
            VisualObjectType.BANANA,
            VisualObjectType.TOY,
            VisualObjectType.BALL,
            VisualObjectType.ANIMAL
        )
        val out = mutableListOf<MathQuestion>()
        pairsL1.forEachIndexed { idx, (a, b) ->
            out.add(createSubtractionQuestion(a, b, level = 1, usePictures = true, objectType = types[idx % types.size]))
        }
        pairsL2.forEachIndexed { idx, (a, b) ->
            out.add(createSubtractionQuestion(a, b, level = 2, usePictures = false, objectType = types[idx % types.size]))
        }
        return out
    }

    private fun buildPredefinedMultiplicationQuestions(): List<MathQuestion> {
        val pairsL1 = listOf(
            2 to 2, 2 to 3, 3 to 2, 3 to 3, 4 to 2,
            5 to 2, 2 to 4, 3 to 4, 4 to 3, 2 to 5
        )
        val pairsL2 = listOf(
            5 to 3, 4 to 4, 3 to 5, 2 to 6, 6 to 2,
            10 to 2, 11 to 2, 12 to 2, 5 to 4, 10 to 3
        )
        val types = listOf(
            VisualObjectType.APPLE,
            VisualObjectType.FLOWER,
            VisualObjectType.STAR,
            VisualObjectType.BALL,
            VisualObjectType.TOY
        )
        val out = mutableListOf<MathQuestion>()
        pairsL1.forEachIndexed { idx, (g, p) ->
            out.add(createMultiplicationQuestion(g, p, level = 1, usePictures = true, objectType = types[idx % types.size]))
        }
        pairsL2.forEachIndexed { idx, (g, p) ->
            out.add(createMultiplicationQuestion(g, p, level = 2, usePictures = g <= 5 && p <= 5, objectType = types[idx % types.size]))
        }
        return out
    }

    private fun buildPredefinedFractionQuestions(): List<MathQuestion> {
        val shapes = FractionShapeType.entries
        val specs = listOf(
            Triple(1, 2, FractionShapeType.CIRCLE),
            Triple(1, 4, FractionShapeType.CIRCLE),
            Triple(1, 2, FractionShapeType.PIZZA),
            Triple(1, 4, FractionShapeType.PIZZA),
            Triple(1, 2, FractionShapeType.CAKE),
            Triple(1, 4, FractionShapeType.CAKE),
            Triple(1, 2, FractionShapeType.FRUIT),
            Triple(1, 4, FractionShapeType.FRUIT),
            Triple(2, 2, FractionShapeType.CIRCLE),
            Triple(3, 4, FractionShapeType.PIZZA),
            Triple(2, 4, FractionShapeType.CAKE),
            Triple(4, 4, FractionShapeType.CIRCLE),
            Triple(3, 4, FractionShapeType.CIRCLE),
            Triple(2, 2, FractionShapeType.PIZZA),
            Triple(1, 2, shapes[0]),
            Triple(1, 4, shapes[1]),
            Triple(3, 4, shapes[2]),
            Triple(1, 2, shapes[3]),
            Triple(2, 4, shapes[0]),
            Triple(4, 4, shapes[1])
        )
        return specs.mapIndexed { idx, (shaded, total, shape) ->
            createFractionQuestion(shaded, total, shape, idSuffix = "pre_$idx")
        }
    }

    // -------------------------------------------------------------------------
    // Dynamic Question Generators
    // -------------------------------------------------------------------------

    fun createSpellingMatchQuestion(targetNumber: Int = random.nextInt(1, 21)): MathQuestion {
        val correct = MathCurriculum.spellingFor(targetNumber)
        val distractors = MathCurriculum.numbers1To20
            .filter { it.number != targetNumber }
            .shuffled(random)
            .take(3)
            .map { it.spelling }
        val options = (distractors + correct).shuffled(random)
        val id = "spell_$targetNumber"
        rememberId(id)
        return MathQuestion(
            id = id,
            module = MathModule.NUMBERS,
            promptText = "Which spelling is correct for number $targetNumber?",
            spokenPrompt = "Which spelling is correct for the number $targetNumber?",
            options = options,
            correctAnswer = correct,
            explanation = "$targetNumber is written as $correct.",
            visualKind = QuestionVisualKind.BIG_DIGIT,
            primaryNumber = targetNumber
        )
    }

    fun createNumberRecognitionQuestion(targetNumber: Int = random.nextInt(1, 21)): MathQuestion {
        val spelling = MathCurriculum.spellingFor(targetNumber)
        val options = buildUniqueNumericOptions(targetNumber, 1, 20)
        val id = "recog_$targetNumber"
        rememberId(id)
        return MathQuestion(
            id = id,
            module = MathModule.NUMBERS,
            promptText = "Which number is $spelling?",
            spokenPrompt = "Which number is $spelling?",
            options = options,
            correctAnswer = targetNumber.toString(),
            explanation = "$spelling is the number $targetNumber.",
            visualKind = QuestionVisualKind.BIG_SPELLING,
            primaryNumber = targetNumber,
            displayText = spelling
        )
    }

    fun createMissingNumberQuestion(
        startNumber: Int = random.nextInt(1, 16),
        missingIndex: Int = random.nextInt(1, 4)
    ): MathQuestion {
        val safeStart = startNumber.coerceIn(1, 16)
        val safeIdx = missingIndex.coerceIn(0, 4)
        val fullSeq = (0..4).map { safeStart + it }
        val missingVal = fullSeq[safeIdx]
        val maskedSeq: List<Int?> = fullSeq.mapIndexed { i, v -> if (i == safeIdx) null else v }
        val options = buildUniqueNumericOptions(missingVal, 1, 20)
        val id = "missing_${safeStart}_$missingVal"
        rememberId(id)
        return MathQuestion(
            id = id,
            module = MathModule.NUMBERS,
            promptText = "Find the missing number!",
            spokenPrompt = "Find the missing number in the pattern!",
            options = options,
            correctAnswer = missingVal.toString(),
            explanation = "The missing number is $missingVal.",
            visualKind = QuestionVisualKind.MISSING_SEQUENCE,
            primaryNumber = missingVal,
            sequence = maskedSeq
        )
    }

    fun createCountingQuestion(
        count: Int = random.nextInt(1, 11),
        objectType: VisualObjectType = VisualObjectType.entries.random(random),
        idSuffix: String = ""
    ): MathQuestion {
        val safeCount = count.coerceIn(1, 12)
        val noun = if (safeCount == 1) objectType.singular else objectType.plural
        val options = buildUniqueNumericOptions(safeCount, 1, 15)
        val id = "count_${safeCount}_${objectType.name}_$idSuffix"
        rememberId(id)
        return MathQuestion(
            id = id,
            module = MathModule.COUNTING,
            promptText = "How many ${objectType.plural} are there?",
            spokenPrompt = "Count the ${objectType.plural}. How many ${objectType.plural} are there?",
            options = options,
            correctAnswer = safeCount.toString(),
            explanation = "There ${if (safeCount == 1) "is" else "are"} $safeCount $noun!",
            visualKind = QuestionVisualKind.COUNTING_OBJECTS,
            primaryNumber = safeCount,
            objectType = objectType
        )
    }

    fun generateAdditionQuestion(
        level: Int,
        pictureMode: Boolean = true,
        missingNumberMode: Boolean = false
    ): MathQuestion {
        repeat(12) {
            val a: Int
            val b: Int
            if (level <= 1) {
                a = random.nextInt(1, 6)
                b = random.nextInt(1, 10 - a + 1).coerceAtMost(5)
            } else {
                a = random.nextInt(10, 17)
                b = random.nextInt(1, (20 - a).coerceAtLeast(1) + 1).coerceAtMost(6)
            }
            val key = "add_${level}_${a}_${b}_${pictureMode}_$missingNumberMode"
            if (key !in recentIds) {
                return createAdditionQuestion(
                    a = a,
                    b = b,
                    level = level,
                    usePictures = pictureMode && level == 1 && !missingNumberMode,
                    missingAddend = missingNumberMode,
                    objectType = listOf(
                        VisualObjectType.APPLE,
                        VisualObjectType.BANANA,
                        VisualObjectType.STAR,
                        VisualObjectType.FLOWER,
                        VisualObjectType.BALL
                    ).random(random)
                )
            }
        }
        return createAdditionQuestion(2, 3, level = 1, usePictures = pictureMode, missingAddend = missingNumberMode)
    }

    fun createAdditionQuestion(
        a: Int,
        b: Int,
        level: Int = if (a >= 10 || b >= 10) 2 else 1,
        usePictures: Boolean = true,
        missingAddend: Boolean = false,
        objectType: VisualObjectType = VisualObjectType.APPLE
    ): MathQuestion {
        val sum = a + b
        require(sum <= 20) { "Addition sum must stay within 20 for kindergarten learners." }
        val id = "add_${level}_${a}_${b}_${usePictures}_$missingAddend"
        rememberId(id)
        return if (missingAddend) {
            val options = buildUniqueNumericOptions(b, 1, 10)
            MathQuestion(
                id = id,
                module = MathModule.ADDITION,
                level = level,
                promptText = "Find the missing number!",
                spokenPrompt = "$a plus what number equals $sum?",
                options = options,
                correctAnswer = b.toString(),
                explanation = "$a + $b = $sum!",
                visualKind = QuestionVisualKind.NONE,
                primaryNumber = a,
                secondaryNumber = sum,
                displayText = "$a + ? = $sum",
                objectType = objectType
            )
        } else {
            val options = buildUniqueNumericOptions(sum, 2, 20)
            MathQuestion(
                id = id,
                module = MathModule.ADDITION,
                level = level,
                promptText = if (usePictures) "How many ${objectType.plural} are there altogether?" else "What is $a + $b?",
                spokenPrompt = "What is $a plus $b?",
                options = options,
                correctAnswer = sum.toString(),
                explanation = "$a + $b = $sum ${objectType.plural} altogether!",
                visualKind = if (usePictures && a <= 6 && b <= 6) QuestionVisualKind.ADDITION_PICTURES else QuestionVisualKind.NONE,
                primaryNumber = a,
                secondaryNumber = b,
                displayText = "$a + $b = ?",
                objectType = objectType
            )
        }
    }

    fun generateSubtractionQuestion(
        level: Int,
        pictureMode: Boolean = true
    ): MathQuestion {
        val types = listOf(
            VisualObjectType.APPLE,
            VisualObjectType.BANANA,
            VisualObjectType.TOY,
            VisualObjectType.BALL,
            VisualObjectType.ANIMAL
        )
        repeat(15) {
            val a: Int
            val b: Int
            if (level <= 1) {
                a = random.nextInt(3, 10) // 3..9
                b = random.nextInt(1, a) // 1..(a-1), strictly > 0 left, no borrow
            } else {
                a = random.nextInt(12, 20) // 12..19
                val onesDigit = a % 10 // 2..9
                b = random.nextInt(1, onesDigit + 1) // strictly <= onesDigit => ZERO borrowing!
            }
            val key = "sub_${level}_${a}_${b}_$pictureMode"
            if (key !in recentIds) {
                return createSubtractionQuestion(
                    a = a,
                    b = b,
                    level = level,
                    usePictures = pictureMode && level == 1,
                    objectType = types.random(random)
                )
            }
        }
        return createSubtractionQuestion(5, 2, level = 1, usePictures = pictureMode, objectType = VisualObjectType.APPLE)
    }

    fun createSubtractionQuestion(
        a: Int,
        b: Int,
        level: Int = if (a >= 10) 2 else 1,
        usePictures: Boolean = true,
        objectType: VisualObjectType = VisualObjectType.APPLE
    ): MathQuestion {
        // Strict kindergarten rules: no negative answers, no borrowing/regrouping
        require(a >= b && b >= 1) { "Subtraction must be non-negative: $a - $b" }
        require((a % 10) >= (b % 10)) { "Subtraction must never require borrowing: $a - $b" }
        val diff = a - b
        val options = buildUniqueNumericOptions(diff, 0, 19)
        val id = "sub_${level}_${a}_${b}_$usePictures"
        rememberId(id)
        return MathQuestion(
            id = id,
            module = MathModule.SUBTRACTION,
            level = level,
            promptText = if (usePictures) "How many ${objectType.plural} are left?" else "What is $a − $b?",
            spokenPrompt = "What is $a minus $b?",
            options = options,
            correctAnswer = diff.toString(),
            explanation = "$a − $b = $diff. There are $diff ${objectType.plural} left!",
            visualKind = if (usePictures && a <= 10) QuestionVisualKind.SUBTRACTION_PICTURES else QuestionVisualKind.NONE,
            primaryNumber = a,
            secondaryNumber = b,
            displayText = "$a − $b = ?",
            objectType = objectType
        )
    }

    fun generateMultiplicationQuestion(
        level: Int,
        pictureMode: Boolean = true
    ): MathQuestion {
        val types = listOf(
            VisualObjectType.APPLE,
            VisualObjectType.FLOWER,
            VisualObjectType.STAR,
            VisualObjectType.BALL,
            VisualObjectType.TOY
        )
        val l1Pairs = listOf(
            2 to 2, 2 to 3, 3 to 2, 3 to 3, 4 to 2, 5 to 2, 2 to 4, 2 to 5, 3 to 4, 4 to 3
        )
        val l2Pairs = listOf(
            5 to 3, 4 to 4, 3 to 5, 2 to 6, 6 to 2, 10 to 2, 11 to 2, 12 to 2, 5 to 4, 10 to 3
        )
        val pool = if (level <= 1) l1Pairs else l2Pairs
        val fresh = pool.filter { (g, p) -> "mul_${level}_${g}_${p}_$pictureMode" !in recentIds }
        val (groups, perGroup) = (if (fresh.isNotEmpty()) fresh else pool).random(random)
        return createMultiplicationQuestion(
            groups = groups,
            perGroup = perGroup,
            level = level,
            usePictures = pictureMode && groups <= 5 && perGroup <= 5,
            objectType = types.random(random)
        )
    }

    fun createMultiplicationQuestion(
        groups: Int,
        perGroup: Int,
        level: Int = if (groups > 5 || perGroup > 5) 2 else 1,
        usePictures: Boolean = true,
        objectType: VisualObjectType = VisualObjectType.FLOWER
    ): MathQuestion {
        val product = groups * perGroup
        val repeatedAddition = List(groups) { perGroup.toString() }.joinToString(" + ")
        val options = buildUniqueNumericOptions(product, 2, (product + 6).coerceAtLeast(10))
        val id = "mul_${level}_${groups}_${perGroup}_$usePictures"
        rememberId(id)
        return MathQuestion(
            id = id,
            module = MathModule.MULTIPLICATION,
            level = level,
            promptText = if (usePictures) "How many ${objectType.plural} are there in total?" else "What is $groups × $perGroup?",
            spokenPrompt = "What is $groups times $perGroup?",
            options = options,
            correctAnswer = product.toString(),
            explanation = "$groups × $perGroup means $repeatedAddition = $product!",
            visualKind = if (usePictures && groups <= 5 && perGroup <= 5) QuestionVisualKind.MULTIPLICATION_GROUPS else QuestionVisualKind.NONE,
            primaryNumber = groups,
            secondaryNumber = perGroup,
            displayText = "$groups × $perGroup = ?",
            objectType = objectType
        )
    }

    fun generateFractionQuestion(): MathQuestion {
        val candidates = listOf(
            Triple(1, 2, FractionShapeType.CIRCLE),
            Triple(1, 4, FractionShapeType.CIRCLE),
            Triple(1, 2, FractionShapeType.PIZZA),
            Triple(1, 4, FractionShapeType.PIZZA),
            Triple(1, 2, FractionShapeType.CAKE),
            Triple(1, 4, FractionShapeType.CAKE),
            Triple(1, 2, FractionShapeType.FRUIT),
            Triple(3, 4, FractionShapeType.PIZZA),
            Triple(2, 2, FractionShapeType.CIRCLE),
            Triple(3, 4, FractionShapeType.CIRCLE)
        )
        val fresh = candidates.filter { (s, t, sh) -> "frac_${s}_${t}_${sh.name}_" !in recentIds }
        val (shaded, total, shape) = (if (fresh.isNotEmpty()) fresh else candidates).random(random)
        return createFractionQuestion(shaded, total, shape)
    }

    fun createFractionQuestion(
        shadedParts: Int,
        totalParts: Int,
        shape: FractionShapeType = FractionShapeType.CIRCLE,
        idSuffix: String = ""
    ): MathQuestion {
        require(totalParts == 2 || totalParts == 4) { "Kindergarten fractions use 2 or 4 equal parts." }
        require(shadedParts in 1..totalParts) { "Shaded parts must be in 1..$totalParts." }
        val correct = "$shadedParts/$totalParts"
        val distractorPool = listOf("1/2", "1/3", "1/4", "2/2", "2/4", "3/4", "4/4")
            .filter { it != correct }
            .shuffled(random)
        val options = (distractorPool.take(3) + correct).shuffled(random)
        val spokenFraction = when (correct) {
            "1/2" -> "one half"
            "1/4" -> "one quarter"
            "2/4" -> "two quarters"
            "3/4" -> "three quarters"
            "2/2", "4/4" -> "one whole"
            else -> "$shadedParts out of $totalParts"
        }
        val id = "frac_${shadedParts}_${totalParts}_${shape.name}_$idSuffix"
        rememberId(id)
        return MathQuestion(
            id = id,
            module = MathModule.FRACTIONS,
            promptText = "What fraction of the ${shape.displayName} is coloured?",
            spokenPrompt = "What fraction of the ${shape.displayName} is coloured?",
            options = options,
            correctAnswer = correct,
            explanation = "The ${shape.displayName} has $totalParts equal parts and $shadedParts ${if (shadedParts == 1) "part is" else "parts are"} coloured ($spokenFraction = $correct).",
            visualKind = QuestionVisualKind.FRACTION_DIAGRAM,
            fractionTotalParts = totalParts,
            fractionShadedParts = shadedParts,
            fractionShape = shape
        )
    }

    /**
     * Generates a balanced 10-question Daily Maths Quiz covering:
     * Numbers, Number Spelling, Counting, Addition, Subtraction, Multiplication, and Fractions.
     */
    fun generateDailyQuiz(): List<MathQuestion> {
        return listOf(
            createSpellingMatchQuestion(random.nextInt(1, 13)),
            createNumberRecognitionQuestion(random.nextInt(1, 21)),
            createCountingQuestion(random.nextInt(2, 10), VisualObjectType.APPLE, idSuffix = "dq1"),
            createMissingNumberQuestion(random.nextInt(1, 15), random.nextInt(1, 4)),
            generateAdditionQuestion(level = 1, pictureMode = true),
            generateAdditionQuestion(level = 2, pictureMode = false),
            generateSubtractionQuestion(level = 1, pictureMode = true),
            generateSubtractionQuestion(level = 2, pictureMode = false),
            generateMultiplicationQuestion(level = 1, pictureMode = true),
            createFractionQuestion(
                shadedParts = 1,
                totalParts = if (random.nextBoolean()) 2 else 4,
                shape = FractionShapeType.entries.random(random),
                idSuffix = "dq"
            )
        )
    }
}
