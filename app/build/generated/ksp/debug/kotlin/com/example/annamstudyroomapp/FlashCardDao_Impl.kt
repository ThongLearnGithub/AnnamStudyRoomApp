package com.example.annamstudyroomapp

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.appendPlaceholders
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.IntArray
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlin.text.StringBuilder

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class FlashCardDao_Impl(
  __db: RoomDatabase,
) : FlashCardDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfFlashCard: EntityInsertAdapter<FlashCard>
  init {
    this.__db = __db
    this.__insertAdapterOfFlashCard = object : EntityInsertAdapter<FlashCard>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `FlashCards` (`uid`,`english_card`,`vietnamese_card`) VALUES (nullif(?, 0),?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: FlashCard) {
        statement.bindLong(1, entity.uid.toLong())
        statement.bindText(2, entity.englishCard)
        statement.bindText(3, entity.vietnameseCard)
      }
    }
  }

  public override suspend fun insertAll(vararg flashCard: FlashCard): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfFlashCard.insert(_connection, flashCard)
  }

  public override suspend fun getAll(): List<FlashCard> {
    val _sql: String = "SELECT * FROM FlashCards ORDER BY english_card ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfUid: Int = getColumnIndexOrThrow(_stmt, "uid")
        val _columnIndexOfEnglishCard: Int = getColumnIndexOrThrow(_stmt, "english_card")
        val _columnIndexOfVietnameseCard: Int = getColumnIndexOrThrow(_stmt, "vietnamese_card")
        val _result: MutableList<FlashCard> = mutableListOf()
        while (_stmt.step()) {
          val _item: FlashCard
          val _tmpUid: Int
          _tmpUid = _stmt.getLong(_columnIndexOfUid).toInt()
          val _tmpEnglishCard: String
          _tmpEnglishCard = _stmt.getText(_columnIndexOfEnglishCard)
          val _tmpVietnameseCard: String
          _tmpVietnameseCard = _stmt.getText(_columnIndexOfVietnameseCard)
          _item = FlashCard(_tmpUid,_tmpEnglishCard,_tmpVietnameseCard)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun loadAllByIds(flashCardIds: IntArray): List<FlashCard> {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT * FROM FlashCards WHERE uid IN (")
    val _inputSize: Int = flashCardIds.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        for (_item: Int in flashCardIds) {
          _stmt.bindLong(_argIndex, _item.toLong())
          _argIndex++
        }
        val _columnIndexOfUid: Int = getColumnIndexOrThrow(_stmt, "uid")
        val _columnIndexOfEnglishCard: Int = getColumnIndexOrThrow(_stmt, "english_card")
        val _columnIndexOfVietnameseCard: Int = getColumnIndexOrThrow(_stmt, "vietnamese_card")
        val _result: MutableList<FlashCard> = mutableListOf()
        while (_stmt.step()) {
          val _item_1: FlashCard
          val _tmpUid: Int
          _tmpUid = _stmt.getLong(_columnIndexOfUid).toInt()
          val _tmpEnglishCard: String
          _tmpEnglishCard = _stmt.getText(_columnIndexOfEnglishCard)
          val _tmpVietnameseCard: String
          _tmpVietnameseCard = _stmt.getText(_columnIndexOfVietnameseCard)
          _item_1 = FlashCard(_tmpUid,_tmpEnglishCard,_tmpVietnameseCard)
          _result.add(_item_1)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findByCards(english: String, vietnamese: String): FlashCard {
    val _sql: String = "SELECT * FROM FlashCards WHERE english_card LIKE ? AND vietnamese_card LIKE ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, english)
        _argIndex = 2
        _stmt.bindText(_argIndex, vietnamese)
        val _columnIndexOfUid: Int = getColumnIndexOrThrow(_stmt, "uid")
        val _columnIndexOfEnglishCard: Int = getColumnIndexOrThrow(_stmt, "english_card")
        val _columnIndexOfVietnameseCard: Int = getColumnIndexOrThrow(_stmt, "vietnamese_card")
        val _result: FlashCard
        if (_stmt.step()) {
          val _tmpUid: Int
          _tmpUid = _stmt.getLong(_columnIndexOfUid).toInt()
          val _tmpEnglishCard: String
          _tmpEnglishCard = _stmt.getText(_columnIndexOfEnglishCard)
          val _tmpVietnameseCard: String
          _tmpVietnameseCard = _stmt.getText(_columnIndexOfVietnameseCard)
          _result = FlashCard(_tmpUid,_tmpEnglishCard,_tmpVietnameseCard)
        } else {
          error("The query result was empty, but expected a single row to return a NON-NULL object of type 'com.example.annamstudyroomapp.FlashCard'.")
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getFlashCardByPair(english: String, vietnamese: String): FlashCard? {
    val _sql: String = "SELECT * FROM FlashCards WHERE english_card = ? AND vietnamese_card = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, english)
        _argIndex = 2
        _stmt.bindText(_argIndex, vietnamese)
        val _columnIndexOfUid: Int = getColumnIndexOrThrow(_stmt, "uid")
        val _columnIndexOfEnglishCard: Int = getColumnIndexOrThrow(_stmt, "english_card")
        val _columnIndexOfVietnameseCard: Int = getColumnIndexOrThrow(_stmt, "vietnamese_card")
        val _result: FlashCard?
        if (_stmt.step()) {
          val _tmpUid: Int
          _tmpUid = _stmt.getLong(_columnIndexOfUid).toInt()
          val _tmpEnglishCard: String
          _tmpEnglishCard = _stmt.getText(_columnIndexOfEnglishCard)
          val _tmpVietnameseCard: String
          _tmpVietnameseCard = _stmt.getText(_columnIndexOfVietnameseCard)
          _result = FlashCard(_tmpUid,_tmpEnglishCard,_tmpVietnameseCard)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun searchFlashCardByPair(english: String, vietnamese: String): List<FlashCard> {
    val _sql: String = "SELECT * FROM FlashCards WHERE english_card LIKE '%' || ? || '%' AND vietnamese_card LIKE '%' || ? || '%' "
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, english)
        _argIndex = 2
        _stmt.bindText(_argIndex, vietnamese)
        val _columnIndexOfUid: Int = getColumnIndexOrThrow(_stmt, "uid")
        val _columnIndexOfEnglishCard: Int = getColumnIndexOrThrow(_stmt, "english_card")
        val _columnIndexOfVietnameseCard: Int = getColumnIndexOrThrow(_stmt, "vietnamese_card")
        val _result: MutableList<FlashCard> = mutableListOf()
        while (_stmt.step()) {
          val _item: FlashCard
          val _tmpUid: Int
          _tmpUid = _stmt.getLong(_columnIndexOfUid).toInt()
          val _tmpEnglishCard: String
          _tmpEnglishCard = _stmt.getText(_columnIndexOfEnglishCard)
          val _tmpVietnameseCard: String
          _tmpVietnameseCard = _stmt.getText(_columnIndexOfVietnameseCard)
          _item = FlashCard(_tmpUid,_tmpEnglishCard,_tmpVietnameseCard)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getRandomFlashCards(size: Int): List<FlashCard> {
    val _sql: String = "SELECT * FROM FlashCards ORDER BY RANDOM() LIMIT ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, size.toLong())
        val _columnIndexOfUid: Int = getColumnIndexOrThrow(_stmt, "uid")
        val _columnIndexOfEnglishCard: Int = getColumnIndexOrThrow(_stmt, "english_card")
        val _columnIndexOfVietnameseCard: Int = getColumnIndexOrThrow(_stmt, "vietnamese_card")
        val _result: MutableList<FlashCard> = mutableListOf()
        while (_stmt.step()) {
          val _item: FlashCard
          val _tmpUid: Int
          _tmpUid = _stmt.getLong(_columnIndexOfUid).toInt()
          val _tmpEnglishCard: String
          _tmpEnglishCard = _stmt.getText(_columnIndexOfEnglishCard)
          val _tmpVietnameseCard: String
          _tmpVietnameseCard = _stmt.getText(_columnIndexOfVietnameseCard)
          _item = FlashCard(_tmpUid,_tmpEnglishCard,_tmpVietnameseCard)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteByCardPair(english: String, vietnamese: String) {
    val _sql: String = "DELETE FROM FlashCards WHERE english_card = ? AND vietnamese_card = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, english)
        _argIndex = 2
        _stmt.bindText(_argIndex, vietnamese)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateFlashCardByPair(
    englishOld: String,
    vietnameseOld: String,
    englishNew: String,
    vietnameseNew: String,
  ) {
    val _sql: String = "UPDATE FlashCards SET english_card = ?, vietnamese_card = ? WHERE english_card = ? AND vietnamese_card = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, englishNew)
        _argIndex = 2
        _stmt.bindText(_argIndex, vietnameseNew)
        _argIndex = 3
        _stmt.bindText(_argIndex, englishOld)
        _argIndex = 4
        _stmt.bindText(_argIndex, vietnameseOld)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
