package edu.birzeit.encs5150.lostfound.ui.common;

import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import edu.birzeit.encs5150.lostfound.R;
import edu.birzeit.encs5150.lostfound.model.MatchResult;
import edu.birzeit.encs5150.lostfound.model.Report;
import edu.birzeit.encs5150.lostfound.model.SyncItem;
import edu.birzeit.encs5150.lostfound.util.DateUtils;
import edu.birzeit.encs5150.lostfound.util.ImageUtils;

/**
 * Reusable list items. Lists are built like in Exp 2 and Exp 8: a
 * LinearLayout inside a ScrollView, and one inflated view per record.
 */
public class ListRows {

    private ListRows() {
    }

    /** One report card. The owner's phone and email are never put on the card. */
    public static View addReportCard(ViewGroup container, Report r, View.OnClickListener onClick) {
        View card = LayoutInflater.from(container.getContext()).inflate(R.layout.item_report_card, container, false);
        TextView type = card.findViewById(R.id.textType);
        TextView status = card.findViewById(R.id.textStatus);
        UiUtils.setBadge(type, UiUtils.typeLabel(r.getType()));
        UiUtils.setBadge(status, UiUtils.reportStatusLabel(r.getStatus()));
        ((TextView) card.findViewById(R.id.textTitle)).setText(r.getTitle());
        ((TextView) card.findViewById(R.id.textCategory)).setText(r.getCategoryName() + "  ·  " + r.getLocationName());
        ((TextView) card.findViewById(R.id.textDate)).setText(
                (r.isLost() ? "Lost on " : "Found on ") + DateUtils.prettyDay(r.getItemDate()));
        TextView sync = card.findViewById(R.id.textSyncBadge);
        if (!SyncItem.SYNCED.equals(r.getSyncStatus())) {
            sync.setText(UiUtils.syncLabel(r.getSyncStatus()));
            sync.setVisibility(View.VISIBLE);
        }
        // thumbnail only if the report has a photo
        Bitmap bitmap = ImageUtils.loadThumbnail(r.getImagePath(), 160);
        if (bitmap != null) {
            ImageView thumb = card.findViewById(R.id.imageThumb);
            thumb.setImageBitmap(bitmap);
            thumb.setVisibility(View.VISIBLE);
        }
        card.setOnClickListener(onClick);
        container.addView(card);
        return card;
    }

    public static View addMatchCard(ViewGroup container, MatchResult m, View.OnClickListener onClick) {
        View card = LayoutInflater.from(container.getContext()).inflate(R.layout.item_match, container, false);
        Report r = m.getReport();
        ((TextView) card.findViewById(R.id.textMatchLabel)).setText("Possible Match · score " + m.getScore());
        ((TextView) card.findViewById(R.id.textMatchTitle)).setText(r.getTitle());
        ((TextView) card.findViewById(R.id.textMatchMeta)).setText(UiUtils.typeLabel(r.getType()) + "  ·  "
                + r.getCategoryName() + "  ·  " + r.getLocationName() + "  ·  " + DateUtils.prettyDay(r.getItemDate()));
        ((TextView) card.findViewById(R.id.textMatchReasons)).setText(android.text.TextUtils.join("\n", m.getReasons()));
        card.setOnClickListener(onClick);
        container.addView(card);
        return card;
    }

    /**
     * Generic row: title, optional subtitle and meta line, optional status text.
     * Pass null for the texts you do not need.
     */
    public static View addRow(ViewGroup container, String title, String subtitle, String meta,
                              String badge, View.OnClickListener onClick) {
        View row = LayoutInflater.from(container.getContext()).inflate(R.layout.item_simple_row, container, false);
        ((TextView) row.findViewById(R.id.textRowTitle)).setText(title);
        if (subtitle != null) {
            TextView s = row.findViewById(R.id.textRowSubtitle);
            s.setText(subtitle);
            s.setVisibility(View.VISIBLE);
        }
        if (meta != null) {
            TextView m = row.findViewById(R.id.textRowMeta);
            m.setText(meta);
            m.setVisibility(View.VISIBLE);
        }
        if (badge != null) {
            UiUtils.setBadge(row.findViewById(R.id.textRowBadge), badge);
        }
        if (onClick != null) {
            row.setOnClickListener(onClick);
            row.setClickable(true);
        }
        container.addView(row);
        return row;
    }

    /** Marks a notification row as unread: dot + bold title. */
    public static void markUnread(View row) {
        View dot = row.findViewById(R.id.rowUnreadDot);
        dot.setVisibility(View.VISIBLE);
        UiUtils.setDotColor(dot, UiUtils.color(row.getContext(), R.color.primary));
        ((TextView) row.findViewById(R.id.textRowTitle)).setTypeface(null, Typeface.BOLD);
    }
}
