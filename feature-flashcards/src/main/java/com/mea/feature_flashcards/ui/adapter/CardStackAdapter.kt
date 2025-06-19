package com.mea.feature_flashcards.ui.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.mea.feature_flashcards.R
import com.mea.feature_flashcards.domain.model.Flashcard

class CardStackAdapter(
    private var flashcards: List<Flashcard> = emptyList(),
    private val onTtsClick: (position: Int, isFront: Boolean) -> Unit
) : RecyclerView.Adapter<CardStackAdapter.ViewHolder>() {

    private val flippedStates = mutableMapOf<Int, Boolean>()
    private val bgColors = listOf(
        com.mea.core_data.R.color.bg_color_1,
        com.mea.core_data.R.color.bg_color_2,
        com.mea.core_data.R.color.bg_color_3,
        com.mea.core_data.R.color.bg_color_4,
        com.mea.core_data.R.color.bg_color_5,
    )

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return ViewHolder(inflater.inflate(R.layout.item_flashcard, parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val flashcard = flashcards[position]
        holder.flashcardView.setCardBackgroundColor(
            holder.flashcardView.context.getColor(
                bgColors[position % bgColors.size]
            )
        )
        
        // Set English word and example
        holder.word.text = flashcard.word

        // Set Turkish translation and example
        holder.translation.text =
            flashcard.translations["tr"]?.get(0)?.translation ?: "No translation available"

        flashcard.translations["tr"]?.get(0)?.examples?.let {
            if (it.isNotEmpty()) {
                holder.turkishExample.text = it[0].translation
                holder.englishExample.text = it[0].sentence
            }
        }

        // Reset flip state when binding
        flippedStates[position] = false
        holder.frontView.visibility = View.VISIBLE
        holder.backView.visibility = View.GONE

        // Set click listener for the entire card
        holder.itemView.setOnClickListener {
            val isFlipped = flippedStates[position] ?: false
            if (isFlipped) {
                flipCard(holder.frontView, holder.backView)
            } else {
                flipCard(holder.backView, holder.frontView)
            }
            flippedStates[position] = !isFlipped
        }

        // Set click listeners for TTS buttons
        holder.ttsFront.setOnClickListener {
            onTtsClick(position, true)
        }
        holder.ttsBack.setOnClickListener {
            onTtsClick(position, false)
        }
    }

    private fun flipCard(showView: View, hideView: View) {
        val flipIn = AnimationUtils.loadAnimation(showView.context, R.anim.flip_in)
        val flipOut = AnimationUtils.loadAnimation(hideView.context, R.anim.flip_out)

        // Start with the view we want to show being invisible
        showView.visibility = View.INVISIBLE

        flipOut.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation?) {}
            override fun onAnimationRepeat(animation: Animation?) {}
            override fun onAnimationEnd(animation: Animation?) {
                hideView.visibility = View.GONE
                showView.visibility = View.VISIBLE
                showView.startAnimation(flipIn)
            }
        })

        hideView.startAnimation(flipOut)
    }

    override fun getItemCount(): Int {
        return flashcards.size
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val word: TextView = view.findViewById(R.id.tvWord)
        val englishExample: TextView = view.findViewById(R.id.tvEnglishExample)
        val translation: TextView = view.findViewById(R.id.tvTranslation)
        val turkishExample: TextView = view.findViewById(R.id.tvTurkishExample)
        val frontView: LinearLayout = view.findViewById(R.id.frontView)
        val backView: LinearLayout = view.findViewById(R.id.backView)
        val flashcardView: CardView = view.findViewById(R.id.flashcardView)
        val ttsFront: View = view.findViewById(R.id.btnTtsFront)
        val ttsBack: View = view.findViewById(R.id.btnTtsBack)
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateFlashcards(newFlashcards: List<Flashcard>) {
        flashcards = newFlashcards
        flippedStates.clear()
        notifyDataSetChanged()
    }
}