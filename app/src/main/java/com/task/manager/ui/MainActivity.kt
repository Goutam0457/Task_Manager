package com.task.manager.ui

import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import android.widget.Toast
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.RecyclerView
import com.task.manager.data.Task
import com.task.manager.databinding.ActivityMainBinding
import com.task.manager.viewModel.TaskViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val taskViewModel: TaskViewModel by viewModels()
    private lateinit var taskAdapter: TaskAdapter
    private var lastClickTime = 0L
    private val CLICK_DEBOUNCE_DELAY = 500L
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupFab()
        setupSearchBar()
        observeTasks()
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            onItemClick = { task ->
                if (!isClickAllowed()) return@TaskAdapter

                hideKeyboardAndClearFocus()
                AddEditTaskBottomSheet.newInstance(task.id)
                    .show(supportFragmentManager, "EditTaskDialog")
            },
            onDeleteClick = { task ->
                if (!isClickAllowed()) return@TaskAdapter

                hideKeyboardAndClearFocus()
                showDeleteConfirmation(task)
            }
        )

        binding.rvTasks.adapter = taskAdapter

        taskAdapter.registerAdapterDataObserver(object : RecyclerView.AdapterDataObserver() {
            override fun onItemRangeInserted(positionStart: Int, itemCount: Int) {
                if (positionStart == 0) {
                    binding.rvTasks.post {
                        binding.rvTasks.scrollToPosition(0)
                    }
                }
            }
        })

    }


    private fun setupFab() {
        binding.fabAddTask.setOnClickListener {
            hideKeyboardAndClearFocus()
            AddEditTaskBottomSheet.newInstance()
                .show(supportFragmentManager, "AddTaskDialog")
        }
    }

    private fun setupSearchBar() {
        binding.searchView.doOnTextChanged { text, _, _, _ ->
            val query = text.toString().trim()

            if (query.isEmpty()) {
                taskViewModel.setSearchQuery("")
            } else {
                taskViewModel.setSearchQuery(query)
            }
        }

        // Hide keyboard when user presses "Done" or loses focus
        binding.searchView.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) hideKeyboard()
        }

        binding.searchView.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) {
                val query = binding.searchView.text.toString().trim()
                if (query.isNotEmpty()) {
                    taskViewModel.setSearchQuery(query)
                    hideKeyboardAndClearFocus()
                } else {
                    // if search bar is empty, show all tasks
                    hideKeyboardAndClearFocus()
                    taskViewModel.setSearchQuery("")
                }
                true
            } else {
                false
            }
        }
    }

    private fun observeTasks() {
        taskViewModel.searchResults.observe(this) { list ->
            taskAdapter.submitList(list)
            toggleNoDataView(list.isEmpty(), isSearch = !binding.searchView.text.isNullOrEmpty())
        }
    }

    private fun showDeleteConfirmation(task: Task) {
        AlertDialog.Builder(this)
            .setTitle("Delete Task")
            .setMessage("Are you sure you want to delete this task?")
            .setPositiveButton("Delete") { _, _ ->
                taskViewModel.delete(task)
                Toast.makeText(this, "Task Deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun toggleNoDataView(isEmpty: Boolean, isSearch: Boolean) {
        if (isEmpty) {
            binding.rvTasks.visibility = View.GONE
            binding.tvNoData.apply {
                text = if (isSearch) "No tasks found" else "No tasks available"
                visibility = View.VISIBLE
            }
        } else {
            binding.rvTasks.visibility = View.VISIBLE
            binding.tvNoData.visibility = View.GONE
        }
    }


    private fun hideKeyboardAndClearFocus() {
        hideKeyboard()
        binding.searchView.clearFocus()
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        currentFocus?.let {
            imm.hideSoftInputFromWindow(it.windowToken, 0)
        }
    }
    private fun isClickAllowed(): Boolean {
        val currentTime = System.currentTimeMillis()
        return if (currentTime - lastClickTime > CLICK_DEBOUNCE_DELAY) {
            lastClickTime = currentTime
            true
        } else {
            false
        }
    }
}
