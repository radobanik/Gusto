package gusto.BL.models;

import gusto.BL.models.interfaces.IModel;

import java.util.List;

public record StatisticsDetailModel(List<StatisticsListModel> categoryStats) {
}
