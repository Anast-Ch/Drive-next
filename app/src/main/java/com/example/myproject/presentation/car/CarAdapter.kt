package com.example.myproject.presentation.car

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myproject.R
import com.example.myproject.data.model.Car
import com.example.myproject.presentation.util.showCarImage
import com.google.android.material.button.MaterialButton

class CarAdapter(
    private val onBookClick: (Car) -> Unit,
    private val onDetailsClick: (Car) -> Unit,
    private val itemLayout: Int = R.layout.item_car
) : RecyclerView.Adapter<CarAdapter.CarViewHolder>() {

    private val items = mutableListOf<Car>()

    fun submitList(cars: List<Car>) {
        items.clear()
        items.addAll(cars)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(itemLayout, parent, false)
        return CarViewHolder(view)
    }

    override fun onBindViewHolder(holder: CarViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class CarViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvModel: TextView = itemView.findViewById(R.id.tvCarModel)
        private val tvBrand: TextView = itemView.findViewById(R.id.tvCarBrand)
        private val tvPrice: TextView = itemView.findViewById(R.id.tvCarPrice)
        private val tvTransmission: TextView = itemView.findViewById(R.id.tvCarTransmission)
        private val tvFuel: TextView = itemView.findViewById(R.id.tvCarFuel)
        private val ivImage: ImageView = itemView.findViewById(R.id.ivCarImage)
        private val btnBook: MaterialButton = itemView.findViewById(R.id.btnBook)
        private val btnDetails: MaterialButton = itemView.findViewById(R.id.btnDetails)

        fun bind(car: Car) {
            tvModel.text = car.model
            tvBrand.text = car.brand
            tvPrice.text = "${car.pricePerDay}₽"
            tvTransmission.text = car.transmission
            tvFuel.text = car.fuelType
            ivImage.showCarImage(car)
            btnBook.setOnClickListener { onBookClick(car) }
            btnDetails.setOnClickListener { onDetailsClick(car) }
        }
    }
}
