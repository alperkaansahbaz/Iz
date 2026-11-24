package com.bil403.iz.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.bil403.iz.data.local.entity.ListItemEntity
import com.bil403.iz.data.local.entity.ListWithItems
import com.bil403.iz.data.local.entity.UserListEntity
import kotlinx.coroutines.flow.Flow

/** Her işlem kullanıcıya göre süzülür: liste kimliğini bilmek başkasının listesini açmaya yetmez. */
@Dao
interface ListDao {

    @Transaction
    @Query("SELECT * FROM user_lists WHERE user_id = :userId ORDER BY created_at DESC, id DESC")
    fun observeAll(userId: Long): Flow<List<ListWithItems>>

    @Transaction
    @Query("SELECT * FROM user_lists WHERE id = :listId AND user_id = :userId")
    fun observe(userId: Long, listId: Long): Flow<ListWithItems?>

    @Insert
    suspend fun insertList(list: UserListEntity): Long

    @Query("UPDATE user_lists SET name = :name WHERE id = :listId AND user_id = :userId")
    suspend fun rename(userId: Long, listId: Long, name: String)

    @Query("DELETE FROM user_lists WHERE id = :listId AND user_id = :userId")
    suspend fun deleteList(userId: Long, listId: Long)

    @Query("SELECT EXISTS(SELECT 1 FROM user_lists WHERE id = :listId AND user_id = :userId)")
    suspend fun owns(userId: Long, listId: Long): Boolean

    @Query("SELECT * FROM list_items WHERE list_id = :listId AND movie_id = :movieId")
    suspend fun findItem(listId: Long, movieId: Int): ListItemEntity?

    @Query("SELECT * FROM list_items WHERE list_id = :listId AND position < :position ORDER BY position DESC LIMIT 1")
    suspend fun findAbove(listId: Long, position: Int): ListItemEntity?

    @Query("SELECT * FROM list_items WHERE list_id = :listId AND position > :position ORDER BY position LIMIT 1")
    suspend fun findBelow(listId: Long, position: Int): ListItemEntity?

    @Query("SELECT COALESCE(MAX(position), 0) FROM list_items WHERE list_id = :listId")
    suspend fun lastPosition(listId: Long): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertItem(item: ListItemEntity)

    @Query("DELETE FROM list_items WHERE list_id = :listId AND movie_id = :movieId")
    suspend fun deleteItem(listId: Long, movieId: Int)

    @Query("UPDATE list_items SET position = :position WHERE list_id = :listId AND movie_id = :movieId")
    suspend fun setPosition(listId: Long, movieId: Int, position: Int)

    /** Liste ve ilk filmi birlikte oluşur ya da hiçbiri (ACID). */
    @Transaction
    suspend fun create(list: UserListEntity, firstMovieId: Int?): Long {
        val id = insertList(list)
        if (firstMovieId != null) insertItem(ListItemEntity(id, firstMovieId, position = 1))
        return id
    }

    /** Listede varsa çıkarır, yoksa en sona ekler. */
    @Transaction
    suspend fun toggleMovie(userId: Long, listId: Long, movieId: Int) {
        if (!owns(userId, listId)) return
        if (findItem(listId, movieId) != null) {
            deleteItem(listId, movieId)
        } else {
            insertItem(ListItemEntity(listId, movieId, lastPosition(listId) + 1))
        }
    }

    /** Komşuyla yer değiştirir. İki UPDATE tek işlemde: yarıda kalıp iki film aynı sıraya düşmez. */
    @Transaction
    suspend fun move(userId: Long, listId: Long, movieId: Int, up: Boolean) {
        if (!owns(userId, listId)) return
        val item = findItem(listId, movieId) ?: return
        val neighbour = (if (up) findAbove(listId, item.position) else findBelow(listId, item.position)) ?: return
        setPosition(listId, movieId, neighbour.position)
        setPosition(listId, neighbour.movieId, item.position)
    }
}
