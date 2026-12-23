package edu.birzeit.encs5150.lostfound.ui.reports;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;

import edu.birzeit.encs5150.lostfound.R;
import edu.birzeit.encs5150.lostfound.data.db.FavoriteDao;
import edu.birzeit.encs5150.lostfound.data.db.LookupDao;
import edu.birzeit.encs5150.lostfound.data.db.NotificationDao;
import edu.birzeit.encs5150.lostfound.data.db.ReportDao;
import edu.birzeit.encs5150.lostfound.model.CampusLocation;
import edu.birzeit.encs5150.lostfound.model.Category;
import edu.birzeit.encs5150.lostfound.model.Report;
import edu.birzeit.encs5150.lostfound.model.ReportFilter;
import edu.birzeit.encs5150.lostfound.model.User;
import edu.birzeit.encs5150.lostfound.ui.common.ListRows;
import edu.birzeit.encs5150.lostfound.ui.common.Refreshable;
import edu.birzeit.encs5150.lostfound.ui.common.ReportNavigator;
import edu.birzeit.encs5150.lostfound.ui.common.UiUtils;
import edu.birzeit.encs5150.lostfound.util.Session;

/**
 * The list part of the list / details fragment pair (Exp 7).
 * Text search (title + description), filters (type, category, location,
 * status) and sorting. Tapping a card asks the activity to open the details
 * fragment, so the fragments talk through the activity.
 * Students only see public reports; the administrator sees all of them.
 */
public class ReportListFragment extends Fragment implements Refreshable {

    private static final String ARG_FILTER = "filter";
    private static final String ARG_ADMIN = "admin";

    private static final String[] STUDENT_STATUS_LABELS = {"Any status", "Open", "Resolved", "Closed"};
    private static final String[] STUDENT_STATUS_VALUES = {null, Report.STATUS_APPROVED, Report.STATUS_RESOLVED,
            Report.STATUS_CLOSED};
    private static final String[] ADMIN_STATUS_LABELS = {"Any status", "Pending Approval", "Open", "Rejected",
            "Resolved", "Closed", "Withdrawn"};
    private static final String[] ADMIN_STATUS_VALUES = {null, Report.STATUS_PENDING, Report.STATUS_APPROVED,
            Report.STATUS_REJECTED, Report.STATUS_RESOLVED, Report.STATUS_CLOSED, Report.STATUS_WITHDRAWN};

    private ReportFilter filter;
    private boolean admin;
    private boolean ready = false;

    private EditText editSearch;
    private View filterPanel;
    private RadioGroup radioType;
    private Spinner spinnerCategory, spinnerLocation, spinnerStatus, spinnerSort;
    private TextView textCount;
    private LinearLayout results;
    private List<Category> categories;
    private List<CampusLocation> locations;

    public static ReportListFragment newInstance(ReportFilter filter, boolean adminMode) {
        ReportListFragment fragment = new ReportListFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_FILTER, filter);
        args.putBoolean(ARG_ADMIN, adminMode);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_report_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle args = getArguments();
        admin = args != null && args.getBoolean(ARG_ADMIN);
        if (filter == null) {
            // first time; when the user comes back from the details screen the same filter is kept
            filter = args == null ? null : (ReportFilter) args.getSerializable(ARG_FILTER);
        }
        if (filter == null) {
            filter = new ReportFilter();
        }
        filter.publicOnly = !admin;

        editSearch = view.findViewById(R.id.editSearch);
        filterPanel = view.findViewById(R.id.filterPanel);
        radioType = view.findViewById(R.id.radioType);
        spinnerCategory = view.findViewById(R.id.spinnerFilterCategory);
        spinnerLocation = view.findViewById(R.id.spinnerFilterLocation);
        spinnerStatus = view.findViewById(R.id.spinnerFilterStatus);
        spinnerSort = view.findViewById(R.id.spinnerSort);
        textCount = view.findViewById(R.id.textResultCount);
        results = view.findViewById(R.id.resultsContainer);

        ready = false;
        setupSpinners();
        showFilterInUi();

