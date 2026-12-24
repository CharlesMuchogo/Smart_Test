package com.charlesmuchogo.research.presentation.facts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.charlesmuchogo.research.data.remote.FactsRepository
import com.charlesmuchogo.research.domain.models.FactOfTheDay
import com.charlesmuchogo.research.presentation.utils.Results
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FactOfTheDayState(
    val fact: Results<FactOfTheDay> = Results.initial(),
    val earlierFacts: List<FactOfTheDay> = emptyList(),
)

@HiltViewModel
class FactOfTheDayViewModel @Inject constructor(
    private val factsRepository: FactsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(FactOfTheDayState())
    val state: StateFlow<FactOfTheDayState> = _state.asStateFlow()

    fun load(id: String) {
        viewModelScope.launch {
            _state.update { it.copy(fact = Results.loading()) }
            val fact = async { factsRepository.getFact(id) }
            val recent = async { factsRepository.getFacts(limit = EARLIER_FACTS + 1) }

            val factResult = fact.await()
            val shownId = factResult.data?.id ?: id
            val earlier = recent.await().data.orEmpty()
                .filter { it.id != shownId }
                .take(EARLIER_FACTS)

            _state.update { it.copy(fact = factResult, earlierFacts = earlier) }
        }
    }

    private companion object {
        const val EARLIER_FACTS = 3
    }
}
