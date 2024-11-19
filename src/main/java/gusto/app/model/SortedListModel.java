package gusto.app.model;

import javax.swing.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

public class SortedListModel<E> extends AbstractListModel<E> {
    private final List<E> model = new ArrayList<>();

    private final Comparator<? super E> comparator;

    public SortedListModel(Comparator<? super E> comparator) {
        this.comparator = comparator;
    }

    public void addElement(E element) {
        model.add(element);
        model.sort(comparator);
        int index = model.indexOf(element);
        fireContentsChanged(this, index, index);
    }

    public void addAll(Collection<E> collection) {
        collection.stream().forEach(this::addElement);
    }

    public void removeElement(E element) {
        int index = model.indexOf(element);
        if (index >= 0) {
            model.remove(index);
            fireIntervalRemoved(this, index, index);
        }
    }

    @Override
    public int getSize() {
        return model.size();
    }

    @Override
    public E getElementAt(int index) {
        return model.get(index);
    }
}
