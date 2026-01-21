package com.example.moviesapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.moviesapp.databinding.ActivityMainBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import coil.load

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: MovieAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = MovieAdapter()
        binding.rvMovies.layoutManager = LinearLayoutManager(this)
        binding.rvMovies.adapter = adapter

        fetchMovies()
    }

    private fun getRetrofit(): retrofit2.Retrofit {
        return retrofit2.Retrofit.Builder()
            .baseUrl("https://api.samplemovieapi.com/")
            .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create())
            .build()
    }

    private fun fetchMovies() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val call = getRetrofit().create(MovieApiService::class.java).getPopularMovies()
                val movies = call.body()

                withContext(Dispatchers.Main) {
                    if (call.isSuccessful && movies != null) {
                        adapter.updateList(movies.movies)
                    } else {
                        android.util.Log.e("API_ERROR", "Respuesta no válida: ${call.code()}")
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("API_EXCEPTION", "Error en fetchMovies: ${e.message}", e)
            }

        }
        }
    }


class MovieAdapter : androidx.recyclerview.widget.RecyclerView.Adapter<MovieViewHolder>() {

    private var movies: List<Movie> = emptyList()

    fun updateList(list: List<Movie>) {
        movies = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): MovieViewHolder {
        val view = android.view.LayoutInflater.from(parent.context)
            .inflate(R.layout.item_movie, parent, false)
        return MovieViewHolder(view)
    }

    override fun getItemCount(): Int = movies.size

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        holder.bind(movies[position])
    }
}

class MovieViewHolder(itemView: android.view.View) :
    androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {

    private val poster = itemView.findViewById<android.widget.ImageView>(R.id.ivPoster)
    private val title = itemView.findViewById<android.widget.TextView>(R.id.tvTitle)
    private val rating = itemView.findViewById<android.widget.TextView>(R.id.tvRating)

    fun bind(movie: Movie) {
        title.text = movie.title
        rating.text = "Rating: ${movie.rating}"
        poster.load(movie.poster)
    }
}