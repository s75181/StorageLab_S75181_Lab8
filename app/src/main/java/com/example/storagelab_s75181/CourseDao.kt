package com.example.storagelab_s75181

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun add(course: Course)

    @Query("DELETE FROM courses WHERE code = :code")
    suspend fun delete(code: String)

    @Query("SELECT * FROM courses WHERE credit = :credit")
    fun getCoursesByCredit(credit: Int): Flow<List<Course>>

    @Query("SELECT * FROM courses ORDER BY code ASC")
    fun getAllCourses(): Flow<List<Course>>
}
