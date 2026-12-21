package com.binga.bingatv

import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.widget.GridLayout
import android.widget.HorizontalScrollView
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isNotEmpty
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var settingsButton: ImageButton
    private lateinit var wifiIcon: ImageView
    private lateinit var mainDockContainer: LinearLayout
    private lateinit var svMainDock: HorizontalScrollView
    private lateinit var llMainDock: LinearLayout
    private lateinit var ivWeatherIcon: ImageView
    private lateinit var tvTemperature: TextView
    private lateinit var tvWeatherCondition: TextView
    private lateinit var tvWeatherLocation: TextView
    private lateinit var tvWeatherDetails: TextView
    private lateinit var tvCalendarMonth: TextView
    private lateinit var gridCalendarDays: GridLayout

    private lateinit var weatherFetcher: WeatherFetcher
    private var discoveredApps: List<ResolveInfo> = emptyList()
    private var lastFocusedDockIndex = 0

    private val favouriteKeywords = listOf(
        "youtube",
        "netflix",
        "spotify",
        "streamflix",
        "youcine",
        "playfy"
    )

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        weatherFetcher = WeatherFetcher(this)

        settingsButton = findViewById(R.id.settingsButton)
        wifiIcon = findViewById(R.id.wifiIcon)
        mainDockContainer = findViewById(R.id.mainDockContainer)
        svMainDock = findViewById(R.id.svMainDock)
        llMainDock = findViewById(R.id.llMainDock)
        ivWeatherIcon = findViewById(R.id.ivWeatherIcon)
        tvTemperature = findViewById(R.id.tvTemperature)
        tvWeatherCondition = findViewById(R.id.tvWeatherCondition)
        tvWeatherLocation = findViewById(R.id.tvWeatherLocation)
        tvWeatherDetails = findViewById(R.id.tvWeatherDetails)
        tvCalendarMonth = findViewById(R.id.tvCalendarMonth)
        gridCalendarDays = findViewById(R.id.gridCalendarDays)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupSettingsButton()
        updateWifiStatus()
        updateWeatherInfo(force = true)
        setupCalendarWidget()
        setupBackNavigation()

        discoverApps()
        populateMainDock()

        // Ensure the first application tile is focused when the launcher opens.
        llMainDock.post {
            if (llMainDock.isNotEmpty()) {
                llMainDock.getChildAt(0).requestFocus()
            } else {
                settingsButton.requestFocus()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updateWeatherInfo(force = false)
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun setupSettingsButton() {
        settingsButton.setOnClickListener {
            try {
                startActivity(Intent(Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
            } catch (_: Exception) {
            }
        }

        settingsButton.setOnFocusChangeListener { v, hasFocus ->
            if (hasFocus) {
                v.animate().scaleX(1.30f).scaleY(1.30f).setDuration(150).start()
            } else {
                v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(150).start()
            }
        }

        settingsButton.setOnKeyListener { _, keyCode, event ->
            if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
            if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                if (llMainDock.isNotEmpty()) {
                    val targetIndex = lastFocusedDockIndex.coerceIn(0, llMainDock.childCount - 1)
                    llMainDock.getChildAt(targetIndex)?.requestFocus()
                    true
                } else false
            } else false
        }
    }

    private fun setupCalendarWidget() {
        val calendar = Calendar.getInstance()
        val currentDay = calendar.get(Calendar.DAY_OF_MONTH)

        val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        tvCalendarMonth.text = monthFormat.format(calendar.time).uppercase()

        gridCalendarDays.removeAllViews()

        val calCopy = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
        }

        val firstDayOfWeek = calCopy.get(Calendar.DAY_OF_WEEK)
        val daysInMonth = calCopy.getActualMaximum(Calendar.DAY_OF_MONTH)
        val offset = firstDayOfWeek - 1
        val totalCells = offset + daysInMonth

        val font = try {
            Typeface.create("google-sans", Typeface.NORMAL)
        } catch (_: Exception) {
            try {
                ResourcesCompat.getFont(this, R.font.google_sans) ?: Typeface.DEFAULT
            } catch (_: Exception) {
                Typeface.DEFAULT
            }
        }

        for (cell in 0 until totalCells) {
            val dayNum = cell - offset + 1

            val dayTextView = TextView(this).apply {
                gravity = Gravity.CENTER
                textSize = 10f
                typeface = font
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = dp(18)
                    columnSpec = GridLayout.spec(cell % 7, 1f)
                    rowSpec = GridLayout.spec(cell / 7)
                }
            }

            if (dayNum > 0) {
                dayTextView.text = dayNum.toString()
                if (dayNum == currentDay) {
                    dayTextView.setBackgroundResource(R.drawable.bg_calendar_today)
                    dayTextView.setTextColor(Color.parseColor("#0B0F19"))
                    dayTextView.typeface = Typeface.create(font, Typeface.BOLD)
                } else {
                    dayTextView.setTextColor(Color.parseColor("#D0FFFFFF"))
                }
            } else {
                dayTextView.text = ""
            }

            gridCalendarDays.addView(dayTextView)
        }
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val currentFocusedView = currentFocus
                if (currentFocusedView != null && isChildOf(currentFocusedView, llMainDock)) {
                    // Already inside main dock; do not exit the launcher.
                    return
                }
                // Return focus to main dock if focused elsewhere.
                if (llMainDock.isNotEmpty()) {
                    val targetIndex = lastFocusedDockIndex.coerceIn(0, llMainDock.childCount - 1)
                    llMainDock.getChildAt(targetIndex)?.requestFocus()
                }
            }
        })
    }

    private fun isChildOf(view: View, parent: LinearLayout): Boolean {
        var current: View? = view
        while (current != null) {
            if (current === parent) return true
            current = current.parent as? View
        }
        return false
    }

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onStart() {
        super.onStart()
        try {
            val connectivityManager =
                getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
            connectivityManager.registerDefaultNetworkCallback(networkCallback)
        } catch (_: Exception) {
        }
    }

    override fun onStop() {
        super.onStop()
        try {
            val connectivityManager =
                getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
            connectivityManager.unregisterNetworkCallback(networkCallback)
        } catch (_: Exception) {
        }
    }

    private fun updateWifiStatus() {
        try {
            val connectivityManager =
                getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = connectivityManager.activeNetwork
            val capabilities = connectivityManager.getNetworkCapabilities(network)

            val isWifiConnected = capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
            val hasInternet = capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true

            when {
                !isWifiConnected -> {
                    wifiIcon.setImageResource(R.drawable.ic_wifi)
                    wifiIcon.alpha = 0.35f
                    wifiIcon.contentDescription = getString(R.string.wi_fi_status)
                }
                !hasInternet -> {
                    wifiIcon.setImageResource(R.drawable.ic_wifi_alert)
                    wifiIcon.alpha = 1.0f
                    wifiIcon.contentDescription = getString(R.string.wi_fi_status)
                }
                else -> {
                    wifiIcon.setImageResource(R.drawable.ic_wifi)
                    wifiIcon.alpha = 1.0f
                    wifiIcon.contentDescription = getString(R.string.wi_fi_status)
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun updateWeatherInfo(force: Boolean = false) {
        weatherFetcher.fetchWeather(force = force) { data ->
            if (data != null) {
                tvTemperature.text = data.temperature
                tvWeatherCondition.text = data.condition
                tvWeatherLocation.text = data.locationName
                tvWeatherDetails.text = data.details
                ivWeatherIcon.setImageResource(data.iconResId)
            }
        }
    }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            runOnUiThread {
                updateWifiStatus()
                updateWeatherInfo(force = true)
            }
        }

        override fun onLost(network: Network) {
            runOnUiThread { updateWifiStatus() }
        }

        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities
        ) {
            runOnUiThread { updateWifiStatus() }
        }
    }

    @RequiresApi(Build.VERSION_CODES.N)
    private fun discoverApps() {
        val pm = packageManager

        val tvIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        }
        val regularIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val tvApps = pm.queryIntentActivities(tvIntent, 0)
        val regularApps = pm.queryIntentActivities(regularIntent, 0)

        val appsMap = LinkedHashMap<String, ResolveInfo>()

        // Prioritize TV Leanback launcher intents first
        tvApps.forEach { app ->
            if (app.activityInfo.packageName != packageName) {
                appsMap[app.activityInfo.packageName] = app
            }
        }
        regularApps.forEach { app ->
            if (app.activityInfo.packageName != packageName) {
                appsMap.putIfAbsent(app.activityInfo.packageName, app)
            }
        }

        discoveredApps = appsMap.values.sortedBy {
            it.loadLabel(pm).toString().lowercase()
        }
    }

    private fun populateMainDock() {
        llMainDock.removeAllViews()

        val pm = packageManager

        // Separate favorite apps matching keywords
        val favouriteMatchedApps = discoveredApps.filter { app ->
            val label = app.loadLabel(pm).toString().lowercase()
            val pkg = app.activityInfo.packageName.lowercase()
            favouriteKeywords.any { label.contains(it) || pkg.contains(it) }
        }.sortedBy { app ->
            val label = app.loadLabel(pm).toString().lowercase()
            val pkg = app.activityInfo.packageName.lowercase()
            favouriteKeywords.indexOfFirst { label.contains(it) || pkg.contains(it) }
        }.toMutableList()

        // Combine favorites first, followed by remaining installed apps
        val remainingApps = discoveredApps.filterNot { favouriteMatchedApps.contains(it) }
        val orderedApps = favouriteMatchedApps + remainingApps

        orderedApps.forEachIndexed { index, app ->
            val tile = createTileView(app, index = index)
            val params = LinearLayout.LayoutParams(
                dp(128),
                dp(112)
            ).apply {
                if (index < orderedApps.size - 1) {
                    marginEnd = dp(14)
                }
            }
            llMainDock.addView(tile, params)
        }
    }

    private fun createTileView(app: ResolveInfo, index: Int): View {
        val pm = packageManager
        val packageName = app.activityInfo.packageName
        val labelName = app.loadLabel(pm).toString()

        val tile = LayoutInflater.from(this).inflate(R.layout.item_app, llMainDock, false)
        val iconView = tile.findViewById<ImageView>(R.id.appKeylineIcon)
        val nameView = tile.findViewById<TextView>(R.id.tvAppName)

        iconView.setImageDrawable(app.loadIcon(pm))
        nameView.text = labelName
        tile.contentDescription = labelName

        tile.setOnClickListener {
            try {
                val launchIntent = pm.getLeanbackLaunchIntentForPackage(packageName)
                    ?: pm.getLaunchIntentForPackage(packageName)
                if (launchIntent != null) {
                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(launchIntent)
                }
            } catch (_: Exception) {
            }
        }

        tile.setOnFocusChangeListener { v, hasFocus ->
            if (hasFocus) {
                v.animate().scaleX(1.10f).scaleY(1.10f).setDuration(150).start()
                v.elevation = dp(8).toFloat()

                lastFocusedDockIndex = index
                svMainDock.post {
                    val scrollX = v.left - (svMainDock.width - v.width) / 2
                    svMainDock.smoothScrollTo(scrollX.coerceAtLeast(0), 0)
                }
            } else {
                v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(150).start()
                v.elevation = dp(2).toFloat()
            }
        }

        tile.setOnKeyListener { _, keyCode, event ->
            if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false

            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_UP -> {
                    settingsButton.requestFocus()
                    true
                }
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    // Pushed down to bottom; consume or stay in dock
                    true
                }
                else -> false
            }
        }

        return tile
    }
}
