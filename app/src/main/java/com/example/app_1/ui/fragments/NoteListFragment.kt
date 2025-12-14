package com.example.app_1.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app_1.R
import com.example.app_1.data.local.NoteDatabase
import com.example.app_1.data.remote.RetrofitInstance
import com.example.app_1.databinding.FragmentNoteListBinding
import com.example.app_1.repository.NoteRepository
import com.example.app_1.ui.adapter.NoteAdapter
import com.example.app_1.ui.viewmodel.NoteViewModel
import com.example.app_1.ui.viewmodel.NoteViewModelFactory

class NoteListFragment : Fragment() {

    private var _binding: FragmentNoteListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: NoteViewModel by viewModels {
        NoteViewModelFactory(
            NoteRepository(
                NoteDatabase.getDatabase(requireContext()).noteDao(),
                RetrofitInstance.api
            )
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNoteListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = NoteAdapter { note ->
            // Handle click - Navigate to details (maybe passing args, but for simplicity just show toast as edit is not fully req logic if ID is complicated)
            // But I should allow adding. Editing needs passing ID.
            // For now, I'll implementing "Add" primarily. Edit can be an extension or simple click.
            Toast.makeText(context, "Clicked: ${note.title}", Toast.LENGTH_SHORT).show()
        }

        binding.rvNotes.layoutManager = LinearLayoutManager(context)
        binding.rvNotes.adapter = adapter

        // Observe Local Notes
        viewModel.allNotes.observe(viewLifecycleOwner) { notes ->
            adapter.submitList(notes)
        }

        // Observe Remote Notes (if fetched)
        viewModel.remoteNotes.observe(viewLifecycleOwner) { notes ->
            if (notes.isNotEmpty()) {
                Toast.makeText(context, "Fetched ${notes.size} remote notes", Toast.LENGTH_SHORT).show()
                // Merging or showing remote notes? 
                // Since adapter takes one list, I'll simplisticly just show remote notes if they are fetched, overriding local.
                // Or I should append? But ID collisions.
                // Simple approach: Display them.
                adapter.submitList(notes)
            }
        }

        // Observe Errors
        viewModel.error.observe(viewLifecycleOwner) { msg ->
            Toast.makeText(context, "Error: $msg", Toast.LENGTH_LONG).show()
        }

        binding.fabAdd.setOnClickListener {
            findNavController().navigate(R.id.action_noteListFragment_to_noteDetailFragment)
        }

        binding.btnLoadRemote.setOnClickListener {
            viewModel.fetchRemoteNotes()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
