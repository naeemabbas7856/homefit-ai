package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.initial.DefaultExercises
import com.example.data.local.entities.WorkoutEntity
import com.example.data.local.entities.ExerciseEntity
import com.example.data.repository.HomeFitRepositoryImpl
import com.example.ui.screens.WorkoutViewModel
import com.example.ui.screens.WorkoutUiState
import com.example.ui.screens.WorkoutUiEvent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: HomeFitRepositoryImpl

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = HomeFitRepositoryImpl(db.homeFitDao())
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun testDatabaseSeedingAndRetrieval() = runBlocking {
        val dao = db.homeFitDao()
        assertEquals(0, dao.getExerciseCount())

        repository.populateExercises(DefaultExercises.list)
        assertEquals(DefaultExercises.list.size, dao.getExerciseCount())

        val exercises = repository.getAllExercises().first()
        assertEquals(DefaultExercises.list.size, exercises.size)
        
        val firstEx = exercises.first()
        assertNotNull(firstEx.instructions)
        assertTrue(firstEx.instructions.isNotEmpty())
    }

    @Test
    fun testWorkoutGenerationAndPlayerFlow() = runBlocking {
        // 1. Seed exercises
        repository.populateExercises(DefaultExercises.list)

        // 2. Instantiate ViewModel
        val viewModel = WorkoutViewModel(repository)

        // Allow some time for combine flow collection to populate UI state
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()

        var allEx = viewModel.uiState.value.allExercises
        var attempts = 0
        while (allEx.isEmpty() && attempts < 15) {
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
            kotlinx.coroutines.delay(100)
            allEx = viewModel.uiState.value.allExercises
            attempts++
        }

        println("STEP 1 & 2: DefaultExercises loaded in ViewModel. Size: ${allEx.size}")
        assertEquals("Ensure 40 default exercises are loaded in ViewModel state", 40, allEx.size)

        // 3. Generate Workout Dynamically
        viewModel.handleEvent(com.example.ui.screens.WorkoutUiEvent.GenerateWorkout)

        val stateAfterGen = viewModel.uiState.value
        println("STEP 3 & 4: After generating workout:")
        println("- generatedWorkout is not null: ${stateAfterGen.generatedWorkout != null}")
        if (stateAfterGen.generatedWorkout != null) {
            println("- generatedWorkout exerciseIds size: ${stateAfterGen.generatedWorkout.exerciseIds.size}")
            println("- generatedWorkout exerciseIds: ${stateAfterGen.generatedWorkout.exerciseIds}")
        }
        println("- generatedWorkoutExercises size (STEP 5): ${stateAfterGen.generatedWorkoutExercises.size}")

        assertNotNull("Workout should be generated", stateAfterGen.generatedWorkout)
        assertTrue("Generated workout should have exercise IDs", stateAfterGen.generatedWorkout!!.exerciseIds.isNotEmpty())
        assertEquals(
            "WorkoutUiState.generatedWorkoutExercises size should match generatedWorkout exerciseIds size",
            stateAfterGen.generatedWorkout.exerciseIds.size,
            stateAfterGen.generatedWorkoutExercises.size
        )

        // 6. Start Workout Session
        val workoutToStart = stateAfterGen.generatedWorkout
        viewModel.handleEvent(com.example.ui.screens.WorkoutUiEvent.StartWorkout(workoutToStart))

        val stateAfterStart = viewModel.uiState.value
        println("STEP 6 & 7: After starting workout:")
        println("- activeWorkout: ${stateAfterStart.activeWorkout?.name}")
        println("- activeWorkoutExercises size (STEP 8): ${stateAfterStart.activeWorkoutExercises.size}")

        assertEquals("activeWorkout should match the started workout", workoutToStart, stateAfterStart.activeWorkout)
        assertTrue("activeWorkoutExercises should not be empty", stateAfterStart.activeWorkoutExercises.isNotEmpty())
        assertEquals(
            "activeWorkoutExercises size should match the generated workout's exercise count",
            workoutToStart.exerciseIds.size,
            stateAfterStart.activeWorkoutExercises.size
        )

        // 9 & 10. Database Persistence & Type Converters Verification
        println("STEP 9 & 10: Saving generated workout to database...")
        repository.saveWorkout(workoutToStart!!)

        // Wait for flow emission
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
        val workoutsFromDb = repository.getAllWorkouts().first()
        println("- Saved workouts in DB count: ${workoutsFromDb.size}")
        
        val retrievedWorkout = workoutsFromDb.find { it.name == workoutToStart.name }
        assertNotNull("Retrieved workout should not be null", retrievedWorkout)
        println("- Retrieved workout exerciseIds size: ${retrievedWorkout!!.exerciseIds.size}")
        println("- Retrieved workout exerciseIds: ${retrievedWorkout.exerciseIds}")
        
        assertEquals(
            "Retrieved workout exerciseIds size should match original",
            workoutToStart.exerciseIds.size,
            retrievedWorkout.exerciseIds.size
        )
        assertEquals(
            "Retrieved workout exerciseIds contents should match original",
            workoutToStart.exerciseIds,
            retrievedWorkout.exerciseIds
        )
    }
}

