package com.example.lab14mvvm.ui

import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.lab14mvvm.Lab14App
import com.example.lab14mvvm.R
import kotlinx.coroutines.launch
import java.util.Locale

class MeasurementFragment : Fragment() {
    private val vm: MeasurementViewModel by viewModels {
        viewModelFactory { initializer { MeasurementViewModel((requireActivity().application as Lab14App).repo) } }
    }
    private lateinit var field: EditText
    private lateinit var list: LinearLayout
    private lateinit var stats: TextView
    private lateinit var weak: CheckBox
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        val ctx = requireContext()
        val root = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL; setPadding(4, 8, 4, 0) }
        root.addView(TextView(ctx).apply { text = "Журнал RSSI (дБм)"; textSize = 20f })
        field = EditText(ctx).apply { id = R.id.measurement_input; hint = "Например, -67"; inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_SIGNED or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL }
        root.addView(field)
        root.addView(Button(ctx).apply { id = R.id.measurement_add; text = "Добавить"; setOnClickListener { vm.onAdd(field.text.toString()); field.text.clear() } })
        weak = CheckBox(ctx).apply { text = "Только слабый сигнал (< -80 дБм)"; setOnCheckedChangeListener { _, v -> vm.onFilter(v) } }
        root.addView(weak)
        stats = TextView(ctx).apply { id = R.id.measurement_stats; textSize = 15f }
        root.addView(stats)
        val scroll = ScrollView(ctx)
        list = LinearLayout(ctx).apply { id = R.id.measurement_list; orientation = LinearLayout.VERTICAL }
        scroll.addView(list); root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        return root
    }
    override fun onViewCreated(view: View, state: Bundle?) {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.state.collect { s ->
                    val fmt: (Double?) -> String = { it?.let { v -> String.format(Locale.US, "%.2f", v) } ?: "—" }
                    stats.text = "n=${s.statistics.count}, min=${fmt(s.statistics.minimum)}, avg=${fmt(s.statistics.average)}, max=${fmt(s.statistics.maximum)}" +
                        (if (s.loading) "  Загрузка..." else "") + (s.error?.let { "  Ошибка: $it" } ?: "")
                    list.removeAllViews()
                    s.visible.forEach { item ->
                        val b = Button(requireContext()).apply {
                            text = "${item.dbm} дБм  •  удалить"
                            setOnClickListener { vm.onDelete(item) }
                            if (item.dbm < DEFAULT_THRESHOLD) setTextColor(android.graphics.Color.RED)
                        }
                        list.addView(b)
                    }
                }
            }
        }
    }
}
