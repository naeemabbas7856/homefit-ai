package com.example.data.local.initial

import com.example.data.local.entities.ExerciseEntity

/**
 * Initial database provider of 40 professional, evidence-based bodyweight exercises.
 */
object DefaultExercises {
    val list: List<ExerciseEntity> = listOf(
        // --- PUSH CATEGORY (1 to 8) ---
        ExerciseEntity(
            id = 1,
            name = "Standard Push-up",
            description = "The foundational bodyweight movement for horizontal pressing, targeting chest, anterior deltoids, and triceps.",
            category = "Push",
            targetMuscles = listOf("Chest", "Triceps", "Shoulders", "Core"),
            difficulty = "Intermediate",
            defaultReps = 12,
            defaultSets = 3,
            restTimeSeconds = 60,
            estimatedCalories = 5.2,
            instructions = listOf(
                "Position hands slightly wider than shoulder-width apart, fingers pointing forward or slightly outward.",
                "Establish a strong plank from head to heel, bracing your abs and glutes to prevent hip sag.",
                "Lower your chest toward the floor by bending at the elbows, keeping elbows tucked at a 45-degree angle.",
                "Push through your palms to return to the starting position, fully locking out but without hyperextending your joints."
            ),
            commonMistakes = listOf(
                "Flaring elbows out to 90 degrees, which places excessive stress on the rotator cuff.",
                "Sagging hips or hyperextending the lower back due to insufficient core engagement."
            ),
            beginnerVersion = "Incline Push-ups (against a sturdy bench, table, or wall)",
            advancedVersion = "Decline Push-ups or Archer Push-ups",
            injurySafeAlternative = "Hands-elevated push-up on a wall or high kitchen counter",
            gifPlaceholderUrl = "standard_pushup"
        ),
        ExerciseEntity(
            id = 2,
            name = "Incline Push-up",
            description = "An excellent beginner horizontal pressing progression that unloads bodyweight by elevating the upper body.",
            category = "Push",
            targetMuscles = listOf("Chest", "Triceps", "Shoulders"),
            difficulty = "Beginner",
            defaultReps = 15,
            defaultSets = 3,
            restTimeSeconds = 45,
            estimatedCalories = 4.0,
            instructions = listOf(
                "Place your hands shoulder-width apart on a secure elevated surface (bench, table, or wall).",
                "Step your feet back to create a straight line from your ankles to your ears.",
                "Inhale and lower your chest to the edge of the elevated surface.",
                "Exhale and press yourself back to the starting position with controlled force."
            ),
            commonMistakes = listOf(
                "Resting on the surface rather than maintaining constant tension in muscles.",
                "Using an unstable elevation surface that can slide."
            ),
            beginnerVersion = "Wall Push-ups",
            advancedVersion = "Standard Push-ups",
            injurySafeAlternative = "Wall Press or floor-based glute bridge chest press with light household weight",
            gifPlaceholderUrl = "incline_pushup"
        ),
        ExerciseEntity(
            id = 3,
            name = "Decline Push-up",
            description = "An advanced push-up variation that shifts load to the upper chest and anterior shoulder muscles.",
            category = "Push",
            targetMuscles = listOf("Upper Chest", "Shoulders", "Triceps", "Core"),
            difficulty = "Advanced",
            defaultReps = 10,
            defaultSets = 4,
            restTimeSeconds = 90,
            estimatedCalories = 6.0,
            instructions = listOf(
                "Place your feet on a stable elevated platform (chair, bench, or bed) and hands on the floor.",
                "Align your body in a straight plank, bracing your core aggressively to avoid lower back hyper-lordosis.",
                "Lower your forehead and chest carefully to the floor, maintaining a controlled, slow eccentric phase.",
                "Drive explosively through your chest and arms to press back to the starting position."
            ),
            commonMistakes = listOf(
                "Allowing the lower back to sink, creating spinal compression.",
                "Incomplete range of motion, failing to lower chest fully to the floor."
            ),
            beginnerVersion = "Standard Push-ups",
            advancedVersion = "Handstand Push-ups or Feet-elevated Pike Push-ups",
            injurySafeAlternative = "Incline Push-ups to relieve upper chest/shoulder tension",
            gifPlaceholderUrl = "decline_pushup"
        ),
        ExerciseEntity(
            id = 4,
            name = "Diamond Push-up",
            description = "A close-grip push-up variation targeting the triceps and medial chest fibers.",
            category = "Push",
            targetMuscles = listOf("Triceps", "Inner Chest", "Shoulders", "Core"),
            difficulty = "Advanced",
            defaultReps = 8,
            defaultSets = 3,
            restTimeSeconds = 75,
            estimatedCalories = 5.5,
            instructions = listOf(
                "Set your hands directly under your chest, forming a diamond or triangle with your index fingers and thumbs.",
                "Keep your body rigid in a plank position, elbows tucked tight against your ribs.",
                "Lower your sternum toward your hands, keeping the eccentric movement slow and deliberate.",
                "Press upward powerfully, focusing on pushing through the inner palms to contract the triceps."
            ),
            commonMistakes = listOf(
                "Allowing elbows to flare outward, loading the wrist joint awkwardly.",
                "Rounding the shoulders at the top lockout position."
            ),
            beginnerVersion = "Incline Diamond Push-ups or Kneeling Diamond Push-ups",
            advancedVersion = "One-Arm Push-ups or Weighted Diamond Push-ups",
            injurySafeAlternative = "Triceps Dips on a flat chair with knees bent",
            gifPlaceholderUrl = "diamond_pushup"
        ),
        ExerciseEntity(
            id = 5,
            name = "Pike Push-up",
            description = "An overhead-pressing simulation utilizing bodyweight to isolate the deltoids.",
            category = "Push",
            targetMuscles = listOf("Shoulders", "Triceps", "Upper Chest", "Core"),
            difficulty = "Intermediate",
            defaultReps = 10,
            defaultSets = 3,
            restTimeSeconds = 60,
            estimatedCalories = 5.0,
            instructions = listOf(
                "Begin in a standard push-up position, then walk your feet forward while raising your hips into an inverted 'V' shape.",
                "Keep your neck relaxed, looking back toward your feet, and legs straight (or slightly bent for hamstring flexibility).",
                "Lower the top of your head diagonally forward toward the floor, forming a tripod shape with your hands.",
                "Press through your shoulders and arms to push your body back and up along the diagonal path to starting 'V'."
            ),
            commonMistakes = listOf(
                "Lowering the head straight down between the hands, which strains the neck and ruins vertical pressing mechanics.",
                "Splaying elbows wide during descent instead of keeping them tucked at 45 degrees."
            ),
            beginnerVersion = "High Incline Push-ups or Hand-elevated Pike holds",
            advancedVersion = "Elevated Pike Push-ups or Handstand Push-ups",
            injurySafeAlternative = "Decline/Incline Push-ups or dynamic arm circles",
            gifPlaceholderUrl = "pike_pushup"
        ),
        ExerciseEntity(
            id = 6,
            name = "Wide Grip Push-up",
            description = "Shifts emphasis from the triceps to the outer pectoral muscle fibers.",
            category = "Push",
            targetMuscles = listOf("Chest", "Shoulders", "Core"),
            difficulty = "Intermediate",
            defaultReps = 12,
            defaultSets = 3,
            restTimeSeconds = 60,
            estimatedCalories = 4.8,
            instructions = listOf(
                "Place your hands on the floor significantly wider than shoulder-width (roughly 1.5x width).",
                "Align feet together and engage your core to form a unified, stiff segment.",
                "Lower your chest smoothly, maintaining a horizontal forearm posture.",
                "Engage outer chest fibers to squeeze and press your body back to the starting point."
            ),
            commonMistakes = listOf(
                "Excessive elbow flare leading to shoulder strain.",
                "Sinking of the neck and chin to pretend range of motion is completed."
            ),
            beginnerVersion = "Kneeling Wide Push-ups",
            advancedVersion = "Decline Wide Push-ups",
            injurySafeAlternative = "Standard Incline Push-ups with neutral hand width",
            gifPlaceholderUrl = "wide_pushup"
        ),
        ExerciseEntity(
            id = 7,
            name = "Handstand Push-up",
            description = "The ultimate overhead pressing milestone, demanding extreme shoulder power, wrist stability, and core balance.",
            category = "Push",
            targetMuscles = listOf("Shoulders", "Triceps", "Trapezius", "Core"),
            difficulty = "Advanced",
            defaultReps = 5,
            defaultSets = 3,
            restTimeSeconds = 120,
            estimatedCalories = 8.0,
            instructions = listOf(
                "Kick up into a handstand against a solid, smooth wall, hands placed 6-8 inches away from the wall.",
                "Ensure your body is hollow and tight—core braced, glutes squeezed, toes pointed.",
                "Slowly lower yourself until your head lightly touches the floor, keeping elbows tucked forward.",
                "Press upward aggressively, driving through the floor to return to full arm lockout."
            ),
            commonMistakes = listOf(
                "Arching the lower back excessively (banana handstand), which strains the lumbar spine.",
                "Failing to tuck elbows, placing unsafe shearing forces on shoulder caps."
            ),
            beginnerVersion = "Feet-Elevated Pike Push-ups",
            advancedVersion = "Freestanding Handstand Push-ups",
            injurySafeAlternative = "Pike Push-ups with feet on the floor",
            gifPlaceholderUrl = "handstand_pushup"
        ),
        ExerciseEntity(
            id = 8,
            name = "Bench Dips",
            description = "A practical home-based triceps and shoulder extension prep drill using standard household furniture.",
            category = "Push",
            targetMuscles = listOf("Triceps", "Chest", "Anterior Shoulders"),
            difficulty = "Beginner",
            defaultReps = 12,
            defaultSets = 3,
            restTimeSeconds = 60,
            estimatedCalories = 4.2,
            instructions = listOf(
                "Sit on the edge of a stable bench or chair, grasping the edge next to your hips.",
                "Extend your legs forward, keeping knees slightly bent, and slide your glutes off the bench.",
                "Lower your hips by bending your elbows until your upper arms are roughly parallel to the floor.",
                "Press down firmly into the bench to return to the starting position, squeezing your triceps at the top."
            ),
            commonMistakes = listOf(
                "Shrugging shoulders up toward ears, which creates neck strain and shoulder impingement.",
                "Sinking too deep past 90-degrees, overloading the anterior shoulder capsule."
            ),
            beginnerVersion = "Bench Dips with bent knees (feet flat on floor)",
            advancedVersion = "Bench Dips with elevated feet or weighted dips",
            injurySafeAlternative = "Kneeling push-ups with hands narrow and elbows tucked",
            gifPlaceholderUrl = "bench_dips"
        ),

        // --- PULL CATEGORY (9 to 14) ---
        ExerciseEntity(
            id = 9,
            name = "Standard Pull-up",
            description = "The gold standard vertical pulling movement. Develops latissimus dorsi, upper back width, and bicep volume.",
            category = "Pull",
            targetMuscles = listOf("Lats", "Upper Back", "Biceps", "Forearms"),
            difficulty = "Intermediate",
            defaultReps = 8,
            defaultSets = 3,
            restTimeSeconds = 90,
            estimatedCalories = 6.5,
            instructions = listOf(
                "Hang from a bar with a pronated (overhand) grip, hands slightly wider than shoulder-width apart.",
                "Depress your scapula (pull shoulders down away from ears) to engage your lats before pulling.",
                "Drive your elbows down toward your ribs, pulling your chest up toward the bar.",
                "Lower yourself with full control until your arms are fully extended in a dead hang."
            ),
            commonMistakes = listOf(
                "Using leg momentum (kicking/kipping) rather than strict upper body pull.",
                "Failing to clear chin over the bar or short-changing the bottom range of motion."
            ),
            beginnerVersion = "Scapular Pull-ups or Lat Pulldowns with resistance band",
            advancedVersion = "Weighted Pull-ups or L-Sit Pull-ups",
            injurySafeAlternative = "Inverted row on a sturdy table or doorframe-supported row",
            gifPlaceholderUrl = "standard_pullup"
        ),
        ExerciseEntity(
            id = 10,
            name = "Chin-up",
            description = "A vertical pulling exercise with underhand grip, shifting substantial load to the biceps and lower lats.",
            category = "Pull",
            targetMuscles = listOf("Biceps", "Lats", "Upper Back", "Core"),
            difficulty = "Intermediate",
            defaultReps = 8,
            defaultSets = 3,
            restTimeSeconds = 90,
            estimatedCalories = 6.2,
            instructions = listOf(
                "Grasp the overhead bar with an underhand (supinated) grip, shoulder-width apart.",
                "Engage your shoulder blades, then pull upward, keeping your elbows tucked forward.",
                "Focus on leading with the chest and bringing the bar close to your clavicle.",
                "Inhale as you lower down in a slow, controlled negative phase to dead hang."
            ),
            commonMistakes = listOf(
                "Tensing neck and face, curving shoulders forward at the top.",
                "Incomplete elbow extension at the bottom."
            ),
            beginnerVersion = "Negative-only Chin-ups (jumping up, lowering slowly)",
            advancedVersion = "Weighted Chin-ups or L-Sit Chin-ups",
            injurySafeAlternative = "Horizontal rows under a dining table",
            gifPlaceholderUrl = "chin_up"
        ),
        ExerciseEntity(
            id = 11,
            name = "Inverted Row",
            description = "An exceptional horizontal pull that develops mid-back depth and rear shoulder health. Easily done under a sturdy table.",
            category = "Pull",
            targetMuscles = listOf("Upper Back", "Lats", "Rear Delts", "Core"),
            difficulty = "Beginner",
            defaultReps = 10,
            defaultSets = 3,
            restTimeSeconds = 60,
            estimatedCalories = 4.5,
            instructions = listOf(
                "Lie underneath a stable bar or table edge, grasping the edge with a shoulder-width grip.",
                "Walk your feet out, forming a rigid plank with heels on the floor and chest directly under the bar.",
                "Pull your chest to the bar by retracting your shoulder blades and driving elbows backward.",
                "Lower down with control to a full arm extension, keeping the hips elevated and core tight."
            ),
            commonMistakes = listOf(
                "Allowing hips to sag or lead the movement.",
                "Rounding shoulders at the top, shortening retraction."
            ),
            beginnerVersion = "Inverted Row with bent knees (knees 90-degrees, feet flat)",
            advancedVersion = "Inverted Row with elevated feet",
            injurySafeAlternative = "Doorframe rows while standing",
            gifPlaceholderUrl = "inverted_row"
        ),
        ExerciseEntity(
            id = 12,
            name = "Doorframe Row",
            description = "A creative home-friendly back exercise using any solid doorframe. Perfect for beginners or injury recovery.",
            category = "Pull",
            targetMuscles = listOf("Mid Back", "Biceps", "Trapezius"),
            difficulty = "Beginner",
            defaultReps = 12,
            defaultSets = 3,
            restTimeSeconds = 45,
            estimatedCalories = 3.5,
            instructions = listOf(
                "Stand facing the vertical edge of a sturdy doorframe.",
                "Place the balls of your feet close to the bottom of the frame, grabbing the frame with both hands at chest level.",
                "Lean your body backward to arm's length, keeping your body in a straight line.",
                "Pull your torso toward the frame by squeezing your shoulder blades together."
            ),
            commonMistakes = listOf(
                "Using leg strength to push rather than pulling with the back.",
                "Losing foot grip, sliding on slick floors."
            ),
            beginnerVersion = "Standing high doorframe lean-backs",
            advancedVersion = "Single-Arm Doorframe Row",
            injurySafeAlternative = "Standing resistance band rows",
            gifPlaceholderUrl = "doorframe_row"
        ),
        ExerciseEntity(
            id = 13,
            name = "Scapular Pull-up",
            description = "A crucial structural safety exercise targeting the lower traps and shoulder blade stabilizers.",
            category = "Pull",
            targetMuscles = listOf("Lower Trapezius", "Scapular Stabilizers", "Forearm Grip"),
            difficulty = "Beginner",
            defaultReps = 10,
            defaultSets = 2,
            restTimeSeconds = 45,
            estimatedCalories = 3.0,
            instructions = listOf(
                "Hang from a pull-up bar with an overhand grip, maintaining a fully straight body.",
                "Without bending your elbows, pull your shoulder blades down and together, lifting your body slightly.",
                "Hold this active shrug at the peak of contraction for 1-2 seconds.",
                "Slowly release back down into a passive dead hang."
            ),
            commonMistakes = listOf(
                "Bending the elbows to pull instead of isolating the shoulder blades.",
                "Holding the breath during the active shrug phase."
            ),
            beginnerVersion = "Feet-assisted scapular shrugs (standing on a stool under the bar)",
            advancedVersion = "Single-arm scapular pulls",
            injurySafeAlternative = "Prone 'Y-T-W' lifts on the floor",
            gifPlaceholderUrl = "scapular_pullup"
        ),
        ExerciseEntity(
            id = 14,
            name = "Archer Pull-up",
            description = "An elite pulling variation that shifts the majority of bodyweight onto a single arm.",
            category = "Pull",
            targetMuscles = listOf("Lats", "Biceps", "Forearms", "Core"),
            difficulty = "Advanced",
            defaultReps = 5,
            defaultSets = 3,
            restTimeSeconds = 120,
            estimatedCalories = 7.5,
            instructions = listOf(
                "Hang from a pull-up bar with a very wide grip.",
                "Pull yourself toward your right hand, while extending your left arm completely straight across the top of the bar.",
                "Lower back down smoothly to a dead hang.",
                "Repeat the motion pulling toward your left hand with the right arm straight."
            ),
            commonMistakes = listOf(
                "Bending the secondary arm, turning it into a normal wide grip pull-up.",
                "Kipping or swinging aggressively to cheat the single-arm load."
            ),
            beginnerVersion = "Wide-grip Pull-ups",
            advancedVersion = "One-Arm Pull-up progressions",
            injurySafeAlternative = "Inverted row with wide grip on table",
            gifPlaceholderUrl = "archer_pullup"
        ),

        // --- LEGS CATEGORY (15 to 24) ---
        ExerciseEntity(
            id = 15,
            name = "Bodyweight Squat",
            description = "The foundational lower body pattern targeting the quadriceps, hamstrings, and gluteus maximus.",
            category = "Legs",
            targetMuscles = listOf("Quads", "Glutes", "Hamstrings", "Calves"),
            difficulty = "Beginner",
            defaultReps = 20,
            defaultSets = 3,
            restTimeSeconds = 60,
            estimatedCalories = 5.0,
            instructions = listOf(
                "Stand with feet shoulder-width apart, toes pointing slightly outward (15-30 degrees).",
                "Initiate by hinging hips backward, then bend knees, keeping the heels flat on the floor.",
                "Lower until thighs are parallel to the floor or deeper, ensuring knees track over toes.",
                "Push through the midfoot to rise back to standing, fully extending hips at the top."
            ),
            commonMistakes = listOf(
                "Allowing knees to cave inward (valgus collapse), putting stress on the ACL.",
                "Lifting heels off the ground, shifting the load onto knee joints."
            ),
            beginnerVersion = "Box Squat (sitting back onto a secure chair)",
            advancedVersion = "Jump Squats or Bulgarian Split Squats",
            injurySafeAlternative = "Wall Sit for static joint-friendly quad loading",
            gifPlaceholderUrl = "bodyweight_squat"
        ),
        ExerciseEntity(
            id = 16,
            name = "Sumo Squat",
            description = "A wide-stance squat variation that targets the inner thighs (adductors) and glutes heavily.",
            category = "Legs",
            targetMuscles = listOf("Inner Thighs", "Glutes", "Quads", "Hamstrings"),
            difficulty = "Beginner",
            defaultReps = 15,
            defaultSets = 3,
            restTimeSeconds = 60,
            estimatedCalories = 4.8,
            instructions = listOf(
                "Set your feet wider than shoulder-width, toes turned outward at a 45-degree angle.",
                "Keep your spine upright, chest lifted, and hands in front of you.",
                "Lower your hips down vertically, ensuring your knees point outward in line with your toes.",
                "Drive through your heels to return to standing, contracting your inner thighs and glutes."
            ),
            commonMistakes = listOf(
                "Letting knees collapse inward rather than pushing them actively outward.",
                "Leaning too far forward, straining the lower back."
            ),
            beginnerVersion = "Sumo Squat holding onto a stable table for balance",
            advancedVersion = "Tempo Sumo Squat (3 second negative, 2 second hold)",
            injurySafeAlternative = "Glute Bridge with a wide stance",
            gifPlaceholderUrl = "sumo_squat"
        ),
        ExerciseEntity(
            id = 17,
            name = "Reverse Lunge",
            description = "A knee-friendly unilateral lower body exercise that targets glutes and quad control.",
            category = "Legs",
            targetMuscles = listOf("Glutes", "Quads", "Hamstrings", "Core"),
            difficulty = "Beginner",
            defaultReps = 12,
            defaultSets = 3,
            restTimeSeconds = 60,
            estimatedCalories = 5.2,
            instructions = listOf(
                "Stand tall with feet hip-width apart.",
                "Take a large step backward with your right leg, lowering your hips.",
                "Sink until your left thigh is parallel to the ground and your right knee hover 1 inch above floor.",
                "Push off your front heel to step forward, returning to the starting position."
            ),
            commonMistakes = listOf(
                "Banging the back knee hard on the floor.",
                "Stepping in a straight line ('tightrope' stance) which ruins balance. Keep feet hip-width."
            ),
            beginnerVersion = "Supported Reverse Lunge (holding a wall)",
            advancedVersion = "Jumping Lunges",
            injurySafeAlternative = "Glute Bridge to completely avoid knee flexion stress",
            gifPlaceholderUrl = "reverse_lunge"
        ),
        ExerciseEntity(
            id = 18,
            name = "Bulgarian Split Squat",
            description = "Unilateral lower body powerhouse. Destroys glutes, quads, and corrects left-right imbalances.",
            category = "Legs",
            targetMuscles = listOf("Glutes", "Quads", "Hamstrings", "Stabilizers"),
            difficulty = "Intermediate",
            defaultReps = 10,
            defaultSets = 3,
            restTimeSeconds = 90,
            estimatedCalories = 6.2,
            instructions = listOf(
                "Place the top of your back foot on a stable elevated surface (chair, sofa, or bed).",
                "Step your front foot forward far enough so that when you lower, your knee stays behind your toe line.",
                "Lower your hips vertically, bending both knees, keeping your torso upright or slightly leaning forward.",
                "Press through the front heel to return up, keeping the back foot strictly for balance."
            ),
            commonMistakes = listOf(
                "Placing front foot too close to the bench, leading to extreme knee shear.",
                "Letting the front knee wobble or cave inward."
            ),
            beginnerVersion = "Static Split Squats (both feet flat on the ground)",
            advancedVersion = "Deficit Bulgarian Split Squats",
            injurySafeAlternative = "Glute Bridges or Box Squats",
            gifPlaceholderUrl = "bulgarian_split_squat"
        ),
        ExerciseEntity(
            id = 19,
            name = "Glute Bridge",
            description = "An excellent posterior chain developer. Isolates the glutes and hamstrings without compressive spine loading.",
            category = "Legs",
            targetMuscles = listOf("Glutes", "Hamstrings", "Lower Back"),
            difficulty = "Beginner",
            defaultReps = 15,
            defaultSets = 3,
            restTimeSeconds = 45,
            estimatedCalories = 4.0,
            instructions = listOf(
                "Lie on your back on the floor, knees bent, feet flat on the floor hip-width apart.",
                "Place arms at your sides for stability.",
                "Drive through your heels to raise your hips toward the ceiling, creating a straight line from knee to shoulder.",
                "Squeeze your glutes tightly at the top for 1-2 seconds, then lower down smoothly."
            ),
            commonMistakes = listOf(
                "Arching the lower back excessively instead of tilting the pelvis to engage the glutes.",
                "Pushing through the toes instead of the heels."
            ),
            beginnerVersion = "Standard Glute Bridge",
            advancedVersion = "Single-Leg Glute Bridge",
            injurySafeAlternative = "Standard Glute Bridge (it is already the safest lower body choice)",
            gifPlaceholderUrl = "glute_bridge"
        ),
        ExerciseEntity(
            id = 20,
            name = "Calf Raises",
            description = "Isolates the calves (gastrocnemius and soleus) to improve ankle health and jump power.",
            category = "Legs",
            targetMuscles = listOf("Calves", "Achilles Tendon"),
            difficulty = "Beginner",
            defaultReps = 25,
            defaultSets = 3,
            restTimeSeconds = 45,
            estimatedCalories = 2.5,
            instructions = listOf(
                "Stand on a flat surface or the edge of a step, holding a wall or rail for balance.",
                "Lower your heels slightly below the step level (if using a step) to stretch the calves.",
                "Push through the balls of your feet to raise your heels as high as possible.",
                "Hold the peak contraction for 1 second, then lower down slowly."
            ),
            commonMistakes = listOf(
                "Bouncing up and down quickly without controlled pauses, utilizing tendon recoil rather than muscle contraction.",
                "Leaning the body forward instead of pushing straight up."
            ),
            beginnerVersion = "Flat ground Calf Raises",
            advancedVersion = "Single-Leg Calf Raises on a step",
            injurySafeAlternative = "Seated Calf Raises (pressing feet into floor while seated)",
            gifPlaceholderUrl = "calf_raises"
        ),
        ExerciseEntity(
            id = 21,
            name = "Pistol Squat",
            description = "The ultimate unilateral bodyweight leg exercise. Demands incredible ankle mobility, core balance, and pure quad power.",
            category = "Legs",
            targetMuscles = listOf("Quads", "Glutes", "Hamstrings", "Ankle Stabilizers"),
            difficulty = "Advanced",
            defaultReps = 4,
            defaultSets = 3,
            restTimeSeconds = 120,
            estimatedCalories = 7.8,
            instructions = listOf(
                "Stand on one leg, extending the other leg straight out in front of you.",
                "Reach your hands forward to act as a counterweight.",
                "Hinge your hips back and squat down fully on the standing leg, keeping the extended leg off the floor.",
                "Drive powerfully through the standing foot to return to standing upright."
            ),
            commonMistakes = listOf(
                "Letting the standing heel lift off the ground.",
                "Extreme spinal rounding under deep flexion."
            ),
            beginnerVersion = "Box Pistol Squat (sitting onto a chair) or Assisted Pistol Squat (holding a doorframe)",
            advancedVersion = "Weighted Pistol Squats",
            injurySafeAlternative = "Bulgarian Split Squat",
            gifPlaceholderUrl = "pistol_squat"
        ),
        ExerciseEntity(
            id = 22,
            name = "Jump Squat",
            description = "An explosive plyometric drill that builds power, fires up fast-twitch fibers, and cranks the heart rate.",
            category = "Legs",
            targetMuscles = listOf("Quads", "Hamstrings", "Glutes", "Cardio"),
            difficulty = "Intermediate",
            defaultReps = 12,
            defaultSets = 3,
            restTimeSeconds = 75,
            estimatedCalories = 7.0,
            instructions = listOf(
                "Stand with feet shoulder-width apart.",
                "Lower into a standard half-squat.",
                "Jump upward explosively, extending hips, knees, and ankles fully while reaching arms up.",
                "Land softly on the balls of your feet, immediately absorbing the shock by sinking back into the next squat."
            ),
            commonMistakes = listOf(
                "Landing hard with straight knees, risking joint damage.",
                "Letting knees cave in during takeoff or landing."
            ),
            beginnerVersion = "Fast Bodyweight Squats (no jumping)",
            advancedVersion = "Tuck Jump Squats",
            injurySafeAlternative = "Bodyweight Squat with calf raise at the top",
            gifPlaceholderUrl = "jump_squat"
        ),
        ExerciseEntity(
            id = 23,
            name = "Curtsy Lunge",
            description = "A lunge variation targeting the lateral glutes (gluteus medius) for outer hip strength and pelvic stability.",
            category = "Legs",
            targetMuscles = listOf("Lateral Glutes", "Inner Thighs", "Quads"),
            difficulty = "Intermediate",
            defaultReps = 12,
            defaultSets = 3,
            restTimeSeconds = 60,
            estimatedCalories = 5.0,
            instructions = listOf(
                "Stand with feet hip-width apart.",
                "Step your right foot back and diagonally to the left, crossing it behind your left leg like a curtsy.",
                "Bend both knees to lower your hips until your left thigh is parallel to the ground.",
                "Push through your left heel to stand back up, returning your right foot to the start."
            ),
            commonMistakes = listOf(
                "Twisting the front knee out of alignment with the toes.",
                "Leaning too aggressively to one side, losing lateral balance."
            ),
            beginnerVersion = "Standard Reverse Lunge",
            advancedVersion = "Curtsy Lunge with lateral leg lift",
            injurySafeAlternative = "Side Lying Clamshells for hip stabilizers",
            gifPlaceholderUrl = "curtsy_lunge"
        ),
        ExerciseEntity(
            id = 24,
            name = "Single-Leg Glute Bridge",
            description = "An intermediate posterior chain drill that forces each glute to work independently, removing muscle dominance.",
            category = "Legs",
            targetMuscles = listOf("Glutes", "Hamstrings", "Core", "Lower Back"),
            difficulty = "Intermediate",
            defaultReps = 10,
            defaultSets = 3,
            restTimeSeconds = 60,
            estimatedCalories = 4.8,
            instructions = listOf(
                "Lie on your back with knees bent and feet flat on the floor.",
                "Lift your right leg off the floor, keeping it bent or extending it straight into the air.",
                "Drive through your left heel to thrust your hips upward until they are fully locked out.",
                "Lower down slowly under tension, then repeat all reps before switching legs."
            ),
            commonMistakes = listOf(
                "Dropping or tilting the hips toward the floating leg side. Keep hips square.",
                "Over-arching the lower back at the top."
            ),
            beginnerVersion = "Standard two-leg Glute Bridge",
            advancedVersion = "Single-Leg Glute Bridge with shoulders elevated",
            injurySafeAlternative = "Standard Glute Bridge",
            gifPlaceholderUrl = "single_leg_glute_bridge"
        ),

        // --- CORE CATEGORY (25 to 34) ---
        ExerciseEntity(
            id = 25,
            name = "Standard Plank",
            description = "The absolute cornerstone of static core stability, strengthening the deep transverse abdominis and lower back.",
            category = "Core",
            targetMuscles = listOf("Transverse Abdominis", "Shoulders", "Glutes", "Lower Back"),
            difficulty = "Beginner",
            defaultReps = 0, // Isometric
            defaultSets = 3,
            defaultHoldTimeSeconds = 45,
            restTimeSeconds = 45,
            estimatedCalories = 3.5,
            instructions = listOf(
                "Place your forearms on the floor, elbows aligned directly under your shoulders.",
                "Extend your legs straight back, support yourself on the balls of your feet.",
                "Tuck your pelvis under slightly (posterior pelvic tilt) and squeeze your glutes and core hard.",
                "Maintain a rigid straight line from your heels to the back of your head, breathing normally."
            ),
            commonMistakes = listOf(
                "Sagging hips, which transfers the load onto the lower lumbar vertebrae and causes pain.",
                "Poking the butt high in the air, removing stress from the core muscles."
            ),
            beginnerVersion = "Knee Plank or Incline Plank (hands on table)",
            advancedVersion = "RKC Plank (active squeezing) or Long-Lever Plank",
            injurySafeAlternative = "Dead Bug (safer for lower back history)",
            gifPlaceholderUrl = "standard_plank"
        ),
        ExerciseEntity(
            id = 26,
            name = "Side Plank",
            description = "Isolates the lateral core stabilizers (obliques and quadratus lumborum) to safeguard the spine.",
            category = "Core",
            targetMuscles = listOf("Obliques", "Quadratus Lumborum", "Shoulders", "Glutes"),
            difficulty = "Beginner",
            defaultReps = 0, // Isometric
            defaultSets = 3,
            defaultHoldTimeSeconds = 30,
            restTimeSeconds = 45,
            estimatedCalories = 3.0,
            instructions = listOf(
                "Lie on your right side, legs stacked and extended straight.",
                "Prop yourself up on your right elbow, which should be directly under your right shoulder.",
                "Raise your hips until your body forms a straight line from feet to head.",
                "Hold this position, keeping your hips high and upper shoulder rolled back."
            ),
            commonMistakes = listOf(
                "Letting the hips droop toward the floor.",
                "Rolling the upper chest and hip forward instead of keeping them perfectly stacked."
            ),
            beginnerVersion = "Side Plank with knees bent (resting on knees instead of feet)",
            advancedVersion = "Side Plank with leg raises",
            injurySafeAlternative = "Standing oblique side bends (no weight)",
            gifPlaceholderUrl = "side_plank"
        ),
        ExerciseEntity(
            id = 27,
            name = "Bicycle Crunch",
            description = "Dynamic abdominal exercise combining flexion and rotation to light up the rectus abdominis and obliques.",
            category = "Core",
            targetMuscles = listOf("Rectus Abdominis", "Obliques", "Hip Flexors"),
            difficulty = "Intermediate",
            defaultReps = 20,
            defaultSets = 3,
            restTimeSeconds = 60,
            estimatedCalories = 5.0,
            instructions = listOf(
                "Lie flat on your back, lower back pressed into floor, hands lightly supporting your head.",
                "Lift your shoulder blades off the floor, raising knees to 90 degrees.",
                "Extend your right leg straight out while rotating your torso to bring your right elbow toward your left knee.",
                "Switch sides in a fluid, controlled bicycling motion (left elbow to right knee)."
            ),
            commonMistakes = listOf(
                "Yanking on the neck with the hands, straining the cervical spine.",
                "Moving too fast and using inertia rather than core muscle squeeze."
            ),
            beginnerVersion = "Bicycle Crunch with feet returning to floor on each rep",
            advancedVersion = "Hollow Body Bicycle Crunches",
            injurySafeAlternative = "Bird Dog (safer rotational stabilization)",
            gifPlaceholderUrl = "bicycle_crunch"
        ),
        ExerciseEntity(
            id = 28,
            name = "Hanging Leg Raise",
            description = "An elite abdominal exercise that targets the lower rectus abdominis and grip endurance.",
            category = "Core",
            targetMuscles = listOf("Lower Abs", "Hip Flexors", "Forearms / Grip"),
            difficulty = "Advanced",
            defaultReps = 8,
            defaultSets = 3,
            restTimeSeconds = 90,
            estimatedCalories = 6.0,
            instructions = listOf(
                "Hang from a bar with a full overhead grip, body relaxed and fully straight.",
                "Keep your legs straight and squeezed together.",
                "Raise your legs up to a 90-degree angle (or higher) strictly using abdominal contraction.",
                "Lower your legs back down with slow, controlled resistance to avoid swinging."
            ),
            commonMistakes = listOf(
                "Using momentum and swinging back and forth.",
                "Leaning backward excessively by shrugging the shoulders."
            ),
            beginnerVersion = "Hanging Knee Raises",
            advancedVersion = "Hanging Toes-To-Bar",
            injurySafeAlternative = "Lying Leg Raises on a soft mat",
            gifPlaceholderUrl = "hanging_leg_raise"
        ),
        ExerciseEntity(
            id = 29,
            name = "Lying Leg Raise",
            description = "A floor-based alternative to the hanging raise, focusing on lower abs and pelvic control.",
            category = "Core",
            targetMuscles = listOf("Lower Abs", "Hip Flexors", "Core"),
            difficulty = "Intermediate",
            defaultReps = 12,
            defaultSets = 3,
            restTimeSeconds = 60,
            estimatedCalories = 4.2,
            instructions = listOf(
                "Lie flat on your back, arms flat at your sides, palms down for stability.",
                "Press your lower back firmly into the floor (no space should be under your lumbar spine).",
                "Keep your legs straight and raise them to a vertical 90-degree position.",
                "Lower your legs slowly back toward the floor, stopping 2 inches before touching."
            ),
            commonMistakes = listOf(
                "Allowing the lower back to arch off the floor during descent, which strains the lumbar spine.",
                "Bending knees excessively to cheat the leverage."
            ),
            beginnerVersion = "Lying Single-Leg Raises or bent-knee reverse crunches",
            advancedVersion = "Lying Leg Raises with hip thrust at the top",
            injurySafeAlternative = "Dead Bug",
            gifPlaceholderUrl = "lying_leg_raise"
        ),
        ExerciseEntity(
            id = 30,
            name = "Hollow Body Hold",
            description = "The primary gymnastic standard for core compression and deep anterior chain connection.",
            category = "Core",
            targetMuscles = listOf("Transverse Abdominis", "Rectus Abdominis", "Hip Flexors"),
            difficulty = "Advanced",
            defaultReps = 0,
            defaultSets = 3,
            defaultHoldTimeSeconds = 30,
            restTimeSeconds = 60,
            estimatedCalories = 4.0,
            instructions = listOf(
                "Lie flat on your back, arms extended overhead, legs straight and together.",
                "Flatten your lower back into the floor by tilting your pelvis posteriorly.",
                "Simultaneously lift your legs (2-6 inches) and your shoulder blades/arms off the floor.",
                "Hold this banana-shaped posture, keeping the abs maximally compressed."
            ),
            commonMistakes = listOf(
                "The lower back lifting off the floor (this instantly ruins the safety and intent of the exercise).",
                "Lifting the legs too high to avoid tension."
            ),
            beginnerVersion = "Bent-knee hollow hold (knees tucked to chest)",
            advancedVersion = "Hollow Body Rocking",
            injurySafeAlternative = "Dead Bug",
            gifPlaceholderUrl = "hollow_body_hold"
        ),
        ExerciseEntity(
            id = 31,
            name = "Dead Bug",
            description = "A phenomenal, safe core coordination and stabilization exercise, perfect for back-pain sufferers.",
            category = "Core",
            targetMuscles = listOf("Deep Core", "Transverse Abdominis", "Coordinators"),
            difficulty = "Beginner",
            defaultReps = 16, // 8 per side
            defaultSets = 3,
            restTimeSeconds = 45,
            estimatedCalories = 3.0,
            instructions = listOf(
                "Lie flat on your back, arms pointing straight toward the ceiling, knees raised at 90-degree angles.",
                "Press your lower back into the floor completely.",
                "Slowly lower your right arm overhead while simultaneously extending your left leg straight out.",
                "Return to start, then repeat on the opposite side (left arm, right leg)."
            ),
            commonMistakes = listOf(
                "Allowing the back to lift or belly to bulge out during extensions.",
                "Moving matching side limb instead of opposite sides (loss of coordination)."
            ),
            beginnerVersion = "Dead Bug with legs only (arms static at ceiling)",
            advancedVersion = "Dead Bug holding a light resistance band overhead",
            injurySafeAlternative = "Dead Bug (it is already the ideal safety choice)",
            gifPlaceholderUrl = "dead_bug"
        ),
        ExerciseEntity(
            id = 32,
            name = "Russian Twists",
            description = "Develops rotational core stability and oblique capacity, essential for functional rotation.",
            category = "Core",
            targetMuscles = listOf("Obliques", "Rectus Abdominis", "Hip Flexors"),
            difficulty = "Intermediate",
            defaultReps = 20,
            defaultSets = 3,
            restTimeSeconds = 60,
            estimatedCalories = 4.5,
            instructions = listOf(
                "Sit on the floor with knees bent and feet flat or slightly elevated.",
                "Lean your torso back at a 45-degree angle, keeping your spine completely straight.",
                "Interlace your fingers in front of your chest.",
                "Rotate your torso and shoulders side to side, touching the floor on either side of your hips."
            ),
            commonMistakes = listOf(
                "Rounding the shoulders and spine, creating spinal shear under rotation.",
                "Moving only the arms instead of rotating the entire ribcage."
            ),
            beginnerVersion = "Russian Twists with heels resting firmly on floor",
            advancedVersion = "Russian Twists holding household weights, or feet elevated straight legs",
            injurySafeAlternative = "Bird Dog",
            gifPlaceholderUrl = "russian_twists"
        ),
        ExerciseEntity(
            id = 33,
            name = "Superman",
            description = "Strengthens the posterior chain (erector spinae, glutes, hamstrings) to balance dominant abdominal training.",
            category = "Core",
            targetMuscles = listOf("Erector Spinae", "Glutes", "Hamstrings", "Upper Back"),
            difficulty = "Beginner",
            defaultReps = 12,
            defaultSets = 3,
            restTimeSeconds = 45,
            estimatedCalories = 3.0,
            instructions = listOf(
                "Lie face down on your stomach, arms extended straight ahead, legs straight back.",
                "Simultaneously lift your arms, chest, and legs off the floor by squeezing your back and glutes.",
                "Hold the raised position for 2 seconds, keeping your neck neutral.",
                "Slowly lower back down to the starting position."
            ),
            commonMistakes = listOf(
                "Cranking the neck upward, straining the cervical spine.",
                "Bending the knees to raise the feet instead of using the glutes to lift the entire leg."
            ),
            beginnerVersion = "Superman with arms only, or alternating arm/leg lifts",
            advancedVersion = "Superman with static holds up to 30 seconds",
            injurySafeAlternative = "Bird Dog",
            gifPlaceholderUrl = "superman"
        ),
        ExerciseEntity(
            id = 34,
            name = "Bird Dog",
            description = "A classic low-impact spinal stabilization exercise recommended by physiotherapists globally.",
            category = "Core",
            targetMuscles = listOf("Multifidus", "Erector Spinae", "Glutes", "Shoulders"),
            difficulty = "Beginner",
            defaultReps = 12,
            defaultSets = 3,
            restTimeSeconds = 45,
            estimatedCalories = 2.8,
            instructions = listOf(
                "Begin on all fours on the floor, hands directly under shoulders and knees under hips.",
                "Keep your spine neutral and eyes focused slightly ahead of your hands.",
                "Slowly reach your right arm straight forward and left leg straight back.",
                "Hold for 1 second, then return to start and repeat on the opposite side."
            ),
            commonMistakes = listOf(
                "Arching the lower back or lifting the leg too high, which twists the pelvis.",
                "Wobbling or losing balance. Move slow and keep hips level."
            ),
            beginnerVersion = "Bird Dog extending only one limb at a time",
            advancedVersion = "Bird Dog from a plank position (extremely challenging)",
            injurySafeAlternative = "Bird Dog (ideal for lower-back safe rehabilitation)",
            gifPlaceholderUrl = "bird_dog"
        ),

        // --- CARDIO / HIIT CATEGORY (35 to 38) ---
        ExerciseEntity(
            id = 35,
            name = "Burpees",
            description = "A high-intensity, full-body metabolic drill that skyrockets heart rate and builds explosive stamina.",
            category = "Cardio",
            targetMuscles = listOf("Full Body", "Quads", "Chest", "Cardio"),
            difficulty = "Advanced",
            defaultReps = 10,
            defaultSets = 3,
            restTimeSeconds = 90,
            estimatedCalories = 11.0,
            instructions = listOf(
                "Stand tall, then drop quickly into a squat, placing your hands on the floor.",
                "Jump your feet back explosively into a push-up plank position.",
                "Drop your chest fully to the floor, then press back up immediately.",
                "Jump your feet forward back into a squat, then jump straight up with arms raised."
            ),
            commonMistakes = listOf(
                "Letting the hips crash into the floor during plank jump-back.",
                "Hard, stiff knee landings during the vertical jump."
            ),
            beginnerVersion = "Half Burpees (no push-up, walking feet back instead of jumping)",
            advancedVersion = "Burpee to Pull-up",
            injurySafeAlternative = "Jumping Jacks or high-pace standing shadow boxing",
            gifPlaceholderUrl = "burpees"
        ),
        ExerciseEntity(
            id = 36,
            name = "Mountain Climber",
            description = "Rapid core and shoulder endurance drill that maintains strong cardiovascular stress.",
            category = "Cardio",
            targetMuscles = listOf("Abs", "Shoulders", "Cardio", "Hip Flexors"),
            difficulty = "Intermediate",
            defaultReps = 30, // 15 per side
            defaultSets = 3,
            restTimeSeconds = 60,
            estimatedCalories = 8.0,
            instructions = listOf(
                "Set up in a strong high-plank position, hands under shoulders.",
                "Drive your right knee up toward your chest, keeping hips low.",
                "In a quick, fluid scissor motion, return your right foot to start while driving your left knee to chest.",
                "Run knees continuously under control, maintaining a flat back."
            ),
            commonMistakes = listOf(
                "Bouncing the hips high up into the air.",
                "Slouching the shoulders and head down."
            ),
            beginnerVersion = "Slow Mountain Climbers (no running pace, slow steps)",
            advancedVersion = "Mountain Climbers with hands on an unstable surface",
            injurySafeAlternative = "High Knees (standing version, avoids wrist compression)",
            gifPlaceholderUrl = "mountain_climbers"
        ),
        ExerciseEntity(
            id = 37,
            name = "Jumping Jacks",
            description = "A classical dynamic full-body rhythmic drill to prep the joints and elevate blood circulation.",
            category = "Cardio",
            targetMuscles = listOf("Calves", "Shoulders", "Cardio", "Adductors"),
            difficulty = "Beginner",
            defaultReps = 30,
            defaultSets = 3,
            restTimeSeconds = 45,
            estimatedCalories = 6.0,
            instructions = listOf(
                "Stand tall, arms resting at your sides, feet close together.",
                "Jump your feet outward wider than shoulder-width while sweeping arms up overhead.",
                "Jump back instantly, returning feet together and arms to your sides.",
                "Maintain a continuous, bouncy rhythm on the balls of your feet."
            ),
            commonMistakes = listOf(
                "Landing flat-footed with straight knees, jarring the joints.",
                "Asymmetrical arm swings."
            ),
            beginnerVersion = "Step Jacks (stepping one leg out at a time without jumping)",
            advancedVersion = "Star Jumps (explosive tuck jack in midair)",
            injurySafeAlternative = "Standing Step Jacks",
            gifPlaceholderUrl = "jumping_jacks"
        ),
        ExerciseEntity(
            id = 38,
            name = "High Knees",
            description = "In-place running format emphasizing high knee flexion to maximize hip flexor and cardiovascular demand.",
            category = "Cardio",
            targetMuscles = listOf("Hip Flexors", "Quads", "Cardio", "Calves"),
            difficulty = "Intermediate",
            defaultReps = 40,
            defaultSets = 3,
            restTimeSeconds = 60,
            estimatedCalories = 9.0,
            instructions = listOf(
                "Stand tall, feet hip-width apart.",
                "Begin running in place, lifting your knees as high as possible (ideally hips level).",
                "Pump your arms in coordination with your opposite legs.",
                "Land softly and bounce quickly off the balls of your feet."
            ),
            commonMistakes = listOf(
                "Leaning backward to cheat the leg height, which strains the lower back.",
                "Lifting feet only behind the body instead of front knees."
            ),
            beginnerVersion = "Marching in place (slow, strict hip heights)",
            advancedVersion = "High Knees with arms extended straight out front",
            injurySafeAlternative = "Low impact marching in place",
            gifPlaceholderUrl = "high_knees"
        ),

        // --- MOBILITY / WARM-UP (39 to 40) ---
        ExerciseEntity(
            id = 39,
            name = "Cat-Cow Stretch",
            description = "A gentle, therapeutic movement that improves spinal flexion and extension, relieving stiffness.",
            category = "Mobility",
            targetMuscles = listOf("Spinal Erectors", "Abdominals", "Neck", "Hips"),
            difficulty = "Beginner",
            defaultReps = 10,
            defaultSets = 2,
            restTimeSeconds = 30,
            estimatedCalories = 2.0,
            instructions = listOf(
                "Start on all fours, hands directly under shoulders and knees under hips.",
                "Inhale and drop your belly toward the floor, arching your back and lifting your head/gaze (Cow).",
                "Exhale and round your spine toward the ceiling, tucking your chin and tailbone (Cat).",
                "Flow smoothly between these two shapes, matching movement to deep breathing."
            ),
            commonMistakes = listOf(
                "Forcing extreme neck angles or spinal ranges that feel painful.",
                "Moving too quickly without focusing on articulation of each vertebra."
            ),
            beginnerVersion = "Standard Cat-Cow",
            advancedVersion = "Cat-Cow from a bear-plank position (knees floating)",
            injurySafeAlternative = "Standing thoracic cat-cow against a wall",
            gifPlaceholderUrl = "cat_cow"
        ),
        ExerciseEntity(
            id = 40,
            name = "World's Greatest Stretch",
            description = "The ultimate multi-joint dynamic mobility drill, opening hips, hamstrings, upper back, and shoulders.",
            category = "Mobility",
            targetMuscles = listOf("Hips / Hip Flexors", "Hamstrings", "Thoracic Spine", "Chest / Shoulders"),
            difficulty = "Beginner",
            defaultReps = 6, // 3 per side
            defaultSets = 2,
            restTimeSeconds = 30,
            estimatedCalories = 3.2,
            instructions = listOf(
                "Step into a deep lunge with your right foot forward, back left leg straight, hands flat on floor inside right foot.",
                "Lift your right hand off the floor and rotate your chest and arm toward the ceiling, gazing at your fingers.",
                "Return right hand to floor, then shift your hips backward, straightening the front leg to stretch hamstrings.",
                "Step forward to stand, then repeat the sequence on the opposite side."
            ),
            commonMistakes = listOf(
                "Allowing the back knee to sag completely to the floor during active rotation.",
                "Rushing through the stretches, failing to breathe into tight spots."
            ),
            beginnerVersion = "Modified lunge rotation with back knee resting on a cushion",
            advancedVersion = "Flowing through the sequence with active tempo holds",
            injurySafeAlternative = "Standing knee hugs and arm swings",
            gifPlaceholderUrl = "worlds_greatest_stretch"
        )
    )
}
