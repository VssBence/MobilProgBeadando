package hu.android.f1

import android.content.Intent
import android.os.Bundle
import android.preference.PreferenceManager
import android.support.design.widget.Snackbar
import android.support.v7.app.AlertDialog
import android.support.v7.app.AppCompatActivity
import android.support.v7.widget.helper.ItemTouchHelper
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import hu.android.f1.adapter.RaceAdapter
import hu.android.f1.data.AppDatabase
import hu.android.f1.data.Race
import hu.android.f1.touch.RaceTouchHelperCallback
import kotlinx.android.synthetic.main.activity_main.*
import uk.co.samuelwall.materialtaptargetprompt.MaterialTapTargetPrompt

class MainActivity : AppCompatActivity(), RaceDialog.RaceHandler {
    companion object {
        const val KEY_FIRST = "KEY_FIRST"
        const val KEY_RACE_TO_EDIT = "KEY_RACE_TO_EDIT"
        const val KEY_RACE_DETAILS = "KEY_RACE_DETAILS"

        const val KEY_SORT_BY_NAME = "KEY_SORT_BY_NAME"
        const val KEY_ONLY_NOT_WATCHED = "KEY_ONLY_NOT_WATCHED"
    }

    private lateinit var adapter: RaceAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setSupportActionBar(toolbar)
        fab.setOnClickListener {
            RaceDialog().show(supportFragmentManager, "TAG_RACE")
        }

        initRecyclerView()

        if (isFirstRun()) {
            MaterialTapTargetPrompt.Builder(this@MainActivity)
                    .setTarget(findViewById<View>(R.id.fab))
                    .setPrimaryText(getString(R.string.prompt_title))
                    .setSecondaryText(getString(R.string.prompt_text))
                    .show()
        }

        saveThatItWasStarted()
    }

    private fun isFirstRun(): Boolean {
        return PreferenceManager.getDefaultSharedPreferences(this).getBoolean(
                KEY_FIRST, true
        )
    }

    private fun saveThatItWasStarted() {
        PreferenceManager.getDefaultSharedPreferences(this).edit()
                .putBoolean(KEY_FIRST, false)
                .apply()
    }

    private fun isSortByName(): Boolean {
        return PreferenceManager.getDefaultSharedPreferences(this).getBoolean(KEY_SORT_BY_NAME, false)
    }

    private fun isOnlyNotWatched(): Boolean {
        return PreferenceManager.getDefaultSharedPreferences(this).getBoolean(KEY_ONLY_NOT_WATCHED, false)
    }

    private fun saveSetting(key: String, value: Boolean) {
        PreferenceManager.getDefaultSharedPreferences(this).edit()
                .putBoolean(key, value)
                .apply()
    }

    private fun initRecyclerView() {
        adapter = RaceAdapter(this, emptyList())
        recyclerRaces.adapter = adapter

        val callback = RaceTouchHelperCallback(adapter)
        val touchHelper = ItemTouchHelper(callback)
        touchHelper.attachToRecyclerView(recyclerRaces)

        loadRaces()
    }

    private fun loadRaces() {
        val sortByName = isSortByName()
        val onlyNotWatched = isOnlyNotWatched()

        Thread {
            val dao = AppDatabase.getInstance(this).raceDao()
            val races = if (onlyNotWatched) {
                if (sortByName) dao.findNotWatchedByName() else dao.findNotWatchedByDate()
            } else {
                if (sortByName) dao.findAllByName() else dao.findAllByDate()
            }

            runOnUiThread {
                adapter.setRaces(races)
            }
        }.start()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)

        if (isSortByName()) {
            menu.findItem(R.id.action_sort_name).isChecked = true
        } else {
            menu.findItem(R.id.action_sort_date).isChecked = true
        }
        updateFilterIcon(menu.findItem(R.id.action_only_not_watched))
        return true
    }

    private fun updateFilterIcon(item: MenuItem) {
        if (isOnlyNotWatched()) {
            item.setIcon(R.drawable.ic_hide_watched)
        } else {
            item.setIcon(R.drawable.ic_show_all)
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_stats -> {
                startActivity(Intent(this, StatsActivity::class.java))
            }
            R.id.action_sort_date -> {
                item.isChecked = true
                saveSetting(KEY_SORT_BY_NAME, false)
                loadRaces()
            }
            R.id.action_sort_name -> {
                item.isChecked = true
                saveSetting(KEY_SORT_BY_NAME, true)
                loadRaces()
            }
            R.id.action_only_not_watched -> {
                val onlyNotWatched = !isOnlyNotWatched()
                saveSetting(KEY_ONLY_NOT_WATCHED, onlyNotWatched)
                updateFilterIcon(item)

                if (onlyNotWatched) {
                    Toast.makeText(this, getString(R.string.filter_on), Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, getString(R.string.filter_off), Toast.LENGTH_SHORT).show()
                }
                loadRaces()
            }
            R.id.action_delete_all -> {
                showDeleteAllDialog()
            }
            else -> return super.onOptionsItemSelected(item)
        }
        return true
    }

    private fun showDeleteAllDialog() {
        AlertDialog.Builder(this)
                .setTitle(getString(R.string.delete_all_title))
                .setMessage(getString(R.string.delete_all_question))
                .setPositiveButton(getString(R.string.yes)) { _, _ ->
                    Thread {
                        AppDatabase.getInstance(this).raceDao().deleteAll()
                        runOnUiThread {
                            adapter.clearAll()
                        }
                    }.start()
                }
                .setNegativeButton(getString(R.string.no), null)
                .show()
    }

    fun showEditRaceDialog(raceToEdit: Race) {
        val editDialog = RaceDialog()

        val bundle = Bundle()
        bundle.putSerializable(KEY_RACE_TO_EDIT, raceToEdit)
        editDialog.arguments = bundle

        editDialog.show(supportFragmentManager, "TAG_RACE_EDIT")
    }

    fun showDetails(race: Race) {
        val intent = Intent(this, DetailsActivity::class.java)
        intent.putExtra(KEY_RACE_DETAILS, race)
        startActivity(intent)
    }

    fun showUndoSnackbar(race: Race, position: Int) {
        Snackbar.make(recyclerRaces, getString(R.string.race_deleted, race.name), Snackbar.LENGTH_LONG)
                .setAction(getString(R.string.undo)) {
                    Thread {
                        AppDatabase.getInstance(this).raceDao().insertRace(race)
                        runOnUiThread {
                            adapter.addRaceAt(race, position)
                        }
                    }.start()
                }
                .show()
    }

    override fun raceCreated(race: Race) {
        Thread {
            AppDatabase.getInstance(this@MainActivity).raceDao().insertRace(race)

            runOnUiThread {
                loadRaces()
            }
        }.start()
    }

    override fun raceUpdated(race: Race) {
        Thread {
            AppDatabase.getInstance(this@MainActivity).raceDao().updateRace(race)

            runOnUiThread {
                adapter.updateRace(race)
            }
        }.start()
    }
}
