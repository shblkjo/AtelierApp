
package ru.mypackege.atelierapp

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import ru.mypackege.atelierapp.data.local.TokenManager
import ru.mypackege.atelierapp.data.model.*
import ru.mypackege.atelierapp.data.remote.RetrofitClient
import java.util.Calendar
/**
 * Экран оформления нового заказа приёмщиком.
 *
 * Загружает справочники, поддерживает переключение между
 * ремонтом и пошивом, предзаполняет данные заявки и создаёт заказ.
 */
class ReceiverOrderFormActivity : AppCompatActivity() {

    private lateinit var token: String

    private lateinit var customerSpinner: Spinner
    private lateinit var cutterSpinner: Spinner
    private lateinit var itemTypeSpinner: Spinner
    private lateinit var catalogSpinner: Spinner
    private lateinit var serviceSpinner: Spinner

    private lateinit var repairRadioButton: RadioButton
    private lateinit var tailoringRadioButton: RadioButton
    private lateinit var orderTypeRadioGroup: RadioGroup

    private lateinit var repairLayout: View
    private lateinit var tailoringLayout: View

    private lateinit var initialPriceEditText: EditText
    private lateinit var materialsCostEditText: EditText
    private lateinit var workCostEditText: EditText
    private lateinit var readyDateEditText: EditText
    private lateinit var notesEditText: EditText
    private lateinit var saveOrderButton: Button

    private var clients = listOf<ReceiverUserOption>()
    private var cutters = listOf<ReceiverUserOption>()
    private var itemTypes = listOf<ItemType>()
    private var catalogItems = listOf<CatalogItem>()
    private var services = listOf<Service>()

    private var currentRequest: ReceiverRequest? = null
    private var requestId: Long? = null

    private var clientsLoaded = false
    private var cuttersLoaded = false
    private var typesLoaded = false
    private var catalogLoaded = false
    private var servicesLoaded = false

