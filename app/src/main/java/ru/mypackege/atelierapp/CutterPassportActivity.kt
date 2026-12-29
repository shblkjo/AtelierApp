package ru.mypackege.atelierapp

import android.app.DatePickerDialog
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import ru.mypackege.atelierapp.data.local.TokenManager
import ru.mypackege.atelierapp.data.model.CutterOrder
import ru.mypackege.atelierapp.data.model.OrderPassport
import ru.mypackege.atelierapp.data.remote.RetrofitClient
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar
import android.widget.ImageView
import com.bumptech.glide.Glide

/**
 * Экран просмотра и редактирования технологического
 * паспорта заказа закройщиком.
 *
 * Позволяет работать с мерками, материалами, особенностями
 * фигуры, заметками и техническими рисунками.
 */
class CutterPassportActivity : AppCompatActivity() {

    private lateinit var tokenManager: TokenManager

    private lateinit var measurementsEdit: EditText
    private lateinit var materialsEdit: EditText
    private lateinit var featuresEdit: EditText
    private lateinit var stageNotesEdit: EditText

    private lateinit var fittingDateButton: Button
    private lateinit var drawing1Button: Button
    private lateinit var drawing2Button: Button
    private lateinit var saveButton: Button

    private lateinit var drawing1Text: TextView
    private lateinit var drawing2Text: TextView

    private var orderId: Long = -1
    private var fittingDate: String? = null

    private var drawing1Uri: Uri? = null
    private var drawing2Uri: Uri? = null

    private var isIssued = false
    private lateinit var drawing1Image: ImageView
    private lateinit var drawing2Image: ImageView

    private val drawing1Picker =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                drawing1Uri = uri
                drawing1Text.text = "Первый рисунок выбран"

