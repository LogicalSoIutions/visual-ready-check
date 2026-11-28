package com.visualreadycheck;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.plaf.basic.BasicButtonUI;
import net.runelite.client.ui.PluginPanel;

final class ReadyPanel extends PluginPanel
{
    private static final Color CARD = new Color(35, 38, 42);
    private static final Color TEXT = new Color(229, 232, 231);
    private static final Color MUTED = new Color(151, 158, 162);
    private static final Color ACCENT = new Color(76, 209, 173);
    private final JTextArea status = paragraph("Join a raid lobby to get started.");
    private final JLabel role = label("LOBBY ONLY", 10, MUTED, true);
    private final JLabel count = label("0 included", 10, MUTED, false);
    private final JPanel roster = new JPanel(new GridLayout(0, 1, 0, 4));
    private final JButton start = button("Start ready check", true);
    private final JButton cancel = button("Cancel check", false);
    private final JSpinner duration = new JSpinner(new SpinnerNumberModel(30, 5, 300, 5));
    private List<String> lastRows = null;

    ReadyPanel(VisualReadyCheckPlugin plugin)
    {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(16, 10, 12, 10));
        JPanel content = stack();
        JPanel heading = stack();
        heading.add(label("Visual Ready Check", 17, TEXT, true));
        heading.add(Box.createVerticalStrut(5));
        heading.add(label("A quick check. A ready party.", 11, MUTED, false));
        content.add(heading);
        content.add(Box.createVerticalStrut(16));

        JPanel check = new JPanel(new java.awt.GridBagLayout());
        check.setOpaque(false);
        addRow(check, role, 0, 0);
        addRow(check, status, 1, 7);
        JPanel timer = new JPanel(new BorderLayout(8, 0));
        timer.setOpaque(false);
        JPanel timerLabel = stack();
        timerLabel.add(label("Duration", 12, TEXT, true));
        timerLabel.add(label("5-300 seconds", 10, MUTED, false));
        timer.add(timerLabel, BorderLayout.CENTER);
        duration.setPreferredSize(new Dimension(72, 30));
        duration.setToolTipText("Time each participant has to click ready");
        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(duration, "0");
        duration.setEditor(editor);
        editor.getTextField().setColumns(3);
        editor.getTextField().setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        timer.add(duration, BorderLayout.EAST);
        addRow(check, timer, 2, 14);
        addRow(check, start, 3, 12);
        addRow(check, cancel, 4, 6);
        content.add(card(check));
        content.add(Box.createVerticalStrut(12));

        JPanel team = stack();
        JPanel teamHeading = new JPanel(new BorderLayout());
        teamHeading.setOpaque(false);
        teamHeading.setAlignmentX(LEFT_ALIGNMENT);
        teamHeading.add(label("Party", 12, TEXT, true), BorderLayout.WEST);
        teamHeading.add(count, BorderLayout.EAST);
        team.add(teamHeading);
        team.add(Box.createVerticalStrut(9));
        roster.setOpaque(false);
        roster.setAlignmentX(LEFT_ALIGNMENT);
        team.add(roster);
        content.add(card(team));
        content.add(Box.createVerticalStrut(12));

