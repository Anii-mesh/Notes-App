package com.example.noteapp.view

import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.noteapp.Adapter.NoteAdapter
import com.example.noteapp.NoteApplication
import com.example.noteapp.R
import com.example.noteapp.ViewModel.NoteViewModel
import com.example.noteapp.ViewModel.NoteViewModelFactory
import com.example.noteapp.model.Note

class MainActivity : AppCompatActivity() {

    lateinit var noteViewModel: NoteViewModel
    // to get back data through intent that we send to main activity
    lateinit var addActivityResultLauncher : ActivityResultLauncher<Intent>
    lateinit var updateActivityResultLauncher : ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val toolbar : Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        val recyclerView : RecyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        val noteAdapter = NoteAdapter(this) // this is the object of the adapter class
        recyclerView.adapter = noteAdapter

        // register activity for result
        registerActivityResultLauncher()

        // learn about view model provider and factory class

        val viewModelFactory = NoteViewModelFactory((application as NoteApplication).repository)

        noteViewModel = ViewModelProvider(this,viewModelFactory).get(NoteViewModel::class.java)

        noteViewModel.myAllNotes.observe(this, Observer { notes ->

            //update UI
            noteAdapter.setNote(notes)

        })
        // to activate swipe right and left
        // object is the object of the anonymous class
        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0,ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT){
            // we can drag and drop by on move method
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                TODO("Not yet implemented")
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                // viewHolder.adapterPosition// position of a note

                //While writing the delete method we sent the note object directly.
                //So we need to detect the node object in this position. All right.
                //So our goal is to access the note object at this position by using the position information given to
                //we're just going to write this position in the note adapter class.
                // so we use this instead of above line ->

                noteViewModel.delete(noteAdapter.getNote(viewHolder.adapterPosition))
                // after deletion we don't need to update the recycler view , live data do it by itself

            }

        }).attachToRecyclerView(recyclerView)

    }

   fun registerActivityResultLauncher(){

       addActivityResultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult(),
           ActivityResultCallback { resultAddNote ->

               val resultCode = resultAddNote.resultCode
               val data = resultAddNote.data

               if(resultCode == RESULT_OK && data != null){

                   val noteTitle : String = data.getStringExtra("title").toString()
                   val noteDescription : String = data.getStringExtra("description").toString()

                   val note = Note(noteTitle,noteDescription)
                   noteViewModel.insert(note)

               }

           })

       updateActivityResultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult(),
           ActivityResultCallback { resultUpdateNote ->

               val resultCode = resultUpdateNote.resultCode
               val data = resultUpdateNote.data

               if(resultCode == RESULT_OK && data != null){

                   val updatedTitle : String = data.getStringExtra("updatedTitle").toString()
                   val updatedDescription : String = data.getStringExtra("updatedDescription").toString()
                   val noteId = data.getIntExtra("noteId",-1)

                   val newNote = Note(updatedTitle,updatedDescription)
                   newNote.id = noteId

                   noteViewModel.update(newNote)

               }

           })
   }

    // to show the menu in action bar
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.new_menu,menu)
        return true
    }

    // actions when clicked
    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        when(item.itemId){

            R.id.item_add_note -> {
                val intent = Intent(this, NoteAddActivity::class.java)
                addActivityResultLauncher.launch(intent)
                return true
            }
            R.id.item_delete_all_note -> showDialogMessage()
        }
        return true
    }
    fun showDialogMessage(){

        val dialogMessage = AlertDialog.Builder(this)
        dialogMessage.setTitle("Delete All Notes")
        dialogMessage.setMessage("If click yes all notes will delete" +", if you want to delete a specific note, swipe left or right.")
        dialogMessage.setNegativeButton("No",DialogInterface.OnClickListener{dialog, which ->
            dialog.cancel()
        })
        dialogMessage.setPositiveButton("Yes",DialogInterface.OnClickListener{dialog, which ->
            noteViewModel.deleteAllNotes()
        })
        dialogMessage.create().show()


    }

}