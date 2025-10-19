package otus.homework.customview

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.MotionEvent
import android.widget.TextView
import org.json.JSONArray
import otus.homework.customview.model.PieChartData
import java.util.Scanner

class MainActivity : AppCompatActivity() {

    private lateinit var pieChartView: PieChartView
    private lateinit var pieChartCategory: TextView
    private lateinit var pieChartCategoryView: CategoryView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val pieChartData = mutableListOf<PieChartData>()
        val payload = loadPieChartJson()

        for (i in 0 until payload.length()) {
            val jsonObject = payload.getJSONObject(i)

            pieChartData.add(
                PieChartData(
                    id = jsonObject.getInt("id"),
                    name = jsonObject.getString("name"),
                    amount = jsonObject.getInt("amount"),
                    category = jsonObject.getString("category"),
                    time = jsonObject.getLong("time")
                )
            )
        }

        pieChartView = findViewById(R.id.pieChartView)
        pieChartCategory = findViewById(R.id.pieChartCategory)
        pieChartCategoryView = findViewById(R.id.pieChartCategoryView)

        pieChartView.setOnSectorClickListener { category ->
            pieChartCategory.text = category
            val data = pieChartData.filter { it.category == category }
            pieChartCategoryView.setup(data)
        }
        pieChartView.setup(pieChartData)
    }

    private fun loadPieChartJson(): JSONArray {
        val openRawResource = resources.openRawResource(R.raw.payload)

        val jsonString = Scanner(openRawResource).useDelimiter("\\A").use { scanner ->
            if (scanner.hasNext()) scanner.next() else ""
        }

        return JSONArray(jsonString)
    }


}