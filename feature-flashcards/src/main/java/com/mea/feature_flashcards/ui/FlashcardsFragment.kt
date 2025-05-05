package com.mea.feature_flashcards.ui

import android.os.Bundle
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import com.mea.core_data.base.BaseFragment
import com.mea.feature_flashcards.R
import com.mea.feature_flashcards.databinding.FragmentFlashcardsBinding
import com.mea.feature_flashcards.ui.adapter.CardStackAdapter
import com.mea.feature_flashcards.ui.adapter.Flashcard
import com.yuyakaido.android.cardstackview.CardStackLayoutManager
import com.yuyakaido.android.cardstackview.CardStackListener
import com.yuyakaido.android.cardstackview.CardStackView
import com.yuyakaido.android.cardstackview.Direction
import com.yuyakaido.android.cardstackview.StackFrom
import com.yuyakaido.android.cardstackview.SwipeableMethod

class FlashcardsFragment : BaseFragment<FragmentFlashcardsBinding, FlashcardsViewModel>(),
    CardStackListener {

    private lateinit var cardStackView: CardStackView
    private lateinit var manager: CardStackLayoutManager
    private lateinit var adapter: CardStackAdapter

    companion object {
        fun newInstance() = FlashcardsFragment()
    }

    override val bindingVariable: Int
        get() = com.mea.feature_flashcards.BR.viewModel

    override fun getLayoutRes(): Int {
        return R.layout.fragment_flashcards
    }

    override val viewModel: FlashcardsViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        cardStackView = binding.cardStackView
        manager = CardStackLayoutManager(context, this)
        adapter = CardStackAdapter(createSpots())
        setupCardStackView()
    }

    // Called when a card is being dragged
    override fun onCardDragging(direction: Direction, ratio: Float) {}

    // Called when a card is swiped
    override fun onCardSwiped(direction: Direction) {
        if (direction == Direction.Right) {
            //Toast.makeText(this@FlashcardsFragment, "Swiped right", Toast.LENGTH_SHORT).show()
        } else if (direction == Direction.Left) {
            //Toast.makeText(this, "Swiped left", Toast.LENGTH_SHORT).show()
        }
    }

    // Called when a card is rewound
    override fun onCardRewound() {}

    // Called when a swipe is canceled
    override fun onCardCanceled() {}

    // Called when a card appears on screen
    override fun onCardAppeared(view: View, position: Int) {}

    // Called when a card disappears from screen
    override fun onCardDisappeared(view: View, position: Int) {}

    // Sets up the card stack view
    private fun setupCardStackView() {
        initialize()
    }

    // Initializes the card stack manager and adapter
    private fun initialize() {
        manager.setStackFrom(StackFrom.None)
        manager.setVisibleCount(3)
        manager.setTranslationInterval(8.0f)
        manager.setScaleInterval(0.95f)
        manager.setSwipeThreshold(0.3f)
        manager.setMaxDegree(20.0f)
        manager.setDirections(Direction.HORIZONTAL)
        manager.setCanScrollHorizontal(true)
        manager.setCanScrollVertical(false)
        manager.setSwipeableMethod(SwipeableMethod.Manual)
        manager.setOverlayInterpolator(LinearInterpolator())

        cardStackView.layoutManager = manager
        cardStackView.adapter = adapter

        cardStackView.itemAnimator.apply {
            if (this is DefaultItemAnimator) {
                supportsChangeAnimations = false
            }
        }
    }

    // Creates a list of Spot objects to show in the cards
    private fun createSpots(): List<Flashcard> {
        val flashcards = ArrayList<Flashcard>()
        flashcards.add(
            Flashcard(
                word = "Example",
                translation = "Kyoto",
                exampleSentence = "This is an example sentence."
            )
        )
        flashcards.add(
            Flashcard(
                word = "Test",
                translation = "Test2",
                exampleSentence = "This is a test sentence."
            )
        )
        return flashcards
    }
}