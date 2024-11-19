package gusto.app.model;

public class ListHover {
    private int hoverIndex = -1;

    public ListHover() {
    }

    public ListHover(int index) {
        hoverIndex = index;
    }

    public int getHoverIndex() {
        return hoverIndex;
    }

    public void setHoverIndex(int index) {
        hoverIndex = index;
    }
}
