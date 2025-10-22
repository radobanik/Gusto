package gusto.app.utils;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class NumberOnlyFilter extends DocumentFilter {
    private boolean decimalAllowed;
    public NumberOnlyFilter(boolean decimalAllowed) {
        this.decimalAllowed = decimalAllowed;
    }

    @Override
    public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
        if (isValidInput(fb.getDocument().getText(0, fb.getDocument().getLength()) + string)) {
            super.insertString(fb, offset, string, attr);
        }
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String string, AttributeSet attr) throws BadLocationException {
        String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
        String newText = currentText.substring(0, offset) + string + currentText.substring(offset + length);
        if (isValidInput(newText)) {
            super.replace(fb, offset, length, string, attr);
        }
    }

    @Override
    public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
        super.remove(fb, offset, length);
    }

    private boolean isValidInput(String text) {
        // Allow empty string
        if (text.isEmpty()) {
            return true;
        }

        // Validate number (int or float)
        try {
            if (decimalAllowed) {
                Double.parseDouble(text);
            } else {
                Integer.parseInt(text);
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
