package gusto.BL.models;

public record CategoryCountModel(int categoryId,
                                 int count) {

    public CategoryCountModel(int categoryId) {
        this(categoryId, 0);
    }

    public CategoryCountModel incremented() {
        return new CategoryCountModel(this.categoryId, this.count + 1);
    }
}
