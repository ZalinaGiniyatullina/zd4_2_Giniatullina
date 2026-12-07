package com.example.criminalintent

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment
import org.json.JSONArray
import org.json.JSONObject

class RecipientListFragment : Fragment() {

    companion object {

        private const val PrefsName = "recipient_storage"
        private const val KeyRecords = "records"

        //Сохранение записи
        fun saveRecord(
            context: Context,
            record: RecipientRecord
        ) {

            val prefs = context.getSharedPreferences(
                PrefsName,
                Context.MODE_PRIVATE
            )

            val array = JSONArray(
                prefs.getString(KeyRecords, "[]")
            )

            val json = JSONObject().apply {
                put("recipientName", record.recipientName)
                put("crimeTitle", record.crimeTitle)
                put("category", record.category)
                put("crimeDate", record.crimeDate)
                put("suspect", record.suspect)
                put("phone", record.phone)
                put("responsiblePerson", record.responsiblePerson)
            }

            array.put(json)

            prefs.edit()
                .putString(KeyRecords, array.toString())
                .apply()
        }

        //Получение всех сохраненных записей
        fun getRecords(context: Context): List<RecipientRecord> {

            val prefs = context.getSharedPreferences(
                PrefsName,
                Context.MODE_PRIVATE
            )

            val array = JSONArray(
                prefs.getString(PrefsName, "[]")
            )

            val records = mutableListOf<RecipientRecord>()

            for (i in 0 until array.length()) {

                val item = array.getJSONObject(i)

                records.add(
                    RecipientRecord(
                        recipientName = item.optString("recipientName"),
                        crimeTitle = item.optString("crimeTitle"),
                        category = item.optString("category"),
                        crimeDate = item.optString("crimeDate"),
                        suspect = item.optString("suspect"),
                        phone = item.optString("phone"),
                        responsiblePerson = item.optString("responsiblePerson")
                    )
                )
            }

            return records
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val context = requireContext()

        val scrollView = ScrollView(context)

        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        scrollView.addView(layout)

        val title = TextView(context).apply {
            text = "Список получателей"
            textSize = 24f
            setPadding(0, 0, 0, 24)
        }

        layout.addView(title)

        val records = getRecords(context)

        if (records.isEmpty()) {

            val emptyText = TextView(context).apply {
                text = "Список пока пуст"
                textSize = 18f
            }

            layout.addView(emptyText)
        }

        //Вывод всех сохраненных записей
        records.forEachIndexed { index, record ->

            val button = Button(context).apply {

                text = "${index + 1}. ${record.recipientName}\n" +
                        "Категория: ${record.category}"

                setOnClickListener {

                    (requireActivity() as MainActivity)
                        .showRecipientDetail(record)
                }
            }

            layout.addView(button)
        }

        //Фамилия ответственного лица
        val responsible = TextView(context).apply {
            text = "\nОтветственное лицо: Гиниятуллина"
            textSize = 18f
            setPadding(0, 32, 0, 16)
        }

        layout.addView(responsible)

        //Кнопка возврата
        val backButton = Button(context).apply {

            text = "Назад"

            setOnClickListener {
                parentFragmentManager.popBackStack()
            }
        }

        layout.addView(backButton)

        return scrollView
    }
}
