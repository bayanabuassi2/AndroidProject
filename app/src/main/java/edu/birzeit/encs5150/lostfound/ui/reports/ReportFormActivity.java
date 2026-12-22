package edu.birzeit.encs5150.lostfound.ui.reports;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import edu.birzeit.encs5150.lostfound.R;
import edu.birzeit.encs5150.lostfound.data.OperationResult;
import edu.birzeit.encs5150.lostfound.data.ReportService;
import edu.birzeit.encs5150.lostfound.data.db.LookupDao;
import edu.birzeit.encs5150.lostfound.data.db.ReportDao;
import edu.birzeit.encs5150.lostfound.data.sync.SyncAsyncTask;
import edu.birzeit.encs5150.lostfound.model.CampusLocation;
import edu.birzeit.encs5150.lostfound.model.Category;
import edu.birzeit.encs5150.lostfound.model.Report;
import edu.birzeit.encs5150.lostfound.model.User;
import edu.birzeit.encs5150.lostfound.ui.common.Guard;
import edu.birzeit.encs5150.lostfound.ui.common.UiUtils;
import edu.birzeit.encs5150.lostfound.util.DateUtils;
import edu.birzeit.encs5150.lostfound.util.ImageUtils;
import edu.birzeit.encs5150.lostfound.util.NetworkUtil;
import edu.birzeit.encs5150.lostfound.util.Validator;

/**
 * Report a lost or found item, or edit your own report.
 * A photo is optional. Sensitive items (ID cards, wallets, keys) and
 * descriptions that look like phone / ID numbers show a privacy warning.
 */
public class ReportFormActivity extends AppCompatActivity {

    private static final String EXTRA_TYPE = "type";
    private static final String EXTRA_REPORT_ID = "report_id";

    private User user;
    private Report editing;           // null when creating
    private String itemDate;
    private String itemTime;
    private String imagePath;

    private RadioGroup radioType;
    private EditText editTitle;
    private EditText editDescription;
    private Spinner spinnerCategory;
    private Spinner spinnerLocation;
    private TextView textDate;
    private TextView textTime;
    private TextView textWarning;
    private TextView textError;
    private RadioGroup radioContact;
    private ImageView imagePreview;
    private List<Category> categories = new ArrayList<>();
    private List<CampusLocation> locations = new ArrayList<>();

