package com.example.silentmap


import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView

import androidx.recyclerview.widget.RecyclerView
import java.util.LinkedList
import kotlin.concurrent.thread


class ListRecyclerAdapter( var dataset: ArrayList<String>, private val context:Context)
    : RecyclerView.Adapter<ListRecyclerAdapter.ViewHolder>() {

    var callback:(()->Unit)? = null


    class  ViewHolder(view: View)
        :RecyclerView.ViewHolder(view){
        val textView:TextView
        val removeButton:ImageButton


        init{
            textView = view.findViewById(R.id.itemName)
            removeButton = view.findViewById(R.id.itemRemove)
        }

    }

    //Create new views
    override fun onCreateViewHolder(parent: ViewGroup,
                                    viewType: Int)
            : ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.itemrecycler,parent,false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder,
                                  position: Int){

        val dbHelper = DBHelper(context)
        holder.textView.text = dataset[position]

        holder.removeButton.setOnClickListener{

            Log.i("AMOUNT", "ITEM COUNT $itemCount LIST SIZE ${dataset.size} ${position}")

            var dataToRemove = dataset[position]
            dataset.removeAt(position)
            notifyItemRemoved(position)
            notifyItemRangeChanged(position,itemCount)

            dbHelper.deleteDataByName(dataToRemove)
            callback?.invoke()



        }
    }

    override fun getItemCount(): Int =  dataset.size


}