        view.findViewById(R.id.buttonToggleFilters).setOnClickListener(v ->
                filterPanel.setVisibility(filterPanel.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE));
        view.findViewById(R.id.buttonClearFilters).setOnClickListener(v -> {
            filter = new ReportFilter();
            filter.publicOnly = !admin;
            showFilterInUi();
            runSearch();
        });
        View saveSearch = view.findViewById(R.id.buttonSaveSearch);
        saveSearch.setVisibility(admin ? View.GONE : View.VISIBLE);
        saveSearch.setOnClickListener(v -> askNameAndSaveSearch());

        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter.keyword = s.toString();
                runSearch();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        radioType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioTypeLost) {
                filter.type = Report.TYPE_LOST;
            } else if (checkedId == R.id.radioTypeFound) {
                filter.type = Report.TYPE_FOUND;
            } else {
                filter.type = null;
            }
            runSearch();
        });
        AdapterView.OnItemSelectedListener onChange = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                readSpinners();
                runSearch();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };
        spinnerCategory.setOnItemSelectedListener(onChange);
        spinnerLocation.setOnItemSelectedListener(onChange);
        spinnerStatus.setOnItemSelectedListener(onChange);
        spinnerSort.setOnItemSelectedListener(onChange);
        ready = true;
    }

    @Override
    public void onResume() {
        super.onResume();
        runSearch();
    }

    @Override
    public void refresh() {
        runSearch();
    }

    private void setupSpinners() {
        LookupDao lookup = new LookupDao(requireContext());
        categories = lookup.getCategories(!admin);
        locations = lookup.getLocations(!admin);
        List<String> categoryNames = new ArrayList<>();
        categoryNames.add("All categories");
        for (Category c : categories) {
            categoryNames.add(c.getName());
        }
        List<String> locationNames = new ArrayList<>();
        locationNames.add("All locations");
        for (CampusLocation l : locations) {
            locationNames.add(l.getName());
        }
        setAdapter(spinnerCategory, categoryNames.toArray(new String[0]));
        setAdapter(spinnerLocation, locationNames.toArray(new String[0]));
        setAdapter(spinnerStatus, admin ? ADMIN_STATUS_LABELS : STUDENT_STATUS_LABELS);
        setAdapter(spinnerSort, new String[]{"Newest first", "Oldest first"});
    }

    private void setAdapter(Spinner spinner, String[] items) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    /** Shows the current filter in the widgets (for a saved search or a dashboard shortcut). */
    private void showFilterInUi() {
        boolean wasReady = ready;
        ready = false;
        editSearch.setText(filter.keyword == null ? "" : filter.keyword);
        if (Report.TYPE_LOST.equals(filter.type)) {
            radioType.check(R.id.radioTypeLost);
        } else if (Report.TYPE_FOUND.equals(filter.type)) {
            radioType.check(R.id.radioTypeFound);
        } else {
            radioType.check(R.id.radioTypeAll);
        }
        spinnerCategory.setSelection(0);
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).getId() == filter.categoryId) {
                spinnerCategory.setSelection(i + 1);
            }
        }
        spinnerLocation.setSelection(0);
        for (int i = 0; i < locations.size(); i++) {
            if (locations.get(i).getId() == filter.locationId) {
                spinnerLocation.setSelection(i + 1);
            }
        }
        String[] values = admin ? ADMIN_STATUS_VALUES : STUDENT_STATUS_VALUES;
        spinnerStatus.setSelection(0);
        for (int i = 1; i < values.length; i++) {
            if (values[i].equals(filter.status)) {
                spinnerStatus.setSelection(i);
            }
        }
        spinnerSort.setSelection(filter.newestFirst ? 0 : 1);
        boolean filtered = filter.type != null || filter.categoryId > 0 || filter.locationId > 0 || filter.status != null;
        filterPanel.setVisibility(filtered ? View.VISIBLE : View.GONE);
        ready = wasReady;
    }

    private void readSpinners() {
        int c = spinnerCategory.getSelectedItemPosition();
        filter.categoryId = c <= 0 ? 0 : categories.get(c - 1).getId();
        int l = spinnerLocation.getSelectedItemPosition();
        filter.locationId = l <= 0 ? 0 : locations.get(l - 1).getId();
        String[] values = admin ? ADMIN_STATUS_VALUES : STUDENT_STATUS_VALUES;
        int s = spinnerStatus.getSelectedItemPosition();
        filter.status = s < 0 ? null : values[s];
        filter.newestFirst = spinnerSort.getSelectedItemPosition() != 1;
    }

    private void runSearch() {
        if (!ready || results == null || !isAdded()) {
            return;
        }
        List<Report> reports = new ReportDao(requireContext()).search(filter);
        results.removeAllViews();
        textCount.setText(reports.size() + (reports.size() == 1 ? " report" : " reports"));
        if (reports.isEmpty()) {
            UiUtils.showEmpty(results, "Try another keyword or clear the filters.");
        }
        for (Report r : reports) {
            ListRows.addReportCard(results, r, v -> ((ReportNavigator) requireActivity()).openReport(r.getId()));
        }
    }

    private void askNameAndSaveSearch() {
        User user = Session.getUser(requireContext());
        if (user == null) {
            return;
        }
        EditText name = new EditText(requireContext());
        name.setHint("For example: Black wallets in the cafeteria");
        name.setSingleLine(true);
        int pad = UiUtils.dp(requireContext(), 20);
        LinearLayout box = new LinearLayout(requireContext());
        box.setPadding(pad, UiUtils.dp(requireContext(), 8), pad, 0);
        box.addView(name, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.save_search)
                .setMessage("The search keeps the keyword, type, category and location.")
                .setView(box)
                .setPositiveButton(R.string.save, (d, w) -> {
                    String n = name.getText().toString().trim();
                    if (n.isEmpty()) {
                        n = "My search";
                    }
                    long id = new FavoriteDao(requireContext()).saveSearch(user.getId(), n, filter);
                    new NotificationDao(requireContext()).log(user.getId(), "SEARCH_SAVED", id, n);
                    UiUtils.toast(requireContext(), "Search saved. Find it in My Activity > Searches.");
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
