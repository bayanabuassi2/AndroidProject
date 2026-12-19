package edu.birzeit.encs5150.lostfound.ui.common;

import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import edu.birzeit.encs5150.lostfound.R;

/** Fills a Spinner with the colleges / departments (string-array in strings.xml). */
public class Departments {

    private Departments() {
    }

    public static void fill(Context context, Spinner spinner, String selected) {
        String[] options = context.getResources().getStringArray(R.array.departments);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        if (selected != null) {
            for (int i = 0; i < options.length; i++) {
                if (options[i].equals(selected)) {
                    spinner.setSelection(i);
                    break;
                }
            }
        }
    }

    public static String selected(Spinner spinner) {
        return spinner.getSelectedItemPosition() <= 0 ? null : (String) spinner.getSelectedItem();
    }
}
