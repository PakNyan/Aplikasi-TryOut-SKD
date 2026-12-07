package com.example.data.local

import android.content.Context
import com.example.model.Question
import com.example.model.QuestionBank
import com.example.model.SectionType
import com.example.model.StrategyBlock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.InputStream

class QuestionBankLoader(private val context: Context) {
  private val mutex = Mutex()

  @Volatile
  private var cachedBank: QuestionBank? = null

  suspend fun loadBank(): QuestionBank {
    cachedBank?.let { return it }
    return mutex.withLock {
      cachedBank?.let { return@withLock it }
      withContext(Dispatchers.IO) {
        val jsonString =
          context.assets.open(ASSET_FILE_NAME).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val parsed = parseJson(jsonString)
        cachedBank = parsed
        parsed
      }
    }
  }

  companion object {
    const val ASSET_FILE_NAME = "skd_bank_2026.json"
    private val OPTION_KEYS = listOf("A", "B", "C", "D", "E")

    fun parseStream(inputStream: InputStream): QuestionBank {
      val text = inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
      return parseJson(text)
    }

    fun parseJson(jsonString: String): QuestionBank {
      val root = JSONObject(jsonString)
      val version = root.optString("version", "SKD_CASN_2026")

      val strategiesMap = mutableMapOf<SectionType, List<StrategyBlock>>()
      val strategiesObj = root.optJSONObject("strategies")
      if (strategiesObj != null) {
        SectionType.entries.forEach { section ->
          val arr = strategiesObj.optJSONArray(section.code)
          val blocks = mutableListOf<StrategyBlock>()
          if (arr != null) {
            for (i in 0 until arr.length()) {
              val item = arr.getJSONObject(i)
              blocks.add(
                StrategyBlock(
                  heading = item.getString("heading"),
                  body = item.getString("body"),
                )
              )
            }
          }
          strategiesMap[section] = blocks
        }
      }

      val questionsArr = root.getJSONArray("questions")
      val questions = ArrayList<Question>(questionsArr.length())
      for (i in 0 until questionsArr.length()) {
        val qObj = questionsArr.getJSONObject(i)
        val section = SectionType.fromCode(qObj.getString("section"))
        val optsObj = qObj.getJSONObject("options")
        val options = LinkedHashMap<String, String>(5)
        for (key in OPTION_KEYS) {
          options[key] = optsObj.getString(key)
        }
        val passage =
          if (qObj.isNull("passage")) null else qObj.optString("passage").takeIf { it.isNotBlank() }
        val correctKey =
          if (qObj.has("correctKey") && !qObj.isNull("correctKey")) {
            qObj.getString("correctKey")
          } else null
        val tkpScores =
          if (qObj.has("tkpScores") && !qObj.isNull("tkpScores")) {
            val sObj = qObj.getJSONObject("tkpScores")
            LinkedHashMap<String, Int>(5).apply {
              for (key in OPTION_KEYS) {
                put(key, sObj.getInt(key))
              }
            }
          } else null

        questions.add(
          Question(
            id = qObj.getString("id"),
            section = section,
            number = qObj.getInt("number"),
            subtopic = qObj.getString("subtopic"),
            stem = qObj.getString("stem"),
            options = options,
            passage = passage,
            correctKey = correctKey,
            tkpScores = tkpScores,
            explanation = qObj.getString("explanation"),
          )
        )
      }
      return QuestionBank(version = version, questions = questions, strategies = strategiesMap)
    }
  }
}
