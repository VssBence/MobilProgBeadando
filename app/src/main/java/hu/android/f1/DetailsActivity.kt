package hu.android.f1

import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import android.view.View
import hu.android.f1.data.Race
import kotlinx.android.synthetic.main.activity_details.*
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*

class DetailsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_details)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val race = intent.getSerializableExtra(MainActivity.KEY_RACE_DETAILS) as Race

        tvDetailsName.text = race.name
        tvDetailsCountry.text = race.country
        tvDetailsDate.text = race.date

        if (race.winner.isEmpty()) {
            tvDetailsWinner.text = getString(R.string.no_winner_yet)
        } else {
            tvDetailsWinner.text = race.winner
        }

        if (race.watched) {
            tvDetailsWatched.text = getString(R.string.yes)
        } else {
            tvDetailsWatched.text = getString(R.string.no)
        }

        showCountdown(race.date)
    }

    private fun showCountdown(dateText: String) {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val raceDate: Date?
        try {
            raceDate = format.parse(dateText)
        } catch (e: ParseException) {
            tvCountdown.visibility = View.GONE
            return
        }

        val today = format.parse(format.format(Date()))

        if (raceDate == null || today == null) {
            tvCountdown.visibility = View.GONE
            return
        }

        val diffMillis = raceDate.time - today.time
        val days = Math.round(diffMillis / (1000.0 * 60 * 60 * 24)).toInt()

        if (days == 0) {
            tvCountdown.text = getString(R.string.countdown_today)
        } else if (days > 0) {
            tvCountdown.text = getString(R.string.countdown_future, days)
        } else {
            tvCountdown.text = getString(R.string.countdown_past, -days)
        }
    }
}