        JPanel appearance = stack();
        appearance.add(label("Your overlay", 12, TEXT, true));
        appearance.add(Box.createVerticalStrut(8));
        JCheckBox preview = new JCheckBox("Preview overlay");
        preview.setOpaque(false);
        preview.setForeground(TEXT);
        preview.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        preview.setAlignmentX(LEFT_ALIGNMENT);
        preview.addActionListener(e -> plugin.preview = preview.isSelected());
        appearance.add(preview);
        appearance.add(Box.createVerticalStrut(8));
        appearance.add(paragraph("Hold Alt: drag to move, or drag a corner to resize. Colors are in plugin settings."));
        content.add(card(appearance));
        content.add(Box.createVerticalStrut(12));
        content.add(paragraph("Everyone included must click the on-screen ready button, including the leader."));
        // Keep the entire stack at its preferred height instead of stretching every control.
        add(content, BorderLayout.NORTH);
        start.setEnabled(false);
        cancel.setVisible(false);
        duration.setEnabled(false);
        rebuildRoster(Collections.emptyList());
        start.addActionListener(e -> {
            try { duration.commitEdit(); }
            catch (java.text.ParseException ex) { return; }
            plugin.start((Integer) duration.getValue());
        });
        cancel.addActionListener(e -> plugin.cancel());
    }

    private static void addRow(JPanel panel, java.awt.Component component, int row, int gap)
    {
        java.awt.GridBagConstraints constraints = new java.awt.GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.weightx = 1;
        constraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        constraints.anchor = java.awt.GridBagConstraints.WEST;
        constraints.insets = new java.awt.Insets(gap, 0, 0, 0);
        panel.add(component, constraints);
    }

    private static JPanel stack()
    {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(LEFT_ALIGNMENT);
        return panel;
    }

    private static JPanel card(JPanel contents)
    {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(51, 56, 60)),
            BorderFactory.createEmptyBorder(12, 10, 12, 10)));
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(contents, BorderLayout.CENTER);
        return panel;
    }

    private static JLabel label(String text, int size, Color color, boolean bold)
    {
        JLabel label = new JLabel(text);
        label.setFont(new Font(Font.SANS_SERIF, bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(color);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private static JTextArea paragraph(String text)
    {
        JTextArea area = new JTextArea(text, 0, 16);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setForeground(MUTED);
        area.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        area.setAlignmentX(LEFT_ALIGNMENT);
        return area;
    }

    private static JButton button(String text, boolean primary)
    {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        button.setBackground(primary ? ACCENT : new Color(47, 51, 55));
        button.setForeground(primary ? new Color(18, 36, 29) : TEXT);
        button.setBorder(BorderFactory.createEmptyBorder(9, 8, 9, 8));
        button.setPreferredSize(new Dimension(180, 34));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        button.setAlignmentX(LEFT_ALIGNMENT);
        return button;
    }

    void update(ReadyView view, boolean leader)
    {
        String description = view.status.replace(" plugin participant(s)", " using plugin")
            .replace(" - leader: ", "\nLeader: ").replace(" - you lead", "\nYou are the leader")
            .replace(" - waiting for raid leader", "\nWaiting for the raid leader");
        if (!status.getText().equals(description)) { status.setText(description); }
        role.setText(view.active ? "CHECK IN PROGRESS" : leader ? "PARTY LEADER" : "LOBBY ONLY");
        role.setForeground(leader || view.active ? ACCENT : MUTED);
        start.setEnabled(view.canStart);
        start.setBackground(view.canStart ? ACCENT : new Color(48, 58, 56));
        start.setToolTipText(view.canStart ? "Ask included party members to ready up" : view.status);
        duration.setEnabled(leader && !view.active);
        cancel.setVisible(leader && view.active);
        cancel.setEnabled(leader && view.active);
        if (!view.rows.equals(lastRows)) { rebuildRoster(view.rows); }
        revalidate();
        repaint();
    }

    private void rebuildRoster(List<String> rows)
    {
        lastRows = new ArrayList<>(rows);
        roster.removeAll();
        int included = 0;
        for (String row : rows)
        {
            int split = row.indexOf(' ');
            String state = split < 0 ? row : row.substring(0, split);
            String name = split < 0 ? row : row.substring(split).trim();
            boolean skipped = state.equals("SKIPPED");
            if (!skipped) { included++; }
            String badge = state.equals("INCLUDED") ? "Included" : state.equals("READY") ? "Ready"
                : state.equals("WAITING") ? "Waiting" : skipped ? "Skipped" : "Not ready";
            Color color = state.equals("READY") || state.equals("INCLUDED") ? ACCENT
                : skipped ? MUTED : new Color(222, 187, 124);
            JPanel entry = new JPanel(new BorderLayout(6, 0));
            entry.setBackground(new Color(29, 32, 35));
            entry.setBorder(BorderFactory.createEmptyBorder(7, 7, 7, 7));
            JLabel player = label(name, 11, skipped ? MUTED : TEXT, false);
            player.setToolTipText(name);
            // Let Swing clip long names rather than expanding the sidebar width.
            player.setMinimumSize(new Dimension(0, 14));
            player.setPreferredSize(new Dimension(90, 14));
            entry.add(player, BorderLayout.CENTER);
            entry.add(label(badge, 10, color, false), BorderLayout.EAST);
            roster.add(entry);
        }
        count.setText(included + " included");
        if (rows.isEmpty()) { roster.add(paragraph("Your lobby party will appear here.")); }
    }
}
