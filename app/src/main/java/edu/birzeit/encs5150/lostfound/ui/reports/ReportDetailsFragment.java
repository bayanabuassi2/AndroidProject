package edu.birzeit.encs5150.lostfound.ui.reports;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import edu.birzeit.encs5150.lostfound.ui.common.UiUtils;

/**
 * PLACEHOLDER - not part of the original project.
 * It stands in for the real ReportDetailsFragment (section 5 (Browse, Search, Filters and Details))
 * only so that the project can be built and run without it.
 */
public class ReportDetailsFragment extends Fragment {

    public static ReportDetailsFragment newInstance(long reportId) {
        return new ReportDetailsFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        LinearLayout root = new LinearLayout(requireContext());
        root.setOrientation(LinearLayout.VERTICAL);
        int padding = UiUtils.dp(requireContext(), 16);
        root.setPadding(padding, padding, padding, padding);
        UiUtils.showEmpty(root, "This screen is not included here. The real one is in section 5 (Browse, Search, Filters and Details).");
        return root;
    }
}
