package com.example.noteapp.Adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.noteapp.R
import com.example.noteapp.model.Note
import com.example.noteapp.view.EditNote
import com.example.noteapp.view.MainActivity

class NoteAdapter(private val activity: MainActivity) : RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {

    var notes : List<Note> = ArrayList()

    class NoteViewHolder(itemView : View) : RecyclerView.ViewHolder(itemView){

        val textViewTitle : TextView = itemView.findViewById(R.id.textViewTitle)
        val textViewDescription : TextView = itemView.findViewById(R.id.textViewDescription)
        val cardView : CardView = itemView.findViewById(R.id.cardView)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view : View = LayoutInflater.from(parent.context)
            .inflate(R.layout.note_item,parent,false)

        return NoteViewHolder(view)
    }

    override fun getItemCount(): Int {

        return notes.size

    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {

        var currentNote : Note = notes[position]

//holder is the object of the note Viewholder class.
//So using the holder object, I can reach the text views and the card view components
// in the note View

        holder.textViewTitle.text = currentNote.title
        holder.textViewDescription.text = currentNote.description

        // to set click listener on the card view and open a new activity
        holder.cardView.setOnClickListener{

            val intent = Intent(activity,EditNote::class.java)
            intent.putExtra("currentTitle",currentNote.title)
            intent.putExtra("currentDescription",currentNote.description)
            // we need node id to update so ->
            intent.putExtra("currentId",currentNote.id)
            // activity result launcher
            activity.updateActivityResultLauncher.launch(intent)

        }

    }
// this method is different from normal adapter class because here we also have to observe the live data and
// and send them to text view compnents by main activity
    fun setNote(myNote : List<Note>){
        this.notes = myNote
        notifyDataSetChanged() //alert the adapter if there is a change in the database
    }

    fun getNote(position: Int) : Note{

        return notes[position]

    }

}