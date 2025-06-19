package com.mea.feature_flashcards.ui

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.activity.addCallback
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import com.mea.core_data.base.BaseFragment
import com.mea.core_data.setColor
import com.mea.feature_flashcards.R
import com.mea.feature_flashcards.databinding.FragmentFlashcardsBinding
import com.mea.feature_flashcards.ui.adapter.CardStackAdapter
import com.yuyakaido.android.cardstackview.CardStackLayoutManager
import com.yuyakaido.android.cardstackview.CardStackListener
import com.yuyakaido.android.cardstackview.CardStackView
import com.yuyakaido.android.cardstackview.Direction
import com.yuyakaido.android.cardstackview.Duration
import com.yuyakaido.android.cardstackview.StackFrom
import com.yuyakaido.android.cardstackview.SwipeAnimationSetting
import com.yuyakaido.android.cardstackview.SwipeableMethod
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

@AndroidEntryPoint
class FlashcardsFragment : BaseFragment<FragmentFlashcardsBinding, FlashcardsViewModel>(),
    CardStackListener {

    private lateinit var cardStackView: CardStackView
    private lateinit var manager: CardStackLayoutManager
    private lateinit var adapter: CardStackAdapter
    private var textToSpeech: TextToSpeech? = null
    private var isCardFlipped: Boolean = false
    private var flippedPositions = mutableSetOf<Int>()

    companion object {
        fun newInstance() = FlashcardsFragment()
    }

    override val bindingVariable: Int
        get() = com.mea.feature_flashcards.BR.viewModel

    override fun getLayoutRes(): Int {
        return R.layout.fragment_flashcards
    }

    override val viewModel: FlashcardsViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        cardStackView = binding.cardStackView
        manager = CardStackLayoutManager(context, this)
        adapter = CardStackAdapter(emptyList(), flippedPositions, ::onCardClick)
        setupCardStackView()
        setupClickListeners()
        observeViewModel()
        setupBackPressHandler()
        textToSpeech = TextToSpeech(requireContext()) { status ->
            if (status != TextToSpeech.SUCCESS) {
                textToSpeech = null
            }
        }
        binding.btnTts.setOnClickListener {
            speakCurrentCard()
        }
        binding.btnRotate.setOnClickListener {
            flipCurrentCard()
        }
    }

    override fun onDestroyView() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        super.onDestroyView()
    }

    private fun setupBackPressHandler() {
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            showConfirmationDialog()
        }
    }

    private fun showConfirmationDialog() {
        val dialog = androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(com.mea.core_data.R.string.warning)
            .setMessage(com.mea.core_data.R.string.exit_confirmation)
            .setPositiveButton(com.mea.core_data.R.string.leave) { _, _ ->
                requireActivity().finish()
            }
            .setNegativeButton(com.mea.core_data.R.string.cancel, null)
            .show()

        dialog.setColor(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
        dialog.setColor(androidx.appcompat.app.AlertDialog.BUTTON_NEGATIVE)
    }

    private fun setupClickListeners() {
        binding.btnKnow.setOnClickListener {
            val setting = SwipeAnimationSetting.Builder()
                .setDirection(Direction.Right)
                .setDuration(Duration.Normal.duration)
                .setInterpolator(LinearInterpolator())
                .build()
            manager.setSwipeAnimationSetting(setting)
            cardStackView.swipe()
        }

        binding.btnDontKnow.setOnClickListener {
            val setting = SwipeAnimationSetting.Builder()
                .setDirection(Direction.Left)
                .setDuration(Duration.Normal.duration)
                .setInterpolator(LinearInterpolator())
                .build()
            manager.setSwipeAnimationSetting(setting)
            cardStackView.swipe()
        }
    }

    private fun observeViewModel() {
        viewModel.flashcardsData.observe(viewLifecycleOwner) { flashcardsData ->
            adapter.updateFlashcards(flashcardsData.flashCards)
            binding.wordProgressBar.max = flashcardsData.flashCards.size
        }

        viewModel.isEmptyFlashcards.observe(viewLifecycleOwner) { isEmpty ->
            if (isEmpty) {
                showErrorAndNavigateBack(getString(com.mea.core_data.R.string.no_flashcards_available))
            }
        }

        viewModel.currentFlashcardIndex.observe(viewLifecycleOwner) { current ->
            val total = viewModel.flashcardsData.value?.flashCards?.size ?: 0
            binding.tvWordProgress.text =
                "${current + 1}/$total " + context?.getString(com.mea.core_data.R.string.words)
            binding.wordProgressBar.progress = current + 1
        }

        viewModel.fullscreenLoaderState.observe(viewLifecycleOwner) { show ->
            binding.fullscreenLoader.visibility = if (show == true) View.VISIBLE else View.GONE
        }

        viewModel.navigateToResult.observe(viewLifecycleOwner) { shouldNavigate ->
            if (shouldNavigate) {
                navigateToResult()
                viewModel.onNavigatedToResult()
            }
        }
    }

    private fun navigateToResult() {
        parentFragmentManager.beginTransaction()
            .replace(R.id.flFragment, FlashcardsResultFragment.newInstance())
            .commit()
    }

    private fun showErrorAndNavigateBack(message: String) {
        val dialog = androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setMessage(message)
            .setPositiveButton(com.mea.core_data.R.string.ok) { _, _ ->
                requireActivity().finish()
            }
            .setCancelable(false)
            .show()
        dialog.setColor(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
    }

    // Called when a card is being dragged
    override fun onCardDragging(direction: Direction, ratio: Float) {}

    // Called when a card is swiped
    override fun onCardSwiped(direction: Direction) {
        viewModel.onCardSwiped(direction)
        val currentIndex = viewModel.currentFlashcardIndex.value ?: 0
        flippedPositions.remove(currentIndex)
        adapter.notifyItemChanged(currentIndex)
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
        manager.setSwipeableMethod(SwipeableMethod.AutomaticAndManual)
        manager.setOverlayInterpolator(LinearInterpolator())

        cardStackView.layoutManager = manager
        cardStackView.adapter = adapter

        cardStackView.itemAnimator.apply {
            if (this is DefaultItemAnimator) {
                supportsChangeAnimations = false
            }
        }
    }

    private fun onCardClick(position: Int) {
        if (flippedPositions.contains(position)) {
            flippedPositions.remove(position)
        } else {
            flippedPositions.add(position)
        }
        adapter.notifyItemChanged(position)
    }

    private fun speakCurrentCard() {
        val flashcards = viewModel.flashcardsData.value?.flashCards ?: return
        val currentIndex = viewModel.currentFlashcardIndex.value ?: 0
        val flashcard = flashcards.getOrNull(currentIndex) ?: return
        val tts = textToSpeech ?: return
        val isFlipped = flippedPositions.contains(currentIndex)
        if (!isFlipped) {
            tts.language = Locale.ENGLISH
            tts.speak(flashcard.word, TextToSpeech.QUEUE_FLUSH, null, null)
        } else {
            tts.language = Locale("tr")
            val tr = flashcard.translations["tr"]?.getOrNull(0)?.translation
            if (!tr.isNullOrBlank()) {
                tts.speak(tr, TextToSpeech.QUEUE_FLUSH, null, null)
            }
        }
    }

    private fun flipCurrentCard() {
        val currentIndex = viewModel.currentFlashcardIndex.value ?: 0
        onCardClick(currentIndex)
    }
}