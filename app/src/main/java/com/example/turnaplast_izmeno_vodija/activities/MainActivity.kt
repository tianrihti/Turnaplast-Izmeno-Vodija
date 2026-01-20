package com.example.turnaplast_izmeno_vodija.activities

import android.app.Activity
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.turnaplast_izmeno_vodija.R
import com.google.android.material.bottomnavigation.BottomNavigationView
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.EditText
import android.widget.PopupMenu
import android.widget.ScrollView
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.ss.usermodel.Font
import org.apache.poi.ss.usermodel.VerticalAlignment
import org.apache.poi.ss.usermodel.HorizontalAlignment
import org.apache.poi.ss.usermodel.IndexedColors
import org.apache.poi.ss.util.CellRangeAddress
import org.apache.poi.xssf.usermodel.XSSFSheet
import org.apache.poi.xssf.usermodel.XSSFCellStyle
import org.apache.poi.xssf.usermodel.XSSFFont
import org.json.JSONArray
import java.util.*
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.OutputStream
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.io.FileNotFoundException
import com.example.turnaplast_izmeno_vodija.SharedPreferencesUtil


class MainActivity : AppCompatActivity() {
    private var lastAddedRow: TableRow? = null
    private var selectedRow: TableRow? = null
    private lateinit var tableLayout: TableLayout
    private lateinit var scrollView: ScrollView
    private val maxVisibleRows = 22
    private val CREATE_FILE_REQUEST_CODE = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.main)

        val izmena = findViewById<EditText>(R.id.number_input)

        izmena.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val validNumbers = setOf("1", "2", "3")
                if (s != null && s.isNotEmpty() && !validNumbers.contains(s.toString())) {
                    izmena.setText("")
                    izmena.setSelection(0)
                }
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })

        /*
        val strojaItems = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "12", "13", "14", "15", "16", "17", "21", "23", "24")
        saveSpinnerItems(this, "spinnerStrojaItems", strojaItems)

        val vzrokItems = listOf("1.3", "1.4", "2.1", "2.2", "2.5", "2.6", "2.7", "2.9", "2.13", "2.14", "2.15", "2.16", "2.17", "2.18", "2.19", "2.20", "2.21", "3.1", "3.2","3.4")
        saveSpinnerItems(this, "spinnerVzrokItems", vzrokItems)

        val podpisItems = listOf("Ristov", "Marko", "Miha", "Franci", "David")
        saveSpinnerItems(this, "spinnerPodpisItems",  podpisItems)
        */

        val menuButton = findViewById<View>(R.id.menu_button)
        menuButton.setOnClickListener {
            showLegendMenu(it)
        }

        val rootLayout = findViewById<ConstraintLayout>(R.id.root_layout)
        rootLayout.background =
            ResourcesCompat.getDrawable(resources, R.drawable.background_gradient, null)

        scrollView = findViewById(R.id.scroll_view)
        tableLayout = findViewById(R.id.table_layout)


        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        tableLayout.post {
            adjustScrollViewHeight()
        }

        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.action_add -> {
                    addRow()
                    true
                }

                R.id.action_delete -> {
                    deleteSelectedRow()
                    true
                }
                R.id.action_upload -> {
                    val izmenaNumber = izmena.text.toString()

                    if (izmenaNumber.isNotEmpty()) {
                        exportDataToExcel(izmenaNumber)
                        true
                    } else {
                        Toast.makeText(this, "Please enter a number", Toast.LENGTH_SHORT).show()
                        false
                    }
                }

                R.id.action_log_out -> {
                    val intent = Intent(this@MainActivity, LoginActivity::class.java)
                    startActivity(intent)
                    true
                }

                else -> false
            }
        }
    }

    private fun showLegendMenu(view: View) {
        val popupMenu = PopupMenu(this, view)
        popupMenu.menuInflater.inflate(R.menu.legend_menu_items, popupMenu.menu)

        popupMenu.show()
    }

    private fun adjustScrollViewHeight() {
        val rowHeight = tableLayout.getChildAt(0)?.height ?: return
        val scrollViewHeight = rowHeight * maxVisibleRows
        scrollView.layoutParams.height = scrollViewHeight
    }

    private fun addRow() {
        val newRow = createNewRow()

        tableLayout.addView(newRow)

        lastAddedRow = newRow

        selectRow(newRow)

        if (tableLayout.childCount > 23) {
            scrollView.post {
                scrollView.fullScroll(View.FOCUS_DOWN)
            }
        }
    }

    private fun createNewRow(): TableRow {
        val newRow = TableRow(this)
        newRow.background = ResourcesCompat.getDrawable(resources, R.drawable.row_background, null)

        val spinnerStroja = createSpinner(this, getSpinnerItems(this, "spinnerStrojaItems"))

        val spinnerVzrok = createSpinner(this, getSpinnerItems(this, "spinnerVzrokItems"))

        val editTextOpomba = createStyledEditText(this, getString(R.string.opomba))

        val timeTextViewOd = createStyledTimeTextView(this, getString(R.string.cas_od))
        val timeTextViewDo = createStyledTimeTextView(this, getString(R.string.cas_do))

        val combinedTimeLayout = TableRow(this)
        combinedTimeLayout.layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
        combinedTimeLayout.addView(timeTextViewOd)
        combinedTimeLayout.addView(timeTextViewDo)

        val spinnerPodpis = createSpinner(this, getSpinnerItems(this, "spinnerPodpisItems"))

        val rowLayoutParams = TableRow.LayoutParams(
            0,
            TableRow.LayoutParams.WRAP_CONTENT,
            1f
        )

        spinnerStroja.layoutParams = rowLayoutParams
        spinnerVzrok.layoutParams = rowLayoutParams
        combinedTimeLayout.layoutParams = rowLayoutParams
        spinnerPodpis.layoutParams = rowLayoutParams

        newRow.addView(spinnerStroja)
        newRow.addView(spinnerVzrok)
        newRow.addView(editTextOpomba)
        newRow.addView(combinedTimeLayout)
        newRow.addView(spinnerPodpis)

        spinnerStroja.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                selectRow(newRow)
                spinnerStroja.performClick()
                true
            } else {
                false
            }
        }

        spinnerVzrok.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                selectRow(newRow)
                spinnerVzrok.performClick()
                true
            } else {
                false
            }
        }

        editTextOpomba.setOnClickListener {
            selectRow(newRow)
        }

        timeTextViewOd.setOnClickListener {
            selectRow(newRow)
            showTimePickerDialog(this, timeTextViewOd)
        }

        timeTextViewDo.setOnClickListener {
            selectRow(newRow)
            showTimePickerDialog(this, timeTextViewDo)
        }

        combinedTimeLayout.setOnClickListener {
            selectRow(newRow)
        }

        spinnerPodpis.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                selectRow(newRow)
                spinnerPodpis.performClick()
                true
            } else {
                false
            }
        }



        spinnerVzrok.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedVzrok = parent?.getItemAtPosition(position).toString()

                val defaultOpomba = getDefaultOpombaForVzrok(selectedVzrok)

                if (editTextOpomba.tag == "autoSet" || editTextOpomba.text.isEmpty()) {
                    editTextOpomba.setText(defaultOpomba)
                    editTextOpomba.tag = "autoSet"
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        editTextOpomba.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                editTextOpomba.tag = null
            }
            override fun afterTextChanged(s: Editable?) {
                editTextOpomba.post {
                }
            }
        })

        return newRow
    }

    private fun getDefaultOpombaForVzrok(vzrok: String): String {
        return when (vzrok) {
            "1.3" -> "Material ni pravočasno suh"
            "1.4" -> "Nasipanje materiala"
            "2.1" -> "Ni materiala"
            "2.2" -> "Ni dela"
            "2.5" -> "Izvajanje dn prekinjeno"
            "2.6" -> "Predčasno končanje izmene"
            "2.7" -> "Čakanje na dostavo materiala iz skladišča"
            "2.9" -> "Malica"
            "2.13" -> "Ni prostega vpenjalca"
            "2.14" -> "Ni prostega tehnologa"
            "2.15" -> "Ni posluževalca stroja"
            "2.16" -> "Čakanje na 1 kos"
            "2.17" -> "Čiščenje strojev in okolice"
            "2.18" -> "Mikro zastoj"
            "2.19" -> "Ustavitev-napaka posredovanja strokovnim službam"
            "2.20" -> "Pomanjkanje perfirane opreme"
            "2.21" -> "Zavrnjen vhodni material kot neusrtezen"
            "3.1" -> "Menjava orodja/materiala"
            "3.2" -> "Zagon"
            "3.4" -> "Preizkus tehnologija"
            else -> ""
        }
    }

    private fun deleteSelectedRow() {
        selectedRow?.let { row ->
            tableLayout.removeView(row)

            if (tableLayout.childCount > 1) {
                selectedRow = tableLayout.getChildAt(tableLayout.childCount - 1) as? TableRow
                (selectedRow ?: lastAddedRow)?.let { selectRow(it) }
            } else {
                selectedRow = null
                lastAddedRow = null
            }
        } ?: Toast.makeText(this, "No row selected", Toast.LENGTH_SHORT).show()
    }

    private fun selectRow(row: TableRow) {
        selectedRow?.apply {
            background = ResourcesCompat.getDrawable(resources, R.drawable.row_background, null)
            isSelected = false
        }

        selectedRow = row
        row.background = ResourcesCompat.getDrawable(resources, R.drawable.row_background, null)
        row.isSelected = true
    }

    private fun createSpinner(context: MainActivity, options: Array<String>): Spinner {
        val spinner = Spinner(context)

        val adapter = object : ArrayAdapter<String>(context, R.layout.spiner_item, options) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                val textView = view as TextView
                textView.textSize = 18f
                textView.gravity = Gravity.CENTER
                return view
            }

            override fun getDropDownView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {
                val view = super.getDropDownView(position, convertView, parent)
                val textView = view as TextView
                textView.textSize = 18f
                return view
            }
        }

        adapter.setDropDownViewResource(R.layout.spiner_item)
        spinner.adapter = adapter
        spinner.layoutParams = TableRow.LayoutParams(
            0,
            TableRow.LayoutParams.WRAP_CONTENT,
            1f
        )
        spinner.gravity = Gravity.CENTER
        spinner.background = ContextCompat.getDrawable(context, R.drawable.row_background)
        return spinner
    }

    private fun createStyledTimeTextView(context: MainActivity, text: String): TextView {
        val textView = TextView(context)
        textView.text = text
        textView.gravity = Gravity.CENTER
        textView.setPadding(16, 16, 16, 16)

        textView.layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 0.5f)
        textView.textSize = 18f
        textView.setTextColor(ContextCompat.getColor(context, android.R.color.black))
        textView.background = ContextCompat.getDrawable(context, R.drawable.row_background)

        textView.setOnClickListener {
            showTimePickerDialog(context, textView)
        }
        return textView
    }

    private fun createStyledEditText(context: MainActivity, hint: String): EditText {
        val editText = EditText(context)
        editText.hint = hint
        editText.gravity = Gravity.CENTER
        editText.setPadding(16, 16, 16, 16)

        editText.layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1.5f)
        editText.textSize = 18f
        editText.setTextColor(ContextCompat.getColor(context, android.R.color.black))
        editText.background = ContextCompat.getDrawable(context, R.drawable.row_background)
        return editText
    }

    private fun showTimePickerDialog(context: MainActivity, textView: TextView) {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)
        val timePickerDialog = TimePickerDialog(
            context,
            { _, selectedHour, selectedMinute ->
                textView.text =
                    String.format(Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute)
            }, hour, minute, true
        )
        timePickerDialog.show()
    }

    private fun saveSpinnerItems(context: Context, key: String, items: List<String>) {
        val sharedPreferences = context.getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        val jsonArray = JSONArray(items)
        editor.putString(key, jsonArray.toString())
        editor.apply()
    }

    private fun getSpinnerItems(context: Context, key: String): Array<String> {
        val sharedPreferences = context.getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
        val jsonArrayString = sharedPreferences.getString(key, "[]") //?: "[]"
        val jsonArray = JSONArray(jsonArrayString)
        val items = mutableListOf<String>()
        for (i in 0 until jsonArray.length()) {
            items.add(jsonArray.getString(i))
        }
        return items.toTypedArray()
    }

    private fun exportDataToExcel(izmenaNumber: String) {
        val sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE)
        sharedPreferences.edit().putString("IZMENA_NUMBER", izmenaNumber).apply()

        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            putExtra(Intent.EXTRA_TITLE, "example.xlsx")
        }
        startActivityForResult(intent, CREATE_FILE_REQUEST_CODE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == CREATE_FILE_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                val sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE)
                val izmenaNumber = sharedPreferences.getString("IZMENA_NUMBER", "1")

                contentResolver.openOutputStream(uri)?.use { outputStream ->
                    writeDataToExcel(uri, izmenaNumber ?: "1")
                    Toast.makeText(this, "Data exported successfully", Toast.LENGTH_SHORT).show()
                }?: run {
                    Toast.makeText(this, "Failed to open output stream", Toast.LENGTH_SHORT).show()
                }
            } ?: run {
                Toast.makeText(this, "No file selected", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun writeDataToExcel(uri: Uri, izmenaNumber: String) {
        val contentResolver = contentResolver

        val workbook = try {
            contentResolver.openInputStream(uri)?.use { inputStream ->
                XSSFWorkbook(inputStream)
            }
        } catch (e: Exception) {
            null
        }

        val actualWorkbook = workbook ?: XSSFWorkbook()

        val dateFormat = SimpleDateFormat("dd_MM_yyyy", Locale.getDefault())
        val todayDate = dateFormat.format(Date())

        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_MONTH, -1)
        val yesterdayDate = dateFormat.format(calendar.time)

        val formattedDate = if (izmenaNumber == "3") yesterdayDate else todayDate

        var sheetName = formattedDate
        sheetName = sheetName.replace("[\\/?*:|\"<>]".toRegex(), "_")
        if (sheetName.length > 31) {
            sheetName = sheetName.substring(0, 31)
        }


        var isNewSheet = false

        val sheet = when (izmenaNumber) {
            "1" -> {
                isNewSheet = true
                var newSheetName = sheetName
                var sheetIndex = 1
                while (actualWorkbook.getSheet(newSheetName) != null) {
                    newSheetName = "${sheetName}($sheetIndex)"
                    sheetIndex++
                }
                actualWorkbook.createSheet(newSheetName)
            }
            else -> actualWorkbook.getSheet(sheetName) ?: run {
                isNewSheet = true
                actualWorkbook.createSheet(sheetName)
            }
        }

        if (isNewSheet) {
            CreateExcelSheet(sheet)
        }

        val startingRowIndex = if (isNewSheet) {
            6
        } else {
            var lastRowIndex = sheet.lastRowNum
            if (lastRowIndex < 6) {
                6
            } else {
                lastRowIndex + 1
            }
        }

        for (i in 0 until tableLayout.childCount) {
            val row = tableLayout.getChildAt(i) as? TableRow ?: continue
            val dataRow = sheet.createRow(startingRowIndex + i)

            var cellIndex = 1

            for (j in 0 until row.childCount) {
                val child = row.getChildAt(j)

                when (child) {
                    is Spinner -> {
                        val cell = dataRow.createCell(cellIndex)
                        cell.setCellValue(child.selectedItem.toString())
                        cellIndex++
                    }
                    is EditText -> {
                        val cell = dataRow.createCell(cellIndex)
                        cell.setCellValue(child.text.toString())
                        cellIndex++
                    }
                    is TextView -> {
                        val text = child.text.toString()
                        val cell = dataRow.createCell(cellIndex)
                        cell.setCellValue(text)
                        cellIndex++
                    }
                    is TableRow -> {
                        val timeTextViewOd = child.getChildAt(0) as? TextView
                        val timeTextViewDo = child.getChildAt(1) as? TextView

                        val odCell = dataRow.createCell(cellIndex)
                        odCell.setCellValue(timeTextViewOd?.text.toString())
                        cellIndex++

                        val doCell = dataRow.createCell(cellIndex)
                        doCell.setCellValue(timeTextViewDo?.text.toString())
                        cellIndex++
                    }
                    else -> {
                    }
                }
            }

            val izmenaCell = dataRow.createCell(7)
            izmenaCell.setCellValue(izmenaNumber)

            val currentUsername = SharedPreferencesUtil.getCurrentUsername(this)
            val izmenovodijaCell = dataRow.createCell(8)
            izmenovodijaCell.setCellValue(currentUsername)
        }

        contentResolver.openOutputStream(uri)?.use { outputStream ->
            actualWorkbook.write(outputStream)
        } ?: run {
            Toast.makeText(this, "Failed to open output stream", Toast.LENGTH_SHORT).show()
        }
        actualWorkbook.close()

        val intent = Intent(this@MainActivity, LoginActivity::class.java)
        startActivity(intent)
    }

    private fun CreateExcelSheet(sheet: XSSFSheet) {
        sheet.addMergedRegion(CellRangeAddress(0, 2, 1, 8))

        val headerRow = sheet.createRow(0)
        val headerCell = headerRow.createCell(1)
        headerCell.setCellValue("SPREMLJANJE ZASTOJEV")

        val cellStyle = sheet.workbook.createCellStyle()
        cellStyle.alignment = HorizontalAlignment.CENTER
        cellStyle.verticalAlignment = VerticalAlignment.CENTER

        val font: Font = sheet.workbook.createFont()
        font.fontHeightInPoints = 28
        font.bold = true
        cellStyle.setFont(font)

        headerCell.cellStyle = cellStyle


        sheet.createRow(1)
        sheet.createRow(2)


        val columnWidths = mapOf(
            1 to 10.29,   // Column B
            2 to 10.43,   // Column C
            3 to 28.14,   // Column D
            4 to 8.57,    // Column E
            5 to 8.43,    // Column F
            6 to 15.43,   // Column G
            7 to 10.43,   // Column H
            8 to 15.43    // Column I
        )

        for ((columnIndex, width) in columnWidths) {
            val widthUnits = (width * 256).toInt()
            sheet.setColumnWidth(columnIndex, widthUnits)
        }

        val datumCell = sheet.createRow(4).createCell(6)
        datumCell.setCellValue("Datum:")
        val datumCellStyle = sheet.workbook.createCellStyle()
        datumCellStyle.alignment = HorizontalAlignment.RIGHT
        datumCellStyle.verticalAlignment = VerticalAlignment.CENTER
        datumCell.cellStyle = datumCellStyle

        sheet.addMergedRegion(CellRangeAddress(4, 4, 7, 8))
        val dateCell = sheet.getRow(4).createCell(7)
        val dateFormat = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
        val currentDateTime = dateFormat.format(Date())
        dateCell.setCellValue(currentDateTime)
        val dateCellStyle = sheet.workbook.createCellStyle()
        dateCellStyle.alignment = HorizontalAlignment.LEFT
        dateCellStyle.verticalAlignment = VerticalAlignment.CENTER
        dateCell.cellStyle = dateCellStyle

        val headerRow6 = sheet.createRow(5) // Row index starts from 0
        val headers = arrayOf("Št. St.", "Vzrok zastoja", "Opomba", "Od", "Do", "Podpis odgovornega", "Izmena", "Izmenovodija")

        val headerStyle = sheet.workbook.createCellStyle()
        headerStyle.alignment = HorizontalAlignment.CENTER
        headerStyle.verticalAlignment = VerticalAlignment.CENTER

        val headerFont: XSSFFont = sheet.workbook.createFont() as XSSFFont
        headerFont.color = IndexedColors.WHITE.index
        headerFont.bold = true
        headerStyle.setFont(headerFont)
        headerStyle.fillForegroundColor = IndexedColors.BLACK.index
        headerStyle.fillPattern = FillPatternType.SOLID_FOREGROUND

        headerRow6.height = 30 * 20

        for (i in headers.indices) {
            val cell = headerRow6.createCell(i + 1)
            cell.setCellValue(headers[i])
            cell.cellStyle = headerStyle
        }

        val wrapTextStyle = sheet.workbook.createCellStyle()
        wrapTextStyle.wrapText = true
        wrapTextStyle.alignment = HorizontalAlignment.CENTER
        wrapTextStyle.verticalAlignment = VerticalAlignment.CENTER
        wrapTextStyle.setFont(headerFont)
        wrapTextStyle.fillForegroundColor = IndexedColors.BLACK.index
        wrapTextStyle.fillPattern = FillPatternType.SOLID_FOREGROUND

        val cellC6 = headerRow6.getCell(2)
        val cellG6 = headerRow6.getCell(6)

        cellC6.cellStyle = wrapTextStyle
        cellG6.cellStyle = wrapTextStyle

        sheet.setAutoFilter(CellRangeAddress(5, 5, 1, 8))
    }
}
