package de.voomdoon.projecttime.view;

import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JToggleButton;

import de.voomdoon.logging.LogManager;
import de.voomdoon.logging.Logger;
import de.voomdoon.projecttime.model.ProjectGroup;

/**
 * Window with a start and stop button per {@link ProjectGroup}.
 *
 * @author André Schulz
 *
 * @since 0.1.0
 */
class ProjectTimeFrame extends JFrame {

	/**
	 * @since 0.1.0
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * @since 0.1.0
	 */
	private final transient Logger logger = LogManager.getLogger(getClass());

	/**
	 * @since 0.1.0
	 */
	private final transient ProjectTimePresenter presenter;

	/**
	 * @since 0.1.0
	 */
	private final JPanel rows = new JPanel(new GridLayout(0, 2, 8, 2));

	/**
	 * @param presenter
	 *            provides the data and handles the actions
	 * @since 0.1.0
	 */
	ProjectTimeFrame(ProjectTimePresenter presenter) {
		super(presenter.getTitle());
		this.presenter = presenter;

		rows.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		add(rows);
		setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
		addWindowListener(new WindowAdapter() {

			@Override
			public void windowClosing(WindowEvent event) {
				closeAndDispose();
			}
		});

		refresh();
		pack();
		setLocationRelativeTo(null);
	}

	/**
	 * Closes the window only if the running session could be saved.
	 * 
	 * @since 0.1.0
	 */
	private void closeAndDispose() {
		try {
			presenter.close();
			dispose();
		} catch (IOException e) {
			showSaveError(e);
			refresh();
		}
	}

	/**
	 * @since 0.1.0
	 */
	private void refresh() {
		rows.removeAll();

		for (ProjectTimePresenter.Row row : presenter.getRows()) {
			JToggleButton button = new JToggleButton(row.buttonText(), row.running());
			button.addActionListener(event -> toggle(row.group()));

			rows.add(new JLabel(row.name()));
			rows.add(button);
		}

		if (rows.getComponentCount() == 0) {
			rows.add(new JLabel("No groups in this directory"));
		}

		rows.revalidate();
		rows.repaint();
	}

	/**
	 * @param e
	 *            why saving failed
	 * @since 0.1.0
	 */
	private void showSaveError(IOException e) {
		logger.error("saving failed", e);
		JOptionPane.showMessageDialog(this, "Saving failed: " + e.getMessage(), getTitle(), JOptionPane.ERROR_MESSAGE);
	}

	/**
	 * @param group
	 *            {@link ProjectGroup} to start or stop
	 * @since 0.1.0
	 */
	private void toggle(ProjectGroup group) {
		try {
			presenter.toggle(group);
		} catch (IOException e) {
			showSaveError(e);
		}

		refresh();
	}
}