    /** Picks a photo with the system picker; no storage permission is needed. */
    private final ActivityResultLauncher<String> pickPhoto =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri == null) {
                    return;
                }
                String path = ImageUtils.saveImage(this, uri);
                if (path == null) {
                    UiUtils.toast(this, "This photo could not be read. Try another one.");
                    return;
                }
                imagePath = path;
                showPhoto();
            });

    public static Intent newIntent(Context context, String type) {
        Intent intent = new Intent(context, ReportFormActivity.class);
        intent.putExtra(EXTRA_TYPE, type);
        return intent;
    }

    public static Intent editIntent(Context context, long reportId) {
        Intent intent = new Intent(context, ReportFormActivity.class);
        intent.putExtra(EXTRA_REPORT_ID, reportId);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        user = Guard.requireUser(this, false);
        if (user == null) {
            return;
        }
        setContentView(R.layout.activity_report_form);

        radioType = findViewById(R.id.radioReportType);
        editTitle = findViewById(R.id.editTitle);
        editDescription = findViewById(R.id.editDescription);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerLocation = findViewById(R.id.spinnerLocation);
        textDate = findViewById(R.id.textItemDate);
        textTime = findViewById(R.id.textItemTime);
        textWarning = findViewById(R.id.textPrivacyWarning);
        textError = findViewById(R.id.textFormError);
        radioContact = findViewById(R.id.radioContact);
        imagePreview = findViewById(R.id.imagePreview);

        long editId = getIntent().getLongExtra(EXTRA_REPORT_ID, 0);
        if (editId > 0) {
            editing = new ReportDao(this).getById(editId);
            // A user can never edit another user's report
            if (editing == null || editing.getUserId() != user.getId()) {
                UiUtils.toast(this, "You can only edit your own reports.");
                finish();
                return;
            }
            if (!editing.canOwnerChange()) {
                UiUtils.toast(this, "This report can no longer be edited.");
                finish();
                return;
            }
        }
        UiUtils.setupTopBar(this, getString(editing == null ? R.string.title_new_report : R.string.title_edit_report));
        setupSpinners();

        if (editing != null) {
            fillFromReport();
        } else {
            radioType.check(Report.TYPE_FOUND.equals(getIntent().getStringExtra(EXTRA_TYPE))
                    ? R.id.radioFormFound : R.id.radioFormLost);
            itemDate = DateUtils.today();
        }
        updateTypeLabels();
        showDate();
        showTime();
        showPhoto();

        radioType.setOnCheckedChangeListener((g, id) -> updateTypeLabels());
        textDate.setOnClickListener(v -> pickDate());
        textTime.setOnClickListener(v -> pickTime());
        textTime.setOnLongClickListener(v -> {
            itemTime = null;
            showTime();
            return true;
        });
        findViewById(R.id.buttonPickPhoto).setOnClickListener(v -> pickPhoto.launch("image/*"));
        findViewById(R.id.buttonRemovePhoto).setOnClickListener(v -> {
            imagePath = null;
            showPhoto();
        });
        editDescription.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updatePrivacyWarning();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updatePrivacyWarning();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        findViewById(R.id.buttonSaveReport).setOnClickListener(v -> save());
    }

    private void setupSpinners() {
        LookupDao lookup = new LookupDao(this);
        categories = lookup.getCategories(true);
        locations = lookup.getLocations(true);
        // when editing, keep the current values even if the admin deactivated them
        if (editing != null && !containsCategory(editing.getCategoryId())) {
            Category c = lookup.getCategory(editing.getCategoryId());
            if (c != null) {
                categories.add(c);
            }
        }
        if (editing != null && !containsLocation(editing.getLocationId())) {
            CampusLocation l = lookup.getLocation(editing.getLocationId());
            if (l != null) {
                locations.add(l);
            }
        }
        List<String> categoryNames = new ArrayList<>();
        categoryNames.add(getString(R.string.choose_category));
        for (Category c : categories) {
            categoryNames.add(c.getName());
        }
        List<String> locationNames = new ArrayList<>();
        locationNames.add(getString(R.string.choose_location));
        for (CampusLocation l : locations) {
            locationNames.add(l.getName());
        }
        spinnerCategory.setAdapter(adapter(categoryNames));
        spinnerLocation.setAdapter(adapter(locationNames));
    }

    private ArrayAdapter<String> adapter(List<String> items) {
        ArrayAdapter<String> a = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return a;
    }

    private boolean containsCategory(long id) {
        for (Category c : categories) {
            if (c.getId() == id) {
                return true;
            }
        }
        return false;
    }

    private boolean containsLocation(long id) {
        for (CampusLocation l : locations) {
            if (l.getId() == id) {
                return true;
            }
        }
        return false;
    }

    private void fillFromReport() {
        radioType.check(editing.isFound() ? R.id.radioFormFound : R.id.radioFormLost);
        // the type of an existing report does not change
        findViewById(R.id.radioFormLost).setEnabled(false);
        findViewById(R.id.radioFormFound).setEnabled(false);
        editTitle.setText(editing.getTitle());
        editDescription.setText(editing.getDescription());
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).getId() == editing.getCategoryId()) {
                spinnerCategory.setSelection(i + 1);
            }
        }
        for (int i = 0; i < locations.size(); i++) {
            if (locations.get(i).getId() == editing.getLocationId()) {
                spinnerLocation.setSelection(i + 1);
            }
        }
        itemDate = editing.getItemDate();
        itemTime = editing.getItemTime();
        imagePath = editing.getImagePath();
        if (Report.CONTACT_PHONE.equals(editing.getContactPreference())) {
            radioContact.check(R.id.radioContactPhone);
        } else if (Report.CONTACT_EMAIL.equals(editing.getContactPreference())) {
            radioContact.check(R.id.radioContactEmail);
        } else {
            radioContact.check(R.id.radioContactApp);
        }
        ((TextView) findViewById(R.id.buttonSaveReport)).setText(R.string.save_changes);
    }

    private boolean isFoundType() {
        return radioType.getCheckedRadioButtonId() == R.id.radioFormFound;
    }

    private void updateTypeLabels() {
        ((TextView) findViewById(R.id.labelItemDate)).setText(isFoundType() ? R.string.label_date_found : R.string.label_date_lost);
    }

    private void pickDate() {
        int[] d = DateUtils.split(itemDate);
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) -> {
            itemDate = DateUtils.dateOf(year, month, day);
            showDate();
        }, d[0], d[1], d[2]);
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());   // not in the future
        dialog.show();
    }

    private void pickTime() {
        int hour = 12;
        int minute = 0;
        if (itemTime != null && itemTime.length() == 5) {
            hour = Integer.parseInt(itemTime.substring(0, 2));
            minute = Integer.parseInt(itemTime.substring(3, 5));
        }
        new TimePickerDialog(this, (view, h, m) -> {
            itemTime = String.format(Locale.US, "%02d:%02d", h, m);
            showTime();
        }, hour, minute, true).show();
    }

    private void showDate() {
        textDate.setText(DateUtils.prettyDay(itemDate));
    }

    private void showTime() {
        textTime.setText(itemTime == null ? "" : itemTime + "   (hold to clear)");
    }

    private void showPhoto() {
        Bitmap bitmap = ImageUtils.loadThumbnail(imagePath, 700);
        imagePreview.setImageBitmap(bitmap);
        findViewById(R.id.textNoPhoto).setVisibility(bitmap == null ? View.VISIBLE : View.GONE);
        findViewById(R.id.buttonRemovePhoto).setVisibility(bitmap == null ? View.GONE : View.VISIBLE);
    }

    /** Warning for sensitive categories and for text that looks like private data. */
    private void updatePrivacyWarning() {
        int pos = spinnerCategory.getSelectedItemPosition();
        String category = pos <= 0 ? "" : categories.get(pos - 1).getName().toLowerCase(Locale.ROOT);
        boolean sensitive = category.contains("id") || category.contains("wallet") || category.contains("key")
                || category.contains("card");
        boolean looksPrivate = Validator.looksPrivate(editDescription.getText().toString());
        if (looksPrivate) {
            textWarning.setText(R.string.privacy_warning_text);
        } else {
            textWarning.setText(R.string.privacy_warning);
        }
        textWarning.setVisibility(sensitive || looksPrivate ? View.VISIBLE : View.GONE);
    }

    private void save() {
        textError.setVisibility(View.GONE);
        String title = editTitle.getText().toString().trim();
        String description = editDescription.getText().toString().trim();
        int c = spinnerCategory.getSelectedItemPosition();
        int l = spinnerLocation.getSelectedItemPosition();
        boolean ok = true;
        if (title.length() < 3) {
            editTitle.setError("Write a short title (at least 3 letters)");
            ok = false;
        }
        if (description.length() < 10) {
            editDescription.setError("Describe the item (at least 10 characters)");
            ok = false;
        }
        if (c <= 0 || l <= 0) {
            textError.setText("Choose a category and a campus location.");
            textError.setVisibility(View.VISIBLE);
            ok = false;
        }
        if (itemDate == null) {
            textError.setText("Choose the date.");
            textError.setVisibility(View.VISIBLE);
            ok = false;
        }
        if (!ok) {
            return;
        }
        doSave(title, description, c, l);
    }

    private void doSave(String title, String description, int categoryPos, int locationPos) {
        Report r = editing != null ? editing : new Report();
        r.setType(isFoundType() ? Report.TYPE_FOUND : Report.TYPE_LOST);
        r.setTitle(title);
        r.setDescription(description);
        r.setCategoryId(categories.get(categoryPos - 1).getId());
        r.setLocationId(locations.get(locationPos - 1).getId());
        r.setItemDate(itemDate);
        r.setItemTime(itemTime);
        r.setImagePath(imagePath);
        int contact = radioContact.getCheckedRadioButtonId();
        r.setContactPreference(contact == R.id.radioContactPhone ? Report.CONTACT_PHONE
                : contact == R.id.radioContactEmail ? Report.CONTACT_EMAIL : Report.CONTACT_IN_APP);

        OperationResult result = editing == null
                ? ReportService.create(this, r, user)
                : ReportService.update(this, r, user);
        if (!result.ok) {
            textError.setText(result.message);
            textError.setVisibility(View.VISIBLE);
            return;
        }
        boolean online = NetworkUtil.canReachServer(this);
        String message;
        if (editing == null) {
            message = online ? "Report submitted. It becomes public after the administrator approves it."
                    : "Saved on your phone and marked Pending Sync. It will upload when you are online.";
        } else {
            message = online ? "Changes saved." : "Changes saved offline (Pending Sync).";
        }
        UiUtils.toast(this, message);
        SyncAsyncTask.startIfPossible(this, null);
        if (editing == null) {
            startActivity(ReportDetailsActivity.newIntent(this, result.id));
        }
        finish();
    }
}
