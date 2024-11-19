package gusto.app.renderers;


import javax.swing.*;

/**
 * Base renderer with center alignment for all cells in tables.
 *
 * @param <E> Object with implemented 'toString()' method.
 */
public class BaseRenderer<E> extends ModelRenderer<E> {


    public BaseRenderer(Class<E> clazz) {
        super(clazz);
    }

    @Override
    protected void updateLabel(JLabel label, E value) {
    }
}
