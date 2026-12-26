package com.example.pokedex

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.room.InvalidationTracker
import com.example.pokedex.api.Pokemon
import com.example.pokedex.databinding.FragmentFavoritesListBinding
import com.example.pokedex.list.ListFragment.PokemonSelectedListener
import com.example.pokedex.list.PokemonAdapter
import com.example.pokedex.main.MainViewModel
import com.example.pokedex.main.MainViewModelFactory
import kotlin.getValue



class FavoritesList : Fragment() {

    interface PokemonFavoriteSelectedListener{
        fun onPokemonFavoriteSelected(pokemon: Pokemon)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }
    private val viewModel: MainViewModel by activityViewModels {
        MainViewModelFactory(
            requireActivity().application
        )
    }
    private lateinit var pokemonFavoriteSelectedListener: PokemonFavoriteSelectedListener
    override fun onAttach(context: Context) {
        super.onAttach(context)
        pokemonFavoriteSelectedListener = try {
            context as PokemonFavoriteSelectedListener
        }catch (e: java.lang.ClassCastException){
            throw ClassCastException("$context must implement PokemonFavoriteSelectedListener")
        }
    }


    lateinit var binding: FragmentFavoritesListBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment

        binding = FragmentFavoritesListBinding.inflate(inflater)

        val adapter = PokemonAdapter()

        viewModel.favoritePokemonList.observe(viewLifecycleOwner, Observer{
                favoriteList ->   adapter.submitList(favoriteList)

        })

        val recycler = binding.pokemonFavoriteRecycler
        recycler.layoutManager = LinearLayoutManager(requireActivity())
        recycler.adapter = adapter

        viewModel.favoritePokemonList.observe(requireActivity(), Observer{
            list ->
            if (list.isNullOrEmpty()){
                binding.pokemonFavoriteRecycler.visibility = View.GONE
                binding.emptyFavoriteListState.visibility = View.VISIBLE
            }
        })

        adapter.onItemClickListener = {
            pokemonFavoriteSelectedListener.onPokemonFavoriteSelected(it)

            viewModel.setCurrentId(it.id)
            viewModel.setCurrentPokemon(it)

            Log.d("List Favorite Fragment", viewModel.currentId.value.toString())
            Log.d("List Favorite Fragment", viewModel.currentPokemon.value!!.name)
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val statusBars = insets.getInsets(
                WindowInsetsCompat.Type.statusBars()
            )

            view.updatePadding(top = statusBars.top)
            insets
        }


        return binding.root
    }

}