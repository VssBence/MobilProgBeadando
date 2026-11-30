package hu.android.f1.adapter

import android.annotation.SuppressLint
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import hu.android.f1.MainActivity
import hu.android.f1.R
import hu.android.f1.data.AppDatabase
import hu.android.f1.data.Race
import hu.android.f1.touch.RaceTouchHelperAdapter
import kotlinx.android.synthetic.main.row_race.view.*
import java.util.*

class RaceAdapter(private val activity: MainActivity, races: List<Race>)
    : RecyclerView.Adapter<RaceAdapter.ViewHolder>(), RaceTouchHelperAdapter {

    private val races = mutableListOf<Race>()

    init {
        this.races.addAll(races)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(
                R.layout.row_race, parent, false
        )
        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return races.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val race = races[position]

        holder.tvName.text = race.name
        holder.tvCountryDate.text = activity.getString(R.string.country_date, race.country, race.date)
        if (race.winner.isEmpty()) {
            holder.tvWinner.text = activity.getString(R.string.no_winner_yet)
        } else {
            holder.tvWinner.text = activity.getString(R.string.winner_text, race.winner)
        }
        holder.cbWatched.isChecked = race.watched

        holder.btnDelete.setOnClickListener {
            deleteRace(holder.adapterPosition)
        }

        holder.btnEdit.setOnClickListener {
            activity.showEditRaceDialog(races[holder.adapterPosition])
        }

        holder.itemView.setOnClickListener {
            activity.showDetails(races[holder.adapterPosition])
        }

        holder.cbWatched.setOnClickListener {
            val clickedRace = races[holder.adapterPosition]
            clickedRace.watched = holder.cbWatched.isChecked
            Thread {
                AppDatabase.getInstance(activity).raceDao().updateRace(clickedRace)
            }.start()
        }
    }

    fun addRace(race: Race) {
        races.add(race)
        notifyItemInserted(races.lastIndex)
    }

    fun addRaceAt(race: Race, position: Int) {
        val pos = if (position > races.size) races.size else position
        races.add(pos, race)
        notifyItemInserted(pos)
    }

    fun deleteRace(position: Int) {
        if (position < 0) return

        val race = races[position]
        races.removeAt(position)
        notifyItemRemoved(position)

        Thread {
            AppDatabase.getInstance(activity).raceDao().deleteRace(race)
        }.start()

        activity.showUndoSnackbar(race, position)
    }

    fun updateRace(race: Race) {
        val idx = races.indexOfFirst { it.raceId == race.raceId }
        if (idx != -1) {
            races[idx] = race
            notifyItemChanged(idx)
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setRaces(newRaces: List<Race>) {
        races.clear()
        races.addAll(newRaces)
        notifyDataSetChanged()
    }

    fun clearAll() {
        val count = races.size
        races.clear()
        notifyItemRangeRemoved(0, count)
    }

    override fun onItemDismissed(position: Int) {
        deleteRace(position)
    }

    override fun onItemMoved(fromPosition: Int, toPosition: Int) {
        Collections.swap(races, fromPosition, toPosition)
        notifyItemMoved(fromPosition, toPosition)
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.tvName
        val tvCountryDate: TextView = itemView.tvCountryDate
        val tvWinner: TextView = itemView.tvWinner
        val cbWatched: CheckBox = itemView.cbWatched
        val btnDelete: Button = itemView.btnDelete
        val btnEdit: Button = itemView.btnEdit
    }
}