    private var requestApplied = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_receiver_order_form)

        token = TokenManager(this).getValidToken() ?: run {
            Toast.makeText(this, "Необходимо войти в систему", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        requestId = intent.getLongExtra("requestId", -1L)
            .takeIf { it != -1L }

        initializeViews()
        setupDatePicker()
        setupOrderTypeSelection()

        loadData()
    }

    private fun initializeViews() {
        customerSpinner = findViewById(R.id.customerSpinner)
        cutterSpinner = findViewById(R.id.cutterSpinner)
        itemTypeSpinner = findViewById(R.id.itemTypeSpinner)
        catalogSpinner = findViewById(R.id.orderCatalogSpinner)
        serviceSpinner = findViewById(R.id.serviceSpinner)

        repairRadioButton = findViewById(R.id.repairRadioButton)
        tailoringRadioButton = findViewById(R.id.tailoringRadioButton)
        orderTypeRadioGroup = findViewById(R.id.orderTypeRadioGroup)

        repairLayout = findViewById(R.id.repairLayout)
        tailoringLayout = findViewById(R.id.tailoringLayout)

        initialPriceEditText = findViewById(R.id.orderInitialPriceEditText)
        materialsCostEditText = findViewById(R.id.orderMaterialsCostEditText)
        workCostEditText = findViewById(R.id.orderWorkCostEditText)
        readyDateEditText = findViewById(R.id.orderReadyDateEditText)
        notesEditText = findViewById(R.id.orderNotesEditText)
        saveOrderButton = findViewById(R.id.saveOrderButton)

        saveOrderButton.setOnClickListener {
            createOrder()
        }
    }

    private fun setupDatePicker() {
        readyDateEditText.setOnClickListener {
            val calendar = Calendar.getInstance()

            DatePickerDialog(
                this,
                { _, year, month, day ->
                    val date = String.format(
                        "%04d-%02d-%02d",
                        year,
                        month + 1,
                        day
                    )
                    readyDateEditText.setText(date)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun setupOrderTypeSelection() {
        repairRadioButton.isChecked = true
        showRepairFields()

        orderTypeRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.repairRadioButton) {
                showRepairFields()
                updatePriceFromSelection()
            } else if (checkedId == R.id.tailoringRadioButton) {
                showTailoringFields()
                updatePriceFromSelection()
            }
        }
    }

    private fun showRepairFields() {
        repairLayout.visibility = View.VISIBLE
        tailoringLayout.visibility = View.GONE
    }

    private fun showTailoringFields() {
        repairLayout.visibility = View.GONE
        tailoringLayout.visibility = View.VISIBLE
    }

    private fun loadData() {
        loadClients()
        loadCutters()
        loadItemTypes()
        loadCatalog()
        loadServices()

        requestId?.let {
            loadRequest(it)
        }
    }

    private fun loadClients() {
        RetrofitClient.receiverApi.getClients(bearerToken())
            .enqueue(object : Callback<List<ReceiverUserOption>> {
                override fun onResponse(
                    call: Call<List<ReceiverUserOption>>,
                    response: Response<List<ReceiverUserOption>>
                ) {
                    if (response.isSuccessful) {
                        clients = response.body() ?: emptyList()
                        setSpinner(customerSpinner, clients)
                        clientsLoaded = true
                        tryApplyRequest()
                    } else {
                        showError("Не удалось загрузить клиентов")
                    }
                }

                override fun onFailure(
                    call: Call<List<ReceiverUserOption>>,
                    t: Throwable
                ) {
                    showError("Ошибка загрузки клиентов")
                }
            })
    }

    private fun loadCutters() {
        RetrofitClient.receiverApi.getCutters(bearerToken())
            .enqueue(object : Callback<List<ReceiverUserOption>> {
                override fun onResponse(
                    call: Call<List<ReceiverUserOption>>,
                    response: Response<List<ReceiverUserOption>>
                ) {
                    if (response.isSuccessful) {
                        cutters = response.body() ?: emptyList()
                        setSpinner(cutterSpinner, cutters)
                        cuttersLoaded = true
                        tryApplyRequest()
                    } else {
                        showError("Не удалось загрузить закройщиков")
                    }
                }

                override fun onFailure(
                    call: Call<List<ReceiverUserOption>>,
                    t: Throwable
                ) {
                    showError("Ошибка загрузки закройщиков")
                }
            })
    }

    private fun loadItemTypes() {
        RetrofitClient.receiverApi.getItemTypes(bearerToken())
            .enqueue(object : Callback<List<ItemType>> {

                override fun onResponse(
                    call: Call<List<ItemType>>,
                    response: Response<List<ItemType>>
                ) {
                    if (response.isSuccessful) {
                        itemTypes = response.body() ?: emptyList()

                        setStringSpinner(
                            itemTypeSpinner,
                            itemTypes.map { it.name }
                        )

                        typesLoaded = true
                        tryApplyRequest()

                    } else {
                        val error = response.errorBody()?.string()

                        showError(
                            "Ошибка типов изделий"
                        )
                    }
                }

                override fun onFailure(
                    call: Call<List<ItemType>>,
                    t: Throwable
                ) {
                    showError(
                        "Ошибка подключения при загрузке типов"
                    )
                }
            })
    }

    private fun loadCatalog() {
        RetrofitClient.receiverApi.getCatalog(bearerToken())
            .enqueue(object : Callback<List<CatalogItem>> {
                override fun onResponse(
                    call: Call<List<CatalogItem>>,
                    response: Response<List<CatalogItem>>
                ) {
                    if (response.isSuccessful) {
                        catalogItems = (response.body() ?: emptyList())
                            .filter { !it.isArchived }

                        updateCatalogSpinner()

                        catalogLoaded = true
                        tryApplyRequest()
                    } else {
                        showError("Не удалось загрузить каталог")
                    }
                }

                override fun onFailure(call: Call<List<CatalogItem>>, t: Throwable) {
                    showError("Ошибка загрузки каталога")
                }
            })
    }

    private fun loadServices() {
        RetrofitClient.receiverApi.getServices(bearerToken())
            .enqueue(object : Callback<List<Service>> {
                override fun onResponse(
                    call: Call<List<Service>>,
                    response: Response<List<Service>>
                ) {
                    if (response.isSuccessful) {
                        services = (response.body() ?: emptyList())
                            .filter { it.isActive }

                        val names = services.map {
                            "${it.name} — ${it.price}"
                        }

                        setStringSpinner(serviceSpinner, names)

                        servicesLoaded = true
                        tryApplyRequest()
                    } else {
                        showError("Не удалось загрузить услуги")
                    }
                }
                override fun onFailure(call: Call<List<Service>>, t: Throwable) {
                    showError("Ошибка загрузки услуг")
                }
            })
    }

    private fun updateCatalogSpinner() {
        val selectedTypeId = itemTypes.getOrNull(
            itemTypeSpinner.selectedItemPosition
        )?.id

        val filtered = if (selectedTypeId == null) {
            catalogItems
        } else {
            catalogItems.filter { it.itemTypeId == selectedTypeId }
        }

        val names = filtered.map {
            "${it.title} — ${it.basePrice}"
        }

        setStringSpinner(catalogSpinner, names)

        itemTypeSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    updateCatalogSpinner()
                    updatePriceFromSelection()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
    }

    private fun getFilteredCatalog(): List<CatalogItem> {
        val selectedTypeId = itemTypes.getOrNull(
            itemTypeSpinner.selectedItemPosition
        )?.id

        return if (selectedTypeId == null) {
            catalogItems
        } else {
            catalogItems.filter { it.itemTypeId == selectedTypeId }
        }
    }

    private fun tryApplyRequest() {
        val request = currentRequest ?: return

        if (requestApplied) return

        if (!clientsLoaded || !cuttersLoaded ||
            !typesLoaded || !catalogLoaded || !servicesLoaded
        ) {
            return
        }

        requestApplied = true

        val customerPosition = clients.indexOfFirst {
            it.id == request.customerId
        }

        if (customerPosition >= 0) {
            customerSpinner.setSelection(customerPosition)
            customerSpinner.isEnabled = false
        } else {
            showError("Клиент из заявки не найден")
        }

        val serviceId = request.serviceId
        val catalogItemId = request.catalogItemId

        when {
            serviceId != null -> {
                repairRadioButton.isChecked = true
                showRepairFields()

                val position = services.indexOfFirst {
                    it.id == serviceId
                }

                if (position >= 0) {
                    serviceSpinner.setSelection(position)
                } else {
                    showError("Услуга из заявки не найдена или неактивна")
                }
            }

            catalogItemId != null -> {
                tailoringRadioButton.isChecked = true
                showTailoringFields()

                val item = catalogItems.find {
                    it.id == catalogItemId
                }

                if (item != null) {
                    val typePosition = itemTypes.indexOfFirst {
                        it.id == item.itemTypeId
                    }

                    if (typePosition >= 0) {
                        itemTypeSpinner.setSelection(typePosition)
                    }

                    val filtered = catalogItems.filter {
                        it.itemTypeId == item.itemTypeId
                    }

                    val itemPosition = filtered.indexOfFirst {
                        it.id == catalogItemId
                    }

                    if (itemPosition >= 0) {
                        catalogSpinner.setSelection(itemPosition)
                    }
                } else {
                    showError("Модель из заявки не найдена")
                }
            }

            else -> {
                showError("В заявке не указана услуга или модель")
            }
        }

        initialPriceEditText.setText(
            request.estimatedPrice?.toString() ?: ""
        )

        notesEditText.setText(request.wishes ?: "")
    }

    private fun loadRequest(id: Long) {
        RetrofitClient.receiverApi.getRequest(bearerToken(), id)
            .enqueue(object : Callback<ReceiverRequest> {

                override fun onResponse(
                    call: Call<ReceiverRequest>,
                    response: Response<ReceiverRequest>
                ) {
                    if (response.isSuccessful) {
                        currentRequest = response.body()
                        tryApplyRequest()
                    } else {
                        showError("Не удалось загрузить заявку")
                    }
                }

                override fun onFailure(
                    call: Call<ReceiverRequest>,
                    t: Throwable
                ) {
                    showError("Ошибка загрузки заявки: ${t.message}")
                }
            })
    }

    private fun updatePriceFromSelection() {
        if (currentRequest != null) return

        val price = if (repairRadioButton.isChecked) {
            services.getOrNull(serviceSpinner.selectedItemPosition)?.price
        } else {
            getFilteredCatalog()
                .getOrNull(catalogSpinner.selectedItemPosition)
                ?.basePrice
        }

        if (price != null) {
            initialPriceEditText.setText(price.toString())
        }
    }

    private fun createOrder() {
        val customer = clients.getOrNull(customerSpinner.selectedItemPosition)
        val cutter = cutters.getOrNull(cutterSpinner.selectedItemPosition)

        if (customer == null) {
            showError("Выберите клиента")
            return
        }

        if (cutter == null) {
            showError("Выберите закройщика")
            return
        }

        val serviceId: Long?
        val catalogItemId: Long?
        val itemTypeId: Long?

        if (repairRadioButton.isChecked) {
            val service = services.getOrNull(serviceSpinner.selectedItemPosition)

            if (service == null) {
                showError("Выберите услугу ремонта")
                return
            }

            serviceId = service.id
            catalogItemId = null
            itemTypeId = null

        } else {
            val itemType = itemTypes.getOrNull(itemTypeSpinner.selectedItemPosition)
            val catalogItem = getFilteredCatalog()
                .getOrNull(catalogSpinner.selectedItemPosition)

            if (itemType == null || catalogItem == null) {
                showError("Выберите тип изделия и модель")
                return
            }

            serviceId = null
            catalogItemId = catalogItem.id
            itemTypeId = itemType.id
        }

        val initialPrice = parsePrice(initialPriceEditText.text.toString())
        val materialsCost = parsePrice(materialsCostEditText.text.toString())
        val workCost = parsePrice(workCostEditText.text.toString())

        if (initialPrice == null || initialPrice < 0) {
            showError("Укажите корректную начальную стоимость")
            return
        }

        if (materialsCost == null || materialsCost < 0) {
            showError("Укажите корректную стоимость материалов")
            return
        }

        if (workCost == null || workCost < 0) {
            showError("Укажите корректную стоимость работы")
            return
        }

        val order = ReceiverOrderCreate(
            requestId = requestId,
            customerId = customer.id,
            cutterId = cutter.id,
            serviceId = serviceId,
            catalogItemId = catalogItemId,
            itemTypeId = itemTypeId,
            readyDate = readyDateEditText.text.toString().ifBlank { null },
            initialPrice = initialPrice,
            materialsCost = materialsCost,
            workCost = workCost,
            notes = notesEditText.text.toString().ifBlank { null }
        )

        saveOrderButton.isEnabled = false

        RetrofitClient.receiverApi.createOrder(bearerToken(), order)
            .enqueue(object : Callback<okhttp3.ResponseBody> {

                override fun onResponse(
                    call: Call<okhttp3.ResponseBody>,
                    response: Response<okhttp3.ResponseBody>
                ) {
                    saveOrderButton.isEnabled = true

                    if (response.isSuccessful) {
                        Toast.makeText(
                            this@ReceiverOrderFormActivity,
                            "Заказ успешно оформлен",
                            Toast.LENGTH_LONG
                        ).show()

                        finish()
                    } else {
                        showError(
                            "Не удалось создать заказ: ${response.code()}"
                        )
                    }
                }

                override fun onFailure(
                    call: Call<okhttp3.ResponseBody>,
                    t: Throwable
                ) {
                    saveOrderButton.isEnabled = true
                    showError("Ошибка создания заказа: ${t.message}")
                }
            })
    }

    fun parsePrice(value: String): Double? {
        if (value.isBlank()) return 0.0
        return value.replace(",", ".").toDoubleOrNull()
    }

    private fun setSpinner(
        spinner: Spinner,
        values: List<ReceiverUserOption>
    ) {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            values
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinner.adapter = adapter
    }

    private fun setStringSpinner(
        spinner: Spinner,
        values: List<String>
    ) {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            values
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinner.adapter = adapter
    }

    private fun bearerToken(): String = "Bearer $token"

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
