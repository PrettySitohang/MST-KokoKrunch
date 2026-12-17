package com.example.mst_kokokrunch

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mst_kokokrunch.data.model.ReviewModel
import com.example.mst_kokokrunch.databinding.ItemReviewBinding

class ReviewAdapter(
    private var reviewList: MutableList<ReviewModel>,
    private val onEditClick: (ReviewModel) -> Unit,
    private val onDeleteClick: (ReviewModel) -> Unit
) : RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder>() {

    inner class ReviewViewHolder(val binding: ItemReviewBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val binding = ItemReviewBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ReviewViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        val item = reviewList[position]
        holder.binding.tvReviewerName.text = item.reviewer_name
        holder.binding.tvReviewComment.text = item.comment

        holder.binding.btnEditReview.setOnClickListener { onEditClick(item) }
        holder.binding.btnDeleteReview.setOnClickListener { onDeleteClick(item) }
    }

    override fun getItemCount(): Int = reviewList.size

    fun updateData(newList: List<ReviewModel>) {
        reviewList.clear()
        reviewList.addAll(newList)
        notifyDataSetChanged()
    }
}