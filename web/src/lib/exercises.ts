import type {Exercise} from "./types";
export const EXERCISES:Exercise[]=[
  {
    "id": "barbell_bench_press",
    "name": "Barbell Bench Press",
    "muscle": "Chest",
    "primaryMuscles": [
      "Chest"
    ],
    "secondary": [
      "Triceps",
      "Shoulders"
    ],
    "equipment": "Barbell",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Lie flat with eyes under the bar, feet planted, shoulder blades retracted and depressed.",
    "instructions": "1. Grip slightly wider than shoulder width.\n2. Unrack over chest.\n3. Lower bar to mid-chest with elbows ~45°.\n4. Press up and slightly back to lockout.",
    "breathingCue": "Inhale at the top, brace during descent, exhale past the sticking point.",
    "commonMistakes": "Flaring elbows 90°, bouncing bar off chest, lifting hips off the bench.",
    "alternatives": [
      "dumbbell_bench_press",
      "smith_bench_press",
      "machine_chest_press"
    ],
    "popular": true
  },
  {
    "id": "incline_barbell_bench",
    "name": "Incline Barbell Bench Press",
    "muscle": "Chest",
    "primaryMuscles": [
      "Chest"
    ],
    "secondary": [
      "Shoulders",
      "Triceps"
    ],
    "equipment": "Barbell",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Set bench to 30°. Retract scapulae and plant feet firmly.",
    "instructions": "1. Unrack directly above upper chest.\n2. Lower with control to upper clavicle line.\n3. Drive straight up without arching excessively.",
    "breathingCue": "Inhale lowering, exhale pressing.",
    "commonMistakes": "Setting bench too steep (45°+ turns into shoulder press), bouncing bar.",
    "alternatives": [
      "incline_dumbbell_press",
      "incline_smith_press"
    ],
    "popular": true
  },
  {
    "id": "decline_barbell_bench",
    "name": "Decline Barbell Bench Press",
    "muscle": "Chest",
    "primaryMuscles": [
      "Chest"
    ],
    "secondary": [
      "Triceps",
      "Shoulders"
    ],
    "equipment": "Barbell",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Secure legs on decline bench, grip bar comfortably wide.",
    "instructions": "1. Unrack over lower chest.\n2. Lower to bottom of sternum.\n3. Press powerfully to lockout.",
    "breathingCue": "Inhale down, exhale up.",
    "commonMistakes": "Losing scapular tension, dropping bar toward throat.",
    "alternatives": [
      "weighted_dip",
      "cable_high_to_low_fly"
    ],
    "popular": false
  },
  {
    "id": "dumbbell_bench_press",
    "name": "Dumbbell Bench Press",
    "muscle": "Chest",
    "primaryMuscles": [
      "Chest"
    ],
    "secondary": [
      "Triceps",
      "Shoulders"
    ],
    "equipment": "Dumbbell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Sit on flat bench with dumbbells on thighs, kick back into position.",
    "instructions": "1. Start dumbbells over chest, palms forward.\n2. Lower until slight stretch beside chest.\n3. Press inward smoothly without clanging bells.",
    "breathingCue": "Inhale lowering, exhale driving up.",
    "commonMistakes": "Cutting range short, over-flaring elbows.",
    "alternatives": [
      "barbell_bench_press",
      "machine_chest_press"
    ],
    "popular": true
  },
  {
    "id": "incline_dumbbell_press",
    "name": "Incline Dumbbell Press",
    "muscle": "Chest",
    "primaryMuscles": [
      "Chest"
    ],
    "secondary": [
      "Shoulders",
      "Triceps"
    ],
    "equipment": "Dumbbell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Bench at 30°, dumbbells resting above upper chest.",
    "instructions": "1. Lower elbows slightly tucked toward torso.\n2. Pause briefly at chest level.\n3. Press dumbbells up and slightly together.",
    "breathingCue": "Inhale down, exhale pressing up.",
    "commonMistakes": "Arching lower back off pad, too steep bench angle.",
    "alternatives": [
      "incline_barbell_bench",
      "low_to_high_cable_fly"
    ],
    "popular": true
  },
  {
    "id": "dumbbell_fly",
    "name": "Dumbbell Chest Fly",
    "muscle": "Chest",
    "primaryMuscles": [
      "Chest"
    ],
    "secondary": [
      "Shoulders"
    ],
    "equipment": "Dumbbell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Lie flat with dumbbells pressed together, elbows slightly bent.",
    "instructions": "1. Open arms in a wide arc until chest feels stretched.\n2. Keep fixed slight bend in elbows.\n3. Squeeze chest to hug arms back up.",
    "breathingCue": "Inhale opening wide, exhale squeezing together.",
    "commonMistakes": "Straightening elbows completely, lowering too far for shoulders.",
    "alternatives": [
      "pec_deck_fly",
      "cable_crossover"
    ],
    "popular": false
  },
  {
    "id": "cable_crossover",
    "name": "Cable Crossover Fly",
    "muscle": "Chest",
    "primaryMuscles": [
      "Chest"
    ],
    "secondary": [
      "Shoulders"
    ],
    "equipment": "Cable",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Set pulleys chest height, step forward into staggered stance.",
    "instructions": "1. Start with arms wide and slight elbow bend.\n2. Sweep hands together in front of chest.\n3. Pause 1 second in contraction and slowly return.",
    "breathingCue": "Exhale on squeeze, inhale returning.",
    "commonMistakes": "Turning fly into a press, swinging torso.",
    "alternatives": [
      "pec_deck_fly",
      "dumbbell_fly"
    ],
    "popular": true
  },
  {
    "id": "low_to_high_cable_fly",
    "name": "Low-to-High Cable Fly",
    "muscle": "Chest",
    "primaryMuscles": [
      "Chest"
    ],
    "secondary": [
      "Shoulders"
    ],
    "equipment": "Cable",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Pulleys set low, hold D-handles palms up.",
    "instructions": "1. Scoop arms upward and inward to chin level.\n2. Squeeze upper pecs hard.\n3. Control return down.",
    "breathingCue": "Exhale driving up, inhale lowering.",
    "commonMistakes": "Shrugging traps, bending elbows excessively.",
    "alternatives": [
      "incline_dumbbell_press"
    ],
    "popular": false
  },
  {
    "id": "cable_high_to_low_fly",
    "name": "High-to-Low Cable Fly",
    "muscle": "Chest",
    "primaryMuscles": [
      "Chest"
    ],
    "secondary": [
      "Shoulders"
    ],
    "equipment": "Cable",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Pulleys at top notch, slight forward lean.",
    "instructions": "1. Drive handles downward and inward in front of hips.\n2. Squeeze lower chest.\n3. Slowly open arms back up.",
    "breathingCue": "Exhale bringing together, inhale returning.",
    "commonMistakes": "Hunching shoulders forward, using body momentum.",
    "alternatives": [
      "chest_dip",
      "decline_barbell_bench"
    ],
    "popular": false
  },
  {
    "id": "pec_deck_fly",
    "name": "Pec Deck Machine Fly",
    "muscle": "Chest",
    "primaryMuscles": [
      "Chest"
    ],
    "secondary": [
      "Shoulders"
    ],
    "equipment": "Machine",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Adjust seat so handles align with mid-chest, back flat on pad.",
    "instructions": "1. Grip handles with elbows slightly bent.\n2. Sweep arms together smoothly.\n3. Hold peak squeeze and open slowly.",
    "breathingCue": "Exhale closing, inhale opening.",
    "commonMistakes": "Letting shoulders roll off pad, slamming weight stack.",
    "alternatives": [
      "cable_crossover",
      "dumbbell_fly"
    ],
    "popular": true
  },
  {
    "id": "machine_chest_press",
    "name": "Machine Chest Press",
    "muscle": "Chest",
    "primaryMuscles": [
      "Chest"
    ],
    "secondary": [
      "Triceps",
      "Shoulders"
    ],
    "equipment": "Machine",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Seat set so grips align with mid-chest, feet grounded.",
    "instructions": "1. Press handles forward without locking shoulders forward.\n2. Control return until handles near chest.\n3. Repeat smoothly.",
    "breathingCue": "Exhale pushing, inhale returning.",
    "commonMistakes": "Short range of motion, lifting head off pad.",
    "alternatives": [
      "barbell_bench_press",
      "plate_loaded_chest_press"
    ],
    "popular": false
  },
  {
    "id": "plate_loaded_chest_press",
    "name": "Plate-Loaded Incline Press",
    "muscle": "Chest",
    "primaryMuscles": [
      "Chest"
    ],
    "secondary": [
      "Shoulders",
      "Triceps"
    ],
    "equipment": "Plate Loaded",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Back flat on angled pad, grip handles firmly.",
    "instructions": "1. Drive arms forward and up smoothly.\n2. Pause briefly.\n3. Lower slowly for deep stretch.",
    "breathingCue": "Exhale pushing, inhale lowering.",
    "commonMistakes": "Using momentum out of bottom position.",
    "alternatives": [
      "incline_dumbbell_press",
      "incline_barbell_bench"
    ],
    "popular": false
  },
  {
    "id": "smith_bench_press",
    "name": "Smith Machine Bench Press",
    "muscle": "Chest",
    "primaryMuscles": [
      "Chest"
    ],
    "secondary": [
      "Triceps",
      "Shoulders"
    ],
    "equipment": "Smith Machine",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Center bench under bar so bar tracks over mid-chest.",
    "instructions": "1. Unhook bar smoothly.\n2. Lower with control to chest.\n3. Drive straight up along fixed path.",
    "breathingCue": "Inhale lowering, exhale pressing.",
    "commonMistakes": "Positioning bench too far forward or back.",
    "alternatives": [
      "barbell_bench_press"
    ],
    "popular": false
  },
  {
    "id": "push_up",
    "name": "Push-Up",
    "muscle": "Chest",
    "primaryMuscles": [
      "Chest"
    ],
    "secondary": [
      "Triceps",
      "Shoulders",
      "Abs"
    ],
    "equipment": "Bodyweight",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "BODYWEIGHT",
    "startPosition": "High plank with hands slightly wider than shoulders, core tight.",
    "instructions": "1. Lower body as one rigid plank until chest grazes floor.\n2. Drive floor away to full lockout.",
    "breathingCue": "Inhale lowering, exhale pushing up.",
    "commonMistakes": "Sagging hips, flaring elbows straight out.",
    "alternatives": [
      "dumbbell_bench_press",
      "ring_push_up"
    ],
    "popular": true
  },
  {
    "id": "chest_dip",
    "name": "Weighted Chest Dip",
    "muscle": "Chest",
    "primaryMuscles": [
      "Chest"
    ],
    "secondary": [
      "Triceps",
      "Shoulders"
    ],
    "equipment": "Bodyweight",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Grip parallel bars, lean torso forward ~25°.",
    "instructions": "1. Lower until shoulders slightly below elbows.\n2. Press back up keeping forward torso angle.",
    "breathingCue": "Inhale down, exhale up.",
    "commonMistakes": "Going too deep on tight shoulders, staying completely upright.",
    "alternatives": [
      "decline_barbell_bench",
      "cable_high_to_low_fly"
    ],
    "popular": false
  },
  {
    "id": "ring_push_up",
    "name": "Suspension Ring Push-Up",
    "muscle": "Chest",
    "primaryMuscles": [
      "Chest"
    ],
    "secondary": [
      "Triceps",
      "Shoulders",
      "Abs"
    ],
    "equipment": "Suspension",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "BODYWEIGHT",
    "startPosition": "Hold gymnastic rings/TRX straps, body rigid in plank.",
    "instructions": "1. Lower chest between rings with control.\n2. Press up and squeeze rings slightly together at top.",
    "breathingCue": "Inhale down, exhale up.",
    "commonMistakes": "Letting rings drift out uncontrollably.",
    "alternatives": [
      "push_up"
    ],
    "popular": false
  },
  {
    "id": "band_chest_press",
    "name": "Resistance Band Chest Press",
    "muscle": "Chest",
    "primaryMuscles": [
      "Chest"
    ],
    "secondary": [
      "Triceps",
      "Shoulders"
    ],
    "equipment": "Resistance Band",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Anchor band behind torso at chest height, staggered stance.",
    "instructions": "1. Press handles forward until arms extend.\n2. Control tension back to chest.",
    "breathingCue": "Exhale pushing, inhale returning.",
    "commonMistakes": "Leaning back and arching spine.",
    "alternatives": [
      "push_up"
    ],
    "popular": false
  },
  {
    "id": "pull_up",
    "name": "Pull-Up",
    "muscle": "Back",
    "primaryMuscles": [
      "Back"
    ],
    "secondary": [
      "Biceps",
      "Back",
      "Forearms"
    ],
    "equipment": "Bodyweight",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "BODYWEIGHT",
    "startPosition": "Dead hang slightly wider than shoulders, core braced.",
    "instructions": "1. Pull shoulder blades down.\n2. Drive elbows toward hips until chin clears bar.\n3. Lower fully to dead hang.",
    "breathingCue": "Exhale pulling up, inhale lowering.",
    "commonMistakes": "Kipping/swinging legs, half-reps without full stretch.",
    "alternatives": [
      "lat_pulldown",
      "assisted_pull_up"
    ],
    "popular": true
  },
  {
    "id": "assisted_pull_up",
    "name": "Assisted Pull-Up",
    "muscle": "Back",
    "primaryMuscles": [
      "Back"
    ],
    "secondary": [
      "Biceps",
      "Back"
    ],
    "equipment": "Machine",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "ASSISTED_BODYWEIGHT",
    "startPosition": "Kneel on counterweight pad, grip overhand bar wide.",
    "instructions": "1. Pull chest upward toward bar.\n2. Lower with full lat stretch.",
    "breathingCue": "Exhale pulling, inhale lowering.",
    "commonMistakes": "Using momentum off bottom.",
    "alternatives": [
      "lat_pulldown",
      "pull_up"
    ],
    "popular": false
  },
  {
    "id": "lat_pulldown",
    "name": "Lat Pulldown",
    "muscle": "Back",
    "primaryMuscles": [
      "Back"
    ],
    "secondary": [
      "Biceps",
      "Back",
      "Shoulders"
    ],
    "equipment": "Cable",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Thighs locked under pad, wide overhand grip.",
    "instructions": "1. Slight torso lean back.\n2. Pull bar to upper chest driving elbows down.\n3. Control return to full stretch.",
    "breathingCue": "Exhale pulling down, inhale rising.",
    "commonMistakes": "Swinging torso excessively, pulling behind neck.",
    "alternatives": [
      "pull_up",
      "straight_arm_pulldown"
    ],
    "popular": true
  },
  {
    "id": "straight_arm_pulldown",
    "name": "Straight-Arm Lat Pulldown",
    "muscle": "Back",
    "primaryMuscles": [
      "Back"
    ],
    "secondary": [
      "Abs",
      "Triceps"
    ],
    "equipment": "Cable",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Face high pulley holding rope/straight bar, slight hinge.",
    "instructions": "1. Keep elbows softly locked.\n2. Sweep bar in an arc to thighs.\n3. Return slowly feeling lats stretch.",
    "breathingCue": "Exhale pulling down, inhale lifting.",
    "commonMistakes": "Bending elbows into a triceps pushdown.",
    "alternatives": [
      "dumbbell_pullover"
    ],
    "popular": false
  },
  {
    "id": "barbell_row",
    "name": "Barbell Bent-Over Row",
    "muscle": "Back",
    "primaryMuscles": [
      "Back"
    ],
    "secondary": [
      "Lower Back",
      "Biceps",
      "Shoulders",
      "Traps"
    ],
    "equipment": "Barbell",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Hinge at hips to ~45° torso angle, flat spine, grip shoulder width.",
    "instructions": "1. Pull bar toward lower ribs/upper abdomen.\n2. Squeeze shoulder blades together at top.\n3. Lower under control.",
    "breathingCue": "Inhale braced, exhale rowing up.",
    "commonMistakes": "Rounding lower back, standing upright and shrugging.",
    "alternatives": [
      "chest_supported_row",
      "dumbbell_row"
    ],
    "popular": true
  },
  {
    "id": "dumbbell_row",
    "name": "One-Arm Dumbbell Row",
    "muscle": "Back",
    "primaryMuscles": [
      "Back"
    ],
    "secondary": [
      "Back",
      "Biceps",
      "Shoulders"
    ],
    "equipment": "Dumbbell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Support one hand and knee on bench, flat back.",
    "instructions": "1. Let dumbbell stretch down slightly.\n2. Pull elbow in an arc toward hip.\n3. Squeeze lat and lower smoothly.",
    "breathingCue": "Exhale pulling, inhale lowering.",
    "commonMistakes": "Twisting torso to heave weight.",
    "alternatives": [
      "barbell_row",
      "seated_cable_row"
    ],
    "popular": true
  },
  {
    "id": "seated_cable_row",
    "name": "Seated Cable Row",
    "muscle": "Back",
    "primaryMuscles": [
      "Back"
    ],
    "secondary": [
      "Biceps",
      "Shoulders",
      "Traps"
    ],
    "equipment": "Cable",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Feet on platform, knees slightly bent, tall spine.",
    "instructions": "1. Pull handle into lower abdomen keeping torso steady.\n2. Retract scapulae hard.\n3. Extend forward for full stretch.",
    "breathingCue": "Exhale pulling, inhale extending.",
    "commonMistakes": "Rocking wildly backward and forward.",
    "alternatives": [
      "chest_supported_row",
      "barbell_row"
    ],
    "popular": true
  },
  {
    "id": "chest_supported_row",
    "name": "Chest-Supported T-Bar Row",
    "muscle": "Back",
    "primaryMuscles": [
      "Back"
    ],
    "secondary": [
      "Back",
      "Shoulders",
      "Traps",
      "Biceps"
    ],
    "equipment": "Plate Loaded",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Chest firmly against incline pad, neutral or wide grip.",
    "instructions": "1. Drive elbows back and squeeze mid-back.\n2. Pause 1 second.\n3. Lower slowly to full stretch.",
    "breathingCue": "Exhale pulling, inhale lowering.",
    "commonMistakes": "Lifting chest off pad during pull.",
    "alternatives": [
      "seated_cable_row",
      "barbell_row"
    ],
    "popular": false
  },
  {
    "id": "conventional_deadlift",
    "name": "Barbell Conventional Deadlift",
    "muscle": "Back",
    "primaryMuscles": [
      "Back",
      "Lower Back",
      "Hamstrings",
      "Glutes"
    ],
    "secondary": [
      "Back",
      "Traps",
      "Quadriceps",
      "Forearms",
      "Full Body"
    ],
    "equipment": "Barbell",
    "category": "ADVANCED",
    "difficulty": "ADVANCED",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Mid-foot under bar, hip-width stance, grip just outside knees, flat spine.",
    "instructions": "1. Pull slack out of bar and brace hard.\n2. Push floor away keeping bar against shins.\n3. Lock hips and knees tall at top.\n4. Hinge back down with control.",
    "breathingCue": "Deep brace before pull, exhale at lockout or bottom.",
    "commonMistakes": "Rounding lumbar spine, jerking bar off floor, hyperextending top.",
    "alternatives": [
      "trap_bar_deadlift",
      "romanian_deadlift"
    ],
    "popular": true
  },
  {
    "id": "back_extension",
    "name": "45° Back Extension",
    "muscle": "Lower Back",
    "primaryMuscles": [
      "Lower Back",
      "Glutes"
    ],
    "secondary": [
      "Hamstrings"
    ],
    "equipment": "Machine",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Pad just below hip crease, spine neutral, hands across chest.",
    "instructions": "1. Hinge down slowly until slight hamstring stretch.\n2. Contract glutes and lower back to straight body line.",
    "breathingCue": "Inhale lowering, exhale rising.",
    "commonMistakes": "Hyperextending spine past neutral line.",
    "alternatives": [
      "good_morning",
      "romanian_deadlift"
    ],
    "popular": false
  },
  {
    "id": "barbell_shrug",
    "name": "Barbell Shrug",
    "muscle": "Traps",
    "primaryMuscles": [
      "Traps",
      "Back"
    ],
    "secondary": [
      "Forearms",
      "Neck"
    ],
    "equipment": "Barbell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Stand tall holding barbell in front of thighs.",
    "instructions": "1. Elevate shoulders straight up toward ears.\n2. Hold 1 second peak squeeze.\n3. Lower slowly.",
    "breathingCue": "Exhale up, inhale down.",
    "commonMistakes": "Rolling shoulders in circles, bending elbows.",
    "alternatives": [
      "dumbbell_shrug"
    ],
    "popular": false
  },
  {
    "id": "dumbbell_shrug",
    "name": "Dumbbell Shrug",
    "muscle": "Traps",
    "primaryMuscles": [
      "Traps"
    ],
    "secondary": [
      "Forearms",
      "Back"
    ],
    "equipment": "Dumbbell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Hold dumbbells at sides with neutral grip.",
    "instructions": "1. Drive shoulders straight up.\n2. Squeeze traps and lower under control.",
    "breathingCue": "Exhale shrugging, inhale lowering.",
    "commonMistakes": "Forward head jutting.",
    "alternatives": [
      "barbell_shrug"
    ],
    "popular": false
  },
  {
    "id": "trx_row",
    "name": "Suspension Inverted Row",
    "muscle": "Back",
    "primaryMuscles": [
      "Back"
    ],
    "secondary": [
      "Back",
      "Biceps",
      "Shoulders",
      "Abs"
    ],
    "equipment": "Suspension",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "BODYWEIGHT",
    "startPosition": "Hold straps leaned back with rigid body line.",
    "instructions": "1. Pull chest to handles squeezing shoulder blades.\n2. Lower smoothly without sagging hips.",
    "breathingCue": "Exhale pulling, inhale lowering.",
    "commonMistakes": "Shrugging shoulders up toward ears.",
    "alternatives": [
      "seated_cable_row"
    ],
    "popular": false
  },
  {
    "id": "kettlebell_row",
    "name": "Kettlebell Gorilla Row",
    "muscle": "Back",
    "primaryMuscles": [
      "Back"
    ],
    "secondary": [
      "Biceps",
      "Lower Back",
      "Abs"
    ],
    "equipment": "Kettlebell",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Wide stance, hinged deeply, one hand braced on kettlebell.",
    "instructions": "1. Row opposite kettlebell toward hip.\n2. Lower to floor and alternate.",
    "breathingCue": "Exhale pulling each side.",
    "commonMistakes": "Rounding back or losing hip hinge.",
    "alternatives": [
      "dumbbell_row"
    ],
    "popular": false
  },
  {
    "id": "band_pull_apart",
    "name": "Band Pull-Apart",
    "muscle": "Shoulders",
    "primaryMuscles": [
      "Shoulders",
      "Back"
    ],
    "secondary": [
      "Traps"
    ],
    "equipment": "Resistance Band",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "REPS_ONLY",
    "startPosition": "Hold band at shoulder height with straight arms.",
    "instructions": "1. Pull band apart until it touches chest.\n2. Squeeze rear delts and upper back.\n3. Control return.",
    "breathingCue": "Exhale pulling apart.",
    "commonMistakes": "Shrugging traps, bending elbows.",
    "alternatives": [
      "face_pull"
    ],
    "popular": false
  },
  {
    "id": "dumbbell_pullover",
    "name": "Dumbbell Pullover",
    "muscle": "Back",
    "primaryMuscles": [
      "Back",
      "Chest"
    ],
    "secondary": [
      "Triceps",
      "Abs"
    ],
    "equipment": "Dumbbell",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Lie flat or across bench holding one dumbbell overhead.",
    "instructions": "1. Arc dumbbell back behind head with slight elbow bend.\n2. Pull back over chest focusing on lats.",
    "breathingCue": "Inhale stretching back, exhale pulling over.",
    "commonMistakes": "Bending elbows into skullcrusher, arching lower back excessively.",
    "alternatives": [
      "straight_arm_pulldown"
    ],
    "popular": false
  },
  {
    "id": "overhead_press",
    "name": "Barbell Overhead Press",
    "muscle": "Shoulders",
    "primaryMuscles": [
      "Shoulders"
    ],
    "secondary": [
      "Lateral Delts",
      "Triceps",
      "Traps",
      "Abs"
    ],
    "equipment": "Barbell",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Bar resting on front delts, grip just outside shoulders, glutes/abs tight.",
    "instructions": "1. Tuck chin slightly.\n2. Press bar vertically overhead.\n3. Push head slightly through at lockout.\n4. Lower smoothly to collarbone.",
    "breathingCue": "Brace before press, exhale past top.",
    "commonMistakes": "Leaning far back turning into incline press, soft core.",
    "alternatives": [
      "dumbbell_shoulder_press",
      "smith_shoulder_press"
    ],
    "popular": true
  },
  {
    "id": "dumbbell_shoulder_press",
    "name": "Seated Dumbbell Shoulder Press",
    "muscle": "Shoulders",
    "primaryMuscles": [
      "Shoulders"
    ],
    "secondary": [
      "Lateral Delts",
      "Triceps"
    ],
    "equipment": "Dumbbell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Upright bench slightly reclined (80°), dumbbells at ear level.",
    "instructions": "1. Press dumbbells straight overhead smoothly.\n2. Lower until handles near shoulders.",
    "breathingCue": "Exhale pressing, inhale lowering.",
    "commonMistakes": "Excessive back arch, bouncing dumbbells.",
    "alternatives": [
      "overhead_press",
      "machine_shoulder_press"
    ],
    "popular": true
  },
  {
    "id": "arnold_press",
    "name": "Arnold Dumbbell Press",
    "muscle": "Shoulders",
    "primaryMuscles": [
      "Shoulders",
      "Lateral Delts"
    ],
    "secondary": [
      "Triceps"
    ],
    "equipment": "Dumbbell",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Dumbbells held in front of face with palms facing you.",
    "instructions": "1. Rotate palms outward as you press overhead.\n2. Reverse rotation smoothly on descent.",
    "breathingCue": "Exhale pressing, inhale rotating down.",
    "commonMistakes": "Rushing rotation, using too heavy weight.",
    "alternatives": [
      "dumbbell_shoulder_press"
    ],
    "popular": false
  },
  {
    "id": "lateral_raise",
    "name": "Dumbbell Lateral Raise",
    "muscle": "Shoulders",
    "primaryMuscles": [
      "Shoulders",
      "Lateral Delts"
    ],
    "secondary": [
      "Traps"
    ],
    "equipment": "Dumbbell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Stand tall holding dumbbells at sides, slight elbow bend.",
    "instructions": "1. Lead with elbows raising arms in scapular plane to shoulder height.\n2. Lower slowly controlling negative.",
    "breathingCue": "Exhale lifting, inhale lowering.",
    "commonMistakes": "Swinging hips, shrugging traps, going way above shoulders.",
    "alternatives": [
      "cable_lateral_raise",
      "machine_lateral_raise"
    ],
    "popular": true
  },
  {
    "id": "cable_lateral_raise",
    "name": "Cable Lateral Raise",
    "muscle": "Shoulders",
    "primaryMuscles": [
      "Shoulders",
      "Lateral Delts"
    ],
    "secondary": [
      "Traps"
    ],
    "equipment": "Cable",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Low pulley beside hip, stand perpendicular to cable.",
    "instructions": "1. Raise arm out to side maintaining steady tension.\n2. Pause briefly at shoulder level.\n3. Lower slowly.",
    "breathingCue": "Exhale raising, inhale lowering.",
    "commonMistakes": "Twisting torso to pull weight.",
    "alternatives": [
      "lateral_raise"
    ],
    "popular": false
  },
  {
    "id": "machine_lateral_raise",
    "name": "Machine Lateral Raise",
    "muscle": "Shoulders",
    "primaryMuscles": [
      "Shoulders",
      "Lateral Delts"
    ],
    "secondary": [
      "Traps"
    ],
    "equipment": "Machine",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Elbows against pads, shoulders aligned with machine pivot.",
    "instructions": "1. Drive elbows outward to parallel.\n2. Control return without resting stack.",
    "breathingCue": "Exhale up, inhale down.",
    "commonMistakes": "Shrugging shoulders up.",
    "alternatives": [
      "lateral_raise"
    ],
    "popular": false
  },
  {
    "id": "face_pull",
    "name": "Cable Face Pull",
    "muscle": "Shoulders",
    "primaryMuscles": [
      "Shoulders",
      "Back"
    ],
    "secondary": [
      "Traps",
      "Shoulders"
    ],
    "equipment": "Cable",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Rope attached above head height, thumbs pointing back.",
    "instructions": "1. Pull rope toward forehead while externally rotating hands.\n2. Squeeze rear delts hard.\n3. Return smoothly.",
    "breathingCue": "Exhale pulling, inhale extending.",
    "commonMistakes": "Using heavy weight and leaning way back.",
    "alternatives": [
      "reverse_pec_deck",
      "band_pull_apart"
    ],
    "popular": true
  },
  {
    "id": "reverse_pec_deck",
    "name": "Reverse Pec Deck Fly",
    "muscle": "Shoulders",
    "primaryMuscles": [
      "Shoulders"
    ],
    "secondary": [
      "Back",
      "Traps"
    ],
    "equipment": "Machine",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Chest against pad, handles at shoulder height.",
    "instructions": "1. Sweep arms out and back keeping elbows slightly soft.\n2. Pause peak squeeze and return slowly.",
    "breathingCue": "Exhale sweeping back, inhale closing.",
    "commonMistakes": "Over-arching lower back, slamming weight.",
    "alternatives": [
      "face_pull",
      "rear_delt_dumbbell_fly"
    ],
    "popular": false
  },
  {
    "id": "rear_delt_dumbbell_fly",
    "name": "Bent-Over Rear Delt Fly",
    "muscle": "Shoulders",
    "primaryMuscles": [
      "Shoulders"
    ],
    "secondary": [
      "Back",
      "Traps"
    ],
    "equipment": "Dumbbell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Hinge forward until torso near parallel, palms facing each other.",
    "instructions": "1. Raise dumbbells outward in wide arc.\n2. Pause briefly and lower slowly.",
    "breathingCue": "Exhale lifting, inhale lowering.",
    "commonMistakes": "Swinging torso upright.",
    "alternatives": [
      "reverse_pec_deck",
      "face_pull"
    ],
    "popular": false
  },
  {
    "id": "front_raise",
    "name": "Dumbbell Front Raise",
    "muscle": "Shoulders",
    "primaryMuscles": [
      "Shoulders"
    ],
    "secondary": [
      "Chest"
    ],
    "equipment": "Dumbbell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Hold dumbbells in front of thighs.",
    "instructions": "1. Raise arms smoothly to eye level.\n2. Lower under control.",
    "breathingCue": "Exhale up, inhale down.",
    "commonMistakes": "Using lower back momentum.",
    "alternatives": [
      "overhead_press"
    ],
    "popular": false
  },
  {
    "id": "smith_shoulder_press",
    "name": "Smith Machine Shoulder Press",
    "muscle": "Shoulders",
    "primaryMuscles": [
      "Shoulders"
    ],
    "secondary": [
      "Triceps",
      "Lateral Delts"
    ],
    "equipment": "Smith Machine",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Seated upright under fixed bar path.",
    "instructions": "1. Lower bar to chin height.\n2. Drive overhead cleanly.",
    "breathingCue": "Exhale pressing, inhale lowering.",
    "commonMistakes": "Bench placed too far behind bar.",
    "alternatives": [
      "overhead_press"
    ],
    "popular": false
  },
  {
    "id": "machine_shoulder_press",
    "name": "Machine Shoulder Press",
    "muscle": "Shoulders",
    "primaryMuscles": [
      "Shoulders"
    ],
    "secondary": [
      "Lateral Delts",
      "Triceps"
    ],
    "equipment": "Machine",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Seat set so handles align with ears.",
    "instructions": "1. Press handles overhead cleanly.\n2. Return slowly to stretch.",
    "breathingCue": "Exhale pushing, inhale lowering.",
    "commonMistakes": "Partial reps.",
    "alternatives": [
      "dumbbell_shoulder_press"
    ],
    "popular": false
  },
  {
    "id": "kettlebell_press",
    "name": "Kettlebell Overhead Press",
    "muscle": "Shoulders",
    "primaryMuscles": [
      "Shoulders"
    ],
    "secondary": [
      "Triceps",
      "Abs"
    ],
    "equipment": "Kettlebell",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Clean kettlebell to rack position, forearm vertical.",
    "instructions": "1. Brace glutes and core.\n2. Press bell straight overhead until bicep by ear.\n3. Lower cleanly to rack.",
    "breathingCue": "Exhale pressing, inhale lowering.",
    "commonMistakes": "Flaring ribs, leaning sideways.",
    "alternatives": [
      "dumbbell_shoulder_press"
    ],
    "popular": false
  },
  {
    "id": "barbell_curl",
    "name": "Barbell Bicep Curl",
    "muscle": "Biceps",
    "primaryMuscles": [
      "Biceps"
    ],
    "secondary": [
      "Forearms"
    ],
    "equipment": "Barbell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Stand tall, shoulder-width underhand grip, elbows pinned near sides.",
    "instructions": "1. Curl bar smoothly toward upper chest.\n2. Squeeze biceps at top.\n3. Lower all the way down slowly.",
    "breathingCue": "Exhale curling up, inhale lowering.",
    "commonMistakes": "Swinging hips, shifting elbows forward.",
    "alternatives": [
      "ez_bar_curl",
      "dumbbell_curl"
    ],
    "popular": true
  },
  {
    "id": "ez_bar_curl",
    "name": "EZ-Bar Curl",
    "muscle": "Biceps",
    "primaryMuscles": [
      "Biceps"
    ],
    "secondary": [
      "Forearms"
    ],
    "equipment": "Barbell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Hold angled inner grip of EZ bar.",
    "instructions": "1. Curl smoothly keeping upper arms still.\n2. Squeeze top and control negative.",
    "breathingCue": "Exhale up, inhale down.",
    "commonMistakes": "Momentum rocking.",
    "alternatives": [
      "barbell_curl",
      "preacher_curl"
    ],
    "popular": false
  },
  {
    "id": "dumbbell_curl",
    "name": "Alternating Dumbbell Curl",
    "muscle": "Biceps",
    "primaryMuscles": [
      "Biceps"
    ],
    "secondary": [
      "Forearms"
    ],
    "equipment": "Dumbbell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Stand tall holding dumbbells at sides, neutral grip.",
    "instructions": "1. Curl one dumbbell upward while supinating palm.\n2. Squeeze top and lower with control.",
    "breathingCue": "Exhale curling up, inhale lowering.",
    "commonMistakes": "Heaving shoulders forward.",
    "alternatives": [
      "incline_dumbbell_curl",
      "barbell_curl"
    ],
    "popular": true
  },
  {
    "id": "hammer_curl",
    "name": "Dumbbell Hammer Curl",
    "muscle": "Biceps",
    "primaryMuscles": [
      "Biceps",
      "Forearms"
    ],
    "secondary": [],
    "equipment": "Dumbbell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Dumbbells at sides, palms facing body (neutral).",
    "instructions": "1. Keep neutral grip throughout curl.\n2. Drive bells toward shoulders.\n3. Lower smoothly.",
    "breathingCue": "Exhale up, inhale down.",
    "commonMistakes": "Flaring elbows out.",
    "alternatives": [
      "cable_rope_hammer_curl"
    ],
    "popular": true
  },
  {
    "id": "incline_dumbbell_curl",
    "name": "Incline Dumbbell Curl",
    "muscle": "Biceps",
    "primaryMuscles": [
      "Biceps"
    ],
    "secondary": [
      "Forearms"
    ],
    "equipment": "Dumbbell",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Bench at 45°, arms hanging straight behind torso.",
    "instructions": "1. Keep elbows pinned back.\n2. Curl up to full squeeze.\n3. Return to deep long-head stretch.",
    "breathingCue": "Exhale curling, inhale lowering.",
    "commonMistakes": "Dragging elbows forward as you lift.",
    "alternatives": [
      "dumbbell_curl"
    ],
    "popular": false
  },
  {
    "id": "preacher_curl",
    "name": "Preacher Curl",
    "muscle": "Biceps",
    "primaryMuscles": [
      "Biceps"
    ],
    "secondary": [
      "Forearms"
    ],
    "equipment": "Machine",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Armpits snug over top edge of pad.",
    "instructions": "1. Lower until nearly full extension.\n2. Curl up smoothly without lifting elbows off pad.",
    "breathingCue": "Exhale curling, inhale lowering.",
    "commonMistakes": "Hyperextending elbows fast at bottom.",
    "alternatives": [
      "barbell_curl",
      "cable_bicep_curl"
    ],
    "popular": false
  },
  {
    "id": "cable_bicep_curl",
    "name": "Cable Bicep Curl",
    "muscle": "Biceps",
    "primaryMuscles": [
      "Biceps"
    ],
    "secondary": [
      "Forearms"
    ],
    "equipment": "Cable",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Low pulley with straight or EZ attachment.",
    "instructions": "1. Curl keeping constant cable tension.\n2. Squeeze top and lower slowly.",
    "breathingCue": "Exhale up, inhale down.",
    "commonMistakes": "Letting shoulders roll forward.",
    "alternatives": [
      "barbell_curl"
    ],
    "popular": false
  },
  {
    "id": "cable_rope_hammer_curl",
    "name": "Cable Rope Hammer Curl",
    "muscle": "Biceps",
    "primaryMuscles": [
      "Biceps",
      "Forearms"
    ],
    "secondary": [],
    "equipment": "Cable",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Low pulley with rope, palms facing inward.",
    "instructions": "1. Curl thumbs toward shoulders.\n2. Control negative completely.",
    "breathingCue": "Exhale curling, inhale lowering.",
    "commonMistakes": "Rocking torso.",
    "alternatives": [
      "hammer_curl"
    ],
    "popular": false
  },
  {
    "id": "chin_up",
    "name": "Chin-Up",
    "muscle": "Biceps",
    "primaryMuscles": [
      "Biceps",
      "Back"
    ],
    "secondary": [
      "Back",
      "Forearms"
    ],
    "equipment": "Bodyweight",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "BODYWEIGHT",
    "startPosition": "Underhand shoulder-width grip hanging dead.",
    "instructions": "1. Pull chest to bar driving elbows down.\n2. Lower fully to dead hang.",
    "breathingCue": "Exhale pulling up, inhale lowering.",
    "commonMistakes": "Half-range reps, swinging legs.",
    "alternatives": [
      "pull_up",
      "lat_pulldown"
    ],
    "popular": false
  },
  {
    "id": "tricep_pushdown",
    "name": "Cable Rope Triceps Pushdown",
    "muscle": "Triceps",
    "primaryMuscles": [
      "Triceps"
    ],
    "secondary": [],
    "equipment": "Cable",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "High pulley with rope, elbows tucked at sides.",
    "instructions": "1. Extend elbows fully and spread rope ends slightly.\n2. Control return to 90°+ flexion.",
    "breathingCue": "Exhale extending, inhale rising.",
    "commonMistakes": "Letting elbows flare forward/backward.",
    "alternatives": [
      "bar_tricep_pushdown",
      "overhead_tricep_extension"
    ],
    "popular": true
  },
  {
    "id": "bar_tricep_pushdown",
    "name": "Straight-Bar Triceps Pushdown",
    "muscle": "Triceps",
    "primaryMuscles": [
      "Triceps"
    ],
    "secondary": [],
    "equipment": "Cable",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "High pulley with straight bar, slight forward hinge.",
    "instructions": "1. Lock elbows at ribs and push down to full extension.\n2. Slowly return until forearms parallel+.",
    "breathingCue": "Exhale down, inhale up.",
    "commonMistakes": "Using body weight to press down.",
    "alternatives": [
      "tricep_pushdown"
    ],
    "popular": false
  },
  {
    "id": "overhead_tricep_extension",
    "name": "Overhead Cable Triceps Extension",
    "muscle": "Triceps",
    "primaryMuscles": [
      "Triceps"
    ],
    "secondary": [],
    "equipment": "Cable",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Rope attached waist/low height, face away from stack.",
    "instructions": "1. Arms bent behind head feeling long-head stretch.\n2. Extend smoothly overhead.\n3. Control return.",
    "breathingCue": "Exhale extending, inhale lowering.",
    "commonMistakes": "Flaring ribs and arching lower back.",
    "alternatives": [
      "skullcrusher",
      "dumbbell_overhead_ext"
    ],
    "popular": true
  },
  {
    "id": "skullcrusher",
    "name": "EZ-Bar Skullcrusher",
    "muscle": "Triceps",
    "primaryMuscles": [
      "Triceps"
    ],
    "secondary": [],
    "equipment": "Barbell",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Lie flat holding EZ bar above upper chest.",
    "instructions": "1. Hinge elbows lowering bar slightly behind forehead.\n2. Extend powerfully back to start.",
    "breathingCue": "Inhale lowering, exhale pressing.",
    "commonMistakes": "Turning into a pullover, wide flared elbows.",
    "alternatives": [
      "overhead_tricep_extension"
    ],
    "popular": false
  },
  {
    "id": "dumbbell_overhead_ext",
    "name": "Seated Dumbbell Overhead Extension",
    "muscle": "Triceps",
    "primaryMuscles": [
      "Triceps"
    ],
    "secondary": [],
    "equipment": "Dumbbell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Sit upright holding one dumbbell overhead with both hands.",
    "instructions": "1. Lower behind head for deep stretch.\n2. Extend elbows cleanly upward.",
    "breathingCue": "Inhale down, exhale extending.",
    "commonMistakes": "Letting elbows splay excessively wide.",
    "alternatives": [
      "overhead_tricep_extension"
    ],
    "popular": false
  },
  {
    "id": "close_grip_bench",
    "name": "Close-Grip Barbell Bench Press",
    "muscle": "Triceps",
    "primaryMuscles": [
      "Triceps",
      "Chest"
    ],
    "secondary": [
      "Shoulders"
    ],
    "equipment": "Barbell",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Grip bar shoulder-width apart on flat bench.",
    "instructions": "1. Lower bar keeping elbows close to torso.\n2. Press powerfully locking out triceps.",
    "breathingCue": "Inhale lowering, exhale pressing.",
    "commonMistakes": "Grip too narrow hurting wrists.",
    "alternatives": [
      "chest_dip",
      "tricep_pushdown"
    ],
    "popular": false
  },
  {
    "id": "diamond_push_up",
    "name": "Diamond Push-Up",
    "muscle": "Triceps",
    "primaryMuscles": [
      "Triceps",
      "Chest"
    ],
    "secondary": [
      "Shoulders",
      "Abs"
    ],
    "equipment": "Bodyweight",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "BODYWEIGHT",
    "startPosition": "High plank with thumbs/index fingers forming a diamond.",
    "instructions": "1. Lower chest toward hands keeping elbows tucked.\n2. Press cleanly to lockout.",
    "breathingCue": "Inhale down, exhale up.",
    "commonMistakes": "Flaring elbows or sagging hips.",
    "alternatives": [
      "tricep_pushdown",
      "close_grip_bench"
    ],
    "popular": false
  },
  {
    "id": "wrist_curl",
    "name": "Dumbbell Wrist Curl",
    "muscle": "Forearms",
    "primaryMuscles": [
      "Forearms"
    ],
    "secondary": [],
    "equipment": "Dumbbell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Rest forearms on bench palms up, wrists over edge.",
    "instructions": "1. Lower bells rolling toward fingertips.\n2. Curl wrists up smoothly.",
    "breathingCue": "Exhale curling up.",
    "commonMistakes": "Lifting forearms off bench.",
    "alternatives": [
      "reverse_wrist_curl"
    ],
    "popular": false
  },
  {
    "id": "reverse_wrist_curl",
    "name": "Reverse Wrist Curl",
    "muscle": "Forearms",
    "primaryMuscles": [
      "Forearms"
    ],
    "secondary": [],
    "equipment": "Barbell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Forearms on thighs/bench palms down.",
    "instructions": "1. Extend wrists upward smoothly.\n2. Lower with control.",
    "breathingCue": "Exhale up, inhale down.",
    "commonMistakes": "Going too heavy with jerky reps.",
    "alternatives": [
      "wrist_curl"
    ],
    "popular": false
  },
  {
    "id": "farmers_walk",
    "name": "Farmer's Carry",
    "muscle": "Forearms",
    "primaryMuscles": [
      "Forearms",
      "Traps",
      "Full Body"
    ],
    "secondary": [
      "Abs",
      "Obliques",
      "Glutes"
    ],
    "equipment": "Dumbbell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_DURATION",
    "startPosition": "Stand tall holding heavy dumbbells/kettlebells at sides.",
    "instructions": "1. Brace core and keep shoulders packed.\n2. Walk briskly with controlled short steps for time/distance.",
    "breathingCue": "Controlled shallow braces throughout walk.",
    "commonMistakes": "Shrugging or leaning side to side.",
    "alternatives": [
      "kettlebell_carry"
    ],
    "popular": false
  },
  {
    "id": "cable_crunch",
    "name": "Kneeling Cable Crunch",
    "muscle": "Abs",
    "primaryMuscles": [
      "Abs"
    ],
    "secondary": [
      "Obliques"
    ],
    "equipment": "Cable",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Kneel facing high pulley, rope behind head/ears.",
    "instructions": "1. Flex spine curling ribs down toward pelvis.\n2. Pause and squeeze abs.\n3. Extend slowly.",
    "breathingCue": "Exhale crunching down, inhale rising.",
    "commonMistakes": "Hinging hips back instead of flexing spine.",
    "alternatives": [
      "hanging_leg_raise",
      "weighted_crunch"
    ],
    "popular": true
  },
  {
    "id": "hanging_leg_raise",
    "name": "Hanging Leg Raise",
    "muscle": "Abs",
    "primaryMuscles": [
      "Abs"
    ],
    "secondary": [
      "Forearms",
      "Obliques"
    ],
    "equipment": "Bodyweight",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "REPS_ONLY",
    "startPosition": "Dead hang from pull-up bar, shoulders engaged.",
    "instructions": "1. Curl pelvis upward bringing legs/knees toward chest.\n2. Lower slowly without swinging.",
    "breathingCue": "Exhale raising, inhale lowering.",
    "commonMistakes": "Using momentum, only flexing hips without curling pelvis.",
    "alternatives": [
      "cable_crunch",
      "plank"
    ],
    "popular": false
  },
  {
    "id": "plank",
    "name": "Forearm Plank",
    "muscle": "Abs",
    "primaryMuscles": [
      "Abs",
      "Obliques"
    ],
    "secondary": [
      "Shoulders",
      "Glutes"
    ],
    "equipment": "Bodyweight",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "DURATION",
    "startPosition": "Elbows under shoulders, body in straight line head to heels.",
    "instructions": "1. Squeeze glutes and tuck tailbone slightly.\n2. Hold tight neutral position for duration.",
    "breathingCue": "Steady diaphragmatic breaths.",
    "commonMistakes": "Hips sagging or piking high.",
    "alternatives": [
      "ab_wheel_rollout",
      "side_plank"
    ],
    "popular": true
  },
  {
    "id": "side_plank",
    "name": "Side Plank",
    "muscle": "Obliques",
    "primaryMuscles": [
      "Obliques"
    ],
    "secondary": [
      "Abs",
      "Glutes",
      "Shoulders"
    ],
    "equipment": "Bodyweight",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "DURATION",
    "startPosition": "Elbow directly under shoulder, feet stacked.",
    "instructions": "1. Lift hips forming straight diagonal line.\n2. Hold steady without rotating torso.",
    "breathingCue": "Steady controlled breaths.",
    "commonMistakes": "Dropping hips toward floor.",
    "alternatives": [
      "cable_woodchop"
    ],
    "popular": false
  },
  {
    "id": "cable_woodchop",
    "name": "Cable Woodchop",
    "muscle": "Obliques",
    "primaryMuscles": [
      "Obliques",
      "Abs"
    ],
    "secondary": [
      "Shoulders"
    ],
    "equipment": "Cable",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Stand sideways to pulley set high or low.",
    "instructions": "1. Rotate torso diagonally pulling handle across body.\n2. Control return slowly resisting twist.",
    "breathingCue": "Exhale rotating across.",
    "commonMistakes": "Only swinging arms without rotating trunk.",
    "alternatives": [
      "side_plank",
      "russian_twist"
    ],
    "popular": false
  },
  {
    "id": "russian_twist",
    "name": "Weighted Russian Twist",
    "muscle": "Obliques",
    "primaryMuscles": [
      "Obliques",
      "Abs"
    ],
    "secondary": [],
    "equipment": "Kettlebell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Seated balancing on sit bones, torso leaned back ~45°.",
    "instructions": "1. Rotate shoulders side to side tapping weight gently.\n2. Keep legs steady.",
    "breathingCue": "Exhale on each rotation.",
    "commonMistakes": "Only moving hands without turning ribcage.",
    "alternatives": [
      "cable_woodchop"
    ],
    "popular": false
  },
  {
    "id": "ab_wheel_rollout",
    "name": "Ab Wheel Rollout",
    "muscle": "Abs",
    "primaryMuscles": [
      "Abs"
    ],
    "secondary": [
      "Back",
      "Shoulders",
      "Lower Back"
    ],
    "equipment": "Other",
    "category": "ADVANCED",
    "difficulty": "ADVANCED",
    "tracking": "REPS_ONLY",
    "startPosition": "Kneel holding wheel under shoulders, posterior pelvic tilt.",
    "instructions": "1. Roll forward slowly while maintaining flat core.\n2. Pull back with abs until hips over knees.",
    "breathingCue": "Inhale rolling out, exhale pulling back.",
    "commonMistakes": "Arching lower back.",
    "alternatives": [
      "plank"
    ],
    "popular": false
  },
  {
    "id": "weighted_crunch",
    "name": "Decline Weighted Crunch",
    "muscle": "Abs",
    "primaryMuscles": [
      "Abs"
    ],
    "secondary": [],
    "equipment": "Bodyweight",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Feet anchored on decline bench holding plate across chest.",
    "instructions": "1. Curl shoulders up compressing abs.\n2. Lower under control.",
    "breathingCue": "Exhale up, inhale down.",
    "commonMistakes": "Pulling neck with hands.",
    "alternatives": [
      "cable_crunch"
    ],
    "popular": false
  },
  {
    "id": "barbell_squat",
    "name": "Barbell Back Squat",
    "muscle": "Quadriceps",
    "primaryMuscles": [
      "Quadriceps",
      "Glutes"
    ],
    "secondary": [
      "Hamstrings",
      "Lower Back",
      "Abs",
      "Adductors",
      "Full Body"
    ],
    "equipment": "Barbell",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Bar across upper traps/rear delts, shoulder-width stance, toes slightly out.",
    "instructions": "1. Brace hard and sit down between hips.\n2. Reach parallel or below with neutral spine.\n3. Drive feet into floor to stand tall.",
    "breathingCue": "Deep inhale & brace at top, exhale past sticking point.",
    "commonMistakes": "Knees caving inward, rounding lower back, heels lifting.",
    "alternatives": [
      "leg_press",
      "hack_squat",
      "goblet_squat"
    ],
    "popular": true
  },
  {
    "id": "front_squat",
    "name": "Barbell Front Squat",
    "muscle": "Quadriceps",
    "primaryMuscles": [
      "Quadriceps"
    ],
    "secondary": [
      "Glutes",
      "Abs",
      "Back"
    ],
    "equipment": "Barbell",
    "category": "ADVANCED",
    "difficulty": "ADVANCED",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Bar racked on front delts, elbows high.",
    "instructions": "1. Keep torso upright descending deep.\n2. Drive elbows high ascending.",
    "breathingCue": "Brace at top, exhale rising.",
    "commonMistakes": "Elbows dropping causing bar to roll forward.",
    "alternatives": [
      "barbell_squat",
      "goblet_squat"
    ],
    "popular": false
  },
  {
    "id": "leg_press",
    "name": "45° Leg Press",
    "muscle": "Quadriceps",
    "primaryMuscles": [
      "Quadriceps",
      "Glutes"
    ],
    "secondary": [
      "Hamstrings",
      "Adductors"
    ],
    "equipment": "Plate Loaded",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Lower back glued to pad, feet shoulder width on sled.",
    "instructions": "1. Unlock safeties and lower sled until deep knee bend.\n2. Press back smoothly without locking knees violently.",
    "breathingCue": "Inhale lowering, exhale pressing.",
    "commonMistakes": "Tailbone curling off seat at bottom.",
    "alternatives": [
      "barbell_squat",
      "hack_squat"
    ],
    "popular": true
  },
  {
    "id": "hack_squat",
    "name": "Hack Squat Machine",
    "muscle": "Quadriceps",
    "primaryMuscles": [
      "Quadriceps"
    ],
    "secondary": [
      "Glutes",
      "Adductors"
    ],
    "equipment": "Plate Loaded",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Shoulders under pads, back flat against sled.",
    "instructions": "1. Lower with deep knee bend.\n2. Drive through mid-foot to near lockout.",
    "breathingCue": "Inhale down, exhale up.",
    "commonMistakes": "Hips drifting off back pad.",
    "alternatives": [
      "leg_press",
      "barbell_squat"
    ],
    "popular": false
  },
  {
    "id": "smith_squat",
    "name": "Smith Machine Squat",
    "muscle": "Quadriceps",
    "primaryMuscles": [
      "Quadriceps",
      "Glutes"
    ],
    "secondary": [
      "Hamstrings"
    ],
    "equipment": "Smith Machine",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Feet slightly forward of bar line, back braced.",
    "instructions": "1. Lower controlled until thighs parallel.\n2. Press cleanly upward.",
    "breathingCue": "Inhale down, exhale up.",
    "commonMistakes": "Overloading lower back with bad foot placement.",
    "alternatives": [
      "barbell_squat"
    ],
    "popular": false
  },
  {
    "id": "goblet_squat",
    "name": "Kettlebell Goblet Squat",
    "muscle": "Quadriceps",
    "primaryMuscles": [
      "Quadriceps",
      "Glutes"
    ],
    "secondary": [
      "Abs",
      "Adductors",
      "Back"
    ],
    "equipment": "Kettlebell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Hold kettlebell close at chest, feet wider than hips.",
    "instructions": "1. Sit straight down keeping elbows inside knees.\n2. Drive up tall.",
    "breathingCue": "Inhale down, exhale standing.",
    "commonMistakes": "Leaning chest forward excessively.",
    "alternatives": [
      "barbell_squat"
    ],
    "popular": false
  },
  {
    "id": "bulgarian_split_squat",
    "name": "Bulgarian Split Squat",
    "muscle": "Quadriceps",
    "primaryMuscles": [
      "Quadriceps",
      "Glutes"
    ],
    "secondary": [
      "Hamstrings",
      "Adductors"
    ],
    "equipment": "Dumbbell",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Rear foot elevated on bench, front foot far enough forward.",
    "instructions": "1. Lower back knee smoothly toward floor.\n2. Drive through front mid-foot to stand.",
    "breathingCue": "Inhale lowering, exhale driving up.",
    "commonMistakes": "Front knee collapsing inward, hopping balance.",
    "alternatives": [
      "dumbbell_lunge"
    ],
    "popular": true
  },
  {
    "id": "dumbbell_lunge",
    "name": "Walking Dumbbell Lunge",
    "muscle": "Quadriceps",
    "primaryMuscles": [
      "Quadriceps",
      "Glutes"
    ],
    "secondary": [
      "Hamstrings",
      "Calves"
    ],
    "equipment": "Dumbbell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Stand tall with dumbbells at sides.",
    "instructions": "1. Step forward into balanced split stance.\n2. Lower rear knee softly toward ground.\n3. Push through front leg into next step.",
    "breathingCue": "Inhale stepping down, exhale driving up.",
    "commonMistakes": "Knee slamming floor, short cramped stride.",
    "alternatives": [
      "bulgarian_split_squat"
    ],
    "popular": false
  },
  {
    "id": "leg_extension",
    "name": "Leg Extension Machine",
    "muscle": "Quadriceps",
    "primaryMuscles": [
      "Quadriceps"
    ],
    "secondary": [],
    "equipment": "Machine",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Knee joint aligned with machine pivot, shin pad above ankles.",
    "instructions": "1. Extend legs fully and squeeze quads 1 second.\n2. Lower slowly maintaining tension.",
    "breathingCue": "Exhale extending, inhale lowering.",
    "commonMistakes": "Kicking weight violently with momentum.",
    "alternatives": [
      "goblet_squat"
    ],
    "popular": true
  },
  {
    "id": "romanian_deadlift",
    "name": "Barbell Romanian Deadlift",
    "muscle": "Hamstrings",
    "primaryMuscles": [
      "Hamstrings",
      "Glutes"
    ],
    "secondary": [
      "Lower Back",
      "Forearms",
      "Back"
    ],
    "equipment": "Barbell",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Stand tall holding bar at hips, soft bend in knees.",
    "instructions": "1. Push hips straight backward sliding bar along thighs.\n2. Stop at deep hamstring stretch (mid-shin).\n3. Drive hips forward smoothly.",
    "breathingCue": "Inhale hinging back, exhale thrusting forward.",
    "commonMistakes": "Rounding back, bending knees into a squat.",
    "alternatives": [
      "dumbbell_rdl",
      "lying_leg_curl"
    ],
    "popular": true
  },
  {
    "id": "dumbbell_rdl",
    "name": "Dumbbell Romanian Deadlift",
    "muscle": "Hamstrings",
    "primaryMuscles": [
      "Hamstrings",
      "Glutes"
    ],
    "secondary": [
      "Lower Back",
      "Forearms"
    ],
    "equipment": "Dumbbell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Dumbbells held close in front of thighs.",
    "instructions": "1. Hinge hips back with flat spine.\n2. Squeeze glutes and hamstrings to return tall.",
    "breathingCue": "Inhale down, exhale up.",
    "commonMistakes": "Drifting dumbbells far from legs.",
    "alternatives": [
      "romanian_deadlift"
    ],
    "popular": false
  },
  {
    "id": "lying_leg_curl",
    "name": "Lying Leg Curl Machine",
    "muscle": "Hamstrings",
    "primaryMuscles": [
      "Hamstrings"
    ],
    "secondary": [
      "Calves"
    ],
    "equipment": "Machine",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Lie prone, pad just above heels, hips pressed into bench.",
    "instructions": "1. Curl pad smoothly toward glutes.\n2. Hold squeeze briefly.\n3. Lower slowly.",
    "breathingCue": "Exhale curling, inhale lowering.",
    "commonMistakes": "Lifting hips off pad during curl.",
    "alternatives": [
      "seated_leg_curl"
    ],
    "popular": true
  },
  {
    "id": "seated_leg_curl",
    "name": "Seated Leg Curl Machine",
    "muscle": "Hamstrings",
    "primaryMuscles": [
      "Hamstrings"
    ],
    "secondary": [],
    "equipment": "Machine",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Back flat, lap pad snug over thighs.",
    "instructions": "1. Curl heels underneath seat fully.\n2. Pause and control return.",
    "breathingCue": "Exhale curling, inhale extending.",
    "commonMistakes": "Not getting full stretched top position.",
    "alternatives": [
      "lying_leg_curl"
    ],
    "popular": false
  },
  {
    "id": "hip_thrust",
    "name": "Barbell Hip Thrust",
    "muscle": "Glutes",
    "primaryMuscles": [
      "Glutes"
    ],
    "secondary": [
      "Hamstrings",
      "Abs"
    ],
    "equipment": "Barbell",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Upper back resting against bench, padded bar across hip crease.",
    "instructions": "1. Drive heels down and squeeze glutes to full hip extension.\n2. Tuck chin slightly, hold 1 second.\n3. Lower slowly.",
    "breathingCue": "Exhale thrusting up, inhale lowering.",
    "commonMistakes": "Overarching lower back instead of locking hips.",
    "alternatives": [
      "cable_glute_kickback",
      "glute_bridge"
    ],
    "popular": true
  },
  {
    "id": "glute_bridge",
    "name": "Dumbbell Glute Bridge",
    "muscle": "Glutes",
    "primaryMuscles": [
      "Glutes"
    ],
    "secondary": [
      "Hamstrings"
    ],
    "equipment": "Dumbbell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Lie on floor knees bent, dumbbell over hips.",
    "instructions": "1. Press through heels raising hips until straight line knees-to-shoulders.\n2. Lower with control.",
    "breathingCue": "Exhale up, inhale down.",
    "commonMistakes": "Arching spine.",
    "alternatives": [
      "hip_thrust"
    ],
    "popular": false
  },
  {
    "id": "cable_glute_kickback",
    "name": "Cable Glute Kickback",
    "muscle": "Glutes",
    "primaryMuscles": [
      "Glutes"
    ],
    "secondary": [
      "Hamstrings"
    ],
    "equipment": "Cable",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Ankle cuff on low pulley, hands braced on frame.",
    "instructions": "1. Kick leg straight back squeezing glute hard.\n2. Control return without swinging torso.",
    "breathingCue": "Exhale kicking back.",
    "commonMistakes": "Hyperextending lumbar spine.",
    "alternatives": [
      "hip_thrust"
    ],
    "popular": false
  },
  {
    "id": "hip_adduction",
    "name": "Hip Adduction Machine",
    "muscle": "Adductors",
    "primaryMuscles": [
      "Adductors"
    ],
    "secondary": [],
    "equipment": "Machine",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Seated upright, pads against inner knees.",
    "instructions": "1. Squeeze knees together smoothly.\n2. Open slowly to controlled stretch.",
    "breathingCue": "Exhale squeezing, inhale opening.",
    "commonMistakes": "Bouncing weight stack.",
    "alternatives": [
      "sumo_squat"
    ],
    "popular": false
  },
  {
    "id": "hip_abduction",
    "name": "Hip Abduction Machine",
    "muscle": "Abductors",
    "primaryMuscles": [
      "Abductors",
      "Glutes"
    ],
    "secondary": [],
    "equipment": "Machine",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Seated upright, pads against outer knees.",
    "instructions": "1. Push knees outward wide squeezing side glutes.\n2. Control return slowly.",
    "breathingCue": "Exhale pushing out, inhale returning.",
    "commonMistakes": "Using momentum swinging torso.",
    "alternatives": [
      "band_monster_walk"
    ],
    "popular": false
  },
  {
    "id": "band_monster_walk",
    "name": "Banded Lateral Monster Walk",
    "muscle": "Abductors",
    "primaryMuscles": [
      "Abductors",
      "Glutes"
    ],
    "secondary": [
      "Quadriceps"
    ],
    "equipment": "Resistance Band",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "REPS_ONLY",
    "startPosition": "Loop band around knees/ankles, quarter-squat athletic stance.",
    "instructions": "1. Step laterally maintaining band tension.\n2. Complete steps each direction.",
    "breathingCue": "Steady breathing.",
    "commonMistakes": "Standing tall and letting knees collapse inward.",
    "alternatives": [
      "hip_abduction"
    ],
    "popular": false
  },
  {
    "id": "standing_calf_raise",
    "name": "Standing Calf Raise",
    "muscle": "Calves",
    "primaryMuscles": [
      "Calves"
    ],
    "secondary": [],
    "equipment": "Machine",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Balls of feet on edge, shoulders beneath pads.",
    "instructions": "1. Lower heels slowly for deep 2-second stretch.\n2. Drive up onto toes squeezing calves hard.",
    "breathingCue": "Exhale up, inhale down.",
    "commonMistakes": "Bouncing quickly through Achilles stretch.",
    "alternatives": [
      "seated_calf_raise"
    ],
    "popular": true
  },
  {
    "id": "seated_calf_raise",
    "name": "Seated Calf Raise",
    "muscle": "Calves",
    "primaryMuscles": [
      "Calves"
    ],
    "secondary": [],
    "equipment": "Plate Loaded",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Balls of feet on step, pad snug across lower thighs.",
    "instructions": "1. Drop heels deep.\n2. Raise heels as high as possible and pause.",
    "breathingCue": "Exhale rising, inhale lowering.",
    "commonMistakes": "Short bouncy partial reps.",
    "alternatives": [
      "standing_calf_raise"
    ],
    "popular": false
  },
  {
    "id": "sumo_squat",
    "name": "Sumo Kettlebell Squat",
    "muscle": "Adductors",
    "primaryMuscles": [
      "Adductors",
      "Glutes",
      "Quadriceps"
    ],
    "secondary": [
      "Hamstrings"
    ],
    "equipment": "Kettlebell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Wide stance toes flared 40°, hold bell hanging between legs.",
    "instructions": "1. Descend keeping torso upright and knees tracking toes.\n2. Drive through heels to stand.",
    "breathingCue": "Inhale down, exhale up.",
    "commonMistakes": "Knees caving inward.",
    "alternatives": [
      "hip_adduction"
    ],
    "popular": false
  },
  {
    "id": "neck_curl",
    "name": "Plate Neck Flexion Curl",
    "muscle": "Neck",
    "primaryMuscles": [
      "Neck"
    ],
    "secondary": [],
    "equipment": "Other",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Lie flat with head off bench edge, light plate on forehead with towel.",
    "instructions": "1. Lower chin gently.\n2. Tuck chin smoothly toward chest.",
    "breathingCue": "Exhale curling chin.",
    "commonMistakes": "Using heavy weight or jerky movements.",
    "alternatives": [
      "barbell_shrug"
    ],
    "popular": false
  },
  {
    "id": "kettlebell_swing",
    "name": "Kettlebell Swing",
    "muscle": "Full Body",
    "primaryMuscles": [
      "Full Body",
      "Glutes",
      "Hamstrings"
    ],
    "secondary": [
      "Lower Back",
      "Abs",
      "Shoulders",
      "Cardio"
    ],
    "equipment": "Kettlebell",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Stand behind bell, hinge hips back gripping handle.",
    "instructions": "1. Hike bell high between thighs.\n2. Snap hips explosively driving bell to chest height.\n3. Let gravity guide bell back into hinge.",
    "breathingCue": "Sharp exhale at hip snap.",
    "commonMistakes": "Squatting instead of hinging, lifting with arms.",
    "alternatives": [
      "trap_bar_deadlift"
    ],
    "popular": true
  },
  {
    "id": "trap_bar_deadlift",
    "name": "Trap Bar Deadlift",
    "muscle": "Full Body",
    "primaryMuscles": [
      "Full Body",
      "Quadriceps",
      "Glutes",
      "Hamstrings"
    ],
    "secondary": [
      "Back",
      "Traps",
      "Forearms",
      "Lower Back"
    ],
    "equipment": "Barbell",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Stand inside trap bar centered, neutral grip handles.",
    "instructions": "1. Drop hips, pack chest tall.\n2. Drive floor away standing cleanly.",
    "breathingCue": "Brace before lift, exhale tall.",
    "commonMistakes": "Rounding back on initial pull.",
    "alternatives": [
      "conventional_deadlift"
    ],
    "popular": false
  },
  {
    "id": "burpee",
    "name": "Burpee",
    "muscle": "Full Body",
    "primaryMuscles": [
      "Full Body",
      "Cardio"
    ],
    "secondary": [
      "Chest",
      "Quadriceps",
      "Abs",
      "Shoulders"
    ],
    "equipment": "Bodyweight",
    "category": "INTERMEDIATE",
    "difficulty": "INTERMEDIATE",
    "tracking": "REPS_ONLY",
    "startPosition": "Stand tall feet hip-width.",
    "instructions": "1. Drop hands to floor and kick to plank.\n2. Perform chest tap push-up.\n3. Jump feet in and explode upward.",
    "breathingCue": "Rhythmic steady breathing.",
    "commonMistakes": "Sagging hips in plank phase.",
    "alternatives": [
      "kettlebell_swing"
    ],
    "popular": false
  },
  {
    "id": "treadmill_run",
    "name": "Treadmill Run",
    "muscle": "Cardio",
    "primaryMuscles": [
      "Cardio"
    ],
    "secondary": [
      "Quadriceps",
      "Hamstrings",
      "Calves",
      "Glutes"
    ],
    "equipment": "Other",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "CARDIO",
    "startPosition": "Set incline 1% and comfortable running speed.",
    "instructions": "1. Maintain tall posture and relaxed arm swing.\n2. Track total distance and time.",
    "breathingCue": "Rhythmic nasal/mouth breathing.",
    "commonMistakes": "Holding handrails continuously.",
    "alternatives": [
      "rowing_erg",
      "stationary_bike"
    ],
    "popular": true
  },
  {
    "id": "rowing_erg",
    "name": "Rowing Machine (Erg)",
    "muscle": "Cardio",
    "primaryMuscles": [
      "Cardio",
      "Full Body"
    ],
    "secondary": [
      "Back",
      "Quadriceps",
      "Hamstrings",
      "Abs"
    ],
    "equipment": "Machine",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "CARDIO",
    "startPosition": "Strap feet securely, knees bent, handle held loosely.",
    "instructions": "1. Drive with legs first.\n2. Lean torso slightly back.\n3. Finish pulling handle to lower ribs.\n4. Reverse smoothly.",
    "breathingCue": "Exhale on drive, inhale on recovery.",
    "commonMistakes": "Pulling arms before legs extend.",
    "alternatives": [
      "treadmill_run"
    ],
    "popular": false
  },
  {
    "id": "stationary_bike",
    "name": "Stationary Bike Ride",
    "muscle": "Cardio",
    "primaryMuscles": [
      "Cardio"
    ],
    "secondary": [
      "Quadriceps",
      "Calves",
      "Glutes"
    ],
    "equipment": "Machine",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "CARDIO",
    "startPosition": "Seat height so knee has slight bend at bottom of stroke.",
    "instructions": "1. Maintain consistent cadence and resistance.\n2. Track distance and duration.",
    "breathingCue": "Steady aerobic breathing.",
    "commonMistakes": "Bouncing hips on saddle.",
    "alternatives": [
      "treadmill_run"
    ],
    "popular": false
  },
  {
    "id": "jump_rope",
    "name": "Jump Rope Intervals",
    "muscle": "Cardio",
    "primaryMuscles": [
      "Cardio",
      "Calves"
    ],
    "secondary": [
      "Shoulders",
      "Forearms",
      "Full Body"
    ],
    "equipment": "Other",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "DURATION",
    "startPosition": "Hold handles lightly near hips, elbows close.",
    "instructions": "1. Turn rope with wrists.\n2. Bounce softly on balls of feet.",
    "breathingCue": "Steady light rhythm.",
    "commonMistakes": "Jumping too high or swinging entire arms.",
    "alternatives": [
      "burpee"
    ],
    "popular": false
  },
  {
    "id": "good_morning",
    "name": "Barbell Good Morning",
    "muscle": "Hamstrings",
    "primaryMuscles": [
      "Hamstrings",
      "Lower Back",
      "Glutes"
    ],
    "secondary": [
      "Back"
    ],
    "equipment": "Barbell",
    "category": "ADVANCED",
    "difficulty": "ADVANCED",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Bar across upper back, soft knee bend.",
    "instructions": "1. Hinge hips far back with rigid spine.\n2. Drive hips forward tall.",
    "breathingCue": "Brace down, exhale up.",
    "commonMistakes": "Rounding spine, loading too heavy too soon.",
    "alternatives": [
      "romanian_deadlift",
      "back_extension"
    ],
    "popular": false
  },
  {
    "id": "incline_smith_press",
    "name": "Incline Smith Machine Press",
    "muscle": "Chest",
    "primaryMuscles": [
      "Chest"
    ],
    "secondary": [
      "Shoulders",
      "Triceps"
    ],
    "equipment": "Smith Machine",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Incline bench at 30° positioned beneath bar.",
    "instructions": "1. Lower bar cleanly to upper chest.\n2. Press upward to smooth lockout.",
    "breathingCue": "Inhale down, exhale up.",
    "commonMistakes": "Flaring elbows 90°.",
    "alternatives": [
      "incline_barbell_bench"
    ],
    "popular": false
  },
  {
    "id": "kettlebell_carry",
    "name": "Single-Arm Suitcase Carry",
    "muscle": "Obliques",
    "primaryMuscles": [
      "Obliques",
      "Forearms",
      "Abs"
    ],
    "secondary": [
      "Traps",
      "Glutes"
    ],
    "equipment": "Kettlebell",
    "category": "BEGINNER",
    "difficulty": "BEGINNER",
    "tracking": "WEIGHT_AND_DURATION",
    "startPosition": "Hold heavy kettlebell on one side only.",
    "instructions": "1. Walk straight resisting side tilt.\n2. Switch hands after interval.",
    "breathingCue": "Tight braced breaths.",
    "commonMistakes": "Leaning away from or toward weight.",
    "alternatives": [
      "farmers_walk"
    ],
    "popular": false
  },
  {
    "id": "renegade_row",
    "name": "Dumbbell Renegade Row",
    "muscle": "Back",
    "primaryMuscles": [
      "Back",
      "Abs",
      "Obliques"
    ],
    "secondary": [
      "Chest",
      "Triceps",
      "Shoulders"
    ],
    "equipment": "Dumbbell",
    "category": "ADVANCED",
    "difficulty": "ADVANCED",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "High plank gripping two hex dumbbells, wide foot base.",
    "instructions": "1. Brace core firmly.\n2. Row one dumbbell to hip without twisting hips.\n3. Return and repeat opposite side.",
    "breathingCue": "Exhale rowing each side.",
    "commonMistakes": "Rotating hips excessively, sagging lower back.",
    "alternatives": [
      "dumbbell_row",
      "plank"
    ],
    "popular": false
  },
  {
    "id": "clean_and_press",
    "name": "Barbell Clean & Press",
    "muscle": "Full Body",
    "primaryMuscles": [
      "Full Body",
      "Shoulders",
      "Quadriceps",
      "Glutes"
    ],
    "secondary": [
      "Back",
      "Traps",
      "Triceps",
      "Hamstrings",
      "Abs"
    ],
    "equipment": "Barbell",
    "category": "ADVANCED",
    "difficulty": "ADVANCED",
    "tracking": "WEIGHT_AND_REPS",
    "startPosition": "Bar over mid-foot, athletic deadlift setup.",
    "instructions": "1. Pull explosively and catch bar on front delts.\n2. Stand tall and press straight overhead.",
    "breathingCue": "Brace before pull, exhale at overhead lockout.",
    "commonMistakes": "Catching with rounded back or soft elbows.",
    "alternatives": [
      "overhead_press",
      "kettlebell_swing"
    ],
    "popular": false
  }
];
