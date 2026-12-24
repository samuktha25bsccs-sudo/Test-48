package com.autiroutine.app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.autiroutine.app.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserAccount): Long

    @Query("SELECT * FROM users WHERE id = :id")
    fun byId(id: Long): Flow<UserAccount?>

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun byEmail(email: String): UserAccount?

    @Query("UPDATE users SET resetCode = :code, resetCodeExpiry = :expiry WHERE id = :id")
    suspend fun setResetCode(id: Long, code: String?, expiry: Long)

    @Query("UPDATE users SET passwordHash = :hash, salt = :salt, resetCode = NULL, resetCodeExpiry = 0 WHERE id = :id")
    suspend fun updatePassword(id: Long, hash: String, salt: String)

    @Query("DELETE FROM users WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface ChildDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(child: ChildProfile): Long

    @Update
    suspend fun update(child: ChildProfile)

    @Delete
    suspend fun delete(child: ChildProfile)

    @Query("SELECT * FROM children WHERE parentId = :parentId ORDER BY id ASC")
    fun byParent(parentId: Long): Flow<List<ChildProfile>>

    @Query("SELECT * FROM children WHERE id = :id")
    suspend fun byId(id: Long): ChildProfile?

    @Query("UPDATE children SET starPoints = starPoints + :delta WHERE id = :id")
    suspend fun adjustStars(id: Long, delta: Int)

    @Query("DELETE FROM children WHERE parentId = :parentId")
    suspend fun deleteForParent(parentId: Long)
}

@Dao
interface PictureCardDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(card: PictureCard): Long

    @Delete
    suspend fun delete(card: PictureCard)

    @Query("SELECT * FROM picture_cards WHERE parentId = :parentId ORDER BY isBuiltIn DESC, id ASC")
    fun byParent(parentId: Long): Flow<List<PictureCard>>

    @Query("SELECT * FROM picture_cards WHERE id = :id")
    suspend fun byId(id: Long): PictureCard?
}

@Dao
interface ActivityDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(activity: ActivityEntity): Long

    @Update
    suspend fun update(activity: ActivityEntity)

    @Delete
    suspend fun delete(activity: ActivityEntity)

    @Query("SELECT * FROM activities WHERE childId = :childId ORDER BY orderIndex ASC, id ASC")
    fun byChild(childId: Long): Flow<List<ActivityEntity>>

    @Query("SELECT * FROM activities WHERE id = :id")
    fun byId(id: Long): Flow<ActivityEntity?>

    @Query("SELECT * FROM activities WHERE childId = :childId AND period = :period ORDER BY orderIndex ASC, id ASC")
    fun byChildAndPeriod(childId: Long, period: String): Flow<List<ActivityEntity>>

    @Query("UPDATE activities SET orderIndex = :order WHERE id = :id")
    suspend fun setOrder(id: Long, order: Int)

    @Query("DELETE FROM activities WHERE childId = :childId")
    suspend fun deleteForChild(childId: Long)
}

@Dao
interface CompletionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(completion: ActivityCompletion): Long

    @Delete
    suspend fun delete(completion: ActivityCompletion)

    @Query("SELECT * FROM completions WHERE childId = :childId AND date = :date ORDER BY completedAt DESC")
    fun byChildAndDate(childId: Long, date: String): Flow<List<ActivityCompletion>>

    @Query("SELECT * FROM completions WHERE childId = :childId AND date BETWEEN :start AND :end ORDER BY completedAt DESC")
    fun byChildBetween(childId: Long, start: String, end: String): Flow<List<ActivityCompletion>>

    @Query("SELECT COUNT(*) FROM completions WHERE childId = :childId AND activityId = :activityId AND date = :date")
    suspend fun countFor(activityId: Long, childId: Long, date: String): Int

    @Query("SELECT * FROM completions WHERE childId = :childId AND activityId = :activityId AND date = :date LIMIT 1")
    suspend fun findFor(activityId: Long, childId: Long, date: String): ActivityCompletion?

    @Query("DELETE FROM completions WHERE childId = :childId")
    suspend fun deleteForChild(childId: Long)
}

@Dao
interface RewardDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reward: RewardEntity): Long

    @Update
    suspend fun update(reward: RewardEntity)

    @Delete
    suspend fun delete(reward: RewardEntity)

    @Query("SELECT * FROM rewards WHERE childId = :childId ORDER BY starsCost ASC, id ASC")
    fun byChild(childId: Long): Flow<List<RewardEntity>>

    @Query("SELECT * FROM rewards WHERE parentId = :parentId ORDER BY id ASC")
    fun byParent(parentId: Long): Flow<List<RewardEntity>>
}

@Dao
interface TemplateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(template: RoutineTemplate): Long

    @Delete
    suspend fun delete(template: RoutineTemplate)

    @Query("SELECT * FROM templates WHERE parentId = :parentId ORDER BY id ASC")
    fun byParent(parentId: Long): Flow<List<RoutineTemplate>>
}

@Dao
interface NoteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: CareNote): Long

    @Delete
    suspend fun delete(note: CareNote)

    @Query("SELECT * FROM notes WHERE childId = :childId ORDER BY createdAt DESC")
    fun byChild(childId: Long): Flow<List<CareNote>>
}