                Glide.with(this)
                    .load(uri)
                    .into(drawing1Image)
            }
        }
    private val drawing2Picker =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                drawing2Uri = uri
                drawing2Text.text = "Второй рисунок выбран"

                Glide.with(this)
                    .load(uri)
                    .into(drawing2Image)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cutter_passport)

        tokenManager = TokenManager(this)

        orderId = intent.getLongExtra("orderId", -1)

        measurementsEdit = findViewById(R.id.passportMeasurementsEdit)
        materialsEdit = findViewById(R.id.passportMaterialsEdit)
        featuresEdit = findViewById(R.id.passportFeaturesEdit)
        stageNotesEdit = findViewById(R.id.passportStageNotesEdit)

        fittingDateButton = findViewById(R.id.passportFittingDateButton)
        drawing1Button = findViewById(R.id.passportDrawing1Button)
        drawing2Button = findViewById(R.id.passportDrawing2Button)
        saveButton = findViewById(R.id.passportSaveButton)

        drawing1Text = findViewById(R.id.passportDrawing1Text)
        drawing2Text = findViewById(R.id.passportDrawing2Text)

        drawing1Image = findViewById(R.id.passportDrawing1Image)
        drawing2Image = findViewById(R.id.passportDrawing2Image)

        if (orderId == -1L) {
            Toast.makeText(this, "Заказ не найден", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        fittingDateButton.setOnClickListener {
            showDatePicker()
        }

        drawing1Button.setOnClickListener {
            drawing1Picker.launch("image/*")
        }

        drawing2Button.setOnClickListener {
            drawing2Picker.launch("image/*")
        }

        saveButton.setOnClickListener {
            savePassport()
        }

        loadOrder()
    }

    private fun loadOrder() {

        val token = tokenManager.getValidToken()

        if (token.isNullOrBlank()) {
            Toast.makeText(this, "Необходимо войти", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        RetrofitClient.cutterApi.getOrder(
            "Bearer $token",
            orderId
        ).enqueue(object : Callback<CutterOrder> {

            override fun onResponse(
                call: Call<CutterOrder>,
                response: Response<CutterOrder>
            ) {
                if (response.isSuccessful) {
                    val order = response.body()

                    if (order != null) {
                        findViewById<TextView>(
                            R.id.passportOrderNumberText
                        ).text = "Заказ №${order.orderNumber}"

                        isIssued = order.status == "ISSUED"

                        if (isIssued) {
                            disableEditing()
                        }

                        loadPassport()
                    }
                } else {
                    Toast.makeText(
                        this@CutterPassportActivity,
                        "Не удалось загрузить заказ: ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                }
            }

            override fun onFailure(call: Call<CutterOrder>, t: Throwable) {
                Toast.makeText(
                    this@CutterPassportActivity,
                    "Ошибка подключения к серверу",
                    Toast.LENGTH_LONG
                ).show()
                finish()
            }
        })
    }

    private fun loadPassport() {

        val token = tokenManager.getValidToken() ?: return

        RetrofitClient.cutterApi.getPassport(
            "Bearer $token",
            orderId
        ).enqueue(object : Callback<OrderPassport> {

            override fun onResponse(
                call: Call<OrderPassport>,
                response: Response<OrderPassport>
            ) {
                if (response.isSuccessful) {
                    response.body()?.let { passport ->
                        showPassport(passport)
                    }
                } else if (response.code() != 404) {
                    Toast.makeText(
                        this@CutterPassportActivity,
                        "Не удалось загрузить паспорт: ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            override fun onFailure(call: Call<OrderPassport>, t: Throwable) {
                Toast.makeText(
                    this@CutterPassportActivity,
                    "Ошибка загрузки паспорта",
                    Toast.LENGTH_LONG
                ).show()
            }
        })
    }

    private fun showPassport(passport: OrderPassport) {

        measurementsEdit.setText(passport.measurements ?: "")
        materialsEdit.setText(passport.materials ?: "")
        featuresEdit.setText(passport.features ?: "")
        stageNotesEdit.setText(passport.stageNotes ?: "")

        fittingDate = passport.fittingDate

        fittingDateButton.text =
            fittingDate ?: "Выбрать дату примерки"

        val drawing1 = passport.techDrawings["drawing1"]
        val drawing2 = passport.techDrawings["drawing2"]

        if (!drawing1.isNullOrBlank()) {
            drawing1Text.text = "Первый рисунок"

            Glide.with(this)
                .load(getImageUrl(drawing1))
                .into(drawing1Image)
        }

        if (!drawing2.isNullOrBlank()) {
            drawing2Text.text = "Второй рисунок"

            Glide.with(this)
                .load(getImageUrl(drawing2))
                .into(drawing2Image)
        }
    }

    private fun getImageUrl(path: String): String {
        return if (path.startsWith("http://") || path.startsWith("https://")) {
            path
        } else {
            RetrofitClient.BASE_URL.trimEnd('/') + "/" + path.trimStart('/')
        }
    }

    private fun showDatePicker() {

        val calendar = Calendar.getInstance()

        DatePickerDialog(
            this,
            { _, year, month, day ->
                fittingDate = String.format(
                    "%04d-%02d-%02d",
                    year,
                    month + 1,
                    day
                )

                fittingDateButton.text = fittingDate
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun savePassport() {

        if (isIssued) {
            Toast.makeText(
                this,
                "Выданный заказ нельзя редактировать",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Серверный метод загрузки принимает сразу два рисунка.
        if ((drawing1Uri == null) != (drawing2Uri == null)) {
            Toast.makeText(
                this,
                "Для загрузки рисунков выберите оба изображения",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val token = tokenManager.getValidToken()

        if (token.isNullOrBlank()) {
            Toast.makeText(this, "Необходимо войти", Toast.LENGTH_SHORT).show()
            return
        }

        val passport = OrderPassport(
            orderId = orderId,
            measurements = measurementsEdit.text.toString(),
            fittingDate = fittingDate,
            materials = materialsEdit.text.toString(),
            features = featuresEdit.text.toString(),
            stageNotes = stageNotesEdit.text.toString()
        )

        saveButton.isEnabled = false

        RetrofitClient.cutterApi.savePassport(
            "Bearer $token",
            orderId,
            passport
        ).enqueue(object : Callback<OrderPassport> {

            override fun onResponse(
                call: Call<OrderPassport>,
                response: Response<OrderPassport>
            ) {
                if (response.isSuccessful) {
                    if (drawing1Uri != null && drawing2Uri != null) {
                        uploadDrawings(token)
                    } else {
                        saveButton.isEnabled = true
                        Toast.makeText(
                            this@CutterPassportActivity,
                            "Паспорт заказа сохранён",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    saveButton.isEnabled = true
                    Toast.makeText(
                        this@CutterPassportActivity,
                        "Не удалось сохранить паспорт: ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            override fun onFailure(call: Call<OrderPassport>, t: Throwable) {
                saveButton.isEnabled = true
                Toast.makeText(
                    this@CutterPassportActivity,
                    "Ошибка подключения к серверу",
                    Toast.LENGTH_LONG
                ).show()
            }
        })
    }

    private fun uploadDrawings(token: String) {

        try {
            val file1 = createTempFileFromUri(drawing1Uri!!)
            val file2 = createTempFileFromUri(drawing2Uri!!)

            val requestBody1 = RequestBody.create(
                MediaType.parse("image/*"),
                file1
            )

            val requestBody2 = RequestBody.create(
                MediaType.parse("image/*"),
                file2
            )

            val part1 = MultipartBody.Part.createFormData(
                "drawing1",
                file1.name,
                requestBody1
            )

            val part2 = MultipartBody.Part.createFormData(
                "drawing2",
                file2.name,
                requestBody2
            )

            RetrofitClient.cutterApi.uploadDrawings(
                "Bearer $token",
                orderId,
                part1,
                part2
            ).enqueue(object : Callback<OrderPassport> {

                override fun onResponse(
                    call: Call<OrderPassport>,
                    response: Response<OrderPassport>
                ) {
                    saveButton.isEnabled = true

                    if (response.isSuccessful) {
                        Toast.makeText(
                            this@CutterPassportActivity,
                            "Паспорт и рисунки сохранены",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            this@CutterPassportActivity,
                            "Паспорт сохранён, но рисунки загрузить не удалось: ${response.code()}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(
                    call: Call<OrderPassport>,
                    t: Throwable
                ) {
                    saveButton.isEnabled = true
                    Toast.makeText(
                        this@CutterPassportActivity,
                        "Паспорт сохранён, но произошла ошибка загрузки рисунков",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })

        } catch (e: Exception) {
            saveButton.isEnabled = true
            Toast.makeText(
                this,
                "Не удалось обработать выбранные изображения",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun createTempFileFromUri(uri: Uri): File {

        val extension = when (contentResolver.getType(uri)) {
            "image/png" -> ".png"
            "image/webp" -> ".webp"
            else -> ".jpg"
        }

        val file = File(cacheDir, "drawing_${System.currentTimeMillis()}$extension")

        contentResolver.openInputStream(uri).use { input ->
            if (input == null) {
                throw Exception("Не удалось открыть изображение")
            }

            FileOutputStream(file).use { output ->
                input.copyTo(output)
            }
        }

        return file
    }

    private fun disableEditing() {

        measurementsEdit.isEnabled = false
        materialsEdit.isEnabled = false
        featuresEdit.isEnabled = false
        stageNotesEdit.isEnabled = false

        fittingDateButton.isEnabled = false
        drawing1Button.isEnabled = false
        drawing2Button.isEnabled = false
        saveButton.isEnabled = false

        Toast.makeText(
            this,
            "Заказ уже выдан. Редактирование паспорта недоступно",
            Toast.LENGTH_LONG
        ).show()
    }
}
