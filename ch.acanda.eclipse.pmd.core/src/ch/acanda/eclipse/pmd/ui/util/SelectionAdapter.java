package ch.acanda.eclipse.pmd.ui.util;

import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;

/**
 * Default implementation of {@link SelectionListener} with {@link #widgetDefaultSelected(SelectionEvent)} calling
 * {@link #widgetSelected(SelectionEvent)} so only {@link #widgetSelected(SelectionEvent)} needs to be implemented.
 */
public abstract class SelectionAdapter implements SelectionListener {

    @Override
    public void widgetDefaultSelected(final SelectionEvent e) {
        widgetSelected(e);
    }

}
