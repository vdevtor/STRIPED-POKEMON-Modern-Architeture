package com.vitorthemyth.features.presentation.home.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vitorthemyth.common.ui.loadImage
import com.vitorthemyth.common.ui.recycle
import com.vitorthemyth.features.databinding.ItemPokemonListBinding
import com.vitorthemyth.features.presentation.home.model.PokemonItemUi

internal class HomeScreenAdapter :
    ListAdapter<PokemonItemUi, HomeScreenAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        val binding = ItemPokemonListBinding.inflate(layoutInflater, parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        holder.bind(getItem(position))
    }

    override fun onViewRecycled(holder: ViewHolder) {
        super.onViewRecycled(holder)
        holder.recycle()
    }


    class ViewHolder(private val binding: ItemPokemonListBinding) :
        RecyclerView.ViewHolder(binding.root) {
        private val context = binding.root.context

        fun bind(itemUi: PokemonItemUi) {
            binding.name.text = itemUi.name
            binding.image.loadImage(itemUi.imageUrl)

            binding.root.setBackgroundColor(
                ContextCompat.getColor(context, itemUi.style.backgroundColor)
            )

            binding.name.setTextColor(ContextCompat.getColor(context, itemUi.style.textColor))
        }

        fun recycle() = binding.image.recycle()
    }

    private object DiffCallback : DiffUtil.ItemCallback<PokemonItemUi>() {
        override fun areItemsTheSame(
            oldItem: PokemonItemUi,
            newItem: PokemonItemUi
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: PokemonItemUi,
            newItem: PokemonItemUi
        ): Boolean {
            return oldItem == newItem
        }
    }
}