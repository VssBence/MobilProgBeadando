package hu.android.f1

import android.app.DatePickerDialog
import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.support.v4.app.DialogFragment
import android.support.v7.app.AlertDialog
import android.widget.EditText
import hu.android.f1.data.Race
import kotlinx.android.synthetic.main.dialog_race.view.*
import java.util.*

class RaceDialog : DialogFragment() {

    private lateinit var raceHandler: RaceHandler

    private lateinit var etName: EditText
    private lateinit var etCountry: EditText
    private lateinit var etDate: EditText
    private lateinit var etWinner: EditText

    interface RaceHandler {
        fun raceCreated(race: Race)

        fun raceUpdated(race: Race)
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)

        if (context is RaceHandler) {
            raceHandler = context
        } else {
            throw RuntimeException("The Activity does not implement the RaceHandler interface")
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(requireContext())

        builder.setTitle(getString(R.string.dialog_new_race))

        initDialogContent(builder)

        builder.setPositiveButton(getString(R.string.ok)) { _, _ ->
            
        }
        builder.setNegativeButton(getString(R.string.cancel), null)
        return builder.create()
    }

    private fun isEditMode(): Boolean {
        return arguments != null && arguments!!.containsKey(MainActivity.KEY_RACE_TO_EDIT)
    }

    private fun initDialogContent(builder: AlertDialog.Builder) {
        val rootView = requireActivity().layoutInflater.inflate(R.layout.dialog_race, null)
        etName = rootView.etName
        etCountry = rootView.etCountry
        etDate = rootView.etDate
        etWinner = rootView.etWinner
        builder.setView(rootView)

        etDate.setOnClickListener {
            showDatePicker()
        }

        if (isEditMode()) {
            val race = arguments!!.getSerializable(MainActivity.KEY_RACE_TO_EDIT) as Race
            etName.setText(race.name)
            etCountry.setText(race.country)
            etDate.setText(race.date)
            etWinner.setText(race.winner)

            builder.setTitle(getString(R.string.dialog_edit_race))
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()

        DatePickerDialog(requireContext(), { _, year, month, day ->
            etDate.setText(String.format("%04d-%02d-%02d", year, month + 1, day))
            etDate.error = null
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    override fun onResume() {
        super.onResume()

        val dialog = dialog as AlertDialog
        val positiveButton = dialog.getButton(Dialog.BUTTON_POSITIVE)

        positiveButton.setOnClickListener {
            if (isInputValid()) {
                if (isEditMode()) {
                    handleRaceEdit()
                } else {
                    handleRaceCreate()
                }
                dialog.dismiss()
            }
        }
    }

    private fun isInputValid(): Boolean {
        var valid = true
        if (etName.text.toString().trim().isEmpty()) {
            etName.error = getString(R.string.error_empty)
            valid = false
        }
        if (etCountry.text.toString().trim().isEmpty()) {
            etCountry.error = getString(R.string.error_empty)
            valid = false
        }
        if (etDate.text.toString().isEmpty()) {
            etDate.error = getString(R.string.error_empty)
            valid = false
        }
        return valid
    }

    private fun handleRaceCreate() {
        raceHandler.raceCreated(Race(
                null,
                etName.text.toString().trim(),
                etCountry.text.toString().trim(),
                etDate.text.toString(),
                etWinner.text.toString().trim(),
                false
        ))
    }

    private fun handleRaceEdit() {
        val raceToEdit = arguments?.getSerializable(MainActivity.KEY_RACE_TO_EDIT) as Race
        raceToEdit.name = etName.text.toString().trim()
        raceToEdit.country = etCountry.text.toString().trim()
        raceToEdit.date = etDate.text.toString()
        raceToEdit.winner = etWinner.text.toString().trim()

        raceHandler.raceUpdated(raceToEdit)
    }
}
