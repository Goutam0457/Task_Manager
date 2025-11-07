package com.task.manager.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.activityViewModels
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.task.manager.R
import com.task.manager.data.Task
import com.task.manager.databinding.DialogAddEditTaskBinding
import com.task.manager.viewModel.TaskViewModel

class AddEditTaskBottomSheet : BottomSheetDialogFragment() {

    private var _binding: DialogAddEditTaskBinding? = null
    private val binding get() = _binding!!
    private val taskViewModel: TaskViewModel by activityViewModels()
    private var taskId: Int = -1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogAddEditTaskBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        taskId = arguments?.getInt(ARG_TASK_ID, -1) ?: -1

        setupUI()
        observeIfEditing()
        setupListeners()
    }

    private fun setupUI() = with(binding) {
        tvTitle.text = if (taskId == -1) getString(R.string.add_task) else getString(R.string.edit_task)
        btnSave.text = if (taskId == -1) getString(R.string.save) else getString(R.string.update)

        // Clear errors dynamically
        etTitle.doOnTextChanged { _, _, _, _ -> titleInputLayout.error = null }
        etDescription.doOnTextChanged { _, _, _, _ -> etDescription.error = null }
    }

    private fun observeIfEditing() {
        if (taskId == -1) return

        taskViewModel.allTasks.observe(viewLifecycleOwner) { tasks ->
            tasks.find { it.id == taskId }?.let { task ->
                binding.etTitle.setText(task.title)
                binding.etDescription.setText(task.description)
            }
        }
    }

    private fun setupListeners() = with(binding) {
        ivClose.setOnClickListener { dismiss() }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val desc = etDescription.text.toString().trim()

            if (!validateInputs(title, desc)) return@setOnClickListener

            val task = Task(id = if (taskId != -1) taskId else 0, title = title, description = desc)

            if (taskId == -1) {
                taskViewModel.insert(task)
                showToast(getString(R.string.task_added))
            } else {
                taskViewModel.update(task)
                showToast(getString(R.string.task_updated))
            }

            dismiss()
        }
    }

    private fun validateInputs(title: String, desc: String): Boolean {
        var isValid = true
        if (title.isEmpty()) {
            binding.titleInputLayout.error = getString(R.string.title_required)
            isValid = false
        }
        if (desc.isEmpty()) {
            binding.descInputLayout.error = getString(R.string.desc_required)
            isValid = false
        }
        return isValid
    }

    private fun showToast(message: String) =
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_TASK_ID = "task_id"

        fun newInstance(taskId: Int = -1) = AddEditTaskBottomSheet().apply {
            arguments = Bundle().apply { putInt(ARG_TASK_ID, taskId) }
        }
    }
}
