package com.example.capymood;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.capymood.data.MoodRepository;
import com.example.capymood.models.MoodEntry;
import com.example.capymood.models.MoodType;

// Charts (safe to keep imports even if you don't add the views)
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SummaryActivity extends AppCompatActivity {

    private MoodRepository repo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_summary);

        repo = new MoodRepository(this);
        TextView summaryView = findViewById(R.id.textSummary);

        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(6); // last 7 days inclusive

        // ----- Build counts for the last 7 days -----
        Map<MoodType, Integer> counts = repo.countBetween(start, end);

        // ----- Text summary -----
        StringBuilder b = new StringBuilder();
        b.append("Weekly summary (").append(start).append(" to ").append(end).append(")\n");

        int total = 0;
        for (MoodType m : MoodType.values()) {
            int c = counts.containsKey(m) ? counts.get(m) : 0;
            total += c;
        }

        if (total == 0) {
            b.append("No moods logged this week. Log today from the home screen!");
        } else {
            for (MoodType m : MoodType.values()) {
                int c = counts.containsKey(m) ? counts.get(m) : 0;
                b.append(m.getEmoji()).append(" ").append(m.getDisplay()).append(": ").append(c).append("\n");
            }
            // Most frequent mood
            MoodType top = MoodType.NEUTRAL;
            int best = -1;
            for (MoodType m : MoodType.values()) {
                int c = counts.containsKey(m) ? counts.get(m) : 0;
                if (c > best) { best = c; top = m; }
            }
            b.append("\nMost frequent: ").append(top.getEmoji()).append(" ").append(top.getDisplay());
        }
        summaryView.setText(b.toString());

        // ----- Charts (only if views exist in layout) -----
//        PieChart pie = findViewById(R.id.pieChart);
//        if (pie != null) renderPie(pie, counts);
//
//        BarChart bar = findViewById(R.id.barChart);
//        if (bar != null) renderBar(bar, start, end);
    }

    // ===================== Charts =====================

    /** Pie shows distribution of moods in the last 7 days. */
    private void renderPie(PieChart chart, Map<MoodType, Integer> counts) {
        ArrayList<PieEntry> entries = new ArrayList<>();
        for (MoodType m : MoodType.values()) {
            int c = counts.containsKey(m) ? counts.get(m) : 0;
            if (c > 0) entries.add(new PieEntry(c, m.getEmoji()));
        }
        if (entries.isEmpty()) {
            chart.clear();
            chart.setNoDataText("No data to show yet");
            return;
        }

        PieDataSet ds = new PieDataSet(entries, "Last 7 days");
        ds.setSliceSpace(2f);
        ds.setValueTextSize(12f);
        ds.setColors(ColorTemplate.MATERIAL_COLORS); // simple palette

        PieData data = new PieData(ds);
        chart.setData(data);
        chart.getDescription().setEnabled(false);
        chart.setUsePercentValues(false);
        chart.setEntryLabelTextSize(12f);
        chart.invalidate();
    }

    /**
     * Bar shows each day’s mood value (1..5). If a day has no entry, it’s 0.
     * X-axis labels are Mon..Sun (or locale’s short day names).
     */
    private void renderBar(BarChart bar, LocalDate start, LocalDate end) {
        // Build a map date->code (max one entry/day in this app)
        List<MoodEntry> week = repo.getBetween(start, end);
        Map<LocalDate, Integer> dayCode = new HashMap<>();
        for (MoodEntry e : week) {
            dayCode.put(e.getDate(), e.getMood().getCode());
        }

        ArrayList<BarEntry> barEntries = new ArrayList<>(7);
        ArrayList<String> labels = new ArrayList<>(7);

        LocalDate d = start;
        int idx = 0;
        while (!d.isAfter(end)) {
            int code = dayCode.containsKey(d) ? dayCode.get(d) : 0; // 0 = no data
            barEntries.add(new BarEntry(idx, code));
            String dow = d.getDayOfWeek().getDisplayName(java.time.format.TextStyle.SHORT, Locale.getDefault());
            labels.add(dow);
            d = d.plusDays(1);
            idx++;
        }

        BarDataSet set = new BarDataSet(barEntries, "Daily mood (0=no entry, 1..5 mood level)");
        set.setValueTextSize(10f);
        set.setColors(ColorTemplate.COLORFUL_COLORS);

        BarData data = new BarData(set);
        data.setBarWidth(0.6f);
        bar.setData(data);
        bar.getDescription().setEnabled(false);

        XAxis x = bar.getXAxis();
        x.setGranularity(1f);
        x.setPosition(XAxis.XAxisPosition.BOTTOM);
        x.setValueFormatter(new IndexAxisValueFormatter(labels));

        bar.getAxisLeft().setAxisMinimum(0f);
        bar.getAxisLeft().setAxisMaximum(5.5f);
        bar.getAxisRight().setEnabled(false);

        bar.setFitBars(true);
        bar.invalidate();
    }
}
