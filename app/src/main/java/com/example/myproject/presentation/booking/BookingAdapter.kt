package com.example.myproject.presentation.booking

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.myproject.R
import com.example.myproject.data.local.entity.BookingEntity
import com.example.myproject.data.model.BookingStatus
import com.example.myproject.data.repository.CarRepository
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class BookingAdapter(private val onClick: (Long) -> Unit) : ListAdapter<BookingEntity, BookingAdapter.Holder>(object : DiffUtil.ItemCallback<BookingEntity>() {
    override fun areItemsTheSame(old: BookingEntity, new: BookingEntity) = old.id == new.id
    override fun areContentsTheSame(old: BookingEntity, new: BookingEntity) = old == new
}) {
    class Holder(view: View) : RecyclerView.ViewHolder(view)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_booking, parent, false))

    private val full = DateTimeFormatter.ofPattern("HH:mm, d MMMM uuuu", Locale("ru", "RU"))
    private val date = DateTimeFormatter.ofPattern("d MMMM uuuu", Locale("ru", "RU"))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val row = getItem(position)

        holder.itemView.setOnClickListener(null)
        holder.itemView.isClickable = false
        holder.itemView.isFocusable = false

        if (row.status == BookingStatus.ACTIVE) {
            holder.itemView.setOnClickListener { onClick(row.id) }
            holder.itemView.isFocusable = true
        }

        val car = CarRepository.findById(row.carId)
        holder.itemView.findViewById<TextView>(R.id.bookingCarName).text = car?.let { "${it.brand} ${it.model}" } ?: "Автомобиль #${row.carId}"

        holder.itemView.findViewById<TextView>(R.id.bookingStatusText).text = when (row.status) {
            BookingStatus.ACTIVE -> "Начало аренды: ${LocalDateTime.parse(row.startAt).format(full)}"
            BookingStatus.COMPLETED -> "Аренда завершена, ${LocalDateTime.parse(row.endAt).format(date)}"
            BookingStatus.CANCELLED -> "Аренда отменена, ${LocalDateTime.parse(row.cancelledAt ?: row.endAt).format(date)}"
        }
    }
}
