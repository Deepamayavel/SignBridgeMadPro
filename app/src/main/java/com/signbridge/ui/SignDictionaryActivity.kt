package com.signbridge.ui

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.signbridge.R
import com.signbridge.databinding.ActivitySignDictionaryBinding
import com.signbridge.databinding.ItemAlphabetBinding

class SignDictionaryActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignDictionaryBinding
    private lateinit var alphabetAdapter: AlphabetAdapter
    private lateinit var numberAdapter: AlphabetAdapter
    private val alphabetList = mutableListOf<AlphabetItem>()
    private val numberList = mutableListOf<AlphabetItem>()
    private var isShowingAll = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignDictionaryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupData(showAll = false)
        setupRecyclerView()
        setupSearch()
        setupBottomNav()
        setupListeners()
        
        binding.btnBack.setOnClickListener { finish() }
    }

    private fun setupData(showAll: Boolean) {
        // Alphabets
        alphabetList.clear()
        val range = if (showAll) 'A'..'Z' else 'A'..'J'
        for (char in range) {
            val resName = "sign_${char.lowercaseChar()}"
            val resId = resources.getIdentifier(resName, "drawable", packageName)
            alphabetList.add(AlphabetItem(char.toString(), resId))
        }
        if (::alphabetAdapter.isInitialized) {
            alphabetAdapter.updateList(alphabetList)
        }

        // Numbers 0-9
        numberList.clear()
        for (i in 0..9) {
            val resName = "sign_$i"
            val resId = resources.getIdentifier(resName, "drawable", packageName)
            numberList.add(AlphabetItem(i.toString(), resId))
        }
        if (::numberAdapter.isInitialized) {
            numberAdapter.updateList(numberList)
        }
    }

    private fun setupRecyclerView() {
        // Alphabets RV
        alphabetAdapter = AlphabetAdapter(alphabetList) { item ->
            showSignPopup(item.letter, item.imageResId)
        }
        binding.rvAlphabets.layoutManager = GridLayoutManager(this, 5)
        binding.rvAlphabets.adapter = alphabetAdapter

        // Numbers RV
        numberAdapter = AlphabetAdapter(numberList) { item ->
            showSignPopup("Number ${item.letter}", item.imageResId)
        }
        binding.rvNumbers.layoutManager = GridLayoutManager(this, 5)
        binding.rvNumbers.adapter = numberAdapter
    }

    private fun showSignPopup(title: String, resId: Int) {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.dialog_sign_preview)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val ivSign = dialog.findViewById<ImageView>(R.id.iv_popup_sign)
        val tvTitle = dialog.findViewById<TextView>(R.id.tv_popup_title)
        val btnClose = dialog.findViewById<Button>(R.id.btn_close_popup)

        tvTitle.text = title
        if (resId != 0) {
            ivSign.setImageResource(resId)
        } else {
            ivSign.setImageResource(R.drawable.ic_hand_logo)
        }

        btnClose.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filter(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filter(query: String) {
        val filteredAlphabets = alphabetList.filter { 
            it.letter.contains(query, ignoreCase = true) 
        }
        alphabetAdapter.updateList(filteredAlphabets)

        val filteredNumbers = numberList.filter {
            it.letter.contains(query, ignoreCase = true)
        }
        numberAdapter.updateList(filteredNumbers)
    }

    private fun setupListeners() {
        binding.tvViewAll.setOnClickListener {
            if (!isShowingAll) {
                setupData(showAll = true)
                binding.tvViewAll.text = "Show less"
                isShowingAll = true
            } else {
                setupData(showAll = false)
                binding.tvViewAll.text = "View all 26 letters →"
                isShowingAll = false
            }
        }

        // Phrase Chip Listeners
        binding.chipThankyou.setOnClickListener { 
            showSignPopup("Thank You", resources.getIdentifier("sign_thankyou", "drawable", packageName)) 
        }
        binding.chipPlease.setOnClickListener { 
            showSignPopup("Please", resources.getIdentifier("sign_please", "drawable", packageName)) 
        }
        binding.chipSorry.setOnClickListener { 
            showSignPopup("Sorry", resources.getIdentifier("sign_sorry", "drawable", packageName)) // Placeholder
        }
        binding.chipHello.setOnClickListener {
            showSignPopup("Hello", resources.getIdentifier("sign_hello", "drawable", packageName)) // Placeholder
        }
        
        binding.btnFilter.setOnClickListener {
            Toast.makeText(this, "Filter clicked", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupBottomNav() {
        binding.bottomNav.selectedItemId = R.id.nav_dictionary
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    finish()
                    true
                }
                R.id.nav_dictionary -> true
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    data class AlphabetItem(val letter: String, val imageResId: Int)

    class AlphabetAdapter(
        private var items: List<AlphabetItem>,
        private val onItemClick: (AlphabetItem) -> Unit
    ) : RecyclerView.Adapter<AlphabetAdapter.ViewHolder>() {

        class ViewHolder(val binding: ItemAlphabetBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemAlphabetBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.binding.tvLetter.text = item.letter
            if (item.imageResId != 0) {
                holder.binding.ivSign.setImageResource(item.imageResId)
            } else {
                holder.binding.ivSign.setImageResource(R.drawable.ic_hand_logo)
            }
            
            holder.itemView.setOnClickListener { onItemClick(item) }
        }

        override fun getItemCount() = items.size

        fun updateList(newList: List<AlphabetItem>) {
            items = newList
            notifyDataSetChanged()
        }
    }
}
