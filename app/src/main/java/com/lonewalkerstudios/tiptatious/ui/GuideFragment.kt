package com.lonewalkerstudios.tiptatious.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.lonewalkerstudios.tiptatious.BuildConfig
import com.lonewalkerstudios.tiptatious.MainActivity
import com.lonewalkerstudios.tiptatious.R
import com.lonewalkerstudios.tiptatious.TipViewModel
import com.lonewalkerstudios.tiptatious.data.CountryTip
import com.lonewalkerstudios.tiptatious.data.CountryTips

/** Searchable list of average tipping customs; tapping a country applies it to the calculator. */
class GuideFragment : Fragment(R.layout.fragment_guide) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val viewModel = ViewModelProvider(requireActivity())[TipViewModel::class.java]
        val adapter = CountryAdapter { country ->
            viewModel.selectCountry(country)
            (activity as? MainActivity)?.selectTab(R.id.nav_tip)
        }

        view.findViewById<RecyclerView>(R.id.countryList).apply {
            layoutManager = LinearLayoutManager(requireContext())
            this.adapter = adapter
        }
        view.findViewById<EditText>(R.id.searchEdit).afterTextChanged { query ->
            val q = query.trim()
            adapter.submit(
                CountryTips.all.filter {
                    it.name.contains(q, ignoreCase = true) || it.currency.contains(q, ignoreCase = true)
                }
            )
        }
        adapter.submit(CountryTips.all)

        view.findViewById<TextView>(R.id.versionLabel).text =
            getString(R.string.version_format, BuildConfig.VERSION_NAME)
    }

    private class CountryAdapter(
        private val onClick: (CountryTip) -> Unit,
    ) : RecyclerView.Adapter<CountryAdapter.Holder>() {

        private var items: List<CountryTip> = emptyList()

        @android.annotation.SuppressLint("NotifyDataSetChanged")
        fun submit(list: List<CountryTip>) {
            items = list
            notifyDataSetChanged()
        }

        class Holder(view: View) : RecyclerView.ViewHolder(view) {
            val name: TextView = view.findViewById(R.id.countryName)
            val percent: TextView = view.findViewById(R.id.countryPercent)
            val detail: TextView = view.findViewById(R.id.countryDetail)
            val notes: TextView = view.findViewById(R.id.countryNotes)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(
            LayoutInflater.from(parent.context).inflate(R.layout.item_country_tip, parent, false)
        )

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val item = items[position]
            val context = holder.itemView.context
            holder.name.text = item.label
            holder.percent.text = context.getString(R.string.percent_format, item.typicalPercent)
            holder.detail.text = context.getString(R.string.country_detail, item.range, item.currency)
            holder.notes.text = item.notes
            holder.itemView.setOnClickListener { onClick(item) }
        }

        override fun getItemCount() = items.size
    }
}
